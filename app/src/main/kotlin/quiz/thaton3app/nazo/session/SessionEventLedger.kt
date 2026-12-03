package quiz.thaton3app.nazo.session

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import quiz.thaton3app.nazo.challenge.ChallengePackCatalog
import quiz.thaton3app.nazo.data.CategoryClimb
import quiz.thaton3app.nazo.data.ConfidenceMode
import quiz.thaton3app.nazo.data.ConfidenceRating
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.ReverseQuiz
import quiz.thaton3app.nazo.data.SuddenDeath
import quiz.thaton3app.nazo.daily.SeededChallengeSets
import quiz.thaton3app.nazo.records.RivalGhostPolicy
import quiz.thaton3app.nazo.records.RivalGhostSetup

internal sealed interface GameplayCompletionEvent {
    val sessionId: String
    val createdAtEpochMillis: Long
    val eventId: String get() = completionEventId(sessionId)
    val previousBestStreak: Int
    val resultingBestStreak: Int
}

internal data class QuizCompletionEvent(
    override val sessionId: String,
    override val createdAtEpochMillis: Long,
    val mode: String,
    val difficulty: String,
    val questions: List<Question>,
    val userAnswers: List<String?>,
    val bonusXpEarned: Int = 0,
    val confidenceResponses: List<ConfidenceResponse> = emptyList(),
    val dailyEpochDay: Long? = null,
    val dailyChallengeCode: String? = null,
    val elapsedMillis: Long = 0L,
    val challengePackId: String? = null,
    val rivalSetup: RivalGhostSetup? = null,
    override val previousBestStreak: Int = 0,
    override val resultingBestStreak: Int = 0,
) : GameplayCompletionEvent {
    val correctCount: Int
        get() = questions.indices.count { userAnswers.getOrNull(it) == questions[it].correctAnswer }
}

internal data class GuessCompletionEvent(
    override val sessionId: String,
    override val createdAtEpochMillis: Long,
    val difficulty: String,
    val topic: String,
    val outcomes: List<Boolean>,
    val points: Int,
    val totalRounds: Int,
    override val previousBestStreak: Int,
    override val resultingBestStreak: Int,
) : GameplayCompletionEvent {
    val correctCount: Int get() = outcomes.count(Boolean::not).let { outcomes.size - it }
}

internal fun completionEventId(sessionId: String): String = "completion:$sessionId"

/**
 * Durable outbox for gameplay completion events.
 *
 * A completion is committed here before the active-session checkpoint is
 * cleared. Stats/reward stores then apply the same deterministic event id and
 * the ledger acknowledges it only after every side effect succeeds. A process
 * death at any point therefore replays one pending event without double-counting.
 */
internal class SessionEventLedger internal constructor(
    private val prefs: SharedPreferences,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE),
    )

    @Synchronized
    fun append(event: GameplayCompletionEvent): Boolean {
        SessionEventJson.validate(event)
        val state = loadState()
        if (event.eventId in state.appliedEventIds ||
            state.pendingEvents.any { it.eventId == event.eventId }
        ) {
            return false
        }
        require(state.pendingEvents.size < MaxPendingEvents) {
            "Too many pending gameplay completion events"
        }
        return persist(
            state.copy(pendingEvents = state.pendingEvents + event),
        )
    }

    @Synchronized
    fun pendingEvents(): List<GameplayCompletionEvent> = loadState().pendingEvents

    @Synchronized
    fun hasCompletion(sessionId: String): Boolean {
        val eventId = completionEventId(sessionId)
        val state = loadState()
        return eventId in state.appliedEventIds ||
            state.pendingEvents.any { it.eventId == eventId }
    }

    @Synchronized
    fun markApplied(eventId: String): Boolean {
        val state = loadState()
        val pending = state.pendingEvents.filterNot { it.eventId == eventId }
        if (pending.size == state.pendingEvents.size && eventId in state.appliedEventIds) {
            return false
        }
        val applied = (state.appliedEventIds - eventId + eventId).takeLast(MaxAppliedEventIds)
        return persist(LedgerState(pending, applied))
    }

    private fun loadState(): LedgerState {
        val raw = try {
            prefs.getString(StateKey, null)
        } catch (_: ClassCastException) {
            null
        } ?: return LedgerState()
        return runCatching { SessionEventJson.decodeLedger(raw) }
            .getOrElse {
                LedgerState().also(::persist)
            }
    }

    private fun persist(state: LedgerState): Boolean = prefs.edit()
        .putString(StateKey, SessionEventJson.encodeLedger(state))
        .commit()

    internal companion object {
        const val PreferencesName = "nazo_session_events"
        const val StateKey = "session_event_ledger_v1"
        const val MaxPendingEvents = 16
        const val MaxAppliedEventIds = 64
    }
}

internal data class LedgerState(
    val pendingEvents: List<GameplayCompletionEvent> = emptyList(),
    val appliedEventIds: List<String> = emptyList(),
)

internal object SessionEventJson {
    private const val Version = 2
    private const val MaxQuestions = 200
    private const val MaxText = 20_000
    private val quizModes = setOf(
        "normal",
        "survival",
        SuddenDeath.MODE,
        ConfidenceMode.MODE,
        CategoryClimb.MODE,
        ReverseQuiz.MODE,
        "blitz",
    )

    fun encodeLedger(state: LedgerState): String {
        require(state.pendingEvents.size <= SessionEventLedger.MaxPendingEvents)
        require(state.appliedEventIds.size <= SessionEventLedger.MaxAppliedEventIds)
        require(state.appliedEventIds.distinct().size == state.appliedEventIds.size)
        state.pendingEvents.forEach(::validate)
        return JSONObject()
            .put("version", Version)
            .put("pending", JSONArray().apply {
                state.pendingEvents.forEach { put(eventJson(it)) }
            })
            .put("applied", JSONArray(state.appliedEventIds))
            .toString()
    }

    fun decodeLedger(raw: String): LedgerState {
        val root = JSONObject(raw)
        val version = root.getInt("version")
        require(version in 1..Version)
        val pendingJson = root.getJSONArray("pending")
        val appliedJson = root.getJSONArray("applied")
        require(pendingJson.length() <= SessionEventLedger.MaxPendingEvents)
        require(appliedJson.length() <= SessionEventLedger.MaxAppliedEventIds)
        val pending = List(pendingJson.length()) { index ->
            eventFromJson(pendingJson.getJSONObject(index), version).also(::validate)
        }
        val applied = List(appliedJson.length()) { appliedJson.getString(it) }
        require(pending.map(GameplayCompletionEvent::eventId).distinct().size == pending.size)
        require(applied.distinct().size == applied.size)
        require(pending.none { it.eventId in applied })
        return LedgerState(pending, applied)
    }

    fun validate(event: GameplayCompletionEvent) {
        require(event.sessionId.matches(Regex("[A-Za-z0-9_-]{8,100}")))
        require(event.createdAtEpochMillis > 0L)
        require(event.previousBestStreak >= 0)
        require(event.resultingBestStreak >= event.previousBestStreak)
        when (event) {
            is QuizCompletionEvent -> {
                require(event.mode in quizModes)
                require(event.difficulty.isNotBlank() && event.difficulty.length <= 100)
                require(event.questions.size in 0..MaxQuestions)
                require(event.questions.isNotEmpty() || event.mode == "blitz")
                require(event.userAnswers.size == event.questions.size)
                require(event.bonusXpEarned >= 0)
                require(event.elapsedMillis >= 0L)
                require(event.confidenceResponses.isEmpty() ||
                    event.confidenceResponses.size == event.questions.size)
                require(event.dailyEpochDay == null || event.mode == "normal")
                require(event.dailyEpochDay == null || event.dailyEpochDay >= 0L)
                require((event.dailyEpochDay == null) == (event.dailyChallengeCode == null))
                event.dailyEpochDay?.let { epochDay ->
                    require(
                        SeededChallengeSets.isExactDailyCode(
                            code = checkNotNull(event.dailyChallengeCode),
                            epochDay = epochDay,
                            questions = event.questions,
                        )
                    )
                }
                event.challengePackId?.let { packId ->
                    require(event.mode == "normal" && event.dailyEpochDay == null)
                    require(event.rivalSetup == null)
                    require(ChallengePackCatalog.find(packId) != null)
                }
                event.rivalSetup?.let { setup ->
                    require(event.mode == "normal" && event.dailyEpochDay == null)
                    require(event.challengePackId == null)
                    require(RivalGhostPolicy.normalize(setup) == setup)
                    require(setup.difficulty == event.difficulty)
                    require(setup.questionCount == event.questions.size)
                }
                event.questions.forEach(::validateQuestion)
                event.userAnswers.forEachIndexed { index, answer ->
                    require(answer == null || answer in event.questions[index].options)
                }
            }
            is GuessCompletionEvent -> {
                require(event.difficulty.isNotBlank() && event.difficulty.length <= 100)
                require(event.topic.length <= 1_000)
                require(event.totalRounds in 1..15)
                require(event.outcomes.size == event.totalRounds)
                require(event.points >= 0)
            }
        }
    }

    private fun eventJson(event: GameplayCompletionEvent): JSONObject = JSONObject().apply {
        put("sessionId", event.sessionId)
        put("createdAt", event.createdAtEpochMillis)
        put("previousBestStreak", event.previousBestStreak)
        put("resultingBestStreak", event.resultingBestStreak)
        when (event) {
            is QuizCompletionEvent -> {
                put("kind", "quiz")
                put("mode", event.mode)
                put("difficulty", event.difficulty)
                put("questions", JSONArray().apply {
                    event.questions.forEach { put(questionJson(it)) }
                })
                put("answers", JSONArray().apply {
                    event.userAnswers.forEach { put(it ?: JSONObject.NULL) }
                })
                put("bonusXp", event.bonusXpEarned)
                put("confidence", JSONArray().apply {
                    event.confidenceResponses.forEach { response ->
                        put(JSONObject()
                            .put("rating", response.rating?.name ?: JSONObject.NULL)
                            .put("assisted", response.assisted))
                    }
                })
                put("dailyEpochDay", event.dailyEpochDay ?: JSONObject.NULL)
                put("dailyChallengeCode", event.dailyChallengeCode ?: JSONObject.NULL)
                put("elapsed", event.elapsedMillis)
                put("challengePackId", event.challengePackId ?: JSONObject.NULL)
                put("rivalSetup", event.rivalSetup?.let(::rivalSetupJson) ?: JSONObject.NULL)
            }
            is GuessCompletionEvent -> {
                put("kind", "guess")
                put("difficulty", event.difficulty)
                put("topic", event.topic)
                put("outcomes", JSONArray(event.outcomes))
                put("points", event.points)
                put("totalRounds", event.totalRounds)
            }
        }
    }

    private fun eventFromJson(value: JSONObject, version: Int): GameplayCompletionEvent {
        val sessionId = value.getString("sessionId")
        val createdAt = value.getLong("createdAt")
        val previousBest = value.getInt("previousBestStreak")
        val resultingBest = value.getInt("resultingBestStreak")
        return when (value.getString("kind")) {
            "quiz" -> {
                val questionJson = value.getJSONArray("questions")
                val questions = List(questionJson.length()) {
                    questionFromJson(questionJson.getJSONObject(it))
                }
                val answersJson = value.getJSONArray("answers")
                val answers = List<String?>(answersJson.length()) {
                    if (answersJson.isNull(it)) null else answersJson.getString(it)
                }
                val confidenceJson = value.getJSONArray("confidence")
                val confidence = List(confidenceJson.length()) {
                    val item = confidenceJson.getJSONObject(it)
                    ConfidenceResponse(
                        rating = if (item.isNull("rating")) {
                            null
                        } else {
                            ConfidenceRating.valueOf(item.getString("rating"))
                        },
                        assisted = item.getBoolean("assisted"),
                    )
                }
                val dailyEpochDay = if (value.isNull("dailyEpochDay")) {
                    null
                } else {
                    value.getLong("dailyEpochDay")
                }
                val dailyChallengeCode = when {
                    dailyEpochDay == null -> null
                    version >= 2 -> value.optString("dailyChallengeCode")
                        .takeIf { !value.isNull("dailyChallengeCode") && it.isNotBlank() }
                    else -> SeededChallengeSets.exactDailyCode(
                        epochDay = dailyEpochDay,
                        questions = questions,
                        algorithmVersion = 0,
                    )
                }
                QuizCompletionEvent(
                    sessionId = sessionId,
                    createdAtEpochMillis = createdAt,
                    mode = value.getString("mode"),
                    difficulty = value.getString("difficulty"),
                    questions = questions,
                    userAnswers = answers,
                    bonusXpEarned = value.getInt("bonusXp"),
                    confidenceResponses = confidence,
                    dailyEpochDay = dailyEpochDay,
                    dailyChallengeCode = dailyChallengeCode,
                    elapsedMillis = value.getLong("elapsed"),
                    challengePackId = value.optString("challengePackId")
                        .takeIf { !value.isNull("challengePackId") && it.isNotBlank() },
                    rivalSetup = if (value.isNull("rivalSetup")) {
                        null
                    } else {
                        rivalSetupFromJson(value.getJSONObject("rivalSetup"))
                    },
                    previousBestStreak = previousBest,
                    resultingBestStreak = resultingBest,
                )
            }
            "guess" -> {
                val outcomes = value.getJSONArray("outcomes")
                GuessCompletionEvent(
                    sessionId = sessionId,
                    createdAtEpochMillis = createdAt,
                    difficulty = value.getString("difficulty"),
                    topic = value.getString("topic"),
                    outcomes = List(outcomes.length()) { outcomes.getBoolean(it) },
                    points = value.getInt("points"),
                    totalRounds = value.getInt("totalRounds"),
                    previousBestStreak = previousBest,
                    resultingBestStreak = resultingBest,
                )
            }
            else -> throw IllegalArgumentException("Unknown gameplay event kind")
        }
    }

    private fun questionJson(question: Question): JSONObject = JSONObject()
        .put("id", question.id)
        .put("anime", question.anime)
        .put("theme", question.theme)
        .put("difficulty", question.difficulty)
        .put("text", question.text)
        .put("options", JSONArray(question.options))
        .put("correct", question.correctAnswer)
        .put("explanation", question.explanation)

    private fun questionFromJson(value: JSONObject): Question = Question(
        id = value.optInt("id", 0),
        anime = value.optString("anime", ""),
        theme = value.optString("theme", ""),
        difficulty = value.optString("difficulty", "Medium"),
        text = value.getString("text"),
        options = value.getJSONArray("options").let { options ->
            List(options.length()) { options.getString(it) }
        },
        correctAnswer = value.getString("correct"),
        explanation = value.optString("explanation", ""),
    )

    private fun validateQuestion(question: Question) {
        require(question.text.isNotBlank() && question.text.length <= MaxText)
        require(question.options.size == 4)
        require(question.options.all { it.isNotBlank() && it.length <= MaxText })
        require(question.options.distinct().size == question.options.size)
        require(question.correctAnswer in question.options)
        require(question.anime.length <= MaxText && question.theme.length <= MaxText)
        require(question.explanation.length <= MaxText)
    }

    private fun rivalSetupJson(setup: RivalGhostSetup): JSONObject = JSONObject()
        .put("topic", setup.topic)
        .put("difficulty", setup.difficulty)
        .put("questionCount", setup.questionCount)

    private fun rivalSetupFromJson(value: JSONObject): RivalGhostSetup = RivalGhostPolicy.normalize(
        RivalGhostSetup(
            topic = value.getString("topic"),
            difficulty = value.getString("difficulty"),
            questionCount = value.getInt("questionCount"),
        )
    )
}
