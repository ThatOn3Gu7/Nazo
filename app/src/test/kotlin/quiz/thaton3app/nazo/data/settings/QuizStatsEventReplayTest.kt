package quiz.thaton3app.nazo.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.session.QuizCompletionEvent
import quiz.thaton3app.nazo.session.SessionEventLedger

class QuizStatsEventReplayTest {

    @Test
    fun `quiz completion event mutates stats exactly once across store recreation`() {
        val prefs = FakeSharedPreferences()
        val question = LocalQuestionBank.stablePool().first()
        val eventId = "completion:quiz-stats-session"

        QuizStatsStore(prefs).record(
            difficulty = "Easy",
            questions = listOf(question),
            userAnswers = listOf(question.correctAnswer),
            bonusXpEarned = 25,
            eventId = eventId,
        )
        QuizStatsStore(prefs).record(
            difficulty = "Easy",
            questions = listOf(question),
            userAnswers = listOf(question.correctAnswer),
            bonusXpEarned = 25,
            eventId = eventId,
        )

        val stats = QuizStatsStore(prefs).get()
        assertEquals(1, stats.totalQuizzes)
        assertEquals(1, stats.totalQuestionsAnswered)
        assertEquals(1, stats.totalCorrect)
        assertEquals(25, stats.bonusXp)
    }

    @Test
    fun `process death after stats write leaves ledger pending and replay remains single counted`() {
        val ledgerPrefs = FakeSharedPreferences()
        val statsPrefs = FakeSharedPreferences()
        val question = LocalQuestionBank.stablePool().first()
        val event = QuizCompletionEvent(
            sessionId = "partial-application-session",
            createdAtEpochMillis = 1_000L,
            mode = "normal",
            difficulty = "Easy",
            questions = listOf(question),
            userAnswers = listOf(question.correctAnswer),
            previousBestStreak = 0,
            resultingBestStreak = 1,
        )
        SessionEventLedger(ledgerPrefs).append(event)
        assertEquals(
            true,
            QuizStatsStore(statsPrefs).record(
                "Easy",
                event.questions,
                event.userAnswers,
                eventId = event.eventId,
            ),
        )

        val restoredEvent = SessionEventLedger(ledgerPrefs).pendingEvents().single() as QuizCompletionEvent
        assertEquals(
            false,
            QuizStatsStore(statsPrefs).record(
                "Easy",
                restoredEvent.questions,
                restoredEvent.userAnswers,
                eventId = restoredEvent.eventId,
            ),
        )
        SessionEventLedger(ledgerPrefs).markApplied(restoredEvent.eventId)

        assertEquals(1, QuizStatsStore(statsPrefs).get().totalQuizzes)
        assertTrue(SessionEventLedger(ledgerPrefs).pendingEvents().isEmpty())
    }

    @Test
    fun `distinct guessing session ids both contribute while each replay is ignored`() {
        val prefs = FakeSharedPreferences()
        val store = QuizStatsStore(prefs)

        listOf("completion:guess-a", "completion:guess-a", "completion:guess-b").forEach { id ->
            store.recordGuessing(
                difficulty = "Medium",
                topic = "Anime",
                answered = 2,
                correct = 1,
                outcomes = listOf(true, false),
                eventId = id,
            )
        }

        val stats = store.get()
        assertEquals(2, stats.totalQuizzes)
        assertEquals(4, stats.totalQuestionsAnswered)
        assertEquals(2, stats.totalCorrect)
    }
}
