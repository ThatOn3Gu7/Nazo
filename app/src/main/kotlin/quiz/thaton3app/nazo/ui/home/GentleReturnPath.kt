package quiz.thaton3app.nazo.ui.home

import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.TopicMastery
import quiz.thaton3app.nazo.data.topicMastery
import quiz.thaton3app.nazo.data.weeklyLearningRecap

internal const val GENTLE_RETURN_MIN_DAYS_AWAY = 7

data class GentleReturnPath(
    val lastActivityEpochDay: Long,
    val daysAway: Int,
    val recapTitle: String,
    val recapDetail: String,
    val nextStep: PersonalizedHomeFocus,
)

/**
 * Builds one welcome-back moment from existing local progress. Acknowledging
 * the activity day prevents repetition until the player completes another game
 * and later returns from a new absence.
 */
fun gentleReturnPath(
    stats: QuizStats,
    nextStep: PersonalizedHomeFocus,
    acknowledgedActivityEpochDay: Long?,
    todayEpochDay: Long = QuizStats.localEpochDay(),
): GentleReturnPath? {
    val lastActivity = stats.lastQuizEpochDay ?: return null
    if (stats.totalQuizzes <= 0 || acknowledgedActivityEpochDay == lastActivity) return null
    val daysAway = todayEpochDay - lastActivity
    if (daysAway < GENTLE_RETURN_MIN_DAYS_AWAY || daysAway > Int.MAX_VALUE) return null

    val mastery = stats.topicMastery()
    val namedMastery = mastery.filterNot {
        it.topic.equals("Mixed topics", ignoreCase = true)
    }
    val familiarTopic = stats.recentTopics.firstNotNullOfOrNull { recent ->
        namedMastery.firstOrNull { it.topic.equals(recent, ignoreCase = true) }
    } ?: namedMastery.maxWithOrNull(
        compareBy<TopicMastery>(
            { it.answered },
            { it.confidencePercent },
            { it.topic.lowercase() },
        ),
    )
    val lastActiveWeek = stats.weeklyLearningRecap(todayEpochDay = lastActivity)
    val activeWeekLead = lastActiveWeek.games.takeIf { it > 0 }?.let { games ->
        "Your latest active week held $games ${if (games == 1) "game" else "games"} and ${lastActiveWeek.answered} answers. "
    }.orEmpty()
    val recapTitle: String
    val recapDetail: String
    if (familiarTopic != null) {
        recapTitle = "${familiarTopic.topic} is still familiar"
        recapDetail = activeWeekLead +
            "You left it at ${familiarTopic.confidencePercent}% confidence. Nothing was taken away while you were gone."
    } else {
        recapTitle = "Your progress is right where you left it"
        recapDetail = if (activeWeekLead.isNotEmpty()) {
            activeWeekLead + "There is nothing to catch up on."
        } else {
            "${stats.totalQuizzes} ${if (stats.totalQuizzes == 1) "game" else "games"} completed so far, with nothing to catch up on."
        }
    }
    return GentleReturnPath(
        lastActivityEpochDay = lastActivity,
        daysAway = daysAway.toInt(),
        recapTitle = recapTitle,
        recapDetail = recapDetail,
        nextStep = nextStep,
    )
}
