package quiz.thaton3app.nazo.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditsProjectsTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun leadDeveloperHighlightsUseTheRequestedCurrentProjects() {
        assertEquals(
            listOf("TwinPane", "Shouze", "ShakeIT", "ghapk"),
            LEAD_DEVELOPER_PROJECTS.map { it.title },
        )
        assertTrue(LEAD_DEVELOPER_PROJECTS.all { it.detail.isNotBlank() })
    }

    @Test
    fun archivedAndExcludedProjectsAreNotListed() {
        val titles = LEAD_DEVELOPER_PROJECTS.map { it.title }.toSet()
        assertFalse("ProjectR" in titles)
        assertFalse("UtilityKit" in titles)
        assertFalse("MindRelay" in titles)
    }

    @Test
    fun festiveGarlandStaysShallowSymmetricAndInsideTheCardHeader() {
        val baubles = LEAD_DEVELOPER_GARLAND_BAUBLES
        assertEquals(4, baubles.size)
        baubles.indices.forEach { index ->
            assertEquals(
                baubles[index].xFraction,
                1f - baubles[baubles.lastIndex - index].xFraction,
                0.0001f,
            )
        }
        assertTrue(baubles.all { it.xFraction in 0.1f..0.9f })
        assertTrue(baubles.all { it.dropFraction <= 0.24f })
        assertTrue(baubles.all { it.radiusFraction <= 0.055f })

        val curve = (0..20).map { leadDeveloperGarlandY(it / 20f) }
        assertTrue(curve.all { it in 0.08f..0.30f })
        assertTrue(curve[10] > curve.first())
    }

    @Test
    fun festiveInkUsesDarkerValuesOnLightCards() {
        val light = leadDeveloperGarlandPaletteFor(Color.White)
        val dark = leadDeveloperGarlandPaletteFor(Color(0xFF101A15))

        assertTrue(light.usesDarkInk)
        assertFalse(dark.usesDarkInk)
        assertTrue(light.pine.luminance() < dark.pine.luminance())
        assertTrue(light.berry.luminance() < dark.berry.luminance())
        assertTrue(light.gold.luminance() < dark.gold.luminance())
    }

    @Test
    fun decorationIsScopedToLeadDeveloperCardNotAmbientBackgrounds() {
        val credits = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/CreditsScreen.kt")
        val appearance = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt")
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")
        val onboarding = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/onboarding/OnboardingScreen.kt")
        val widget = source("app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt")

        val leadCard = credits
            .substringAfter("private fun LeadDeveloperCard(")
            .substringBefore("private fun LeadDeveloperHolidayGarland(")
        assertTrue(leadCard.contains("LeadDeveloperHolidayGarland("))
        assertTrue(credits.contains("drawLeadDeveloperBell("))
        assertFalse(appearance.contains("BackgroundEffect(\"christmas\""))
        assertFalse(ambient.contains("\"christmas\" ->"))
        assertFalse(onboarding.contains("\"christmas\" to"))
        assertFalse(widget.contains("\"christmas\" ->"))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
