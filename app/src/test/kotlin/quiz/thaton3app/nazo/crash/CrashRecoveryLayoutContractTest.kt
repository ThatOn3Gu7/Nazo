package quiz.thaton3app.nazo.crash

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the report-first hierarchy that is easy to regress during visual polish. */
class CrashRecoveryLayoutContractTest {
    private val source: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/crash/CrashRecoveryActivity.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/crash/CrashRecoveryActivity.kt"),
        ).first(File::isFile).readText()
    }

    @Test
    fun `complete crash report is in the primary reading flow without a disclosure gate`() {
        assertTrue(source.contains("CrashReportPanel("))
        assertTrue(source.contains("val reportText = report?.details"))
        assertTrue(source.contains("text = reportText"))
        assertTrue(source.contains("SelectionContainer"))
        assertFalse(source.contains("detailsExpanded"))
        assertFalse(source.contains("Tap to inspect"))
    }

    @Test
    fun `recovery actions preserve restart share copy and close hierarchy`() {
        assertTrue(source.contains("RecoveryTopBar(onClose = onClose)"))
        assertTrue(source.contains("Text(\"Copy report\")"))
        assertTrue(source.contains("Text(\"Share crash report (.zip)\")"))
        assertTrue(source.contains("\"Restart Nazo\""))
        assertTrue(source.contains("containerColor = CrashAccent"))
        assertTrue(source.contains("Nothing is uploaded automatically"))
    }
}
