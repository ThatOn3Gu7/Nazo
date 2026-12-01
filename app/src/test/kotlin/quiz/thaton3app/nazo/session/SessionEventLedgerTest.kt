package quiz.thaton3app.nazo.session

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences
import quiz.thaton3app.nazo.daily.SeededChallengeSets

class SessionEventLedgerTest {

    private fun quizEvent(sessionId: String, createdAt: Long = 1_000L): QuizCompletionEvent {
        val question = LocalQuestionBank.stablePool().first()
        return QuizCompletionEvent(
            sessionId = sessionId,
            createdAtEpochMillis = createdAt,
            mode = "normal",
            difficulty = "Easy",
            questions = listOf(question),
            userAnswers = listOf(question.correctAnswer),
            elapsedMillis = 2_000L,
        )
    }

    @Test
    fun `append survives recreation and duplicate completion callback is ignored`() {
        val prefs = FakeSharedPreferences()
        val event = quizEvent("session-one")
        val first = SessionEventLedger(prefs)

        assertTrue(first.append(event))
        assertFalse(first.append(event))
        assertTrue(first.hasCompletion(event.sessionId))
        assertEquals(listOf(event), SessionEventLedger(prefs).pendingEvents())
    }

    @Test
    fun `daily completion round trip preserves the exact challenge code`() {
        val epochDay = 20_000L
        val questions = SeededChallengeSets.daily(epochDay).questions
        val challengeCode = SeededChallengeSets.exactDailyCode(
            epochDay = epochDay,
            questions = questions,
            algorithmVersion = SeededChallengeSets.ALGORITHM_VERSION,
        )
        val event = quizEvent("daily-session").copy(
            questions = questions,
            userAnswers = List(questions.size) { null },
            dailyEpochDay = epochDay,
            dailyChallengeCode = challengeCode,
        )
        val prefs = FakeSharedPreferences()

        assertTrue(SessionEventLedger(prefs).append(event))

        val restored = SessionEventLedger(prefs).pendingEvents().single()
            as QuizCompletionEvent
        assertEquals(epochDay, restored.dailyEpochDay)
        assertEquals(challengeCode, restored.dailyChallengeCode)
        assertEquals(event.questions, restored.questions)
    }

    @Test
    fun `version one daily event gets an exact legacy deck code`() {
        val epochDay = 20_000L
        val questions = SeededChallengeSets.daily(epochDay).questions
        val event = quizEvent("legacy-daily").copy(
            questions = questions,
            userAnswers = List(questions.size) { null },
            dailyEpochDay = epochDay,
            dailyChallengeCode = SeededChallengeSets.exactDailyCode(
                epochDay = epochDay,
                questions = questions,
                algorithmVersion = SeededChallengeSets.ALGORITHM_VERSION,
            ),
        )
        val legacyJson = JSONObject(
            SessionEventJson.encodeLedger(LedgerState(pendingEvents = listOf(event)))
        ).apply {
            put("version", 1)
            getJSONArray("pending").getJSONObject(0).remove("dailyChallengeCode")
        }

        val restored = SessionEventJson.decodeLedger(legacyJson.toString())
            .pendingEvents.single() as QuizCompletionEvent

        assertTrue(checkNotNull(restored.dailyChallengeCode).startsWith("D0-"))
        assertTrue(
            SeededChallengeSets.isExactDailyCode(
                code = checkNotNull(restored.dailyChallengeCode),
                epochDay = epochDay,
                questions = restored.questions,
            )
        )
    }

    @Test
    fun `acknowledgement removes pending event and remembers its identity`() {
        val prefs = FakeSharedPreferences()
        val event = quizEvent("restored-session")
        val ledger = SessionEventLedger(prefs)
        ledger.append(event)

        assertTrue(ledger.markApplied(event.eventId))
        assertTrue(ledger.pendingEvents().isEmpty())
        assertTrue(ledger.hasCompletion(event.sessionId))
        assertFalse(ledger.markApplied(event.eventId))
        assertFalse(ledger.append(event))
    }

    @Test
    fun `partial replay keeps later events pending and distinct sessions independent`() {
        val prefs = FakeSharedPreferences()
        val first = quizEvent("session-a", createdAt = 1_000L)
        val second = quizEvent("session-b", createdAt = 2_000L)
        val ledger = SessionEventLedger(prefs)

        ledger.append(first)
        ledger.append(second)
        ledger.markApplied(first.eventId)

        assertTrue(ledger.hasCompletion(first.sessionId))
        assertTrue(ledger.hasCompletion(second.sessionId))
        assertEquals(listOf(second), SessionEventLedger(prefs).pendingEvents())
    }

    @Test
    fun `corrupt persisted state is discarded without blocking a new completion`() {
        val prefs = FakeSharedPreferences()
        prefs.edit().putString(SessionEventLedger.StateKey, "not-json").commit()
        val ledger = SessionEventLedger(prefs)
        val event = quizEvent("after-corruption")

        assertTrue(ledger.pendingEvents().isEmpty())
        assertTrue(ledger.append(event))
        assertEquals(listOf(event), ledger.pendingEvents())
    }

    @Test
    fun `pending queue is bounded without evicting unapplied completions`() {
        val prefs = FakeSharedPreferences()
        val ledger = SessionEventLedger(prefs)
        repeat(SessionEventLedger.MaxPendingEvents) { index ->
            assertTrue(ledger.append(quizEvent("pending-$index", index.toLong() + 1L)))
        }

        val failure = runCatching {
            ledger.append(quizEvent("pending-overflow", 100L))
        }.exceptionOrNull()

        assertTrue(failure is IllegalArgumentException)
        assertEquals(SessionEventLedger.MaxPendingEvents, ledger.pendingEvents().size)
        assertEquals("pending-0", ledger.pendingEvents().first().sessionId)
    }

    @Test
    fun `guessing completion codec preserves score outcomes and stable event id`() {
        val event = GuessCompletionEvent(
            sessionId = "guess-session",
            createdAtEpochMillis = 3_000L,
            difficulty = "Hard",
            topic = "Anime",
            outcomes = listOf(true, false, true),
            points = 210,
            totalRounds = 3,
            previousBestStreak = 2,
            resultingBestStreak = 3,
        )
        val prefs = FakeSharedPreferences()
        val ledger = SessionEventLedger(prefs)

        assertTrue(ledger.append(event))
        assertEquals(event, SessionEventLedger(prefs).pendingEvents().single())
        assertEquals("completion:guess-session", event.eventId)
        assertEquals(2, event.correctCount)
    }
}
