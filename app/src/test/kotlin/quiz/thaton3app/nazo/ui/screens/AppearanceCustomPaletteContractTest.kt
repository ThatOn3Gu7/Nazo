package quiz.thaton3app.nazo.ui.screens

import androidx.compose.ui.graphics.Color
import java.io.File
import org.junit.Assert.assertEquals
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

    @Test
    fun recipeSelectorPreviewAndVisualPickerReuseAppContracts() {
        assertTrue(source.contains("NazoSlidingSegmentedRow("))
        assertTrue(source.contains("AccentPaletteTransitionDurationMs"))
        assertTrue(source.contains("interpolateNazoColors(start, target, value)"))
        assertTrue(source.contains("if (reduceMotion)"))
        assertTrue(source.contains("CustomPaletteColorPickerDialog("))
        assertTrue(source.contains("awaitEachGesture"))
        assertTrue(source.contains("updateFromPosition(change.position)"))
        assertTrue(source.contains("Icons.Outlined.Colorize"))
        assertTrue(source.contains("contentDescription = \"Open visual color picker\""))
        assertTrue(source.contains("CUSTOM_PICKER_ENTRY_COLORS.forEachIndexed"))
        assertTrue(source.contains("CustomPalettePickerTrayEntry("))
        assertTrue(source.indexOf("Icons.Outlined.Colorize") < source.indexOf("CUSTOM_PALETTE_SWATCHES.forEach"))
        assertTrue(source.contains("label = { Text(\"Hex color\") }"))
        assertTrue(source.contains("text = \"COLOR TRAY\""))
    }

    @Test
    fun visualPickerRoundTripsRgbAndFormatsOpaqueHex() {
        listOf(
            Color(0xFFEF4444),
            Color(0xFF14B8A6),
            Color(0xFF3B82F6),
            Color(0xFF18181B),
            Color.White,
            Color.Black,
        ).forEach { color ->
            assertEquals(customPickerHex(color), customPickerHex(customPickerColor(customPickerHsv(color))))
        }
        assertEquals("#7C3AED", customPickerHex(Color(0xFF7C3AED)))
    }

    @Test
    fun visualPickerClampsTouchDerivedComponents() {
        val color = customPickerColor(
            CustomPickerHsv(hue = -60f, saturation = 4f, value = -2f)
        )
        assertEquals("#000000", customPickerHex(color))

        val wrappedRed = customPickerColor(
            CustomPickerHsv(hue = 360f, saturation = 1f, value = 1f)
        )
        assertEquals("#FF0000", customPickerHex(wrappedRed))
    }
}
