package quiz.thaton3app.nazo.data.settings

import android.content.Context
import android.content.SharedPreferences

/** Durable presentation state that remains local and portable with normal backups. */
class GentleReturnPreferences internal constructor(
    private val prefs: SharedPreferences,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    var acknowledgedActivityEpochDay: Long?
        get() {
            if (!prefs.contains(KEY_ACKNOWLEDGED_ACTIVITY_DAY)) return null
            return try {
                prefs.getLong(KEY_ACKNOWLEDGED_ACTIVITY_DAY, 0L)
            } catch (_: ClassCastException) {
                prefs.edit().remove(KEY_ACKNOWLEDGED_ACTIVITY_DAY).apply()
                null
            }
        }
        set(value) {
            val editor = prefs.edit()
            if (value == null) editor.remove(KEY_ACKNOWLEDGED_ACTIVITY_DAY)
            else editor.putLong(KEY_ACKNOWLEDGED_ACTIVITY_DAY, value)
            editor.apply()
        }

    internal companion object {
        const val PREFS_NAME = "nazo_gentle_return"
        const val KEY_ACKNOWLEDGED_ACTIVITY_DAY = "acknowledged_activity_epoch_day"
    }
}
