package quiz.thaton3app.nazo.ui.components

import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ambient.SAKURA_PETAL_SILHOUETTES

class SakuraRainTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun dragModelFallsSmoothlyTowardTerminalVelocity() {
        val initial = 0.018f
        val terminal = 0.072f
        val dragTime = 1.2f
        val distances = (0..80).map { step ->
            sakuraFallDistance(step * 0.25f, initial, terminal, dragTime)
        }

        assertEquals(0f, distances.first(), 0f)
        distances.zipWithNext().forEach { (before, after) ->
            assertTrue("petals must keep falling", after > before)
        }

        val lateOneSecond = sakuraFallDistance(13f, initial, terminal, dragTime) -
            sakuraFallDistance(12f, initial, terminal, dragTime)
        assertEquals(terminal, lateOneSecond, 0.001f)
    }

    @Test
    fun impactSolverFindsTheBottomWithoutChangingFlightPhysics() {
        val initial = 0.018f
        val terminal = 0.072f
        val dragTime = 1.2f
        val age = sakuraImpactAge(
            initialVelocity = initial,
            terminalVelocity = terminal,
            dragTime = dragTime,
            targetDistance = 1.055f,
            upperBound = 30f,
        )

        assertEquals(1.055f, sakuraFallDistance(age, initial, terminal, dragTime), 0.0001f)
        assertTrue(age in 10f..20f)
    }

    @Test
    fun sharedWindContainsGustsRatherThanAConstantSidewaysLine() {
        val displacements = (0..24).map { sakuraWindDisplacement(it * 0.5f) }
        val halfSecondSteps = displacements.zipWithNext { before, after -> after - before }

        assertTrue(halfSecondSteps.max() - halfSecondSteps.min() > 0.008f)
        assertTrue(abs(sakuraWindDisplacement(12f) - sakuraWindDisplacement(2f)) > 0.03f)
    }

    @Test
    fun legacyRainPreferenceNowMapsEverySurfaceToSakura() {
        val ambient = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt",
        ).readText()
        val appearance = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt",
        ).readText()
        val onboarding = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/onboarding/OnboardingScreen.kt",
        ).readText()
        val widget = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt",
        ).readText()

        assertTrue(ambient.contains("\"rain\" -> drawSakuraRain("))
        assertTrue(ambient.contains("styleAgeSeconds - petal.entryDelay"))
        assertTrue(ambient.contains("trans.retiringStyleStart = trans.shownStyleStart"))
        assertFalse(ambient.contains("drawDigitalRain"))

        assertTrue(appearance.contains("BackgroundEffect(\"rain\", \"Sakura Rain\""))
        assertTrue(appearance.contains("PREVIEW_SAKURA_PATHS"))
        assertTrue(onboarding.contains("\"rain\" to \"Sakura Rain\""))
        assertTrue(widget.contains("\"rain\" -> drawSakura("))
        assertFalse(appearance.contains("Digital Rain"))
    }

    @Test
    fun petalsUseDeeperContrastAndDeterministicShapeVariation() {
        val ambient = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt",
        ).readText()
        val appearance = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt",
        ).readText()
        val widget = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt",
        ).readText()

        assertTrue(ambient.contains("Color(0xFFFF8EAD)"))
        assertTrue(ambient.contains("0.16f + petal.depth * 0.23f"))
        assertTrue(ambient.contains("Array(SAKURA_PETAL_SILHOUETTES.size)"))
        assertTrue(ambient.contains("cache.petals[petal.shapeIndex % cache.petals.size]"))
        assertTrue(ambient.contains("petal.widthScale"))
        assertTrue(ambient.contains("petal.lengthScale"))

        assertTrue(appearance.contains("PREVIEW_SAKURA_PATHS"))
        assertTrue(widget.contains("sakuraPetalPaths[rng.nextInt(sakuraPetalPaths.size)]"))
    }

    @Test
    fun cachedPetalGeometryIsBoundedDistinctAndSharedAcrossSurfaces() {
        assertEquals(
            listOf("classic", "slender", "rounded", "windswept"),
            SAKURA_PETAL_SILHOUETTES.map { it.name },
        )
        assertEquals(
            SAKURA_PETAL_SILHOUETTES.size,
            SAKURA_PETAL_SILHOUETTES.map { it.coordinates.contentHashCode() }.toSet().size,
        )

        SAKURA_PETAL_SILHOUETTES.forEach { silhouette ->
            val coordinates = silhouette.coordinates
            assertTrue(coordinates.all { abs(it) <= 1.10f })
            assertTrue(silhouette.attachmentHalfWidth in 0.10f..0.18f)
            assertTrue(silhouette.notchY - silhouette.leftTipY in 0.04f..0.20f)
            assertTrue(silhouette.notchY - silhouette.rightTipY in 0.04f..0.20f)

            // The final cubic returns to the starting attachment corner by
            // bowing below it, producing a short rounded edge instead of a tip.
            val finalCubic = coordinates.size - 6
            assertTrue(coordinates[finalCubic + 1] > coordinates[1])
            assertTrue(coordinates[finalCubic + 3] > coordinates[1])
            assertEquals(coordinates[0], coordinates[finalCubic + 4], 0f)
            assertEquals(coordinates[1], coordinates[finalCubic + 5], 0f)
        }

        val ambient = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt",
        ).readText()
        val appearance = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt",
        ).readText()
        val widget = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt",
        ).readText()
        val sharedPathSource = "SAKURA_PETAL_SILHOUETTES[index].coordinates"

        assertTrue(ambient.contains(sharedPathSource))
        assertTrue(appearance.contains(sharedPathSource))
        assertTrue(widget.contains(sharedPathSource))
        assertTrue(ambient.contains("SAKURA_VEIN_COORDINATES"))
        assertTrue(appearance.contains("SAKURA_VEIN_COORDINATES"))
        assertTrue(widget.contains("SAKURA_VEIN_COORDINATES"))
    }

    @Test
    fun deterministicPetalLifecycleReachesImpactBeforeItsBoundedRest() {
        val first = buildSakuraPetals()
        val second = buildSakuraPetals()

        assertEquals(first, second)
        assertEquals(28, first.size)
        assertTrue(first.all { it.impactAge in 0f..it.lifetime })
        assertTrue(first.all { it.settleDuration >= 4.8f && it.settleDuration <= 7.61f })
        assertTrue(first.all { it.settleLayer in 0..3 })
        assertTrue(first.all { it.restingHeading in 62f..118f })
        assertEquals(0f, first.minOf { it.entryDelay }, 0f)
        assertTrue(first.maxOf { it.entryDelay } < first.minOf { it.lifetime })
    }

    @Test
    fun landedPetalsSettleAndFadeWithoutDelayingTheNextFlight() {
        val ambient = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt",
        ).readText()
        val appearance = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt",
        ).readText()
        val widget = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/widget/WidgetAmbient.kt",
        ).readText()

        assertTrue(ambient.contains("drawSettledSakura("))
        assertTrue(ambient.contains("settleAge = age - petal.impactAge"))
        assertTrue(ambient.contains("settleAge = age + petal.lifetime - petal.impactAge"))
        assertTrue(ambient.contains("remaining * remaining * globalEntrance * master"))
        assertTrue(appearance.contains("bounded landing echoes"))
        assertTrue(widget.contains("val settled = index < (n / 5).coerceAtLeast(2)"))
    }

    @Test
    fun openingCascadeFlowsIntoTheRecurringStreamWithoutABatchGap() {
        val ambient = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/AmbientBackground.kt",
        ).readText()

        assertTrue(ambient.contains("val emissionOrder = unscheduled.sortedBy { it.lifetime }"))
        assertTrue(ambient.contains("emissionOrder.first().lifetime - SAKURA_STREAM_OVERLAP_SECONDS"))
        assertTrue(ambient.contains("lastIndex -> streamWindow"))
        assertTrue(ambient.contains("petal.copy(entryDelay = scheduledDelay)"))
        assertTrue(ambient.contains("styleAgeSeconds - petal.entryDelay"))
    }
}
