package quiz.thaton3app.nazo.performance

import kotlin.math.ceil

/** Explicit local budgets used by the live report and deterministic tests. */
internal object PerformanceBudget {
    const val STARTUP_TARGET_MS = 2_000L
    const val FRAME_TARGET_MS = 32L
    const val FROZEN_FRAME_MS = 700L
    const val MIN_FRAME_SAMPLE = 60L
    const val MAX_SLOW_FRAME_PERCENT = 10.0

    private const val MIB = 1024L * 1024L
    private const val MIN_IMAGE_BUDGET_BYTES = 16L * MIB
    private const val MAX_IMAGE_BUDGET_BYTES = 64L * MIB

    fun imageBudgetBytes(maxHeapBytes: Long): Long =
        (maxHeapBytes.coerceAtLeast(0L) / 5L)
            .coerceIn(MIN_IMAGE_BUDGET_BYTES, MAX_IMAGE_BUDGET_BYTES)

    fun startupWithinBudget(durationMs: Long?): Boolean? = durationMs?.let {
        it in 0L..STARTUP_TARGET_MS
    }

    fun framesWithinBudget(summary: FrameTimeSummary): Boolean? {
        if (summary.frameCount < MIN_FRAME_SAMPLE) return null
        val p95 = summary.p95UpperBoundMs ?: return null
        return p95 <= FRAME_TARGET_MS &&
            summary.slowFramePercent <= MAX_SLOW_FRAME_PERCENT &&
            summary.frozenFrameCount == 0L
    }
}

internal data class FrameTimeSummary(
    val frameCount: Long,
    val p95UpperBoundMs: Long?,
    val maxFrameMs: Long?,
    val slowFrameCount: Long,
    val frozenFrameCount: Long,
    val droppedMetricReports: Long,
) {
    val slowFramePercent: Double
        get() = if (frameCount == 0L) 0.0 else slowFrameCount * 100.0 / frameCount
}

/**
 * Bounded histogram: frame metrics never retain per-frame timestamps or payloads.
 * The p95 result is the upper bound of its bucket, which is sufficient for the
 * 32 ms budget while keeping collection allocation-free after construction.
 */
internal class FrameTimeAccumulator {
    private val upperBoundsMs = longArrayOf(8L, 16L, 24L, 32L, 50L, 100L, 250L, 700L, Long.MAX_VALUE)
    private val buckets = LongArray(upperBoundsMs.size)
    private var frameCount = 0L
    private var maxFrameMs: Long? = null
    private var slowFrameCount = 0L
    private var frozenFrameCount = 0L
    private var droppedMetricReports = 0L

    @Synchronized
    fun record(durationNanos: Long, droppedReports: Int = 0) {
        if (durationNanos <= 0L) return
        val durationMs = ceil(durationNanos / 1_000_000.0).toLong().coerceAtLeast(1L)
        val bucket = upperBoundsMs.indexOfFirst { durationMs <= it }
            .takeIf { it >= 0 }
            ?: upperBoundsMs.lastIndex
        buckets[bucket]++
        frameCount++
        maxFrameMs = maxOf(maxFrameMs ?: 0L, durationMs)
        if (durationMs > PerformanceBudget.FRAME_TARGET_MS) slowFrameCount++
        if (durationMs > PerformanceBudget.FROZEN_FRAME_MS) frozenFrameCount++
        droppedMetricReports += droppedReports.coerceAtLeast(0).toLong()
    }

    @Synchronized
    fun snapshot(): FrameTimeSummary {
        val target = if (frameCount == 0L) 0L else ceil(frameCount * 0.95).toLong()
        var cumulative = 0L
        var p95: Long? = null
        if (target > 0L) {
            buckets.forEachIndexed { index, count ->
                cumulative += count
                if (p95 == null && cumulative >= target) {
                    p95 = upperBoundsMs[index].takeUnless { it == Long.MAX_VALUE }
                        ?: maxFrameMs
                }
            }
        }
        return FrameTimeSummary(
            frameCount = frameCount,
            p95UpperBoundMs = p95,
            maxFrameMs = maxFrameMs,
            slowFrameCount = slowFrameCount,
            frozenFrameCount = frozenFrameCount,
            droppedMetricReports = droppedMetricReports,
        )
    }
}

internal data class MotionBudgetDecision(
    val reduceMotion: Boolean,
    val accessibilityRequested: Boolean,
    val batterySaverRequested: Boolean,
) {
    val compliant: Boolean
        get() = (!accessibilityRequested && !batterySaverRequested) || reduceMotion
}

internal fun motionBudgetDecision(
    accessibilityRequested: Boolean,
    batterySaverActive: Boolean,
): MotionBudgetDecision = MotionBudgetDecision(
    reduceMotion = accessibilityRequested || batterySaverActive,
    accessibilityRequested = accessibilityRequested,
    batterySaverRequested = batterySaverActive,
)

/** Device-level battery change is context only; it is never attributed solely to Nazo. */
internal fun comparableBatteryDeltaPercent(
    startPercent: Int?,
    endPercent: Int?,
    chargingStateStable: Boolean,
): Int? = if (
    startPercent != null &&
    endPercent != null &&
    startPercent in 0..100 &&
    endPercent in 0..100 &&
    chargingStateStable
) {
    endPercent - startPercent
} else {
    null
}
