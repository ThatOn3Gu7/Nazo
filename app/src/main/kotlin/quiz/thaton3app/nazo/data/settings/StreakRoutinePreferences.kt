package quiz.thaton3app.nazo.data.settings

import android.content.Context
import quiz.thaton3app.nazo.progression.StreakRoutine

class StreakRoutinePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var routine: StreakRoutine
        get() = StreakRoutine.fromId(prefs.getString(KEY_ROUTINE, null))
        set(value) = prefs.edit().putString(KEY_ROUTINE, value.id).apply()

    companion object {
        const val PREFS_NAME = "nazo_streak_routine"
        const val KEY_ROUTINE = "routine"
    }
}
