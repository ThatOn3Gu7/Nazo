package quiz.thaton3app.nazo.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContextualEmptyStateTest {

    @Test
    fun eachPlannedContextHasSpecificUsefulCopy() {
        val practice = contextualEmptyStateCopy(ContextualEmptyState.PracticeClear)
        val history = contextualEmptyStateCopy(ContextualEmptyState.HistoryEmpty)
        val provider = contextualEmptyStateCopy(ContextualEmptyState.ProviderMissing)

        assertEquals("Practice deck clear", practice.title)
        assertTrue(practice.supporting.contains("focused retry"))
        assertEquals("No play history yet", history.title)
        assertTrue(history.supporting.contains("accuracy"))
        assertEquals("No AI provider configured", provider.title)
        assertTrue(provider.supporting.contains("API key"))
        assertTrue(provider.supporting.contains("model"))
    }

    @Test
    fun completedDailyCopyCarriesTheActualResult() {
        val completed = contextualEmptyStateCopy(
            state = ContextualEmptyState.DailyComplete,
            dailyScore = 4,
            dailyTotal = 5,
            dailyBonus = 30,
        )

        assertEquals("Daily Ladder cleared", completed.title)
        assertTrue(completed.supporting.contains("4/5"))
        assertTrue(completed.supporting.contains("+30 XP"))
        assertTrue(completed.supporting.contains("tomorrow"))
    }

    @Test
    fun zeroBonusDailyCopyDoesNotPromiseAnXpReward() {
        val completed = contextualEmptyStateCopy(
            state = ContextualEmptyState.DailyComplete,
            dailyScore = 3,
            dailyTotal = 5,
            dailyBonus = 0,
        )

        assertTrue(completed.supporting.contains("3/5"))
        assertTrue(!completed.supporting.contains("XP"))
    }
}
