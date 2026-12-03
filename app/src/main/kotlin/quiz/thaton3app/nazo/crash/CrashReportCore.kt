package quiz.thaton3app.nazo.crash

import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal data class CrashReportData(
    val reportId: String,
    val occurredAtEpochMillis: Long,
    val appVersionName: String,
    val appVersionCode: Long,
    val workflowBuildSha: String,
    val workflowRunId: String,
    val processName: String,
    val threadName: String,
    val exceptionClass: String,
    val exceptionMessage: String?,
    val stackTrace: String,
    val androidRelease: String,
    val androidApi: Int,
    val deviceManufacturer: String,
    val deviceModel: String,
    val availableMemoryBytes: Long,
    val breadcrumbs: List<String>,
    val performanceSummary: String = "",
)

internal data class CrashArchive(
    val reportId: String,
    val textFile: File,
    val zipFile: File,
)

/** Redacts common credential shapes before any crash text is written or shared. */
internal object CrashPrivacyRedactor {
    private val bearer = Regex("(?i)\\bBearer\\s+[A-Za-z0-9._~+/=-]{8,}")
    private val assignment = Regex(
        "(?i)\\b(authorization|api[-_ ]?key|access[-_ ]?token|token|secret|password)" +
            "(\\s*[:=]\\s*)[\\\"']?[^\\s\\\"',;&#]+"
    )
    private val queryValue = Regex(
        "(?i)([?&](?:key|api_key|access_token|token|secret)=)[^&#\\s]+"
    )
    private val openAiStyle = Regex("\\bsk-[A-Za-z0-9_-]{12,}\\b")
    private val googleStyle = Regex("\\bAIza[0-9A-Za-z_-]{20,}\\b")

    fun redact(value: String): String = value
        .replace(bearer, "Bearer <redacted>")
        .replace(assignment) { match -> "${match.groupValues[1]}${match.groupValues[2]}<redacted>" }
        .replace(queryValue) { match -> "${match.groupValues[1]}<redacted>" }
        .replace(openAiStyle, "<redacted-key>")
        .replace(googleStyle, "<redacted-key>")
}

internal object CrashReportFormatter {
    const val MaxReportCharacters = 220_000

    fun format(data: CrashReportData): String {
        val raw = buildString {
            appendLine("NAZO CRASH REPORT")
            appendLine("=================")
            appendLine("Report ID: ${data.reportId}")
            appendLine("Time UTC: ${Instant.ofEpochMilli(data.occurredAtEpochMillis)}")
            appendLine("App: ${data.appVersionName} (${data.appVersionCode})")
            if (data.workflowBuildSha.isNotBlank()) {
                appendLine("Workflow build: ${data.workflowBuildSha}")
            }
            if (data.workflowRunId.isNotBlank()) {
                appendLine("Workflow run: ${data.workflowRunId}")
            }
            appendLine("Process: ${data.processName}")
            appendLine("Thread: ${data.threadName}")
            appendLine("Android: ${data.androidRelease} (API ${data.androidApi})")
            appendLine("Device: ${data.deviceManufacturer} ${data.deviceModel}")
            appendLine("Available runtime memory: ${data.availableMemoryBytes} bytes")
            data.performanceSummary.takeIf(String::isNotBlank)?.let { summary ->
                appendLine("Performance: $summary")
            }
            appendLine("Exception: ${data.exceptionClass}")
            data.exceptionMessage?.takeIf(String::isNotBlank)?.let { message ->
                appendLine("Message: $message")
            }
            appendLine()
            appendLine("STACK TRACE")
            appendLine("-----------")
            appendLine(data.stackTrace)
            appendLine()
            appendLine("RECENT APP EVENTS")
            appendLine("-----------------")
            if (data.breadcrumbs.isEmpty()) {
                appendLine("No app events were recorded.")
            } else {
                data.breadcrumbs.forEach { event -> appendLine(event) }
            }
            appendLine()
            appendLine("PRIVACY")
            appendLine("-------")
            appendLine(
                "This report was generated locally. Nazo does not upload it automatically. " +
                    "Common API-key, token, password, and authorization patterns are redacted."
            )
        }
        val redacted = CrashPrivacyRedactor.redact(raw)
        return if (redacted.length <= MaxReportCharacters) {
            redacted
        } else {
            redacted.take(MaxReportCharacters) +
                "\n\n[Report truncated to ${MaxReportCharacters} characters]\n"
        }
    }
}

/** Writes one durable text report plus the user-shareable ZIP with no Android dependency. */
internal object CrashArchiveWriter {
    fun write(directory: File, reportId: String, reportText: String): CrashArchive {
        require(reportId.matches(Regex("[A-Za-z0-9_-]{3,100}"))) { "Invalid crash report id" }
        check(directory.exists() || directory.mkdirs()) { "Unable to create crash report directory" }

        val textFile = File(directory, "nazo-crash-$reportId.txt")
        val zipFile = File(directory, "nazo-crash-$reportId.zip")
        durableWrite(textFile, reportText.toByteArray(Charsets.UTF_8))

        val temporaryZip = File(directory, "${zipFile.name}.tmp")
        runCatching { temporaryZip.delete() }
        FileOutputStream(temporaryZip).use { fileOutput ->
            ZipOutputStream(fileOutput).use { zip ->
                zip.putNextEntry(ZipEntry(textFile.name))
                textFile.inputStream().use { input -> input.copyTo(zip) }
                zip.closeEntry()
                zip.finish()
                zip.flush()
                fileOutput.fd.sync()
            }
        }
        check(temporaryZip.renameTo(zipFile) || temporaryZip.copyTo(zipFile, overwrite = true).let {
            temporaryZip.delete()
            true
        }) { "Unable to finalize crash archive" }
        return CrashArchive(reportId, textFile, zipFile)
    }

    internal fun durableWrite(file: File, bytes: ByteArray) {
        val temporary = File(file.parentFile, "${file.name}.tmp")
        runCatching { temporary.delete() }
        FileOutputStream(temporary).use { output ->
            output.write(bytes)
            output.flush()
            output.fd.sync()
        }
        check(temporary.renameTo(file) || temporary.copyTo(file, overwrite = true).let {
            temporary.delete()
            true
        }) { "Unable to finalize crash report" }
    }
}
