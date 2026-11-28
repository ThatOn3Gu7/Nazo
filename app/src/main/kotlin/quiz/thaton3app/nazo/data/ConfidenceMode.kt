package quiz.thaton3app.nazo.data

/** Stable identity and pure policy for Confidence Mode. */
object ConfidenceMode {
    const val MODE = "confidence"
    const val LABEL = "Confidence"
}

enum class ConfidenceRating(val label: String, val shortLabel: String) {
    GUESSING("Guessing", "GUESSING"),
    PRETTY_SURE("Pretty sure", "PRETTY SURE"),
    CERTAIN("Certain", "CERTAIN"),
}

/**
 * One self-assessment captured before correctness is revealed.
 * A null rating is reserved for a timeout, where no answer was chosen to rate.
 */
data class ConfidenceResponse(
    val rating: ConfidenceRating?,
    val assisted: Boolean = false,
)

enum class ConfidenceQuestionStage {
    ANSWERING,
    RATING,
    REVEALED,
}

internal fun confidenceQuestionStage(
    confidenceMode: Boolean,
    lockedAnswer: String?,
    graded: Boolean,
): ConfidenceQuestionStage = when {
    graded -> ConfidenceQuestionStage.REVEALED
    confidenceMode && lockedAnswer != null -> ConfidenceQuestionStage.RATING
    else -> ConfidenceQuestionStage.ANSWERING
}

internal fun confidenceCanReveal(
    confidenceMode: Boolean,
    rating: ConfidenceRating?,
): Boolean = !confidenceMode || rating != null

enum class ConfidenceCalibration(val label: String) {
    WELL_CALIBRATED("Well calibrated"),
    KNOWLEDGE_RAN_AHEAD("Knowledge was stronger than it felt"),
    CONFIDENCE_RAN_HIGH("Confidence ran high"),
    NOT_ENOUGH_EVIDENCE("More ratings will sharpen the signal"),
}

data class ConfidenceRunSummary(
    val ratedAnswers: Int,
    val knownAnswers: Int,
    val uncertainCorrect: Int,
    val acknowledgedGaps: Int,
    val misconceptions: Int,
    val assistedAnswers: Int,
    val calibration: ConfidenceCalibration,
) {
    companion object {
        fun from(
            questions: List<Question>,
            userAnswers: List<String?>,
            responses: List<ConfidenceResponse>,
        ): ConfidenceRunSummary {
            var rated = 0
            var known = 0
            var uncertain = 0
            var acknowledgedGaps = 0
            var misconceptions = 0
            var assisted = 0

            questions.forEachIndexed { index, question ->
                val response = responses.getOrNull(index) ?: return@forEachIndexed
                val rating = response.rating ?: return@forEachIndexed
                val correct = userAnswers.getOrNull(index) == question.correctAnswer
                rated++
                if (response.assisted) assisted++
                when {
                    correct && (rating == ConfidenceRating.GUESSING || response.assisted) ->
                        uncertain++
                    correct -> known++
                    rating == ConfidenceRating.CERTAIN -> misconceptions++
                    else -> acknowledgedGaps++
                }
            }

            val calibration = when {
                rated < 3 -> ConfidenceCalibration.NOT_ENOUGH_EVIDENCE
                misconceptions >= 2 && misconceptions > uncertain ->
                    ConfidenceCalibration.CONFIDENCE_RAN_HIGH
                uncertain >= 2 && uncertain > misconceptions ->
                    ConfidenceCalibration.KNOWLEDGE_RAN_AHEAD
                else -> ConfidenceCalibration.WELL_CALIBRATED
            }
            return ConfidenceRunSummary(
                ratedAnswers = rated,
                knownAnswers = known,
                uncertainCorrect = uncertain,
                acknowledgedGaps = acknowledgedGaps,
                misconceptions = misconceptions,
                assistedAnswers = assisted,
                calibration = calibration,
            )
        }
    }
}

/** Compact durable evidence codes; lowercase means the answer used a hint. */
internal fun confidenceEvidenceCode(
    correct: Boolean,
    response: ConfidenceResponse,
): Char? {
    val rating = response.rating ?: return null
    val code = when {
        correct && rating == ConfidenceRating.CERTAIN -> 'K'
        correct && rating == ConfidenceRating.PRETTY_SURE -> 'R'
        correct -> 'L'
        rating == ConfidenceRating.CERTAIN -> 'M'
        rating == ConfidenceRating.PRETTY_SURE -> 'W'
        else -> 'G'
    }
    return if (response.assisted) code.lowercaseChar() else code
}

internal val CONFIDENCE_EVIDENCE_CODES: Set<Char> =
    "KRLMWGkrlmwg".toSet()

internal fun confidenceEvidenceMasteryPercent(evidence: String): Int {
    val valid = evidence.filter { it in CONFIDENCE_EVIDENCE_CODES }
    if (valid.isEmpty()) return 0
    val total = valid.fold(0) { sum, code ->
        sum + when (code) {
            'K' -> 100
            'R' -> 82
            'L' -> 42
            'M' -> 5
            'W' -> 18
            'G' -> 25
            'k' -> 65
            'r' -> 58
            'l' -> 36
            'm' -> 5
            'w' -> 16
            'g' -> 22
            else -> 0
        }
    }
    return (total / valid.length).coerceIn(0, 100)
}

internal fun confidenceEvidenceUncertainCorrect(evidence: String): Int =
    evidence.count { it == 'L' || it == 'l' || it == 'k' || it == 'r' }

internal fun confidenceEvidenceAcknowledgedGaps(evidence: String): Int =
    evidence.count { it == 'G' || it == 'g' || it == 'W' || it == 'w' }

internal fun confidenceEvidenceMisconceptions(evidence: String): Int =
    evidence.count { it == 'M' || it == 'm' }
