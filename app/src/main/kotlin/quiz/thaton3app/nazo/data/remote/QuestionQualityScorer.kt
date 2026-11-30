package quiz.thaton3app.nazo.data.remote

import quiz.thaton3app.nazo.data.Question
import java.text.Normalizer
import java.util.Locale

internal enum class QuestionQualityIssue(
    val deduction: Int,
    val hardReject: Boolean = false,
    val summary: String,
) {
    QuestionTooShort(60, hardReject = true, summary = "question too short"),
    QuestionTooLong(55, hardReject = true, summary = "question too long"),
    PlaceholderText(100, hardReject = true, summary = "placeholder text"),
    MissingExplanation(60, hardReject = true, summary = "missing explanation"),
    WeakExplanation(10, summary = "weak explanation"),
    SubjectiveOrAmbiguous(45, summary = "ambiguous wording"),
    DanglingReference(45, summary = "missing context"),
    MetaOption(60, hardReject = true, summary = "meta answer option"),
    LabelledOption(35, hardReject = true, summary = "labelled answer option"),
    OptionTooLong(50, hardReject = true, summary = "answer option too long"),
    OverlappingOptions(55, hardReject = true, summary = "overlapping options"),
    AnswerLeakedByQuestion(70, hardReject = true, summary = "answer revealed in question"),
    CorrectAnswerLengthOutlier(35, summary = "correct answer length giveaway"),
    CorrectAnswerKindOutlier(40, summary = "correct answer format giveaway"),
}

internal data class QuestionQualityAssessment(
    val score: Int,
    val issues: Set<QuestionQualityIssue>,
) {
    val accepted: Boolean
        get() = score >= QuestionQualityScorer.MinimumAcceptedScore &&
            issues.none(QuestionQualityIssue::hardReject)
}

internal data class QuestionQualityBatch(
    val accepted: List<Question>,
    val rejectedCount: Int,
    val rejectedIssues: Map<QuestionQualityIssue, Int>,
    val duplicateCount: Int,
)

/**
 * Deterministic, provider-independent quality gate for generated questions.
 *
 * Structural parsing still owns JSON correctness. This layer scores semantic
 * warning signs that valid JSON cannot reveal: subjective or context-free
 * prompts, answer leakage, implausibly distinctive correct options, overlapping
 * choices, placeholders, and near-duplicate facts. Local reviewed questions do
 * not pass through this gate.
 */
internal object QuestionQualityScorer {
    const val MinimumAcceptedScore: Int = 70

    private val placeholderPattern = Regex(
        "^(q(?:uestion)?\\s*#?\\d*|tbd|todo|placeholder|lorem ipsum)[?.!]*$",
        RegexOption.IGNORE_CASE,
    )
    private val subjectivePattern = Regex(
        "\\b(best|better|greatest|strongest|most powerful|favorite|favourite|" +
            "arguably|probably|possibly|might be|could be)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val attributedPattern = Regex(
        "\\b(according to|officially|ranked|states that|calls? .* the|" +
            "known as|holds? the title)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val danglingReferencePattern = Regex(
        "\\b(who|what|where|when|why|how)\\s+(is|are|was|were|did|does)\\s+" +
            "(he|she|they|it|this|that)\\b|\\b(which one|this character|that character)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val labelledOptionPattern = Regex("^[A-Da-d]\\s*[).:\\-]\\s*.+")
    private val metaOptionPattern = Regex(
        "\\b(all of the above|none of the above|both [a-d] and [a-d]|" +
            "all answers|none of these|all of these)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val numericPattern = Regex("[-+]?\\d+(?:[.,]\\d+)?(?:%|st|nd|rd|th)?")

    private val duplicateStopWords = setOf(
        "a", "an", "and", "are", "as", "at", "be", "became", "by", "did", "do",
        "does", "for", "from", "has", "have", "how", "in", "is", "it", "of", "on",
        "the", "to", "was", "were", "what", "when", "where", "which", "who", "why",
    )

    fun assess(question: Question): QuestionQualityAssessment {
        val issues = linkedSetOf<QuestionQualityIssue>()
        val text = question.text.trim()
        val normalizedQuestion = normalizeWords(text)
        val explanation = question.explanation.trim()

        when {
            normalizedQuestion.length < 8 -> issues += QuestionQualityIssue.QuestionTooShort
            normalizedQuestion.length > 260 -> issues += QuestionQualityIssue.QuestionTooLong
        }
        if (placeholderPattern.matches(text)) {
            issues += QuestionQualityIssue.PlaceholderText
        }
        if (explanation.length < 12) {
            issues += QuestionQualityIssue.MissingExplanation
        } else if (explanation.length < 32) {
            issues += QuestionQualityIssue.WeakExplanation
        }
        if (subjectivePattern.containsMatchIn(text) &&
            !attributedPattern.containsMatchIn(text)
        ) {
            issues += QuestionQualityIssue.SubjectiveOrAmbiguous
        }
        if (danglingReferencePattern.containsMatchIn(text)) {
            issues += QuestionQualityIssue.DanglingReference
        }

        val options = question.options.map(String::trim)
        if (options.any(metaOptionPattern::containsMatchIn)) {
            issues += QuestionQualityIssue.MetaOption
        }
        if (options.any(labelledOptionPattern::matches)) {
            issues += QuestionQualityIssue.LabelledOption
        }
        if (options.any { it.length > 120 }) {
            issues += QuestionQualityIssue.OptionTooLong
        }
        if (options.indices.any { left ->
                ((left + 1) until options.size).any { right ->
                    optionsOverlap(options[left], options[right])
                }
            }
        ) {
            issues += QuestionQualityIssue.OverlappingOptions
        }

        val correctIndex = options.indexOf(question.correctAnswer)
        if (correctIndex >= 0) {
            val correct = options[correctIndex]
            val normalizedCorrect = normalizeWords(correct)
            if (normalizedCorrect.length >= 2 &&
                " $normalizedQuestion ".contains(" $normalizedCorrect ")
            ) {
                issues += QuestionQualityIssue.AnswerLeakedByQuestion
            }
            val distractorLengths = options.indices
                .filter { it != correctIndex }
                .map { options[it].length.coerceAtLeast(1) }
                .sorted()
            val medianDistractor = distractorLengths[distractorLengths.size / 2]
            val correctLength = correct.length.coerceAtLeast(1)
            val conspicuouslyLong = correctLength >= medianDistractor + 16 &&
                correctLength >= medianDistractor * 2.4f
            val conspicuouslyShort = medianDistractor >= correctLength + 10 &&
                correctLength * 2.8f <= medianDistractor
            if (conspicuouslyLong || conspicuouslyShort) {
                issues += QuestionQualityIssue.CorrectAnswerLengthOutlier
            }

            val kinds = options.map(::optionKind)
            if (kinds.count { it == kinds[correctIndex] } == 1 &&
                kinds.distinct().size > 1
            ) {
                issues += QuestionQualityIssue.CorrectAnswerKindOutlier
            }
        }

        val score = (100 - issues.sumOf(QuestionQualityIssue::deduction)).coerceIn(0, 100)
        return QuestionQualityAssessment(score = score, issues = issues)
    }

    fun filterBatch(
        questions: List<Question>,
        avoidQuestions: List<String> = emptyList(),
    ): QuestionQualityBatch {
        val accepted = mutableListOf<Pair<Question, QuestionQualityAssessment>>()
        val rejected = linkedMapOf<QuestionQualityIssue, Int>()
        var rejectedCount = 0
        var duplicateCount = 0

        questions.forEach { question ->
            val assessment = assess(question)
            if (!assessment.accepted) {
                rejectedCount++
                assessment.issues.forEach { issue ->
                    rejected[issue] = (rejected[issue] ?: 0) + 1
                }
                return@forEach
            }
            if (avoidQuestions.any { previous -> areNearDuplicates(question.text, previous) }) {
                duplicateCount++
                return@forEach
            }

            val duplicateIndex = accepted.indexOfFirst { (kept, _) ->
                kept.identity == question.identity || areNearDuplicates(kept.text, question.text)
            }
            if (duplicateIndex < 0) {
                accepted += question to assessment
            } else {
                duplicateCount++
                if (assessment.score > accepted[duplicateIndex].second.score) {
                    accepted[duplicateIndex] = question to assessment
                }
            }
        }

        return QuestionQualityBatch(
            accepted = accepted.map { it.first },
            rejectedCount = rejectedCount,
            rejectedIssues = rejected,
            duplicateCount = duplicateCount,
        )
    }

    internal fun areNearDuplicates(first: String, second: String): Boolean {
        val normalizedFirst = normalizeWords(first)
        val normalizedSecond = normalizeWords(second)
        if (normalizedFirst == normalizedSecond) return true

        val firstTokens = contentTokens(normalizedFirst)
        val secondTokens = contentTokens(normalizedSecond)
        if (firstTokens.size < 2 || secondTokens.size < 2) return false
        val shared = firstTokens.intersect(secondTokens).size
        if (shared < 2) return false
        val containment = shared.toFloat() / minOf(firstTokens.size, secondTokens.size)
        val union = firstTokens.union(secondTokens).size
        val jaccard = if (union == 0) 0f else shared.toFloat() / union
        return containment >= 0.75f && jaccard >= 0.45f
    }

    private fun optionsOverlap(first: String, second: String): Boolean {
        val firstTokens = optionTokens(first)
        val secondTokens = optionTokens(second)
        if (firstTokens.isEmpty() || secondTokens.isEmpty()) return false
        val shared = firstTokens.intersect(secondTokens).size
        val smaller = minOf(firstTokens.size, secondTokens.size)
        return shared == smaller || shared.toFloat() / maxOf(firstTokens.size, secondTokens.size) >= 0.8f
    }

    private fun optionKind(option: String): String {
        val normalized = normalizeWords(option)
        return when {
            numericPattern.matches(normalized.replace(" ", "")) -> "number"
            normalized in setOf("true", "false", "yes", "no") -> "boolean"
            else -> "text"
        }
    }

    private fun contentTokens(normalized: String): Set<String> = normalized
        .split(' ')
        .filter { it.length > 1 && it !in duplicateStopWords }
        .toSet()

    private fun optionTokens(option: String): Set<String> = normalizeWords(option)
        .split(' ')
        .filter(String::isNotBlank)
        .toSet()

    private fun normalizeWords(value: String): String = Normalizer
        .normalize(value, Normalizer.Form.NFKC)
        .lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
}
