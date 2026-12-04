package quiz.thaton3app.nazo.data

import android.content.Context
import android.content.SharedPreferences

class UpdatePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("nazo_update_prefs", Context.MODE_PRIVATE)

    var updateFrequency: UpdateFrequency
        get() = try {
            UpdateFrequency.valueOf(
                prefs.getString(KEY_FREQUENCY, UpdateFrequency.WEEKLY.name)
                    ?: UpdateFrequency.WEEKLY.name
            )
        } catch (_: Exception) {
            UpdateFrequency.WEEKLY
        }
        set(value) = prefs.edit().putString(KEY_FREQUENCY, value.name).apply()

    var customUpdateInterval: CustomUpdateInterval
        get() {
            val value = prefs.getInt(KEY_CUSTOM_INTERVAL_VALUE, CustomUpdateInterval.Default.value)
            val unit = UpdateIntervalUnit.fromPersisted(
                prefs.getString(
                    KEY_CUSTOM_INTERVAL_UNIT,
                    CustomUpdateInterval.Default.unit.persistedValue,
                )
            )
            return CustomUpdateInterval.fromStored(value, unit)
        }
        set(value) {
            prefs.edit()
                .putInt(KEY_CUSTOM_INTERVAL_VALUE, value.value)
                .putString(KEY_CUSTOM_INTERVAL_UNIT, value.unit.persistedValue)
                .apply()
        }

    var updateSchedule: UpdateSchedule
        get() = UpdateSchedule(updateFrequency, customUpdateInterval)
        set(value) {
            prefs.edit()
                .putString(KEY_FREQUENCY, value.frequency.name)
                .putInt(KEY_CUSTOM_INTERVAL_VALUE, value.customInterval.value)
                .putString(KEY_CUSTOM_INTERVAL_UNIT, value.customInterval.unit.persistedValue)
                .apply()
        }

    var includePrereleases: Boolean
        get() = prefs.getBoolean("include_prereleases", false)
        set(value) = prefs.edit().putBoolean("include_prereleases", value).apply()

    val lastNotifiedVersion: String?
        get() = prefs.getString("last_notified_version", null)

    fun setLastNotifiedVersion(version: String) {
        prefs.edit().putString("last_notified_version", version).apply()
    }

    private companion object {
        const val KEY_FREQUENCY = "update_frequency"
        const val KEY_CUSTOM_INTERVAL_VALUE = "custom_update_interval_value"
        const val KEY_CUSTOM_INTERVAL_UNIT = "custom_update_interval_unit"
    }
}
