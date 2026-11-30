package quiz.thaton3app.nazo.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import quiz.thaton3app.nazo.data.AdaptiveDifficulty
import quiz.thaton3app.nazo.data.AdaptiveTier
import quiz.thaton3app.nazo.data.Question
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

internal enum class ApiFailureCategory {
    AUTHENTICATION,
    BILLING,
    RATE_LIMIT_OR_QUOTA,
    INVALID_REQUEST,
    MODEL_UNAVAILABLE,
    TEMPORARY_PROVIDER,
    INVALID_RESPONSE,
    OTHER_HTTP,
}

internal class ApiRequestException(
    val category: ApiFailureCategory,
    message: String,
    val statusCode: Int? = null,
    cause: Throwable? = null,
) : IOException(message, cause)

/** Deliberately narrow and bounded: only another model can plausibly fix these. */
internal object ModelFallbackPolicy {
    fun shouldTryAlternate(failure: Throwable): Boolean {
        val category = (failure as? ApiRequestException)?.category ?: return false
        return category == ApiFailureCategory.MODEL_UNAVAILABLE ||
            category == ApiFailureCategory.INVALID_RESPONSE
    }

    fun selectAlternate(
        currentModel: String,
        availableModels: List<String>,
        failure: Throwable,
        alternateAlreadyAttempted: Boolean,
    ): String? {
        if (alternateAlreadyAttempted || !shouldTryAlternate(failure)) return null
        return availableModels.firstOrNull { it.isNotBlank() && it != currentModel }
    }
}

/**
 * Performs the network call to a user-configured LLM provider and turns the response
 * into a list of [Question]. No third-party HTTP/JSON libraries are used — only the
 * Android SDK ([HttpURLConnection]) and [org.json], which are always available.
 */
object ApiClient {

    private const val TAG = "NazoApiClient"

    private const val GEMINI_SYSTEM_PROMPT = """You are Nazo, an expert anime trivia quiz generator for a mobile quiz app.
Your job: produce a set of multiple-choice anime trivia questions.

Hard rules:
- Output ONLY a JSON array. No markdown, no code fences, no commentary before or after.
- Produce exactly the number of questions requested.
- Each question object has exactly these keys:
  "theme"    : a short UPPERCASE sub-category tag (e.g. CHARACTERS, POWERS, STORY, WORLD, UNRESOLVED).
  "difficulty": exactly Easy, Medium, Hard, or Otaku Master.
  "question" : the question text, clear and unambiguous.
  "options"  : an array of exactly 4 distinct, plausible strings.
  "correctAnswer" : the EXACT text of one of the 4 options (never "A"/"B"/an index).
  "explanation" : 1-2 sentences explaining the correct answer, factual, no major spoilers
                  for Easy/Medium (Hard/Otaku Master may include spoilers).
- Difficulty calibration:
  Easy        = casual fans; well-known facts.
  Medium      = regular viewers.
  Hard        = deep lore / specific moments.
  Otaku Master= obscure, niche, debated, or unresolved points.
- If the requested topic is unknown to you, still generate reasonable, clearly-flagged
  questions rather than refusing; prefer broadly accepted facts.
- Keep language consistent with the user's request (default English)."""

    suspend fun generateQuiz(
        providerId: String,
        apiKey: String,
        model: String,
        topic: String,
        difficulty: String,
        count: Int,
        avoidQuestions: List<String> = emptyList(),
        finaleDifficulty: String? = null,
        categoryClimb: Boolean = false,
    ): Result<List<Question>> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = providerById(providerId)
                ?: throw IllegalArgumentException("Unknown provider: $providerId")

            // Ask for a small bounded surplus. The deterministic quality gate
            // below can then reject one weak/duplicate candidate without
            // shortening the player's requested deck or making another API call.
            val candidateCount = count + (count / 3).coerceIn(2, 4)
            val prompt = buildUserPrompt(
                topic = topic,
                difficulty = difficulty,
                count = candidateCount,
                requiredCount = count,
                avoidQuestions = avoidQuestions,
                finaleDifficulty = finaleDifficulty,
                categoryClimb = categoryClimb,
            )
            val url = endpoint.buildUrl(model, apiKey)

            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 30_000
                readTimeout = 60_000
                endpoint.headers(apiKey).forEach { (k, v) -> setRequestProperty(k, v) }
            }

            try {
                val body = endpoint.requestBody(prompt, model, GEMINI_SYSTEM_PROMPT)
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(StandardCharsets.UTF_8))
                }

                val code = connection.responseCode
                val raw = if (code in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                }

                if (code !in 200..299) {
                    throw httpFailure(code, endpoint.kind)
                }

                try {
                    val content = extractContent(endpoint.kind, raw)
                    val questions = parseQuestions(
                        raw = content,
                        topic = topic,
                        expectedCount = count,
                        requestedDifficulty = if (categoryClimb) "Adaptive" else difficulty,
                        finaleDifficulty = finaleDifficulty,
                        avoidQuestions = avoidQuestions,
                    )
                    if (questions.isEmpty()) {
                        throw IllegalStateException("Provider returned no questions")
                    }
                    questions
                } catch (e: JSONException) {
                    throw invalidResponseFailure(e)
                } catch (e: IllegalStateException) {
                    throw invalidResponseFailure(e)
                }
            } finally {
                connection.disconnect()
            }
        }.onFailure { e -> Log.e(TAG, "generateQuiz failed", e) }
    }

    /**
     * Asks the configured provider for a short anime-flavoured nickname.
     *
     * Reuses the same endpoint abstraction as [generateQuiz] rather than
     * introducing a second key/transport path, so a provider that works for
     * quizzes works here with no extra configuration.
     *
     * The result is sanitised before it is returned: models like to answer in
     * a sentence, wrap the name in quotes, or add an explanation. Only the
     * first plausible token survives, capped at [NICKNAME_MAX_LENGTH]. Returns
     * a failure when nothing usable comes back, which lets the caller keep the
     * user's current name rather than writing junk into their profile.
     */
    /**
     * Invents a handle for the player.
     *
     * [favouriteAnime] is the player's most-answered series, taken from their own
     * stats, and is woven into the prompt so the result reflects what they
     * actually play. Pass an empty list for a generic handle.
     *
     * [avoid] lists handles already offered in this sitting. An LLM asked a
     * byte-identical question tends to give a byte-identical answer — that is
     * what made repeated taps of Refresh return the same name forever — so the
     * previous suggestions are named as forbidden and a random angle is added
     * below to genuinely move the model off its favourite answer.
     */
    suspend fun generateNickname(
        providerId: String,
        apiKey: String,
        model: String,
        favouriteAnime: List<String> = emptyList(),
        avoid: List<String> = emptyList(),
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = providerById(providerId)
                ?: throw IllegalArgumentException("Unknown provider: $providerId")

            val taste = favouriteAnime
                .filter { it.isNotBlank() }
                .distinct()
                .take(3)
            val flavour = if (taste.isEmpty()) {
                "It should sound like an anime fan's handle. "
            } else {
                "The player mainly plays quizzes about: ${taste.joinToString(", ")}. " +
                    "Draw inspiration from those series — a character, place, term or " +
                    "motif from them — but do not copy a character's full name verbatim. "
            }

            // A different angle each tap. Without this the request is
            // byte-identical every time and the model simply repeats itself.
            val angle = NICKNAME_ANGLES.random()
            val recent = avoid.filter { it.isNotBlank() }.distinct().takeLast(8)
            val exclusion = if (recent.isEmpty()) {
                ""
            } else {
                "Do NOT suggest any of these, or anything close to them: " +
                    "${recent.joinToString(", ")}. "
            }

            val prompt = "Invent ONE short username for an anime quiz app player. " +
                "Rules: 3 to 16 characters, letters and digits only, no spaces, " +
                "no punctuation, no quotes, no explanation. " +
                flavour +
                exclusion +
                "$angle " +
                "Reply with the username and nothing else. " +
                // Gemini is forced into JSON mode below, so name the field
                // explicitly rather than letting it invent its own wrapper.
                """If you reply in JSON, use exactly {"username": "TheName"}."""

            val url = endpoint.buildUrl(model, apiKey)
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 20_000
                endpoint.headers(apiKey).forEach { (k, v) -> setRequestProperty(k, v) }
            }

            try {
                val body = endpoint.requestBody(
                    prompt,
                    model,
                    "You invent short usernames. Reply with one username only.",
                    // Without an explicit schema Gemini falls back to the QUIZ
                    // schema, which is why this used to come back as the string
                    // "theme" — the sanitizer was reading a quiz object's first
                    // field name, not a nickname.
                    textSchema("username"),
                )
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(StandardCharsets.UTF_8))
                }
                val code = connection.responseCode
                val raw = if (code in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                }
                if (code !in 200..299) {
                    throw IOException(friendlyHttpError(code, endpoint.kind))
                }
                sanitizeNickname(extractContent(endpoint.kind, raw))
                    ?: throw IllegalStateException("Provider returned no usable nickname")
            } finally {
                connection.disconnect()
            }
        }.onFailure { e ->
            // Deliberately does not log the key or the raw body.
            Log.e(TAG, "generateNickname failed: ${e.javaClass.simpleName}")
        }
    }

    /**
     * Rotating instructions that push the model somewhere new on each tap.
     * Deliberately about STYLE rather than content, so a personalized handle
     * stays personalized while still changing shape.
     */
    private val NICKNAME_ANGLES = listOf(
        "Make it sound bold and heroic.",
        "Make it playful and a little silly.",
        "Make it mysterious and quiet.",
        "Lean on a place or location.",
        "Lean on a weapon, power or technique.",
        "Use a compound of two short words.",
        "Make it sound like a veteran competitor.",
        "Include a number somewhere in it.",
        "Make it short and punchy — under eight characters.",
        "Make it sound elegant and old-fashioned.",
    )

    /** Longest nickname accepted from a model, matching the profile field's own limit. */
    private const val NICKNAME_MAX_LENGTH = 16

    /**
     * Field names a model might wrap the answer in. Checked in order; the first
     * present string wins.
     */
    private val NICKNAME_FIELDS = listOf(
        "username", "nickname", "name", "handle", "value", "text", "result",
    )

    /**
     * Words that are structure, not an answer. A model echoing its schema back
     * ("theme", "question") or prefixing its reply ("Username: Shadow") must not
     * have that label mistaken for the handle itself.
     */
    private val LABEL_WORDS = setOf(
        "theme", "question", "questions", "options", "answer", "correctanswer",
        "explanation", "username", "nickname", "name", "handle", "value", "text",
        "result", "json", "sure", "here", "how", "about", "the", "your", "user",
        "response", "output", "suggestion", "string", "object", "array", "null",
    )

    /**
     * Reduces a model's reply to a single safe handle, or null when nothing
     * usable is present.
     *
     * Handles the shapes providers actually return: a bare word, a quoted or
     * markdown-wrapped word, prose around the name ("Sure! How about
     * **ShadowRonin**?"), and JSON — either {"username": "X"} or a single-key
     * object whose key we do not recognise.
     *
     * Structural words are rejected rather than returned. This is what the
     * "theme" bug was: Gemini was being handed the quiz schema, replied with a
     * quiz object, and the old first-plausible-token scan returned its first
     * FIELD NAME as the nickname.
     */
    internal fun sanitizeNickname(content: String): String? {
        val cleaned = coerceModelJson(content).trim()

        // 1. Structured reply. Prefer a known field, else the sole value of a
        //    one-key object, so an unexpected wrapper still works.
        jsonCandidate(cleaned)?.let { fromJson ->
            return pickToken(fromJson, allowLabels = true)
        }

        // 2. Well-formed JSON that carried no usable field is a FAILURE, not
        //    something to scrape for words. Scraping is how a quiz object's
        //    "One Piece" theme could surface as the handle "One".
        if (looksLikeJson(cleaned)) return null

        // 3. Plain text: first plausible token that is not a label word. A reply
        //    that is nothing but a label yields null, so the caller keeps the
        //    current username rather than showing bad output.
        return pickToken(cleaned, allowLabels = false)
    }

    /** True for a reply that parses as a JSON object or array. */
    private fun looksLikeJson(cleaned: String): Boolean = when {
        cleaned.startsWith("{") -> runCatching { JSONObject(cleaned) }.isSuccess
        cleaned.startsWith("[") -> runCatching { JSONArray(cleaned) }.isSuccess
        else -> false
    }

    /** The string a JSON reply is really carrying, if it is JSON at all. */
    private fun jsonCandidate(cleaned: String): String? {
        if (!cleaned.startsWith("{")) return null
        val obj = runCatching { JSONObject(cleaned) }.getOrNull() ?: return null
        NICKNAME_FIELDS.forEach { field ->
            obj.keys().asSequence().firstOrNull { it.equals(field, ignoreCase = true) }
                ?.let { key ->
                    val v = obj.optString(key, "")
                    if (v.isNotBlank()) return v
                }
        }
        // Unrecognised single-key wrapper, e.g. {"handleSuggestion": "X"}.
        val keys = obj.keys().asSequence().toList()
        if (keys.size == 1) {
            val v = obj.optString(keys[0], "")
            if (v.isNotBlank()) return v
        }
        return null
    }

    /**
     * First token that could be a handle. When [allowLabels] is false, words
     * that are almost certainly structure or filler are skipped — but if every
     * token is filtered out that way, nothing is returned rather than falling
     * back to a bad guess.
     */
    private fun pickToken(source: String, allowLabels: Boolean): String? {
        val candidates = source
            // Anything that is not a letter or digit is a separator, so
            // markdown, quotes, brackets and punctuation all fall away without
            // needing to enumerate them.
            .split(Regex("""[^\p{L}\p{N}]+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val token = candidates.firstOrNull { candidate ->
            candidate.length in 3..NICKNAME_MAX_LENGTH &&
                candidate.all { it.isLetterOrDigit() } &&
                candidate.any { it.isLetter() } &&
                (allowLabels || candidate.lowercase() !in LABEL_WORDS)
        } ?: return null
        // Even inside JSON, never hand back a bare label.
        if (token.lowercase() in LABEL_WORDS) return null
        return token.take(NICKNAME_MAX_LENGTH)
    }

    // internal (not private) so other modes (e.g. modes/guessing_game) can reuse
    // the same response-shape handling instead of duplicating it.
    internal fun extractContent(kind: ProviderKind, raw: String): String = when (kind) {
        ProviderKind.GEMINI -> JSONObject(raw)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")

        ProviderKind.OPENAI -> JSONObject(raw)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")

        ProviderKind.ANTHROPIC -> JSONObject(raw)
            .getJSONArray("content")
            .getJSONObject(0)
            .getString("text")
    }

    // ------------------------------------------------------------------
    // Robust JSON coercion for imperfect model output.
    // ------------------------------------------------------------------
    // Several OpenAI-compatible gateway models (observed with OpenCode Zen,
    // 2026-09-02) don't return the clean JSON array the prompt asks for:
    // they wrap it in an object (json_object response mode encourages
    // {"questions":[...]}), add prose around it, fence it in markdown, or
    // leak <think> reasoning blocks. These helpers salvage the payload
    // instead of failing the whole generation.

    private val THINK_BLOCK = Regex("(?s)<think>.*?</think>")
    private val FENCED_BLOCK = Regex("(?si)```(?:json)?\\s*(.*?)```")

    /** Strips reasoning blocks and markdown fences from model output. */
    internal fun coerceModelJson(raw: String): String {
        var s = raw.trim()
        if (s.contains("<think>")) s = s.replace(THINK_BLOCK, "").trim()
        val fence = FENCED_BLOCK.find(s)
        s = if (fence != null && fence.groupValues[1].isNotBlank()) {
            fence.groupValues[1].trim()
        } else {
            s.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        }
        return s
    }

    /**
     * Returns the first balanced `open`...`close` block in [s] (string-literal
     * aware, so brackets inside JSON strings don't confuse the scan), or null.
     */
    internal fun firstBalancedBlock(s: String, open: Char, close: Char): String? {
        val start = s.indexOf(open)
        if (start < 0) return null
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until s.length) {
            val c = s[i]
            when {
                escaped -> escaped = false
                inString && c == '\\' -> escaped = true
                c == '"' -> inString = !inString
                !inString && c == open -> depth++
                !inString && c == close -> {
                    depth--
                    if (depth == 0) return s.substring(start, i + 1)
                }
            }
        }
        return null
    }

    /**
     * Coerces model output into the question JSONArray using, in order:
     * 1) the cleaned text as a bare array;
     * 2) an object wrapper's first array-valued field (common keys first);
     * 3) the first balanced [...] block anywhere in the text.
     */
    private fun extractQuestionArray(content: String): JSONArray {
        val cleaned = coerceModelJson(content)
        runCatching { return JSONArray(cleaned) }
        runCatching {
            val obj = JSONObject(cleaned)
            for (key in arrayOf("questions", "quiz", "items", "data", "results")) {
                obj.optJSONArray(key)?.let { return it }
            }
            val names = obj.names()
            if (names != null) {
                for (i in 0 until names.length()) {
                    obj.optJSONArray(names.getString(i))?.let { return it }
                }
            }
        }
        firstBalancedBlock(cleaned, '[', ']')?.let { block ->
            runCatching { return JSONArray(block) }
        }
        throw JSONException("Model returned no parsable JSON question array")
    }

    /**
     * Canonical form for matching a declared correctAnswer to its option and
     * for detecting duplicate options: trimmed, whitespace-collapsed,
     * case-folded. Display strings are never altered beyond trimming.
     */
    private fun canon(s: String): String =
        s.trim().lowercase().replace(Regex("\\s+"), " ")

    /**
     * Coerces one raw `options` entry to display text, or null when the entry
     * is not a usable scalar (missing, JSON null, nested object/array).
     * Numbers and booleans become their string form — the device's org.json
     * already did this in getString, and quiz options legitimately include
     * numbers ("How many tails...?" -> 9).
     */
    private fun optionText(v: Any?): String? = when (v) {
        null -> null
        JSONObject.NULL -> null
        is String -> v.trim().takeIf { it.isNotEmpty() }
        is Number, is Boolean -> v.toString()
        else -> null
    }

    /**
     * Parses and STRICTLY validates a model reply into questions.
     *
     * An accepted question must have exactly four nonblank, mutually distinct
     * options and a nonblank question text, and its declared `correctAnswer`
     * must resolve to one of those options (case/whitespace-insensitive).
     * Nothing is ever invented: a question whose answer does not match its
     * options is REJECTED rather than papered over with a guessed "correct"
     * answer, and malformed entries are dropped individually instead of
     * poisoning the batch.
     *
     * The reply as a whole must yield at least [expectedCount] valid questions
     * (extras are truncated to the request); anything less throws, which routes
     * the failure through generateQuiz's existing error handling — an unusable
     * response is eligible for one explicit alternate-model attempt, then the
     * error card with "Use local quiz" — instead of silently serving a short or
     * mis-scored quiz. No extra API requests are made here.
     */
    internal fun parseQuestions(
        raw: String,
        topic: String,
        expectedCount: Int = 0,
        requestedDifficulty: String = "Medium",
        finaleDifficulty: String? = null,
        avoidQuestions: List<String> = emptyList(),
    ): List<Question> {
        val arr = extractQuestionArray(raw)
        val list = mutableListOf<Question>()
        for (i in 0 until arr.length()) {
            // A non-object element is one malformed question, not a dead batch.
            val o = arr.optJSONObject(i) ?: continue
            val questionText = o.optString("question", o.optString("text", "")).trim()
            if (questionText.isBlank()) continue

            val optionsArr = o.optJSONArray("options") ?: continue
            if (optionsArr.length() != 4) continue
            val options = (0 until 4).map { optionText(optionsArr.opt(it)) ?: "" }
            if (options.any { it.isEmpty() }) continue
            if (options.map { canon(it) }.toSet().size != 4) continue

            val rawCorrect = o.optString("correctAnswer", "")
            if (rawCorrect.isBlank()) continue
            // Resolve the declared answer to its option by reasonable
            // case/whitespace matching — NEVER guess. No match rejects the
            // question instead of promoting options.first() to "correct".
            val correctAnswer = options.firstOrNull { canon(it) == canon(rawCorrect) } ?: continue
            val declaredDifficulty = AdaptiveTier.fromLabel(o.optString("difficulty", ""))
            val questionDifficulty = when {
                AdaptiveDifficulty.isAdaptive(requestedDifficulty) -> {
                    // Adaptive generation is only useful when every candidate says
                    // which tier it actually belongs to. Missing/unknown labels are
                    // rejected instead of silently pretending a question is Medium.
                    declaredDifficulty?.label ?: continue
                }
                else -> AdaptiveTier.fromLabel(requestedDifficulty)?.label
                    ?: declaredDifficulty?.label
                    ?: AdaptiveTier.MEDIUM.label
            }

            list += Question(
                id = list.size + 1,
                anime = topic.ifBlank {
                    o.optString("anime", o.optString("theme", "Anime"))
                },
                theme = o.optString("theme", "ANIME QUIZ").uppercase(),
                difficulty = questionDifficulty,
                text = questionText,
                options = options,
                correctAnswer = correctAnswer,
                explanation = o.optString("explanation", ""),
            )
        }
        // Structural validity is necessary but not sufficient. Score semantic
        // quality and near-duplicate facts before anything reaches cache or play.
        val quality = QuestionQualityScorer.filterBatch(
            questions = list,
            avoidQuestions = avoidQuestions,
        )
        if (expectedCount > 0 && quality.accepted.size < expectedCount) {
            val issueSummary = quality.rejectedIssues.entries
                .sortedByDescending { it.value }
                .take(3)
                .joinToString { (issue, occurrences) ->
                    "${issue.summary}=$occurrences"
                }
                .ifBlank { "none" }
            val structuralRejected = (arr.length() - list.size).coerceAtLeast(0)
            throw IllegalStateException(
                "Provider returned only ${quality.accepted.size} of $expectedCount unique valid questions " +
                    "after quality scoring (malformed=$structuralRejected, " +
                    "qualityRejected=${quality.rejectedCount}, " +
                    "duplicates=${quality.duplicateCount}, issues=$issueSummary)"
            )
        }

        val selected = if (expectedCount > 0) {
            selectQualityDeck(
                candidates = quality.accepted,
                count = expectedCount,
                adaptive = AdaptiveDifficulty.isAdaptive(requestedDifficulty),
                finaleDifficulty = finaleDifficulty,
            )
        } else {
            quality.accepted
        }
        return selected.mapIndexed { index, question -> question.copy(id = index + 1) }
    }

    /** Keeps adaptive/climb tiers balanced while preserving provider order. */
    private fun selectQualityDeck(
        candidates: List<Question>,
        count: Int,
        adaptive: Boolean,
        finaleDifficulty: String?,
    ): List<Question> {
        if (count <= 0) return emptyList()
        val finale = finaleDifficulty?.let { candidates.lastOrNull() }
        val regularCount = (count - if (finale != null) 1 else 0).coerceAtLeast(0)
        val regularPool = if (finale != null) candidates.dropLast(1) else candidates
        val regular = if (!adaptive) {
            regularPool.take(regularCount)
        } else {
            val tiers = AdaptiveTier.entries
            val baseQuota = regularCount / tiers.size
            val remainder = regularCount % tiers.size
            val quota = tiers.mapIndexed { index, tier ->
                tier to (baseQuota + if (index < remainder) 1 else 0)
            }.toMap().toMutableMap()
            val chosen = mutableListOf<Question>()
            regularPool.forEach { question ->
                val tier = AdaptiveTier.fromLabel(question.difficulty) ?: return@forEach
                if ((quota[tier] ?: 0) > 0) {
                    chosen += question
                    quota[tier] = (quota[tier] ?: 0) - 1
                }
            }
            if (chosen.size < regularCount) {
                val chosenIds = chosen.map(Question::identity).toSet()
                chosen += regularPool
                    .filterNot { it.identity in chosenIds }
                    .take(regularCount - chosen.size)
            }
            // Selection above follows tier quotas; restore the provider's broad
            // to specialist order for Category Climb and stable cache behavior.
            val selectedIds = chosen.map(Question::identity).toSet()
            regularPool.filter { it.identity in selectedIds }.take(regularCount)
        }
        val withFinale = if (finale != null) {
            val finaleTier = AdaptiveTier.fromLabel(finaleDifficulty)?.label
                ?: finale.difficulty
            regular + finale.copy(difficulty = finaleTier)
        } else {
            regular
        }
        return withFinale.take(count)
    }

    private fun buildUserPrompt(
        topic: String,
        difficulty: String,
        count: Int,
        requiredCount: Int = count,
        language: String = "English",
        avoidQuestions: List<String> = emptyList(),
        finaleDifficulty: String? = null,
        categoryClimb: Boolean = false,
    ): String {
        val topicLine = if (topic.isNotBlank()) " about \"$topic\"" else " about any popular anime"
        val adaptive = AdaptiveDifficulty.isAdaptive(difficulty)
        val diffLine = if (!adaptive && difficulty.isNotBlank()) " at \"$difficulty\" difficulty" else ""
        return buildString {
            append("Generate exactly $count candidate anime trivia questions$topicLine$diffLine. ")
            append("The app will quality-check them and needs at least $requiredCount clearly distinct, playable questions. ")
            append("Do not use placeholders, subjective/debatable wording, overlapping options, answer clues, ")
            append("'all/none of the above', or trivial rephrasings of the same fact. ")
            if (categoryClimb) {
                append("This is a four-tier CATEGORY CLIMB. Order the array from broad knowledge to specialist knowledge. ")
                if (topic.isBlank()) {
                    append("Choose ONE coherent popular anime or category and keep every question inside that same theme. ")
                }
                append("Use roughly equal consecutive sections: Easy BROAD KNOWLEDGE (popular characters, worlds, headline facts), ")
                append("Medium CORE THEME (central cast, setting, powers, major arcs), Hard DEEP CUTS ")
                append("(supporting details and specific moments), then Otaku Master SPECIALIST ")
                append("(obscure lore, chronology, and production knowledge). ")
                append("Label every item with its real difficulty and keep all questions tied to the requested theme. ")
            } else if (adaptive) {
                append("Build a balanced adaptive candidate set across Easy, Medium, Hard, and Otaku Master. ")
                append("Label every item with its real difficulty so the app can choose the next tier live. ")
            }
            if (finaleDifficulty != null) {
                append("Make the FINAL question a distinct $finaleDifficulty difficulty finale; ")
                append("it should test a deeper fact than the earlier questions while remaining fair and unambiguous. ")
            }
            append("Use exactly 4 answer options per question. ")
            append("Respond ONLY with the JSON array described in your instructions ")
            append("(keys: theme, difficulty, question, options, correctAnswer, explanation). ")
            append("Do not include any text outside the JSON array.")
            if (language != "English") append(" Write all question text and explanations in $language.")
            // Session anti-repeat (session/SessionMemory): the player already
            // answered these this launch — demand genuinely new material.
            if (avoidQuestions.isNotEmpty()) {
                append(" The player has ALREADY answered the following questions in this session.")
                append(" Do NOT repeat or trivially reword ANY of them — every generated question")
                append(" must cover different facts: ")
                append(avoidQuestions.joinToString(" | ") { "\"${it.take(120)}\"" })
            }
        }
    }

    /**
     * Fetches the list of models the user's key can actually use. For Gemini this queries the public
     * model list and keeps only those supporting `generateContent`. OpenAI-style providers (incl.
     * OpenRouter) hit their `/v1/models` endpoint behind a Bearer key. The response is parsed by
     * [ProviderEndpoint.parseModels], which also extracts OpenRouter's free/priced metadata.
     */
    suspend fun fetchModels(providerId: String, apiKey: String): Result<List<ModelInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = providerById(providerId)
                ?: throw IllegalArgumentException("Unknown provider: $providerId")
            val url = endpoint.modelsUrl(apiKey)
            if (url == null) return@runCatching endpoint.models

            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 15_000
                endpoint.headers(apiKey).forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                val code = connection.responseCode
                val raw = if (code in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                if (code !in 200..299) throw IOException("Models list returned HTTP $code")
                val models = endpoint.parseModels(raw)
                models.ifEmpty { endpoint.models }
            } finally {
                connection.disconnect()
            }
        }.onFailure { e -> Log.e(TAG, "fetchModels failed", e) }
    }

    internal fun httpFailure(code: Int, kind: ProviderKind): ApiRequestException =
        ApiRequestException(
            category = when (code) {
                400 -> ApiFailureCategory.INVALID_REQUEST
                401, 403 -> ApiFailureCategory.AUTHENTICATION
                402 -> ApiFailureCategory.BILLING
                404 -> ApiFailureCategory.MODEL_UNAVAILABLE
                429 -> ApiFailureCategory.RATE_LIMIT_OR_QUOTA
                in 500..599 -> ApiFailureCategory.TEMPORARY_PROVIDER
                else -> ApiFailureCategory.OTHER_HTTP
            },
            message = friendlyHttpError(code, kind),
            statusCode = code,
        )

    internal fun invalidResponseFailure(cause: Throwable): ApiRequestException =
        ApiRequestException(
            category = ApiFailureCategory.INVALID_RESPONSE,
            message = cause.message ?: "The selected model returned an unusable response.",
            cause = cause,
        )

    // internal — shared with other modes' API clients (see extractContent above).
    internal fun friendlyHttpError(code: Int, kind: ProviderKind): String = when (code) {
        400 -> "Request error (check the selected model)."
        401, 403 -> "The API key was rejected. Check it in AI & Model Configuration."
        402 -> "Billing or account credit is required by this provider."
        404 -> "That model wasn't found. Re-fetch models or pick another from the list."
        429 -> "Rate limit / quota reached. Try again later or use a local quiz."
        in 500..599 -> "The provider is temporarily unavailable. Try again."
        else -> "Provider returned HTTP $code."
    }
}

/** In-memory cache of generated quizzes for the current app session (keyed by request params). */
object QuizCache {
    // Guarded by [lock]: generateQuiz runs on Dispatchers.IO and several
    // requests can be in flight at once (a quiz build plus a prefetch), so an
    // unsynchronised LinkedHashMap could interleave a put() resize with a
    // read and corrupt the map or throw ConcurrentModificationException.
    private val lock = Any()
    private val map = LinkedHashMap<String, List<Question>>()
    private const val MAX = 20

    fun key(
        provider: String,
        model: String,
        topic: String,
        difficulty: String,
        count: Int,
        finaleDifficulty: String? = null,
        categoryClimb: Boolean = false,
        reverseQuiz: Boolean = false,
    ): String = "$provider:$model:$topic:$difficulty:$count:" +
        "finale=${finaleDifficulty.orEmpty()}:climb=$categoryClimb:reverse=$reverseQuiz"

    fun get(key: String): List<Question>? = synchronized(lock) { map[key] }

    fun put(key: String, value: List<Question>) = synchronized(lock) {
        map.remove(key)
        map[key] = value.distinctBy(Question::identity)
        while (map.size > MAX) map.remove(map.keys.first())
    }

    internal fun clearForTests() = synchronized(lock) { map.clear() }
}
