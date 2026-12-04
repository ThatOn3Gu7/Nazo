package quiz.thaton3app.nazo.data

/** The user-facing automatic update-check modes. */
enum class UpdateFrequency {
    EVERY_LAUNCH,
    WEEKLY,
    /** Kept as a stable persisted key; the UI calls this “Every 14 days”. */
    BI_WEEKLY,
    CUSTOM,
    NEVER,
}

enum class UpdateIntervalUnit(
    val persistedValue: String,
    val minutesMultiplier: Long,
) {
    MINUTES("minutes", 1L),
    HOURS("hours", 60L),
    DAYS("days", 24L * 60L),
    WEEKS("weeks", 7L * 24L * 60L),
    ;

    companion object {
        fun fromPersisted(value: String?): UpdateIntervalUnit =
            entries.firstOrNull { it.persistedValue == value } ?: DAYS
    }
}

/** A validated custom cadence for WorkManager's inexact periodic scheduling. */
data class CustomUpdateInterval(
    val value: Int,
    val unit: UpdateIntervalUnit,
) {
    init {
        require(validationError(value, unit) == null) {
            validationError(value, unit) ?: "Invalid custom update interval"
        }
    }

    val minutes: Long = value.toLong() * unit.minutesMultiplier

    companion object {
        /** WorkManager does not permit periodic work below fifteen minutes. */
        const val MIN_MINUTES = 15L
        const val MAX_MINUTES = 90L * 24L * 60L
        val Default = CustomUpdateInterval(3, UpdateIntervalUnit.DAYS)

        fun validationError(value: Int?, unit: UpdateIntervalUnit): String? {
            if (value == null) return "Enter a whole number"
            val minimum = ((MIN_MINUTES + unit.minutesMultiplier - 1) /
                unit.minutesMultiplier).toInt()
            val maximum = (MAX_MINUTES / unit.minutesMultiplier).toInt()
            return when {
                value < minimum -> "Use at least $minimum " +
                    if (minimum == 1) unit.singularLabel() else unit.pluralLabel()
                value > maximum -> "Use no more than $maximum ${unit.pluralLabel()}"
                else -> null
            }
        }

        fun fromStored(value: Int, unit: UpdateIntervalUnit): CustomUpdateInterval =
            if (validationError(value, unit) == null) {
                CustomUpdateInterval(value, unit)
            } else {
                Default
            }
    }
}

/** Complete scheduler input, including the value used when Custom is selected. */
data class UpdateSchedule(
    val frequency: UpdateFrequency,
    val customInterval: CustomUpdateInterval = CustomUpdateInterval.Default,
) {
    val repeatIntervalMinutes: Long?
        get() = when (frequency) {
            UpdateFrequency.WEEKLY -> 7L * 24L * 60L
            UpdateFrequency.BI_WEEKLY -> 14L * 24L * 60L
            UpdateFrequency.CUSTOM -> customInterval.minutes
            UpdateFrequency.EVERY_LAUNCH,
            UpdateFrequency.NEVER -> null
        }
}

fun UpdateIntervalUnit.singularLabel(): String = when (this) {
    UpdateIntervalUnit.MINUTES -> "minute"
    UpdateIntervalUnit.HOURS -> "hour"
    UpdateIntervalUnit.DAYS -> "day"
    UpdateIntervalUnit.WEEKS -> "week"
}

fun UpdateIntervalUnit.pluralLabel(): String = when (this) {
    UpdateIntervalUnit.MINUTES -> "minutes"
    UpdateIntervalUnit.HOURS -> "hours"
    UpdateIntervalUnit.DAYS -> "days"
    UpdateIntervalUnit.WEEKS -> "weeks"
}

fun CustomUpdateInterval.displayLabel(): String =
    "Every $value ${if (value == 1) unit.singularLabel() else unit.pluralLabel()}"
