package quiz.thaton3app.nazo.performance

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import android.os.SystemClock
import coil.ImageLoader
import java.util.Locale

/**
 * Process-local, payload-free performance diagnostics. Nothing is uploaded or
 * written to backup: About and crash diagnostics read this bounded snapshot.
 */
internal object PerformanceMonitor {
    private const val MAX_PROCESS_TO_ACTIVITY_GAP_NANOS = 30_000_000_000L
    private val lock = Any()
    private val frameTimes = FrameTimeAccumulator()
    private val imageAllocations = linkedMapOf<String, Long>()

    private var processStartNanos: Long? = null
    private var startupDurationMs: Long? = null
    private var foregroundStartedAtMs: Long? = null
    private var accumulatedForegroundMs = 0L
    private var firstBattery: BatterySample? = null
    private var latestBattery: BatterySample? = null
    private var chargingStateStable = true
    private var peakImageBytes = 0L
    private var motionPolicyChecks = 0L
    private var motionPolicyViolations = 0L
    private var lastMotionState: Triple<Boolean, Boolean, Boolean>? = null
    private var accessibilityReduceMotion = false
    private var batterySaverMotion = false
    private var effectiveReduceMotion = false

    fun markProcessStart(nowNanos: Long = SystemClock.elapsedRealtimeNanos()) {
        synchronized(lock) {
            if (processStartNanos == null) processStartNanos = nowNanos.coerceAtLeast(0L)
        }
    }

    fun markActivityLaunch(nowNanos: Long = SystemClock.elapsedRealtimeNanos()) {
        synchronized(lock) {
            if (startupDurationMs != null) return
            val processStart = processStartNanos
            if (processStart == null || nowNanos - processStart > MAX_PROCESS_TO_ACTIVITY_GAP_NANOS) {
                // A widget or background worker may have created the process
                // long before a screen opened. In that case report the actual
                // warm activity launch instead of charging idle process time.
                processStartNanos = nowNanos.coerceAtLeast(0L)
            }
        }
    }

    fun markFirstFrame(nowNanos: Long = SystemClock.elapsedRealtimeNanos()) {
        synchronized(lock) {
            if (startupDurationMs != null) return
            val started = processStartNanos ?: return
            startupDurationMs = ((nowNanos - started).coerceAtLeast(0L) / 1_000_000L)
        }
    }

    fun recordFrame(durationNanos: Long, droppedReports: Int) {
        frameTimes.record(durationNanos, droppedReports)
    }

    fun onForeground(context: Context, nowElapsedMs: Long = SystemClock.elapsedRealtime()) {
        val battery = readBattery(context)
        synchronized(lock) {
            if (foregroundStartedAtMs == null) {
                foregroundStartedAtMs = nowElapsedMs.coerceAtLeast(0L)
            }
            observeBatteryLocked(battery)
        }
    }

    fun onBackground(context: Context, nowElapsedMs: Long = SystemClock.elapsedRealtime()) {
        val battery = readBattery(context)
        synchronized(lock) {
            foregroundStartedAtMs?.let { started ->
                accumulatedForegroundMs += (nowElapsedMs - started).coerceAtLeast(0L)
            }
            foregroundStartedAtMs = null
            observeBatteryLocked(battery)
        }
    }

    fun sampleImageLoader(owner: String, imageLoader: ImageLoader) {
        val bytes = runCatching { imageLoader.memoryCache?.size?.toLong() ?: 0L }
            .getOrDefault(0L)
        recordImageAllocation(owner, bytes)
    }

    fun recordImageAllocation(owner: String, bytes: Long) {
        require(owner.isNotBlank() && owner.length <= 80)
        synchronized(lock) {
            if (bytes <= 0L) {
                imageAllocations.remove(owner)
            } else {
                imageAllocations[owner] = bytes
            }
            peakImageBytes = maxOf(peakImageBytes, imageAllocations.values.sum())
        }
    }

    fun releaseImageAllocation(owner: String) {
        synchronized(lock) { imageAllocations.remove(owner) }
    }

    fun recordMotionPolicy(
        accessibilityRequested: Boolean,
        batterySaverRequested: Boolean,
        effectiveReduction: Boolean,
    ) {
        synchronized(lock) {
            accessibilityReduceMotion = accessibilityRequested
            batterySaverMotion = batterySaverRequested
            effectiveReduceMotion = effectiveReduction
            val state = Triple(
                accessibilityRequested,
                batterySaverRequested,
                effectiveReduction,
            )
            if (state != lastMotionState) {
                motionPolicyChecks++
                if ((accessibilityRequested || batterySaverRequested) && !effectiveReduction) {
                    motionPolicyViolations++
                }
                lastMotionState = state
            }
        }
    }

    fun snapshot(context: Context, nowElapsedMs: Long = SystemClock.elapsedRealtime()): PerformanceSnapshot {
        val battery = readBattery(context)
        val powerSaver = powerSaverActive(context)
        return synchronized(lock) {
            observeBatteryLocked(battery)
            val foregroundMs = accumulatedForegroundMs + foregroundStartedAtMs?.let { started ->
                (nowElapsedMs - started).coerceAtLeast(0L)
            }.orZero()
            val currentImageBytes = imageAllocations.values.sum()
            PerformanceSnapshot(
                startupDurationMs = startupDurationMs,
                frames = frameTimes.snapshot(),
                currentImageBytes = currentImageBytes,
                peakImageBytes = maxOf(peakImageBytes, currentImageBytes),
                imageBudgetBytes = PerformanceBudget.imageBudgetBytes(Runtime.getRuntime().maxMemory()),
                foregroundDurationMs = foregroundMs,
                batteryStartPercent = firstBattery?.percent,
                batteryCurrentPercent = latestBattery?.percent,
                batteryDeltaPercent = comparableBatteryDeltaPercent(
                    startPercent = firstBattery?.percent,
                    endPercent = latestBattery?.percent,
                    chargingStateStable = chargingStateStable,
                ),
                chargingStateStable = chargingStateStable,
                powerSaverActive = powerSaver,
                accessibilityReduceMotion = accessibilityReduceMotion,
                batterySaverMotion = batterySaverMotion,
                effectiveReduceMotion = effectiveReduceMotion,
                motionPolicyChecks = motionPolicyChecks,
                motionPolicyViolations = motionPolicyViolations,
            )
        }
    }

    /** Safe to call from the crash handler; it performs no Android or file work. */
    fun crashSummary(): String = synchronized(lock) {
        val frames = frameTimes.snapshot()
        buildString {
            append("Startup: ")
            append(startupDurationMs?.let { "$it ms" } ?: "not recorded")
            append("; frames: ${frames.frameCount}")
            append("; p95: ${frames.p95UpperBoundMs?.let { "$it ms" } ?: "n/a"}")
            append("; max: ${frames.maxFrameMs?.let { "$it ms" } ?: "n/a"}")
            append("; image peak: $peakImageBytes bytes")
            append("; reduced-motion violations: $motionPolicyViolations")
        }
    }

    private fun observeBatteryLocked(sample: BatterySample?) {
        if (sample == null) return
        if (firstBattery == null) firstBattery = sample
        latestBattery?.let { previous ->
            if (previous.charging != sample.charging) chargingStateStable = false
        }
        latestBattery = sample
    }

    private fun readBattery(context: Context): BatterySample? = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return null
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return null
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        BatterySample(
            percent = ((level * 100.0) / scale).toInt().coerceIn(0, 100),
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL,
        )
    }.getOrNull()

    private fun powerSaverActive(context: Context): Boolean = runCatching {
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
    }.getOrDefault(false)

    private fun Long?.orZero(): Long = this ?: 0L

    private data class BatterySample(val percent: Int, val charging: Boolean)
}

internal data class PerformanceSnapshot(
    val startupDurationMs: Long?,
    val frames: FrameTimeSummary,
    val currentImageBytes: Long,
    val peakImageBytes: Long,
    val imageBudgetBytes: Long,
    val foregroundDurationMs: Long,
    val batteryStartPercent: Int?,
    val batteryCurrentPercent: Int?,
    val batteryDeltaPercent: Int?,
    val chargingStateStable: Boolean,
    val powerSaverActive: Boolean,
    val accessibilityReduceMotion: Boolean,
    val batterySaverMotion: Boolean,
    val effectiveReduceMotion: Boolean,
    val motionPolicyChecks: Long,
    val motionPolicyViolations: Long,
) {
    val startupWithinBudget: Boolean?
        get() = PerformanceBudget.startupWithinBudget(startupDurationMs)
    val framesWithinBudget: Boolean?
        get() = PerformanceBudget.framesWithinBudget(frames)
    val imagesWithinBudget: Boolean
        get() = peakImageBytes <= imageBudgetBytes
    val motionCompliant: Boolean
        get() = motionPolicyViolations == 0L &&
            (!(accessibilityReduceMotion || batterySaverMotion) || effectiveReduceMotion)

    fun asText(): String = buildString {
        appendLine("NAZO PERFORMANCE REPORT")
        appendLine("Startup: ${startupDurationMs?.let { "$it ms" } ?: "not recorded"} " +
            "(target ≤ ${PerformanceBudget.STARTUP_TARGET_MS} ms)")
        appendLine(
            "Frames: ${frames.frameCount}; p95 ${frames.p95UpperBoundMs?.let { "$it ms" } ?: "n/a"}; " +
                "max ${frames.maxFrameMs?.let { "$it ms" } ?: "n/a"}; " +
                "slow ${String.format(Locale.ROOT, "%.1f", frames.slowFramePercent)}%; " +
                "frozen ${frames.frozenFrameCount}; dropped reports ${frames.droppedMetricReports}"
        )
        appendLine(
            "Image memory: current ${formatBytes(currentImageBytes)}; peak ${formatBytes(peakImageBytes)}; " +
                "budget ${formatBytes(imageBudgetBytes)}"
        )
        appendLine(
            "Foreground: ${formatDuration(foregroundDurationMs)}; battery " +
                "${batteryStartPercent?.let { "$it%" } ?: "n/a"} → " +
                "${batteryCurrentPercent?.let { "$it%" } ?: "n/a"}; " +
                "comparable delta ${batteryDeltaPercent?.let { if (it > 0) "+$it%" else "$it%" } ?: "n/a"}; " +
                "power saver ${if (powerSaverActive) "on" else "off"}"
        )
        appendLine(
            "Motion: accessibility reduction ${if (accessibilityReduceMotion) "requested" else "not requested"}; " +
                "battery reduction ${if (batterySaverMotion) "requested" else "not requested"}; " +
                "effective reduction ${if (effectiveReduceMotion) "on" else "off"}; " +
                "checks $motionPolicyChecks; violations $motionPolicyViolations"
        )
        appendLine()
        append("All values are process-local and stay on this device. Battery change is device-level context, not app attribution.")
    }

    companion object {
        fun formatBytes(bytes: Long): String = String.format(
            Locale.ROOT,
            "%.1f MiB",
            bytes.coerceAtLeast(0L) / (1024.0 * 1024.0),
        )

        fun formatDuration(durationMs: Long): String {
            val totalSeconds = durationMs.coerceAtLeast(0L) / 1_000L
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return if (minutes == 0L) "${seconds}s" else "${minutes}m ${seconds}s"
        }
    }
}
