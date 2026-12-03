package quiz.thaton3app.nazo.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomPaletteTest {

    @Test
    fun hexInputAcceptsFriendlyFormsAndRejectsAmbiguousAlpha() {
        assertEquals("#AABBCC", normalizeCustomHex(" abc "))
        assertEquals("#12A4EF", normalizeCustomHex("12a4ef"))
        assertNull(normalizeCustomHex("#12"))
        assertNull(normalizeCustomHex("#12345678"))
        assertNull(normalizeCustomHex("purple"))
        assertEquals("Enter a color.", customHexInputError(""))
        assertNull(customHexInputError("#0F8"))
    }

    @Test
    fun editorRoleUpdatesAreIsolatedAndPersistenceRejectsCorruption() {
        val changed = DefaultCustomPaletteSet.light.withColor(CustomPaletteRole.Accent, "#123")
        assertEquals("#123", changed.accent)
        assertEquals(DefaultCustomPaletteSet.light.background, changed.background)

        val encoded = encodeCustomPalette(changed)
        assertEquals("#112233", decodeCustomPalette(encoded, DefaultCustomPaletteSet.light).accent)
        assertEquals(
            DefaultCustomPaletteSet.light,
            decodeCustomPalette("#FFFFFF|broken", DefaultCustomPaletteSet.light),
        )
        assertEquals(
            DefaultCustomPaletteSet.light,
            decodeCustomPalette(
                "#112233|#FFFFFF|#000000|#111111|#228855|#CC3344",
                DefaultCustomPaletteSet.light,
            ),
        )
    }

    @Test
    fun invalidDraftsRemainVisibleButCannotBecomeSavedPalettes() {
        val draft = DefaultCustomPaletteSet.copy(
            dark = DefaultCustomPaletteSet.dark.withColor(CustomPaletteRole.Surface, "#NOPE")
        )
        assertEquals(1, draft.invalidColorCount())
        assertNull(draft.dark.normalizedOrNull())
        assertEquals(
            DefaultCustomPaletteSet.dark.surface,
            draft.dark.normalizedWithFallback(DefaultCustomPaletteSet.dark).surface,
        )
    }

    @Test
    fun oppositeCanvasAndCardExtremesAreRejectedWithActionableCopy() {
        val impossible = DefaultCustomPaletteSet.light.copy(
            background = "#FFFFFF",
            surface = "#000000",
        )
        val compatible = DefaultCustomPaletteSet.light.copy(
            background = "#FFFFFF",
            surface = "#F1F5F9",
        )

        assertEquals(
            "Canvas and Cards need a shared light or dark direction so Ink stays readable.",
            customPaletteSurfaceCompatibilityError(impossible),
        )
        assertNull(customPaletteSurfaceCompatibilityError(compatible))
    }

    @Test
    fun customPaletteKeepsTextAndControlsReadableInBothModes() {
        val failures = mutableListOf<String>()
        listOf(false, true).forEach { dark ->
            val palette = resolveAccent(
                id = CUSTOM_ACCENT_ID,
                dark = dark,
                customPalette = DefaultCustomPaletteSet,
            )
            val mode = if (dark) "dark" else "light"
            listOf(
                palette.background,
                palette.surface,
                palette.surfaceVariant,
                palette.navBar,
            ).forEach { backdrop ->
                if (contrastRatio(palette.textPrimary, backdrop) < 4.5f) {
                    failures += "$mode primary text"
                }
                if (contrastRatio(palette.primary, backdrop) < 3f) {
                    failures += "$mode control"
                }
            }
            if (contrastRatio(palette.onPrimary, palette.primary) < 4.5f) {
                failures += "$mode button label"
            }
            if (contrastRatio(palette.success, palette.successBg) < 4.5f) {
                failures += "$mode success"
            }
            if (contrastRatio(palette.error, palette.errorBg) < 4.5f) {
                failures += "$mode error"
            }
        }
        assertTrue("custom palette contrast failures: ${failures.joinToString()}", failures.isEmpty())
    }

    @Test
    fun accessibilityHighContrastAlsoAppliesToCustomRecipes() {
        listOf(false, true).forEach { dark ->
            val palette = resolveAccent(
                id = CUSTOM_ACCENT_ID,
                dark = dark,
                highContrast = true,
                customPalette = DefaultCustomPaletteSet,
            )
            assertTrue(contrastRatio(palette.textPrimary, palette.background) >= 7f)
            assertTrue(contrastRatio(palette.textPrimary, palette.surface) >= 7f)
            assertTrue(contrastRatio(palette.onPrimary, palette.primary) >= 7f)
            assertTrue(contrastRatio(palette.primary, palette.background) >= 4.5f)
        }
    }

    @Test
    fun extremeCustomInputsAreCorrectedRatherThanCrashing() {
        val white = CustomPaletteSpec("#FFF", "#FFF", "#FFF", "#FFF", "#FFF", "#FFF")
        val black = CustomPaletteSpec("#000", "#000", "#000", "#000", "#000", "#000")
        val custom = CustomPaletteSet(light = white, dark = black)

        val light = resolveAccent(CUSTOM_ACCENT_ID, false, customPalette = custom)
        val dark = resolveAccent(CUSTOM_ACCENT_ID, true, customPalette = custom)
        assertTrue(contrastRatio(light.textPrimary, light.background) >= 4.5f)
        assertTrue(contrastRatio(light.onPrimary, light.primary) >= 4.5f)
        assertTrue(contrastRatio(dark.textPrimary, dark.background) >= 4.5f)
        assertTrue(contrastRatio(dark.onPrimary, dark.primary) >= 4.5f)
        assertTrue(customHexColorOrNull("#123456") != Color.Transparent)
    }

    @Test
    fun customAccentHasAnExplicitDisplayName() {
        assertEquals("Custom palette", customPaletteDisplayName(CUSTOM_ACCENT_ID))
        assertEquals("Mint Green", customPaletteDisplayName("missing"))
    }
}
