package quiz.thaton3app.nazo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_CLOUDS
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BRANCHES
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BRANCHES
import quiz.thaton3app.nazo.ambient.distantStormCloudX
import quiz.thaton3app.nazo.ambient.distantStormFlashStrength
import quiz.thaton3app.nazo.ambient.distantStormUsesRightBolt

class DistantStormTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun cloudBankIsDeterministicShallowAndBoundedToTheUpperEdge() {
        assertEquals(16, DISTANT_STORM_CLOUDS.size)
        assertTrue(DISTANT_STORM_CLOUDS.all { it.yFraction in 0.07f..0.26f })
        assertTrue(DISTANT_STORM_CLOUDS.all { it.radiusFraction in 0.13f..0.19f })
        assertTrue(DISTANT_STORM_CLOUDS.all { it.alpha in 0.13f..0.22f })

        val first = DISTANT_STORM_CLOUDS.map { distantStormCloudX(it, 7.5f) }
        val second = DISTANT_STORM_CLOUDS.map { distantStormCloudX(it, 7.5f) }
        assertEquals(first, second)
        assertTrue(first.all { it in -0.06f..1.06f })
        assertTrue(
            DISTANT_STORM_CLOUDS.indices.any { index ->
                abs(first[index] - DISTANT_STORM_CLOUDS[index].xFraction) > 0.005f
            }
        )
    }

    @Test
    fun lightningIsRareSmoothLocalizedAndAlternatesSides() {
        assertTrue((0..39).all { distantStormFlashStrength(it / 10f) == 0f })
        val samples = (0..600).map { distantStormFlashStrength(it * 0.05f) }
        val activeFraction = samples.count { it > 0.001f }.toFloat() / samples.size
        val largestStep = samples.zipWithNext { before, after -> abs(after - before) }.max()

        assertTrue(samples.all { it in 0f..0.90f })
        assertTrue(samples.max() > 0.87f)
        assertTrue(activeFraction < 0.10f)
        assertTrue(largestStep < 0.38f)
        assertTrue(distantStormUsesRightBolt(4.2f))
        assertFalse(distantStormUsesRightBolt(16.8f))
    }

    @Test
    fun boltGeometryStartsInTheCloudsAndReachesTheBottomInEveryAspectRatio() {
        listOf(DISTANT_STORM_LEFT_BOLT, DISTANT_STORM_RIGHT_BOLT).forEach { bolt ->
            assertEquals(0, bolt.size % 2)
            assertTrue(bolt.size >= 20)
            val xs = bolt.filterIndexed { index, _ -> index % 2 == 0 }
            val ys = bolt.filterIndexed { index, _ -> index % 2 == 1 }
            assertTrue(ys.all { it in 0.08f..1.00f })
            assertTrue(xs.max() - xs.min() < 0.28f)
            assertTrue(ys.first() <= 0.10f)
            assertEquals(1.00f, ys.last(), 0.001f)
            listOf(1080f to 2400f, 2400f to 1080f).forEach { (_, height) ->
                assertEquals(height, ys.last() * height, 0.001f)
            }
        }
        assertTrue(DISTANT_STORM_LEFT_BOLT[0] < 0.30f)
        assertTrue(DISTANT_STORM_RIGHT_BOLT[0] > 0.70f)

        listOf(DISTANT_STORM_LEFT_BRANCHES, DISTANT_STORM_RIGHT_BRANCHES).forEach { branches ->
            assertEquals(3, branches.size)
            assertTrue(branches.all { it.size >= 6 && it.size % 2 == 0 })
            assertTrue(branches.all { points -> points.all { it in 0f..1f } })
        }
    }

    @Test
    fun stormInkSwitchesDirectionForLightAndDarkSurfaces() {
        val light = distantStormPaletteFor(Color.White)
        val dark = distantStormPaletteFor(Color(0xFF101A15))

        assertTrue(light.usesDarkInk)
        assertFalse(dark.usesDarkInk)
        assertTrue(light.cloud.luminance() < dark.cloud.luminance())
        assertTrue(light.lightning.luminance() < dark.lightning.luminance())
    }

    @Test
    fun stormIsAvailableAndEquivalentAcrossEveryAmbientSurface() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")
        val appearance = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt")
        val onboarding = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/onboarding/OnboardingScreen.kt")
        val settings = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/SettingsScreen.kt")
        val widget = source("app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt")
        val preferences = source("app/src/main/kotlin/quiz/thaton3app/nazo/data/settings/ThemePreferences.kt")

        assertTrue(ambient.contains("\"storm\" -> drawDistantStorm("))
        assertTrue(ambient.contains("remember { DistantStormDrawCache() }"))
        assertTrue(appearance.contains("BackgroundEffect(\"storm\", \"Distant Storm\""))
        assertTrue(appearance.contains("\"storm\" ->"))
        assertTrue(onboarding.contains("\"storm\" to \"Distant Storm\""))
        assertTrue(settings.contains("\"storm\", \"thunder\", \"lightning\""))
        assertTrue(widget.contains("\"storm\" -> drawDistantStorm("))
        assertTrue(widget.contains("DISTANT_STORM_RIGHT_BRANCHES"))
        assertTrue(preferences.contains("\"storm\" renders Distant Storm"))
    }

    @Test
    fun liveStormNeverUsesRandomBlurOrAFullScreenFlash() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")
        val renderer = ambient
            .substringAfter("private fun DrawScope.drawDistantStorm(")
            .substringBefore("private fun DrawScope.drawGlowingOrbsStyle(")

        assertTrue(renderer.contains("if (staticFrame) 0.09f"))
        assertTrue(renderer.contains("distantStormFlashStrength(seconds)"))
        assertFalse(renderer.contains("Random("))
        assertFalse(renderer.contains("BlurEffect"))
        assertFalse(renderer.contains("RenderEffect"))
        assertFalse(renderer.contains("drawRect("))
        assertFalse(renderer.contains("Color.White"))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
