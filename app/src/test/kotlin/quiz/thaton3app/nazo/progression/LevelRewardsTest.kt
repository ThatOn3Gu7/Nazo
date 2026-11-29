package quiz.thaton3app.nazo.progression

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelRewardsTest {

    @Test
    fun `catalog is stable unique and ordered by understandable levels`() {
        val rewards = LevelRewardCatalog.rewards

        assertTrue(rewards.isNotEmpty())
        assertEquals(rewards.size, rewards.map { it.id }.toSet().size)
        assertEquals(rewards.map { it.level }.sorted(), rewards.map { it.level })
        assertTrue(rewards.all { it.level >= 2 && it.title.isNotBlank() })
    }

    @Test
    fun `eligibility is derived only from existing player level`() {
        assertTrue(LevelRewardCatalog.unlocked(level = 1).isEmpty())
        assertEquals(
            listOf("Curious Mind", "Trivia Rookie", "Focused Fan", "Quiz Pathfinder"),
            LevelRewardCatalog.unlocked(level = 5).map { it.title },
        )
        assertEquals("Insight Hunter", LevelRewardCatalog.next(level = 5)?.title)
    }

    @Test
    fun `equipped selection is safe for locked unknown and legacy values`() {
        assertEquals(
            "Curious Mind",
            LevelRewardCatalog.equipped(id = "curious_mind", level = 2)?.title,
        )
        assertNull(LevelRewardCatalog.equipped(id = "nazo_sage", level = 2))
        assertNull(LevelRewardCatalog.equipped(id = "retired_legacy_title", level = 30))
        assertNull(LevelRewardCatalog.equipped(id = null, level = 30))
    }

    @Test
    fun `crossing several levels reveals every milestone once in catalog order`() {
        assertEquals(
            listOf("Trivia Rookie", "Focused Fan", "Quiz Pathfinder", "Insight Hunter"),
            LevelRewardCatalog.newlyUnlocked(previousLevel = 2, currentLevel = 6)
                .map { it.title },
        )
        assertTrue(LevelRewardCatalog.newlyUnlocked(previousLevel = 6, currentLevel = 6).isEmpty())
    }
}
