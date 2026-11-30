package quiz.thaton3app.nazo.daily

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TaskAlt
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary
import kotlin.random.Random

/**
 * Daily Challenge (Phase 5): one date-seeded 5-question run per day, drawn
 * entirely from the LOCAL question bank so it works fully offline. The seed
 * is the epoch day, so everyone (and every retry of the composable) gets the
 * same puzzle for the same date. Completing it feeds the normal stats/streak
 * pipeline (it runs through the regular quiz flow) and pays bonus XP on top.
 */
object DailyChallenge {

    const val QUESTION_COUNT = DailyLadder.QUESTION_COUNT

    /** Local-midnight day boundary — shared with streaks (QuizStats.localEpochDay). */
    fun todayEpochDay(): Long = QuizStats.localEpochDay()

    /** Bonus XP: 20 for showing up + 10 per correct answer (max 70). */
    fun bonusXpFor(correct: Int): Int = 20 + 10 * correct

    fun maxBonusXp(): Int = bonusXpFor(QUESTION_COUNT)

    fun questionsForToday(): List<Question> = questionsFor(todayEpochDay())

    /**
     * Deterministic selection from the local bank. The pool is the bank's
     * stable, unshuffled order (LocalQuestionBank.stablePool) — no unseeded
     * shuffle stands anywhere in this pipeline — and the epoch-day seed drives
     * BOTH the pick (a difficulty ramp of 2 Easy, 2 Medium, 1 Hard/Otaku
     * Master, topped up from the whole bank when a pool runs short) and each
     * question's option order. Repeated calls for the same day therefore return
     * the identical five questions in the identical order with the identical
     * options, across restarts. The day boundary is QuizStats.localEpochDay.
     */
    fun questionsFor(epochDay: Long): List<Question> {
        val all = LocalQuestionBank.stablePool()
        val rng = Random(epochDay * 31 + 7)
        val picked = mutableListOf<Question>()
        fun pickFrom(pool: List<Question>, n: Int) {
            val remaining = pool.filter { p -> picked.none { it.identity == p.identity } }
            picked += remaining.shuffled(rng).take(n)
        }
        fun pool(stage: DailyLadderStage) =
            all.filter { question -> stage.acceptsDifficulty(question.difficulty) }
        DailyLadder.stages.forEach { stage ->
            pickFrom(pool(stage), stage.questionCount)
        }
        if (picked.size < QUESTION_COUNT) pickFrom(all, QUESTION_COUNT - picked.size)
        return picked.mapIndexed { i, q ->
            q.copy(options = q.options.shuffled(Random(epochDay * 131 + i)))
        }
    }
}

/**
 * Completion state for the daily challenge, in its own tiny store
 * ("nazo_daily") — nothing in the existing stats schema changes. Tracks the
 * last completed day (one run per day), lifetime completion count (feeds the
 * daily achievements) and the accumulated bonus XP (added on top of the
 * stats-derived XP when the level is displayed).
 */
class DailyStore internal constructor(
    private val prefs: SharedPreferences,
) {
    constructor(context: Context) : this(
        context.getSharedPreferences("nazo_daily", Context.MODE_PRIVATE),
    )

    fun isCompletedToday(): Boolean =
        prefs.getLong("last_day", -1L) == DailyChallenge.todayEpochDay()

    fun lastScore(): Int = prefs.getInt("last_score", 0)

    fun lastBonus(): Int = prefs.getInt("last_bonus", 0)

    fun completedCount(): Int = prefs.getInt("completed_count", 0)

    fun totalBonusXp(): Int = prefs.getInt("bonus_xp_total", 0)

    /**
     * Marks today's challenge as completed and banks the bonus XP.
     * Returns the bonus earned (0 if today was somehow already recorded).
     */
    fun recordCompletion(correct: Int, total: Int): Int = recordCompletionForDay(
        epochDay = DailyChallenge.todayEpochDay(),
        correct = correct,
        total = total,
    )

    /** Daily reward and event acknowledgement are committed together for replay safety. */
    @Synchronized
    fun recordCompletionForDay(
        epochDay: Long,
        correct: Int,
        total: Int,
        eventId: String? = null,
    ): Int {
        require(epochDay >= 0L)
        require(total > 0 && correct in 0..total)
        val applied = appliedEventIds()
        if (eventId != null && eventId in applied) return 0
        val lastDay = prefs.getLong("last_day", -1L)
        val rewardedDays = rewardedEpochDays(lastDay)
        val alreadyRewarded = epochDay in rewardedDays
        if (eventId == null && alreadyRewarded) return 0
        if (eventId != null) require(eventId.isNotBlank() && eventId.length <= 140)

        val bonus = if (alreadyRewarded) 0 else DailyChallenge.bonusXpFor(correct)
        val editor = prefs.edit()
        if (!alreadyRewarded) {
            editor
                .putInt("completed_count", completedCount() + 1)
                .putInt("bonus_xp_total", totalBonusXp() + bonus)
                .putString(
                    REWARDED_DAYS_KEY,
                    org.json.JSONArray((rewardedDays - epochDay + epochDay).takeLast(MAX_REWARDED_DAYS)).toString(),
                )
            if (epochDay >= lastDay) {
                editor
                    .putLong("last_day", epochDay)
                    .putInt("last_score", correct)
                    .putInt("last_total", total)
                    .putInt("last_bonus", bonus)
            }
        }
        if (eventId == null) {
            editor.apply()
        } else {
            val nextApplied = (applied - eventId + eventId).takeLast(MAX_APPLIED_EVENTS)
            check(editor.putString(APPLIED_EVENTS_KEY, org.json.JSONArray(nextApplied).toString()).commit()) {
                "Unable to persist Daily completion event"
            }
        }
        return bonus
    }

    private fun appliedEventIds(): List<String> = runCatching {
        val raw = prefs.getString(APPLIED_EVENTS_KEY, null) ?: return emptyList()
        val array = org.json.JSONArray(raw)
        List(minOf(array.length(), MAX_APPLIED_EVENTS)) { array.getString(it) }
            .filter { it.isNotBlank() && it.length <= 140 }
            .distinct()
    }.getOrDefault(emptyList())

    private fun rewardedEpochDays(lastDay: Long): List<Long> = runCatching {
        val raw = prefs.getString(REWARDED_DAYS_KEY, null)
        val stored = if (raw == null) {
            emptyList()
        } else {
            val array = org.json.JSONArray(raw)
            List(minOf(array.length(), MAX_REWARDED_DAYS)) { array.getLong(it) }
                .filter { it >= 0L }
        }
        (stored + lastDay.takeIf { it >= 0L }).filterNotNull().distinct()
    }.getOrDefault(listOfNotNull(lastDay.takeIf { it >= 0L }))

    private companion object {
        const val APPLIED_EVENTS_KEY = "applied_gameplay_events_v1"
        const val REWARDED_DAYS_KEY = "rewarded_epoch_days_v1"
        const val MAX_APPLIED_EVENTS = 128
        const val MAX_REWARDED_DAYS = 64
    }
}

/**
 * The home-screen entry card. Pending: accent gradient, pulsing bolt and a
 * play chip. Completed: calm green check + today's result, tap disabled
 * until tomorrow. The card morphs between the two with animateContentSize.
 */
@Composable
fun DailyChallengeCard(
    completed: Boolean,
    lastScore: Int,
    lastBonus: Int,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 20.dp,
        pressedCorner = 10.dp,
        enabled = !completed,
    )
    // Gentle heartbeat on the bolt while today's ladder is waiting.
    val pulse = rememberInfiniteTransition(label = "dailyPulse")
    val iconScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (completed) 1f else 1.12f,
        animationSpec = infiniteRepeatable(
            tween(900, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "dailyPulseScale",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.horizontalGradient(
                    listOf(NazoPrimary.copy(alpha = 0.16f), NazoPrimary.copy(alpha = 0.05f))
                ),
                shape = shape,
            )
            .border(1.dp, NazoPrimary.copy(alpha = if (completed) 0.15f else 0.35f), shape)
            .clickable(
                enabled = !completed,
                interactionSource = interactionSource,
                indication = indication,
                onClick = onPlay,
            )
            .padding(16.dp)
            .animateContentSize(tween(260)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (completed) NazoSuccess else NazoPrimary),
                contentAlignment = Alignment.Center,
            ) {
                // Only the icon pulses; its container remains inside the card.
                Icon(
                    imageVector = if (completed) Icons.Filled.TaskAlt else Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "DAILY LADDER",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (completed) {
                        "Cleared $lastScore/${DailyChallenge.QUESTION_COUNT} · +$lastBonus XP earned"
                    } else {
                        "${DailyChallenge.QUESTION_COUNT}-question climb · up to +${DailyChallenge.maxBonusXp()} XP"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (completed) {
                        "All 3 stages complete · new ladder tomorrow"
                    } else {
                        "Easy to hard · works fully offline"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
            if (!completed) {
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NazoPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play daily ladder",
                        tint = NazoPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        DailyLadderRail(
            currentStage = null,
            completed = completed,
        )
    }
}

/** Compact shared rendering of Warm-up → Climb → Summit. */
@Composable
internal fun DailyLadderRail(
    currentStage: DailyLadderStage?,
    completed: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val currentStageIndex = currentStage?.ordinal ?: -1
    Row(modifier = modifier.fillMaxWidth()) {
        DailyLadder.stages.forEachIndexed { index, stage ->
            val stageComplete = completed || (currentStageIndex >= 0 && index < currentStageIndex)
            val stageCurrent = !completed && index == currentStageIndex
            val stageColor = when {
                stageComplete -> NazoSuccess
                stageCurrent -> NazoPrimary
                else -> NazoTextSecondary.copy(alpha = 0.6f)
            }
            Column(modifier = Modifier.weight(1f)) {
                if (!compact) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(stageColor),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = stage.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (stageCurrent || stageComplete) NazoTextPrimary else NazoTextSecondary,
                            fontWeight = if (stageCurrent || stageComplete) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(stageColor.copy(alpha = if (stageCurrent || stageComplete) 1f else 0.24f)),
                )
                if (!compact) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stage.difficultyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoTextSecondary,
                        maxLines = 1,
                    )
                }
            }
            if (index < DailyLadder.stages.lastIndex) Spacer(Modifier.width(8.dp))
        }
    }
}

/** A definitive end-cap used by Daily Results after all five questions. */
@Composable
fun DailyLadderClearCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NazoPrimary.copy(alpha = 0.09f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(NazoSuccess),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.TaskAlt,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "LADDER CLEARED",
                    style = MaterialTheme.typography.labelMedium,
                    color = NazoSuccess,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    text = "Warm-up, Climb, and Summit complete",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        DailyLadderRail(
            currentStage = DailyLadderStage.SUMMIT,
            completed = true,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "A fresh ladder opens tomorrow.",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
            modifier = Modifier.align(Alignment.End),
        )
    }
}

/**
 * "+70 XP · Daily Bonus" chip for the results screen — settles in a beat AFTER
 * the New Record badge would (1s), so the two celebrations read as a sequence
 * instead of clashing.
 *
 * The entrance is a restrained pop, NOT a bounce: a low-bounce spring that
 * overshoots imperceptibly and settles once. The previous
 * DampingRatioMediumBouncy visibly oscillated, which made the badge read as a
 * separate jumping object rather than part of the result choreography.
 */
@Composable
fun DailyBonusChip(
    bonusXp: Int,
    modifier: Modifier = Modifier,
    animateEntrance: Boolean = true,
) {
    var shown by remember { mutableStateOf(!animateEntrance) }
    LaunchedEffect(Unit) {
        if (!animateEntrance) return@LaunchedEffect
        delay(1000)
        shown = true
    }
    AnimatedVisibility(
        visible = shown,
        enter = scaleIn(
            // Starts near full size so the motion is a settle, not a zoom.
            initialScale = 0.88f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        ) + fadeIn(tween(220)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(NazoSuccess.copy(alpha = 0.15f))
                .border(1.dp, NazoSuccess.copy(alpha = 0.4f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = NazoSuccess,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "+$bonusXp XP · Daily Bonus",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoSuccess,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
