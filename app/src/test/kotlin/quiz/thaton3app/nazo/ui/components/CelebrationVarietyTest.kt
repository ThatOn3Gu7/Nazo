package quiz.thaton3app.nazo.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CelebrationVarietyTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun stablePresetsPairEveryMotionWithDistinctParticleArtwork() {
        assertEquals(
            listOf("none", "burst", "festive", "rain", "cannons", "fireworks"),
            CELEBRATION_STYLES.map { it.id },
        )

        val animated = CELEBRATION_STYLES.filterNot { it.id == "none" }
        assertEquals(CelebrationParticleKind.NONE, CELEBRATION_STYLES.first().particleKind)
        assertEquals(animated.size, animated.map { it.particleKind }.toSet().size)
        assertEquals(
            mapOf(
                "burst" to CelebrationParticleKind.PAPER,
                "festive" to CelebrationParticleKind.RIBBON,
                "rain" to CelebrationParticleKind.DOT,
                "cannons" to CelebrationParticleKind.DIAMOND,
                "fireworks" to CelebrationParticleKind.SPARK,
            ),
            animated.associate { it.id to it.particleKind },
        )
    }

    @Test
    fun chooserExplainsAndPreviewsTheCombinedPresets() {
        val appearance = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppearanceScreen.kt")
        val effect = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/CelebrationEffect.kt")
        val preview = effect.substringAfter("fun DrawScope.drawCelebrationPreview(")

        assertTrue(appearance.contains("Each preset pairs its own particles and motion"))
        assertTrue(appearance.contains("staticFrame = reduceMotion"))
        assertTrue(effect.contains("kind = p.kind"))
        assertTrue(preview.contains("kind = particleKind"))
        assertTrue(preview.contains("if (staticFrame)"))
        assertFalse(preview.contains("Random("))
    }

    @Test
    fun allResultFamiliesStillUseTheSavedCelebrationPreset() {
        val quiz = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/QuizCompleteScreen.kt")
        val guessing = source(
            "app/src/main/kotlin/quiz/thaton3app/nazo/modes/guessing_game/GuessingResultsScreen.kt"
        )
        val versus = source("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/VersusScreens.kt")
        val preferences = source(
            "app/src/main/kotlin/quiz/thaton3app/nazo/data/settings/ThemePreferences.kt"
        )

        listOf(quiz, guessing, versus).forEach { resultScreen ->
            assertTrue(resultScreen.contains("CelebrationOverlay("))
            assertTrue(resultScreen.contains("style = celebrationStyle"))
        }
        assertTrue(preferences.contains("KEY_CELEBRATION_STYLE"))
        assertTrue(preferences.contains("\"burst\" | \"festive\" | \"rain\" | \"cannons\" | \"fireworks\""))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
