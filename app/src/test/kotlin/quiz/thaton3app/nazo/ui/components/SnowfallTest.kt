package quiz.thaton3app.nazo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ambient.SNOWFLAKE_GEOMETRIES

class SnowfallTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun snowflakeGeometryIsCachedBoundedAndVisiblyVaried() {
        assertEquals(listOf("classic", "crystal", "needle"), SNOWFLAKE_GEOMETRIES.map { it.name })
        assertEquals(
            SNOWFLAKE_GEOMETRIES.size,
            SNOWFLAKE_GEOMETRIES.map { it.segments.contentHashCode() }.toSet().size,
        )
        SNOWFLAKE_GEOMETRIES.forEach { geometry ->
            assertTrue(geometry.segments.isNotEmpty())
            assertEquals(0, geometry.segments.size % 4)
            assertTrue(geometry.segments.all { abs(it) <= 1.01f })
        }
    }

    @Test
    fun paletteUsesIcyContrastOnLightSurfacesAndWhiteSnowOnDarkSurfaces() {
        val light = snowPaletteFor(Color.White)
        val dark = snowPaletteFor(Color(0xFF101A15))

        assertTrue(light.usesDarkInk)
        assertFalse(dark.usesDarkInk)
        assertTrue(light.core.luminance() < 0.25f)
        assertTrue(dark.core.luminance() > 0.85f)
        assertTrue(light.baseAlpha > dark.baseAlpha)
        assertTrue(light.depthAlpha >= dark.depthAlpha)
    }

    @Test
    fun snowfallUsesAChangingSharedBreeze() {
        val displacements = (0..30).map { snowWindDisplacement(it * 0.4f) }
        val steps = displacements.zipWithNext { before, after -> after - before }

        assertTrue(steps.max() - steps.min() > 0.002f)
        assertTrue(abs(snowWindDisplacement(2f) - snowWindDisplacement(0f)) > 0.015f)
    }

    @Test
    fun deterministicScheduleStaggersEntryAndBoundsEveryRestingEcho() {
        val first = buildSnowflakes()
        val second = buildSnowflakes()
        val entryOrder = first.sortedBy { it.entryDelay }
        val streamWindow = entryOrder.minOf { it.lifetime } - 0.45f

        assertEquals(first, second)
        assertEquals(34, first.size)
        assertEquals(0f, entryOrder.first().entryDelay, 0f)
        assertEquals(streamWindow, entryOrder.last().entryDelay, 0.0001f)
        assertTrue(entryOrder.zipWithNext().all { (before, after) -> after.entryDelay > before.entryDelay })
        assertTrue(first.all { it.settleDuration >= 5.2f && it.settleDuration <= 8.41f })
        assertTrue(first.all { it.settleLayer in 0..3 })
        assertTrue(first.map { it.shapeIndex }.toSet().size == SNOWFLAKE_GEOMETRIES.size)
        assertTrue(first.all { it.staticProgress in 0.06f..0.94f })
        assertTrue(first.map { it.staticProgress }.toSet().size > 28)
    }

    @Test
    fun snowIsAvailableAndEquivalentAcrossEveryAmbientSurface() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")
        val appearance = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt")
        val onboarding = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/onboarding/OnboardingScreen.kt")
        val settings = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/SettingsScreen.kt")
        val widget = source("app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt")

        assertTrue(ambient.contains("\"snow\" -> drawSnowfall("))
        assertTrue(ambient.contains("Array(SNOWFLAKE_GEOMETRIES.size)"))
        assertTrue(appearance.contains("BackgroundEffect(\"snow\", \"Snowfall\""))
        assertTrue(appearance.contains("PREVIEW_SNOW_PATHS = Array(SNOWFLAKE_GEOMETRIES.size)"))
        assertTrue(appearance.contains("snowPaletteFor(previewSurface)"))
        assertTrue(ambient.contains("snowPaletteFor(ambientSurface)"))
        assertTrue(onboarding.contains("\"snow\" to \"Snowfall\""))
        assertTrue(settings.contains("\"sakura rain\", \"cherry blossom\", \"snow\""))
        assertTrue(widget.contains("\"snow\" -> drawSnow("))
        assertTrue(widget.contains("Array(SNOWFLAKE_GEOMETRIES.size)"))
    }

    @Test
    fun landingEchoesAreBoundedFadeOutAndDoNotMutateParticleState() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")

        assertTrue(ambient.contains("internal data class Snowflake("))
        assertTrue(ambient.contains("!staticFrame && cycle > 0 -> age"))
        assertTrue(ambient.contains("alpha = alpha * remaining * remaining"))
        assertFalse(ambient.contains("val settledCount = (n / 5).coerceAtLeast(2)"))
        assertTrue(ambient.contains("SNOW_STREAM_OVERLAP_SECONDS"))
        assertTrue(ambient.contains("flake.copy(entryDelay = delay)"))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
