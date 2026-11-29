package quiz.thaton3app.nazo.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.progression.LevelRewardCatalog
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
            unlockedLevelRewards = listOf(LevelRewardCatalog.rewards[1]),
        )

        val summary = rewardConstellationSummary(
            reward = reward,
            isNewRecord = true,
            dailyBonusXp = 50,
            bossBonusXp = 20,
            suddenDeathBonusXp = 40,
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
                RewardConstellationNodeKind.SuddenDeathBonus,
                RewardConstellationNodeKind.StreakShield,
            ),
            summary.nodes.map { it.kind },
        )
        assertEquals(listOf("Sharp Eye", "Five Alive"), summary.achievementTitles)
        assertEquals(listOf("Trivia Rookie"), summary.levelRewardTitles)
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
        assertTrue(empty.achievementTitles.isEmpty())
        assertTrue(empty.levelRewardTitles.isEmpty())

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
    fun achievementStampHitsOnceThenSettlesWithoutResidualTransform() {
        val start = achievementStampVisualState(-1f)
        val impact = achievementStampVisualState(AchievementStampImpactProgress)
        val impression = achievementStampVisualState(AchievementStampImpactProgress + 0.01f)
        val end = achievementStampVisualState(2f)

        assertEquals(0f, start.alpha, 0.0001f)
        assertTrue(start.scale > 1f)
        assertTrue(start.rotationDegrees < 0f)
        assertTrue(impact.scale < 1f)
        assertTrue(impression.impressionAlpha > 0f)
        assertEquals(1f, end.alpha, 0.0001f)
        assertEquals(1f, end.scale, 0.0001f)
        assertEquals(0f, end.rotationDegrees, 0.0001f)
        assertEquals(0f, end.impressionAlpha, 0.0001f)
    }

    @Test
    fun reducedMotionRemovesTheGatherAndStampClocks() {
        assertEquals(
            RewardConstellationGatherDurationMs,
            rewardConstellationDurationMillis(motionAllowed = true),
        )
        assertEquals(0, rewardConstellationDurationMillis(motionAllowed = false))
        assertEquals(
            AchievementStampImpactDurationMs + AchievementStampSettleDurationMs,
            achievementStampDurationMillis(motionAllowed = true),
        )
        assertEquals(0, achievementStampDurationMillis(motionAllowed = false))
    }
}
