package quiz.thaton3app.nazo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quiz.thaton3app.nazo.progression.ProgressionReward
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoStatsCardBg
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal const val RewardConstellationGatherDurationMs = 280
internal const val AchievementStampImpactDurationMs = 160
internal const val AchievementStampSettleDurationMs = 120
internal const val AchievementStampImpactProgress = 0.64f

internal data class AchievementStampVisualState(
    val alpha: Float,
    val scale: Float,
    val rotationDegrees: Float,
    val impressionAlpha: Float,
)

internal enum class RewardConstellationNodeKind {
    LevelUp,
    Record,
    DailyBonus,
    BossBonus,
    SuddenDeathBonus,
    StreakShield,
}

internal data class RewardConstellationNode(
    val kind: RewardConstellationNodeKind,
    val title: String,
    val detail: String,
)

internal data class RewardConstellationSummary(
    val xpEarned: Int?,
    val level: Int?,
    val xpToNextLevel: Int?,
    val levelProgressFraction: Float,
    val leveledUp: Boolean,
    val achievementTitles: List<String>,
    val levelRewardTitles: List<String>,
    val nodes: List<RewardConstellationNode>,
)

/**
 * Builds a read-only presentation summary from rewards already granted by the
 * game-completion path. It never writes XP, achievements, records, or shields.
 */
internal fun rewardConstellationSummary(
    reward: ProgressionReward?,
    isNewRecord: Boolean = false,
    dailyBonusXp: Int = 0,
    bossBonusXp: Int = 0,
    suddenDeathBonusXp: Int = 0,
): RewardConstellationSummary {
    val nodes = buildList {
        if (reward?.leveledUp == true) {
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.LevelUp,
                    title = "Level ${reward.progress.level}",
                    detail = "LEVEL UP",
                )
            )
        }
        if (isNewRecord) {
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.Record,
                    title = "New record",
                    detail = "PERSONAL BEST",
                )
            )
        }
        if (dailyBonusXp > 0) {
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.DailyBonus,
                    title = "+$dailyBonusXp XP",
                    detail = "DAILY CLEAR",
                )
            )
        }
        if (bossBonusXp > 0) {
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.BossBonus,
                    title = "+$bossBonusXp XP",
                    detail = "BOSS CLEAR",
                )
            )
        }
        if (suddenDeathBonusXp > 0) {
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.SuddenDeathBonus,
                    title = "+$suddenDeathBonusXp XP",
                    detail = "HARDCORE BONUS",
                )
            )
        }
        if ((reward?.streakProtectionEarned ?: 0) > 0) {
            val count = reward?.streakProtectionEarned ?: 0
            add(
                RewardConstellationNode(
                    kind = RewardConstellationNodeKind.StreakShield,
                    title = if (count == 1) "Streak shield" else "$count streak shields",
                    detail = "PROTECTION EARNED",
                )
            )
        }
    }
    return RewardConstellationSummary(
        xpEarned = reward?.xpEarned,
        level = reward?.progress?.level,
        xpToNextLevel = reward?.progress?.xpToNextLevel,
        levelProgressFraction = reward?.progress?.progressFraction ?: 0f,
        leveledUp = reward?.leveledUp == true,
        achievementTitles = reward?.unlockedAchievementTitles.orEmpty(),
        levelRewardTitles = reward?.unlockedLevelRewards.orEmpty().map { it.title },
        nodes = nodes,
    )
}

internal fun rewardConstellationCoreProgress(progress: Float): Float =
    (progress.coerceIn(0f, 1f) / 0.36f).coerceIn(0f, 1f)

internal fun rewardConstellationNodeProgress(
    progress: Float,
    nodeIndex: Int,
    nodeCount: Int,
): Float {
    if (nodeCount <= 0) return 1f
    val safeIndex = nodeIndex.coerceIn(0, nodeCount - 1)
    val stagger = if (nodeCount == 1) {
        0.24f
    } else {
        0.20f + safeIndex.toFloat() / (nodeCount - 1) * 0.30f
    }
    return ((progress.coerceIn(0f, 1f) - stagger) / (1f - stagger)).coerceIn(0f, 1f)
}

internal fun rewardConstellationDurationMillis(motionAllowed: Boolean): Int =
    if (motionAllowed) RewardConstellationGatherDurationMs else 0

internal fun achievementStampVisualState(progress: Float): AchievementStampVisualState {
    val settled = progress.coerceIn(0f, 1f)
    return if (settled <= AchievementStampImpactProgress) {
        val approach = settled / AchievementStampImpactProgress
        AchievementStampVisualState(
            alpha = (approach / 0.18f).coerceIn(0f, 1f),
            scale = 1.42f - 0.48f * approach,
            rotationDegrees = -7f + 8.5f * approach,
            impressionAlpha = 0f,
        )
    } else {
        val release = (settled - AchievementStampImpactProgress) /
            (1f - AchievementStampImpactProgress)
        AchievementStampVisualState(
            alpha = 1f,
            scale = 0.94f + 0.06f * release,
            rotationDegrees = 1.5f * (1f - release),
            impressionAlpha = 0.42f * (1f - release),
        )
    }
}

internal fun achievementStampDurationMillis(motionAllowed: Boolean): Int =
    if (motionAllowed) AchievementStampImpactDurationMs + AchievementStampSettleDurationMs else 0

/**
 * One bounded final reward summary. XP forms the core while newly earned
 * records, bonuses, shields, levels, and achievement badges gather around it.
 * All values are presentation-only snapshots of rewards already persisted.
 */
@Composable
fun RewardConstellation(
    reward: ProgressionReward?,
    animateEntrance: Boolean,
    modifier: Modifier = Modifier,
    isNewRecord: Boolean = false,
    dailyBonusXp: Int = 0,
    bossBonusXp: Int = 0,
    suddenDeathBonusXp: Int = 0,
) {
    val reduceMotion = rememberSystemReduceMotion()
    val motionAllowed = animateEntrance && !reduceMotion
    val summary = remember(
        reward,
        isNewRecord,
        dailyBonusXp,
        bossBonusXp,
        suddenDeathBonusXp,
    ) {
        rewardConstellationSummary(
            reward = reward,
            isNewRecord = isNewRecord,
            dailyBonusXp = dailyBonusXp,
            bossBonusXp = bossBonusXp,
            suddenDeathBonusXp = suddenDeathBonusXp,
        )
    }
    val gatherProgress = remember(summary) {
        Animatable(if (motionAllowed) 0f else 1f)
    }
    LaunchedEffect(summary, motionAllowed) {
        if (!motionAllowed) {
            gatherProgress.snapTo(1f)
        } else if (gatherProgress.value < 1f) {
            gatherProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = rewardConstellationDurationMillis(motionAllowed = true),
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }
    val visibleProgress = if (motionAllowed) gatherProgress.value else 1f
    val coreProgress = rewardConstellationCoreProgress(visibleProgress)

    Surface(
        color = NazoStatsCardBg,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, NazoPrimary.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "REWARD CONSTELLATION",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(14.dp))

            RewardConstellationCore(
                summary = summary,
                revealProgress = coreProgress,
            )

            if (summary.achievementTitles.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                AchievementUnlockStamp(
                    titles = summary.achievementTitles,
                    motionAllowed = motionAllowed,
                    emitTactileCue = animateEntrance,
                )
            }

            if (summary.levelRewardTitles.isNotEmpty()) {
                Spacer(
                    Modifier.height(
                        if (summary.achievementTitles.isEmpty()) 18.dp else 12.dp
                    )
                )
                LevelRewardUnlockNotice(summary.levelRewardTitles)
            }

            if (summary.nodes.isNotEmpty()) {
                Spacer(
                    Modifier.height(
                        if (summary.achievementTitles.isEmpty() && summary.levelRewardTitles.isEmpty()) {
                            18.dp
                        } else {
                            14.dp
                        }
                    )
                )
                summary.nodes.chunked(3).forEachIndexed { rowIndex, nodes ->
                    RewardConstellationRow(
                        nodes = nodes,
                        firstNodeIndex = rowIndex * 3,
                        nodeCount = summary.nodes.size,
                        gatherProgress = visibleProgress,
                    )
                    if (rowIndex < summary.nodes.lastIndex / 3) {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardConstellationCore(
    summary: RewardConstellationSummary,
    revealProgress: Float,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer {
            alpha = revealProgress
            val scale = 0.84f + revealProgress * 0.16f
            scaleX = scale
            scaleY = scale
        },
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .background(NazoPrimary.copy(alpha = 0.13f), CircleShape)
                .padding(6.dp)
                .background(NazoPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (summary.xpEarned != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+${summary.xpEarned}",
                        style = MaterialTheme.typography.titleLarge,
                        color = NazoOnPrimary,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoOnPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        summary.level?.let { level ->
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (summary.leveledUp) "Level $level reached"
                else "Level $level · ${summary.xpToNextLevel ?: 0} XP to Level ${level + 1}",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { summary.levelProgressFraction },
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (summary.leveledUp) NazoSuccess else NazoPrimary,
                trackColor = NazoBackground,
            )
        }
    }
}

@Composable
private fun LevelRewardUnlockNotice(titles: List<String>) {
    Surface(
        color = NazoPrimary.copy(alpha = 0.08f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, NazoPrimary.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(NazoPrimary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (titles.size == 1) "PROFILE TITLE UNLOCKED"
                    else "${titles.size} PROFILE TITLES UNLOCKED",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    text = titles.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Equip it in Appearance when you’re ready.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun AchievementUnlockStamp(
    titles: List<String>,
    motionAllowed: Boolean,
    emitTactileCue: Boolean,
) {
    val context = LocalContext.current
    var hapticSent by remember(titles) { mutableStateOf(false) }
    val stampProgress = remember(titles) {
        Animatable(if (emitTactileCue && motionAllowed) 0f else 1f)
    }
    LaunchedEffect(titles, motionAllowed, emitTactileCue) {
        if (!emitTactileCue) {
            stampProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (!motionAllowed) {
            stampProgress.snapTo(1f)
            if (!hapticSent) {
                Haptics.light(context)
                hapticSent = true
            }
            return@LaunchedEffect
        }
        if (stampProgress.value < AchievementStampImpactProgress) {
            stampProgress.animateTo(
                targetValue = AchievementStampImpactProgress,
                animationSpec = tween(
                    durationMillis = AchievementStampImpactDurationMs,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
        if (!hapticSent) {
            Haptics.light(context)
            hapticSent = true
        }
        if (stampProgress.value < 1f) {
            stampProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = AchievementStampSettleDurationMs,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }
    val visibleProgress = if (!motionAllowed || !emitTactileCue) 1f else stampProgress.value
    val visualState = achievementStampVisualState(visibleProgress)

    Surface(
        color = NazoPrimary.copy(alpha = 0.08f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (visualState.impressionAlpha > 0f) 2.dp else 1.dp,
            color = NazoPrimary.copy(
                alpha = 0.32f + visualState.impressionAlpha,
            ),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = visualState.alpha
                scaleX = visualState.scale
                scaleY = visualState.scale
                rotationZ = visualState.rotationDegrees
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(NazoPrimary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (titles.size == 1) {
                        "ACHIEVEMENT UNLOCKED"
                    } else {
                        "${titles.size} ACHIEVEMENTS UNLOCKED"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                )
                Text(
                    text = titles.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RewardConstellationRow(
    nodes: List<RewardConstellationNode>,
    firstNodeIndex: Int,
    nodeCount: Int,
    gatherProgress: Float,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(Modifier.matchParentSize()) {
            if (nodes.size > 1) {
                val centerY = 22.dp.toPx()
                val firstX = size.width / nodes.size * 0.5f
                val lastX = size.width / nodes.size * (nodes.size - 0.5f)
                drawLine(
                    color = NazoPrimary.copy(alpha = 0.20f * gatherProgress),
                    start = androidx.compose.ui.geometry.Offset(firstX, centerY),
                    end = androidx.compose.ui.geometry.Offset(lastX, centerY),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top,
        ) {
            nodes.forEachIndexed { localIndex, node ->
                val absoluteIndex = firstNodeIndex + localIndex
                RewardConstellationNodeView(
                    node = node,
                    revealProgress = rewardConstellationNodeProgress(
                        progress = gatherProgress,
                        nodeIndex = absoluteIndex,
                        nodeCount = nodeCount,
                    ),
                    direction = if (absoluteIndex % 2 == 0) -1 else 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RewardConstellationNodeView(
    node: RewardConstellationNode,
    revealProgress: Float,
    direction: Int,
    modifier: Modifier = Modifier,
) {
    val (icon, accent) = rewardConstellationNodeStyle(node.kind)
    Column(
        modifier = modifier
            .graphicsLayer {
                alpha = revealProgress
                translationX = direction * (1f - revealProgress) * 26.dp.toPx()
                translationY = (1f - revealProgress) * 10.dp.toPx()
                val scale = 0.88f + revealProgress * 0.12f
                scaleX = scale
                scaleY = scale
            }
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(NazoStatsCardBg, CircleShape)
                .padding(3.dp)
                .background(accent.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = node.title,
            style = MaterialTheme.typography.labelMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = node.detail,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            letterSpacing = 0.3.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun rewardConstellationNodeStyle(
    kind: RewardConstellationNodeKind,
): Pair<ImageVector, Color> = when (kind) {
    RewardConstellationNodeKind.LevelUp -> Icons.Filled.EmojiEvents to NazoSuccess
    RewardConstellationNodeKind.Record -> Icons.Filled.EmojiEvents to NazoSuccess
    RewardConstellationNodeKind.DailyBonus -> Icons.Filled.CalendarMonth to NazoPrimary
    RewardConstellationNodeKind.BossBonus -> Icons.Filled.Bolt to MaterialTheme.colorScheme.tertiary
    RewardConstellationNodeKind.SuddenDeathBonus ->
        Icons.Filled.HeartBroken to MaterialTheme.colorScheme.error
    RewardConstellationNodeKind.StreakShield -> Icons.Filled.Shield to NazoPrimary
}

/** Compatibility wrapper for callers outside the final Results summary. */
@Composable
fun ProgressionRewardBanner(
    reward: ProgressionReward,
    animateEntrance: Boolean,
    modifier: Modifier = Modifier,
) {
    RewardConstellation(
        reward = reward,
        animateEntrance = animateEntrance,
        modifier = modifier,
    )
}
