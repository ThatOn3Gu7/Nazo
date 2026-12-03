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
    private val aboutSource: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AboutScreen.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AboutScreen.kt"),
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
        assertFalse(source.contains("APP STOPPED · REPORT"))
    }

    @Test
    fun `recovery appearance follows saved light dark and system modes`() {
        assertFalse(recoveryUsesDarkTheme(themeMode = "light", systemDark = true))
        assertTrue(recoveryUsesDarkTheme(themeMode = "dark", systemDark = false))
        assertFalse(recoveryUsesDarkTheme(themeMode = "system", systemDark = false))
        assertTrue(recoveryUsesDarkTheme(themeMode = "system", systemDark = true))

        assertTrue(source.contains("ThemePreferences(this)"))
        assertTrue(source.contains("decodeCustomPaletteSet("))
        assertTrue(source.contains("customPalette = customPalette"))
        assertTrue(source.contains("lightColorScheme("))
        assertTrue(source.contains("darkColorScheme("))
    }

    @Test
    fun `about no longer exposes the destructive recovery test entry`() {
        assertFalse(aboutSource.contains("Test crash recovery"))
        assertFalse(aboutSource.contains("triggerIntentionalTestCrash"))
        assertTrue(source.contains("CrashRecoveryScreen("))
        assertTrue(source.contains("RecoveryActionDock("))
    }

    @Test
    fun `restart and close share the primary row above optional zip sharing`() {
        val actionDock = source.substringAfter("private fun RecoveryActionDock(")
        val restartIndex = actionDock.indexOf("\"Restart\"")
        val closeIndex = actionDock.indexOf("Text(\"Close app\"")
        val shareIndex = actionDock.indexOf("Text(\"Share crash report (.zip)\")")

        assertTrue(actionDock.contains("Row("))
        assertFalse(actionDock.contains("Choose what happens next"))
        assertTrue(restartIndex >= 0)
        assertTrue(closeIndex > restartIndex)
        assertTrue(shareIndex > closeIndex)
        assertTrue(source.contains("RecoveryTopBar()"))
        assertTrue(source.contains("Text(\"Copy report\")"))
        assertTrue(source.contains("Nothing is uploaded automatically"))
    }
}
