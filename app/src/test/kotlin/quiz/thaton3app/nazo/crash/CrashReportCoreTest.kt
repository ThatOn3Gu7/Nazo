package quiz.thaton3app.nazo.crash

import java.nio.file.Files
import java.util.zip.ZipFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashReportCoreTest {

    private fun report(
        message: String? = "Something failed",
        stackTrace: String = "java.lang.IllegalStateException: Something failed\n\tat Nazo.test(Nazo.kt:1)",
        breadcrumbs: List<String> = listOf("2026-11-04T10:00:00Z · Main activity created"),
    ) = CrashReportData(
        reportId = "1000-12-1",
        occurredAtEpochMillis = 1_000L,
        appVersionName = "14.0",
        appVersionCode = 14L,
        workflowBuildSha = "abcdef123456",
        workflowRunId = "12345",
        processName = "quiz.thaton3app.nazo",
        threadName = "main",
        exceptionClass = "java.lang.IllegalStateException",
        exceptionMessage = message,
        stackTrace = stackTrace,
        androidRelease = "14",
        androidApi = 34,
        deviceManufacturer = "Nazo",
        deviceModel = "Test Phone",
        availableMemoryBytes = 42L,
        performanceSummary = "Startup: 900 ms; frames: 120; p95: 16 ms",
        breadcrumbs = breadcrumbs,
    )

    @Test
    fun `formatter records deterministic incident context`() {
        val text = CrashReportFormatter.format(report())

        assertTrue(text.contains("Report ID: 1000-12-1"))
        assertTrue(text.contains("App: 14.0 (14)"))
        assertTrue(text.contains("Exception: java.lang.IllegalStateException"))
        assertTrue(text.contains("Performance: Startup: 900 ms"))
        assertTrue(text.contains("Main activity created"))
        assertTrue(text.contains("does not upload it automatically"))
    }

    @Test
    fun `credential shapes are redacted from message stack and breadcrumbs`() {
        val text = CrashReportFormatter.format(
            report(
                message = "api_key=sk-secretKey123456789 and Authorization: Bearer abcdefghijklmnop",
                stackTrace = "request https://example.test?q=ok&token=my-private-token",
                breadcrumbs = listOf("provider key AIza123456789012345678901234567890"),
            )
        )

        assertFalse(text.contains("sk-secretKey123456789"))
        assertFalse(text.contains("abcdefghijklmnop"))
        assertFalse(text.contains("my-private-token"))
        assertFalse(text.contains("AIza123456789012345678901234567890"))
        assertTrue(text.contains("<redacted>"))
    }

    @Test
    fun `oversized reports are bounded with an explicit marker`() {
        val text = CrashReportFormatter.format(
            report(stackTrace = "x".repeat(CrashReportFormatter.MaxReportCharacters + 10_000))
        )

        assertTrue(text.length < CrashReportFormatter.MaxReportCharacters + 100)
        assertTrue(text.endsWith("characters]\n"))
    }

    @Test
    fun `archive contains exactly the locally generated text report`() {
        val directory = Files.createTempDirectory("nazo-crash-test").toFile()
        try {
            val text = CrashReportFormatter.format(report())
            val archive = CrashArchiveWriter.write(directory, "1000-12-1", text)

            assertTrue(archive.textFile.isFile)
            assertTrue(archive.zipFile.isFile)
            ZipFile(archive.zipFile).use { zip ->
                val entries = zip.entries().asSequence().toList()
                assertEquals(listOf(archive.textFile.name), entries.map { it.name })
                val restored = zip.getInputStream(entries.single()).bufferedReader().readText()
                assertEquals(text, restored)
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}
