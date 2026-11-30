package quiz.thaton3app.nazo.data.remote

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import quiz.thaton3app.nazo.data.Question
import java.text.Normalizer
import java.util.Locale

internal enum class QuizCacheUse {
    Fresh,
    OfflineFallback,
}

internal enum class QuizCacheMissReason {
    Missing,
    Incomplete,
    Expired,
    RecentlyPlayed,
    InvalidTimestamp,
}

internal sealed interface QuizCacheLookup {
    data class Hit(
        val questions: List<Question>,
        val use: QuizCacheUse,
        val ageMillis: Long,
    ) : QuizCacheLookup

    data class Miss(val reason: QuizCacheMissReason) : QuizCacheLookup
}

/**
 * Pure freshness rules for generated decks.
 *
 * Online launches only reuse a recent deck while most of it is still unseen.
 * Offline launches may use an older compatible-setup deck because availability
 * is more valuable than variety when generation is impossible. Provider/model,
 * difficulty, length, and deck-shaping variants remain part of the key, so a
 * changed generation setup never receives an incompatible deck.
 */
internal object QuizCacheFreshnessPolicy {
    const val OnlineFreshMillis: Long = 30L * 60L * 1_000L
    const val OfflineFallbackMillis: Long = 30L * 24L * 60L * 60L * 1_000L
    private const val MaxFutureClockSkewMillis: Long = 5L * 60L * 1_000L

    fun decide(
        createdAtEpochMillis: Long,
        nowEpochMillis: Long,
        availableCount: Int,
        requestedCount: Int,
        unseenCount: Int,
        offline: Boolean,
    ): QuizCacheLookup {
        if (availableCount < requestedCount || requestedCount <= 0) {
            return QuizCacheLookup.Miss(QuizCacheMissReason.Incomplete)
        }
        if (createdAtEpochMillis <= 0L ||
            createdAtEpochMillis > nowEpochMillis + MaxFutureClockSkewMillis
        ) {
            return QuizCacheLookup.Miss(QuizCacheMissReason.InvalidTimestamp)
        }
        val age = (nowEpochMillis - createdAtEpochMillis).coerceAtLeast(0L)
        if (offline) {
            return if (age <= OfflineFallbackMillis) {
                QuizCacheLookup.Hit(emptyList(), QuizCacheUse.OfflineFallback, age)
            } else {
                QuizCacheLookup.Miss(QuizCacheMissReason.Expired)
            }
        }
        if (age > OnlineFreshMillis) {
            return QuizCacheLookup.Miss(QuizCacheMissReason.Expired)
        }

        // A partially abandoned deck can still launch instantly, but once more
        // than roughly 20% has been seen, variety wins and online generation
        // refreshes it. A fully completed persisted deck therefore never loops.
        val allowedSeen = minOf(
            maxOf(1, requestedCount / 5),
            (requestedCount - 1).coerceAtLeast(0),
        )
        if (unseenCount < requestedCount - allowedSeen) {
            return QuizCacheLookup.Miss(QuizCacheMissReason.RecentlyPlayed)
        }
        return QuizCacheLookup.Hit(emptyList(), QuizCacheUse.Fresh, age)
    }
}

/**
 * Bounded generated-question cache with a small private on-device snapshot.
 *
 * The snapshot survives process death for instant relaunches and exact-setup
 * offline fallback. It is deliberately excluded from app backup, capped to 20
 * decks, expires after 30 days, and never contains provider credentials.
 */
internal object QuizCache {
    private data class Entry(
        val createdAtEpochMillis: Long,
        val questions: List<Question>,
    )

    // Access order gives active topics/model setups a fair chance to remain in
    // the bounded cache while old one-off generations fall out first.
    private val lock = Any()
    private val map = LinkedHashMap<String, Entry>(16, 0.75f, true)
    private var storage: SharedPreferences? = null

    fun initialize(context: Context) {
        initialize(
            preferences = context.applicationContext.getSharedPreferences(
                PreferencesName,
                Context.MODE_PRIVATE,
            ),
            nowEpochMillis = System.currentTimeMillis(),
        )
    }

    internal fun initialize(
        preferences: SharedPreferences,
        nowEpochMillis: Long,
    ) = synchronized(lock) {
        if (storage != null) return@synchronized
        storage = preferences
        decode(storage?.getString(EntriesKey, null)).forEach { (key, entry) ->
            val age = nowEpochMillis - entry.createdAtEpochMillis
            if (age in 0..QuizCacheFreshnessPolicy.OfflineFallbackMillis) {
                map[key] = entry
            }
        }
        trimLocked()
        saveLocked()
    }

    fun key(
        provider: String,
        model: String,
        topic: String,
        difficulty: String,
        count: Int,
        finaleDifficulty: String? = null,
        categoryClimb: Boolean = false,
        reverseQuiz: Boolean = false,
    ): String = buildString {
        append(KeyVersion)
        append("|provider="); append(normalize(provider))
        append("|model="); append(model.trim())
        append("|topic="); append(normalize(topic))
        append("|difficulty="); append(normalize(difficulty))
        append("|count="); append(count)
        append("|finale="); append(normalize(finaleDifficulty.orEmpty()))
        append("|climb="); append(categoryClimb)
        append("|reverse="); append(reverseQuiz)
    }

    /** Compatibility accessor for tests and callers that do not need policy metadata. */
    fun get(key: String): List<Question>? = synchronized(lock) {
        map[key]?.questions
    }

    fun lookup(
        key: String,
        requestedCount: Int,
        offline: Boolean,
        nowEpochMillis: Long = System.currentTimeMillis(),
        isSeen: (Question) -> Boolean = { false },
    ): QuizCacheLookup {
        val entry = synchronized(lock) { map[key] }
            ?: return QuizCacheLookup.Miss(QuizCacheMissReason.Missing)
        val unseenCount = entry.questions.count { !isSeen(it) }
        return when (
            val decision = QuizCacheFreshnessPolicy.decide(
                createdAtEpochMillis = entry.createdAtEpochMillis,
                nowEpochMillis = nowEpochMillis,
                availableCount = entry.questions.size,
                requestedCount = requestedCount,
                unseenCount = unseenCount,
                offline = offline,
            )
        ) {
            is QuizCacheLookup.Hit -> decision.copy(questions = entry.questions)
            is QuizCacheLookup.Miss -> decision
        }
    }

    fun hasUsableOfflineEntry(
        key: String,
        requestedCount: Int,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): Boolean = lookup(
        key = key,
        requestedCount = requestedCount,
        offline = true,
        nowEpochMillis = nowEpochMillis,
    ) is QuizCacheLookup.Hit

    fun put(
        key: String,
        value: List<Question>,
        createdAtEpochMillis: Long = System.currentTimeMillis(),
    ) = synchronized(lock) {
        val unique = value.distinctBy(Question::identity)
        if (unique.isEmpty() || createdAtEpochMillis <= 0L) return@synchronized
        map.remove(key)
        map[key] = Entry(createdAtEpochMillis, unique)
        trimLocked()
        saveLocked()
    }

    fun remove(key: String) = synchronized(lock) {
        if (map.remove(key) != null) saveLocked()
    }

    private fun trimLocked() {
        while (map.size > MaxEntries) map.remove(map.keys.first())
    }

    private fun saveLocked() {
        val prefs = storage ?: return
        val entries = JSONArray()
        map.forEach { (key, entry) ->
            entries.put(
                JSONObject()
                    .put("key", key)
                    .put("createdAt", entry.createdAtEpochMillis)
                    .put(
                        "questions",
                        JSONArray().apply {
                            entry.questions.forEach { put(questionJson(it)) }
                        },
                    )
            )
        }
        val root = JSONObject()
            .put("version", StorageVersion)
            .put("entries", entries)
        prefs.edit().putString(EntriesKey, root.toString()).apply()
    }

    private fun decode(raw: String?): List<Pair<String, Entry>> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(raw)
            require(root.optInt("version", -1) == StorageVersion)
            val entries = root.getJSONArray("entries")
            buildList {
                repeat(minOf(entries.length(), MaxEntries)) { index ->
                    val item = entries.getJSONObject(index)
                    val key = item.getString("key").takeIf(String::isNotBlank)
                        ?: return@repeat
                    val createdAt = item.getLong("createdAt")
                    val questionArray = item.getJSONArray("questions")
                    if (questionArray.length() !in 1..MaxQuestionsPerEntry) return@repeat
                    val questions = buildList {
                        repeat(questionArray.length()) { questionIndex ->
                            add(questionFromJson(questionArray.getJSONObject(questionIndex)))
                        }
                    }.distinctBy(Question::identity)
                    if (questions.isNotEmpty()) add(key to Entry(createdAt, questions))
                }
            }
        }.getOrDefault(emptyList())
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

    private fun questionFromJson(value: JSONObject): Question {
        val optionsJson = value.getJSONArray("options")
        require(optionsJson.length() == 4)
        val options = buildList {
            repeat(optionsJson.length()) { add(optionsJson.getString(it)) }
        }
        val question = Question(
            id = value.optInt("id", 0),
            anime = value.optString("anime", ""),
            theme = value.optString("theme", ""),
            difficulty = value.optString("difficulty", "Medium"),
            text = value.getString("text"),
            options = options,
            correctAnswer = value.getString("correct"),
            explanation = value.optString("explanation", ""),
        )
        require(question.text.isNotBlank())
        require(question.options.all(String::isNotBlank))
        require(question.options.distinct().size == question.options.size)
        require(question.correctAnswer in question.options)
        return question
    }

    internal fun unloadForTests() = synchronized(lock) {
        map.clear()
        storage = null
    }

    internal fun clearForTests() = synchronized(lock) {
        map.clear()
        storage?.edit()?.remove(EntriesKey)?.commit()
        storage = null
    }

    private fun normalize(value: String): String = Normalizer
        .normalize(value, Normalizer.Form.NFKC)
        .lowercase(Locale.ROOT)
        .trim()
        .replace(Regex("\\s+"), " ")

    internal const val PreferencesName: String = "nazo_quiz_cache"
    private const val EntriesKey = "entries"
    private const val KeyVersion = "v2"
    private const val StorageVersion = 1
    private const val MaxEntries = 20
    private const val MaxQuestionsPerEntry = 100
}
