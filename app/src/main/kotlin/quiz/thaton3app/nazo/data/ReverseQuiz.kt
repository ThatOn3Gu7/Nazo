package quiz.thaton3app.nazo.data

/**
 * Answer-first finite quiz policy.
 *
 * A normal four-option deck is transformed only after local/AI selection. Each
 * item presents the original correct answer as the clue and offers four source
 * questions as possible matches. This keeps grading, timers, explanations,
 * statistics, review, and process restoration on the existing Question model.
 */
object ReverseQuiz {
    const val MODE = "reverse-quiz"
    const val LABEL = "Reverse Quiz"
    const val MIN_SOURCE_QUESTIONS = 4

    fun selectSourceDeck(candidates: List<Question>, count: Int): List<Question> {
        if (count <= 0) return emptyList()
        return candidates
            .distinctBy(Question::identity)
            .distinctBy { it.correctAnswer.trim().lowercase() }
            .take(count)
    }

    fun transformDeck(source: List<Question>): List<Question> {
        val unique = source.distinctBy(Question::identity)
        if (unique.size < MIN_SOURCE_QUESTIONS) return emptyList()
        return unique.mapIndexed { index, question ->
            val targetAnswer = question.correctAnswer.trim()
            if (targetAnswer.isBlank()) return emptyList()
            val distractors = (1 until unique.size)
                .map { offset -> unique[(index + offset) % unique.size] }
                // A clue must not truthfully answer two visible options.
                .filterNot { candidate ->
                    candidate.correctAnswer.trim().equals(targetAnswer, ignoreCase = true)
                }
                .map { it.text.trim() }
                .filter { it.isNotBlank() && !it.equals(question.text.trim(), ignoreCase = true) }
                .distinctBy { it.lowercase() }
                .take(3)
            if (distractors.size < 3) return emptyList()

            val correctQuestion = question.text.trim()
            val rawOptions = listOf(correctQuestion) + distractors
            val rotation = (index * 3 + 1) % rawOptions.size
            val options = rawOptions.drop(rotation) + rawOptions.take(rotation)
            question.copy(
                id = index + 1,
                text = "“$targetAnswer” is the answer. Which question does it match?",
                options = options,
                correctAnswer = correctQuestion,
                explanation = buildString {
                    append("“$targetAnswer” answers: $correctQuestion")
                    if (question.explanation.isNotBlank()) {
                        append(" ")
                        append(question.explanation.trim())
                    }
                },
            ).withStableIdentity(question.identity)
        }
    }

    /** Original prompt stored as the transformed question's correct option. */
    fun sourcePrompt(question: Question): String? = question.correctAnswer
        .trim()
        .takeIf { it.isNotBlank() && it in question.options }
}
