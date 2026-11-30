package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyLearningRecapTest {

    @Test
    fun completedQuizRecordsOnlyDailyTotalsAndCanonicalTopics() {
        val questions = listOf(
            question("Naruto", "One"),
            question(" naruto ", "Two"),
            question("Bleach", "Three"),
        )

        val stats = QuizStats().record(
            difficulty = "Medium",
            questions = questions,
            userAnswers = listOf("Correct", "Wrong", "Correct"),
        )

        val day = stats.learningDays.single()
        assertEquals(1, day.games)
        assertEquals(3, day.answered)
        assertEquals(2, day.correct)
        assertEquals(mapOf("Naruto" to 2, "Bleach" to 1), day.topicAnswered)
        assertEquals(mapOf("Naruto" to 1, "Bleach" to 1), day.topicCorrect)
    }

    @Test
    fun activityBucketsMergeByDayAndKeepOnlyFourWeeks() {
        var days = emptyList<DailyLearningActivity>()
        repeat(30) { offset ->
            days = recordLearningActivity(
                existing = days,
                epochDay = offset.toLong(),
                answered = 2,
                correct = 1,
                topicAnswered = mapOf("Naruto" to 2),
                topicCorrect = mapOf("Naruto" to 1),
            )
        }
        days = recordLearningActivity(
            existing = days,
            epochDay = 29,
            answered = 3,
            correct = 2,
            topicAnswered = mapOf("Naruto" to 1, "Bleach" to 2),
            topicCorrect = mapOf("Bleach" to 2),
        )

        assertEquals(LEARNING_ACTIVITY_RETENTION_DAYS, days.size)
        assertEquals(2L, days.first().epochDay)
        val latest = days.last()
        assertEquals(2, latest.games)
        assertEquals(5, latest.answered)
        assertEquals(3, latest.correct)
        assertEquals(mapOf("Naruto" to 3, "Bleach" to 2), latest.topicAnswered)
        assertEquals(mapOf("Naruto" to 1, "Bleach" to 2), latest.topicCorrect)
    }

    @Test
    fun recapComparesSevenDayWindowsAndRecommendsTheWeakTopic() {
        val stats = QuizStats(
            totalQuizzes = 4,
            totalQuestionsAnswered = 16,
            totalCorrect = 10,
            animeAnswered = mapOf("Naruto" to 8, "Bleach" to 8),
            animeCorrect = mapOf("Naruto" to 6, "Bleach" to 4),
            animeRecentOutcomes = mapOf("Naruto" to "00111111", "Bleach" to "11100010"),
            learningDays = listOf(
                day(100, "Naruto", answered = 4, correct = 2),
                day(101, "Bleach", answered = 4, correct = 3),
                day(110, "Naruto", answered = 4, correct = 4),
                day(112, "Bleach", answered = 4, correct = 1),
            ),
        )

        val recap = stats.weeklyLearningRecap(todayEpochDay = 113)

        assertEquals(2, recap.activeDays)
        assertEquals(2, recap.games)
        assertEquals(8, recap.answered)
        assertEquals(5, recap.correct)
        assertEquals(62, recap.accuracyPercent)
        assertEquals(62, recap.previousAccuracyPercent)
        assertEquals(0, recap.accuracyChangePercent)
        assertEquals("Naruto", recap.improvingTopic?.topic)
        assertEquals(50, recap.improvingTopic?.changePercent)
        assertEquals("Bleach", recap.focusTopic?.topic)
        assertEquals("Naruto", recap.strongestTopic?.topic)
        assertEquals("Bleach", recap.nextStep?.topic)
        assertEquals(7, recap.days.size)
    }

    @Test
    fun recapWithoutRecentPlayIsGentleAndCanUseDurableMasteryForNextStep() {
        val stats = QuizStats(
            totalQuizzes = 3,
            totalQuestionsAnswered = 6,
            totalCorrect = 2,
            animeAnswered = mapOf("One Piece" to 6),
            animeCorrect = mapOf("One Piece" to 2),
            animeRecentOutcomes = mapOf("One Piece" to "001001"),
        )

        val recap = stats.weeklyLearningRecap(todayEpochDay = 500)

        assertEquals(0, recap.games)
        assertEquals(0, recap.activeDays)
        assertNull(recap.previousAccuracyPercent)
        assertEquals("One Piece", recap.nextStep?.topic)
        assertTrue(recap.nextStep?.title?.contains("One Piece") == true)
    }

    private fun question(anime: String, text: String) = Question(
        anime = anime,
        text = text,
        options = listOf("Correct", "Wrong"),
        correctAnswer = "Correct",
        explanation = "Explanation",
    )

    private fun day(
        epochDay: Long,
        topic: String,
        answered: Int,
        correct: Int,
    ) = DailyLearningActivity(
        epochDay = epochDay,
        games = 1,
        answered = answered,
        correct = correct,
        topicAnswered = mapOf(topic to answered),
        topicCorrect = if (correct == 0) emptyMap() else mapOf(topic to correct),
    )
}
