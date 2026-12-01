package quiz.thaton3app.nazo.crash

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.performance.PerformanceMonitor
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.time.Instant
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

internal data class StoredCrashReport(
    val id: String,
    val occurredAtEpochMillis: Long,
    val exceptionName: String,
    val message: String?,
    val details: String,
    val zipFile: File?,
)

/** Small bounded process-local trail. It intentionally records no quiz or API payloads. */
internal object CrashBreadcrumbs {
    private const val MaxEntries = 32
    private val entries = ArrayDeque<String>(MaxEntries)

    @Synchronized
    fun record(event: String, nowEpochMillis: Long = System.currentTimeMillis()) {
        val safe = CrashPrivacyRedactor.redact(event.trim()).take(500)
        if (safe.isBlank()) return
        if (entries.size >= MaxEntries) entries.removeFirst()
        entries.addLast("${Instant.ofEpochMilli(nowEpochMillis)} · $safe")
    }

    @Synchronized
    fun snapshot(): List<String> = entries.toList()
}

/** Private on-device report storage. Nothing is uploaded until the user chooses Share. */
internal object CrashReportStore {
    private const val DirectoryName = "crash_reports"
    private const val PendingFileName = "pending_crash"
    private const val MaxStoredReports = 5

    fun capture(context: Context, thread: Thread, throwable: Throwable): CrashArchive? {
        val now = System.currentTimeMillis().coerceAtLeast(1L)
        val reportId = "$now-${Process.myPid()}-${thread.id}"
        val directory = directory(context)
        // Persist a tiny fallback first. Even an OutOfMemoryError may prevent
        // stack formatting, but the next launch can still explain what failed.
        val emergencyText = CrashPrivacyRedactor.redact(
            buildString {
                appendLine("NAZO CRASH REPORT")
                appendLine("Report ID: $reportId")
                appendLine("Time UTC: ${Instant.ofEpochMilli(now)}")
                appendLine("Exception: ${throwable.javaClass.name}")
                throwable.message?.takeIf(String::isNotBlank)?.let { appendLine("Message: $it") }
                appendLine()
                appendLine("The complete report could not be generated. Recovery Mode is still available.")
            }
        )
        val emergencyArchive = runCatching {
            CrashArchiveWriter.write(directory, reportId, emergencyText).also {
                CrashArchiveWriter.durableWrite(
                    File(directory, PendingFileName),
                    reportId.toByteArray(Charsets.UTF_8),
                )
            }
        }.getOrNull() ?: return null

        val completeArchive = runCatching {
            val packageInfo = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0)
            }.getOrNull()
            val stackTrace = StringWriter().also { writer ->
                throwable.printStackTrace(PrintWriter(writer))
            }.toString()
            val runtime = Runtime.getRuntime()
            val data = CrashReportData(
                reportId = reportId,
                occurredAtEpochMillis = now,
                appVersionName = packageInfo?.versionName ?: BuildConfig.VERSION_NAME,
                appVersionCode = if (Build.VERSION.SDK_INT >= 28) {
                    packageInfo?.longVersionCode ?: BuildConfig.VERSION_CODE.toLong()
                } else {
                    @Suppress("DEPRECATION")
                    (packageInfo?.versionCode ?: BuildConfig.VERSION_CODE).toLong()
                },
                workflowBuildSha = BuildConfig.WORKFLOW_BUILD_SHA,
                workflowRunId = BuildConfig.WORKFLOW_BUILD_RUN_ID,
                processName = currentProcessName(),
                threadName = thread.name,
                exceptionClass = throwable.javaClass.name,
                exceptionMessage = throwable.message,
                stackTrace = stackTrace,
                androidRelease = Build.VERSION.RELEASE ?: "Unknown",
                androidApi = Build.VERSION.SDK_INT,
                deviceManufacturer = Build.MANUFACTURER ?: "Unknown",
                deviceModel = Build.MODEL ?: "Unknown",
                availableMemoryBytes = (runtime.maxMemory() - runtime.totalMemory() + runtime.freeMemory())
                    .coerceAtLeast(0L),
                performanceSummary = PerformanceMonitor.crashSummary(),
                breadcrumbs = CrashBreadcrumbs.snapshot(),
            )
            CrashArchiveWriter.write(
                directory = directory,
                reportId = reportId,
                reportText = CrashReportFormatter.format(data),
            )
        }.getOrDefault(emergencyArchive)
        prune(directory, keepId = reportId)
        return completeArchive
    }

    fun hasPending(context: Context): Boolean = pendingId(context) != null

    fun loadPending(context: Context, preferredId: String? = null): StoredCrashReport? {
        val id = preferredId?.takeIf(::validId) ?: pendingId(context) ?: return null
        return load(context, id)
    }

    fun acknowledge(context: Context, reportId: String?) {
        val pending = pendingId(context) ?: return
        if (reportId == null || reportId == pending) {
            File(directory(context), PendingFileName).delete()
        }
    }

    private fun load(context: Context, reportId: String): StoredCrashReport? = runCatching {
        val directory = directory(context)
        val textFile = File(directory, "nazo-crash-$reportId.txt")
        if (!textFile.isFile) return null
        val details = textFile.readText(Charsets.UTF_8)
            .take(CrashReportFormatter.MaxReportCharacters + 1_000)
        val exceptionName = details.lineSequence()
            .firstOrNull { it.startsWith("Exception: ") }
            ?.removePrefix("Exception: ")
            ?.substringAfterLast('.')
            ?.takeIf(String::isNotBlank)
            ?: "Unexpected error"
        val message = details.lineSequence()
            .firstOrNull { it.startsWith("Message: ") }
            ?.removePrefix("Message: ")
            ?.takeIf(String::isNotBlank)
        val occurredAt = reportId.substringBefore('-').toLongOrNull()
            ?: textFile.lastModified().coerceAtLeast(1L)
        StoredCrashReport(
            id = reportId,
            occurredAtEpochMillis = occurredAt,
            exceptionName = exceptionName,
            message = message,
            details = details,
            zipFile = File(directory, "nazo-crash-$reportId.zip").takeIf(File::isFile),
        )
    }.getOrNull()

    private fun pendingId(context: Context): String? = runCatching {
        File(directory(context), PendingFileName)
            .takeIf(File::isFile)
            ?.readText(Charsets.UTF_8)
            ?.trim()
            ?.takeIf(::validId)
    }.getOrNull()

    private fun directory(context: Context): File = File(context.filesDir, DirectoryName)

    private fun validId(value: String): Boolean =
        value.matches(Regex("[A-Za-z0-9_-]{3,100}"))

    private fun prune(directory: File, keepId: String) {
        val reportTexts = directory.listFiles()
            ?.filter { it.isFile && it.name.startsWith("nazo-crash-") && it.extension == "txt" }
            ?.sortedByDescending(File::lastModified)
            .orEmpty()
        reportTexts.drop(MaxStoredReports).forEach { text ->
            val id = text.name.removePrefix("nazo-crash-").removeSuffix(".txt")
            if (id != keepId) {
                text.delete()
                File(directory, "nazo-crash-$id.zip").delete()
            }
        }
    }
}

/** Installs the process-wide uncaught exception bridge and opens the isolated recovery UI. */
internal object CrashReporter {
    private val installed = AtomicBoolean(false)
    private val handlingCrash = AtomicBoolean(false)

    fun install(context: Context) {
        if (!installed.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            if (handlingCrash.compareAndSet(false, true)) {
                val archive = runCatching {
                    CrashReportStore.capture(appContext, thread, throwable)
                }.getOrNull()
                runCatching {
                    appContext.startActivity(
                        Intent(appContext, CrashRecoveryActivity::class.java)
                            .putExtra(CrashRecoveryActivity.ExtraReportId, archive?.reportId)
                            .addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                            )
                    )
                }
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable)
            } else {
                Process.killProcess(Process.myPid())
                exitProcess(10)
            }
        }
    }

    fun note(event: String) = CrashBreadcrumbs.record(event)

    fun triggerIntentionalTestCrash(): Nothing {
        note("Intentional crash-recovery test requested from About")
        throw IllegalStateException(
            "Intentional Nazo crash-recovery test. This exception verifies the local crash screen."
        )
    }

    fun isRecoveryProcess(): Boolean = currentProcessName().endsWith(RecoveryProcessSuffix)

    private const val RecoveryProcessSuffix = ":crash_recovery"
}

internal fun currentProcessName(): String = if (Build.VERSION.SDK_INT >= 28) {
    Application.getProcessName()
} else {
    runCatching {
        File("/proc/self/cmdline").readText().trimEnd('\u0000')
    }.getOrDefault("")
}
