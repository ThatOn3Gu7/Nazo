package quiz.thaton3app.nazo.data

// The basic structure of a single question.
// `anime` is the series the question belongs to (used for "top mastered anime"
// stats); `theme` is a finer sub-category (characters / story / powers / ...).
data class Question(
    /** Provider/deck position retained for snapshot compatibility; not a durable identity. */
    val id: Int = 0,
    val anime: String = "",
    val theme: String = "",
    val difficulty: String = "Medium",
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
) {
    private var identityOverride: String? = null
    private var computedIdentity: String? = null

    /** One durable content identity shared by every question consumer. */
    val identity: String
        get() = identityOverride ?: computedIdentity ?: QuestionIdentity
            .create(anime, text)
            .also { computedIdentity = it }

    /**
     * Applies a previously resolved source identity to a fresh transformed or
     * restored copy. Kept out of the constructor so the very large packaged
     * bank's static initializer remains below the JVM method-size limit.
     */
    internal fun withStableIdentity(identity: String): Question = apply {
        identityOverride = identity.takeIf(QuestionIdentity::isSupportedKey)
    }

    /**
     * Returns a copy with the option ORDER shuffled. The [correctAnswer] string is
     * untouched, so the right answer simply lands in a different position — keeping
     * repeated questions from feeling repetitive across runs.
     */
    fun withShuffledOptions(): Question =
        copy(options = options.shuffled()).withStableIdentity(identity)
}
