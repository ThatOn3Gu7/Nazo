package quiz.thaton3app.nazo.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareStatsCardTest {
    private val statisticsSource: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/ui/screens/StatisticsScreen.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/StatisticsScreen.kt"),
        ).first(File::isFile).readText()
    }

    @Test
    fun badgeShowcaseKeepsTheHighestRecentDistinctUnlocks() {
        assertEquals(
            listOf("Flawless", "Unstoppable", "Nazo Veteran"),
            statsShareBadgeHighlights(
                listOf(
                    "First Steps",
                    "Flawless",
                    "Unstoppable",
                    "Flawless",
                    "Nazo Veteran",
                )
            ),
        )
        assertEquals(emptyList<String>(), statsShareBadgeHighlights(listOf(" "), limit = 3))
        assertEquals(emptyList<String>(), statsShareBadgeHighlights(listOf("Flawless"), limit = 0))
    }

    @Test
    fun crownShelfSummarizesEarnedTiersWithoutEmptyNoise() {
        assertEquals("2 Gold • 1 Silver • 3 Bronze", statsShareCrownSummary(3, 1, 2))
        assertEquals("1 Bronze", statsShareCrownSummary(1, 0, 0))
        assertEquals("No crowns yet", statsShareCrownSummary(0, 0, 0))
    }

    @Test
    fun levelProgressIsBoundedForRendering() {
        assertEquals(0.5f, statsShareLevelProgress(currentXp = 100, xpForNextLevel = 200), 0f)
        assertEquals(0f, statsShareLevelProgress(currentXp = 100, xpForNextLevel = 0), 0f)
        assertEquals(0f, statsShareLevelProgress(currentXp = -20, xpForNextLevel = 200), 0f)
        assertEquals(1f, statsShareLevelProgress(currentXp = 500, xpForNextLevel = 200), 0f)
    }

    @Test
    fun statisticsShareUsesTheNewCollectionAwareRenderer() {
        assertTrue(statisticsSource.contains("ShareStatsCard.share("))
        assertTrue(statisticsSource.contains("badgeHighlights ="))
        assertTrue(statisticsSource.contains("titlesUnlocked ="))
        assertTrue(statisticsSource.contains("bronzeCrowns ="))
        assertTrue(statisticsSource.contains("personalBestCount ="))
        assertTrue(statisticsSource.contains("weeklyActiveDays ="))
        assertFalse(statisticsSource.contains("private fun shareBitmap("))
    }
}
