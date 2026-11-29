package quiz.thaton3app.nazo.data.settings

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuestionIdentity

/**
 * Persistent recent-question memory. Each new row stores the same stable,
 * franchise-aware identity used by local-bank, cache, session, and missed-deck
 * logic while retaining display text for provider avoid prompts.
 *
 * Older backups stored a JSON array of text strings. Those rows still load as
 * text-only compatibility identities: they conservatively match any franchise
 * because their original franchise cannot be recovered. New rows are objects,
 * so generic prompts from different anime remain independent going forward.
 */
class QuestionHistoryStore internal constructor(
    private val prefs: SharedPreferences,
) {

    constructor(context: Context) : this(
        context.getSharedPreferences("nazo_qhistory", Context.MODE_PRIVATE),
    )

    private data class Entry(
        val identity: String,
        val text: String,
        val anime: String?,
    )

    private val entries: MutableList<Entry> = loadEntries()
    private val identities: MutableSet<String> =
        entries.mapTo(HashSet(), Entry::identity)

    private fun loadEntries(): MutableList<Entry> {
        val raw = prefs.getString(KEY_TEXTS, null) ?: return mutableListOf()
        return runCatching {
            val array = JSONArray(raw)
            val loaded = buildList<Entry> {
                repeat(array.length()) { index ->
                    when (val value = array.opt(index)) {
                        is String -> if (value.isNotBlank()) {
                            add(
                                Entry(
                                    QuestionIdentity.legacyTextKey(value),
                                    value.trim(),
                                    anime = null,
                                )
                            )
                        }
                        is JSONObject -> {
                            val text = value.optString("text").trim()
                            if (text.isNotBlank()) {
                                val anime = if (value.isNull("anime")) {
                                    null
                                } else {
                                    value.optString("anime")
                                        .trim()
                                        .takeIf(String::isNotBlank)
                                }
                                val identity = anime?.let { QuestionIdentity.create(it, text) }
                                    ?: QuestionIdentity.legacyTextKey(text)
                                add(Entry(identity, text, anime))
                            }
                        }
                    }
                }
            }
            // Corrupt/old duplicate rows collapse deterministically, keeping
            // the most recent display text and insertion order.
            val unique = LinkedHashMap<String, Entry>()
            loaded.forEach { entry ->
                unique.remove(entry.identity)
                unique[entry.identity] = entry
            }
            unique.values.toList().takeLast(MAX_HISTORY).toMutableList()
        }.getOrDefault(mutableListOf())
    }

    /** Re-reads the in-memory cache after a backup restore. */
    @Synchronized
    fun reload() {
        entries.clear()
        entries.addAll(loadEntries())
        identities.clear()
        entries.mapTo(identities, Entry::identity)
    }

    private fun save() {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("identity", entry.identity)
                    .put("anime", entry.anime ?: JSONObject.NULL)
                    .put("text", entry.text)
            )
        }
        prefs.edit().putString(KEY_TEXTS, array.toString()).apply()
    }

    /** Appends an answered question, deduped and FIFO-capped by stable identity. */
    @Synchronized
    fun record(question: Question) {
        val anime = question.anime.trim().takeIf(String::isNotBlank)
        record(
            Entry(
                identity = if (anime == null) {
                    QuestionIdentity.legacyTextKey(question.text)
                } else {
                    question.identity
                },
                text = question.text.trim(),
                anime = anime,
            )
        )
    }

    /** Compatibility API for callers/backups without franchise metadata. */
    @Synchronized
    fun record(text: String) {
        record(
            Entry(
                identity = QuestionIdentity.legacyTextKey(text),
                text = text.trim(),
                anime = null,
            )
        )
    }

    private fun record(entry: Entry) {
        if (entry.text.isBlank()) return
        if (entry.identity in identities) {
            entries.removeAll { it.identity == entry.identity }
        }
        identities.add(entry.identity)
        entries.add(entry)
        while (entries.size > MAX_HISTORY) {
            identities.remove(entries.removeAt(0).identity)
        }
        save()
    }

    /**
     * Exact new identities remain franchise-aware. A matching legacy text row
     * also counts because an old backup did not contain enough data to be narrower.
     */
    @Synchronized
    fun isSeen(question: Question): Boolean =
        question.identity in identities ||
            QuestionIdentity.legacyTextKey(question.text) in identities

    /** Compatibility check for text-only callers. */
    @Synchronized
    fun isSeen(text: String): Boolean =
        QuestionIdentity.legacyTextKey(text) in identities

    /** Most recent display texts for the provider prompt's avoid list. */
    @Synchronized
    fun recentForPrompt(max: Int = 20): List<String> =
        entries.takeLast(max).map(Entry::text)

    private companion object {
        const val KEY_TEXTS = "texts"
        const val MAX_HISTORY = 200
    }
}
