package quiz.thaton3app.nazo.data

/** One locally persisted calendar-day bucket used by rolling weekly recaps. */
data class DailyLearningActivity(
    val epochDay: Long,
    val games: Int,
    val answered: Int,
    val correct: Int,
    val topicAnswered: Map<String, Int>,
    val topicCorrect: Map<String, Int>,
)

data class WeeklyTopicSummary(
    val topic: String,
    val answered: Int,
    val correct: Int,
    val accuracyPercent: Int,
    val previousAnswered: Int,
    val previousAccuracyPercent: Int?,
    val changePercent: Int?,
)

data class WeeklyLearningNextStep(
    val topic: String,
    val title: String,
    val reason: String,
)

data class WeeklyLearningRecap(
    val startEpochDay: Long,
    val endEpochDay: Long,
    val days: List<DailyLearningActivity>,
    val activeDays: Int,
    val games: Int,
    val answered: Int,
    val correct: Int,
    val accuracyPercent: Int,
    val previousGames: Int,
    val previousAnswered: Int,
    val previousAccuracyPercent: Int?,
    val accuracyChangePercent: Int?,
    val topics: List<WeeklyTopicSummary>,
    val strongestTopic: WeeklyTopicSummary?,
    val improvingTopic: WeeklyTopicSummary?,
    val focusTopic: WeeklyTopicSummary?,
    val nextStep: WeeklyLearningNextStep?,
)

internal const val LEARNING_ACTIVITY_RETENTION_DAYS = 28

/**
 * Adds one completed game to a day bucket and retains four rolling weeks.
 * Keeping aggregates rather than question text makes this small, private, and
 * safe to include in the existing statistics backup.
 */
internal fun recordLearningActivity(
    existing: List<DailyLearningActivity>,
    epochDay: Long,
    answered: Int,
    correct: Int,
    topicAnswered: Map<String, Int>,
    topicCorrect: Map<String, Int>,
): List<DailyLearningActivity> {
    require(answered >= 0 && correct in 0..answered)
    val current = existing.firstOrNull { it.epochDay == epochDay }
    val mergedTopicAnswered = current?.topicAnswered.orEmpty().toMutableMap()
    topicAnswered.forEach { (topic, count) ->
        if (count > 0) mergedTopicAnswered[topic] = mergedTopicAnswered.getOrDefault(topic, 0) + count
    }
    val mergedTopicCorrect = current?.topicCorrect.orEmpty().toMutableMap()
    topicCorrect.forEach { (topic, count) ->
        if (count > 0) mergedTopicCorrect[topic] = mergedTopicCorrect.getOrDefault(topic, 0) + count
    }
    val updated = DailyLearningActivity(
        epochDay = epochDay,
        games = (current?.games ?: 0) + 1,
        answered = (current?.answered ?: 0) + answered,
        correct = (current?.correct ?: 0) + correct,
        topicAnswered = mergedTopicAnswered,
        topicCorrect = mergedTopicCorrect,
    )
    val ordered = (existing.filterNot { it.epochDay == epochDay } + updated)
        .sortedBy(DailyLearningActivity::epochDay)
    val newestDay = ordered.lastOrNull()?.epochDay ?: epochDay
    val oldestRetainedDay = newestDay - (LEARNING_ACTIVITY_RETENTION_DAYS - 1)
    return ordered.filter { it.epochDay >= oldestRetainedDay }
        .takeLast(LEARNING_ACTIVITY_RETENTION_DAYS)
}

/** A rolling seven-day learning story compared with the seven days before it. */
fun QuizStats.weeklyLearningRecap(
    todayEpochDay: Long = QuizStats.localEpochDay(),
): WeeklyLearningRecap {
    val currentStart = todayEpochDay - 6
    val previousStart = todayEpochDay - 13
    val previousEnd = todayEpochDay - 7
    val storedByDay = learningDays.associateBy(DailyLearningActivity::epochDay)
    val currentDays = (currentStart..todayEpochDay).map { day ->
        storedByDay[day] ?: DailyLearningActivity(
            epochDay = day,
            games = 0,
            answered = 0,
            correct = 0,
            topicAnswered = emptyMap(),
            topicCorrect = emptyMap(),
        )
    }
    val previousDays = learningDays.filter { it.epochDay in previousStart..previousEnd }
    val games = currentDays.sumOf(DailyLearningActivity::games)
    val answered = currentDays.sumOf(DailyLearningActivity::answered)
    val correct = currentDays.sumOf(DailyLearningActivity::correct)
    val previousGames = previousDays.sumOf(DailyLearningActivity::games)
    val previousAnswered = previousDays.sumOf(DailyLearningActivity::answered)
    val previousCorrect = previousDays.sumOf(DailyLearningActivity::correct)
    val accuracy = percent(correct, answered)
    val previousAccuracy = previousAnswered.takeIf { it > 0 }?.let {
        percent(previousCorrect, previousAnswered)
    }

    fun topicTotals(days: List<DailyLearningActivity>): Pair<Map<String, Int>, Map<String, Int>> {
        val topicAnswered = linkedMapOf<String, Int>()
        val topicCorrect = linkedMapOf<String, Int>()
        days.forEach { day ->
            day.topicAnswered.forEach { (topic, count) ->
                topicAnswered[topic] = topicAnswered.getOrDefault(topic, 0) + count
            }
            day.topicCorrect.forEach { (topic, count) ->
                topicCorrect[topic] = topicCorrect.getOrDefault(topic, 0) + count
            }
        }
        return topicAnswered to topicCorrect
    }

    val (currentTopicAnswered, currentTopicCorrect) = topicTotals(currentDays)
    val (previousTopicAnswered, previousTopicCorrect) = topicTotals(previousDays)
    val topics = currentTopicAnswered.mapNotNull { (storedTopic, topicAnswers) ->
        if (topicAnswers <= 0) return@mapNotNull null
        val displayTopic = if (storedTopic.equals("Unknown", ignoreCase = true)) {
            "Mixed topics"
        } else {
            storedTopic
        }
        val topicCorrect = currentTopicCorrect[storedTopic].orZero().coerceIn(0, topicAnswers)
        val previousTopicAnswers = previousTopicAnswered[storedTopic].orZero()
        val previousTopicAccuracy = previousTopicAnswers.takeIf { it > 0 }?.let {
            percent(previousTopicCorrect[storedTopic].orZero(), previousTopicAnswers)
        }
        val topicAccuracy = percent(topicCorrect, topicAnswers)
        WeeklyTopicSummary(
            topic = displayTopic,
            answered = topicAnswers,
            correct = topicCorrect,
            accuracyPercent = topicAccuracy,
            previousAnswered = previousTopicAnswers,
            previousAccuracyPercent = previousTopicAccuracy,
            changePercent = previousTopicAccuracy?.let { topicAccuracy - it },
        )
    }.sortedWith(
        compareByDescending<WeeklyTopicSummary> { it.answered }
            .thenByDescending { it.accuracyPercent }
            .thenBy { it.topic.lowercase() },
    )

    val namedTopics = topics.filterNot { it.topic.equals("Mixed topics", ignoreCase = true) }
    val strongest = (namedTopics.ifEmpty { topics }).maxWithOrNull(
        compareBy<WeeklyTopicSummary> { it.accuracyPercent }
            .thenBy { it.answered },
    )
    val improving = namedTopics.asSequence()
        .filter { it.answered >= 2 && it.previousAnswered >= 2 && (it.changePercent ?: 0) > 0 }
        .sortedWith(
            compareByDescending<WeeklyTopicSummary> { it.changePercent ?: Int.MIN_VALUE }
                .thenByDescending { it.answered },
        )
        .firstOrNull()
    val currentFocus = namedTopics.asSequence()
        .filter { it.answered >= 2 && it.accuracyPercent < 65 }
        .sortedWith(
            compareBy<WeeklyTopicSummary> { it.accuracyPercent }
                .thenByDescending { it.answered },
        )
        .firstOrNull()
    val mastery = topicMastery()
    val masteryFocus = mastery.firstOrNull {
        it.status == TopicMasteryStatus.NeedsPractice &&
            !it.topic.equals("Mixed topics", ignoreCase = true)
    }
    val fallbackImproving = mastery.firstOrNull {
        it.status == TopicMasteryStatus.Improving &&
            !it.topic.equals("Mixed topics", ignoreCase = true)
    }
    val focus = currentFocus ?: masteryFocus?.let { signal ->
        WeeklyTopicSummary(
            topic = signal.topic,
            answered = currentTopicAnswered.entries.firstOrNull {
                displayTopic(it.key).equals(signal.topic, ignoreCase = true)
            }?.value ?: 0,
            correct = 0,
            accuracyPercent = signal.recentAccuracyPercent,
            previousAnswered = 0,
            previousAccuracyPercent = null,
            changePercent = null,
        )
    }
    val improvingSignal = improving ?: fallbackImproving?.let { signal ->
        topics.firstOrNull { it.topic.equals(signal.topic, ignoreCase = true) }
    }
    val nextStep = when {
        focus != null -> WeeklyLearningNextStep(
            topic = focus.topic,
            title = "Strengthen ${focus.topic}",
            reason = if (focus.answered > 0) {
                "${focus.accuracyPercent}% across ${focus.answered} recent " +
                    if (focus.answered == 1) "answer" else "answers"
            } else {
                "Your mastery map marks this topic as ready for another pass"
            },
        )
        improvingSignal != null -> WeeklyLearningNextStep(
            topic = improvingSignal.topic,
            title = "Keep ${improvingSignal.topic} moving",
            reason = improvingSignal.changePercent?.let { change ->
                "Up ${change.coerceAtLeast(0)} points from the previous seven days"
            } ?: "Your recent answers show useful upward momentum",
        )
        strongest != null -> WeeklyLearningNextStep(
            topic = strongest.topic,
            title = "Challenge ${strongest.topic}",
            reason = "Your strongest topic this week is ready for Adaptive questions",
        )
        else -> topicMasteryMap(mastery).recommendedTopic?.let { signal ->
            WeeklyLearningNextStep(
                topic = signal.topic,
                title = "Return to ${signal.topic}",
                reason = "A short Adaptive run is a useful next step",
            )
        }
    }

    return WeeklyLearningRecap(
        startEpochDay = currentStart,
        endEpochDay = todayEpochDay,
        days = currentDays,
        activeDays = currentDays.count { it.games > 0 },
        games = games,
        answered = answered,
        correct = correct,
        accuracyPercent = accuracy,
        previousGames = previousGames,
        previousAnswered = previousAnswered,
        previousAccuracyPercent = previousAccuracy,
        accuracyChangePercent = previousAccuracy?.takeIf { answered > 0 }?.let { accuracy - it },
        topics = topics,
        strongestTopic = strongest,
        improvingTopic = improvingSignal,
        focusTopic = focus,
        nextStep = nextStep,
    )
}

private fun displayTopic(storedTopic: String): String =
    if (storedTopic.equals("Unknown", ignoreCase = true)) "Mixed topics" else storedTopic

private fun percent(part: Int, whole: Int): Int =
    if (whole <= 0) 0 else (part.toLong() * 100L / whole.toLong()).toInt().coerceIn(0, 100)

private fun Int?.orZero(): Int = this ?: 0
