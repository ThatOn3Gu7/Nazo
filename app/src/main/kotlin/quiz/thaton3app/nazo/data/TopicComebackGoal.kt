package quiz.thaton3app.nazo.data

/** A short, optional refresher for a once-familiar topic that has gone quiet. */
data class TopicComebackGoal(
    val topic: String,
    val daysSincePractice: Int,
    val previousConfidencePercent: Int,
    val estimatedConfidencePercent: Int,
    val questionCount: Int = 5,
)

private const val COMEBACK_START_DAYS = 7
private const val COMEBACK_MIN_ANSWERS = 5
private const val COMEBACK_MIN_CONFIDENCE = 50
private const val COMEBACK_MAX_DECAY_PERCENT = 30

/**
 * Derives one gentle comeback goal from the private dated aggregates already
 * kept for Weekly Recap. Confidence is never rewritten or punished: the decay
 * is only an explanation for why a five-question refresher may be useful.
 * Profiles without dated topic history simply receive no comeback suggestion.
 */
fun QuizStats.topicComebackGoal(
    todayEpochDay: Long = QuizStats.localEpochDay(),
): TopicComebackGoal? {
    if (learningDays.isEmpty()) return null
    val mastery = topicMastery()
    return mastery.asSequence()
        .filter { topic ->
            !topic.topic.equals("Mixed topics", ignoreCase = true) &&
                topic.answered >= COMEBACK_MIN_ANSWERS &&
                topic.confidencePercent >= COMEBACK_MIN_CONFIDENCE &&
                topic.status != TopicMasteryStatus.NeedsPractice
        }
        .mapNotNull { topic ->
            val lastPlayed = learningDays.asSequence()
                .filter { day ->
                    day.epochDay <= todayEpochDay &&
                        day.topicAnswered.keys.any { stored ->
                            stored.equals(topic.topic, ignoreCase = true)
                        }
                }
                .maxOfOrNull(DailyLearningActivity::epochDay)
                ?: return@mapNotNull null
            val daysAway = todayEpochDay - lastPlayed
            if (daysAway < COMEBACK_START_DAYS || daysAway > Int.MAX_VALUE) {
                return@mapNotNull null
            }
            val safeDaysAway = daysAway.toInt()
            val decay = ((safeDaysAway - (COMEBACK_START_DAYS - 1)) * 2)
                .coerceIn(1, COMEBACK_MAX_DECAY_PERCENT)
            TopicComebackGoal(
                topic = topic.topic,
                daysSincePractice = safeDaysAway,
                previousConfidencePercent = topic.confidencePercent,
                estimatedConfidencePercent = (topic.confidencePercent - decay).coerceAtLeast(0),
            )
        }
        .sortedWith(
            compareByDescending<TopicComebackGoal> {
                it.previousConfidencePercent - it.estimatedConfidencePercent
            }
                .thenByDescending { it.previousConfidencePercent }
                .thenByDescending { it.daysSincePractice }
                .thenBy { it.topic.lowercase() },
        )
        .firstOrNull()
}
