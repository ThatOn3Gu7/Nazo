package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReverseQuizTest {
    @Test
    fun transformTurnsAnswersIntoCluesAndQuestionsIntoOptions() {
        val source = (1..5).map(::question)

        val reversed = ReverseQuiz.transformDeck(source)

        assertEquals(source.size, reversed.size)
        reversed.forEachIndexed { index, item ->
            val original = source[index]
            assertTrue(item.text.contains(original.correctAnswer))
            assertEquals(original.text, item.correctAnswer)
            assertEquals(4, item.options.size)
            assertTrue(item.correctAnswer in item.options)
            assertEquals(4, item.options.distinct().size)
            assertEquals(original.anime, item.anime)
            assertEquals(original.difficulty, item.difficulty)
            assertTrue(item.explanation.contains(original.text))
            assertTrue(item.explanation.contains(original.explanation))
        }
    }

    @Test
    fun sourceSelectionKeepsCluesDistinctBeforeTransformation() {
        val candidates = listOf(
            question(1),
            question(2).copy(correctAnswer = "Answer 1"),
            question(3),
            question(4),
            question(5),
        )

        val selected = ReverseQuiz.selectSourceDeck(candidates, count = 4)

        assertEquals(4, selected.size)
        assertEquals(4, selected.map { it.correctAnswer.lowercase() }.distinct().size)
    }

    @Test
    fun correctQuestionDoesNotStayInOnePredictableSlot() {
        val reversed = ReverseQuiz.transformDeck((1..8).map(::question))

        assertTrue(reversed.map { it.options.indexOf(it.correctAnswer) }.distinct().size > 1)
    }

    @Test
    fun sourcePromptCanFeedCrossModeAntiRepeatMemory() {
        val reversed = ReverseQuiz.transformDeck((1..4).map(::question))

        assertEquals("Original question 1?", ReverseQuiz.sourcePrompt(reversed.first()))
        assertNotEquals(reversed.first().text, ReverseQuiz.sourcePrompt(reversed.first()))
    }

    @Test
    fun fewerThanFourUniquePromptsCannotProducePlausibleOptions() {
        assertTrue(ReverseQuiz.transformDeck((1..3).map(::question)).isEmpty())
        assertTrue(
            ReverseQuiz.transformDeck(
                listOf(question(1), question(1).copy(id = 9)),
            ).isEmpty(),
        )
        val sameAnswer = (1..4).map { id ->
            question(id).copy(correctAnswer = "Shared answer")
        }
        assertTrue(ReverseQuiz.transformDeck(sameAnswer).isEmpty())
    }

    private fun question(id: Int) = Question(
        id = id,
        anime = "Series",
        theme = "CHARACTERS",
        difficulty = "Medium",
        text = "Original question $id?",
        options = listOf("Answer $id", "Wrong ${id}A", "Wrong ${id}B", "Wrong ${id}C"),
        correctAnswer = "Answer $id",
        explanation = "Explanation $id.",
    )
}
