package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceCustomPaletteContractTest {
    private val source: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt"),
        ).first(File::isFile).readText()
    }

    @Test
    fun painterPaletteSitsBesideDefaultBeforeBuiltInAccentTray() {
        val accentSection = source.substringAfter("// --- COLOR ACCENTS SECTION ---")
            .substringBefore("// --- LEVEL-UNLOCKED PROFILE TITLES ---")
        val defaultIndex = accentSection.indexOf("ColorAccentCircle(")
        val customIndex = accentSection.indexOf("CustomPaletteAccentCircle(")
        val dividerIndex = accentSection.indexOf("VerticalDivider(")

        assertTrue(defaultIndex >= 0)
        assertTrue(customIndex > defaultIndex)
        assertTrue(dividerIndex > customIndex)
    }

    @Test
    fun studioIsScrollSafeAndInvalidHexCannotBeSaved() {
        val studio = source.substringAfter("// --- EXPERIMENTAL CUSTOM PALETTE STUDIO ---")
            .substringBefore("// --- PROFILE TITLE SHEET ---")

        assertTrue(studio.contains("NazoModalSheet("))
        assertTrue(studio.contains("NazoSheetColumn"))
        assertTrue(studio.contains("invalidColorCount()"))
        assertTrue(studio.contains("customPaletteSurfaceCompatibilityError"))
        assertTrue(studio.contains("enabled = canSave"))
        assertTrue(studio.contains("onAccentChange(CUSTOM_ACCENT_ID)"))
    }
}
