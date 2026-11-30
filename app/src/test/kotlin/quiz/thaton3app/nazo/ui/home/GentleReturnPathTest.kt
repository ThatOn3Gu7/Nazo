package quiz.thaton3app.nazo.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.DailyLearningActivity
import quiz.thaton3app.nazo.data.QuizStats

class GentleReturnPathTest {
    private val today = 20_000L
    private val nextStep = PersonalizedHomeFocus(
        action = HomeFocusAction.TopicQuiz,
        title = "Continue with Frieren",
        reason = "A five-question Adaptive run picks up where you left off.",
        topic = "Frieren",
    )

    @Test
    fun requiresACompletedGameAndSevenDaysAway() {
        assertNull(
            gentleReturnPath(
                stats = QuizStats(),
                nextStep = nextStep,
                acknowledgedActivityEpochDay = null,
                todayEpochDay = today,
            ),
        )
        assertNull(
            gentleReturnPath(
                stats = returningStats(lastActivity = today - 6),
                nextStep = nextStep,
                acknowledgedActivityEpochDay = null,
                todayEpochDay = today,
            ),
        )

        val result = gentleReturnPath(
            stats = returningStats(lastActivity = today - 7),
            nextStep = nextStep,
            acknowledgedActivityEpochDay = null,
            todayEpochDay = today,
        )

        requireNotNull(result)
        assertEquals(7, result.daysAway)
        assertSame(nextStep, result.nextStep)
    }

    @Test
    fun acknowledgementSuppressesOnlyTheCurrentReturnPeriod() {
        val lastActivity = today - 12
        assertNull(
            gentleReturnPath(
                stats = returningStats(lastActivity),
                nextStep = nextStep,
                acknowledgedActivityEpochDay = lastActivity,
                todayEpochDay = today,
            ),
        )

        val laterActivity = today + 3
        val nextReturn = gentleReturnPath(
            stats = returningStats(laterActivity),
            nextStep = nextStep,
            acknowledgedActivityEpochDay = lastActivity,
            todayEpochDay = laterActivity + 7,
        )

        requireNotNull(nextReturn)
        assertEquals(laterActivity, nextReturn.lastActivityEpochDay)
    }

    @Test
    fun recapUsesTheMostRecentNamedTopicWithoutChangingProgress() {
        val stats = QuizStats(
            totalQuizzes = 9,
            totalQuestionsAnswered = 16,
            totalCorrect = 12,
            lastQuizEpochDay = today - 9,
            animeAnswered = linkedMapOf("Naruto" to 8, "Frieren" to 8),
            animeCorrect = linkedMapOf("Naruto" to 4, "Frieren" to 8),
            animeRecentOutcomes = linkedMapOf("Naruto" to "10101010", "Frieren" to "11111111"),
            recentTopics = listOf("Frieren", "Naruto"),
            learningDays = listOf(
                DailyLearningActivity(
                    epochDay = today - 9,
                    games = 2,
                    answered = 16,
                    correct = 12,
                    topicAnswered = linkedMapOf("Naruto" to 8, "Frieren" to 8),
                    topicCorrect = linkedMapOf("Naruto" to 4, "Frieren" to 8),
                ),
            ),
        )

        val result = gentleReturnPath(
            stats = stats,
            nextStep = nextStep,
            acknowledgedActivityEpochDay = null,
            todayEpochDay = today,
        )

        requireNotNull(result)
        assertTrue(result.recapTitle.contains("Frieren"))
        assertTrue(result.recapDetail.contains("2 games and 16 answers"))
        assertTrue(result.recapDetail.contains("confidence"))
        val copy = "${result.recapTitle} ${result.recapDetail}".lowercase()
        assertFalse(copy.contains("lost streak"))
        assertFalse(copy.contains("behind"))
        assertEquals(9, stats.totalQuizzes)
    }

    @Test
    fun aggregateOnlyHistoryGetsAnHonestFallbackRecap() {
        val result = gentleReturnPath(
            stats = QuizStats(
                totalQuizzes = 3,
                totalQuestionsAnswered = 15,
                totalCorrect = 10,
                lastQuizEpochDay = today - 30,
            ),
            nextStep = nextStep,
            acknowledgedActivityEpochDay = null,
            todayEpochDay = today,
        )

        requireNotNull(result)
        assertTrue(result.recapDetail.contains("3 games completed"))
        assertFalse(result.recapDetail.contains("topic", ignoreCase = true))
    }

    private fun returningStats(lastActivity: Long) = QuizStats(
        totalQuizzes = 1,
        totalQuestionsAnswered = 5,
        totalCorrect = 4,
        lastQuizEpochDay = lastActivity,
    )
}
