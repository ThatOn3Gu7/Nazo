package quiz.thaton3app.nazo.session

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import quiz.thaton3app.nazo.challenge.ChallengePackCatalog
import quiz.thaton3app.nazo.data.AdaptiveDifficulty
import quiz.thaton3app.nazo.data.AdaptiveQuizState
import quiz.thaton3app.nazo.data.AdaptiveReason
import quiz.thaton3app.nazo.data.AdaptiveTier
import quiz.thaton3app.nazo.data.CategoryClimb
import quiz.thaton3app.nazo.data.ConfidenceMode
import quiz.thaton3app.nazo.data.ConfidenceRating
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuestionIdentity
import quiz.thaton3app.nazo.data.ReverseQuiz
import quiz.thaton3app.nazo.data.SuddenDeath
import quiz.thaton3app.nazo.daily.SeededChallengeSets
import quiz.thaton3app.nazo.modes.guessing_game.GuessPayload
import quiz.thaton3app.nazo.modes.guessing_game.GuessRoundResult
import quiz.thaton3app.nazo.records.RivalGhostPolicy
import quiz.thaton3app.nazo.records.RivalGhostSetup

/** Persisted state for a game that has started but has not been quit or completed. */
sealed interface ActiveSessionSnapshot {
    val savedAtEpochMs: Long
    val sessionId: String
}

data class ActiveQuizSession(
    override val savedAtEpochMs: Long,
    override val sessionId: String = "legacy-$savedAtEpochMs",
    val destination: Destination,
    val mode: String,
    val questions: List<Question>,
    val userAnswers: List<String?>,
    val currentQuestionIndex: Int,
    val score: Int,
    val difficulty: String,
    val aiGenerated: Boolean,
    val daily: Boolean,
    /** Local calendar day that selected the Daily run; stable across midnight/restoration. */
    val dailyEpochDay: Long? = null,
    /** Versioned fingerprint of the exact persisted Daily deck and option order. */
    val dailyChallengeCode: String? = null,
    val pendingAnswer: String?,
    val pendingTimeUp: Boolean,
    val questionRemainingMs: Long,
    val quizElapsedMs: Long,
    val survivalWrongs: Int,
    val blitzRemainingMs: Long,
    val versusStage: Int,
    val versusP1Score: Int,
    val versusP1Answers: List<String?>,
    val adaptiveState: AdaptiveQuizState? = null,
    /** True when the final question is the reserved, higher-value Boss Finale. */
    val bossEnabled: Boolean = false,
    /** Eligible finite-Quiz setup whose local ghost should survive process restore. */
    val rivalSetup: RivalGhostSetup? = null,
    /** Shipped curated-pack identity; questions are checked against that catalog entry. */
    val challengePackId: String? = null,
    /** Completed Confidence Mode self-assessments, parallel to [userAnswers]. */
    val confidenceResponses: List<ConfidenceResponse> = emptyList(),
    /** Remaining run-wide hints; -1 means the untouched supply can be derived from length. */
    val confidenceHintsRemaining: Int = -1,
    /** Whether the current question used its hint before answer/rating/reveal. */
    val confidenceCurrentHintUsed: Boolean = false,
    /** Answer locked before correctness is revealed; the question timer is frozen. */
    val confidencePendingAnswer: String? = null,
    /** Whether that locked answer used a hint; survives restoration before rating. */
    val confidencePendingAssisted: Boolean = false,
    /** Rating for the currently revealed answer, persisted until Next is tapped. */
    val confidencePendingResponse: ConfidenceResponse? = null,
    /** Shared countdown lifecycle; defaults preserve pre-v8 constructor behaviour. */
    val questionTimerPhase: GameplayTimerPhase = when {
        pendingTimeUp -> GameplayTimerPhase.EXPIRED
        pendingAnswer != null || confidencePendingAnswer != null -> GameplayTimerPhase.FROZEN
        questionRemainingMs == 0L && destination == Destination.VERSUS_HANDOFF ->
            GameplayTimerPhase.NOT_STARTED
        questionRemainingMs == 0L -> GameplayTimerPhase.EXPIRED
        else -> GameplayTimerPhase.RUNNING
    },
    val blitzTimerPhase: GameplayTimerPhase = if (mode == "blitz") {
        if (blitzRemainingMs > 0L) GameplayTimerPhase.RUNNING else GameplayTimerPhase.EXPIRED
    } else {
        GameplayTimerPhase.NOT_STARTED
    },
) : ActiveSessionSnapshot {
    enum class Destination { QUIZ, VERSUS_HANDOFF }
}

sealed interface SavedGuessPhase {
    data object Preparing : SavedGuessPhase
    data class Playing(val payload: GuessPayload, val imageUrl: String?) : SavedGuessPhase
    data class Error(val message: String, val offline: Boolean) : SavedGuessPhase
}

data class ActiveGuessSession(
    override val savedAtEpochMs: Long,
    override val sessionId: String = "legacy-$savedAtEpochMs",
    val topic: String,
    val difficulty: String,
    val totalRounds: Int,
    val round: Int,
    val score: Int,
    val results: List<GuessRoundResult>,
    val roundResult: GuessRoundResult?,
    val phase: SavedGuessPhase,
    val roundTimerStarted: Boolean,
    val roundRemainingMs: Long,
    val roundTimerPhase: GameplayTimerPhase = when {
        !roundTimerStarted -> GameplayTimerPhase.NOT_STARTED
        roundResult != null -> GameplayTimerPhase.FROZEN
        roundRemainingMs == 0L -> GameplayTimerPhase.EXPIRED
        else -> GameplayTimerPhase.RUNNING
    },
) : ActiveSessionSnapshot

/**
 * Small private checkpoint store for process-death recovery.
 *
 * It is deliberately separate from backup data: an in-flight game is local,
 * short-lived state, not portable user data. Snapshots expire after [MAX_AGE_MS]
 * so reopening Nazo days later never resurrects an abandoned run.
 */
class ActiveSessionStore internal constructor(
    private val prefs: SharedPreferences,
    private val nowEpochMs: () -> Long = System::currentTimeMillis,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE),
    )

    fun save(snapshot: ActiveSessionSnapshot) {
        prefs.edit().putString(KEY, ActiveSessionJson.encode(snapshot)).apply()
    }

    fun load(): ActiveSessionSnapshot? {
        val raw = try {
            prefs.getString(KEY, null)
        } catch (_: ClassCastException) {
            clear()
            return null
        } ?: return null

        val snapshot = try {
            ActiveSessionJson.decode(raw)
        } catch (_: JSONException) {
            clear()
            return null
        } catch (_: IllegalArgumentException) {
            clear()
            return null
        }
        val age = nowEpochMs() - snapshot.savedAtEpochMs
        if (age !in 0L..MAX_AGE_MS) {
            clear()
            return null
        }
        return snapshot
    }

    fun clear() {
        // Completion/quit must be durable before navigation leaves gameplay;
        // otherwise an immediate process kill could resurrect a finished run.
        prefs.edit().remove(KEY).commit()
    }

    companion object {
        internal const val STORE = "nazo_active_session"
        internal const val KEY = "active_session_v1"
        internal const val MAX_AGE_MS = 6L * 60L * 60L * 1_000L

        /** Remaining timer value after time spent outside the process. */
        fun remainingAfterRestore(
            remainingAtSaveMs: Long,
            savedAtEpochMs: Long,
            nowEpochMs: Long,
        ): Long {
            require(remainingAtSaveMs >= 0L)
            if (remainingAtSaveMs == 0L) return 0L
            return GameplayTimerState.restore(
                saved = SavedGameplayTimer(GameplayTimerPhase.RUNNING, remainingAtSaveMs),
                savedAtEpochMs = savedAtEpochMs,
                nowEpochMs = nowEpochMs,
                nowElapsedMs = 0L,
            ).remainingAt(0L)
        }
    }
}

internal object ActiveSessionJson {
    private const val VERSION = 9
    private const val MAX_QUESTIONS = 200
    private const val MAX_TEXT = 20_000
    private const val MAX_TIMER_MS = ActiveSessionStore.MAX_AGE_MS

    fun encode(snapshot: ActiveSessionSnapshot): String {
        when (snapshot) {
            is ActiveQuizSession -> validateQuiz(snapshot)
            is ActiveGuessSession -> validateGuess(snapshot)
        }
        return JSONObject().apply {
            put("version", VERSION)
            put("savedAt", snapshot.savedAtEpochMs)
            put("sessionId", snapshot.sessionId)
            when (snapshot) {
                is ActiveQuizSession -> {
                    put("kind", "quiz")
                    put("destination", snapshot.destination.name)
                    put("mode", snapshot.mode)
                    put("questions", JSONArray().apply { snapshot.questions.forEach { put(questionJson(it)) } })
                    put("answers", nullableStrings(snapshot.userAnswers))
                    put("index", snapshot.currentQuestionIndex)
                    put("score", snapshot.score)
                    put("difficulty", snapshot.difficulty)
                    put("ai", snapshot.aiGenerated)
                    put("daily", snapshot.daily)
                    put("dailyEpochDay", snapshot.dailyEpochDay ?: JSONObject.NULL)
                    put("dailyChallengeCode", snapshot.dailyChallengeCode ?: JSONObject.NULL)
                    put("pendingAnswer", snapshot.pendingAnswer ?: JSONObject.NULL)
                    put("pendingTimeUp", snapshot.pendingTimeUp)
                    put("questionRemainingMs", snapshot.questionRemainingMs)
                    put("quizElapsedMs", snapshot.quizElapsedMs)
                    put("survivalWrongs", snapshot.survivalWrongs)
                    put("blitzRemainingMs", snapshot.blitzRemainingMs)
                    put("versusStage", snapshot.versusStage)
                    put("versusP1Score", snapshot.versusP1Score)
                    put("versusP1Answers", nullableStrings(snapshot.versusP1Answers))
                    put("adaptive", snapshot.adaptiveState?.let(::adaptiveJson) ?: JSONObject.NULL)
                    put("bossEnabled", snapshot.bossEnabled)
                    put("rivalSetup", snapshot.rivalSetup?.let(::rivalSetupJson) ?: JSONObject.NULL)
                    put("challengePackId", snapshot.challengePackId ?: JSONObject.NULL)
                    put(
                        "confidenceResponses",
                        JSONArray().apply {
                            snapshot.confidenceResponses.forEach { put(confidenceResponseJson(it)) }
                        },
                    )
                    put("confidenceHintsRemaining", snapshot.confidenceHintsRemaining)
                    put("confidenceCurrentHintUsed", snapshot.confidenceCurrentHintUsed)
                    put(
                        "confidencePendingAnswer",
                        snapshot.confidencePendingAnswer ?: JSONObject.NULL,
                    )
                    put("confidencePendingAssisted", snapshot.confidencePendingAssisted)
                    put(
                        "confidencePendingResponse",
                        snapshot.confidencePendingResponse
                            ?.let(::confidenceResponseJson)
                            ?: JSONObject.NULL,
                    )
                    put("questionTimerPhase", snapshot.questionTimerPhase.name)
                    put("blitzTimerPhase", snapshot.blitzTimerPhase.name)
                }
                is ActiveGuessSession -> {
                    put("kind", "guess")
                    put("topic", snapshot.topic)
                    put("difficulty", snapshot.difficulty)
                    put("totalRounds", snapshot.totalRounds)
                    put("round", snapshot.round)
                    put("score", snapshot.score)
                    put("results", JSONArray().apply { snapshot.results.forEach { put(resultJson(it)) } })
                    put("roundResult", snapshot.roundResult?.let(::resultJson) ?: JSONObject.NULL)
                    put("roundTimerStarted", snapshot.roundTimerStarted)
                    put("roundRemainingMs", snapshot.roundRemainingMs)
                    put("roundTimerPhase", snapshot.roundTimerPhase.name)
                    put("phase", phaseJson(snapshot.phase))
                }
            }
        }.toString()
    }

    fun decode(raw: String): ActiveSessionSnapshot {
        val o = JSONObject(raw)
        val version = o.strictInt("version")
        require(version in 1..VERSION) { "Unsupported active-session version" }
        val savedAt = o.strictLong("savedAt")
        require(savedAt > 0L) { "Invalid active-session timestamp" }
        return when (o.strictString("kind")) {
            "quiz" -> decodeQuiz(o, savedAt, version).also(::validateQuiz)
            "guess" -> decodeGuess(o, savedAt, version).also(::validateGuess)
            else -> throw IllegalArgumentException("Unknown active-session kind")
        }
    }

    private fun decodeQuiz(o: JSONObject, savedAt: Long, version: Int): ActiveQuizSession {
        val mode = o.strictString("mode")
        val questions = restoreQuestionIdentities(
            mode = mode,
            questions = o.strictArray("questions").objects(::questionFromJson),
        )
        val daily = o.strictBoolean("daily")
        val dailyEpochDay = if (version >= 7 && !o.isNull("dailyEpochDay")) {
            o.strictLong("dailyEpochDay")
        } else if (version < 7 && daily) {
            (savedAt + java.util.TimeZone.getDefault().getOffset(savedAt)) / 86_400_000L
        } else {
            null
        }
        val dailyChallengeCode = when {
            !daily -> null
            version >= 9 -> o.nullableString("dailyChallengeCode")
            dailyEpochDay != null -> SeededChallengeSets.exactDailyCode(
                epochDay = dailyEpochDay,
                questions = questions,
                algorithmVersion = 0,
            )
            else -> null
        }
        return ActiveQuizSession(
            savedAtEpochMs = savedAt,
            sessionId = if (version >= 7) o.strictString("sessionId") else "legacy-quiz-$savedAt",
            destination = ActiveQuizSession.Destination.valueOf(o.strictString("destination")),
            mode = mode,
            questions = questions,
            userAnswers = nullableStringList(o.strictArray("answers")),
            currentQuestionIndex = o.strictInt("index"),
            score = o.strictInt("score"),
            difficulty = o.strictString("difficulty"),
            aiGenerated = o.strictBoolean("ai"),
            daily = daily,
            dailyEpochDay = dailyEpochDay,
            dailyChallengeCode = dailyChallengeCode,
            pendingAnswer = o.nullableString("pendingAnswer"),
            pendingTimeUp = o.strictBoolean("pendingTimeUp"),
            questionRemainingMs = o.strictLong("questionRemainingMs"),
            quizElapsedMs = o.strictLong("quizElapsedMs"),
            survivalWrongs = o.strictInt("survivalWrongs"),
            blitzRemainingMs = o.strictLong("blitzRemainingMs"),
            versusStage = o.strictInt("versusStage"),
            versusP1Score = o.strictInt("versusP1Score"),
            versusP1Answers = nullableStringList(o.strictArray("versusP1Answers")),
            adaptiveState = if (version >= 2 && !o.isNull("adaptive")) {
                adaptiveFromJson(o.strictObject("adaptive"))
            } else {
                null
            },
            bossEnabled = version >= 3 && o.strictBoolean("bossEnabled"),
            rivalSetup = if (version >= 4 && !o.isNull("rivalSetup")) {
                rivalSetupFromJson(o.strictObject("rivalSetup"))
            } else {
                null
            },
            challengePackId = if (version >= 5) o.nullableString("challengePackId") else null,
            confidenceResponses = if (version >= 6) {
                o.strictArray("confidenceResponses").objects(::confidenceResponseFromJson)
            } else {
                emptyList()
            },
            confidenceHintsRemaining = if (version >= 6) {
                o.strictInt("confidenceHintsRemaining")
            } else {
                -1
            },
            confidenceCurrentHintUsed = if (version >= 6) {
                o.strictBoolean("confidenceCurrentHintUsed")
            } else {
                false
            },
            confidencePendingAnswer = if (version >= 6) {
                o.nullableString("confidencePendingAnswer")
            } else {
                null
            },
            confidencePendingAssisted = if (version >= 6) {
                o.strictBoolean("confidencePendingAssisted")
            } else {
                false
            },
            confidencePendingResponse = if (version >= 6 && !o.isNull("confidencePendingResponse")) {
                confidenceResponseFromJson(o.strictObject("confidencePendingResponse"))
            } else {
                null
            },
            questionTimerPhase = if (version >= 8) {
                GameplayTimerPhase.valueOf(o.strictString("questionTimerPhase"))
            } else {
                legacyQuestionTimerPhase(o, version)
            },
            blitzTimerPhase = if (version >= 8) {
                GameplayTimerPhase.valueOf(o.strictString("blitzTimerPhase"))
            } else if (o.strictString("mode") == "blitz") {
                if (o.strictLong("blitzRemainingMs") > 0L) {
                    GameplayTimerPhase.RUNNING
                } else {
                    GameplayTimerPhase.EXPIRED
                }
            } else {
                GameplayTimerPhase.NOT_STARTED
            },
        )
    }

    private fun legacyQuestionTimerPhase(o: JSONObject, version: Int): GameplayTimerPhase = when {
        o.strictBoolean("pendingTimeUp") -> GameplayTimerPhase.EXPIRED
        o.nullableString("pendingAnswer") != null -> GameplayTimerPhase.FROZEN
        version >= 6 && o.nullableString("confidencePendingAnswer") != null ->
            GameplayTimerPhase.FROZEN
        o.strictLong("questionRemainingMs") == 0L &&
            o.strictString("destination") == ActiveQuizSession.Destination.VERSUS_HANDOFF.name ->
            GameplayTimerPhase.NOT_STARTED
        o.strictLong("questionRemainingMs") == 0L -> GameplayTimerPhase.EXPIRED
        else -> GameplayTimerPhase.RUNNING
    }

    private fun decodeGuess(o: JSONObject, savedAt: Long, version: Int) = ActiveGuessSession(
        savedAtEpochMs = savedAt,
        sessionId = if (version >= 7) o.strictString("sessionId") else "legacy-guess-$savedAt",
        topic = o.strictString("topic"),
        difficulty = o.strictString("difficulty"),
        totalRounds = o.strictInt("totalRounds"),
        round = o.strictInt("round"),
        score = o.strictInt("score"),
        results = o.strictArray("results").objects(::resultFromJson),
        roundResult = if (o.isNull("roundResult")) null else resultFromJson(o.strictObject("roundResult")),
        phase = phaseFromJson(o.strictObject("phase")),
        roundTimerStarted = o.strictBoolean("roundTimerStarted"),
        roundRemainingMs = o.strictLong("roundRemainingMs"),
        roundTimerPhase = if (version >= 8) {
            GameplayTimerPhase.valueOf(o.strictString("roundTimerPhase"))
        } else {
            when {
                !o.strictBoolean("roundTimerStarted") -> GameplayTimerPhase.NOT_STARTED
                !o.isNull("roundResult") -> GameplayTimerPhase.FROZEN
                o.strictLong("roundRemainingMs") == 0L -> GameplayTimerPhase.EXPIRED
                else -> GameplayTimerPhase.RUNNING
            }
        },
    )

    private fun validateQuiz(s: ActiveQuizSession) {
        require(s.sessionId.matches(Regex("[A-Za-z0-9_-]{8,100}")))
        require(
            s.mode in setOf(
                "normal",
                "survival",
                SuddenDeath.MODE,
                ConfidenceMode.MODE,
                CategoryClimb.MODE,
                ReverseQuiz.MODE,
                "blitz",
                "versus",
            )
        )
        require(s.questions.isNotEmpty() && s.questions.size <= MAX_QUESTIONS)
        require(s.currentQuestionIndex in s.questions.indices)
        require(s.userAnswers.size == s.currentQuestionIndex)
        require(s.userAnswers.size <= s.questions.size)
        require(s.score == correctCount(s.questions, s.userAnswers))
        require(s.score in 0..s.userAnswers.size)
        require(s.difficulty.isNotBlank() && s.difficulty.length <= 100)
        require(s.daily == (s.dailyEpochDay != null))
        require(s.daily == (s.dailyChallengeCode != null))
        require(s.dailyEpochDay == null || s.dailyEpochDay >= 0L)
        if (s.daily) {
            require(
                SeededChallengeSets.isExactDailyCode(
                    code = checkNotNull(s.dailyChallengeCode),
                    epochDay = checkNotNull(s.dailyEpochDay),
                    questions = s.questions,
                )
            )
        }
        if (AdaptiveDifficulty.isAdaptive(s.difficulty)) {
            require(s.mode == "normal" && !s.daily && s.adaptiveState != null)
        } else {
            require(s.adaptiveState == null)
        }
        if (s.bossEnabled) require(s.mode == "normal" && !s.daily)
        s.rivalSetup?.let { setup ->
            require(s.mode == "normal" && !s.daily && s.challengePackId == null)
            require(RivalGhostPolicy.normalize(setup) == setup)
            require(setup.difficulty == s.difficulty)
            require(setup.questionCount == s.questions.size)
        }
        s.challengePackId?.let { id ->
            val pack = ChallengePackCatalog.find(id)
                ?: throw IllegalArgumentException("Unknown challenge pack")
            require(s.mode == "normal" && !s.daily && !s.aiGenerated)
            require(s.adaptiveState == null && !s.bossEnabled && s.rivalSetup == null)
            require(s.difficulty == pack.difficulty)
            require(s.questions == pack.questions)
        }
        s.adaptiveState?.let { adaptive ->
            require(adaptive.strongStreak in 0..1)
            require(adaptive.recentMisses in 0..3)
            require(adaptive.shiftCount in 0..s.questions.size)
        }
        if (s.mode == ReverseQuiz.MODE) {
            require(!s.daily && !s.bossEnabled)
            require(s.adaptiveState == null && s.rivalSetup == null && s.challengePackId == null)
            require(s.questions.all { question ->
                question.text.contains("Which question does it match?") &&
                    ReverseQuiz.sourcePrompt(question) != null
            })
        }
        if (s.mode == CategoryClimb.MODE) {
            require(!s.daily && !s.bossEnabled)
            require(s.difficulty == CategoryClimb.LABEL)
            require(s.adaptiveState == null && s.rivalSetup == null && s.challengePackId == null)
            require(s.questions.all { AdaptiveTier.fromLabel(it.difficulty) != null })
        }
        if (s.mode == ConfidenceMode.MODE) {
            require(!s.daily && !s.bossEnabled)
            require(s.adaptiveState == null && s.rivalSetup == null && s.challengePackId == null)
            require(s.confidenceResponses.size == s.userAnswers.size)
            s.confidenceResponses.forEachIndexed { index, response ->
                require(response.rating != null || s.userAnswers[index] == null)
            }
            require(s.confidenceHintsRemaining in -1..3)
            require(!s.confidenceCurrentHintUsed || s.confidenceHintsRemaining >= 0)
            require(
                s.confidencePendingAnswer == null ||
                    s.confidencePendingAnswer in s.questions[s.currentQuestionIndex].options
            )
            require(
                s.confidencePendingAnswer == null ||
                    (s.pendingAnswer == null && !s.pendingTimeUp && s.confidencePendingResponse == null)
            )
            require(!s.confidencePendingAssisted || s.confidencePendingAnswer != null)
            if (s.confidencePendingAnswer != null) {
                require(s.confidencePendingAssisted == s.confidenceCurrentHintUsed)
            }
            require(s.confidencePendingAnswer == null || s.questionRemainingMs > 0L)
            require(
                s.confidencePendingResponse == null ||
                    s.pendingAnswer != null || s.pendingTimeUp
            )
            require(
                (s.pendingAnswer != null || s.pendingTimeUp) ==
                    (s.confidencePendingResponse != null)
            )
            if (s.pendingTimeUp) {
                require(s.confidencePendingResponse?.rating == null)
                require(s.confidencePendingResponse?.assisted == s.confidenceCurrentHintUsed)
            } else if (s.pendingAnswer != null) {
                require(s.confidencePendingResponse?.rating != null)
                require(s.confidencePendingResponse?.assisted == s.confidenceCurrentHintUsed)
            }
        } else {
            require(s.confidenceResponses.isEmpty())
            require(s.confidenceHintsRemaining == -1)
            require(!s.confidenceCurrentHintUsed)
            require(s.confidencePendingAnswer == null)
            require(!s.confidencePendingAssisted)
            require(s.confidencePendingResponse == null)
        }
        require(s.pendingAnswer == null || s.pendingAnswer in s.questions[s.currentQuestionIndex].options)
        require(!(s.pendingTimeUp && s.pendingAnswer != null))
        require(s.questionRemainingMs in 0L..MAX_TIMER_MS)
        validateSavedTimer(s.questionTimerPhase, s.questionRemainingMs)
        if (s.pendingTimeUp) require(s.questionTimerPhase == GameplayTimerPhase.EXPIRED)
        if (s.pendingAnswer != null || s.confidencePendingAnswer != null) {
            require(s.questionTimerPhase == GameplayTimerPhase.FROZEN)
        } else {
            require(s.questionTimerPhase != GameplayTimerPhase.FROZEN)
        }
        if (s.questionTimerPhase == GameplayTimerPhase.NOT_STARTED) {
            require(s.destination == ActiveQuizSession.Destination.VERSUS_HANDOFF)
        }
        require(s.quizElapsedMs in 0L..MAX_TIMER_MS)
        require(s.survivalWrongs in 0..3)
        if (s.mode == SuddenDeath.MODE) require(s.survivalWrongs in 0..1)
        require(s.blitzRemainingMs in 0L..MAX_TIMER_MS)
        validateSavedTimer(s.blitzTimerPhase, s.blitzRemainingMs)
        if (s.mode == "blitz") {
            require(
                s.blitzTimerPhase == GameplayTimerPhase.RUNNING ||
                    s.blitzTimerPhase == GameplayTimerPhase.PAUSED ||
                    s.blitzTimerPhase == GameplayTimerPhase.EXPIRED
            )
        } else {
            require(s.blitzTimerPhase == GameplayTimerPhase.NOT_STARTED)
        }
        require(s.versusStage in 1..2)
        require(s.versusP1Answers.size <= s.questions.size)
        require(s.versusP1Score == correctCount(s.questions, s.versusP1Answers))
        require(s.destination != ActiveQuizSession.Destination.VERSUS_HANDOFF ||
            (s.mode == "versus" && s.versusStage == 2 && s.currentQuestionIndex == 0))
        s.questions.forEach(::validateQuestion)
    }

    private fun validateGuess(s: ActiveGuessSession) {
        require(s.sessionId.matches(Regex("[A-Za-z0-9_-]{8,100}")))
        require(s.totalRounds in 1..15)
        require(s.round in 1..s.totalRounds)
        require(s.results.size <= s.round)
        require(s.results.map { it.round }.distinct().size == s.results.size)
        require(s.results.all { it.round in 1..s.round })
        require(s.score == s.results.sumOf { it.points })
        require(s.score >= 0)
        require(s.roundResult == null || s.results.lastOrNull() == s.roundResult)
        require(s.roundRemainingMs in 0L..MAX_TIMER_MS)
        require(s.roundTimerStarted || s.roundRemainingMs == 0L)
        validateSavedTimer(s.roundTimerPhase, s.roundRemainingMs)
        require(s.roundTimerStarted == (s.roundTimerPhase != GameplayTimerPhase.NOT_STARTED))
        if (s.roundResult != null) {
            require(s.phase is SavedGuessPhase.Playing)
            require(
                s.roundTimerPhase == GameplayTimerPhase.FROZEN ||
                    s.roundTimerPhase == GameplayTimerPhase.EXPIRED
            )
        } else {
            require(s.roundTimerPhase != GameplayTimerPhase.FROZEN)
        }
        if (s.phase !is SavedGuessPhase.Playing) {
            require(s.roundTimerPhase == GameplayTimerPhase.NOT_STARTED)
        }
        require(s.topic.length <= 1_000 && s.difficulty.length <= 100)
        s.results.forEach(::validateResult)
        s.roundResult?.let(::validateResult)
        if (s.phase is SavedGuessPhase.Playing) validatePayload(s.phase.payload)
    }

    private fun validateSavedTimer(phase: GameplayTimerPhase, remainingMs: Long) {
        SavedGameplayTimer(phase = phase, remainingMs = remainingMs)
    }

    private fun correctCount(questions: List<Question>, answers: List<String?>): Int =
        answers.indices.count { answers[it] != null && answers[it] == questions[it].correctAnswer }

    private fun validateQuestion(q: Question) {
        require(q.text.isNotBlank() && q.text.length <= MAX_TEXT)
        require(q.options.size == 4 && q.options.all { it.isNotBlank() && it.length <= MAX_TEXT })
        require(q.options.distinct().size == 4 && q.correctAnswer in q.options)
        require(q.anime.length <= MAX_TEXT && q.theme.length <= MAX_TEXT)
        require(q.difficulty.length <= 100 && q.explanation.length <= MAX_TEXT)
        require(QuestionIdentity.isSupportedKey(q.identity))
    }

    private fun validatePayload(p: GuessPayload) {
        require(p.targetEntity.isNotBlank() && p.targetEntity.length <= MAX_TEXT)
        require(p.aliases.size <= 20 && p.easyMediumOptions.size <= 20 && p.hardAutocompletePool.size <= 100)
        require((p.aliases + p.easyMediumOptions + p.hardAutocompletePool).all { it.length <= MAX_TEXT })
        require(p.imageQuery.length <= MAX_TEXT)
    }

    private fun validateResult(r: GuessRoundResult) {
        require(r.round in 1..15 && r.target.isNotBlank() && r.target.length <= MAX_TEXT)
        require(r.aliases.size <= 20 && r.aliases.all { it.length <= MAX_TEXT })
        require(r.imageQuery.length <= MAX_TEXT && (r.answerText?.length ?: 0) <= MAX_TEXT)
        require(r.points >= 0 && r.remainingFraction in 0f..1f)
    }

    private fun confidenceResponseJson(response: ConfidenceResponse) = JSONObject().apply {
        put("rating", response.rating?.name ?: JSONObject.NULL)
        put("assisted", response.assisted)
    }

    private fun confidenceResponseFromJson(o: JSONObject) = ConfidenceResponse(
        rating = o.nullableString("rating")?.let(ConfidenceRating::valueOf),
        assisted = o.strictBoolean("assisted"),
    )

    private fun rivalSetupJson(setup: RivalGhostSetup) = JSONObject().apply {
        put("topic", setup.topic)
        put("difficulty", setup.difficulty)
        put("questionCount", setup.questionCount)
    }

    private fun rivalSetupFromJson(o: JSONObject) = RivalGhostPolicy.normalize(
        RivalGhostSetup(
            topic = o.strictString("topic"),
            difficulty = o.strictString("difficulty"),
            questionCount = o.strictInt("questionCount"),
        )
    )

    private fun adaptiveJson(state: AdaptiveQuizState) = JSONObject().apply {
        put("tier", state.tier.name)
        put("strongStreak", state.strongStreak)
        put("recentMisses", state.recentMisses)
        put("shiftCount", state.shiftCount)
        put("reason", state.reason.name)
    }

    private fun adaptiveFromJson(o: JSONObject) = AdaptiveQuizState(
        tier = AdaptiveTier.valueOf(o.strictString("tier")),
        strongStreak = o.strictInt("strongStreak"),
        recentMisses = o.strictInt("recentMisses"),
        shiftCount = o.strictInt("shiftCount"),
        reason = AdaptiveReason.valueOf(o.strictString("reason")),
    )

    private fun restoreQuestionIdentities(
        mode: String,
        questions: List<Question>,
    ): List<Question> = questions.map { question ->
        val identityText = if (mode == ReverseQuiz.MODE) {
            ReverseQuiz.sourcePrompt(question) ?: question.text
        } else {
            question.text
        }
        question.withStableIdentity(
            QuestionIdentity.create(question.anime, identityText)
        )
    }

    private fun questionJson(q: Question) = JSONObject().apply {
        put("id", q.id); put("identity", q.identity); put("anime", q.anime)
        put("theme", q.theme); put("difficulty", q.difficulty); put("text", q.text)
        put("options", JSONArray(q.options)); put("correct", q.correctAnswer)
        put("explanation", q.explanation)
    }

    private fun questionFromJson(o: JSONObject): Question {
        val anime = o.strictString("anime")
        val text = o.strictString("text")
        return Question(
            id = o.strictInt("id"),
            anime = anime,
            theme = o.strictString("theme"),
            difficulty = o.strictString("difficulty"),
            text = text,
            options = o.strictArray("options").strings(),
            correctAnswer = o.strictString("correct"),
            explanation = o.strictString("explanation"),
        )
    }

    private fun payloadJson(p: GuessPayload) = JSONObject().apply {
        put("target", p.targetEntity); put("aliases", JSONArray(p.aliases)); put("query", p.imageQuery)
        put("options", JSONArray(p.easyMediumOptions)); put("pool", JSONArray(p.hardAutocompletePool))
    }

    private fun payloadFromJson(o: JSONObject) = GuessPayload(
        targetEntity = o.strictString("target"), aliases = o.strictArray("aliases").strings(),
        imageQuery = o.strictString("query"), easyMediumOptions = o.strictArray("options").strings(),
        hardAutocompletePool = o.strictArray("pool").strings(),
    )

    private fun resultJson(r: GuessRoundResult) = JSONObject().apply {
        put("round", r.round); put("target", r.target); put("aliases", JSONArray(r.aliases))
        put("query", r.imageQuery); put("correct", r.correct)
        put("answer", r.answerText ?: JSONObject.NULL); put("points", r.points)
        put("remaining", r.remainingFraction.toDouble())
    }

    private fun resultFromJson(o: JSONObject) = GuessRoundResult(
        round = o.strictInt("round"), target = o.strictString("target"),
        aliases = o.strictArray("aliases").strings(), imageQuery = o.strictString("query"),
        correct = o.strictBoolean("correct"), answerText = o.nullableString("answer"),
        points = o.strictInt("points"), remainingFraction = o.strictFloat("remaining"),
    )

    private fun phaseJson(phase: SavedGuessPhase) = JSONObject().apply {
        when (phase) {
            SavedGuessPhase.Preparing -> put("kind", "preparing")
            is SavedGuessPhase.Playing -> {
                put("kind", "playing"); put("payload", payloadJson(phase.payload))
                put("imageUrl", phase.imageUrl ?: JSONObject.NULL)
            }
            is SavedGuessPhase.Error -> {
                put("kind", "error"); put("message", phase.message); put("offline", phase.offline)
            }
        }
    }

    private fun phaseFromJson(o: JSONObject): SavedGuessPhase = when (o.strictString("kind")) {
        "preparing" -> SavedGuessPhase.Preparing
        "playing" -> SavedGuessPhase.Playing(
            payloadFromJson(o.strictObject("payload")), o.nullableString("imageUrl")
        )
        "error" -> SavedGuessPhase.Error(o.strictString("message"), o.strictBoolean("offline"))
        else -> throw IllegalArgumentException("Unknown guessing phase")
    }

    private fun nullableStrings(values: List<String?>) = JSONArray().apply {
        values.forEach { put(it ?: JSONObject.NULL) }
    }

    private fun nullableStringList(a: JSONArray): List<String?> =
        (0 until a.length()).map { if (a.isNull(it)) null else a.strictString(it) }

    private fun JSONArray.strings(): List<String> =
        (0 until length()).map { index -> strictString(index) }

    private fun <T> JSONArray.objects(read: (JSONObject) -> T): List<T> =
        (0 until length()).map { read(strictObject(it)) }

    private fun JSONObject.strictArray(key: String): JSONArray =
        get(key) as? JSONArray ?: throw IllegalArgumentException("'$key' must be an array")

    private fun JSONObject.strictObject(key: String): JSONObject =
        get(key) as? JSONObject ?: throw IllegalArgumentException("'$key' must be an object")

    private fun JSONObject.strictString(key: String): String =
        get(key) as? String ?: throw IllegalArgumentException("'$key' must be a string")

    private fun JSONObject.nullableString(key: String): String? =
        if (!has(key) || isNull(key)) null else strictString(key)

    private fun JSONObject.strictBoolean(key: String): Boolean =
        get(key) as? Boolean ?: throw IllegalArgumentException("'$key' must be a boolean")

    private fun JSONObject.strictInt(key: String): Int {
        val value = get(key)
        require(value is Int || value is Long) { "'$key' must be an integer" }
        val long = value.toString().toLongOrNull() ?: throw IllegalArgumentException("Invalid '$key'")
        require(long in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) { "'$key' is out of range" }
        return long.toInt()
    }

    private fun JSONObject.strictLong(key: String): Long {
        val value = get(key)
        require(value is Int || value is Long) { "'$key' must be an integer" }
        return value.toString().toLongOrNull() ?: throw IllegalArgumentException("Invalid '$key'")
    }

    private fun JSONObject.strictFloat(key: String): Float {
        val value = get(key) as? Number ?: throw IllegalArgumentException("'$key' must be numeric")
        val float = value.toFloat()
        require(float.isFinite()) { "'$key' must be finite" }
        return float
    }

    private fun JSONArray.strictString(index: Int): String =
        get(index) as? String ?: throw IllegalArgumentException("Array value must be a string")

    private fun JSONArray.strictObject(index: Int): JSONObject =
        get(index) as? JSONObject ?: throw IllegalArgumentException("Array value must be an object")
}
