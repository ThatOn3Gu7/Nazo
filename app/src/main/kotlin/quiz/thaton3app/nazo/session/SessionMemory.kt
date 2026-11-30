package quiz.thaton3app.nazo.session

import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuestionIdentity

/**
 * Per-launch memory of everything the player has already been asked, shared
 * by BOTH game modes (owner request: one system for quiz + guessing game).
 *
 * Purely in-memory (object state), so it naturally scopes to one app session:
 * a fresh launch starts with a clean slate, exactly as specified. Within a
 * session it guarantees:
 *
 *  - QUIZ: a question answered (or failed) in ANY earlier round never comes
 *    back — the local bank prefers unseen questions, AI providers are told
 *    which questions to avoid IN THE PROMPT, and AI/cached responses are
 *    re-ordered to put unseen questions first.
 *  - GUESSING GAME: a target (or any of its aliases) from ANY earlier game
 *    this session is added to the AI's avoid list — previously that list
 *    only lasted one game.
 *
 * Quiz membership uses [Question.identity], the same franchise-aware,
 * punctuation-insensitive identity as cache, local-bank, persistent-history,
 * and missed-question logic. Avoid lists retain original display text and are
 * capped to keep provider prompts small.
 */
object SessionMemory {

    private const val MAX_PROMPT_QUESTIONS = 40
    private const val MAX_PROMPT_TARGETS = 40

    /** Stable question identities seen this session. */
    private val seenQuestions = HashSet<String>()

    /** Original question texts, insertion-ordered by stable identity. */
    private val questionHistory = LinkedHashMap<String, String>()

    /** Guessing-game targets + aliases played this session (original text). */
    private val guessTargets = LinkedHashSet<String>()

    /** Marks a quiz question as asked-and-answered this session. */
    @Synchronized
    fun recordQuestion(question: Question) {
        recordQuestion(question.identity, question.text)
    }

    /**
     * Compatibility overload for callers without franchise metadata. New quiz
     * paths should pass [Question] so generic prompts from different anime stay distinct.
     */
    @Synchronized
    fun recordQuestion(text: String) {
        recordQuestion(QuestionIdentity.legacyTextKey(text), text)
    }

    private fun recordQuestion(identity: String, text: String) {
        if (text.isBlank()) return
        if (seenQuestions.add(identity)) questionHistory[identity] = text.trim()
    }

    /** True when this exact question or a text-only compatibility row was played. */
    @Synchronized
    fun isQuestionSeen(question: Question): Boolean =
        question.identity in seenQuestions ||
            QuestionIdentity.legacyTextKey(question.text) in seenQuestions

    /** Compatibility check for a question whose franchise is unavailable. */
    @Synchronized
    fun isQuestionSeen(text: String): Boolean =
        QuestionIdentity.legacyTextKey(text) in seenQuestions

    /** Most recent seen questions, for the provider prompt's avoid list. */
    @Synchronized
    fun questionAvoidList(): List<String> =
        questionHistory.values.toList().takeLast(MAX_PROMPT_QUESTIONS)

    /** Marks a guessing-game target (or alias) as played this session. */
    @Synchronized
    fun recordGuessTarget(name: String) {
        if (name.isNotBlank()) guessTargets.add(name.trim())
    }

    /** All targets/aliases played this session (capped, most recent last). */
    @Synchronized
    fun guessAvoidList(): List<String> = guessTargets.toList().takeLast(MAX_PROMPT_TARGETS)

    /** Deterministic JVM-test isolation; production naturally resets on process start. */
    @Synchronized
    internal fun resetForTests() {
        seenQuestions.clear()
        questionHistory.clear()
        guessTargets.clear()
    }
}
