package quiz.thaton3app.nazo.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.PsychologyAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quiz.thaton3app.nazo.challenge.ChallengePack
import quiz.thaton3app.nazo.daily.DailyLadder
import quiz.thaton3app.nazo.daily.DailyLadderRail
import quiz.thaton3app.nazo.data.CategoryClimb
import quiz.thaton3app.nazo.data.ConfidenceQuestionStage
import quiz.thaton3app.nazo.data.ConfidenceRating
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.confidenceCanReveal
import quiz.thaton3app.nazo.data.confidenceQuestionStage
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuizEngine
import quiz.thaton3app.nazo.data.settings.AccessibilityPolicy
import quiz.thaton3app.nazo.data.settings.TimerAssist
import quiz.thaton3app.nazo.hints.HintEngine
import quiz.thaton3app.nazo.hints.HintPill
import quiz.thaton3app.nazo.hints.HintRevealPill
import quiz.thaton3app.nazo.records.RivalGhostProfile
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.QuizProgressionTicket
import quiz.thaton3app.nazo.ui.components.ChallengePackRacePanel
import quiz.thaton3app.nazo.ui.components.FriendlyRivalRacePanel
import quiz.thaton3app.nazo.ui.components.GameplayAtmosphere
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoQuitDialog
import quiz.thaton3app.nazo.ui.components.gameplayAtmosphereKind
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.components.rememberGameplayQuitPauseState
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.components.versusAtmosphereSide
import quiz.thaton3app.nazo.ui.mode.BlitzUrgency
import quiz.thaton3app.nazo.ui.mode.GameplayPresentation
import quiz.thaton3app.nazo.ui.mode.blitzClockText
import quiz.thaton3app.nazo.ui.mode.blitzUrgency
import quiz.thaton3app.nazo.ui.mode.gameplayPresentation
import quiz.thaton3app.nazo.ui.mode.questionTransitionDurationMs
import quiz.thaton3app.nazo.ui.mode.questionTransitionSlideFraction
import quiz.thaton3app.nazo.ui.mode.survivalDanger
import quiz.thaton3app.nazo.ui.mode.survivalDangerLabel
import quiz.thaton3app.nazo.ui.theme.*

/** A question's graded state, frozen the moment it is revealed. */
private data class GradedAnswer(
    val selected: String?,
    val timeUp: Boolean,
    val confidenceResponse: ConfidenceResponse? = null,
)

/**
 * AnimatedContent identity for one question. Grading does NOT change this
 * (same slot → the answer tint and tethered explanation animate in place);
 * only advancing to the next question does.
 */
private data class QuestionSlot(val index: Int, val question: Question)

private const val AnswerFeedbackDurationMs = 420
internal const val AnswerExplanationDelayMs = 280L
internal const val AnswerActionDelayMs = 600L
internal const val SurvivalHeartVacateDurationMs = 280
internal const val SurvivalHeartSettleDurationMs = 320
private const val QuizProgressWavePeriodMs = 1_200

internal enum class AnswerChoreographyStage { Choosing, Graded, Explained, ActionReady }

internal fun answerExplanationVisible(stage: AnswerChoreographyStage): Boolean =
    stage == AnswerChoreographyStage.Explained || stage == AnswerChoreographyStage.ActionReady

internal fun answerActionVisible(stage: AnswerChoreographyStage): Boolean =
    stage == AnswerChoreographyStage.ActionReady

internal fun quizStickyActionVisible(
    graded: Boolean,
    blitz: Boolean,
    stage: AnswerChoreographyStage,
): Boolean = graded && !blitz && answerActionVisible(stage)

internal fun quizAdvanceActionLabel(
    daily: Boolean,
    currentQuestionIndex: Int,
    totalQuestions: Int,
    bossFinale: Boolean,
    suddenDeath: Boolean,
    endless: Boolean,
    livesLeft: Int,
): String = when {
    daily && currentQuestionIndex == totalQuestions - 1 -> "Clear Daily Ladder"
    bossFinale -> "Complete Boss Finale"
    suddenDeath && livesLeft <= 0 -> "End Run"
    (!endless && currentQuestionIndex == totalQuestions - 1) ||
        (endless && livesLeft <= 0) -> "Finish Quiz"
    else -> "Next Question"
}

/** The explanation grows from the picked answer; timeouts anchor to the revealed correct answer. */
internal fun explanationTetherAnchor(
    reveal: Boolean,
    selected: Boolean,
    correctAnswer: Boolean,
    timeUp: Boolean,
): Boolean = when {
    !reveal -> false
    timeUp -> correctAnswer
    else -> selected
}

internal fun answerOptionRevealDelayMillis(
    selected: Boolean,
    correctAnswer: Boolean,
): Int = when {
    selected -> 0
    correctAnswer -> 90
    else -> 120
}

internal fun answerOptionEmphasis(
    reveal: Boolean,
    selected: Boolean,
    correctAnswer: Boolean,
): Float = if (reveal && !selected && !correctAnswer) 0.58f else 1f

/** Pure gameplay-polish policies, kept deterministic and covered by JVM tests. */
internal fun nextQuizComboStreak(currentStreak: Int, correct: Boolean): Int =
    if (correct) currentStreak.coerceAtLeast(0) + 1 else 0

internal fun quizComboLabel(streak: Int): String? =
    streak.takeIf { it >= 2 }?.let { "$it× COMBO" }

internal enum class QuizComboTier { Spark, Blaze, Inferno, Super }

internal fun quizComboTier(streak: Int): QuizComboTier = when {
    streak >= 10 -> QuizComboTier.Super
    streak >= 6 -> QuizComboTier.Inferno
    streak >= 4 -> QuizComboTier.Blaze
    else -> QuizComboTier.Spark
}

internal fun quizComboCallout(streak: Int): String = when (streak) {
    2 -> "SPARKED"
    3 -> "HEATING UP"
    4 -> "ON FIRE"
    5 -> "BLAZING"
    6 -> "INFERNO"
    7 -> "RAGING"
    8 -> "UNSTOPPABLE"
    9 -> "MAX HEAT"
    10 -> "SUPER COMBO"
    11 -> "RELENTLESS"
    12 -> "MYTHIC"
    13 -> "UNTAMED"
    14 -> "APEX STREAK"
    else -> if (streak >= 15) "PERFECT STORM" else ""
}

internal fun quizComboMilestoneStreak(streak: Int): Int? =
    streak.takeIf { it == 2 || it == 6 || it == 10 }

internal fun quizComboHeat(streak: Int): Float {
    val superCombo = ((streak.coerceIn(2, 10) - 2) / 8f) * 0.85f
    val overdrive = ((streak - 10).coerceIn(0, 5) / 5f) * 0.15f
    return (superCombo + overdrive).coerceIn(0f, 1f)
}

internal fun quizAdvanceShouldRestoreTop(
    scrollOffset: Int,
    landscape: Boolean,
    hasNextQuestion: Boolean,
): Boolean = scrollOffset > 0 && !landscape && hasNextQuestion

internal fun quizAdvanceScrollDurationMillis(motionAllowed: Boolean): Int =
    if (motionAllowed) 260 else 0

internal fun quizCombinesRivalAndProgress(
    landscape: Boolean,
    hasRival: Boolean,
    endless: Boolean,
    blitz: Boolean,
    daily: Boolean,
): Boolean = landscape && hasRival && !endless && !blitz && !daily

internal enum class QuizTimerUrgency { Calm, Watch, Critical, Expired }

internal fun quizTimerUrgency(
    seconds: Int,
    timerRunning: Boolean,
    timeUp: Boolean = false,
): QuizTimerUrgency = when {
    timeUp -> QuizTimerUrgency.Expired
    !timerRunning -> QuizTimerUrgency.Calm
    seconds <= 0 -> QuizTimerUrgency.Expired
    seconds <= 5 -> QuizTimerUrgency.Critical
    seconds <= 10 -> QuizTimerUrgency.Watch
    else -> QuizTimerUrgency.Calm
}

internal fun survivalLifeLossRemaining(
    presentation: GameplayPresentation,
    revealed: Boolean,
    correct: Boolean,
    livesLeft: Int,
): Int? = if (
    presentation in setOf(
        GameplayPresentation.SURVIVAL,
        GameplayPresentation.SUDDEN_DEATH,
    ) && revealed && !correct
) {
    livesLeft.coerceIn(0, 3)
} else {
    null
}

internal fun survivalLifeLossLabel(livesRemaining: Int): String =
    when (val remaining = livesRemaining.coerceIn(0, 3)) {
        0 -> "FINAL LIFE LOST • RUN ENDS"
        1 -> "LIFE LOST • 1 LIFE REMAINING"
        else -> "LIFE LOST • $remaining LIVES REMAINING"
    }

internal fun quizProgressFraction(questionIndex: Int, totalQuestions: Int): Float =
    if (totalQuestions <= 0) 0f
    else ((questionIndex + 1).toFloat() / totalQuestions).coerceIn(0f, 1f)

internal enum class QuizProgressMilestoneKind { Combo, Halfway, Final, Boss }

internal data class QuizProgressMilestone(
    val kind: QuizProgressMilestoneKind,
    val fraction: Float,
    val comboStreak: Int = 0,
)

/** Stable waypoints for a finite run, including earned 2×, 6×, and 10× combo peaks. */
internal fun quizProgressMilestones(
    totalQuestions: Int,
    comboMilestonesByQuestion: Map<Int, Int>,
    hasBossFinale: Boolean,
): List<QuizProgressMilestone> {
    if (totalQuestions <= 0) return emptyList()
    return buildList {
        comboMilestonesByQuestion.entries
            .filter { (index, streak) ->
                index in 0 until totalQuestions && quizComboMilestoneStreak(streak) != null
            }
            .forEach { (index, streak) ->
                add(
                    QuizProgressMilestone(
                        kind = QuizProgressMilestoneKind.Combo,
                        fraction = (index + 1f) / totalQuestions,
                        comboStreak = streak,
                    )
                )
            }
        if (totalQuestions > 1) {
            add(QuizProgressMilestone(QuizProgressMilestoneKind.Halfway, 0.5f))
        }
        if (hasBossFinale) {
            add(
                QuizProgressMilestone(
                    kind = QuizProgressMilestoneKind.Final,
                    fraction = if (totalQuestions > 1) {
                        (totalQuestions - 1f) / totalQuestions
                    } else {
                        1f
                    },
                )
            )
            add(QuizProgressMilestone(QuizProgressMilestoneKind.Boss, 1f))
        } else {
            add(QuizProgressMilestone(QuizProgressMilestoneKind.Final, 1f))
        }
    }.sortedWith(compareBy(QuizProgressMilestone::fraction, QuizProgressMilestone::kind))
}

internal fun quizDecorativeMotionAllowed(
    reduceMotion: Boolean,
    hostAllowsMotion: Boolean,
): Boolean = !reduceMotion && hostAllowsMotion

internal enum class QuestionEntranceLayer {
    Progress,
    Prompt,
    Answers,
    Timer,
}

private const val QuestionEntranceStepMs = 55
private const val QuestionEntranceDurationMs = 210

internal fun questionEntranceDelayMillis(layer: QuestionEntranceLayer): Int = when (layer) {
    QuestionEntranceLayer.Progress -> 0
    QuestionEntranceLayer.Prompt -> QuestionEntranceStepMs
    QuestionEntranceLayer.Answers -> QuestionEntranceStepMs * 2
    QuestionEntranceLayer.Timer -> QuestionEntranceStepMs * 3
}

internal fun questionStageEntranceShouldPlay(
    previousQuestionIndex: Int,
    currentQuestionIndex: Int,
    motionAllowed: Boolean,
    restoredGrade: Boolean,
): Boolean = previousQuestionIndex != currentQuestionIndex && motionAllowed && !restoredGrade

/**
 * A visual-only stage modifier. It changes no layout measurements or gameplay
 * state, so countdowns and answer hit targets are live from the first frame.
 */
@Composable
private fun Modifier.questionStageEntrance(
    questionIndex: Int,
    layer: QuestionEntranceLayer,
    enabled: Boolean,
): Modifier {
    val progress = remember(questionIndex, layer, enabled) {
        Animatable(if (enabled) 0f else 1f)
    }
    LaunchedEffect(questionIndex, layer, enabled) {
        if (!enabled) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        delay(questionEntranceDelayMillis(layer).toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = QuestionEntranceDurationMs,
                easing = FastOutSlowInEasing,
            ),
        )
    }
    val offset = when (layer) {
        QuestionEntranceLayer.Progress -> 4.dp
        QuestionEntranceLayer.Prompt -> 8.dp
        QuestionEntranceLayer.Answers -> 10.dp
        QuestionEntranceLayer.Timer -> 5.dp
    }
    val offsetPx = with(LocalDensity.current) { offset.toPx() }
    return graphicsLayer {
        // Keep every layer readable even in slow-motion capture; the entrance
        // is orientation, not a reveal that blanks usable gameplay controls.
        alpha = 0.72f + (progress.value * 0.28f)
        translationY = (1f - progress.value) * offsetPx
    }
}

/** Normalized Material-Expressive wave. A full phase returns to the same rest shape. */
internal fun quizProgressWaveOffset(
    position: Float,
    wavelength: Float,
    phaseFraction: Float,
): Float {
    if (wavelength <= 0f) return 0f
    val phase = phaseFraction * 2f * PI.toFloat()
    return sin((position / wavelength) * 2f * PI.toFloat() - phase)
}

internal fun questionTransitionOffset(width: Int, direction: Int): Int =
    questionTransitionOffset(width, direction, GameplayPresentation.QUIZ)

internal fun questionTransitionOffset(
    width: Int,
    direction: Int,
    presentation: GameplayPresentation,
): Int = (width * questionTransitionSlideFraction(presentation) * direction.coerceIn(-1, 1)).roundToInt()

/** Damped horizontal motion in normalized units; exactly at rest at both ends. */
internal fun wrongAnswerShakeOffset(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    return (sin(p * PI.toFloat() * 6f) * (1f - p))
}

/** Gentle selected-correct settle: peaks at 1.8%, returns exactly to 1f. */
internal fun correctAnswerPulseScale(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    return 1f + (sin(p * PI.toFloat()).coerceAtLeast(0f) * 0.018f)
}

/** Daily-only orientation: the hidden difficulty ramp becomes a visible path. */
@Composable
private fun DailyLadderProgressPanel(
    currentQuestionIndex: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val progress = DailyLadder.progressForQuestion(currentQuestionIndex) ?: return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NazoPrimary.copy(alpha = 0.08f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 11.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "STAGE ${progress.stageNumber} OF ${progress.totalStages} · ${progress.stage.title.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${progress.questionInStage}/${progress.stage.questionCount} · ${progress.stage.difficultyLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(if (compact) 6.dp else 9.dp))
        DailyLadderRail(
            currentStage = progress.stage,
            completed = false,
            compact = compact,
        )
    }
}

@Composable
private fun CategoryClimbProgressPanel(
    currentQuestionIndex: Int,
    totalQuestions: Int,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val progress = CategoryClimb.progressForQuestion(currentQuestionIndex, totalQuestions)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NazoPrimary.copy(alpha = 0.08f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "TIER ${progress.tierNumber} OF ${progress.totalTiers} · ${progress.tier.title.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${progress.questionInTier}/${progress.questionsInTier}",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(if (compact) 5.dp else 7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            CategoryClimb.Tier.entries.forEach { tier ->
                val reached = tier.ordinal <= progress.tier.ordinal
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (reached) NazoPrimary
                            else NazoTextSecondary.copy(alpha = 0.18f)
                        ),
                )
            }
        }
        if (!compact) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = progress.tier.focus,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReverseQuizPanel(
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NazoPrimary.copy(alpha = 0.08f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.SwapHoriz,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "REVERSE QUIZ · ANSWER → QUESTION",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
            )
            if (!compact) {
                Text(
                    text = "Read the answer clue, then choose its matching question.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AdaptiveDifficultyPanel(
    currentDifficulty: String,
    nextDifficulty: String,
    message: String,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NazoPrimary.copy(alpha = 0.08f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "✦ ADAPTIVE · $currentDifficulty",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "TARGET $nextDifficulty",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
        if (!compact && message.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun BossFinalePanel(
    difficulty: String,
    bonusXp: Int,
    revealed: Boolean,
    cleared: Boolean,
    compact: Boolean,
) {
    val shape = RoundedCornerShape(18.dp)
    val accent = if (revealed && !cleared) NazoError else MaterialTheme.colorScheme.tertiary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    0f to accent.copy(alpha = 0.2f),
                    0.55f to NazoSurface,
                    1f to NazoPrimary.copy(alpha = 0.1f),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.75f), NazoPrimary.copy(alpha = 0.45f)),
                ),
                shape = shape,
            )
            .padding(horizontal = 15.dp, vertical = if (compact) 9.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 34.dp else 40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(if (compact) 20.dp else 23.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = when {
                    cleared -> "BOSS CLEARED"
                    revealed -> "BOSS FINALE COMPLETE"
                    else -> "BOSS FINALE"
                },
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = when {
                    cleared -> "+$bonusXp XP banked"
                    revealed -> "Reward not claimed"
                    else -> "$difficulty · +$bonusXp XP on clear"
                },
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
internal fun ActiveQuizScreen(
    question: Question,
    currentQuestionIndex: Int,
    progressionTicket: QuizProgressionTicket,
    questionDeadlineMs: Long,
    restoredAnswer: String?,
    restoredTimeUp: Boolean,
    totalQuestions: Int,
    restoredConfidenceAnswer: String? = null,
    restoredConfidenceAssisted: Boolean = false,
    restoredConfidenceHintsLeft: Int? = null,
    restoredConfidenceHintUsed: Boolean = false,
    restoredConfidenceResponse: ConfidenceResponse? = null,
    /** Read-only score used by mode chrome; grading remains owned by the host. */
    currentScore: Int = 0,
    /** False only while an opaque launch portal is settling this first frame. */
    decorativeMotionAllowed: Boolean = true,
    rivalGhost: RivalGhostProfile? = null,
    challengePack: ChallengePack? = null,
    quizStartedAtMs: Long = 0L,
    quizElapsedBaseMs: Long = 0L,
    difficulty: String = "Medium",
    timerAssist: TimerAssist = TimerAssist.STANDARD,
    adaptive: Boolean = false,
    adaptiveNextDifficulty: String = "Medium",
    adaptiveMessage: String = "",
    isAiGenerated: Boolean = false,
    /** True for the reserved final question currently on screen. */
    bossFinale: Boolean = false,
    /** True throughout a finite run whose final waypoint is a Boss question. */
    hasBossFinale: Boolean = false,
    bossBonusXp: Int = 0,
    // Endless modes show lives instead of "x of y" / finite progress.
    endless: Boolean = false,
    livesLeft: Int = 0,
    /** Hardcore one-life endless run. Hints are disabled and the first miss is fatal. */
    suddenDeath: Boolean = false,
    /** Answer first, self-rate before reveal, then persist calibrated mastery evidence. */
    confidenceMode: Boolean = false,
    /** Four visible tiers that rise from broad facts to specialist knowledge. */
    categoryClimb: Boolean = false,
    /** Answer-first prompt where the options are matching source questions. */
    reverseQuiz: Boolean = false,
    // Versus mode: whose turn it is ("P1" / "P2"), shown as a header badge.
    playerLabel: String? = null,
    // Daily Challenge: a header badge marking the once-a-day run.
    daily: Boolean = false,
    // Blitz mode: one GLOBAL deadline replaces the per-question countdown;
    // answers auto-advance and the run ends via [onBlitzTimeUp].
    blitzDeadlineMs: Long? = null,
    blitzDurationMs: Long = 60_000L,
    onBlitzTimeUp: () -> Unit = {},
    // Survival: fired the moment a wrong answer (or a timeout) is GRADED —
    // before the player advances — so the lost heart is redacted immediately
    // and the button can say "Finish Quiz" on the fatal question.
    onLifeLost: () -> Unit = {},
    onConfidenceHintStateChanged: (
        remaining: Int,
        usedOnCurrentQuestion: Boolean,
    ) -> Unit = { _, _ -> },
    onConfidenceAnswerLocked: (
        answer: String,
        remainingMs: Long,
        assisted: Boolean,
    ) -> Unit = { _, _, _ -> },
    onQuestionGraded: (
        selected: String?,
        timeUp: Boolean,
        hintUsed: Boolean,
        remainingFraction: Float,
        confidenceResponse: ConfidenceResponse?,
    ) -> Unit = { _, _, _, _, _ -> },
    onNextQuestion: (QuizProgressionTicket, Boolean, String?) -> Unit,
    /** Excludes a completed quit-dialog pause from the host's elapsed clock. */
    onTimerResumed: (pausedMillis: Long) -> Unit = {},
    onCloseClick: () -> Unit,
) {
    var selectedAnswer by remember { mutableStateOf(restoredAnswer) }
    var isTimeUp by remember { mutableStateOf(restoredTimeUp) }
    var confidenceAnswer by remember { mutableStateOf(restoredConfidenceAnswer) }
    var confidenceAnswerAssisted by remember { mutableStateOf(restoredConfidenceAssisted) }
    var confidenceCurrentHintUsed by remember { mutableStateOf(restoredConfidenceHintUsed) }
    // Frozen grade record, keyed by question index. The question body reads its
    // grade from HERE, not from the live vars above: when the Next button (or
    // blitz auto-advance) resets the live state and the next question slides
    // in, the OUTGOING body keeps reading its own entry — without this, the
    // still-sliding card flipped a correct answer to "Not quite" (and
    // un-highlighted the picked option) for the length of the transition.
    val gradedByIndex = remember { mutableStateMapOf<Int, GradedAnswer>() }
    // Visual-only combo state. It never participates in score/evaluation and is
    // frozen per question for the same reason as GradedAnswer: the outgoing
    // question must keep its own badge while the next one enters.
    var comboStreak by remember { mutableIntStateOf(0) }
    val comboByIndex = remember { mutableStateMapOf<Int, Int>() }
    // The slot map below is pruned after its exit animation. Keep the tiny map
    // of completed finite-run peaks separately so its 2×, 6×, and 10× fires
    // remain on the progress path instead of disappearing two questions later.
    val comboMilestonesByQuestion = remember { mutableStateMapOf<Int, Int>() }
    fun recordVisualGrade(index: Int, correct: Boolean) {
        if (comboByIndex.containsKey(index)) return
        comboStreak = nextQuizComboStreak(comboStreak, correct)
        comboByIndex[index] = comboStreak
        quizComboMilestoneStreak(comboStreak)?.let { milestone ->
            comboMilestonesByQuestion[index] = milestone
        }
    }
    // The host persists a revealed-but-not-yet-advanced question. Seed that
    // authoritative grade synchronously on first composition after restore so
    // neither a rotation nor process death flashes an unanswered frame.
    var stateQuestionIndex by remember { mutableIntStateOf(-1) }
    if (stateQuestionIndex != currentQuestionIndex) {
        stateQuestionIndex = currentQuestionIndex
        selectedAnswer = restoredAnswer
        isTimeUp = restoredTimeUp
        confidenceAnswer = restoredConfidenceAnswer
        confidenceAnswerAssisted = restoredConfidenceAssisted
        confidenceCurrentHintUsed = restoredConfidenceHintUsed
        if (restoredAnswer != null || restoredTimeUp) {
            gradedByIndex[currentQuestionIndex] = GradedAnswer(
                selected = restoredAnswer,
                timeUp = restoredTimeUp,
                confidenceResponse = restoredConfidenceResponse,
            )
            recordVisualGrade(currentQuestionIndex, restoredAnswer == question.correctAnswer)
        }
    }

    val isBlitz = blitzDeadlineMs != null
    val presentation = gameplayPresentation(
        endless = endless,
        blitz = isBlitz,
        playerLabel = playerLabel,
        suddenDeath = suddenDeath,
        confidence = confidenceMode,
    )
    val secondsPerQuestion = AccessibilityPolicy.seconds(
        QuizEngine.specFor(difficulty).secondsPerQuestion,
        timerAssist,
    )
    val blitzDurationSeconds = ((blitzDurationMs + 999L) / 1_000L).coerceAtLeast(1L)
    // Blitz's first frame should already read as the global 60-second sprint;
    // the monotonic deadline effect below remains the authoritative clock.
    var remainingSeconds by remember {
        val deadline = if (isBlitz) blitzDeadlineMs ?: 0L else questionDeadlineMs
        mutableIntStateOf(
            ((deadline - SystemClock.elapsedRealtime() + 999L) / 1_000L)
                .coerceIn(0L, if (isBlitz) blitzDurationSeconds else secondsPerQuestion.toLong())
                .toInt()
        )
    }
    val context = LocalContext.current
    val reduceMotion = rememberSystemReduceMotion()
    val motionAllowed = quizDecorativeMotionAllowed(reduceMotion, decorativeMotionAllowed)
    // The first displayed question already arrives through screen/loading/portal
    // navigation. Stage only later question changes, which avoids double motion
    // on launch and never replays after configuration or process restoration.
    var entranceQuestionIndex by remember { mutableIntStateOf(currentQuestionIndex) }
    var entranceEnabledForQuestion by remember { mutableStateOf(false) }
    if (entranceQuestionIndex != currentQuestionIndex) {
        val previousIndex = entranceQuestionIndex
        entranceQuestionIndex = currentQuestionIndex
        entranceEnabledForQuestion = questionStageEntranceShouldPlay(
            previousQuestionIndex = previousIndex,
            currentQuestionIndex = currentQuestionIndex,
            motionAllowed = motionAllowed,
            restoredGrade = restoredAnswer != null || restoredTimeUp,
        )
    }
    val stageEntranceActive = entranceEnabledForQuestion && motionAllowed
    val quitPauseState = rememberGameplayQuitPauseState()

    // One visual sequence per newly graded question. Gameplay state is frozen
    // immediately; this only separates the picked-answer response, explanation,
    // and action so all three do not compete in the same frame.
    var choreographyIndex by remember { mutableIntStateOf(-1) }
    var choreographyStage by remember {
        mutableStateOf(AnswerChoreographyStage.Choosing)
    }
    fun beginAnswerChoreography(index: Int) {
        choreographyIndex = index
        choreographyStage = if (motionAllowed) {
            AnswerChoreographyStage.Graded
        } else {
            AnswerChoreographyStage.ActionReady
        }
    }
    LaunchedEffect(choreographyIndex, motionAllowed) {
        val index = choreographyIndex
        if (index < 0 || choreographyStage == AnswerChoreographyStage.ActionReady) {
            return@LaunchedEffect
        }
        if (!motionAllowed) {
            choreographyStage = AnswerChoreographyStage.ActionReady
            return@LaunchedEffect
        }
        choreographyStage = AnswerChoreographyStage.Graded
        delay(AnswerExplanationDelayMs)
        if (choreographyIndex != index) return@LaunchedEffect
        choreographyStage = AnswerChoreographyStage.Explained
        delay(AnswerActionDelayMs - AnswerExplanationDelayMs)
        if (choreographyIndex == index) {
            choreographyStage = AnswerChoreographyStage.ActionReady
        }
    }

    // Lifelines (Phase 4): a small supply shared across the whole quiz (this
    // composable stays alive for all questions), one use per question.
    // Easy/Medium: fades out 2 wrong options. Hard/Otaku: first-letter hint.
    var hintsLeft by remember {
        mutableStateOf(restoredConfidenceHintsLeft ?: HintEngine.quizSupply(totalQuestions))
    }
    var hiddenOptions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var letterHint by remember { mutableStateOf<String?>(null) }
    fun useHint() {
        Haptics.light(context)
        hintsLeft = (hintsLeft - 1).coerceAtLeast(0)
        if (confidenceMode) {
            confidenceCurrentHintUsed = true
            onConfidenceHintStateChanged(hintsLeft, true)
        }
        if (HintEngine.usesLetterHint(difficulty)) {
            letterHint = HintEngine.firstLetter(question.correctAnswer)
        } else {
            hiddenOptions = HintEngine.optionsToHide(
                options = question.options,
                correctAnswer = question.correctAnswer,
                seed = currentQuestionIndex,
            )
        }
    }

    // Intercept the system back gesture/button too, so leaving via gesture shows the same
    // "quit quiz?" confirmation as the X button (instead of silently going back).
    BackHandler(enabled = !quitPauseState.timerPaused) {
        quitPauseState.requestQuit()
    }

    // Lifecycle-safe countdown: one timer per question (keyed on the index). The
    // coroutine auto-cancels when this screen leaves composition, and it stops early
    // the moment the user answers. On timeout the answer is revealed and the
    // question counts as incorrect (the user is "eliminated").
    // In BLITZ mode this effect only resets the per-question state — the
    // clock is the single global deadline handled below.
    LaunchedEffect(currentQuestionIndex) {
        val restoreConfidenceHint = confidenceMode && confidenceCurrentHintUsed
        hiddenOptions = if (restoreConfidenceHint && !HintEngine.usesLetterHint(difficulty)) {
            HintEngine.optionsToHide(
                options = question.options,
                correctAnswer = question.correctAnswer,
                seed = currentQuestionIndex,
            )
        } else {
            emptySet()
        }
        letterHint = if (restoreConfidenceHint && HintEngine.usesLetterHint(difficulty)) {
            HintEngine.firstLetter(question.correctAnswer)
        } else {
            null
        }
        if (choreographyIndex != currentQuestionIndex) {
            choreographyIndex = -1
            choreographyStage = AnswerChoreographyStage.Choosing
        }
        // Keep only the previous question's frozen grade (still sliding out)
        // and this one's slot.
        gradedByIndex.keys
            .filter { it < currentQuestionIndex - 1 }
            .forEach { gradedByIndex.remove(it) }
        comboByIndex.keys
            .filter { it < currentQuestionIndex - 1 }
            .forEach { comboByIndex.remove(it) }
        if (isBlitz || selectedAnswer != null || isTimeUp) return@LaunchedEffect
        remainingSeconds = (
            (questionDeadlineMs - SystemClock.elapsedRealtime() + 999L) / 1_000L
        ).coerceIn(0L, secondsPerQuestion.toLong()).toInt()

        // Do not start a new question's clock underneath an already-open quit
        // confirmation (for example, a transition settling on the same frame).
        while (quitPauseState.timerPaused) delay(50)
        val pauseMillisAtStart = quitPauseState.accumulatedPauseMillis
        var lastDisplayedSecond = remainingSeconds

        while (
            remainingSeconds > 0 &&
            selectedAnswer == null &&
            confidenceAnswer == null
        ) {
            if (quitPauseState.timerPaused) {
                delay(50)
                continue
            }
            val pausedSinceStart = (
                quitPauseState.accumulatedPauseMillis - pauseMillisAtStart
            ).coerceAtLeast(0L)
            val nextSecond = (
                (questionDeadlineMs + pausedSinceStart - SystemClock.elapsedRealtime() + 999L) /
                    1_000L
            ).coerceIn(0L, secondsPerQuestion.toLong()).toInt()
            if (nextSecond != lastDisplayedSecond) {
                remainingSeconds = nextSecond
                lastDisplayedSecond = nextSecond
                // Escalating buzz in the final 5 seconds: starts at 30%
                // strength and peaks when time reaches zero.
                when (nextSecond) {
                    5 -> Haptics.tick(context, 30)
                    4 -> Haptics.tick(context, 36)
                    3 -> Haptics.tick(context, 47)
                    2 -> Haptics.tick(context, 66)
                    1 -> Haptics.tick(context, 85)
                    0 -> {
                        Haptics.timeUp(context)
                        Sounds.wrong(context)
                    }
                }
            }
            if (nextSecond <= 0) break
            delay(50)
        }
        if (remainingSeconds == 0 && selectedAnswer == null && confidenceAnswer == null) {
            isTimeUp = true
            // A timeout is graded on the spot: it costs a survival heart at
            // once (not at the Next tap) and freezes the "Time's up!" outcome
            // for the exit transition.
            val hintUsed = if (confidenceMode) {
                confidenceCurrentHintUsed
            } else {
                hiddenOptions.isNotEmpty() || letterHint != null
            }
            val timeoutResponse = ConfidenceResponse(
                rating = null,
                assisted = hintUsed,
            )
            gradedByIndex[currentQuestionIndex] = GradedAnswer(
                selected = null,
                timeUp = true,
                confidenceResponse = timeoutResponse.takeIf { confidenceMode },
            )
            recordVisualGrade(currentQuestionIndex, correct = false)
            beginAnswerChoreography(currentQuestionIndex)
            onQuestionGraded(
                null,
                true,
                hintUsed,
                0f,
                timeoutResponse.takeIf { confidenceMode },
            )
            onLifeLost()
        }
    }

    // BLITZ global clock: one countdown for the whole run. Survives question
    // changes (keyed on the deadline, not the index); fires onBlitzTimeUp
    // exactly once when it crosses zero.
    if (blitzDeadlineMs != null) {
        LaunchedEffect(blitzDeadlineMs) {
            val pauseMillisAtStart = quitPauseState.accumulatedPauseMillis
            while (true) {
                if (quitPauseState.timerPaused) {
                    delay(50)
                    continue
                }
                // Monotonic clock — matches how blitzDeadlineMs is produced
                // in NazoApp. Every completed confirmation pause extends the
                // effective deadline by exactly that duration.
                val effectiveDeadline = blitzDeadlineMs +
                    (quitPauseState.accumulatedPauseMillis - pauseMillisAtStart).coerceAtLeast(0L)
                val left = ((effectiveDeadline - SystemClock.elapsedRealtime() + 999) / 1000L)
                    .coerceAtLeast(0L).toInt()
                if (left != remainingSeconds) {
                    remainingSeconds = left
                    when (left) {
                        5 -> Haptics.tick(context, 30)
                        4 -> Haptics.tick(context, 36)
                        3 -> Haptics.tick(context, 47)
                        2 -> Haptics.tick(context, 66)
                        1 -> Haptics.tick(context, 85)
                    }
                }
                if (left <= 0) {
                    Haptics.timeUp(context)
                    Sounds.wrong(context)
                    onBlitzTimeUp()
                    break
                }
                delay(200)
            }
        }
        // Blitz auto-advance: no Next button — a short beat to see the
        // right/wrong colors, then straight to the next question.
        LaunchedEffect(selectedAnswer, currentQuestionIndex) {
            if (selectedAnswer != null) {
                val wasCorrect = selectedAnswer == question.correctAnswer
                val picked = selectedAnswer
                var feedbackMillisLeft = 650L
                var lastSample = SystemClock.elapsedRealtime()
                while (feedbackMillisLeft > 0L) {
                    delay(minOf(50L, feedbackMillisLeft))
                    val now = SystemClock.elapsedRealtime()
                    if (!quitPauseState.timerPaused) {
                        feedbackMillisLeft -= (now - lastSample).coerceAtLeast(0L)
                    }
                    lastSample = now
                }
                onNextQuestion(progressionTicket, wasCorrect, picked)
                selectedAnswer = null
            }
        }
    }

    // Live chrome state (hint pill, timer). The question BODY reads its grade
    // from gradedByIndex instead — see the note there.
    val reveal = selectedAnswer != null || isTimeUp

    // Landscape splits the screen: question (and its explanation) on the left,
    // answers on the right. The chrome above the split is also tightened,
    // because vertical space is the scarce dimension in landscape.
    val landscape = isLandscape()
    val pageScrollState = rememberScrollState()
    val advanceScope = rememberCoroutineScope()
    var advanceInFlight by remember { mutableStateOf(false) }
    fun advanceFromScrolledQuestion(correct: Boolean, answer: String?) {
        if (advanceInFlight) return
        val hasNextQuestion = if (endless) {
            livesLeft > 0
        } else {
            currentQuestionIndex < totalQuestions - 1
        }
        if (
            !quizAdvanceShouldRestoreTop(
                scrollOffset = pageScrollState.value,
                landscape = landscape,
                hasNextQuestion = hasNextQuestion,
            )
        ) {
            onNextQuestion(progressionTicket, correct, answer)
            selectedAnswer = null
            return
        }
        advanceInFlight = true
        advanceScope.launch {
            val duration = quizAdvanceScrollDurationMillis(motionAllowed)
            if (duration > 0) {
                pageScrollState.animateScrollTo(
                    value = 0,
                    animationSpec = tween(duration, easing = FastOutSlowInEasing),
                )
            } else {
                pageScrollState.scrollTo(0)
            }
            onNextQuestion(progressionTicket, correct, answer)
            selectedAnswer = null
            advanceInFlight = false
        }
    }
    val chromeGap = if (landscape) 8.dp else 16.dp
    val topGap = if (landscape) 8.dp else 20.dp
    val combineLandscapeRivalProgress = quizCombinesRivalAndProgress(
        landscape = landscape,
        hasRival = rivalGhost != null,
        endless = endless,
        blitz = isBlitz,
        daily = daily,
    )
    val rivalElapsedMillis = if (rivalGhost != null && quizStartedAtMs > 0L) {
        quizElapsedBaseMs +
            (SystemClock.elapsedRealtime() - quizStartedAtMs).coerceAtLeast(0L)
    } else {
        0L
    }
    val timerUrgency = quizTimerUrgency(
        seconds = remainingSeconds,
        timerRunning = (isBlitz || (!reveal && confidenceAnswer == null)) &&
            !quitPauseState.timerPaused,
        timeUp = isTimeUp,
    )
    val stickyGrade = gradedByIndex[currentQuestionIndex]
    val stickyAnswerStage = when {
        stickyGrade == null -> AnswerChoreographyStage.Choosing
        choreographyIndex == currentQuestionIndex -> choreographyStage
        else -> AnswerChoreographyStage.ActionReady
    }
    val stickyActionVisible = quizStickyActionVisible(
        graded = stickyGrade != null,
        blitz = isBlitz,
        stage = stickyAnswerStage,
    )
    val stickyAnswer = stickyGrade?.selected
    val stickyAnswerCorrect = stickyAnswer == question.correctAnswer
    val stickyActionLabel = quizAdvanceActionLabel(
        daily = daily,
        currentQuestionIndex = currentQuestionIndex,
        totalQuestions = totalQuestions,
        bossFinale = bossFinale,
        suddenDeath = suddenDeath,
        endless = endless,
        livesLeft = livesLeft,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Reading scrim: the app-wide ambient particles drift behind every
            // screen; gameplay is a reading surface, so they are dimmed here to
            // a whisper instead of passing under the question text.
            .background(NazoBackground.copy(alpha = 0.9f))
    ) {
        GameplayAtmosphere(
            kind = gameplayAtmosphereKind(presentation),
            motionAllowed = motionAllowed && !quitPauseState.timerPaused,
            survivalIntensity = if (presentation == GameplayPresentation.SURVIVAL) {
                survivalDanger(livesLeft).intensity
            } else {
                0f
            },
            versusActiveSide = versusAtmosphereSide(playerLabel),
        )
        TimerUrgencyField(
            urgency = timerUrgency,
            motionAllowed = motionAllowed,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Reserve real layout space for the sticky action below. It is
                // never drawn over the tethered explanation.
                .weight(1f)
                .then(
                    // In landscape each pane scrolls on its own, so the page
                    // itself must not also scroll (two nested scrollers would
                    // fight over the same drag).
                    if (landscape) Modifier
                    else Modifier.verticalScroll(pageScrollState)
                )
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp)
        ) {
            Spacer(Modifier.height(topGap))

            // Header with Progress
            Row(verticalAlignment = Alignment.CenterVertically) {
                val closeInteraction = remember { MutableInteractionSource() }
                val closeShape = rememberNazoPillCornerMorphShape(
                    interactionSource = closeInteraction,
                    pressedCornerPercent = 28f,
                )
                IconButton(
                    onClick = {
                        Haptics.light(context)
                        quitPauseState.requestQuit()
                    },
                    interactionSource = closeInteraction,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(closeShape)
                        .background(NazoSurface, closeShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = NazoTextSecondary)
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        // Orientation first: which question am I on.
                        // Survival is endless — no meaningful "of y".
                        text = if (endless) "Question ${currentQuestionIndex + 1}"
                        else "Question ${currentQuestionIndex + 1} of $totalQuestions",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        // The mode name becomes part of orientation in special
                        // runs; Quiz keeps the quiet franchise-only treatment.
                        text = buildString {
                            when (presentation) {
                                GameplayPresentation.SURVIVAL -> append("SURVIVAL • ")
                                GameplayPresentation.SUDDEN_DEATH -> append("SUDDEN DEATH • ")
                                GameplayPresentation.CONFIDENCE -> append("CONFIDENCE • ")
                                GameplayPresentation.BLITZ -> append("BLITZ • ")
                                GameplayPresentation.VERSUS -> append("HEAD-TO-HEAD • ")
                                GameplayPresentation.QUIZ -> Unit
                            }
                            append(
                                listOf(question.anime, question.theme)
                                    .filter { it.isNotBlank() }
                                    .joinToString(": ")
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (daily) {
                    // Daily Challenge: same rules as a quiz, one run a day —
                    // labelled so the player knows why there is no AI label.
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(NazoPrimary.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "☀ DAILY",
                            color = NazoPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                if (challengePack != null && presentation == GameplayPresentation.QUIZ) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(NazoPrimary.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "✦ PACK",
                            color = NazoPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                } else if (isAiGenerated && presentation == GameplayPresentation.QUIZ) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(NazoPrimary.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "✦ AI",
                            color = NazoPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                if (landscape && !suddenDeath) {
                    Spacer(Modifier.width(8.dp))
                    if (letterHint != null) {
                        HintRevealPill(text = "Starts with \u201C${letterHint.orEmpty()}\u201D")
                    } else {
                        HintPill(
                            remaining = hintsLeft,
                            enabled = hintsLeft > 0 && !reveal &&
                                confidenceAnswer == null && hiddenOptions.isEmpty(),
                            onClick = { useHint() },
                        )
                    }
                }
                if (presentation == GameplayPresentation.QUIZ) {
                    Spacer(Modifier.width(if (landscape) 8.dp else 0.dp))
                    CountdownDisc(
                        seconds = remainingSeconds,
                        timeUp = isTimeUp,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Timer,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
            }

            when (presentation) {
                GameplayPresentation.SURVIVAL, GameplayPresentation.SUDDEN_DEATH -> {
                    Spacer(Modifier.height(chromeGap))
                    SurvivalStatusPanel(
                        livesLeft = livesLeft,
                        seconds = remainingSeconds,
                        motionAllowed = motionAllowed,
                        suddenDeath = presentation == GameplayPresentation.SUDDEN_DEATH,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Timer,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
                GameplayPresentation.CONFIDENCE -> {
                    Spacer(Modifier.height(chromeGap))
                    ConfidenceStatusPanel(
                        score = currentScore,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Timer,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
                GameplayPresentation.BLITZ -> {
                    Spacer(Modifier.height(chromeGap))
                    BlitzStatusPanel(
                        seconds = remainingSeconds,
                        score = currentScore,
                        questionNumber = currentQuestionIndex + 1,
                        motionAllowed = motionAllowed,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Timer,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
                GameplayPresentation.VERSUS -> {
                    Spacer(Modifier.height(chromeGap))
                    VersusTurnPanel(
                        activePlayer = playerLabel.orEmpty(),
                        seconds = remainingSeconds,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Timer,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
                GameplayPresentation.QUIZ -> Unit
            }

            if (daily) {
                Spacer(Modifier.height(chromeGap))
                DailyLadderProgressPanel(
                    currentQuestionIndex = currentQuestionIndex,
                    compact = landscape,
                    modifier = Modifier.questionStageEntrance(
                        questionIndex = currentQuestionIndex,
                        layer = QuestionEntranceLayer.Progress,
                        enabled = stageEntranceActive,
                    ),
                )
            } else if (categoryClimb) {
                Spacer(Modifier.height(chromeGap))
                CategoryClimbProgressPanel(
                    currentQuestionIndex = currentQuestionIndex,
                    totalQuestions = totalQuestions,
                    compact = landscape,
                    modifier = Modifier.questionStageEntrance(
                        questionIndex = currentQuestionIndex,
                        layer = QuestionEntranceLayer.Progress,
                        enabled = stageEntranceActive,
                    ),
                )
            } else if (reverseQuiz) {
                Spacer(Modifier.height(chromeGap))
                ReverseQuizPanel(
                    compact = landscape,
                    modifier = Modifier.questionStageEntrance(
                        questionIndex = currentQuestionIndex,
                        layer = QuestionEntranceLayer.Progress,
                        enabled = stageEntranceActive,
                    ),
                )
            } else if (challengePack != null) {
                Spacer(Modifier.height(chromeGap))
                ChallengePackRacePanel(
                    pack = challengePack,
                    currentScore = currentScore,
                    currentQuestionIndex = currentQuestionIndex,
                    modifier = Modifier.questionStageEntrance(
                        questionIndex = currentQuestionIndex,
                        layer = QuestionEntranceLayer.Progress,
                        enabled = stageEntranceActive,
                    ),
                )
            } else if (adaptive) {
                Spacer(Modifier.height(chromeGap))
                AdaptiveDifficultyPanel(
                    currentDifficulty = difficulty,
                    nextDifficulty = adaptiveNextDifficulty,
                    message = adaptiveMessage,
                    compact = landscape,
                    modifier = Modifier.questionStageEntrance(
                        questionIndex = currentQuestionIndex,
                        layer = QuestionEntranceLayer.Progress,
                        enabled = stageEntranceActive,
                    ),
                )
            }

            if (combineLandscapeRivalProgress) {
                Spacer(Modifier.height(chromeGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FriendlyRivalRacePanel(
                        profile = requireNotNull(rivalGhost),
                        currentScore = currentScore,
                        elapsedMillis = rivalElapsedMillis,
                        compact = true,
                        modifier = Modifier
                            .weight(1.35f)
                            .questionStageEntrance(
                                questionIndex = currentQuestionIndex,
                                layer = QuestionEntranceLayer.Progress,
                                enabled = stageEntranceActive,
                            ),
                    )
                    Spacer(Modifier.width(10.dp))
                    PremiumQuizProgress(
                        progress = quizProgressFraction(currentQuestionIndex, totalQuestions),
                        milestones = quizProgressMilestones(
                            totalQuestions = totalQuestions,
                            comboMilestonesByQuestion = comboMilestonesByQuestion,
                            hasBossFinale = hasBossFinale,
                        ),
                        color = NazoPrimary,
                        trackColor = NazoSurface,
                        motionAllowed = motionAllowed,
                        modifier = Modifier
                            .weight(1f)
                            .questionStageEntrance(
                                questionIndex = currentQuestionIndex,
                                layer = QuestionEntranceLayer.Progress,
                                enabled = stageEntranceActive,
                            ),
                    )
                }
            } else {
                rivalGhost?.let { ghost ->
                    Spacer(Modifier.height(chromeGap))
                    FriendlyRivalRacePanel(
                        profile = ghost,
                        currentScore = currentScore,
                        elapsedMillis = rivalElapsedMillis,
                        compact = landscape,
                        modifier = Modifier.questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Progress,
                            enabled = stageEntranceActive,
                        ),
                    )
                }
            }

            AnimatedVisibility(
                visible = bossFinale,
                enter = if (motionAllowed) {
                    fadeIn(tween(240)) + slideInVertically(tween(320, easing = FastOutSlowInEasing)) {
                        height -> height / 3
                    } + scaleIn(tween(320), initialScale = 0.96f)
                } else {
                    fadeIn(tween(1))
                },
                exit = fadeOut(tween(120)),
            ) {
                Column {
                    Spacer(Modifier.height(chromeGap))
                    BossFinalePanel(
                        difficulty = difficulty,
                        bonusXp = bossBonusXp,
                        revealed = reveal,
                        cleared = reveal && !isTimeUp && selectedAnswer == question.correctAnswer,
                        compact = landscape,
                    )
                }
            }

            // Endless runs have no meaningful fraction. Daily uses its explicit
            // three-stage ladder instead of layering a second generic bar under it.
            // Other finite quizzes keep the Material-Expressive wave.
            if (!endless && !isBlitz && !daily && !combineLandscapeRivalProgress) {
                Spacer(Modifier.height(chromeGap))
                PremiumQuizProgress(
                    progress = quizProgressFraction(currentQuestionIndex, totalQuestions),
                    milestones = quizProgressMilestones(
                        totalQuestions = totalQuestions,
                        comboMilestonesByQuestion = comboMilestonesByQuestion,
                        hasBossFinale = hasBossFinale,
                    ),
                    color = NazoPrimary,
                    trackColor = NazoSurface,
                    motionAllowed = motionAllowed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Progress,
                            enabled = stageEntranceActive,
                        ),
                )
            } else if (isBlitz) {
                Spacer(Modifier.height(chromeGap))
                // Blitz has no question fraction but it does have one global
                // clock — show THAT as the bar so the run's remaining time is
                // readable at a glance, not only as a digit in the corner.
                val blitzTotalMs = blitzDurationMs.coerceAtLeast(1_000L)
                PremiumQuizProgress(
                    progress = (remainingSeconds * 1000f / blitzTotalMs).coerceIn(0f, 1f),
                    color = if (remainingSeconds <= 10) NazoError else NazoPrimary,
                    trackColor = NazoSurface,
                    motionAllowed = motionAllowed,
                    animationDurationMs = 200,
                    modifier = Modifier
                        .fillMaxWidth()
                        .questionStageEntrance(
                            questionIndex = currentQuestionIndex,
                            layer = QuestionEntranceLayer.Progress,
                            enabled = stageEntranceActive,
                        ),
                )
            }

            // Portrait keeps the full lifeline row. Landscape moves the same
            // controls into the header so question and answer panes receive the
            // remaining height instead of being squeezed below another row.
            if (!landscape && !suddenDeath) {
                Spacer(Modifier.height(chromeGap))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedVisibility(
                        visible = letterHint != null,
                        enter = expandHorizontally(tween(280)) + fadeIn(tween(280)),
                        exit = shrinkHorizontally(tween(200)) + fadeOut(tween(160)),
                    ) {
                        HintRevealPill(text = "Starts with \u201C${letterHint.orEmpty()}\u201D")
                    }
                    Spacer(Modifier.weight(1f))
                    HintPill(
                        remaining = hintsLeft,
                        enabled = hintsLeft > 0 && !reveal && confidenceAnswer == null &&
                            hiddenOptions.isEmpty() && letterHint == null,
                        onClick = { useHint() },
                    )
                }
            }

            Spacer(Modifier.height(if (landscape) 8.dp else 24.dp))

            // One restrained content hand-off: the old question yields by 8%
            // while the next settles into the same stable layout. Full-width
            // sweeps and AnimatedContent size morphing made long/short questions
            // feel like different pages; this keeps the player's eye anchored.
            // The slot is question identity only — grading stays in place — and
            // the body's grade remains frozen per index to prevent result flashes.
            AnimatedContent(
                targetState = QuestionSlot(currentQuestionIndex, question),
                modifier = if (landscape) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                } else {
                    Modifier.fillMaxWidth()
                },
                transitionSpec = {
                    val direction = if (targetState.index >= initialState.index) 1 else -1
                    val enter = slideInHorizontally(
                        animationSpec = tween(
                            questionTransitionDurationMs(presentation),
                            easing = FastOutSlowInEasing,
                        ),
                    ) { width -> questionTransitionOffset(width, direction, presentation) } +
                        fadeIn(tween(220))
                    val exit = slideOutHorizontally(
                        animationSpec = tween(
                            questionTransitionDurationMs(presentation),
                            easing = FastOutSlowInEasing,
                        ),
                    ) { width -> questionTransitionOffset(width, -direction, presentation) } +
                        fadeOut(tween(180))
                    (enter togetherWith exit).using(null).apply {
                        targetContentZIndex = 1f
                    }
                },
                label = "questionTransition"
            ) { slot ->
                val q = slot.question
                // Frozen display state for THIS question (see gradedByIndex).
                val graded = gradedByIndex[slot.index]
                val lockedConfidenceAnswer = confidenceAnswer.takeIf {
                    slot.index == currentQuestionIndex
                }
                // Keep the chosen option visibly locked while correctness is
                // still private; after grading, the frozen grade owns display.
                val shownAnswer = graded?.selected ?: lockedConfidenceAnswer
                val isTimeUp = graded?.timeUp == true
                val reveal = graded != null
                val confidenceStage = confidenceQuestionStage(
                    confidenceMode = confidenceMode,
                    lockedAnswer = lockedConfidenceAnswer,
                    graded = reveal,
                )
                val isCorrect = shownAnswer == q.correctAnswer
                val shownCombo = comboByIndex[slot.index] ?: 0
                val answerStage = when {
                    !reveal -> AnswerChoreographyStage.Choosing
                    choreographyIndex == slot.index -> choreographyStage
                    // Restored and outgoing graded questions should be fully
                    // readable without replaying an entrance sequence.
                    else -> AnswerChoreographyStage.ActionReady
                }
                val playStageEntrance = stageEntranceActive && slot.index == currentQuestionIndex
                val liveAnswerChoreography = motionAllowed && choreographyIndex == slot.index
                val outcomeTitle = when {
                    isTimeUp -> "Time's up!"
                    isCorrect -> "Correct!"
                    else -> "Not quite"
                }
                val outcomeColor = if (isCorrect && !isTimeUp) NazoSuccess else NazoError
                val survivalLivesAfterLoss = survivalLifeLossRemaining(
                    presentation = presentation,
                    revealed = reveal,
                    correct = isCorrect && !isTimeUp,
                    livesLeft = livesLeft,
                )
                fun gradeAnswer(optionText: String, rating: ConfidenceRating?) {
                    if (selectedAnswer != null || gradedByIndex.containsKey(slot.index)) return
                    if (!confidenceCanReveal(confidenceMode, rating)) return
                    val wasCorrect = optionText == q.correctAnswer
                    val hintUsed = if (confidenceMode) {
                        confidenceAnswerAssisted
                    } else {
                        hiddenOptions.isNotEmpty() || letterHint != null
                    }
                    val response = rating?.let {
                        ConfidenceResponse(rating = it, assisted = hintUsed)
                    }
                    if (wasCorrect) {
                        Haptics.light(context)
                        Sounds.correct(context)
                    } else {
                        Haptics.doubleLight(context)
                        Sounds.wrong(context)
                        onLifeLost()
                    }
                    confidenceAnswer = null
                    confidenceAnswerAssisted = false
                    selectedAnswer = optionText
                    gradedByIndex[slot.index] = GradedAnswer(
                        selected = optionText,
                        timeUp = false,
                        confidenceResponse = response,
                    )
                    recordVisualGrade(slot.index, wasCorrect)
                    beginAnswerChoreography(slot.index)
                    onQuestionGraded(
                        optionText,
                        false,
                        hintUsed,
                        remainingSeconds.toFloat() / secondsPerQuestion.coerceAtLeast(1),
                        response,
                    )
                }
                TwoPaneQuizBody(
                    landscape = landscape,
                    question = {
                        // Question Card. The franchise label used to repeat here as a
                        // kicker; it now lives once in the header, so the card's whole
                        // job is the question itself — the main thing to read.
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .questionStageEntrance(
                                    questionIndex = slot.index,
                                    layer = QuestionEntranceLayer.Prompt,
                                    enabled = playStageEntrance,
                                )
                                .clip(RoundedCornerShape(24.dp))
                                .background(NazoSurface)
                                .border(
                                    width = if (presentation == GameplayPresentation.QUIZ) 0.dp else 1.dp,
                                    color = when (presentation) {
                                        GameplayPresentation.SURVIVAL -> NazoError.copy(
                                            alpha = 0.14f + survivalDanger(livesLeft).intensity * 0.34f
                                        )
                                        GameplayPresentation.SUDDEN_DEATH ->
                                            NazoError.copy(alpha = 0.48f)
                                        GameplayPresentation.CONFIDENCE ->
                                            NazoPrimary.copy(alpha = 0.30f)
                                        GameplayPresentation.BLITZ -> NazoPrimary.copy(alpha = 0.34f)
                                        GameplayPresentation.VERSUS -> NazoPrimary.copy(alpha = 0.26f)
                                        GameplayPresentation.QUIZ -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(24.dp),
                                )
                                .padding(if (landscape) 18.dp else 24.dp)
                        ) {
                            ModeQuestionKicker(
                                presentation = presentation,
                                playerLabel = playerLabel,
                                livesLeft = livesLeft,
                            )
                            graded?.confidenceResponse?.let { response ->
                                response.rating?.let { rating ->
                                    Spacer(Modifier.height(8.dp))
                                    ConfidenceRatingBadge(
                                        rating = rating,
                                        assisted = response.assisted,
                                    )
                                }
                            }
                            Text(
                                text = q.text,
                                style = MaterialTheme.typography.headlineSmall,
                                color = NazoTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            val comboLabel = quizComboLabel(shownCombo)
                            AnimatedVisibility(
                                visible = isCorrect && comboLabel != null,
                                enter = fadeIn(tween(if (motionAllowed) 180 else 0)),
                                exit = fadeOut(tween(if (motionAllowed) 120 else 0)),
                            ) {
                                Column {
                                    Spacer(Modifier.height(14.dp))
                                    ComboPill(
                                        label = comboLabel.orEmpty(),
                                        streak = shownCombo,
                                        motionAllowed = motionAllowed,
                                    )
                                }
                            }
                        }

                    },
                    options = {
                        // Options enter as one stable answer group; individual rows keep
                        // their separate grading choreography after a pick.
                        Column(
                            modifier = Modifier.questionStageEntrance(
                                questionIndex = slot.index,
                                layer = QuestionEntranceLayer.Answers,
                                enabled = playStageEntrance,
                            ),
                        ) {
                            val labels = listOf("A", "B", "C", "D")
                            q.options.forEachIndexed { index, optionText ->
                                // FROZEN selection (see gradedByIndex): the outgoing slide
                                // keeps its pick highlighted instead of un-selecting.
                                val isThisSelected = shownAnswer == optionText
                                val isThisCorrectAnswer = optionText == q.correctAnswer
                                val isTetherAnchor = explanationTetherAnchor(
                                    reveal = reveal,
                                    selected = isThisSelected,
                                    correctAnswer = isThisCorrectAnswer,
                                    timeUp = isTimeUp,
                                )
                                // 50/50 lifeline: eliminated options fade to a ghost and stop
                                // accepting taps — the layout itself never shifts.
                                val isHiddenByHint = hiddenOptions.contains(optionText) && !reveal
                                val hintAlpha by animateFloatAsState(
                                    targetValue = if (isHiddenByHint) 0.22f else 1f,
                                    animationSpec = tween(320),
                                    label = "hintAlpha"
                                )
                                val revealDelay = answerOptionRevealDelayMillis(
                                    selected = isThisSelected,
                                    correctAnswer = isThisCorrectAnswer,
                                )
                                val outcomeEmphasis by animateFloatAsState(
                                    targetValue = answerOptionEmphasis(
                                        reveal = reveal,
                                        selected = isThisSelected,
                                        correctAnswer = isThisCorrectAnswer,
                                    ),
                                    animationSpec = tween(
                                        durationMillis = if (motionAllowed) 180 else 0,
                                        delayMillis = if (motionAllowed && reveal) revealDelay else 0,
                                    ),
                                    label = "answerOutcomeEmphasis",
                                )

                                val bgColor by animateColorAsState(
                                    targetValue = when {
                                        !reveal && isThisSelected -> NazoPrimary.copy(alpha = 0.14f)
                                        !reveal -> NazoSurfaceVariant
                                        isThisCorrectAnswer -> NazoSuccessBg
                                        isThisSelected && !isThisCorrectAnswer -> NazoErrorBg
                                        else -> NazoSurfaceVariant
                                    },
                                    animationSpec = tween(
                                        durationMillis = if (motionAllowed) 220 else 0,
                                        delayMillis = if (motionAllowed && reveal) revealDelay else 0,
                                    ),
                                    label = "optionBg"
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = when {
                                        !reveal && isThisSelected -> NazoPrimary.copy(alpha = 0.72f)
                                        !reveal -> Color.Transparent
                                        isThisCorrectAnswer -> NazoSuccess
                                        isThisSelected && !isThisCorrectAnswer -> NazoError
                                        else -> Color.Transparent
                                    },
                                    animationSpec = tween(
                                        durationMillis = if (motionAllowed) 220 else 0,
                                        delayMillis = if (motionAllowed && reveal) revealDelay else 0,
                                    ),
                                    label = "optionBorder"
                                )

                                PremiumAnswerOption(
                                    reveal = reveal,
                                    isThisCorrectAnswer = isThisCorrectAnswer,
                                    isThisSelected = isThisSelected,
                                    isHiddenByHint = isHiddenByHint,
                                    hintAlpha = hintAlpha * outcomeEmphasis,
                                    revealDelayMillis = revealDelay,
                                    backgroundColor = bgColor,
                                    borderColor = borderColor,
                                    label = labels[index],
                                    text = optionText,
                                    motionAllowed = motionAllowed,
                                    enabled = confidenceStage == ConfidenceQuestionStage.ANSWERING,
                                    onClick = {
                                        if (
                                            selectedAnswer == null &&
                                            graded == null &&
                                            confidenceAnswer == null
                                        ) {
                                            if (confidenceMode) {
                                                val remainingMs = (
                                                    questionDeadlineMs - SystemClock.elapsedRealtime()
                                                ).coerceIn(
                                                    0L,
                                                    secondsPerQuestion * 1_000L,
                                                )
                                                if (remainingMs > 0L) {
                                                    Haptics.light(context)
                                                    val assisted = confidenceCurrentHintUsed ||
                                                        hiddenOptions.isNotEmpty() || letterHint != null
                                                    confidenceAnswer = optionText
                                                    confidenceAnswerAssisted = assisted
                                                    onConfidenceAnswerLocked(
                                                        optionText,
                                                        remainingMs,
                                                        assisted,
                                                    )
                                                }
                                            } else {
                                                gradeAnswer(optionText, rating = null)
                                            }
                                        }
                                    },
                                    tetherContent = if (isTetherAnchor) {
                                        {
                                            TetheredExplanationPanel(
                                                visible = !isBlitz && answerExplanationVisible(answerStage),
                                                animateEntrance = liveAnswerChoreography,
                                                outcomeTitle = outcomeTitle,
                                                outcomeColor = outcomeColor,
                                                tetherColor = if (isTimeUp) NazoSuccess else outcomeColor,
                                                successful = isCorrect && !isTimeUp,
                                                timeUp = isTimeUp,
                                                correctAnswer = q.correctAnswer.takeUnless {
                                                    isCorrect && !isTimeUp
                                                },
                                                explanation = q.explanation,
                                                survivalLivesRemaining = survivalLivesAfterLoss,
                                                animateLifeLoss = liveAnswerChoreography,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                            }
                            AnimatedVisibility(
                                visible = confidenceStage == ConfidenceQuestionStage.RATING,
                                enter = fadeIn(tween(if (motionAllowed) 180 else 0)) +
                                    expandVertically(tween(if (motionAllowed) 220 else 0)),
                                exit = fadeOut(tween(if (motionAllowed) 120 else 0)) +
                                    shrinkVertically(tween(if (motionAllowed) 160 else 0)),
                            ) {
                                Column {
                                    Spacer(Modifier.height(12.dp))
                                    ConfidenceRatingPrompt(
                                        assisted = confidenceAnswerAssisted,
                                        onSelect = { rating ->
                                            confidenceAnswer?.let { answer ->
                                                gradeAnswer(answer, rating)
                                            }
                                        },
                                    )
                                }
                            }
                        }

                    },
                )
            }
            Spacer(Modifier.height(if (landscape) 12.dp else 32.dp))
        }

        AnimatedVisibility(
            visible = stickyActionVisible,
            enter = if (motionAllowed) {
                slideInVertically(tween(220, easing = FastOutSlowInEasing)) { height -> height } +
                    fadeIn(tween(160))
            } else {
                fadeIn(tween(1))
            },
            exit = if (motionAllowed) {
                slideOutVertically(tween(160, easing = FastOutSlowInEasing)) { height -> height } +
                    fadeOut(tween(120))
            } else {
                fadeOut(tween(1))
            },
            label = "stickyQuizAction",
        ) {
            StickyQuizActionZone(
                landscape = landscape,
                label = stickyActionLabel,
                enabled = !advanceInFlight,
                onClick = {
                    Haptics.light(context)
                    advanceFromScrolledQuestion(stickyAnswerCorrect, stickyAnswer)
                },
            )
        }
        }

        NazoQuitDialog(
            visible = quitPauseState.dialogVisible,
            title = "Quit quiz?",
            message = "Your progress in this quiz will be lost.",
            onStay = {
                val pausedMillis = quitPauseState.stay()
                if (pausedMillis > 0L) onTimerResumed(pausedMillis)
            },
            onHideForQuit = { quitPauseState.hideForQuit() },
            onQuit = onCloseClick,
        )
    }
}

@Composable
private fun TimerUrgencyField(
    urgency: QuizTimerUrgency,
    motionAllowed: Boolean,
) {
    if (urgency == QuizTimerUrgency.Calm) return

    val pulse = if (motionAllowed && urgency == QuizTimerUrgency.Critical) {
        val transition = rememberInfiniteTransition(label = "quizTimerUrgency")
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(620, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "quizTimerUrgencyPulse",
        ).value
    } else {
        1f
    }
    val baseAlpha = when (urgency) {
        QuizTimerUrgency.Calm -> 0f
        QuizTimerUrgency.Watch -> 0.08f
        QuizTimerUrgency.Critical -> 0.10f + 0.08f * pulse
        QuizTimerUrgency.Expired -> 0.17f
    }
    val edgeWidth = when (urgency) {
        QuizTimerUrgency.Calm -> 0.dp
        QuizTimerUrgency.Watch -> 14.dp
        QuizTimerUrgency.Critical -> (18 + 8 * pulse).dp
        QuizTimerUrgency.Expired -> 24.dp
    }
    val bracketLength = when (urgency) {
        QuizTimerUrgency.Calm -> 0.dp
        QuizTimerUrgency.Watch -> 18.dp
        QuizTimerUrgency.Critical -> 24.dp
        QuizTimerUrgency.Expired -> 30.dp
    }
    val bracketStroke = when (urgency) {
        QuizTimerUrgency.Calm -> 0.dp
        QuizTimerUrgency.Watch -> 1.dp
        QuizTimerUrgency.Critical -> 2.dp
        QuizTimerUrgency.Expired -> 3.dp
    }

    Canvas(Modifier.fillMaxSize()) {
        val edgePx = edgeWidth.toPx().coerceAtLeast(1f)
        val glow = NazoError.copy(alpha = baseAlpha)
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(glow, Color.Transparent),
                startX = 0f,
                endX = edgePx,
            ),
            size = Size(edgePx, size.height),
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, glow),
                startX = size.width - edgePx,
                endX = size.width,
            ),
            topLeft = Offset(size.width - edgePx, 0f),
            size = Size(edgePx, size.height),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(glow, Color.Transparent),
                startY = 0f,
                endY = edgePx,
            ),
            size = Size(size.width, edgePx),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, glow),
                startY = size.height - edgePx,
                endY = size.height,
            ),
            topLeft = Offset(0f, size.height - edgePx),
            size = Size(size.width, edgePx),
        )

        // Corner brackets grow and thicken as time runs down, so urgency is
        // still legible without color and remains clear when motion is removed.
        val inset = 4.dp.toPx()
        val length = bracketLength.toPx()
        val stroke = bracketStroke.toPx()
        val bracketColor = NazoError.copy(alpha = (baseAlpha * 3.2f).coerceAtMost(0.72f))
        listOf(
            Triple(Offset(inset, inset), Offset(inset + length, inset), Offset(inset, inset + length)),
            Triple(
                Offset(size.width - inset, inset),
                Offset(size.width - inset - length, inset),
                Offset(size.width - inset, inset + length),
            ),
            Triple(
                Offset(inset, size.height - inset),
                Offset(inset + length, size.height - inset),
                Offset(inset, size.height - inset - length),
            ),
            Triple(
                Offset(size.width - inset, size.height - inset),
                Offset(size.width - inset - length, size.height - inset),
                Offset(size.width - inset, size.height - inset - length),
            ),
        ).forEach { (corner, horizontal, vertical) ->
            drawLine(bracketColor, corner, horizontal, stroke, StrokeCap.Round)
            drawLine(bracketColor, corner, vertical, stroke, StrokeCap.Round)
        }
    }
}

@Composable
private fun CountdownDisc(
    seconds: Int,
    timeUp: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val urgency = quizTimerUrgency(
        seconds = seconds,
        timerRunning = true,
        timeUp = timeUp,
    )
    val urgent = urgency != QuizTimerUrgency.Calm
    val timerColor by animateColorAsState(
        targetValue = if (urgent) NazoError else NazoPrimary,
        animationSpec = tween(400),
        label = "countdownDiscColor",
    )
    val timerBackground by animateColorAsState(
        targetValue = if (urgent) NazoErrorBg else NazoSurface,
        animationSpec = tween(400),
        label = "countdownDiscBackground",
    )
    val ringWidth = when (urgency) {
        QuizTimerUrgency.Calm -> 0.dp
        QuizTimerUrgency.Watch -> 1.dp
        QuizTimerUrgency.Critical -> 2.dp
        QuizTimerUrgency.Expired -> 3.dp
    }
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(timerBackground)
            .then(
                if (urgency != QuizTimerUrgency.Calm) {
                    Modifier.border(ringWidth, timerColor, CircleShape)
                } else {
                    Modifier
                }
            )
            .semantics {
                contentDescription = when (urgency) {
                    QuizTimerUrgency.Calm -> "Timer, $seconds seconds remaining"
                    QuizTimerUrgency.Watch -> "Timer, $seconds seconds remaining, running low"
                    QuizTimerUrgency.Critical -> "Timer, $seconds seconds remaining, urgent"
                    QuizTimerUrgency.Expired -> "Timer expired"
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = seconds,
            transitionSpec = {
                if (targetState < initialState) {
                    (slideInVertically { height -> height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> -height } + fadeOut())
                } else {
                    (slideInVertically { height -> -height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> height } + fadeOut())
                }.using(SizeTransform(clip = false))
            },
            label = "countdownDiscNumber",
        ) { sec ->
            Text(
                text = sec.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = timerColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SurvivalStatusPanel(
    livesLeft: Int,
    seconds: Int,
    motionAllowed: Boolean,
    suddenDeath: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val danger = survivalDanger(livesLeft)
    val pulseScale = if (motionAllowed && danger.intensity >= 0.7f) {
        val transition = rememberInfiniteTransition(label = "survivalStatus")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.012f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "survivalStatusPulse",
        ).value
    } else {
        1f
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        NazoError.copy(alpha = 0.05f + danger.intensity * 0.09f),
                        NazoSurface,
                    )
                )
            )
            .border(
                1.dp,
                NazoError.copy(alpha = 0.16f + danger.intensity * 0.38f),
                RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (suddenDeath) "SUDDEN DEATH" else "SURVIVAL",
                style = MaterialTheme.typography.labelSmall,
                color = NazoError,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp,
            )
            Text(
                text = if (suddenDeath) {
                    if (livesLeft > 0) "One mistake ends the run • 2× XP" else "Run over"
                } else {
                    survivalDangerLabel(livesLeft)
                },
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                fontWeight = if (livesLeft <= 1) FontWeight.Bold else FontWeight.Normal,
            )
        }
        val maximumLives = if (suddenDeath) 1 else 3
        Row(
            modifier = Modifier.semantics {
                contentDescription = "${livesLeft.coerceIn(0, maximumLives)} lives remaining"
            },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(maximumLives) { index ->
                val alive = index < livesLeft
                AnimatedContent(
                    targetState = alive,
                    modifier = Modifier.size(20.dp),
                    transitionSpec = {
                        if (!motionAllowed) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else if (!targetState) {
                            (
                                fadeIn(tween(140, delayMillis = 260)) togetherWith
                                    (fadeOut(tween(220)) + slideOutVertically(
                                        tween(SurvivalHeartVacateDurationMs)
                                    ) { height -> height * 2 })
                            ).using(SizeTransform(clip = false))
                        } else {
                            (
                                (fadeIn(tween(180)) +
                                    scaleIn(tween(240), initialScale = 0.78f)) togetherWith
                                    fadeOut(tween(100))
                            ).using(SizeTransform(clip = false))
                        }
                    },
                    label = "survivalHeartState_$index",
                ) { isAlive ->
                    Icon(
                        imageVector = if (isAlive) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Filled.FavoriteBorder
                        },
                        contentDescription = null,
                        tint = if (isAlive) {
                            NazoError
                        } else {
                            NazoTextSecondary.copy(alpha = 0.32f)
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        CountdownDisc(seconds = seconds)
    }
}

@Composable
private fun ConfidenceStatusPanel(
    score: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.PsychologyAlt,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CONFIDENCE MODE",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp,
            )
            Text(
                text = "Correctness stays hidden until you rate it",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Text(
            text = "$score correct",
            style = MaterialTheme.typography.labelMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BlitzStatusPanel(
    seconds: Int,
    score: Int,
    questionNumber: Int,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier,
) {
    val urgency = blitzUrgency(seconds)
    val urgencyColor = if (
        urgency == BlitzUrgency.PRESSURE ||
        urgency == BlitzUrgency.FINAL_SECONDS ||
        urgency == BlitzUrgency.TIME_UP
    ) NazoError else NazoPrimary
    val pulseScale = if (motionAllowed && urgency == BlitzUrgency.FINAL_SECONDS) {
        val transition = rememberInfiniteTransition(label = "blitzClock")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.018f,
            animationSpec = infiniteRepeatable(
                animation = tween(430, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "blitzClockPulse",
        ).value
    } else {
        1f
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .border(1.dp, urgencyColor.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = urgencyColor,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (urgency) {
                        BlitzUrgency.CRUISING -> "BLITZ CLOCK"
                        BlitzUrgency.PRESSURE -> "PRESSURE ZONE"
                        BlitzUrgency.FINAL_SECONDS -> "FINAL PUSH"
                        BlitzUrgency.TIME_UP -> "TIME"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = urgencyColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )
                AnimatedContent(
                    targetState = blitzClockText(seconds),
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(100))) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut(tween(100)))
                    },
                    label = "blitzHeroClock",
                ) { clock ->
                    Text(
                        text = clock,
                        style = MaterialTheme.typography.headlineMedium,
                        color = urgencyColor,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.titleLarge,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "CORRECT • Q$questionNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        val litSegments = ((seconds.coerceIn(0, 60) + 4) / 5).coerceIn(0, 12)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(12) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (index < litSegments) urgencyColor
                            else NazoTextSecondary.copy(alpha = 0.14f)
                        )
                )
            }
        }
    }
}

@Composable
private fun VersusTurnPanel(
    activePlayer: String,
    seconds: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VersusPlayerTurnCard(
            label = "P1",
            active = activePlayer == "P1",
            modifier = Modifier.weight(1f),
        )
        Column(
            modifier = Modifier.padding(horizontal = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "VS",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(3.dp))
            CountdownDisc(seconds = seconds)
        }
        VersusPlayerTurnCard(
            label = "P2",
            active = activePlayer == "P2",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun VersusPlayerTurnCard(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) NazoPrimary.copy(alpha = 0.14f) else NazoBackground.copy(alpha = 0.72f))
            .border(
                1.dp,
                if (active) NazoPrimary.copy(alpha = 0.48f) else Color.Transparent,
                RoundedCornerShape(14.dp),
            )
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (active) NazoPrimary else NazoTextSecondary,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = if (active) "YOUR TURN" else "WAITING",
            style = MaterialTheme.typography.labelSmall,
            color = if (active) NazoPrimary else NazoTextSecondary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ConfidenceRatingPrompt(
    assisted: Boolean,
    onSelect: (ConfidenceRating) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoPrimary.copy(alpha = 0.08f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Text(
            text = "How sure were you?",
            style = MaterialTheme.typography.titleSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = if (assisted) {
                "Rate before the reveal • this answer will be marked assisted"
            } else {
                "Rate before the reveal — your score will not change"
            },
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ConfidenceRating.entries.forEach { rating ->
                val icon = when (rating) {
                    ConfidenceRating.GUESSING -> Icons.Filled.Casino
                    ConfidenceRating.PRETTY_SURE -> Icons.Filled.PsychologyAlt
                    ConfidenceRating.CERTAIN -> Icons.Filled.Verified
                }
                val interaction = remember(rating) { MutableInteractionSource() }
                val shape = rememberNazoRoundedCornerMorphShape(
                    interactionSource = interaction,
                    restingCorner = 14.dp,
                    pressedCorner = 7.dp,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(NazoSurface, shape)
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                        ) { onSelect(rating) }
                        .padding(horizontal = 5.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = NazoPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = rating.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfidenceRatingBadge(
    rating: ConfidenceRating,
    assisted: Boolean,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(NazoPrimary.copy(alpha = 0.10f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.PsychologyAlt,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = buildString {
                append("RATED ${rating.shortLabel}")
                if (assisted) append(" • ASSISTED")
            },
            style = MaterialTheme.typography.labelSmall,
            color = NazoPrimary,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
private fun ModeQuestionKicker(
    presentation: GameplayPresentation,
    playerLabel: String?,
    livesLeft: Int,
) {
    if (presentation == GameplayPresentation.QUIZ) return
    val (icon, text) = when (presentation) {
        GameplayPresentation.SURVIVAL -> Icons.Filled.Whatshot to
            if (livesLeft <= 1) "LAST LIFE • STAY ALIVE" else "STAY ALIVE"
        GameplayPresentation.SUDDEN_DEATH -> Icons.Filled.HeartBroken to
            "ONE LIFE • NO HINTS • 2× XP"
        GameplayPresentation.CONFIDENCE -> Icons.Filled.PsychologyAlt to
            "ANSWER • RATE • REVEAL"
        GameplayPresentation.BLITZ -> Icons.Filled.Bolt to "QUICK READ • KEEP MOVING"
        GameplayPresentation.VERSUS -> Icons.Filled.Groups to
            "${playerLabel.orEmpty()} • LOCK IN YOUR ANSWER"
        GameplayPresentation.QUIZ -> return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = NazoPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = NazoPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
        )
    }
    Spacer(Modifier.height(10.dp))
}

/**
 * Question / options layout for one quiz question.
 *
 * Portrait keeps the original single column: question, then the answer stack
 * with its tethered explanation.
 *
 * Landscape splits into two panes — question on the left and the answer stack
 * with its tethered explanation on the right. Each pane scrolls independently
 * so a long question can never push the answers off-screen. The final action is
 * reserved outside both scrollers by [StickyQuizActionZone].
 */
@Composable
private fun TwoPaneQuizBody(
    landscape: Boolean,
    question: @Composable () -> Unit,
    options: @Composable () -> Unit,
) {
    if (!landscape) {
        Column {
            question()
            Spacer(Modifier.height(24.dp))
            options()
        }
        return
    }

    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
        ) {
            question()
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
        ) {
            options()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StickyQuizActionZone(
    landscape: Boolean,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Landscape's sheet belongs to the answer pane itself; keep both
            // its left edge and right inset aligned with that pane. Portrait
            // retains the edge-to-edge bottom surface.
            .then(if (landscape) Modifier.padding(horizontal = 20.dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (landscape) {
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
        }
        Surface(
            modifier = if (landscape) Modifier.weight(1f) else Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = NazoBackground,
            shadowElevation = 10.dp,
        ) {
            NazoPrimaryButton(
                onClick = onClick,
                enabled = enabled,
                modifier = Modifier
                    .padding(
                        horizontal = if (landscape) 8.dp else 20.dp,
                        vertical = 8.dp,
                    )
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = label,
                    color = NazoOnPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PremiumQuizProgress(
    progress: Float,
    milestones: List<QuizProgressMilestone> = emptyList(),
    color: Color,
    trackColor: Color,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier,
    animationDurationMs: Int = 420,
) {
    val target = progress.coerceIn(0f, 1f)
    val displayed by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = if (motionAllowed) animationDurationMs else 0,
            easing = FastOutSlowInEasing,
        ),
        label = "premiumQuizProgress",
    )
    // The waveform travels forever while this small gameplay composable is on
    // screen, but its endpoint does not move: only [displayed] can advance quiz
    // progress. Restart is seamless because phase 1 is identical to phase 0.
    // Do not even create the infinite transition under Remove animations.
    val wavePhase = if (motionAllowed) {
        val transition = rememberInfiniteTransition(label = "quizProgressWave")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(QuizProgressWavePeriodMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "quizProgressWavePhase",
        )
    } else {
        null
    }
    // Keep the existing bounded cap bloom as separate update feedback. It runs
    // once per progress target while the wave itself continues underneath.
    val progressPulse = remember { Animatable(0f) }
    LaunchedEffect(target, motionAllowed) {
        if (!motionAllowed || target <= 0f) {
            progressPulse.snapTo(0f)
            return@LaunchedEffect
        }
        progressPulse.snapTo(0f)
        progressPulse.animateTo(
            1f,
            animationSpec = tween(520, easing = FastOutSlowInEasing),
        )
    }

    BoxWithConstraints(modifier = modifier.height(38.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .align(Alignment.Center)
        ) {
        val strokeWidth = 4.dp.toPx()
        val amplitude = 3.dp.toPx().coerceAtMost((size.height - strokeWidth) / 2f)
        val wavelength = 20.dp.toPx()
        val centerY = size.height / 2f
        val startX = strokeWidth / 2f
        val usableWidth = (size.width - strokeWidth).coerceAtLeast(0f)
        val endX = startX + usableWidth * displayed.coerceIn(0f, 1f)
        val phaseFraction = wavePhase?.value ?: 0f

        // Material Expressive's inactive rail stays calm while the completed
        // portion carries the waveform, like a music-player progress indicator.
        // A small token gap keeps the wave cap distinct from the remaining rail.
        val trackEndX = (size.width - startX).coerceAtLeast(startX)
        val trackStartX = if (endX <= startX) {
            startX
        } else {
            (endX + strokeWidth * 1.5f).coerceAtMost(trackEndX)
        }
        if (trackStartX < trackEndX) {
            drawLine(
                color = trackColor,
                start = Offset(trackStartX, centerY),
                end = Offset(trackEndX, centerY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }

        if (endX > startX) {
            val path = Path()
            val sampleStep = 2.dp.toPx().coerceAtLeast(1f)
            var x = startX
            var endY = centerY
            while (x <= endX) {
                val y = centerY + amplitude * quizProgressWaveOffset(
                    position = x - startX,
                    wavelength = wavelength,
                    phaseFraction = phaseFraction,
                )
                if (x == startX) path.moveTo(x, y) else path.lineTo(x, y)
                endY = y
                x += sampleStep
            }
            // Always terminate exactly at the animated progress value rather
            // than one sample before it; the round cap then advances smoothly.
            endY = centerY + amplitude * quizProgressWaveOffset(
                position = endX - startX,
                wavelength = wavelength,
                phaseFraction = phaseFraction,
            )
            path.lineTo(endX, endY)

            val pulseEnvelope = sin(
                progressPulse.value.coerceIn(0f, 1f) * PI.toFloat()
            ).coerceAtLeast(0f)
            if (pulseEnvelope > 0f) {
                drawCircle(
                    color = color.copy(alpha = 0.14f * pulseEnvelope),
                    radius = strokeWidth * (1.2f + 0.5f * pulseEnvelope),
                    center = Offset(endX, endY),
                )
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        }

        // Structural waypoints stay underneath earned combo fires. That lets a
        // 10× marker take over the finish point after a perfect Boss answer,
        // while the Boss bolt remains visible right up until that answer lands.
        milestones.sortedBy { if (it.kind == QuizProgressMilestoneKind.Combo) 1 else 0 }
            .forEach { milestone ->
                val markerSize = when (milestone.kind) {
                    QuizProgressMilestoneKind.Combo -> when {
                        milestone.comboStreak >= 10 -> 31.dp
                        milestone.comboStreak >= 6 -> 24.dp
                        else -> 18.dp
                    }
                    QuizProgressMilestoneKind.Halfway -> 17.dp
                    QuizProgressMilestoneKind.Final -> 17.dp
                    QuizProgressMilestoneKind.Boss -> 21.dp
                }
                key(milestone.kind, milestone.fraction, milestone.comboStreak) {
                    QuizProgressMilestoneMarker(
                        milestone = milestone,
                        reached = milestone.fraction <= displayed + 0.001f,
                        pathColor = color,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(
                                x = (maxWidth - markerSize) *
                                    milestone.fraction.coerceIn(0f, 1f)
                            )
                            .size(markerSize),
                    )
                }
            }
    }
}

private data class ComboFlamePalette(
    val outer: Color,
    val inner: Color,
    val core: Color,
)

private fun comboFlamePalette(streak: Int): ComboFlamePalette = when (quizComboTier(streak)) {
    QuizComboTier.Spark -> ComboFlamePalette(
        outer = Color(0xFFFF8A35),
        inner = Color(0xFFFFC857),
        core = Color(0xFFFFF0A6),
    )
    QuizComboTier.Blaze -> ComboFlamePalette(
        outer = Color(0xFFFF6538),
        inner = Color(0xFFFFA93A),
        core = Color(0xFFFFE27A),
    )
    QuizComboTier.Inferno -> ComboFlamePalette(
        outer = Color(0xFFEF3E36),
        inner = Color(0xFFFF6D32),
        core = Color(0xFFFFD84D),
    )
    QuizComboTier.Super -> ComboFlamePalette(
        outer = Color(0xFF8B5CFF),
        inner = Color(0xFFFF3F8E),
        core = Color(0xFFFFF7D6),
    )
}

/** One layered flame whose silhouette, core, and glow flicker without moving layout. */
@Composable
private fun BurningComboFlame(
    streak: Int,
    phase: Float,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = comboFlamePalette(streak)
    val heat = quizComboHeat(streak)
    Canvas(modifier) {
        val resolvedPhase = if (motionAllowed) {
            (phase + streak * 0.071f) % 1f
        } else {
            0.18f
        }
        val primaryWave = sin(resolvedPhase * 2f * PI.toFloat())
        val secondaryWave = sin((resolvedPhase * 4f + 0.23f) * PI.toFloat())
        val centerX = size.width / 2f
        val bottomY = size.height * 0.95f
        val sway = primaryWave * size.width * (0.025f + heat * 0.035f)
        val topY = size.height * (0.05f - secondaryWave * (0.015f + heat * 0.01f))
        val glowPulse = 0.72f + (primaryWave + 1f) * 0.08f + heat * 0.12f

        drawCircle(
            color = palette.outer.copy(alpha = 0.16f + heat * 0.16f),
            radius = size.minDimension * (0.42f + glowPulse * 0.08f),
            center = Offset(centerX, size.height * 0.58f),
        )
        drawCircle(
            color = palette.inner.copy(alpha = 0.1f + heat * 0.1f),
            radius = size.minDimension * (0.31f + glowPulse * 0.05f),
            center = Offset(centerX, size.height * 0.57f),
        )

        val outerFlame = Path().apply {
            moveTo(centerX, bottomY)
            cubicTo(
                size.width * 0.12f,
                size.height * 0.84f,
                size.width * 0.14f,
                size.height * 0.6f,
                centerX - size.width * 0.08f,
                size.height * 0.39f,
            )
            cubicTo(
                centerX - size.width * 0.02f,
                size.height * 0.27f,
                centerX - size.width * 0.13f,
                size.height * 0.18f,
                centerX + sway,
                topY,
            )
            cubicTo(
                centerX + size.width * 0.22f,
                size.height * 0.22f,
                size.width * 0.88f,
                size.height * 0.45f,
                size.width * 0.82f,
                size.height * 0.69f,
            )
            cubicTo(
                size.width * 0.79f,
                size.height * 0.86f,
                size.width * 0.66f,
                bottomY,
                centerX,
                bottomY,
            )
            close()
        }
        drawPath(outerFlame, palette.outer.copy(alpha = glowPulse.coerceIn(0f, 1f)))

        val innerFlame = Path().apply {
            moveTo(centerX, size.height * 0.9f)
            cubicTo(
                size.width * 0.31f,
                size.height * 0.78f,
                size.width * 0.34f,
                size.height * 0.59f,
                centerX + sway * 0.45f,
                size.height * (0.31f - secondaryWave * 0.012f),
            )
            cubicTo(
                size.width * 0.7f,
                size.height * 0.53f,
                size.width * 0.72f,
                size.height * 0.78f,
                centerX,
                size.height * 0.9f,
            )
            close()
        }
        drawPath(innerFlame, palette.inner)

        val coreFlame = Path().apply {
            moveTo(centerX, size.height * 0.84f)
            cubicTo(
                size.width * 0.42f,
                size.height * 0.75f,
                size.width * 0.44f,
                size.height * 0.64f,
                centerX + sway * 0.2f,
                size.height * 0.49f,
            )
            cubicTo(
                size.width * 0.6f,
                size.height * 0.64f,
                size.width * 0.61f,
                size.height * 0.77f,
                centerX,
                size.height * 0.84f,
            )
            close()
        }
        drawPath(
            coreFlame,
            palette.core.copy(alpha = (0.82f + glowPulse * 0.14f).coerceIn(0f, 1f)),
        )
    }
}

@Composable
private fun QuizProgressMilestoneMarker(
    milestone: QuizProgressMilestone,
    reached: Boolean,
    pathColor: Color,
    modifier: Modifier = Modifier,
) {
    val label = when (milestone.kind) {
        QuizProgressMilestoneKind.Combo -> "${milestone.comboStreak}× combo flame"
        QuizProgressMilestoneKind.Halfway -> "Halfway point"
        QuizProgressMilestoneKind.Final -> "Final question"
        QuizProgressMilestoneKind.Boss -> "Boss finish"
    }
    Box(
        modifier = modifier.semantics {
            contentDescription = "$label, ${if (reached) "reached" else "ahead"}"
        },
        contentAlignment = Alignment.Center,
    ) {
        if (milestone.kind == QuizProgressMilestoneKind.Combo) {
            val palette = comboFlamePalette(milestone.comboStreak)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(palette.outer)
                    .border(
                        width = if (milestone.comboStreak >= 6) 2.dp else 1.dp,
                        color = palette.core.copy(alpha = 0.92f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Whatshot,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier.size(
                        when {
                            milestone.comboStreak >= 10 -> 17.dp
                            milestone.comboStreak >= 6 -> 13.dp
                            else -> 9.dp
                        }
                    ),
                )
            }
        } else {
            val markerColor = when (milestone.kind) {
                QuizProgressMilestoneKind.Halfway -> pathColor
                QuizProgressMilestoneKind.Final -> Color(0xFF58D7B3)
                QuizProgressMilestoneKind.Boss -> Color(0xFFE28CFF)
                QuizProgressMilestoneKind.Combo -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        if (reached) markerColor
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                    )
                    .border(
                        width = if (milestone.kind == QuizProgressMilestoneKind.Boss) 2.dp else 1.dp,
                        color = markerColor.copy(alpha = if (reached) 1f else 0.72f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when (milestone.kind) {
                    QuizProgressMilestoneKind.Halfway -> Text(
                        text = "½",
                        color = if (reached) Color.Black.copy(alpha = 0.78f) else markerColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                    )
                    QuizProgressMilestoneKind.Final -> Text(
                        text = "F",
                        color = if (reached) Color.Black.copy(alpha = 0.78f) else markerColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                    )
                    QuizProgressMilestoneKind.Boss -> Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (reached) Color.Black.copy(alpha = 0.76f) else markerColor,
                        modifier = Modifier.size(13.dp),
                    )
                    QuizProgressMilestoneKind.Combo -> Unit
                }
            }
        }
    }
}

@Composable
private fun ComboPill(
    label: String,
    streak: Int,
    motionAllowed: Boolean,
) {
    val tier = quizComboTier(streak)
    val heat = quizComboHeat(streak)
    val palette = comboFlamePalette(streak)
    val phase = if (motionAllowed) {
        val transition = rememberInfiniteTransition(label = "comboFlame")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (1_300 - heat * 450).roundToInt(),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "comboFlamePhase",
        ).value
    } else {
        0.18f
    }
    val edgePulse = 0.68f +
        (sin(phase * 2f * PI.toFloat()) + 1f) * (0.08f + heat * 0.04f)

    Box(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val corner = CornerRadius(size.height / 2f, size.height / 2f)
            val glowWidth = (4f + heat * 3f).dp.toPx()
            drawRoundRect(
                color = palette.outer.copy(alpha = 0.12f + heat * 0.12f),
                cornerRadius = corner,
                style = Stroke(width = glowWidth),
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(palette.outer, palette.inner, palette.core, palette.outer)
                ),
                cornerRadius = corner,
                style = Stroke(width = (1.4f + heat * 1.2f).dp.toPx()),
                alpha = edgePulse.coerceIn(0f, 1f),
            )
            if (motionAllowed) {
                val emberCount = 3 + (heat * 4).roundToInt()
                repeat(emberCount) { index ->
                    val emberPhase = (phase + index.toFloat() / emberCount) % 1f
                    val x = size.width * emberPhase
                    val wave = sin((emberPhase * 2f + index * 0.37f) * PI.toFloat())
                    val y = if (index % 2 == 0) {
                        (1.5f + wave * 0.8f).dp.toPx()
                    } else {
                        size.height - (1.5f + wave * 0.8f).dp.toPx()
                    }
                    drawCircle(
                        color = (if (index % 3 == 0) palette.core else palette.inner)
                            .copy(alpha = 0.55f + heat * 0.3f),
                        radius = (1.1f + heat * 1.2f).dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .padding(2.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            palette.outer.copy(alpha = 0.13f + heat * 0.06f),
                            NazoSurface.copy(alpha = 0.98f),
                            palette.inner.copy(alpha = 0.1f + heat * 0.07f),
                        )
                    )
                )
                .padding(
                    horizontal = (12f + 3f * heat).dp,
                    vertical = (6f + 2f * heat).dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BurningComboFlame(
                streak = streak,
                phase = phase,
                motionAllowed = motionAllowed,
                modifier = Modifier.size(
                    when (tier) {
                        QuizComboTier.Spark -> 25.dp
                        QuizComboTier.Blaze -> 28.dp
                        QuizComboTier.Inferno -> 31.dp
                        QuizComboTier.Super -> 35.dp
                    }
                ),
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = if (tier == QuizComboTier.Super) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.labelLarge
                    },
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (0.8f + 0.3f * heat).sp,
                )
                Text(
                    text = quizComboCallout(streak),
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (1f + 0.4f * heat).sp,
                )
            }
        }
    }
}

@Composable
private fun TetheredExplanationPanel(
    visible: Boolean,
    animateEntrance: Boolean,
    outcomeTitle: String,
    outcomeColor: Color,
    tetherColor: Color,
    successful: Boolean,
    timeUp: Boolean,
    correctAnswer: String?,
    explanation: String,
    survivalLivesRemaining: Int?,
    animateLifeLoss: Boolean,
) {
    AnimatedVisibility(
        visible = visible,
        enter = if (animateEntrance) {
            expandVertically(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(180))
        } else {
            fadeIn(tween(0))
        },
        exit = if (animateEntrance) {
            shrinkVertically(tween(160)) + fadeOut(tween(120))
        } else {
            fadeOut(tween(0))
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // The short stem shares the picked option's left text axis. Because
            // it lives in the same option Column, there is no detached overlay,
            // coordinate guessing, or end-of-animation hand-off.
            Box(
                modifier = Modifier
                    .padding(start = 34.dp)
                    .width(2.dp)
                    .height(10.dp)
                    .background(tetherColor.copy(alpha = 0.62f)),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            0f to tetherColor.copy(alpha = 0.12f),
                            0.45f to NazoSurface,
                            1f to NazoSurface,
                        )
                    )
                    .border(
                        1.dp,
                        tetherColor.copy(alpha = 0.28f),
                        RoundedCornerShape(20.dp),
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when {
                            timeUp -> Icons.Filled.Schedule
                            successful -> Icons.Filled.Check
                            else -> Icons.Filled.Close
                        },
                        contentDescription = null,
                        tint = outcomeColor,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = outcomeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = outcomeColor,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "EXPLANATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoTextSecondary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                }
                if (survivalLivesRemaining != null) {
                    Spacer(Modifier.height(10.dp))
                    SurvivalLifeLossOutcome(
                        livesRemaining = survivalLivesRemaining,
                        animateEntrance = animateLifeLoss,
                    )
                }
                if (correctAnswer != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Correct answer · $correctAnswer",
                        style = MaterialTheme.typography.labelLarge,
                        color = NazoSuccess,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun SurvivalLifeLossOutcome(
    livesRemaining: Int,
    animateEntrance: Boolean,
) {
    val remaining = livesRemaining.coerceIn(0, 3)
    val transfer = remember(remaining) {
        Animatable(if (animateEntrance) 0f else 1f)
    }
    LaunchedEffect(remaining, animateEntrance) {
        if (!animateEntrance) {
            transfer.snapTo(1f)
            return@LaunchedEffect
        }
        transfer.snapTo(0f)
        transfer.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                SurvivalHeartSettleDurationMs,
                easing = FastOutSlowInEasing,
            ),
        )
    }
    val density = LocalDensity.current
    val progress = transfer.value
    val travelPx = with(density) { 24.dp.toPx() }
    val label = survivalLifeLossLabel(remaining)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NazoError.copy(alpha = 0.08f))
            .border(1.dp, NazoError.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
            .semantics { contentDescription = label.lowercase() }
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = NazoError,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    alpha = progress
                    translationY = -travelPx * (1f - progress)
                    rotationZ = -12f * (1f - progress)
                    val heartScale = 1f + 0.28f * (1f - progress)
                    scaleX = heartScale
                    scaleY = heartScale
                },
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall,
            color = NazoError,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "$remaining/3",
            style = MaterialTheme.typography.labelMedium,
            color = NazoTextSecondary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PremiumAnswerOption(
    reveal: Boolean,
    isThisCorrectAnswer: Boolean,
    isThisSelected: Boolean,
    isHiddenByHint: Boolean,
    hintAlpha: Float,
    revealDelayMillis: Int,
    backgroundColor: Color,
    borderColor: Color,
    label: String,
    text: String,
    motionAllowed: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    tetherContent: (@Composable () -> Unit)? = null,
) {
    val feedback = remember { Animatable(1f) }
    LaunchedEffect(reveal, isThisSelected, isThisCorrectAnswer, motionAllowed) {
        if (!reveal || !isThisSelected) {
            feedback.snapTo(1f)
            return@LaunchedEffect
        }
        if (!motionAllowed) {
            feedback.snapTo(1f)
            return@LaunchedEffect
        }
        feedback.snapTo(0f)
        feedback.animateTo(
            1f,
            animationSpec = tween(AnswerFeedbackDurationMs, easing = FastOutSlowInEasing),
        )
    }

    val density = LocalDensity.current
    val progress = feedback.value
    val correctSelected = reveal && isThisSelected && isThisCorrectAnswer
    val wrongSelected = reveal && isThisSelected && !isThisCorrectAnswer
    val shakePx = with(density) { 8.dp.toPx() } *
        if (wrongSelected) wrongAnswerShakeOffset(progress) else 0f
    val pulseScale = if (correctSelected) correctAnswerPulseScale(progress) else 1f
    val halo = if (correctSelected) {
        sin(progress.coerceIn(0f, 1f) * PI.toFloat()).coerceAtLeast(0f)
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .alpha(hintAlpha),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = shakePx
                    scaleX = pulseScale
                    scaleY = pulseScale
                },
        ) {
            if (correctSelected) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = halo * 0.34f
                            val expansion = 1f + halo * 0.055f
                            scaleX = expansion
                            scaleY = expansion
                        }
                ) {
                    drawRoundRect(
                        color = NazoSuccess,
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(backgroundColor)
                    .border(
                        if (reveal && isThisSelected) 1.5.dp else 1.dp,
                        borderColor,
                        RoundedCornerShape(50),
                    )
                    .clickable(
                        enabled = enabled && !reveal && !isHiddenByHint,
                        onClick = onClick,
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OptionCircle(
                    reveal = reveal,
                    isThisCorrectAnswer = isThisCorrectAnswer,
                    isThisSelected = isThisSelected,
                    revealDelayMillis = if (motionAllowed) revealDelayMillis else 0,
                    label = label,
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (reveal && (isThisCorrectAnswer || isThisSelected)) {
                        borderColor
                    } else {
                        NazoTextPrimary
                    },
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        tetherContent?.invoke()
    }
}

@Composable
private fun OptionCircle(
    reveal: Boolean,
    isThisCorrectAnswer: Boolean,
    isThisSelected: Boolean,
    revealDelayMillis: Int,
    label: String,
) {
    // Also updated inner circle colors to match the dynamic theme variables perfectly
    val circleColor = animateColorAsState(
        targetValue = when {
            !reveal -> NazoBackground
            isThisCorrectAnswer -> NazoSuccess
            isThisSelected && !isThisCorrectAnswer -> NazoError
            else -> NazoBackground
        },
        animationSpec = tween(220, delayMillis = if (reveal) revealDelayMillis else 0),
        label = "optionCircle"
    ).value

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(circleColor),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = !(reveal && (isThisCorrectAnswer || isThisSelected)),
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(160, delayMillis = revealDelayMillis))
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = NazoTextSecondary, fontWeight = FontWeight.Bold)
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = reveal && isThisCorrectAnswer,
            enter = fadeIn(tween(240, delayMillis = revealDelayMillis)),
            exit = fadeOut(tween(120))
        ) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = reveal && isThisSelected && !isThisCorrectAnswer,
            enter = fadeIn(tween(240, delayMillis = revealDelayMillis)),
            exit = fadeOut(tween(120))
        ) {
            Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}
