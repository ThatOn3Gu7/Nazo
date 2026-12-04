package quiz.thaton3app.nazo.modes.guessing_game

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessingPlayFlowTest {
    private val source: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/modes/guessing_game/GuessingPlayScreen.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/modes/guessing_game/GuessingPlayScreen.kt"),
        ).first(File::isFile).readText()
    }

    private val result = GuessRoundResult(
        round = 2,
        target = "Satoru Gojo",
        aliases = listOf("Gojo"),
        imageQuery = "Satoru Gojo Jujutsu Kaisen",
        correct = false,
        answerText = "Suguru Geto",
        points = 0,
        remainingFraction = 0.4f,
    )

    @Test
    fun revealAndActionFollowTheQuizStyleChoreography() {
        assertFalse(guessFeedbackVisible(GuessAnswerChoreographyStage.Choosing))
        assertFalse(guessFeedbackVisible(GuessAnswerChoreographyStage.Graded))
        assertTrue(guessFeedbackVisible(GuessAnswerChoreographyStage.Explained))
        assertTrue(guessFeedbackVisible(GuessAnswerChoreographyStage.ActionReady))

        assertFalse(guessStickyActionVisible(result, GuessAnswerChoreographyStage.Explained))
        assertTrue(guessStickyActionVisible(result, GuessAnswerChoreographyStage.ActionReady))
        assertFalse(guessStickyActionVisible(null, GuessAnswerChoreographyStage.ActionReady))
        assertEquals(280L, GuessFeedbackDelayMs)
        assertEquals(600L, GuessActionDelayMs)
    }

    @Test
    fun revealTethersToTheActualCorrectChoice() {
        assertFalse(guessChoiceTetherAnchor(revealed = false, correctAnswer = true))
        assertFalse(guessChoiceTetherAnchor(revealed = true, correctAnswer = false))
        assertTrue(guessChoiceTetherAnchor(revealed = true, correctAnswer = true))

        assertEquals(0, guessAnswerOptionRevealDelayMillis(selected = true, correctAnswer = false))
        assertEquals(90, guessAnswerOptionRevealDelayMillis(selected = false, correctAnswer = true))
        assertEquals(120, guessAnswerOptionRevealDelayMillis(selected = false, correctAnswer = false))
    }

    @Test
    fun finalRoundChangesTheDockedActionToResults() {
        assertEquals("Next Round", guessAdvanceActionLabel(round = 2, totalRounds = 5))
        assertEquals("See Results", guessAdvanceActionLabel(round = 5, totalRounds = 5))
    }

    @Test
    fun feedbackIsTetheredAndAdvanceIsOutsideTheScrollableReveal() {
        assertTrue(source.contains("GuessTetheredFeedbackPanel("))
        assertTrue(source.contains("GuessCorrectAnswerAnchor("))
        assertTrue(source.contains("StickyGuessActionZone("))
        assertTrue(source.contains("label = \"stickyGuessAction\""))
        assertFalse(source.contains("private fun RevealCard("))
    }
}
