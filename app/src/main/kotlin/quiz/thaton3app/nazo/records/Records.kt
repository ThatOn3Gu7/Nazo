package quiz.thaton3app.nazo.records

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary

enum class PersonalBestKind {
    Accuracy,
    Speed,
    Survival,
    Blitz,
    Streak,
}

data class PersonalBestEvent(
    val kind: PersonalBestKind,
    val title: String,
    val detail: String,
    val valueLabel: String,
    val achievedAtEpochMillis: Long,
)

internal object PersonalBestTimelineJson {
    private const val MAX_EVENTS = 40

    fun decode(raw: String?): List<PersonalBestEvent> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until minOf(array.length(), MAX_EVENTS)) {
                    val item = array.optJSONObject(index) ?: continue
                    val kind = runCatching {
                        PersonalBestKind.valueOf(item.optString("kind"))
                    }.getOrNull() ?: continue
                    val title = item.optString("title").trim()
                    val detail = item.optString("detail").trim()
                    val value = item.optString("value").trim()
                    val achievedAt = item.optLong("achievedAt", -1L)
                    if (
                        title.isBlank() || value.isBlank() || achievedAt < 0L ||
                        title.length > 80 || detail.length > 120 || value.length > 40
                    ) {
                        continue
                    }
                    add(PersonalBestEvent(kind, title, detail, value, achievedAt))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encode(events: List<PersonalBestEvent>): String = JSONArray().apply {
        events.take(MAX_EVENTS).forEach { event ->
            put(
                JSONObject()
                    .put("kind", event.kind.name)
                    .put("title", event.title)
                    .put("detail", event.detail)
                    .put("value", event.valueLabel)
                    .put("achievedAt", event.achievedAtEpochMillis)
            )
        }
    }.toString()

    fun prepend(
        existing: List<PersonalBestEvent>,
        events: List<PersonalBestEvent>,
    ): List<PersonalBestEvent> = (events + existing).take(MAX_EVENTS)
}

/**
 * Personal bests (Phase 4). Its own tiny store ("nazo_records") so nothing in
 * QuizStats' JSON schema changes. Records are per difficulty:
 *  - Quiz: best accuracy percent (comparable across question counts).
 *  - Confidence, Category Climb, and Reverse Quiz: separate accuracy namespaces.
 *  - Guessing: best total points per difficulty + round count (points scale
 *    with rounds, so cross-round-count comparisons would be unfair).
 * A run only counts as a NEW record when it strictly beats the stored best
 * and is above zero (no "New Record!" for a 0% first game). A bounded timeline
 * in this same backed-up store preserves notable accuracy, fair-setup speed,
 * Survival, Blitz, and best-streak milestones without storing question text.
 */
class RecordsStore internal constructor(
    private val prefs: SharedPreferences,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences("nazo_records", Context.MODE_PRIVATE),
    )

    fun personalBestTimeline(): List<PersonalBestEvent> =
        PersonalBestTimelineJson.decode(prefs.getString(KEY_TIMELINE, null))

    private fun event(
        kind: PersonalBestKind,
        title: String,
        detail: String,
        valueLabel: String,
    ) = PersonalBestEvent(kind, title, detail, valueLabel, nowMillis().coerceAtLeast(0L))

    private fun SharedPreferences.Editor.withTimeline(
        events: List<PersonalBestEvent>,
    ): SharedPreferences.Editor {
        if (events.isEmpty()) return this
        val updated = PersonalBestTimelineJson.prepend(personalBestTimeline(), events)
        return putString(KEY_TIMELINE, PersonalBestTimelineJson.encode(updated))
    }

    private fun paceLabel(elapsedMillis: Long, questionCount: Int): String {
        val averageTenths = (elapsedMillis / questionCount.coerceAtLeast(1) / 100L).coerceAtLeast(1L)
        return "${averageTenths / 10}.${averageTenths % 10}s avg"
    }

    private fun recordKeyPart(value: String): String = value.lowercase()
        .map { if (it.isLetterOrDigit()) it else '_' }
        .joinToString("")
        .trim('_')
        .ifBlank { "default" }

    fun quizBestPercent(difficulty: String): Int =
        prefs.getInt("quiz_best_$difficulty", -1)

    /** Persists the run if it beats the stored best; true = show the badge. */
    fun submitQuiz(difficulty: String, correct: Int, total: Int): Boolean {
        if (total <= 0) return false
        val safeCorrect = correct.coerceIn(0, total)
        val pct = safeCorrect * 100 / total
        val prev = quizBestPercent(difficulty)
        val isNotable = pct > prev && pct > 0
        if (pct > prev) {
            prefs.edit()
                .putInt("quiz_best_$difficulty", pct)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Accuracy,
                            "Quiz accuracy record",
                            "$difficulty · $safeCorrect / $total correct",
                            "$pct%",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    // --- Category Climb: best finite-run accuracy, separate from ordinary Quiz. ---

    fun categoryClimbBestPercent(): Int = prefs.getInt("category_climb_best", -1)

    fun submitCategoryClimb(correct: Int, total: Int): Boolean {
        if (total <= 0) return false
        val safeCorrect = correct.coerceIn(0, total)
        val pct = safeCorrect * 100 / total
        val prev = categoryClimbBestPercent()
        val isNotable = pct > prev && pct > 0
        if (pct > prev) {
            prefs.edit()
                .putInt("category_climb_best", pct)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Accuracy,
                            "Category Climb accuracy record",
                            "$safeCorrect / $total correct",
                            "$pct%",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    // --- Reverse Quiz: best finite-run accuracy, separate from ordinary Quiz. ---

    fun reverseQuizBestPercent(difficulty: String): Int =
        prefs.getInt("reverse_quiz_best_$difficulty", -1)

    fun submitReverseQuiz(difficulty: String, correct: Int, total: Int): Boolean {
        if (total <= 0) return false
        val safeCorrect = correct.coerceIn(0, total)
        val pct = safeCorrect * 100 / total
        val prev = reverseQuizBestPercent(difficulty)
        val isNotable = pct > prev && pct > 0
        if (pct > prev) {
            prefs.edit()
                .putInt("reverse_quiz_best_$difficulty", pct)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Accuracy,
                            "Reverse Quiz accuracy record",
                            "$difficulty · $safeCorrect / $total correct",
                            "$pct%",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    // --- Confidence mode: best finite-run accuracy, separate from ordinary Quiz. ---

    fun confidenceBestPercent(difficulty: String): Int =
        prefs.getInt("confidence_best_$difficulty", -1)

    /** Keeps Confidence records distinct so self-assessment never rewrites Quiz bests. */
    fun submitConfidence(difficulty: String, correct: Int, total: Int): Boolean {
        if (total <= 0) return false
        val safeCorrect = correct.coerceIn(0, total)
        val pct = safeCorrect * 100 / total
        val prev = confidenceBestPercent(difficulty)
        val isNotable = pct > prev && pct > 0
        if (pct > prev) {
            prefs.edit()
                .putInt("confidence_best_$difficulty", pct)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Accuracy,
                            "Confidence accuracy record",
                            "$difficulty · $safeCorrect / $total correct",
                            "$pct%",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    fun guessBestPoints(difficulty: String, rounds: Int): Int =
        prefs.getInt("guess_best_${difficulty}_$rounds", -1)

    /** Persists the run if it beats the stored best; true = show the badge. */
    fun submitGuess(difficulty: String, rounds: Int, points: Int): Boolean {
        val prev = guessBestPoints(difficulty, rounds)
        if (points > prev) prefs.edit().putInt("guess_best_${difficulty}_$rounds", points).apply()
        return points > prev && points > 0
    }

    // --- Survival mode: longest run (total correct answers before 3 misses) ---

    fun survivalBest(): Int = prefs.getInt("survival_best", -1)

    /** Persists the run if it beats the stored best; true = show the badge. */
    fun submitSurvival(correct: Int): Boolean {
        val safeCorrect = correct.coerceAtLeast(0)
        val prev = survivalBest()
        val isNotable = safeCorrect > prev && safeCorrect > 0
        if (safeCorrect > prev) {
            prefs.edit()
                .putInt("survival_best", safeCorrect)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Survival,
                            "Survival record",
                            "Longest three-life run",
                            "$safeCorrect correct",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    // --- Sudden Death: longest correct streak before the first miss ---

    fun suddenDeathBest(): Int = prefs.getInt("sudden_death_best", -1)

    /** Persists even a zero-streak first attempt so its completion achievement is durable. */
    fun submitSuddenDeath(correctStreak: Int): Boolean {
        val safeStreak = correctStreak.coerceAtLeast(0)
        val prev = suddenDeathBest()
        val isNotable = safeStreak > prev && safeStreak > 0
        if (safeStreak > prev) {
            prefs.edit()
                .putInt("sudden_death_best", safeStreak)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Survival,
                            "Sudden Death record",
                            "Longest one-life streak",
                            "$safeStreak correct",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    // --- Blitz mode: most correct answers inside the 60-second window ---

    fun blitzBest(): Int = prefs.getInt("blitz_best", -1)

    /** Persists the run if it beats the stored best; true = show the badge. */
    fun submitBlitz(correct: Int): Boolean {
        val safeCorrect = correct.coerceAtLeast(0)
        val prev = blitzBest()
        val isNotable = safeCorrect > prev && safeCorrect > 0
        if (safeCorrect > prev) {
            prefs.edit()
                .putInt("blitz_best", safeCorrect)
                .withTimeline(
                    if (isNotable) listOf(
                        event(
                            PersonalBestKind.Blitz,
                            "Blitz record",
                            "Most correct in 60 seconds",
                            "$safeCorrect correct",
                        )
                    ) else emptyList()
                )
                .apply()
        }
        return isNotable
    }

    /** Fastest perfect completion for one fair mode/difficulty/question-count setup. */
    fun submitSpeed(
        mode: String,
        difficulty: String,
        questionCount: Int,
        correctCount: Int,
        elapsedMillis: Long,
    ): Boolean {
        if (
            questionCount <= 0 || correctCount != questionCount ||
            elapsedMillis < 1_000L
        ) return false
        val key = "speed_best_${recordKeyPart(mode)}_${recordKeyPart(difficulty)}_$questionCount"
        val previous = prefs.getLong(key, Long.MAX_VALUE)
        if (elapsedMillis >= previous) return false
        val modeLabel = mode.ifBlank { "Quiz" }
        prefs.edit()
            .putLong(key, elapsedMillis)
            .withTimeline(
                listOf(
                    event(
                        PersonalBestKind.Speed,
                        "$modeLabel speed record",
                        "Perfect · $difficulty · $questionCount questions",
                        paceLabel(elapsedMillis, questionCount),
                    )
                )
            )
            .apply()
        return true
    }

    /** Records only meaningful best-streak thresholds, never every ordinary day. */
    fun recordStreakMilestones(
        previousBest: Int,
        currentBest: Int,
        eventId: String? = null,
    ): Int {
        if (eventId != null && eventId in appliedStreakEventIds()) return 0
        val crossed = if (currentBest > previousBest) {
            STREAK_MILESTONES.filter { it > previousBest && it <= currentBest }
        } else {
            emptyList()
        }
        val events = crossed.asReversed().map { days ->
            event(
                PersonalBestKind.Streak,
                "$days-day streak",
                "New longest learning streak",
                "$days days",
            )
        }
        if (events.isNotEmpty() || eventId != null) {
            val editor = prefs.edit().withTimeline(events)
            if (eventId == null) {
                editor.apply()
            } else {
                require(eventId.isNotBlank() && eventId.length <= 140)
                val applied = (appliedStreakEventIds() - eventId + eventId)
                    .takeLast(MAX_APPLIED_EVENTS)
                check(editor.putString(APPLIED_STREAK_EVENTS_KEY, JSONArray(applied).toString()).commit()) {
                    "Unable to persist streak completion event"
                }
            }
        }
        return crossed.size
    }

    private fun appliedStreakEventIds(): List<String> = runCatching {
        val raw = prefs.getString(APPLIED_STREAK_EVENTS_KEY, null) ?: return emptyList()
        val array = JSONArray(raw)
        List(minOf(array.length(), MAX_APPLIED_EVENTS)) { array.getString(it) }
            .filter { it.isNotBlank() && it.length <= 140 }
            .distinct()
    }.getOrDefault(emptyList())

    private companion object {
        const val KEY_TIMELINE = "personal_best_timeline_v1"
        const val APPLIED_STREAK_EVENTS_KEY = "applied_streak_events_v1"
        const val MAX_APPLIED_EVENTS = 128
        val STREAK_MILESTONES = listOf(3, 7, 14, 30, 50, 100, 365)
    }
}

/**
 * The "New Record!" celebration badge: pops in with a bouncy scale after the
 * results screen's own entrance animations have played (700ms), with a light
 * haptic tap. Render it only when the run actually set a record.
 */
@Composable
fun NewRecordBadge(
    modifier: Modifier = Modifier,
    animateEntrance: Boolean = true,
) {
    val context = LocalContext.current
    var shown by remember { mutableStateOf(!animateEntrance) }
    LaunchedEffect(Unit) {
        if (!animateEntrance) return@LaunchedEffect
        delay(700)
        shown = true
        Haptics.light(context)
        Sounds.record(context) // opt-in fanfare, no-op when sounds are disabled
    }
    AnimatedVisibility(
        visible = shown,
        enter = scaleIn(
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = Spring.StiffnessMedium,
            ),
        ) + fadeIn(tween(220)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(NazoPrimary)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = NazoOnPrimary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "New Record!",
                color = NazoOnPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
