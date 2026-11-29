package quiz.thaton3app.nazo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PsychologyAlt
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quiz.thaton3app.nazo.data.TopicMastery
import quiz.thaton3app.nazo.data.TopicMasteryMap
import quiz.thaton3app.nazo.data.TopicCrownTier
import quiz.thaton3app.nazo.data.TopicMasteryStatus
import quiz.thaton3app.nazo.data.topicCrownProgress
import quiz.thaton3app.nazo.data.topicMasteryMap
import quiz.thaton3app.nazo.ui.components.ContextualEmptyState
import quiz.thaton3app.nazo.ui.components.ContextualEmptyStateCard
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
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

private data class MasteryMapFilter(
    val label: String,
    val status: TopicMasteryStatus?,
)

private val masteryMapFilters = listOf(
    MasteryMapFilter("All", null),
    MasteryMapFilter("Needs practice", TopicMasteryStatus.NeedsPractice),
    MasteryMapFilter("Improving", TopicMasteryStatus.Improving),
    MasteryMapFilter("Building", TopicMasteryStatus.Building),
    MasteryMapFilter("Strong", TopicMasteryStatus.Strong),
)

internal fun masteryMapItemStaggerDelayMillis(
    index: Int,
    reduceMotion: Boolean,
): Int = if (reduceMotion) 0 else index.coerceIn(0, 5) * 28

internal fun visibleMasteryTopics(
    map: TopicMasteryMap,
    status: TopicMasteryStatus?,
    query: String,
): List<TopicMastery> {
    val needle = query.trim()
    return map.topics.filter { topic ->
        (status == null || topic.status == status) &&
            (needle.isEmpty() || topic.topic.contains(needle, ignoreCase = true))
    }
}

@Composable
fun TopicMasteryMapScreen(
    mastery: List<TopicMastery>,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onPracticeTopic: (String) -> Unit = {},
) {
    val map = remember(mastery) { topicMasteryMap(mastery) }
    val reduceMotion = rememberSystemReduceMotion()
    var selectedStatusName by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    val selectedStatus = TopicMasteryStatus.entries.firstOrNull {
        it.name == selectedStatusName
    }
    val visibleTopics = remember(map, selectedStatus, query) {
        visibleMasteryTopics(map, selectedStatus, query)
    }
    val selectedFilterLabel = masteryMapFilters.first { it.status == selectedStatus }.label
    val resultSummary = "$selectedFilterLabel • ${visibleTopics.size} " +
        if (visibleTopics.size == 1) "topic" else "topics"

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
                MasteryMapHeader(
                    onBackClick = onBackClick,
                    onHomeClick = onHomeClick,
                )
                Spacer(Modifier.height(20.dp))
            }

            if (map.topics.isEmpty()) {
                item {
                    ContextualEmptyStateCard(state = ContextualEmptyState.HistoryEmpty)
                    Spacer(Modifier.height(16.dp))
                    MasteryMethodCard()
                }
                return@LazyColumn
            }

            item {
                MasteryOverviewCard(map)
                Spacer(Modifier.height(16.dp))
            }

            map.recommendedTopic?.let { recommended ->
                item {
                    RecommendedPracticeCard(
                        topic = recommended,
                        onPractice = { onPracticeTopic(recommended.topic) },
                    )
                    Spacer(Modifier.height(22.dp))
                }
            }

            item {
                Text(
                    text = "EXPLORE YOUR MAP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = NazoTextSecondary,
                        )
                    },
                    placeholder = { Text("Find a tracked topic") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NazoTextPrimary,
                        unfocusedTextColor = NazoTextPrimary,
                        focusedContainerColor = NazoSurface,
                        unfocusedContainerColor = NazoSurface,
                        focusedBorderColor = NazoPrimary,
                        unfocusedBorderColor = NazoTextSecondary.copy(alpha = 0.25f),
                        focusedPlaceholderColor = NazoTextSecondary,
                        unfocusedPlaceholderColor = NazoTextSecondary,
                        cursorColor = NazoPrimary,
                    ),
                )
                Spacer(Modifier.height(10.dp))
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 1.dp),
                ) {
                    items(masteryMapFilters, key = { it.label }) { filter ->
                        val selected = selectedStatus == filter.status
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedStatusName = filter.status?.name.orEmpty()
                            },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = NazoSurface,
                                labelColor = NazoTextSecondary,
                                selectedContainerColor = NazoPrimary,
                                selectedLabelColor = NazoOnPrimary,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NazoTextSecondary.copy(alpha = 0.20f),
                                selectedBorderColor = NazoPrimary,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(7.dp))
                AnimatedContent(
                    targetState = resultSummary,
                    transitionSpec = {
                        fadeIn(tween(if (reduceMotion) 0 else 170)) togetherWith
                            fadeOut(tween(if (reduceMotion) 0 else 100))
                    },
                    label = "masteryFilterSummary",
                ) { summary ->
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelMedium,
                        color = NazoTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            if (visibleTopics.isEmpty()) {
                item(key = "no-matching-topics") {
                    Column(
                        modifier = Modifier.animateItem(
                            fadeInSpec = if (reduceMotion) null else tween(180),
                            placementSpec = if (reduceMotion) null else tween(
                                durationMillis = 280,
                                easing = FastOutSlowInEasing,
                            ),
                            fadeOutSpec = if (reduceMotion) null else tween(120),
                        ),
                    ) {
                        NoMatchingTopicsCard()
                        Spacer(Modifier.height(16.dp))
                    }
                }
            } else {
                itemsIndexed(
                    items = visibleTopics,
                    key = { _, topic -> topic.topic },
                ) { index, topic ->
                    // Stable topic keys let LazyColumn animate retained cards
                    // into their new positions while filtered cards settle in
                    // with a short, bounded stagger. Remove Animations opts out
                    // of every fade and placement movement.
                    Column(
                        modifier = Modifier.animateItem(
                            fadeInSpec = if (reduceMotion) null else tween(
                                durationMillis = 190,
                                delayMillis = masteryMapItemStaggerDelayMillis(index, reduceMotion),
                                easing = FastOutSlowInEasing,
                            ),
                            placementSpec = if (reduceMotion) null else tween(
                                durationMillis = 300,
                                easing = FastOutSlowInEasing,
                            ),
                            fadeOutSpec = if (reduceMotion) null else tween(
                                durationMillis = 130,
                            ),
                        ),
                    ) {
                        MasteryTopicCard(
                            topic = topic,
                            animate = !reduceMotion,
                            onPractice = { onPracticeTopic(topic.topic) },
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            item(key = "mastery-method") {
                Column(
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = if (reduceMotion) null else tween(
                            durationMillis = 300,
                            easing = FastOutSlowInEasing,
                        ),
                        fadeOutSpec = null,
                    ),
                ) {
                    Spacer(Modifier.height(4.dp))
                    MasteryMethodCard()
                }
            }
        }
    }
}

@Composable
private fun MasteryMapHeader(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
) {
    val backInteraction = remember { MutableInteractionSource() }
    val backShape = rememberNazoPillCornerMorphShape(
        interactionSource = backInteraction,
        pressedCornerPercent = 28f,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = backInteraction,
            modifier = Modifier
                .size(44.dp)
                .clip(backShape)
                .background(NazoSurface, backShape),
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
                text = "Topic Mastery Map",
                style = MaterialTheme.typography.titleLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Every tracked subject, with a useful next step",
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
private fun MasteryOverviewCard(map: TopicMasteryMap) {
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
                Icon(
                    imageVector = Icons.Filled.Radar,
                    contentDescription = null,
                    tint = NazoPrimary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${map.topics.size} tracked ${if (map.topics.size == 1) "topic" else "topics"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${map.averageConfidencePercent}% evidence-weighted confidence",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MasteryCountTile("Needs practice", map.needsPracticeCount, NazoError, Modifier.weight(1f))
            MasteryCountTile("Improving", map.improvingCount, NazoPrimary, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MasteryCountTile("Building", map.buildingCount, NazoTextSecondary, Modifier.weight(1f))
            MasteryCountTile("Strong", map.strongCount, NazoSuccess, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MasteryCountTile(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
        )
    }
}

@Composable
private fun RecommendedPracticeCard(
    topic: TopicMastery,
    onPractice: () -> Unit,
) {
    val (label, color, icon) = masteryStatusVisual(topic.status)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "RECOMMENDED NEXT",
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = topic.topic,
            style = MaterialTheme.typography.titleLarge,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = masteryRecommendation(topic),
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(14.dp))
        NazoPrimaryButton(
            onClick = onPractice,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (label == "Strong") "Take an Adaptive challenge" else "Practice with Adaptive",
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MasteryTopicCard(
    topic: TopicMastery,
    animate: Boolean,
    onPractice: () -> Unit,
) {
    val (statusLabel, statusColor, statusIcon) = masteryStatusVisual(topic.status)
    val crown = topicCrownProgress(topic)
    val crownColor = when (crown.tier) {
        TopicCrownTier.None -> NazoTextSecondary
        TopicCrownTier.Bronze -> Color(0xFFB87333)
        TopicCrownTier.Silver -> Color(0xFF78909C)
        TopicCrownTier.Gold -> Color(0xFFFFA000)
    }
    val progress by animateFloatAsState(
        targetValue = topic.confidencePercent / 100f,
        animationSpec = tween(
            durationMillis = if (animate) 850 else 0,
            easing = FastOutSlowInEasing,
        ),
        label = "masteryMapTopicProgress",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.topic,
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = statusLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${topic.confidencePercent}%",
                style = MaterialTheme.typography.titleMedium,
                color = statusColor,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(NazoSurfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceAtLeast(0.001f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(statusColor),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MasteryMetric("Accuracy", "${topic.accuracyPercent}%", Modifier.weight(1f))
            MasteryMetric("Recent", "${topic.recentAccuracyPercent}%", Modifier.weight(1f))
            MasteryMetric("Answers", topic.answered.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(crownColor.copy(alpha = 0.10f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = crownColor,
                modifier = Modifier.size(21.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = crown.tier.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = crownColor,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = crown.requirementText,
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
                crown.maintenanceText?.let { maintenance ->
                    Text(
                        text = maintenance,
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoTextSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = masteryRecommendation(topic),
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        NazoSecondaryButton(
            onClick = onPractice,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.Filled.PsychologyAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (topic.status == TopicMasteryStatus.Strong) {
                    "Challenge this topic"
                } else {
                    "Practice this topic"
                },
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun MasteryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NazoBackground.copy(alpha = 0.62f))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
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
private fun NoMatchingTopicsCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = NazoTextSecondary,
            modifier = Modifier.size(28.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "No matching topics",
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Try another name or status filter.",
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
        )
    }
}

@Composable
private fun MasteryMethodCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurfaceVariant)
            .padding(16.dp),
    ) {
        Text(
            text = "How mastery works",
            style = MaterialTheme.typography.titleSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Confidence combines long-term accuracy, the latest answers, repeated evidence, and Confidence Mode self-ratings. A lucky guess carries less weight, while an improving run changes direction quickly.",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
    }
}

private fun masteryRecommendation(topic: TopicMastery): String = when {
    topic.misconceptions > 0 ->
        "Revisit ${topic.misconceptions} confidently held ${if (topic.misconceptions == 1) "miss" else "misses"}; Adaptive will begin gently."
    topic.acknowledgedGaps > 0 ->
        "You identified ${topic.acknowledgedGaps} ${if (topic.acknowledgedGaps == 1) "gap" else "gaps"}; a short Adaptive run can close them."
    topic.uncertainCorrect > 0 ->
        "${topic.uncertainCorrect} correct ${if (topic.uncertainCorrect == 1) "answer was" else "answers were"} uncertain; practice can turn recall into confidence."
    topic.status == TopicMasteryStatus.Improving ->
        "Recent accuracy is ${topic.recentAccuracyPercent}% (${signedPercent(topic.trendDeltaPercent)}); keep the momentum going."
    topic.status == TopicMasteryStatus.NeedsPractice ->
        "Recent accuracy is ${topic.recentAccuracyPercent}%; Adaptive will meet you at a fair starting point."
    topic.status == TopicMasteryStatus.Strong ->
        "Strong evidence across ${topic.answered} answers; Adaptive can push toward harder questions."
    else ->
        "Keep building evidence—${topic.answered} ${if (topic.answered == 1) "answer is" else "answers are"} tracked so far."
}

private fun signedPercent(value: Int): String = when {
    value > 0 -> "+$value%"
    value < 0 -> "$value%"
    else -> "steady"
}

private fun masteryStatusVisual(
    status: TopicMasteryStatus,
): Triple<String, Color, ImageVector> = when (status) {
    TopicMasteryStatus.Strong -> Triple("Strong", NazoSuccess, Icons.Filled.CheckCircle)
    TopicMasteryStatus.Improving -> Triple("Improving", NazoPrimary, Icons.Filled.TrendingUp)
    TopicMasteryStatus.NeedsPractice -> Triple("Needs practice", NazoError, Icons.Filled.PsychologyAlt)
    TopicMasteryStatus.Building -> Triple("Building", NazoTextSecondary, Icons.Filled.Radar)
}
