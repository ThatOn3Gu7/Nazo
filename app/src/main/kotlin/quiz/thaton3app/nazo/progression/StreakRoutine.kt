package quiz.thaton3app.nazo.progression

import quiz.thaton3app.nazo.data.QuizStats
import java.lang.Math.floorMod

enum class StreakRoutine(
    val id: String,
    val title: String,
    val description: String,
    val targetDays: Int,
) {
    Daily(
        id = "daily",
        title = "Daily",
        description = "Play on any day you want to keep a classic day streak moving.",
        targetDays = 7,
    ),
    ThreePerWeek(
        id = "three_per_week",
        title = "3 days a week",
        description = "Choose any three active days from Monday through Sunday.",
        targetDays = 3,
    ),
    Weekends(
        id = "weekends",
        title = "Weekends",
        description = "One session on Saturday and one on Sunday, with quiet weekdays.",
        targetDays = 2,
    ),
    ;

    companion object {
        fun fromId(id: String?): StreakRoutine = entries.firstOrNull { it.id == id } ?: Daily
    }
}

data class StreakRoutineProgress(
    val routine: StreakRoutine,
    val completedDays: Int,
    val targetDays: Int,
    val playedToday: Boolean,
    val isEligibleToday: Boolean,
    val remainingOpportunityDays: Int,
) {
    val complete: Boolean get() = completedDays >= targetDays
    val remainingDays: Int get() = (targetDays - completedDays).coerceAtLeast(0)

    val compactLabel: String
        get() = when (routine) {
            StreakRoutine.Daily -> if (playedToday) "Daily goal done" else "Daily goal"
            StreakRoutine.ThreePerWeek -> "${completedDays}/${targetDays} this week"
            StreakRoutine.Weekends -> "${completedDays}/${targetDays} this weekend"
        }
}

/** Calendar-week routine progress derived from existing private daily aggregates. */
fun QuizStats.streakRoutineProgress(
    routine: StreakRoutine,
    todayEpochDay: Long = QuizStats.localEpochDay(),
): StreakRoutineProgress {
    val todayIndex = floorMod(todayEpochDay + 3L, 7L).toInt() // Monday = 0
    val weekStart = todayEpochDay - todayIndex
    val activeDays = learningDays.asSequence()
        .filter { it.games > 0 && it.epochDay in weekStart..(weekStart + 6L) }
        .map { it.epochDay }
        .toSet()
    val playedToday = todayEpochDay in activeDays || lastQuizEpochDay == todayEpochDay
    val completed = when (routine) {
        StreakRoutine.Daily -> activeDays.size
        StreakRoutine.ThreePerWeek -> activeDays.size
        StreakRoutine.Weekends -> activeDays.count { day ->
            floorMod(day + 3L, 7L).toInt() in 5..6
        }
    }.coerceAtMost(routine.targetDays)
    return StreakRoutineProgress(
        routine = routine,
        completedDays = completed,
        targetDays = routine.targetDays,
        playedToday = playedToday,
        isEligibleToday = routine != StreakRoutine.Weekends || todayIndex in 5..6,
        remainingOpportunityDays = when (routine) {
            StreakRoutine.Daily -> 1
            StreakRoutine.ThreePerWeek -> 7 - todayIndex
            StreakRoutine.Weekends -> when {
                todayIndex <= 5 -> 2
                else -> 1
            }
        },
    )
}
