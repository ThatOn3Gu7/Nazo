package quiz.thaton3app.nazo.session

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import quiz.thaton3app.nazo.challenge.ChallengePackCatalog
import quiz.thaton3app.nazo.data.AdaptiveQuizState
import quiz.thaton3app.nazo.data.AdaptiveReason
import quiz.thaton3app.nazo.data.AdaptiveTier
import quiz.thaton3app.nazo.data.CategoryClimb
import quiz.thaton3app.nazo.data.ConfidenceMode
import quiz.thaton3app.nazo.data.ConfidenceRating
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.ReverseQuiz
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences
import quiz.thaton3app.nazo.daily.SeededChallengeSets
import quiz.thaton3app.nazo.modes.guessing_game.GuessPayload
import quiz.thaton3app.nazo.modes.guessing_game.GuessRoundResult
import quiz.thaton3app.nazo.records.RivalGhostSetup

class ActiveSessionStoreTest {
    private val now = 2_000_000_000_000L

    private fun question(id: Int, correct: String = "A$id") = Question(
        id = id,
        anime = "Exact AI Anime $id",
        theme = "LORE",
        difficulty = "Hard",
        text = "Generated question $id?",
        options = listOf("A$id", "B$id", "C$id", "D$id"),
        correctAnswer = correct,
        explanation = "Generated explanation $id",
    )

    private fun quiz(
        mode: String = "normal",
        destination: ActiveQuizSession.Destination = ActiveQuizSession.Destination.QUIZ,
    ) = ActiveQuizSession(
        savedAtEpochMs = now,
        destination = destination,
        mode = mode,
        questions = listOf(question(1), question(2), question(3)),
        userAnswers = listOf("A1"),
        currentQuestionIndex = 1,
        score = 1,
        difficulty = "Hard",
        aiGenerated = true,
        daily = false,
        pendingAnswer = "B2",
        pendingTimeUp = false,
        questionRemainingMs = 12_345L,
        quizElapsedMs = 44_000L,
        survivalWrongs = if (mode == "survival") 2 else 0,
        blitzRemainingMs = if (mode == "blitz") 31_000L else 0L,
        versusStage = 1,
        versusP1Score = 0,
        versusP1Answers = emptyList(),
    )

    @Test
    fun aiQuizRoundTripPreservesExactQuestionsProgressAndTimers() {
        val prefs = FakeSharedPreferences()
        val store = ActiveSessionStore(prefs) { now + 2_000L }
        val original = quiz()

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals(original, restored)
        assertEquals("Generated question 2?", restored.questions[1].text)
        assertEquals(listOf("A2", "B2", "C2", "D2"), restored.questions[1].options)
        assertEquals("B2", restored.pendingAnswer)
        assertTrue(restored.aiGenerated)
        assertEquals(GameplayTimerPhase.FROZEN, restored.questionTimerPhase)
        val restoredTimer = GameplayTimerState.restore(
            saved = SavedGameplayTimer(
                restored.questionTimerPhase,
                restored.questionRemainingMs,
            ),
            savedAtEpochMs = restored.savedAtEpochMs,
            nowEpochMs = now + 2_000L,
            nowElapsedMs = 10L,
        )
        assertEquals(12_345L, restoredTimer.remainingAt(10L))
    }

    @Test
    fun dailyRoundTripPreservesTheRunDayAndExactCodeAcrossMidnightRestoration() {
        val day = 23_456L
        val questions = quiz().questions
        val challengeCode = SeededChallengeSets.exactDailyCode(
            epochDay = day,
            questions = questions,
            algorithmVersion = SeededChallengeSets.ALGORITHM_VERSION,
        )
        val original = quiz().copy(
            questions = questions,
            daily = true,
            dailyEpochDay = day,
            dailyChallengeCode = challengeCode,
            aiGenerated = false,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now + 2_000L }

        store.save(original)

        val restored = store.load() as ActiveQuizSession
        assertTrue(restored.daily)
        assertEquals(day, restored.dailyEpochDay)
        assertEquals(challengeCode, restored.dailyChallengeCode)
    }

    @Test
    fun versionEightDailySnapshotGetsAnExactLegacyDeckCode() {
        val day = 23_456L
        val questions = quiz().questions
        val modern = quiz().copy(
            questions = questions,
            daily = true,
            dailyEpochDay = day,
            dailyChallengeCode = SeededChallengeSets.exactDailyCode(
                epochDay = day,
                questions = questions,
                algorithmVersion = SeededChallengeSets.ALGORITHM_VERSION,
            ),
            aiGenerated = false,
        )
        val legacyJson = JSONObject(ActiveSessionJson.encode(modern)).apply {
            put("version", 8)
            remove("dailyChallengeCode")
        }

        val restored = ActiveSessionJson.decode(legacyJson.toString()) as ActiveQuizSession

        assertTrue(checkNotNull(restored.dailyChallengeCode).startsWith("D0-"))
        assertTrue(
            SeededChallengeSets.isExactDailyCode(
                code = checkNotNull(restored.dailyChallengeCode),
                epochDay = day,
                questions = restored.questions,
            )
        )
    }

    @Test
    fun adaptiveControllerRoundTripPreservesItsNextTarget() {
        val original = quiz().copy(
            difficulty = "Adaptive",
            bossEnabled = true,
            adaptiveState = AdaptiveQuizState(
                tier = AdaptiveTier.HARD,
                strongStreak = 1,
                recentMisses = 0,
                shiftCount = 2,
                reason = AdaptiveReason.StrongPace,
            ),
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)

        assertEquals(original, store.load())
    }

    @Test
    fun categoryClimbRoundTripPreservesItsFiniteTierDeck() {
        val original = quiz(mode = CategoryClimb.MODE).copy(
            difficulty = CategoryClimb.LABEL,
            bossEnabled = false,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)

        assertEquals(original, store.load())
    }

    @Test
    fun reverseQuizRoundTripPreservesAnswerFirstPromptPairings() {
        val reversed = ReverseQuiz.transformDeck((1..5).map(::question))
        val original = quiz(mode = ReverseQuiz.MODE).copy(
            questions = reversed,
            userAnswers = listOf(reversed.first().correctAnswer),
            currentQuestionIndex = 1,
            score = 1,
            pendingAnswer = reversed[1].options.first(),
            bossEnabled = false,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals(original, restored)
        assertEquals(question(1).identity, restored.questions.first().identity)
    }

    @Test
    fun suddenDeathRoundTripPreservesOneLifeModeAndPendingGrade() {
        val original = quiz(mode = "sudden-death").copy(
            survivalWrongs = 1,
            pendingAnswer = "B2",
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals("sudden-death", restored.mode)
        assertEquals(1, restored.survivalWrongs)
        assertEquals("B2", restored.pendingAnswer)
        assertEquals(original, restored)
    }

    @Test
    fun confidenceHintRoundTripRestoresAssistedStateBeforeAnAnswerIsChosen() {
        val original = quiz(mode = ConfidenceMode.MODE).copy(
            pendingAnswer = null,
            confidenceResponses = listOf(
                ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = false)
            ),
            confidenceHintsRemaining = 0,
            confidenceCurrentHintUsed = true,
            questionTimerPhase = GameplayTimerPhase.RUNNING,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals(original, restored)
        assertEquals(0, restored.confidenceHintsRemaining)
        assertTrue(restored.confidenceCurrentHintUsed)
        assertNull(restored.confidencePendingAnswer)
        assertNull(restored.pendingAnswer)
    }

    @Test
    fun confidencePromptRoundTripFreezesAnswerTimerAndAssistedEvidenceBeforeReveal() {
        val original = quiz(mode = ConfidenceMode.MODE).copy(
            pendingAnswer = null,
            confidenceResponses = listOf(
                ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = false)
            ),
            confidenceHintsRemaining = 0,
            confidenceCurrentHintUsed = true,
            confidencePendingAnswer = "B2",
            confidencePendingAssisted = true,
            confidencePendingResponse = null,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now + 5_000L }

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals(original, restored)
        assertEquals("B2", restored.confidencePendingAnswer)
        assertEquals(0, restored.confidenceHintsRemaining)
        assertTrue(restored.confidenceCurrentHintUsed)
        assertTrue(restored.confidencePendingAssisted)
        assertEquals(12_345L, restored.questionRemainingMs)
        assertNull(restored.pendingAnswer)
        assertNull(restored.confidencePendingResponse)
    }

    @Test
    fun confidenceRevealRoundTripKeepsRatingUntilThePlayerAdvances() {
        val response = ConfidenceResponse(ConfidenceRating.PRETTY_SURE, assisted = true)
        val original = quiz(mode = ConfidenceMode.MODE).copy(
            confidenceResponses = listOf(
                ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = false)
            ),
            confidenceHintsRemaining = 0,
            confidenceCurrentHintUsed = true,
            confidencePendingResponse = response,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)
        val restored = store.load() as ActiveQuizSession

        assertEquals(original, restored)
        assertEquals("B2", restored.pendingAnswer)
        assertEquals(response, restored.confidencePendingResponse)
        assertNull(restored.confidencePendingAnswer)
        assertFalse(restored.confidencePendingAssisted)
    }

    @Test
    fun versionFiveSnapshotDefaultsAllConfidenceStateOff() {
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(quiz())
            .replace("\"version\":9", "\"version\":5")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertTrue(restored.confidenceResponses.isEmpty())
        assertEquals(-1, restored.confidenceHintsRemaining)
        assertFalse(restored.confidenceCurrentHintUsed)
        assertNull(restored.confidencePendingAnswer)
        assertFalse(restored.confidencePendingAssisted)
        assertNull(restored.confidencePendingResponse)
    }

    @Test
    fun confidenceSnapshotRejectsAssistedEvidenceWithoutALockedAnswer() {
        val invalid = quiz(mode = ConfidenceMode.MODE).copy(
            pendingAnswer = null,
            confidenceResponses = listOf(
                ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = false)
            ),
            confidencePendingAssisted = true,
            questionTimerPhase = GameplayTimerPhase.RUNNING,
        )

        try {
            ActiveSessionStore(FakeSharedPreferences()) { now }.save(invalid)
            fail("orphaned assisted evidence should not be persisted")
        } catch (_: IllegalArgumentException) {
            // The assisted bit belongs only to the private answer-lock stage.
        }
    }

    @Test
    fun friendlyRivalSetupSurvivesProcessRestore() {
        val original = quiz().copy(
            rivalSetup = RivalGhostSetup("Naruto", "Hard", 3),
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)

        assertEquals(original, store.load())
    }

    @Test
    fun curatedChallengePackIdentitySurvivesProcessRestore() {
        val pack = ChallengePackCatalog.all.first()
        val original = ActiveQuizSession(
            savedAtEpochMs = now,
            destination = ActiveQuizSession.Destination.QUIZ,
            mode = "normal",
            questions = pack.questions,
            userAnswers = listOf(pack.questions.first().correctAnswer),
            currentQuestionIndex = 1,
            score = 1,
            difficulty = pack.difficulty,
            aiGenerated = false,
            daily = false,
            pendingAnswer = null,
            pendingTimeUp = false,
            questionRemainingMs = 10_000L,
            quizElapsedMs = 20_000L,
            survivalWrongs = 0,
            blitzRemainingMs = 0L,
            versusStage = 1,
            versusP1Score = 0,
            versusP1Answers = emptyList(),
            challengePackId = pack.id,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)

        assertEquals(original, store.load())
    }

    @Test
    fun versionFourSnapshotDefaultsChallengePackIdentityOff() {
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(quiz())
            .replace("\"version\":9", "\"version\":4")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertNull(restored.challengePackId)
    }

    @Test
    fun versionThreeSnapshotDefaultsRivalSetupOff() {
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(
            quiz().copy(rivalSetup = RivalGhostSetup("Naruto", "Hard", 3))
        ).replace("\"version\":9", "\"version\":3")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertNull(restored.rivalSetup)
    }

    @Test
    fun versionTwoQuizSnapshotKeepsAdaptiveStateAndDefaultsBossOff() {
        val prefs = FakeSharedPreferences()
        val adaptive = AdaptiveQuizState(
            tier = AdaptiveTier.HARD,
            strongStreak = 1,
            recentMisses = 0,
            shiftCount = 2,
            reason = AdaptiveReason.StrongPace,
        )
        val legacy = ActiveSessionJson.encode(
            quiz().copy(
                difficulty = "Adaptive",
                adaptiveState = adaptive,
                bossEnabled = true,
            )
        ).replace("\"version\":9", "\"version\":2")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertEquals(adaptive, restored.adaptiveState)
        assertFalse(restored.bossEnabled)
    }

    @Test
    fun versionOneQuizSnapshotStillRestoresWithoutAdaptiveOrBossState() {
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(quiz().copy(bossEnabled = true))
            .replace("\"version\":9", "\"version\":1")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertEquals("Hard", restored.difficulty)
        assertEquals("legacy-quiz-$now", restored.sessionId)
        assertNull(restored.adaptiveState)
        assertFalse(restored.bossEnabled)
    }

    @Test
    fun survivalAndBlitzModeSpecificStateRoundTrips() {
        listOf(quiz("survival"), quiz("blitz")).forEach { original ->
            val prefs = FakeSharedPreferences()
            val store = ActiveSessionStore(prefs) { now }
            store.save(original)
            val restored = store.load()
            assertEquals(original, restored)
        }
    }

    @Test
    fun versusHandoffRestoresPlayerOneAnswersWithoutStartingPlayerTwoOver() {
        val questions = listOf(question(1), question(2))
        val handoff = ActiveQuizSession(
            savedAtEpochMs = now,
            destination = ActiveQuizSession.Destination.VERSUS_HANDOFF,
            mode = "versus",
            questions = questions,
            userAnswers = emptyList(),
            currentQuestionIndex = 0,
            score = 0,
            difficulty = "Medium",
            aiGenerated = true,
            daily = false,
            pendingAnswer = null,
            pendingTimeUp = false,
            questionRemainingMs = 0L,
            quizElapsedMs = 30_000L,
            survivalWrongs = 0,
            blitzRemainingMs = 0L,
            versusStage = 2,
            versusP1Score = 1,
            versusP1Answers = listOf("A1", "B2"),
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(handoff)

        assertEquals(handoff, store.load())
    }

    @Test
    fun guessingRoundTripPreservesPayloadResultsAndReveal() {
        val payload = GuessPayload(
            targetEntity = "Satoru Gojo",
            aliases = listOf("Gojo"),
            imageQuery = "Satoru Gojo Jujutsu Kaisen",
            easyMediumOptions = listOf("Satoru Gojo", "Yuji", "Megumi", "Nobara"),
            hardAutocompletePool = listOf("Satoru Gojo", "Yuji", "Megumi", "Nobara"),
        )
        val result = GuessRoundResult(
            round = 1,
            target = "Satoru Gojo",
            aliases = listOf("Gojo"),
            imageQuery = payload.imageQuery,
            correct = true,
            answerText = "Gojo",
            points = 120,
            remainingFraction = 0.5f,
        )
        val original = ActiveGuessSession(
            savedAtEpochMs = now,
            topic = "Jujutsu Kaisen",
            difficulty = "Medium",
            totalRounds = 3,
            round = 1,
            score = 120,
            results = listOf(result),
            roundResult = result,
            phase = SavedGuessPhase.Playing(payload, "https://example.test/gojo.jpg"),
            roundTimerStarted = true,
            roundRemainingMs = 9_000L,
        )
        val store = ActiveSessionStore(FakeSharedPreferences()) { now }

        store.save(original)

        assertEquals(original, store.load())
    }

    @Test
    fun versionSixGuessSnapshotGetsADeterministicLegacySessionId() {
        val modern = ActiveGuessSession(
            savedAtEpochMs = now,
            topic = "Anime",
            difficulty = "Easy",
            totalRounds = 1,
            round = 1,
            score = 0,
            results = emptyList(),
            roundResult = null,
            phase = SavedGuessPhase.Preparing,
            roundTimerStarted = false,
            roundRemainingMs = 0L,
        )
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(modern)
            .replace("\"version\":9", "\"version\":6")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveGuessSession

        assertEquals("legacy-guess-$now", restored.sessionId)
    }

    @Test
    fun schemaEightRoundTripsPausedAndZeroValuedTerminalTimers() {
        val paused = quiz().copy(
            pendingAnswer = null,
            questionRemainingMs = 7_500L,
            questionTimerPhase = GameplayTimerPhase.PAUSED,
        )
        val frozenAtZero = quiz().copy(
            questionRemainingMs = 0L,
            questionTimerPhase = GameplayTimerPhase.FROZEN,
        )
        val expired = quiz().copy(
            pendingAnswer = null,
            questionRemainingMs = 0L,
            questionTimerPhase = GameplayTimerPhase.EXPIRED,
        )

        listOf(paused, frozenAtZero, expired).forEach { original ->
            val store = ActiveSessionStore(FakeSharedPreferences()) { now }
            store.save(original)
            assertEquals(original, store.load())
        }
    }

    @Test
    fun versionSevenSnapshotsInferTimerPhasesFromLegacyFields() {
        val running = quiz().copy(
            pendingAnswer = null,
            questionTimerPhase = GameplayTimerPhase.RUNNING,
        )
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(running)
            .replace("\"version\":9", "\"version\":7")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveQuizSession

        assertEquals(GameplayTimerPhase.RUNNING, restored.questionTimerPhase)
        assertEquals(GameplayTimerPhase.NOT_STARTED, restored.blitzTimerPhase)
    }

    @Test
    fun versionSevenGuessSnapshotInfersExpiredStartedTimerAtZero() {
        val payload = GuessPayload(
            targetEntity = "Satoru Gojo",
            aliases = listOf("Gojo"),
            imageQuery = "Satoru Gojo Jujutsu Kaisen",
            easyMediumOptions = listOf("Satoru Gojo", "Yuji", "Megumi", "Nobara"),
            hardAutocompletePool = listOf("Satoru Gojo", "Yuji", "Megumi", "Nobara"),
        )
        val modern = ActiveGuessSession(
            savedAtEpochMs = now,
            topic = "Jujutsu Kaisen",
            difficulty = "Medium",
            totalRounds = 3,
            round = 1,
            score = 0,
            results = emptyList(),
            roundResult = null,
            phase = SavedGuessPhase.Playing(payload, null),
            roundTimerStarted = true,
            roundRemainingMs = 0L,
            roundTimerPhase = GameplayTimerPhase.EXPIRED,
        )
        val prefs = FakeSharedPreferences()
        val legacy = ActiveSessionJson.encode(modern)
            .replace("\"version\":9", "\"version\":7")
        prefs.edit().putString(ActiveSessionStore.KEY, legacy).commit()

        val restored = ActiveSessionStore(prefs) { now }.load() as ActiveGuessSession

        assertEquals(GameplayTimerPhase.EXPIRED, restored.roundTimerPhase)
    }

    @Test
    fun schemaEightRejectsUnknownTimerPhases() {
        val malformed = ActiveSessionJson.encode(quiz()).replace(
            "\"questionTimerPhase\":\"FROZEN\"",
            "\"questionTimerPhase\":\"BROKEN\"",
        )

        try {
            ActiveSessionJson.decode(malformed)
            fail("unknown timer phase should be rejected")
        } catch (_: IllegalArgumentException) {
            // Enum decoding is intentionally strict.
        }
    }

    @Test
    fun timerPhaseValueInvariantsRejectImpossibleSnapshots() {
        val invalid = listOf(
            quiz().copy(
                pendingAnswer = null,
                questionRemainingMs = 0L,
                questionTimerPhase = GameplayTimerPhase.RUNNING,
            ),
            quiz().copy(
                pendingAnswer = null,
                questionRemainingMs = 1L,
                questionTimerPhase = GameplayTimerPhase.EXPIRED,
            ),
            quiz().copy(
                blitzRemainingMs = 1L,
                blitzTimerPhase = GameplayTimerPhase.RUNNING,
            ),
        )

        invalid.forEach { snapshot ->
            try {
                ActiveSessionJson.encode(snapshot)
                fail("impossible timer snapshot should be rejected")
            } catch (_: IllegalArgumentException) {
                // Phase/value and mode ownership are validated together.
            }
        }
    }

    @Test
    fun staleFutureAndCorruptSessionsAreClearedInsteadOfResumed() {
        val stalePrefs = FakeSharedPreferences()
        ActiveSessionStore(stalePrefs) { now }.save(
            quiz().copy(savedAtEpochMs = now - ActiveSessionStore.MAX_AGE_MS - 1L)
        )
        assertNull(ActiveSessionStore(stalePrefs) { now }.load())
        assertFalse(stalePrefs.contains(ActiveSessionStore.KEY))

        val futurePrefs = FakeSharedPreferences()
        ActiveSessionStore(futurePrefs) { now }.save(quiz().copy(savedAtEpochMs = now + 1L))
        assertNull(ActiveSessionStore(futurePrefs) { now }.load())

        val corruptPrefs = FakeSharedPreferences()
        corruptPrefs.edit().putString(ActiveSessionStore.KEY, "{not-json").commit()
        assertNull(ActiveSessionStore(corruptPrefs) { now }.load())
        assertFalse(corruptPrefs.contains(ActiveSessionStore.KEY))
    }

    @Test
    fun structuralValidationRejectsImpossibleQuizProgress() {
        val invalid = quiz().copy(
            userAnswers = listOf("A1", "B2"),
            currentQuestionIndex = 1,
            score = 2,
        )

        try {
            ActiveSessionStore(FakeSharedPreferences()) { now }.save(invalid)
            fail("invalid progress should not be persisted")
        } catch (_: IllegalArgumentException) {
            // Expected: answers cannot exceed the current question index.
        }
    }

    @Test
    fun clearRemovesCompletedOrQuitSession() {
        val prefs = FakeSharedPreferences()
        val store = ActiveSessionStore(prefs) { now }
        store.save(quiz())
        assertTrue(prefs.contains(ActiveSessionStore.KEY))

        store.clear()

        assertNull(store.load())
    }
}
