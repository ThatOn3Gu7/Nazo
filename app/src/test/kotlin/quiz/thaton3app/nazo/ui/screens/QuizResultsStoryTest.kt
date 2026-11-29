package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizResultsStoryTest {

    @Test
    fun resultStoryRevealsScoreBreakdownRewardsAndActionsInOrder() {
        val timeline = quizResultStoryTimeline(hasRewards = true)

        assertTrue(timeline.headingAtMillis < timeline.scoreAtMillis)
        assertTrue(timeline.scoreAtMillis < timeline.breakdownAtMillis)
        assertTrue(timeline.breakdownAtMillis < timeline.rewardsAtMillis)
        assertTrue(timeline.rewardsAtMillis < timeline.actionsAtMillis)
        assertTrue(timeline.actionsAtMillis <= 1_300L)

        assertFalse(
            quizResultStoryShows(
                QuizResultStoryStage.Score,
                QuizResultStoryStage.Breakdown,
            )
        )
        assertTrue(
            quizResultStoryShows(
                QuizResultStoryStage.Rewards,
                QuizResultStoryStage.Breakdown,
            )
        )
        assertFalse(
            quizResultStoryShows(
                QuizResultStoryStage.Rewards,
                QuizResultStoryStage.Actions,
            )
        )
        assertTrue(
            quizResultStoryShows(
                QuizResultStoryStage.Actions,
                QuizResultStoryStage.Rewards,
            )
        )
    }

    @Test
    fun storyDoesNotHoldActionsForAnEmptyRewardChapter() {
        val withRewards = quizResultStoryTimeline(hasRewards = true)
        val withoutRewards = quizResultStoryTimeline(hasRewards = false)

        assertTrue(withoutRewards.actionsAtMillis < withRewards.actionsAtMillis)
        assertTrue(withoutRewards.actionsAtMillis >= withoutRewards.rewardsAtMillis)
    }

    @Test
    fun breakdownStaggerIsShortAndReducedMotionIsImmediate() {
        assertEquals(
            QuizResultStoryStage.Arriving,
            quizResultStoryInitialStage(playEntranceSequence = true, reduceMotion = false),
        )
        assertEquals(
            QuizResultStoryStage.Actions,
            quizResultStoryInitialStage(playEntranceSequence = true, reduceMotion = true),
        )
        assertEquals(
            QuizResultStoryStage.Actions,
            quizResultStoryInitialStage(playEntranceSequence = false, reduceMotion = false),
        )
        assertEquals(0, quizResultStatDelayMillis(index = 0, motionAllowed = true))
        assertEquals(80, quizResultStatDelayMillis(index = 1, motionAllowed = true))
        assertEquals(160, quizResultStatDelayMillis(index = 2, motionAllowed = true))
        assertEquals(0, quizResultStatDelayMillis(index = 2, motionAllowed = false))
    }

    @Test
    fun mistakePracticeActionUsesAClearSingularOrPluralLabel() {
        assertEquals("Practice 1 Miss", mistakePracticeLabel(1))
        assertEquals("Practice 3 Misses", mistakePracticeLabel(3))
    }

    @Test
    fun mistakesLeadWhileReplayReviewAndHomeKeepDistinctRoles() {
        val replayWithMisses = quizResultActionHierarchy(
            mistakeCount = 2,
            daily = false,
            modeLabel = "Survival",
        )
        assertEquals(QuizResultPrimaryAction.PracticeMisses, replayWithMisses.primary)
        assertTrue(replayWithMisses.showReplayOrHomeAlternative)
        assertTrue(replayWithMisses.showSeparateHomeUtility)

        val clearReplay = quizResultActionHierarchy(
            mistakeCount = 0,
            daily = false,
            modeLabel = "Blitz",
        )
        assertEquals(QuizResultPrimaryAction.ReplayOrHome, clearReplay.primary)
        assertFalse(clearReplay.showReplayOrHomeAlternative)
        assertTrue(clearReplay.showSeparateHomeUtility)

        val ordinaryQuizWithMisses = quizResultActionHierarchy(
            mistakeCount = 1,
            daily = false,
            modeLabel = null,
        )
        assertEquals(QuizResultPrimaryAction.PracticeMisses, ordinaryQuizWithMisses.primary)
        assertTrue(ordinaryQuizWithMisses.showReplayOrHomeAlternative)
        assertFalse(ordinaryQuizWithMisses.showSeparateHomeUtility)
    }

    @Test
    fun dailyLadderGetsADefinitiveFinishAndHomeAction() {
        assertEquals("DAILY LADDER", quizResultEyebrow(daily = true, modeLabel = null))
        assertEquals(
            "Daily Ladder Cleared",
            quizResultHeading(
                daily = true,
                modeLabel = null,
                difficulty = "Daily",
                score = 3,
            ),
        )
        assertEquals("Back to Home", quizResultReturnLabel(daily = true, modeLabel = null))
        assertTrue(quizResultReturnsHome(daily = true, modeLabel = null))
    }

    @Test
    fun ordinaryResultLabelsRemainUnchangedByTheDailyPath() {
        assertEquals("FOCUSED QUIZ", quizResultEyebrow(daily = false, modeLabel = null))
        assertEquals(
            "Practice Complete",
            quizResultHeading(
                daily = false,
                modeLabel = null,
                difficulty = "Practice",
                score = 2,
            ),
        )
        assertEquals("Back to Home", quizResultReturnLabel(daily = false, modeLabel = null))
        assertTrue(quizResultReturnsHome(daily = false, modeLabel = null))
        assertFalse(quizResultReturnsHome(daily = false, modeLabel = "Survival"))
        assertEquals(
            "Adaptive Quiz Complete",
            quizResultHeading(
                daily = false,
                modeLabel = null,
                difficulty = "Adaptive",
                score = 4,
            ),
        )
    }

    @Test
    fun everyReplayFirstResultAlsoShowsAnExplicitHomeAction() {
        val replayModes = listOf(
            "Survival",
            "Sudden Death",
            "Confidence",
            "Category Climb",
            "Reverse Quiz",
            "Blitz",
            "Challenge Pack",
        )

        replayModes.forEach { mode ->
            assertFalse(quizResultReturnsHome(daily = false, modeLabel = mode))
            assertTrue(quizResultShowsSeparateHomeAction(daily = false, modeLabel = mode))
        }
        assertFalse(quizResultShowsSeparateHomeAction(daily = false, modeLabel = null))
        assertFalse(quizResultShowsSeparateHomeAction(daily = true, modeLabel = null))
    }

    @Test
    fun suddenDeathResultReportsTheStreakAndOffersARealRetryPath() {
        assertEquals(
            "SUDDEN DEATH REPORT",
            quizResultEyebrow(daily = false, modeLabel = "Sudden Death"),
        )
        assertEquals(
            "One strike. 7 cleared.",
            quizResultHeading(
                daily = false,
                modeLabel = "Sudden Death",
                difficulty = "Hard",
                score = 7,
            ),
        )
        assertFalse(quizResultReturnsHome(daily = false, modeLabel = "Sudden Death"))
        assertEquals(
            "Risk Another Run",
            quizResultReturnLabel(daily = false, modeLabel = "Sudden Death"),
        )
    }

    @Test
    fun confidenceResultUsesAccuracyAndOffersADedicatedReplay() {
        assertEquals(
            "CONFIDENCE REPORT",
            quizResultEyebrow(daily = false, modeLabel = "Confidence"),
        )
        assertEquals(
            "What you knew, revealed",
            quizResultHeading(
                daily = false,
                modeLabel = "Confidence",
                difficulty = "Hard",
                score = 4,
            ),
        )
        assertFalse(quizResultUsesCountHero("Confidence"))
        assertFalse(quizResultReturnsHome(daily = false, modeLabel = "Confidence"))
        assertEquals(
            "Try Confidence Again",
            quizResultReturnLabel(daily = false, modeLabel = "Confidence"),
        )
    }

    @Test
    fun categoryClimbResultCelebratesTheSummitAndOffersAReplay() {
        assertEquals(
            "CATEGORY CLIMB",
            quizResultEyebrow(daily = false, modeLabel = "Category Climb"),
        )
        assertEquals(
            "Specialist tier reached",
            quizResultHeading(
                daily = false,
                modeLabel = "Category Climb",
                difficulty = "Category Climb",
                score = 7,
            ),
        )
        assertFalse(quizResultUsesCountHero("Category Climb"))
        assertFalse(quizResultReturnsHome(daily = false, modeLabel = "Category Climb"))
        assertEquals(
            "Climb Again",
            quizResultReturnLabel(daily = false, modeLabel = "Category Climb"),
        )
    }

    @Test
    fun reverseQuizResultKeepsAnswerFirstIdentityAndReplay() {
        assertEquals(
            "REVERSE QUIZ REPORT",
            quizResultEyebrow(daily = false, modeLabel = "Reverse Quiz"),
        )
        assertEquals(
            "You found the questions",
            quizResultHeading(
                daily = false,
                modeLabel = "Reverse Quiz",
                difficulty = "Hard",
                score = 4,
            ),
        )
        assertFalse(quizResultUsesCountHero("Reverse Quiz"))
        assertFalse(quizResultReturnsHome(daily = false, modeLabel = "Reverse Quiz"))
        assertEquals(
            "Reverse Another Quiz",
            quizResultReturnLabel(daily = false, modeLabel = "Reverse Quiz"),
        )
    }

    @Test
    fun curatedPackResultKeepsItsOwnIdentityAndReplayAction() {
        assertEquals(
            "CURATED PACK REPORT",
            quizResultEyebrow(daily = false, modeLabel = "Challenge Pack"),
        )
        assertEquals(
            "Challenge Pack Complete",
            quizResultHeading(
                daily = false,
                modeLabel = "Challenge Pack",
                difficulty = "Medium",
                score = 6,
            ),
        )
        assertEquals(
            "Replay This Pack",
            quizResultReturnLabel(daily = false, modeLabel = "Challenge Pack"),
        )
    }

    @Test
    fun averagePaceUsesTheFrozenRunDuration() {
        assertEquals("12.4s/q", quizResultPaceLabel(elapsedMillis = 61_999L, answered = 5))
        assertEquals("0.1s/q", quizResultPaceLabel(elapsedMillis = 149L, answered = 1))
        assertEquals("—", quizResultPaceLabel(elapsedMillis = 0L, answered = 5))
        assertEquals("—", quizResultPaceLabel(elapsedMillis = 10_000L, answered = 0))
    }
}
