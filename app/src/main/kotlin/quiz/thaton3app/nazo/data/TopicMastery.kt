package quiz.thaton3app.nazo.data

import kotlin.math.roundToInt

/** A confidence-oriented view of one anime/topic, derived from persisted quiz stats. */
data class TopicMastery(
    val topic: String,
    val answered: Int,
    val correct: Int,
    val accuracyPercent: Int,
    val recentAccuracyPercent: Int,
    val confidencePercent: Int,
    val trendDeltaPercent: Int,
    val status: TopicMasteryStatus,
    val uncertainCorrect: Int = 0,
    val acknowledgedGaps: Int = 0,
    val misconceptions: Int = 0,
)

enum class TopicMasteryStatus {
    Strong,
    Improving,
    NeedsPractice,
    Building,
}

/** Stable, UI-independent summary used by the full Topic Mastery Map. */
data class TopicMasteryMap(
    val topics: List<TopicMastery>,
    val averageConfidencePercent: Int,
    val strongCount: Int,
    val improvingCount: Int,
    val needsPracticeCount: Int,
    val buildingCount: Int,
    val recommendedTopic: TopicMastery?,
)

/**
 * Builds an action-first map: urgent misconceptions and weaker topics lead,
 * followed by improving/building subjects and finally strong topics. Mixed
 * play remains visible but never displaces a named subject as the next step.
 */
fun topicMasteryMap(mastery: List<TopicMastery>): TopicMasteryMap {
    val priority = mapOf(
        TopicMasteryStatus.NeedsPractice to 0,
        TopicMasteryStatus.Improving to 1,
        TopicMasteryStatus.Building to 2,
        TopicMasteryStatus.Strong to 3,
    )
    val ordered = mastery.sortedWith(
        compareBy<TopicMastery> { priority.getValue(it.status) }
            .thenByDescending { it.misconceptions }
            .thenBy { it.confidencePercent }
            .thenByDescending { it.answered }
            .thenBy { it.topic.lowercase() },
    )
    val namedTopics = ordered.filterNot { it.topic.equals("Mixed topics", ignoreCase = true) }
    val recommended = (namedTopics.ifEmpty { ordered }).firstOrNull()
    val weightedAnswered = mastery.sumOf { it.answered }.coerceAtLeast(0)
    val averageConfidence = if (weightedAnswered == 0) {
        0
    } else {
        (
            mastery.sumOf { it.confidencePercent.toLong() * it.answered.toLong() } /
                weightedAnswered.toLong()
        ).toInt().coerceIn(0, 100)
    }
    return TopicMasteryMap(
        topics = ordered,
        averageConfidencePercent = averageConfidence,
        strongCount = mastery.count { it.status == TopicMasteryStatus.Strong },
        improvingCount = mastery.count { it.status == TopicMasteryStatus.Improving },
        needsPracticeCount = mastery.count { it.status == TopicMasteryStatus.NeedsPractice },
        buildingCount = mastery.count { it.status == TopicMasteryStatus.Building },
        recommendedTopic = recommended,
    )
}

/**
 * Turns the aggregate counters and bounded recent outcome windows into a stable
 * mastery signal. Accuracy supplies quality; repeated exposure supplies
 * confidence; the recent-vs-previous window supplies direction.
 */
fun QuizStats.topicMastery(): List<TopicMastery> = animeAnswered.mapNotNull { (storedTopic, answered) ->
    if (answered <= 0) return@mapNotNull null
    val correct = animeCorrect[storedTopic].orZero().coerceIn(0, answered)
    val accuracy = percent(correct, answered)
    val history = animeRecentOutcomes[storedTopic].orEmpty()
        .filter { it == '0' || it == '1' }
        .takeLast(QuizStats.RECENT_TOPIC_OUTCOME_LIMIT)
    val recentWindow = history.takeLast(4)
    val recentAccuracy = if (recentWindow.isEmpty()) accuracy else outcomePercent(recentWindow)
    val comparisonSize = minOf(4, history.length / 2)
    val previousWindow = if (comparisonSize == 0) "" else {
        history.dropLast(comparisonSize).takeLast(comparisonSize)
    }
    val trendDelta = if (previousWindow.isEmpty()) 0 else {
        outcomePercent(history.takeLast(comparisonSize)) - outcomePercent(previousWindow)
    }

    val evidence = answered.coerceAtMost(8) / 8f
    val blendedAccuracy = if (history.isEmpty()) {
        accuracy.toFloat()
    } else {
        accuracy * 0.55f + recentAccuracy * 0.45f
    }
    val baseConfidence = (
        blendedAccuracy * (0.55f + evidence * 0.45f)
    ).roundToInt().coerceIn(0, 100)
    val selfAssessmentEvidence = animeConfidenceEvidence[storedTopic].orEmpty()
        .filter { it in CONFIDENCE_EVIDENCE_CODES }
        .takeLast(QuizStats.RECENT_CONFIDENCE_EVIDENCE_LIMIT)
    val selfAssessmentMastery = confidenceEvidenceMasteryPercent(selfAssessmentEvidence)
    val uncertainCorrect = confidenceEvidenceUncertainCorrect(selfAssessmentEvidence)
    val acknowledgedGaps = confidenceEvidenceAcknowledgedGaps(selfAssessmentEvidence)
    val misconceptions = confidenceEvidenceMisconceptions(selfAssessmentEvidence)
    val confidence = if (selfAssessmentEvidence.isEmpty()) {
        baseConfidence
    } else {
        val assessmentWeight =
            (selfAssessmentEvidence.length / QuizStats.RECENT_CONFIDENCE_EVIDENCE_LIMIT.toFloat()) * 0.45f
        (
            baseConfidence * (1f - assessmentWeight) +
                selfAssessmentMastery * assessmentWeight
        ).roundToInt().coerceIn(0, 100)
    }

    val status = when {
        misconceptions > 0 ||
            (selfAssessmentEvidence.length >= 2 && selfAssessmentMastery < 40) ->
            TopicMasteryStatus.NeedsPractice
        comparisonSize >= 2 && trendDelta >= 20 && recentAccuracy >= 60 ->
            TopicMasteryStatus.Improving
        answered >= 5 && accuracy >= 75 && recentAccuracy >= 70 && confidence >= 65 &&
            (selfAssessmentEvidence.isEmpty() || selfAssessmentMastery >= 70) ->
            TopicMasteryStatus.Strong
        answered >= 3 && (accuracy < 55 || recentAccuracy < 60) ->
            TopicMasteryStatus.NeedsPractice
        else -> TopicMasteryStatus.Building
    }

    TopicMastery(
        topic = if (storedTopic == "Unknown") "Mixed topics" else storedTopic,
        answered = answered,
        correct = correct,
        accuracyPercent = accuracy,
        recentAccuracyPercent = recentAccuracy,
        confidencePercent = confidence,
        trendDeltaPercent = trendDelta,
        status = status,
        uncertainCorrect = uncertainCorrect,
        acknowledgedGaps = acknowledgedGaps,
        misconceptions = misconceptions,
    )
}.sortedWith(
    compareByDescending<TopicMastery> { it.confidencePercent }
        .thenByDescending { it.answered }
        .thenBy { it.topic.lowercase() }
)

/** Keeps the card compact while ensuring every available signal is represented. */
fun topicMasteryHighlights(
    mastery: List<TopicMastery>,
    limit: Int = 6,
): List<TopicMastery> {
    if (limit <= 0 || mastery.isEmpty()) return emptyList()
    val featured = mutableListOf<TopicMastery>()
    listOf(
        TopicMasteryStatus.Strong,
        TopicMasteryStatus.Improving,
        TopicMasteryStatus.NeedsPractice,
        TopicMasteryStatus.Building,
    ).forEach { status ->
        mastery.firstOrNull { it.status == status }?.let(featured::add)
    }
    mastery.asSequence()
        .filterNot { candidate -> featured.any { it.topic == candidate.topic } }
        .forEach { featured.add(it) }
    return featured.take(limit)
}

private fun Int?.orZero(): Int = this ?: 0

private fun percent(part: Int, whole: Int): Int =
    if (whole <= 0) 0 else (
        part.toLong() * 100L / whole.toLong()
    ).toInt().coerceIn(0, 100)

private fun outcomePercent(outcomes: String): Int =
    percent(outcomes.count { it == '1' }, outcomes.length)
