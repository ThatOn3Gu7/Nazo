package quiz.thaton3app.nazo.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.progression.PlayerProgress
import quiz.thaton3app.nazo.progression.ProgressionReward

class RewardConstellationTest {

    @Test
    fun summaryGathersAlreadyEarnedXpAndMilestonesInStableOrder() {
        val reward = ProgressionReward(
            xpEarned = 95,
            previousLevel = 2,
            progress = PlayerProgress(
                totalXp = 410,
                level = 3,
                currentLevelXp = 10,
                xpPerLevel = 200,
            ),
            unlockedAchievementTitles = listOf("Sharp Eye", "Five Alive"),
            streakProtectionEarned = 1,
        )

        val summary = rewardConstellationSummary(
            reward = reward,
            isNewRecord = true,
            dailyBonusXp = 50,
            bossBonusXp = 20,
        )

        assertEquals(95, summary.xpEarned)
        assertEquals(3, summary.level)
        assertEquals(190, summary.xpToNextLevel)
        assertEquals(0.05f, summary.levelProgressFraction, 0.0001f)
        assertTrue(summary.leveledUp)
        assertEquals(
            listOf(
                RewardConstellationNodeKind.LevelUp,
                RewardConstellationNodeKind.Record,
                RewardConstellationNodeKind.DailyBonus,
                RewardConstellationNodeKind.BossBonus,
                RewardConstellationNodeKind.StreakShield,
                RewardConstellationNodeKind.Achievement,
                RewardConstellationNodeKind.Achievement,
            ),
            summary.nodes.map { it.kind },
        )
        assertEquals(listOf("Sharp Eye", "Five Alive"), summary.nodes.takeLast(2).map { it.title })
    }

    @Test
    fun summaryShowsOnlyRewardsThatWereActuallyEarned() {
        val empty = rewardConstellationSummary(
            reward = null,
            isNewRecord = false,
            dailyBonusXp = 0,
            bossBonusXp = -20,
        )
        assertNull(empty.xpEarned)
        assertTrue(empty.nodes.isEmpty())

        val recordOnly = rewardConstellationSummary(reward = null, isNewRecord = true)
        assertEquals(1, recordOnly.nodes.size)
        assertEquals(RewardConstellationNodeKind.Record, recordOnly.nodes.single().kind)
    }

    @Test
    fun coreAndNodesGatherWithinBoundsAndSettleCompletely() {
        assertEquals(0f, rewardConstellationCoreProgress(-1f), 0.0001f)
        assertEquals(1f, rewardConstellationCoreProgress(1f), 0.0001f)

        repeat(7) { index ->
            assertEquals(0f, rewardConstellationNodeProgress(0f, index, 7), 0.0001f)
            assertEquals(1f, rewardConstellationNodeProgress(1f, index, 7), 0.0001f)
        }

        val midpoint = List(7) { index ->
            rewardConstellationNodeProgress(0.5f, index, 7)
        }
        assertTrue(midpoint.zipWithNext().all { (earlier, later) -> earlier >= later })
        assertTrue(midpoint.all { it in 0f..1f })
    }

    @Test
    fun reducedMotionRemovesTheGatherClock() {
        assertEquals(
            RewardConstellationGatherDurationMs,
            rewardConstellationDurationMillis(motionAllowed = true),
        )
        assertEquals(0, rewardConstellationDurationMillis(motionAllowed = false))
    }
}
