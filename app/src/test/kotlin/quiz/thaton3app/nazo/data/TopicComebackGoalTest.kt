package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicComebackGoalTest {
    private val today = 20_000L

    @Test
    fun `familiar topic becomes a short comeback goal after one quiet week`() {
        val stats = familiarStats(
            learningDays = listOf(activity(today - 9, "Frieren")),
        )

        val goal = stats.topicComebackGoal(today)

        requireNotNull(goal)
        assertEquals("Frieren", goal.topic)
        assertEquals(9, goal.daysSincePractice)
        assertEquals(5, goal.questionCount)
        assertTrue(goal.previousConfidencePercent >= 50)
        assertTrue(goal.estimatedConfidencePercent < goal.previousConfidencePercent)
    }

    @Test
    fun `recent weak mixed and undated topics do not create comeback pressure`() {
        assertNull(
            familiarStats(
                learningDays = listOf(activity(today - 6, "Frieren")),
            ).topicComebackGoal(today),
        )
        assertNull(familiarStats(learningDays = emptyList()).topicComebackGoal(today))

        val weak = QuizStats(
            animeAnswered = mapOf("Bleach" to 8),
            animeCorrect = mapOf("Bleach" to 2),
            animeRecentOutcomes = mapOf("Bleach" to "10001000"),
            learningDays = listOf(activity(today - 12, "Bleach")),
        )
        assertNull(weak.topicComebackGoal(today))
    }

    @Test
    fun `largest evidence based decay wins with stable topic tie breaks`() {
        val stats = QuizStats(
            animeAnswered = mapOf("Naruto" to 8, "Frieren" to 8),
            animeCorrect = mapOf("Naruto" to 7, "Frieren" to 7),
            animeRecentOutcomes = mapOf(
                "Naruto" to "11110111",
                "Frieren" to "11110111",
            ),
            learningDays = listOf(
                activity(today - 8, "Naruto"),
                activity(today - 14, "Frieren"),
            ),
        )

        assertEquals("Frieren", stats.topicComebackGoal(today)?.topic)
    }

    private fun familiarStats(learningDays: List<DailyLearningActivity>) = QuizStats(
        animeAnswered = mapOf("Frieren" to 8),
        animeCorrect = mapOf("Frieren" to 7),
        animeRecentOutcomes = mapOf("Frieren" to "11110111"),
        learningDays = learningDays,
    )

    private fun activity(day: Long, topic: String) = DailyLearningActivity(
        epochDay = day,
        games = 1,
        answered = 5,
        correct = 4,
        topicAnswered = mapOf(topic to 5),
        topicCorrect = mapOf(topic to 4),
    )
}
