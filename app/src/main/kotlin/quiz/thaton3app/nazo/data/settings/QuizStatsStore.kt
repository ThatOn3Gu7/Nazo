package quiz.thaton3app.nazo.data.settings

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import quiz.thaton3app.nazo.data.CONFIDENCE_EVIDENCE_CODES
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.DailyLearningActivity
import quiz.thaton3app.nazo.data.LEARNING_ACTIVITY_RETENTION_DAYS
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.StreakProtection

/**
 * Persists [QuizStats] as a single JSON string in SharedPreferences — consistent
 * with the project's other local stores (ThemePreferences / SecureStorage) and
 * using only the always-available [org.json] API (no extra dependencies).
 */
class QuizStatsStore internal constructor(
    private val prefs: SharedPreferences,
) {

    constructor(context: Context) : this(
        context.getSharedPreferences("nazo_stats", Context.MODE_PRIVATE),
    )

    /**
     * Every consumer of the stats — Home, Profile, Statistics, the widget and
     * the reminder scheduler — reads through here, so this is the one place an
     * expired streak and a damaged stats value have to be caught.
     *
     * A malformed preference can otherwise crash any of those entry points.
     * Only the failures that mean "this value is not a QuizStats document" are
     * recovered here; unrelated storage/runtime failures still surface. The
     * bad value is replaced with a valid empty document so every later reader
     * sees the same safe state.
     *
     * Missing a day is a non-event: no code runs when the user simply does not
     * play, so a streak broken by an inactive day stayed on disk (and on
     * screen) until the next quiz was recorded. Folding
     * [QuizStats.withStreakProtection] into the read makes the reset—or an
     * earned shield's automatic protection—happen the first time anything
     * looks at the stats on the new day.
     */
    fun get(): QuizStats {
        val raw = try {
            prefs.getString(KEY, null)
        } catch (_: ClassCastException) {
            return resetCorruptStats()
        }
        if (raw == null) return QuizStats()

        val stored = try {
            QuizStatsJson.decode(raw)
        } catch (_: JSONException) {
            return resetCorruptStats()
        } catch (_: IllegalArgumentException) {
            return resetCorruptStats()
        }

        val current = stored.withStreakProtection()
        if (current != stored) save(current)
        return current
    }

    private fun resetCorruptStats(): QuizStats = QuizStats().also(::save)

    fun save(stats: QuizStats) {
        prefs.edit().putString(KEY, QuizStatsJson.encode(stats)).apply()
    }

    @Synchronized
    fun record(
        difficulty: String,
        questions: List<Question>,
        userAnswers: List<String?>,
        bonusXpEarned: Int = 0,
        confidenceResponses: List<ConfidenceResponse> = emptyList(),
        eventId: String? = null,
    ): Boolean = saveEvent(
        eventId = eventId,
        updated = get().record(
            difficulty,
            questions,
            userAnswers,
            bonusXpEarned,
            confidenceResponses,
        ),
    )

    /** Folds a completed guessing game into the same stats (see [QuizStats.recordGuessing]). */
    @Synchronized
    fun recordGuessing(
        difficulty: String,
        topic: String,
        answered: Int,
        correct: Int,
        outcomes: List<Boolean> = emptyList(),
        eventId: String? = null,
    ): Boolean = saveEvent(
        eventId = eventId,
        updated = get().recordGuessing(difficulty, topic, answered, correct, outcomes),
    )

    /** Stats and event acknowledgement share one preference transaction. */
    private fun saveEvent(eventId: String?, updated: QuizStats): Boolean {
        if (eventId == null) {
            save(updated)
            return true
        }
        require(eventId.isNotBlank() && eventId.length <= 140)
        val applied = appliedEventIds()
        if (eventId in applied) return false
        val nextApplied = (applied - eventId + eventId).takeLast(MAX_APPLIED_EVENTS)
        return prefs.edit()
            .putString(KEY, QuizStatsJson.encode(updated))
            .putString(APPLIED_EVENTS_KEY, JSONArray(nextApplied).toString())
            .commit()
    }

    internal fun hasAppliedEvent(eventId: String): Boolean = eventId in appliedEventIds()

    private fun appliedEventIds(): List<String> = runCatching {
        val array = JSONArray(prefs.getString(APPLIED_EVENTS_KEY, null) ?: return emptyList())
        List(array.length().coerceAtMost(MAX_APPLIED_EVENTS)) { array.getString(it) }
            .filter { it.isNotBlank() && it.length <= 140 }
            .distinct()
    }.getOrDefault(emptyList())

    internal companion object {
        const val KEY = "quiz_stats_v1"
        const val APPLIED_EVENTS_KEY = "applied_gameplay_events_v1"
        const val MAX_APPLIED_EVENTS = 128
    }
}

/**
 * Strict wire-format codec shared by local reads and backup validation.
 *
 * Older documents may omit fields (they retain the historical zero/empty
 * defaults), but a field that is present must have the right JSON shape and the
 * resulting counters must describe a possible aggregate. In particular, JSON
 * strings/fractions are not silently coerced into integers.
 */
internal object QuizStatsJson {
    private const val MAX_REASONABLE_EPOCH_DAY = 3_652_500L // safely beyond year 9999

    fun encode(stats: QuizStats): String = JSONObject().apply {
        put("totalQuizzes", stats.totalQuizzes)
        put("totalQuestionsAnswered", stats.totalQuestionsAnswered)
        put("totalCorrect", stats.totalCorrect)
        put("bonusXp", stats.bonusXp)
        put("bestCorrectCombo", stats.bestCorrectCombo)
        put("currentStreakDays", stats.currentStreakDays)
        put("bestStreakDays", stats.bestStreakDays)
        put("lastQuizEpochDay", stats.lastQuizEpochDay ?: JSONObject.NULL)
        put("streakProtectionTokens", stats.streakProtectionTokens)
        put("streakProtectionProgress", stats.streakProtectionProgress)
        put("protectedStreakEpochDay", stats.protectedStreakEpochDay ?: JSONObject.NULL)
        put("difficultyPlays", JSONObject(stats.difficultyPlays))
        put("difficultyCorrect", JSONObject(stats.difficultyCorrect))
        put("difficultyAnswered", JSONObject(stats.difficultyAnswered))
        put("animeAnswered", JSONObject(stats.animeAnswered))
        put("animeCorrect", JSONObject(stats.animeCorrect))
        put("animeRecentOutcomes", JSONObject(stats.animeRecentOutcomes))
        put("animeConfidenceEvidence", JSONObject(stats.animeConfidenceEvidence))
        put("recentTopics", JSONArray(stats.recentTopics))
        put("learningDays", JSONArray().apply {
            stats.learningDays.forEach { day ->
                put(JSONObject().apply {
                    put("epochDay", day.epochDay)
                    put("games", day.games)
                    put("answered", day.answered)
                    put("correct", day.correct)
                    put("topicAnswered", JSONObject(day.topicAnswered))
                    put("topicCorrect", JSONObject(day.topicCorrect))
                })
            }
        })
    }.toString()

    fun decode(json: String): QuizStats {
        require(json.isNotBlank()) { "Quiz statistics are blank" }
        val o = JSONObject(json)

        val stats = QuizStats(
            totalQuizzes = intField(o, "totalQuizzes"),
            totalQuestionsAnswered = intField(o, "totalQuestionsAnswered"),
            totalCorrect = intField(o, "totalCorrect"),
            bonusXp = intField(o, "bonusXp"),
            bestCorrectCombo = intField(o, "bestCorrectCombo"),
            currentStreakDays = intField(o, "currentStreakDays"),
            bestStreakDays = intField(o, "bestStreakDays"),
            lastQuizEpochDay = nullableLongField(o, "lastQuizEpochDay"),
            streakProtectionTokens = intField(o, "streakProtectionTokens"),
            streakProtectionProgress = intField(o, "streakProtectionProgress"),
            protectedStreakEpochDay = nullableLongField(o, "protectedStreakEpochDay"),
            difficultyPlays = intMap(o, "difficultyPlays"),
            difficultyCorrect = intMap(o, "difficultyCorrect"),
            difficultyAnswered = intMap(o, "difficultyAnswered"),
            animeAnswered = intMap(o, "animeAnswered"),
            animeCorrect = intMap(o, "animeCorrect"),
            animeRecentOutcomes = stringMap(o, "animeRecentOutcomes"),
            animeConfidenceEvidence = stringMap(o, "animeConfidenceEvidence"),
            recentTopics = stringList(o, "recentTopics"),
            learningDays = learningDays(o),
        )
        validate(stats)
        return stats
    }

    private fun intField(o: JSONObject, key: String): Int {
        if (!o.has(key)) return 0
        val value = wholeLong(o.get(key), key)
        require(value in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
            "Quiz statistics field '$key' is outside the integer range"
        }
        return value.toInt()
    }

    private fun nullableLongField(o: JSONObject, key: String): Long? {
        if (!o.has(key) || o.isNull(key)) return null
        return wholeLong(o.get(key), key)
    }

    private fun wholeLong(value: Any?, field: String): Long {
        val text = when (value) {
            is Byte, is Short, is Int, is Long -> value.toString()
            else -> throw IllegalArgumentException(
                "Quiz statistics field '$field' must be a whole number"
            )
        }
        return text.toLongOrNull()
            ?: throw IllegalArgumentException("Quiz statistics field '$field' is not a valid number")
    }

    private fun intMap(o: JSONObject, key: String): Map<String, Int> {
        if (!o.has(key)) return emptyMap()
        val mapObject = o.get(key) as? JSONObject
            ?: throw IllegalArgumentException("Quiz statistics field '$key' must be an object")
        val result = LinkedHashMap<String, Int>()
        for (name in mapObject.keys().asSequence().toList()) {
            require(name.isNotBlank()) { "Quiz statistics map '$key' contains a blank name" }
            val value = wholeLong(mapObject.get(name), "$key.$name")
            require(value in 0L..Int.MAX_VALUE.toLong()) {
                "Quiz statistics map '$key' contains an invalid count"
            }
            result[name] = value.toInt()
        }
        return result
    }

    private fun stringMap(o: JSONObject, key: String): Map<String, String> {
        if (!o.has(key)) return emptyMap()
        val mapObject = o.get(key) as? JSONObject
            ?: throw IllegalArgumentException("Quiz statistics field '$key' must be an object")
        val result = LinkedHashMap<String, String>()
        for (name in mapObject.keys().asSequence().toList()) {
            require(name.isNotBlank()) { "Quiz statistics map '$key' contains a blank name" }
            val value = mapObject.get(name) as? String
                ?: throw IllegalArgumentException(
                    "Quiz statistics field '$key.$name' must be a string"
                )
            result[name] = value
        }
        return result
    }

    private fun stringList(o: JSONObject, key: String): List<String> {
        if (!o.has(key)) return emptyList()
        val array = o.get(key) as? JSONArray
            ?: throw IllegalArgumentException("Quiz statistics field '$key' must be an array")
        return List(array.length()) { index ->
            array.get(index) as? String
                ?: throw IllegalArgumentException(
                    "Quiz statistics field '$key[$index]' must be a string"
                )
        }
    }

    private fun learningDays(o: JSONObject): List<DailyLearningActivity> {
        if (!o.has("learningDays")) return emptyList()
        val array = o.get("learningDays") as? JSONArray
            ?: throw IllegalArgumentException("Quiz statistics field 'learningDays' must be an array")
        return List(array.length()) { index ->
            val day = array.get(index) as? JSONObject
                ?: throw IllegalArgumentException("Learning day $index must be an object")
            require(day.has("epochDay")) { "Learning day $index is missing its date" }
            DailyLearningActivity(
                epochDay = wholeLong(day.get("epochDay"), "learningDays[$index].epochDay"),
                games = intField(day, "games"),
                answered = intField(day, "answered"),
                correct = intField(day, "correct"),
                topicAnswered = intMap(day, "topicAnswered"),
                topicCorrect = intMap(day, "topicCorrect"),
            )
        }
    }

    private fun validate(stats: QuizStats) {
        val scalarCounts = listOf(
            stats.totalQuizzes,
            stats.totalQuestionsAnswered,
            stats.totalCorrect,
            stats.bonusXp,
            stats.bestCorrectCombo,
            stats.currentStreakDays,
            stats.bestStreakDays,
            stats.streakProtectionTokens,
            stats.streakProtectionProgress,
        )
        require(scalarCounts.all { it >= 0 }) { "Quiz statistics contain a negative count" }
        require(stats.totalCorrect <= stats.totalQuestionsAnswered) {
            "Correct answers exceed answered questions"
        }
        require(stats.bestCorrectCombo <= stats.totalCorrect) {
            "Best combo exceeds total correct answers"
        }
        require(stats.currentStreakDays <= stats.bestStreakDays) {
            "Current streak exceeds best streak"
        }
        require(stats.currentStreakDays <= stats.totalQuizzes && stats.bestStreakDays <= stats.totalQuizzes) {
            "Streak exceeds quizzes played"
        }
        require(stats.currentStreakDays == 0 || stats.lastQuizEpochDay != null) {
            "A current streak requires a last quiz day"
        }
        stats.lastQuizEpochDay?.let { day ->
            require(day in 0L..MAX_REASONABLE_EPOCH_DAY) { "Invalid last quiz epoch day" }
        }
        require(stats.streakProtectionTokens in 0..StreakProtection.MAX_TOKENS) {
            "Invalid streak-protection inventory"
        }
        require(stats.streakProtectionProgress in 0 until StreakProtection.GAMES_PER_TOKEN) {
            "Invalid streak-protection progress"
        }
        stats.protectedStreakEpochDay?.let { day ->
            require(day in 0L..MAX_REASONABLE_EPOCH_DAY) { "Invalid protected streak epoch day" }
            require(stats.currentStreakDays > 0 && stats.lastQuizEpochDay != null) {
                "Protected streak day requires an active streak"
            }
            require(day >= requireNotNull(stats.lastQuizEpochDay)) {
                "Protected streak day predates the last quiz"
            }
        }

        require(stats.difficultyPlays.values.sumAsLong() <= stats.totalQuizzes.toLong()) {
            "Difficulty plays exceed quizzes played"
        }
        validateBreakdown(
            correct = stats.difficultyCorrect,
            answered = stats.difficultyAnswered,
            totalCorrect = stats.totalCorrect,
            totalAnswered = stats.totalQuestionsAnswered,
            label = "Difficulty",
        )
        validateBreakdown(
            correct = stats.animeCorrect,
            answered = stats.animeAnswered,
            totalCorrect = stats.totalCorrect,
            totalAnswered = stats.totalQuestionsAnswered,
            label = "Anime",
        )
        require(stats.learningDays.size <= LEARNING_ACTIVITY_RETENTION_DAYS) {
            "Too many learning-day records"
        }
        require(stats.learningDays.zipWithNext().all { (first, second) ->
            first.epochDay < second.epochDay
        }) {
            "Learning days must be unique and ordered"
        }
        require(stats.learningDays.size < 2 ||
            stats.learningDays.last().epochDay - stats.learningDays.first().epochDay <
                LEARNING_ACTIVITY_RETENTION_DAYS
        ) {
            "Learning-day activity exceeds the retention window"
        }
        require(stats.learningDays.all { day ->
            day.epochDay in 0L..MAX_REASONABLE_EPOCH_DAY &&
                day.games > 0 && day.answered > 0 && day.correct in 0..day.answered &&
                day.topicAnswered.isNotEmpty() &&
                day.topicAnswered.all { (topic, count) -> topic.isNotBlank() && count > 0 } &&
                day.topicCorrect.all { (topic, count) ->
                    count > 0 && count <= day.topicAnswered.getOrDefault(topic, 0)
                } &&
                day.topicAnswered.values.sumAsLong() == day.answered.toLong() &&
                day.topicCorrect.values.sumAsLong() == day.correct.toLong()
        }) {
            "Learning-day activity is invalid"
        }
        require(stats.learningDays.sumOf { it.games.toLong() } <= stats.totalQuizzes.toLong() &&
            stats.learningDays.sumOf { it.answered.toLong() } <= stats.totalQuestionsAnswered.toLong() &&
            stats.learningDays.sumOf { it.correct.toLong() } <= stats.totalCorrect.toLong()
        ) {
            "Learning-day activity exceeds lifetime totals"
        }
        require(stats.animeRecentOutcomes.all { (name, outcomes) ->
            val answered = stats.animeAnswered.getOrDefault(name, 0)
            val correct = stats.animeCorrect.getOrDefault(name, 0)
            outcomes.length <= QuizStats.RECENT_TOPIC_OUTCOME_LIMIT &&
                outcomes.all { it == '0' || it == '1' } &&
                outcomes.length <= answered &&
                outcomes.count { it == '1' } <= correct &&
                outcomes.count { it == '0' } <= answered - correct
        }) {
            "Anime recent outcomes are invalid"
        }
        require(stats.animeConfidenceEvidence.all { (name, evidence) ->
            val answered = stats.animeAnswered.getOrDefault(name, 0)
            evidence.length <= QuizStats.RECENT_CONFIDENCE_EVIDENCE_LIMIT &&
                evidence.all { it in CONFIDENCE_EVIDENCE_CODES } &&
                evidence.length <= answered
        }) {
            "Anime confidence evidence is invalid"
        }
        require(
            stats.recentTopics.size <= QuizStats.RECENT_TOPIC_LIMIT &&
                stats.recentTopics.all { it.isNotBlank() && it.length <= 1_000 } &&
                stats.recentTopics.map { it.lowercase() }.distinct().size == stats.recentTopics.size
        ) {
            "Recent topics are invalid"
        }
    }

    private fun validateBreakdown(
        correct: Map<String, Int>,
        answered: Map<String, Int>,
        totalCorrect: Int,
        totalAnswered: Int,
        label: String,
    ) {
        require(answered.values.sumAsLong() <= totalAnswered.toLong()) {
            "$label answered counts exceed the total"
        }
        require(correct.values.sumAsLong() <= totalCorrect.toLong()) {
            "$label correct counts exceed the total"
        }
        require(correct.all { (name, count) -> count <= answered.getOrDefault(name, 0) }) {
            "$label correct counts exceed answered counts"
        }
    }

    private fun Collection<Int>.sumAsLong(): Long = fold(0L) { total, value -> total + value }
}
