package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.QuizCollection
import quiz.thaton3app.nazo.ui.home.HomeFocusAction
import quiz.thaton3app.nazo.ui.mode.NazoMode

/** Contracts for the mode-dependent groups whose visibility animates on Home. */
class HomeModeControlsTest {

    @Test
    fun modeSignaturesKeepArtworkInsetFromBothContainerEdges() {
        assertTrue(MODE_SIGNATURE_HORIZONTAL_INSET_DP >= 8)
    }

    @Test
    fun eachModeGetsTheExpectedCountControls() {
        assertEquals(HomeCountControls.Questions, homeCountControls(NazoMode.QUIZ))
        assertEquals(HomeCountControls.Questions, homeCountControls(NazoMode.CATEGORY_CLIMB))
        assertEquals(HomeCountControls.Questions, homeCountControls(NazoMode.REVERSE_QUIZ))
        assertEquals(HomeCountControls.Questions, homeCountControls(NazoMode.CONFIDENCE))
        assertEquals(HomeCountControls.Questions, homeCountControls(NazoMode.VERSUS))
        assertEquals(HomeCountControls.Rounds, homeCountControls(NazoMode.GUESSING))
        assertEquals(HomeCountControls.None, homeCountControls(NazoMode.SURVIVAL))
        assertEquals(HomeCountControls.None, homeCountControls(NazoMode.SUDDEN_DEATH))
        assertEquals(HomeCountControls.None, homeCountControls(NazoMode.BLITZ))
    }

    @Test
    fun portalBelongsToKnownLocalBankLaunchesOnly() {
        // Offline question modes can reveal ready local content directly.
        assertTrue(homeLaunchUsesPortal(NazoMode.QUIZ, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.CATEGORY_CLIMB, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.REVERSE_QUIZ, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.SURVIVAL, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.SUDDEN_DEATH, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.CONFIDENCE, offline = true))
        assertTrue(homeLaunchUsesPortal(NazoMode.VERSUS, offline = true))

        // Their online path may need AI Loading, which is already the correct
        // and informative destination; never queue the portal in front of it.
        assertFalse(homeLaunchUsesPortal(NazoMode.QUIZ, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.CATEGORY_CLIMB, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.REVERSE_QUIZ, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.SURVIVAL, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.SUDDEN_DEATH, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.CONFIDENCE, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.VERSUS, offline = false))

        // Blitz is always local. Guessing always has its own preparation flow.
        assertTrue(homeLaunchUsesPortal(NazoMode.BLITZ, offline = false))
        assertTrue(homeLaunchUsesPortal(NazoMode.BLITZ, offline = true))
        assertFalse(homeLaunchUsesPortal(NazoMode.GUESSING, offline = false))
        assertFalse(homeLaunchUsesPortal(NazoMode.GUESSING, offline = true))
    }

    @Test
    fun practiceBelongsOnlyToQuizWhenTheDeckIsNotEmpty() {
        assertEquals(
            HomePracticeSurface.Action,
            homePracticeSurface(NazoMode.QUIZ, practiceCount = 1),
        )
        assertTrue(homePracticeVisible(NazoMode.QUIZ, practiceCount = 1))
        assertEquals(
            HomePracticeSurface.Hidden,
            homePracticeSurface(
                NazoMode.QUIZ,
                practiceCount = 1,
                focusAction = HomeFocusAction.Practice,
            ),
        )
        assertFalse(
            homePracticeVisible(
                NazoMode.QUIZ,
                practiceCount = 1,
                focusAction = HomeFocusAction.Practice,
            )
        )
        assertEquals(
            HomePracticeSurface.Clear,
            homePracticeSurface(NazoMode.QUIZ, practiceCount = 0),
        )
        assertFalse(homePracticeVisible(NazoMode.QUIZ, practiceCount = 0))
        NazoMode.entries.filterNot { it == NazoMode.QUIZ }.forEach { mode ->
            assertEquals(
                HomePracticeSurface.Hidden,
                homePracticeSurface(mode, practiceCount = 0),
            )
            assertFalse(homePracticeVisible(mode, practiceCount = 12))
        }
    }

    @Test
    fun streakChipRemainsVisibleForShieldInventoryOrEarningProgress() {
        assertFalse(homeStreakChipVisible(0, 0, 0))
        assertTrue(homeStreakChipVisible(3, 0, 0))
        assertTrue(homeStreakChipVisible(0, 1, 0))
        assertTrue(homeStreakChipVisible(0, 0, 2))
    }

    @Test
    fun adaptiveDifficultyBelongsOnlyToQuiz() {
        assertTrue(adaptiveDifficultyAvailable(NazoMode.QUIZ))
        NazoMode.entries.filterNot { it == NazoMode.QUIZ }.forEach { mode ->
            assertFalse(adaptiveDifficultyAvailable(mode))
            assertEquals(
                Difficulty.MEDIUM,
                homeDifficultyForMode(mode, Difficulty.ADAPTIVE),
            )
        }
        assertEquals(
            Difficulty.ADAPTIVE,
            homeDifficultyForMode(NazoMode.QUIZ, Difficulty.ADAPTIVE),
        )
    }

    @Test
    fun collectionSetupKeepsOnlyTheCurrentModesMeaningfulLength() {
        assertEquals(
            15,
            homeCollectionSetup("Naruto", NazoMode.QUIZ, Difficulty.HARD, 15, 3).amount,
        )
        assertEquals(
            10,
            homeCollectionSetup("Naruto", NazoMode.CONFIDENCE, Difficulty.HARD, 10, 3).amount,
        )
        assertEquals(
            15,
            homeCollectionSetup(
                "Shonen",
                NazoMode.CATEGORY_CLIMB,
                Difficulty.MEDIUM,
                15,
                3,
            ).amount,
        )
        assertEquals(
            10,
            homeCollectionSetup(
                "Bleach",
                NazoMode.REVERSE_QUIZ,
                Difficulty.HARD,
                10,
                3,
            ).amount,
        )
        assertEquals(
            5,
            homeCollectionSetup("Luffy", NazoMode.GUESSING, Difficulty.EASY, 15, 5).amount,
        )
        assertEquals(
            0,
            homeCollectionSetup("Bleach", NazoMode.BLITZ, Difficulty.MEDIUM, 10, 3).amount,
        )
    }

    @Test
    fun collectionLabelsExplainBlankTopicsAndEveryKindOfLength() {
        fun collection(mode: String, amount: Int) = QuizCollection(
            id = mode,
            topic = "",
            mode = mode,
            difficulty = "Medium",
            amount = amount,
        )

        assertEquals("Mixed anime", quizCollectionHeadline(collection("QUIZ", 10)))
        assertEquals("Quiz • Medium • 10 questions", quizCollectionDetail(collection("QUIZ", 10)))
        assertEquals(
            "Category Climb • 10 questions",
            quizCollectionDetail(collection("CATEGORY_CLIMB", 10)),
        )
        assertEquals(
            "Confidence • Medium • 5 questions",
            quizCollectionDetail(collection("CONFIDENCE", 5)),
        )
        assertEquals(
            "Reverse Quiz • Medium • 10 questions",
            quizCollectionDetail(collection("REVERSE_QUIZ", 10)),
        )
        assertEquals(
            "Guessing Game • Medium • 1 round",
            quizCollectionDetail(collection("GUESSING", 1)),
        )
        assertEquals(
            "Survival • Medium • Endless",
            quizCollectionDetail(collection("SURVIVAL", 0)),
        )
        assertEquals(
            "Sudden Death • Medium • One life",
            quizCollectionDetail(collection("SUDDEN_DEATH", 0)),
        )
        assertEquals("Blitz • Medium • 60 seconds", quizCollectionDetail(collection("BLITZ", 0)))
    }

    @Test
    fun collectionTopicRevealIsProgressiveBoundedAndUnicodeSafe() {
        val frames = collectionTopicRevealFrames("One Piece", maxFrames = 4)
        assertEquals(4, frames.size)
        assertEquals("One Piece", frames.last())
        assertTrue(frames.zipWithNext().all { (first, second) -> first.length < second.length })

        val unicode = collectionTopicRevealFrames("悟😀空", maxFrames = 8)
        assertEquals(listOf("悟", "悟😀", "悟😀空"), unicode)

        val bounded = collectionTopicRevealFrames("A".repeat(100), maxFrames = 24)
        assertEquals(24, bounded.size)
        assertEquals("A".repeat(100), bounded.last())
    }

    @Test
    fun compactLaunchpadKeepsEveryModesPrimaryActionExplicit() {
        assertEquals("Generate AI Quiz", homePrimaryLaunchLabel(NazoMode.QUIZ, offline = false))
        assertEquals("Generate Quiz", homePrimaryLaunchLabel(NazoMode.QUIZ, offline = true))
        assertEquals("Start Guessing Game", homePrimaryLaunchLabel(NazoMode.GUESSING, false))
        assertEquals("Start Survival Run", homePrimaryLaunchLabel(NazoMode.SURVIVAL, false))
        assertEquals("Enter Sudden Death", homePrimaryLaunchLabel(NazoMode.SUDDEN_DEATH, false))
        assertEquals("Start Confidence Quiz", homePrimaryLaunchLabel(NazoMode.CONFIDENCE, false))
        assertEquals("Start 60-Second Blitz", homePrimaryLaunchLabel(NazoMode.BLITZ, false))
        assertEquals("Start Versus Match", homePrimaryLaunchLabel(NazoMode.VERSUS, false))
    }

    @Test
    fun challengeSummaryAlwaysReflectsTheVisibleModeSpecificChoice() {
        assertEquals(
            "Medium • 10 questions",
            challengeSummary(NazoMode.QUIZ, Difficulty.MEDIUM, 10, 3),
        )
        assertEquals(
            "Adaptive • 5 questions",
            challengeSummary(NazoMode.QUIZ, Difficulty.ADAPTIVE, 5, 3),
        )
        assertEquals(
            "Hard • 1 round",
            challengeSummary(NazoMode.GUESSING, Difficulty.HARD, 15, 1),
        )
        assertEquals(
            "Easy • 5 questions",
            challengeSummary(NazoMode.VERSUS, Difficulty.EASY, 5, 3),
        )
        assertEquals(
            "Otaku Master • endless run",
            challengeSummary(NazoMode.SURVIVAL, Difficulty.OTAKU_MASTER, 5, 3),
        )
        assertEquals(
            "Hard • one-life streak",
            challengeSummary(NazoMode.SUDDEN_DEATH, Difficulty.HARD, 5, 3),
        )
        assertEquals(
            "Hard • 10 questions",
            challengeSummary(NazoMode.CONFIDENCE, Difficulty.HARD, 10, 3),
        )
        assertEquals(
            "Easy • 60-second run",
            challengeSummary(NazoMode.BLITZ, Difficulty.EASY, 5, 3),
        )
    }
}
