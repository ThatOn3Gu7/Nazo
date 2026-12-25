package quiz.thaton3app.nazo.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ambient.nearbySakuraGlow

class AmbientGlowTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun sakuraGlowIsReservedForTheNearestDepthLayer() {
        assertEquals(0f, nearbySakuraGlow(0.20f), 0f)
        assertEquals(0f, nearbySakuraGlow(0.58f), 0f)
        assertEquals(0.5f, nearbySakuraGlow(0.79f), 0.0001f)
        assertEquals(1f, nearbySakuraGlow(1f), 0f)
        assertEquals(1f, nearbySakuraGlow(1.4f), 0f)
    }

    @Test
    fun liveRendererCachesGeometryStrokesAndUsesOnlyLowAlphaHalos() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")

        assertTrue(ambient.contains("var glowStroke: Stroke = Stroke()"))
        assertTrue(ambient.contains("glowStroke = Stroke(width = coreWidth * 2.6f"))
        assertTrue(ambient.contains("val outerGlowStroke = Stroke(width = 0.30f"))
        assertTrue(ambient.contains("val outerGlowStroke = Stroke(width = 0.32f"))
        assertTrue(ambient.contains("alpha = color.alpha * 0.30f"))
        assertTrue(ambient.contains("alpha * proximity * 0.07f"))
        assertTrue(ambient.contains("alpha * proximity * 0.11f"))
        assertTrue(ambient.contains("0.035f * fadeIn * master"))
        assertTrue(ambient.contains("0.080f * fadeIn * master"))
        assertFalse(ambient.contains("BlurEffect"))
        assertFalse(ambient.contains("RenderEffect"))
    }

    @Test
    fun previewAndWidgetKeepGlowArtworkInSync() {
        val appearance = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt")
        val widget = source("app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt")

        assertTrue(appearance.contains("PREVIEW_SHAPE_GLOW_STROKE"))
        assertTrue(appearance.contains("PREVIEW_SAKURA_OUTER_GLOW_STROKE"))
        assertTrue(appearance.contains("PREVIEW_SNOW_OUTER_GLOW_STROKE"))
        assertTrue(appearance.contains("nearbySakuraGlow(depth)"))
        assertTrue(widget.contains("glowPaint.strokeWidth = paint.strokeWidth * 2.6f"))
        assertTrue(widget.contains("nearbySakuraGlow(depth)"))
        assertTrue(widget.contains("canvas.drawPath(path, outerGlowPaint)"))
        assertTrue(widget.contains("shader = RadialGradient("))
    }

    @Test
    fun constellationRendererRemainsUnchangedByGlowPolish() {
        val ambient = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt")
        val constellation = ambient
            .substringAfter("private fun DrawScope.drawConstellationWeb(")
            .substringBefore("internal fun sakuraFallDistance(")

        assertFalse(constellation.contains("GlowStroke"))
        assertFalse(constellation.contains("outerGlow"))
        assertFalse(constellation.contains("nearbySakuraGlow"))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
