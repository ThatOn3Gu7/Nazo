package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test
import quiz.thaton3app.nazo.data.WeeklyLearningRecap

class WeeklyLearningRecapScreenTest {

    @Test
    fun comparisonCopyDistinguishesEmptyBaselineImprovementDeclineAndSteadyWeeks() {
        assertEquals(
            "No comparison this week",
            weeklyAccuracyChangeLabel(recap(previousAnswered = 5, change = null, answered = 0)),
        )
        assertEquals(
            "First weekly baseline",
            weeklyAccuracyChangeLabel(recap(previousAnswered = 0, change = null)),
        )
        assertEquals(
            "+12% vs previous 7 days",
            weeklyAccuracyChangeLabel(recap(previousAnswered = 5, change = 12)),
        )
        assertEquals(
            "-8% vs previous 7 days",
            weeklyAccuracyChangeLabel(recap(previousAnswered = 5, change = -8)),
        )
        assertEquals(
            "Steady vs previous 7 days",
            weeklyAccuracyChangeLabel(recap(previousAnswered = 5, change = 0)),
        )
    }

    private fun recap(
        previousAnswered: Int,
        change: Int?,
        answered: Int = 5,
    ) = WeeklyLearningRecap(
        startEpochDay = 1,
        endEpochDay = 7,
        days = emptyList(),
        activeDays = 0,
        games = if (answered > 0) 1 else 0,
        answered = answered,
        correct = if (answered > 0) 3 else 0,
        accuracyPercent = 0,
        previousGames = 0,
        previousAnswered = previousAnswered,
        previousAccuracyPercent = if (previousAnswered > 0) 50 else null,
        accuracyChangePercent = change,
        topics = emptyList(),
        strongestTopic = null,
        improvingTopic = null,
        focusTopic = null,
        nextStep = null,
    )
}
