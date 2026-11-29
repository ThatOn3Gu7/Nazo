package quiz.thaton3app.nazo.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PsychologyAlt
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import quiz.thaton3app.nazo.data.DailyLearningActivity
import quiz.thaton3app.nazo.data.WeeklyLearningRecap
import quiz.thaton3app.nazo.data.WeeklyTopicSummary
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoStatsCardBg
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal fun weeklyAccuracyChangeLabel(recap: WeeklyLearningRecap): String = when {
    recap.answered <= 0 -> "No comparison this week"
    recap.previousAnswered <= 0 -> "First weekly baseline"
    (recap.accuracyChangePercent ?: 0) > 0 ->
        "+${recap.accuracyChangePercent}% vs previous 7 days"
    (recap.accuracyChangePercent ?: 0) < 0 ->
        "${recap.accuracyChangePercent}% vs previous 7 days"
    else -> "Steady vs previous 7 days"
}

@Composable
fun WeeklyLearningRecapScreen(
    recap: WeeklyLearningRecap,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onStartNextStep: (String) -> Unit = {},
) {
    val reduceMotion = rememberSystemReduceMotion()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
        ) {
            item {
                WeeklyRecapHeader(onBackClick = onBackClick, onHomeClick = onHomeClick)
                Spacer(Modifier.height(20.dp))
            }
            item {
                WeeklyRecapHero(recap = recap, animate = !reduceMotion)
                Spacer(Modifier.height(14.dp))
            }
            if (recap.games == 0) {
                item {
                    GentleEmptyWeekCard()
                    Spacer(Modifier.height(14.dp))
                }
            } else {
                item {
                    WeeklyActivityCard(recap.days, animate = !reduceMotion)
                    Spacer(Modifier.height(14.dp))
                }
                item {
                    WeeklyHighlightsCard(recap)
                    Spacer(Modifier.height(14.dp))
                }
            }
            recap.nextStep?.let { next ->
                item {
                    WeeklyNextStepCard(
                        title = next.title,
                        reason = next.reason,
                        topic = next.topic,
                        onStart = { onStartNextStep(next.topic) },
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
            item {
                WeeklyRecapMethodCard()
            }
        }
    }
}

@Composable
private fun WeeklyRecapHeader(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interaction,
        pressedCornerPercent = 28f,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interaction,
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(NazoSurface, shape),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = NazoTextPrimary,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Weekly Learning Recap",
                style = MaterialTheme.typography.titleLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "A private look at your last seven days",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Spacer(Modifier.width(10.dp))
        IconButton(
            onClick = onHomeClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(NazoSurface),
        ) {
            Icon(
                imageVector = Icons.Outlined.Home,
                contentDescription = "Back to Home",
                tint = NazoTextPrimary,
            )
        }
    }
}

@Composable
private fun WeeklyRecapHero(
    recap: WeeklyLearningRecap,
    animate: Boolean,
) {
    val animatedGames by animateIntAsState(
        targetValue = recap.games,
        animationSpec = tween(if (animate) 650 else 0, easing = FastOutSlowInEasing),
        label = "weeklyGames",
    )
    val animatedAnswered by animateIntAsState(
        targetValue = recap.answered,
        animationSpec = tween(if (animate) 760 else 0, easing = FastOutSlowInEasing),
        label = "weeklyAnswers",
    )
    val animatedAccuracy by animateIntAsState(
        targetValue = recap.accuracyPercent,
        animationSpec = tween(if (animate) 850 else 0, easing = FastOutSlowInEasing),
        label = "weeklyAccuracy",
    )
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()) }
    val dateRange = remember(recap.startEpochDay, recap.endEpochDay) {
        "${LocalDate.ofEpochDay(recap.startEpochDay).format(dateFormatter)} – " +
            LocalDate.ofEpochDay(recap.endEpochDay).format(dateFormatter)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NazoStatsCardBg)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NazoPrimary.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = NazoPrimary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LAST 7 DAYS",
                    style = MaterialTheme.typography.labelMedium,
                    color = NazoPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    text = dateRange,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary,
                )
            }
            Text(
                text = "${recap.activeDays}/7 active",
                style = MaterialTheme.typography.labelMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NazoSurface.copy(alpha = 0.72f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WeeklyMetricTile("Games", animatedGames.toString(), Icons.Filled.Quiz, Modifier.weight(1f))
            WeeklyMetricTile("Answers", animatedAnswered.toString(), Icons.Filled.CheckCircle, Modifier.weight(1f))
            WeeklyMetricTile("Accuracy", "$animatedAccuracy%", Icons.Filled.TrendingUp, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = weeklyAccuracyChangeLabel(recap),
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                (recap.accuracyChangePercent ?: 0) > 0 -> NazoSuccess
                (recap.accuracyChangePercent ?: 0) < 0 -> NazoTextSecondary
                else -> NazoTextPrimary
            },
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun WeeklyMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NazoSurface.copy(alpha = 0.72f))
            .padding(horizontal = 8.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = NazoPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun WeeklyActivityCard(
    days: List<DailyLearningActivity>,
    animate: Boolean,
) {
    val maxAnswers = days.maxOfOrNull(DailyLearningActivity::answered)?.coerceAtLeast(1) ?: 1
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "Your learning rhythm",
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Answers completed each day—not a target you have to fill",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 108.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEachIndexed { index, day ->
                WeeklyDayBar(
                    day = day,
                    maxAnswers = maxAnswers,
                    animate = animate,
                    delayMillis = index * 35,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WeeklyDayBar(
    day: DailyLearningActivity,
    maxAnswers: Int,
    animate: Boolean,
    delayMillis: Int,
    modifier: Modifier = Modifier,
) {
    val target = if (day.answered == 0) 0f else day.answered / maxAnswers.toFloat()
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(
            durationMillis = if (animate) 650 else 0,
            delayMillis = if (animate) delayMillis else 0,
            easing = FastOutSlowInEasing,
        ),
        label = "weeklyDayBar",
    )
    val dayLabel = remember(day.epochDay) {
        LocalDate.ofEpochDay(day.epochDay).dayOfWeek.name
            .take(2)
            .lowercase()
            .replaceFirstChar { it.uppercase() }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = if (day.answered == 0) "·" else day.answered.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (day.answered == 0) NazoTextSecondary else NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(NazoSurfaceVariant),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((64.dp * progress).coerceAtLeast(if (day.answered > 0) 6.dp else 0.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (day.answered > 0) NazoPrimary else Color.Transparent),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun WeeklyHighlightsCard(recap: WeeklyLearningRecap) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "What changed",
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        recap.improvingTopic?.let { topic ->
            WeeklyHighlightRow(
                icon = Icons.Filled.TrendingUp,
                color = NazoSuccess,
                title = "Biggest improvement",
                topic = topic.topic,
                detail = improvementDetail(topic),
            )
        } ?: WeeklyHighlightRow(
            icon = Icons.Filled.TrendingUp,
            color = NazoPrimary,
            title = "Building a baseline",
            topic = "Keep playing naturally",
            detail = "A comparison appears after the same topic has evidence in both weeks.",
        )
        Spacer(Modifier.height(12.dp))
        recap.focusTopic?.let { topic ->
            WeeklyHighlightRow(
                icon = Icons.Filled.PsychologyAlt,
                color = NazoError,
                title = "Worth another pass",
                topic = topic.topic,
                detail = if (topic.answered > 0) {
                    "${topic.accuracyPercent}% across ${topic.answered} recent answers"
                } else {
                    "Your longer-term mastery signal suggests a gentle review"
                },
            )
        } ?: WeeklyHighlightRow(
            icon = Icons.Filled.CheckCircle,
            color = NazoSuccess,
            title = "No weak signal this week",
            topic = recap.strongestTopic?.topic ?: "A balanced week",
            detail = "Nothing needs urgent attention—choose what sounds enjoyable next.",
        )
    }
}

@Composable
private fun WeeklyHighlightRow(
    icon: ImageVector,
    color: Color,
    title: String,
    topic: String,
    detail: String,
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
            )
            Text(
                text = topic,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
    }
}

@Composable
private fun GentleEmptyWeekCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(30.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "A quiet week is okay",
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "There is nothing to catch up on. Your next completed game starts a fresh seven-day story.",
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WeeklyNextStepCard(
    title: String,
    reason: String,
    topic: String,
    onStart: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoPrimary.copy(alpha = 0.10f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NazoPrimary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "ONE USEFUL NEXT STEP",
                style = MaterialTheme.typography.labelMedium,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
            )
        }
        Spacer(Modifier.height(9.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = reason,
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(14.dp))
        NazoPrimaryButton(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Filled.PsychologyAlt,
                contentDescription = null,
                tint = NazoOnPrimary,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Practice $topic with Adaptive",
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WeeklyRecapMethodCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurfaceVariant)
            .padding(16.dp),
    ) {
        Text(
            text = "Private and rolling",
            style = MaterialTheme.typography.titleSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "The recap uses only small on-device daily totals from completed games. It keeps four weeks for comparison, includes no question text, travels with your statistics backup, and updates after every game.",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
    }
}

private fun improvementDetail(topic: WeeklyTopicSummary): String =
    topic.changePercent?.let { change ->
        "+${change.coerceAtLeast(0)} points • ${topic.accuracyPercent}% this week"
    } ?: "Recent answers are moving in the right direction"
