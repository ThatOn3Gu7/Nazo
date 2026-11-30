package quiz.thaton3app.nazo.achievements

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.QuizStats

class AchievementEngineTest {

    @Test
    fun `collection keeps every original badge and adds progression and hardcore tiers`() {
        val achievements = AchievementEngine.compute(QuizStats(), false, 0)
        val ids = achievements.map { it.id }
        val originalIds = setOf(
            "first_game", "ten_games", "fifty_games", "hundred_answers",
            "sharpshooter", "flawless", "streak_3", "streak_7", "elite",
            "daily_first", "daily_seven", "explorer",
        )
        val newIds = setOf(
            "combo_3", "combo_5", "combo_10", "combo_15",
            "hundred_games", "thousand_answers", "daily_thirty", "streak_30",
            "sudden_first", "sudden_5", "sudden_10",
        )

        assertEquals(23, achievements.size)
        assertEquals(23, ids.toSet().size)
        assertTrue(ids.containsAll(originalIds))
        assertTrue(ids.containsAll(newIds))
    }

    @Test
    fun `combo tiers unlock progressively through the maximum quiz length`() {
        val atFourteen = AchievementEngine.compute(
            stats = QuizStats(bestCorrectCombo = 14),
            hasPerfectQuiz = false,
            dailiesCompleted = 0,
        ).associateBy { it.id }

        assertTrue(atFourteen.getValue("combo_3").unlocked)
        assertTrue(atFourteen.getValue("combo_5").unlocked)
        assertTrue(atFourteen.getValue("combo_10").unlocked)
        assertFalse(atFourteen.getValue("combo_15").unlocked)
        assertEquals("14 / 15 combo", atFourteen.getValue("combo_15").progressText)

        val atFifteen = AchievementEngine.compute(
            stats = QuizStats(bestCorrectCombo = 15),
            hasPerfectQuiz = false,
            dailiesCompleted = 0,
        ).associateBy { it.id }
        assertTrue(atFifteen.getValue("combo_15").unlocked)
    }

    @Test
    fun `sudden death badges require a durable run and unlock by clean streak`() {
        val unseen = AchievementEngine.compute(QuizStats(), false, 0, suddenDeathBest = -1)
            .associateBy { it.id }
        assertFalse(unseen.getValue("sudden_first").unlocked)
        assertFalse(unseen.getValue("sudden_5").unlocked)

        val atSeven = AchievementEngine.compute(QuizStats(), false, 0, suddenDeathBest = 7)
            .associateBy { it.id }
        assertTrue(atSeven.getValue("sudden_first").unlocked)
        assertTrue(atSeven.getValue("sudden_5").unlocked)
        assertFalse(atSeven.getValue("sudden_10").unlocked)
        assertEquals("7 / 10 streak", atSeven.getValue("sudden_10").progressText)

        val atTen = AchievementEngine.compute(QuizStats(), false, 0, suddenDeathBest = 10)
            .associateBy { it.id }
        assertTrue(atTen.getValue("sudden_10").unlocked)
    }

    @Test
    fun `nearest progress preview is exact stable and never exposes a hidden goal`() {
        val template = AchievementEngine.compute(QuizStats(), false, 0).first()
        val firstAtHalf = template.copy(
            id = "first_half",
            title = "First at half",
            progress = 0.5f,
            progressText = "5 / 10 games",
        )
        val tiedLater = template.copy(
            id = "later_half",
            title = "Later at half",
            progress = 0.5f,
            progressText = "10 / 20 games",
        )
        val hiddenCloser = template.copy(
            id = "hidden",
            title = "Hidden",
            progress = 0.95f,
            progressText = "19 / 20 secrets",
            progressPreviewSafe = false,
        )
        val collected = template.copy(id = "collected", unlocked = true, progress = 1f)

        assertEquals(
            firstAtHalf,
            nextAchievementProgressPreview(
                listOf(firstAtHalf, tiedLater, hiddenCloser, collected),
            ),
        )
        assertNull(nextAchievementProgressPreview(listOf(hiddenCloser, collected)))
    }

    @Test
    fun `existing locked badges opt into spoiler safe exact progress`() {
        val locked = AchievementEngine.compute(QuizStats(), false, 0).filterNot { it.unlocked }

        assertTrue(locked.isNotEmpty())
        assertTrue(locked.all { it.progressPreviewSafe })
        assertTrue(locked.all { it.progressText.isNotBlank() })
    }

    @Test
    fun `long term tiers use existing totals and daily counts`() {
        val achievements = AchievementEngine.compute(
            stats = QuizStats(
                totalQuizzes = 100,
                totalQuestionsAnswered = 1_000,
                bestStreakDays = 30,
            ),
            hasPerfectQuiz = false,
            dailiesCompleted = 30,
        ).associateBy { it.id }

        assertTrue(achievements.getValue("hundred_games").unlocked)
        assertTrue(achievements.getValue("thousand_answers").unlocked)
        assertTrue(achievements.getValue("daily_thirty").unlocked)
        assertTrue(achievements.getValue("streak_30").unlocked)
    }
}
