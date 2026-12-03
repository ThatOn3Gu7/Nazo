package quiz.thaton3app.nazo.ui.screens

import quiz.thaton3app.nazo.ui.components.rememberHapticBack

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.TopicCrownTier
import quiz.thaton3app.nazo.data.TopicMastery
import quiz.thaton3app.nazo.data.TopicMasteryStatus
import quiz.thaton3app.nazo.data.WeeklyLearningRecap
import quiz.thaton3app.nazo.data.topicCrownProgress
import quiz.thaton3app.nazo.data.topicMastery
import quiz.thaton3app.nazo.data.topicMasteryHighlights
import quiz.thaton3app.nazo.data.weeklyLearningRecap
import quiz.thaton3app.nazo.achievements.Achievement
import quiz.thaton3app.nazo.achievements.AchievementsCard
import quiz.thaton3app.nazo.progression.LevelRewardCatalog
import quiz.thaton3app.nazo.progression.PlayerProgress
import quiz.thaton3app.nazo.progression.PlayerProgression
import quiz.thaton3app.nazo.records.PersonalBestEvent
import quiz.thaton3app.nazo.records.PersonalBestKind
import quiz.thaton3app.nazo.ui.components.ContextualEmptyState
import quiz.thaton3app.nazo.ui.components.ContextualEmptyStateCard
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.ShareResultCardPalette
import quiz.thaton3app.nazo.ui.components.ShareStatsCard
import quiz.thaton3app.nazo.ui.components.ShareStatsCardContent
import quiz.thaton3app.nazo.ui.components.statsShareBadgeHighlights
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoDarkCard
import quiz.thaton3app.nazo.ui.theme.NazoDarkCardAccent
import quiz.thaton3app.nazo.ui.theme.NazoDarkCardTrack
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoOnDarkCard
import quiz.thaton3app.nazo.ui.theme.NazoOnDarkCardMuted
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoStatsCardBg
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private data class DifficultyStat(val label: String, val played: Int, val accuracyPercent: Int)

private data class StatsData(
    val level: Int,
    val currentXp: Int,
    val xpForNextLevel: Int,
    val totalQuizzes: Int,
    val overallAccuracyPercent: Int,
    val currentStreakDays: Int,
    val totalXp: Int,
    val bestTopic: String?,
    val bestTopicConfidence: Int,
    val difficulty: List<DifficultyStat>,
    val topicMastery: List<TopicMastery>,
    val weeklyRecap: WeeklyLearningRecap,
)

private fun QuizStats.toStatsData(progression: PlayerProgress): StatsData {
    val overallAccuracyPercent = if (totalQuestionsAnswered > 0) {
        totalCorrect * 100 / totalQuestionsAnswered
    } else {
        0
    }

    val difficultyOrder = listOf("Easy", "Medium", "Hard", "Otaku Master", "Adaptive")
    val difficulty = difficultyOrder.map { label ->
        val played = difficultyPlays[label] ?: 0
        val answered = difficultyAnswered[label] ?: 0
        val correct = difficultyCorrect[label] ?: 0
        val accuracyPercent = if (answered > 0) correct * 100 / answered else 0
        DifficultyStat(label, played, accuracyPercent)
    }

    val mastery = topicMastery()
    val bestTopic = mastery.firstOrNull()?.topic

    return StatsData(
        level = progression.level,
        currentXp = progression.currentLevelXp,
        xpForNextLevel = progression.xpPerLevel,
        totalQuizzes = totalQuizzes,
        overallAccuracyPercent = overallAccuracyPercent,
        currentStreakDays = currentStreakDays,
        totalXp = progression.totalXp,
        bestTopic = bestTopic,
        bestTopicConfidence = mastery.firstOrNull()?.confidencePercent ?: 0,
        difficulty = difficulty,
        topicMastery = mastery,
        weeklyRecap = weeklyLearningRecap(),
    )
}

@Composable
fun StatisticsScreen(
    stats: QuizStats = QuizStats(),
    bonusXp: Int = 0,
    progression: PlayerProgress = PlayerProgression.from(stats, bonusXp),
    achievements: List<Achievement> = emptyList(),
    personalBestEvents: List<PersonalBestEvent> = emptyList(),
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onOpenMasteryMap: () -> Unit = {},
    onOpenWeeklyRecap: () -> Unit = {},
) {
    val data = remember(stats, progression) { stats.toStatsData(progression) }
    val reduceMotion = rememberSystemReduceMotion()

    // One restrained count/fill per visit. Remove Animations paints the settled
    // state immediately instead of briefly hiding progression behind a delay.
    var playAnimations by remember { mutableStateOf(reduceMotion) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) kotlinx.coroutines.delay(150)
        playAnimations = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Swapped Column with verticalScroll to LazyColumn for lazy visibility animation triggering
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 28.dp, bottom = 12.dp)
        ) {
            item {
                ScreenHeader(title = "Progression & Insights", onBackClick = onBackClick)
                Spacer(Modifier.height(20.dp))
            }
            if (data.totalQuizzes == 0) {
                item {
                    ContextualEmptyStateCard(
                        state = ContextualEmptyState.HistoryEmpty,
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
            item {
                RankCard(
                    stats = data,
                    achievementsUnlocked = achievements.count { it.unlocked },
                    achievementCount = achievements.size,
                    animate = playAnimations,
                )
                Spacer(Modifier.height(16.dp))
            }
            item {
                // Supporting statistics sit under the rank card's headline
                // progress; the kicker names the tier so the two read apart.
                Text(
                    text = "BY THE NUMBERS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NumberStatTile(
                        icon = Icons.Filled.DoneAll,
                        label = "Total Games",
                        targetValue = data.totalQuizzes,
                        valueFormatter = { it.toString() },
                        subtitle = "Quizzes + guessing",
                        modifier = Modifier.weight(1f),
                        animate = playAnimations,
                    )
                    NumberStatTile(
                        icon = Icons.Filled.Speed,
                        label = "Overall Accuracy",
                        targetValue = data.overallAccuracyPercent,
                        valueFormatter = { "$it%" },
                        subtitle = "Correct answers",
                        modifier = Modifier.weight(1f),
                        animate = playAnimations,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NumberStatTile(
                        icon = Icons.Filled.LocalFireDepartment,
                        label = "Current Streak",
                        targetValue = data.currentStreakDays,
                        valueFormatter = { "$it Days" },
                        subtitle = "Keep it burning",
                        modifier = Modifier.weight(1f),
                        animate = playAnimations,
                    )
                    // Regular StatTile for String-based value that doesn't count up
                    StatTile(
                        icon = Icons.Filled.TrackChanges,
                        label = "Best Topic",
                        value = data.bestTopic ?: "—",
                        subtitle = if (data.bestTopic == null) "No games yet" else "Highest confidence",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
            item {
                WeeklyRecapPreviewCard(
                    recap = data.weeklyRecap,
                    onOpen = onOpenWeeklyRecap,
                )
                Spacer(Modifier.height(16.dp))
            }
            item {
                DifficultyCard(data.difficulty, animate = playAnimations)
                Spacer(Modifier.height(16.dp))
            }
            item {
                TopicMasteryCard(
                    rows = data.topicMastery,
                    animate = playAnimations,
                    onOpenMap = onOpenMasteryMap,
                )
                Spacer(Modifier.height(16.dp))
            }
            item {
                PersonalBestTimelineCard(personalBestEvents)
                Spacer(Modifier.height(16.dp))
            }
            // Achievements (Phase 5): badge wall computed from already-persisted
            // data; hidden entirely when the caller passes no achievements.
            if (achievements.isNotEmpty()) {
                item {
                    AchievementsCard(achievements, animate = playAnimations)
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                item { Spacer(Modifier.height(8.dp)) }
            }
            item {
                ShareButton(
                    data = data,
                    achievements = achievements,
                    personalBestEvents = personalBestEvents,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PersonalBestTimelineCard(events: List<PersonalBestEvent>) {
    var expanded by remember(events.size) { mutableStateOf(false) }
    val visibleEvents = if (expanded) events else events.take(5)
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoStatsCardBg)
            .border(
                1.dp,
                NazoTextSecondary.copy(alpha = 0.08f),
                RoundedCornerShape(20.dp),
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "PERSONAL BESTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = "Milestone Timeline",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NazoPrimary.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = events.size.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        if (events.isEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Your next accuracy, speed, Survival, Blitz, or streak best will appear here.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
            return@Column
        }

        Spacer(Modifier.height(16.dp))
        visibleEvents.forEachIndexed { index, event ->
            PersonalBestTimelineRow(
                event = event,
                date = runCatching {
                    Instant.ofEpochMilli(event.achievedAtEpochMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .format(dateFormatter)
                }.getOrDefault("—"),
            )
            if (index != visibleEvents.lastIndex) Spacer(Modifier.height(12.dp))
        }

        if (events.size > 5) {
            Spacer(Modifier.height(14.dp))
            NazoSecondaryButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth(),
                muted = true,
            ) {
                Text(
                    text = if (expanded) "Show latest 5" else "Show all ${events.size}",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun PersonalBestTimelineRow(
    event: PersonalBestEvent,
    date: String,
) {
    val icon = when (event.kind) {
        PersonalBestKind.Accuracy -> Icons.Filled.TrackChanges
        PersonalBestKind.Speed -> Icons.Filled.Speed
        PersonalBestKind.Survival -> Icons.Filled.EmojiEvents
        PersonalBestKind.Blitz -> Icons.Filled.Bolt
        PersonalBestKind.Streak -> Icons.Filled.LocalFireDepartment
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(NazoPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (event.detail.isNotBlank()) {
                Text(
                    text = event.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = event.valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
            )
        }
    }
}

@Composable
private fun ScreenHeader(title: String, onBackClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 28f,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(NazoSurface, shape),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NazoTextPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(16.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = NazoTextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RankCard(
    stats: StatsData,
    achievementsUnlocked: Int,
    achievementCount: Int,
    animate: Boolean,
) {
    val animatedXp by animateIntAsState(
        targetValue = if (animate) stats.currentXp else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "animatedXp",
    )
    val targetProgress = if (stats.xpForNextLevel > 0) {
        (stats.currentXp.toFloat() / stats.xpForNextLevel).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animate) targetProgress else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "animatedProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(NazoDarkCard, NazoDarkCardAccent.copy(alpha = 0.94f)),
                ),
            )
            .border(1.dp, NazoOnDarkCard.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // A level medallion gives the current rank a stable visual identity;
            // only the bar and number roll, so this stays cheap on lower-end GPUs.
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(NazoOnDarkCard.copy(alpha = 0.10f))
                    .border(1.dp, NazoOnDarkCard.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stats.level.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NazoOnDarkCard,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "LEVEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoOnDarkCardMuted,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CURRENT RANK",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoOnDarkCardMuted,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    text = "Level ${stats.level} Otaku",
                    style = MaterialTheme.typography.titleLarge,
                    color = NazoOnDarkCard,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${stats.totalXp} lifetime XP",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoOnDarkCardMuted,
                )
            }
            if (achievementCount > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = NazoOnDarkCard,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "$achievementsUnlocked/$achievementCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = NazoOnDarkCard,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "BADGES",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoOnDarkCardMuted,
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NEXT LEVEL",
                style = MaterialTheme.typography.labelSmall,
                color = NazoOnDarkCardMuted,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = NazoOnDarkCard,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(50))
                .background(NazoDarkCardTrack),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.001f))
                    .height(11.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(NazoPrimary, NazoOnDarkCard),
                        ),
                    ),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "$animatedXp / ${stats.xpForNextLevel} XP",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoOnDarkCard,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${stats.xpForNextLevel - stats.currentXp} XP to Level ${stats.level + 1}",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoOnDarkCardMuted,
            )
        }
    }
}

// Dedicated composable for tiles with number values that we want to count up dynamically
@Composable
private fun NumberStatTile(
    icon: ImageVector,
    label: String,
    targetValue: Int,
    valueFormatter: (Int) -> String,
    subtitle: String,
    modifier: Modifier = Modifier,
    animate: Boolean,
) {
    val animatedValue by animateIntAsState(
        targetValue = if (animate) targetValue else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = label
    )

    StatTile(
        icon = icon,
        label = label,
        value = valueFormatter(animatedValue),
        subtitle = subtitle,
        modifier = modifier
    )
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(NazoStatsCardBg)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(NazoSurfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = NazoTextPrimary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(10.dp))
        // Labels get a two-line area with a minimum height: long labels wrap
        // instead of crowding the value, and paired tiles keep their values on
        // the same line at default font size. heightIn never clips large
        // accessibility fonts — the text just grows past the minimum.
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
            maxLines = 2,
            modifier = Modifier.heightIn(min = 42.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.basicMarquee(repeatDelayMillis = 0),
        )
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WeeklyRecapPreviewCard(
    recap: WeeklyLearningRecap,
    onOpen: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoStatsCardBg)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(NazoPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Weekly Learning Recap",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (recap.games == 0) {
                        "Your next completed game starts this week’s story"
                    } else {
                        "${recap.games} ${if (recap.games == 1) "game" else "games"} • " +
                            "${recap.answered} answers • ${recap.accuracyPercent}% accuracy"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = recap.nextStep?.title ?: "No pressure—return whenever it feels useful",
            style = MaterialTheme.typography.bodyLarge,
            color = NazoTextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = if (recap.games == 0) {
                "A rolling, private recap will compare activity, accuracy, and topics over time."
            } else {
                weeklyAccuracyChangeLabel(recap)
            },
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(14.dp))
        NazoSecondaryButton(
            onClick = onOpen,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Weekly Recap", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DifficultyCard(rows: List<DifficultyStat>, animate: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoStatsCardBg)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Games by Difficulty",
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(14.dp))
        rows.forEachIndexed { index, row ->
            DifficultyRow(row, animate)
            if (index != rows.lastIndex) Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DifficultyRow(row: DifficultyStat, animate: Boolean) {
    val animatedPercent by animateIntAsState(
        targetValue = if (animate) row.accuracyPercent else 0,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "diffPercent"
    )

    val animatedWidth by animateFloatAsState(
        targetValue = if (animate) (row.accuracyPercent / 100f) else 0f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "diffWidth"
    )

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = row.label, style = MaterialTheme.typography.bodyLarge, color = NazoTextPrimary, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (row.played == 0) "Not played yet" else "${row.played} played",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NazoSurfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedWidth.coerceAtLeast(0.001f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        // Accent fill: NazoDarkCard (the old fill) sat at 1.29:1
                        // against its own track in the dark theme — an invisible
                        // bar. NazoPrimary matches the achievement progress bars
                        // and stays visible in both themes.
                        .background(NazoPrimary)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (row.played == 0) "—" else "${animatedPercent}%",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TopicMasteryCard(
    rows: List<TopicMastery>,
    animate: Boolean,
    onOpenMap: () -> Unit,
) {
    val highlights = remember(rows) { topicMasteryHighlights(rows) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoStatsCardBg)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Topic Mastery",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Confidence combines accuracy, repetition, and recent direction",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        if (rows.isEmpty()) {
            Text(
                text = "No mastery signal yet",
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Answer questions across a few anime and Nazo will show what is strong, improving, or ready for another pass.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
            Spacer(Modifier.height(14.dp))
            NazoSecondaryButton(
                onClick = onOpenMap,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Mastery Map", fontWeight = FontWeight.Bold)
            }
            return@Column
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MasterySummaryChip(
                label = "Strong",
                count = rows.count { it.status == TopicMasteryStatus.Strong },
                color = NazoSuccess,
                modifier = Modifier.weight(1f),
            )
            MasterySummaryChip(
                label = "Improving",
                count = rows.count { it.status == TopicMasteryStatus.Improving },
                color = NazoPrimary,
                modifier = Modifier.weight(1f),
            )
            MasterySummaryChip(
                label = "Needs work",
                count = rows.count { it.status == TopicMasteryStatus.NeedsPractice },
                color = NazoError,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(16.dp))
        highlights.forEachIndexed { index, row ->
            TopicMasteryRow(row, animate)
            if (index != highlights.lastIndex) Spacer(Modifier.height(16.dp))
        }
        if (rows.size > highlights.size) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "+${rows.size - highlights.size} more topics tracked",
                style = MaterialTheme.typography.labelMedium,
                color = NazoTextSecondary,
                modifier = Modifier.align(Alignment.End),
            )
        }
        Spacer(Modifier.height(16.dp))
        NazoSecondaryButton(
            onClick = onOpenMap,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("View Full Mastery Map", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MasterySummaryChip(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun TopicMasteryRow(row: TopicMastery, animate: Boolean) {
    val targetProgress = row.confidencePercent / 100f
    val animatedProgress by animateFloatAsState(
        targetValue = if (animate) targetProgress else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "topicMasteryConfidence",
    )
    val (statusLabel, statusColor) = when (row.status) {
        TopicMasteryStatus.Strong -> "STRONG" to NazoSuccess
        TopicMasteryStatus.Improving -> "IMPROVING" to NazoPrimary
        TopicMasteryStatus.NeedsPractice -> "NEEDS PRACTICE" to NazoError
        TopicMasteryStatus.Building -> "BUILDING" to NazoTextSecondary
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = row.topic,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(statusColor.copy(alpha = 0.11f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = buildString {
                append("${row.answered} answers • ${row.accuracyPercent}% accuracy")
                when {
                    row.misconceptions > 0 -> append(
                        " • ${row.misconceptions} misconception${if (row.misconceptions == 1) "" else "s"}"
                    )
                    row.acknowledgedGaps > 0 -> append(
                        " • ${row.acknowledgedGaps} acknowledged " +
                            (if (row.acknowledgedGaps == 1) "gap" else "gaps")
                    )
                    row.uncertainCorrect > 0 -> append(
                        " • ${row.uncertainCorrect} uncertain correct"
                    )
                    row.status == TopicMasteryStatus.Improving ->
                        append(" • +${row.trendDeltaPercent} recent")
                    row.recentAccuracyPercent != row.accuracyPercent ->
                        append(" • ${row.recentAccuracyPercent}% recent")
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NazoSurfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(0.001f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(statusColor),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "${row.confidencePercent}% confidence",
                style = MaterialTheme.typography.labelMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun StatsData.toShareStatsCardContent(
    achievements: List<Achievement>,
    personalBestEvents: List<PersonalBestEvent>,
): ShareStatsCardContent {
    val unlockedBadges = achievements.filter(Achievement::unlocked)
    val unlockedTitles = LevelRewardCatalog.unlocked(level)
    val crowns = topicMastery.map { topicCrownProgress(it).tier }
    val latestBest = personalBestEvents.firstOrNull()?.let { event ->
        "${event.valueLabel} • ${event.title}"
    }
    return ShareStatsCardContent(
        level = level,
        levelTitle = unlockedTitles.lastOrNull()?.title ?: "Otaku in training",
        totalXp = totalXp,
        currentLevelXp = currentXp,
        xpForNextLevel = xpForNextLevel,
        totalGames = totalQuizzes,
        accuracyPercent = overallAccuracyPercent,
        streakDays = currentStreakDays,
        badgesUnlocked = unlockedBadges.size,
        badgeCount = achievements.size,
        badgeHighlights = statsShareBadgeHighlights(unlockedBadges.map(Achievement::title)),
        titlesUnlocked = unlockedTitles.size,
        titleCount = LevelRewardCatalog.rewards.size,
        bronzeCrowns = crowns.count { it == TopicCrownTier.Bronze },
        silverCrowns = crowns.count { it == TopicCrownTier.Silver },
        goldCrowns = crowns.count { it == TopicCrownTier.Gold },
        personalBestCount = personalBestEvents.size,
        latestPersonalBest = latestBest,
        bestTopic = bestTopic,
        bestTopicConfidence = bestTopicConfidence,
        weeklyActiveDays = weeklyRecap.activeDays,
        weeklyGames = weeklyRecap.games,
        weeklyAccuracyPercent = weeklyRecap.accuracyPercent,
    )
}

@Composable
private fun ShareButton(
    data: StatsData,
    achievements: List<Achievement>,
    personalBestEvents: List<PersonalBestEvent>,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val content = remember(data, achievements, personalBestEvents) {
        data.toShareStatsCardContent(achievements, personalBestEvents)
    }
    val palette = ShareResultCardPalette(
        background = NazoBackground,
        surface = NazoSurface,
        primary = NazoPrimary,
        onPrimary = NazoOnPrimary,
        textPrimary = NazoTextPrimary,
        textSecondary = NazoTextSecondary,
    )
    var sharing by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NazoPrimaryButton(
            onClick = {
                if (!sharing) {
                    Haptics.light(context)
                    failed = false
                    sharing = true
                    scope.launch {
                        val shared = ShareStatsCard.share(
                            context = context,
                            content = content,
                            palette = palette,
                        )
                        sharing = false
                        failed = !shared
                    }
                }
            },
            enabled = !sharing,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            if (sharing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    strokeWidth = 2.dp,
                    color = NazoOnPrimary,
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    sharing -> "Preparing Progress Card…"
                    failed -> "Retry Share"
                    else -> "Share My Progress"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = "Shares aggregate progress only — never your profile, questions, or answers.",
            modifier = Modifier.fillMaxWidth(),
            color = NazoTextSecondary,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
        if (failed) {
            Text(
                text = "Couldn't prepare the image. Please try again.",
                modifier = Modifier.fillMaxWidth(),
                color = NazoError,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}
