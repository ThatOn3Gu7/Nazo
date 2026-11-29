package quiz.thaton3app.nazo.progression

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.DailyLearningActivity
import quiz.thaton3app.nazo.data.QuizStats

class StreakRoutineTest {
    // Epoch day 20,005 is a Wednesday (Monday index 2).
    private val wednesday = 20_005L

    @Test
    fun `three day routine counts distinct active days in the current week`() {
        val stats = QuizStats(
            learningDays = listOf(
                activity(wednesday - 2),
                activity(wednesday - 1),
                activity(wednesday - 8),
            )
        )

        val progress = stats.streakRoutineProgress(StreakRoutine.ThreePerWeek, wednesday)

        assertEquals(2, progress.completedDays)
        assertEquals(3, progress.targetDays)
        assertEquals(1, progress.remainingDays)
        assertEquals(5, progress.remainingOpportunityDays)
        assertFalse(progress.complete)
    }

    @Test
    fun `weekend routine ignores weekdays and stays quiet until the weekend`() {
        val weekday = QuizStats(learningDays = listOf(activity(wednesday)))
            .streakRoutineProgress(StreakRoutine.Weekends, wednesday)
        assertEquals(0, weekday.completedDays)
        assertFalse(weekday.isEligibleToday)

        val saturday = wednesday + 3
        val weekend = QuizStats(learningDays = listOf(activity(saturday)))
            .streakRoutineProgress(StreakRoutine.Weekends, saturday)
        assertEquals(1, weekend.completedDays)
        assertTrue(weekend.playedToday)
        assertTrue(weekend.isEligibleToday)
    }

    @Test
    fun `unknown persisted routine falls back to daily`() {
        assertEquals(StreakRoutine.Daily, StreakRoutine.fromId("retired_goal"))
        assertEquals(StreakRoutine.ThreePerWeek, StreakRoutine.fromId("three_per_week"))
    }

    private fun activity(day: Long) = DailyLearningActivity(
        epochDay = day,
        games = 1,
        answered = 5,
        correct = 4,
        topicAnswered = mapOf("Frieren" to 5),
        topicCorrect = mapOf("Frieren" to 4),
    )
}
