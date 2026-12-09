package quiz.thaton3app.nazo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quiz.thaton3app.nazo.R
import quiz.thaton3app.nazo.challenge.ChallengePack
import quiz.thaton3app.nazo.challenge.ChallengePackProgress
import quiz.thaton3app.nazo.daily.DailyChallenge
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.ui.components.ChallengePackShelf
import quiz.thaton3app.nazo.ui.components.ContextualEmptyState
import quiz.thaton3app.nazo.ui.components.ContextualEmptyStateArtwork
import quiz.thaton3app.nazo.ui.components.ContextualEmptyStateCard
import quiz.thaton3app.nazo.ui.components.contextualEmptyStateCopy
import quiz.thaton3app.nazo.ui.components.FriendlyRivalHomeCard
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.NazoTransientMessage
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.StreakProtection
import quiz.thaton3app.nazo.progression.StreakRoutine
import quiz.thaton3app.nazo.progression.StreakRoutineProgress
import quiz.thaton3app.nazo.data.settings.QuizCollection
import quiz.thaton3app.nazo.data.settings.QuizCollectionPolicy
import quiz.thaton3app.nazo.data.settings.QuizCollectionSetup
import quiz.thaton3app.nazo.records.RivalGhostProfile
import quiz.thaton3app.nazo.ui.components.NazoModalSheet
import quiz.thaton3app.nazo.ui.components.NazoSlidingSegmentedRow
import quiz.thaton3app.nazo.ui.components.NazoSheetColumn
import quiz.thaton3app.nazo.ui.components.NazoSheetHeader
import quiz.thaton3app.nazo.ui.components.nazoExpressiveCornerPercent
import quiz.thaton3app.nazo.ui.components.rememberNazoExpressivePressState
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.components.AvatarAnchorId
import quiz.thaton3app.nazo.ui.components.ProfileAvatar
import quiz.thaton3app.nazo.ui.components.QuizLaunchOrigin
import quiz.thaton3app.nazo.ui.components.SPARKLE_METEORS
import quiz.thaton3app.nazo.ui.components.SPARKLE_TWINKLE
import quiz.thaton3app.nazo.ui.components.drawMeteorShower
import quiz.thaton3app.nazo.ui.components.drawTwinklingStars
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.home.GentleReturnPath
import quiz.thaton3app.nazo.ui.home.HomeFocusAction
import quiz.thaton3app.nazo.ui.home.PersonalizedHomeFocus
import quiz.thaton3app.nazo.ui.mode.LocalPlaySource
import quiz.thaton3app.nazo.ui.mode.ModeLaunchRoute
import quiz.thaton3app.nazo.ui.mode.NazoMode
import quiz.thaton3app.nazo.ui.mode.modeIdentitySpec
import quiz.thaton3app.nazo.ui.mode.resolveLaunchRoute
import quiz.thaton3app.nazo.ui.theme.*

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    OTAKU_MASTER("Otaku Master"),
    ADAPTIVE("Adaptive"),
}

internal enum class HomeCountControls { Questions, Rounds, None }

internal fun homeCountControls(mode: NazoMode): HomeCountControls = when (mode) {
    NazoMode.QUIZ, NazoMode.CATEGORY_CLIMB, NazoMode.REVERSE_QUIZ,
    NazoMode.CONFIDENCE, NazoMode.VERSUS -> HomeCountControls.Questions
    NazoMode.GUESSING -> HomeCountControls.Rounds
    NazoMode.SURVIVAL, NazoMode.SUDDEN_DEATH, NazoMode.BLITZ -> HomeCountControls.None
}

internal enum class HomePracticeSurface { Hidden, Clear, Action }

internal fun homePracticeSurface(
    mode: NazoMode,
    practiceCount: Int,
    focusAction: HomeFocusAction? = null,
): HomePracticeSurface = when {
    mode != NazoMode.QUIZ -> HomePracticeSurface.Hidden
    practiceCount <= 0 -> HomePracticeSurface.Clear
    focusAction == HomeFocusAction.Practice -> HomePracticeSurface.Hidden
    else -> HomePracticeSurface.Action
}

internal fun homePracticeVisible(
    mode: NazoMode,
    practiceCount: Int,
    focusAction: HomeFocusAction? = null,
): Boolean = homePracticeSurface(mode, practiceCount, focusAction) ==
    HomePracticeSurface.Action

internal fun homeStreakChipVisible(
    streakDays: Int,
    protectionTokens: Int,
    protectionProgress: Int,
): Boolean = streakDays > 0 || protectionTokens > 0 || protectionProgress > 0

internal fun adaptiveDifficultyAvailable(mode: NazoMode): Boolean = mode == NazoMode.QUIZ

/** Adaptive is intentionally Quiz-only; other modes retain their authored rules. */
internal fun homeDifficultyForMode(mode: NazoMode, difficulty: Difficulty): Difficulty =
    if (!adaptiveDifficultyAvailable(mode) && difficulty == Difficulty.ADAPTIVE) Difficulty.MEDIUM
    else difficulty

/** Local content is ready for the launch portal; AI/Guessing own useful loading screens. */
internal fun homeLaunchUsesPortal(route: ModeLaunchRoute): Boolean =
    route == ModeLaunchRoute.Local

internal fun homePrimaryLaunchLabel(mode: NazoMode, route: ModeLaunchRoute): String = when (mode) {
    NazoMode.GUESSING -> "Start Guessing Game"
    NazoMode.CATEGORY_CLIMB -> "Start Category Climb"
    NazoMode.REVERSE_QUIZ -> "Start Reverse Quiz"
    NazoMode.SURVIVAL -> "Start Survival Run"
    NazoMode.SUDDEN_DEATH -> "Enter Sudden Death"
    NazoMode.CONFIDENCE -> "Start Confidence Quiz"
    NazoMode.BLITZ -> "Start 60-Second Blitz"
    NazoMode.VERSUS -> "Start Versus Match"
    NazoMode.QUIZ -> if (route == ModeLaunchRoute.Local) "Generate Quiz" else "Generate AI Quiz"
}

internal data class HomeSetupValidation(
    val launchRoute: ModeLaunchRoute,
    val topicMessage: String? = null,
    val providerMessage: String? = null,
) {
    val canLaunch: Boolean get() =
        (launchRoute == ModeLaunchRoute.Local || launchRoute == ModeLaunchRoute.Ai) &&
            topicMessage == null && providerMessage == null
}

/** Home copy and launch availability derive from the same capability route as orchestration. */
internal fun homeSetupValidation(
    mode: NazoMode,
    topic: String,
    offline: Boolean,
    networkAvailable: Boolean,
    providerReady: Boolean,
    keyWithoutModel: Boolean,
    localTopicAvailable: Boolean,
    cachedSetupAvailable: Boolean = false,
): HomeSetupValidation {
    val route = mode.resolveLaunchRoute(
        offlineMode = offline,
        networkAvailable = networkAvailable,
        providerReady = providerReady,
    )
    when (route) {
        ModeLaunchRoute.NeedsConnection -> {
            val message = if (offline) {
                "${mode.label} is unavailable in Offline mode because its answer set and image are fetched online."
            } else {
                "${mode.label} needs an internet connection because its answer set and image are fetched online."
            }
            return HomeSetupValidation(
                launchRoute = route,
                providerMessage = message,
            )
        }
        ModeLaunchRoute.NeedsProvider -> {
            val offlineAlternative = if (mode.offlineCapability.worksOffline) {
                ", or use Offline mode for built-in topics"
            } else {
                ""
            }
            val providerMessage = if (keyWithoutModel) {
                "Choose a model for your selected AI provider before starting ${mode.label}$offlineAlternative."
            } else {
                "Add an AI provider key and choose a model before starting ${mode.label}$offlineAlternative."
            }
            return HomeSetupValidation(
                launchRoute = route,
                providerMessage = providerMessage,
            )
        }
        ModeLaunchRoute.Local -> {
            val usesQuestionBank = mode.offlineCapability.localSource ==
                LocalPlaySource.BuiltInQuestionBank
            if (
                usesQuestionBank && topic.isNotBlank() &&
                !localTopicAvailable && !cachedSetupAvailable
            ) {
                val normalized = topic.trim()
                val displayTopic = if (normalized.length <= 42) {
                    normalized
                } else {
                    normalized.take(41) + "…"
                }
                return HomeSetupValidation(
                    launchRoute = route,
                    topicMessage = "“$displayTopic” isn’t in the built-in question bank. " +
                        "Choose a suggested topic or clear it for mixed anime.",
                )
            }
        }
        ModeLaunchRoute.Ai -> Unit
    }
    return HomeSetupValidation(launchRoute = route)
}

internal fun challengeSummary(
    mode: NazoMode,
    difficulty: Difficulty,
    questionCount: Int,
    guessingRounds: Int,
): String {
    val formatCount: (Int, String) -> String = { count, noun ->
        "$count $noun${if (count == 1) "" else "s"}"
    }
    val detail = when (mode) {
        NazoMode.CATEGORY_CLIMB -> "4 tiers • ${formatCount(questionCount, "question")}"
        NazoMode.QUIZ, NazoMode.REVERSE_QUIZ, NazoMode.CONFIDENCE, NazoMode.VERSUS ->
            formatCount(questionCount, "question")
        NazoMode.GUESSING -> formatCount(guessingRounds, "round")
        NazoMode.SURVIVAL -> "endless run"
        NazoMode.SUDDEN_DEATH -> "one-life streak"
        NazoMode.BLITZ -> "60-second run"
    }
    return if (mode == NazoMode.CATEGORY_CLIMB) detail else "${difficulty.label} • $detail"
}

internal fun homeCollectionSetup(
    topic: String,
    mode: NazoMode,
    difficulty: Difficulty,
    questionCount: Int,
    guessingRounds: Int,
): QuizCollectionSetup = QuizCollectionSetup(
    topic = topic,
    mode = mode.name,
    difficulty = if (mode == NazoMode.CATEGORY_CLIMB) Difficulty.MEDIUM.label else difficulty.label,
    amount = when (homeCountControls(mode)) {
        HomeCountControls.Questions -> questionCount
        HomeCountControls.Rounds -> guessingRounds
        HomeCountControls.None -> 0
    },
)

internal fun quizCollectionHeadline(collection: QuizCollection): String =
    collection.topic.ifBlank { "Mixed anime" }

/** Compact, complete setup identity used by reusable preset chips. */
internal fun quizCollectionPresetSummary(collection: QuizCollection): String {
    val mode = when (collection.mode) {
        NazoMode.QUIZ.name -> null
        NazoMode.CATEGORY_CLIMB.name -> "Climb"
        NazoMode.REVERSE_QUIZ.name -> "Reverse"
        NazoMode.GUESSING.name -> "Guessing"
        NazoMode.SURVIVAL.name -> "Survival"
        NazoMode.SUDDEN_DEATH.name -> "Sudden Death"
        NazoMode.CONFIDENCE.name -> "Confidence"
        NazoMode.BLITZ.name -> "Blitz"
        NazoMode.VERSUS.name -> "Versus"
        else -> collection.mode.replace('_', ' ').trim().takeIf { it.isNotBlank() }
    }
    val difficulty = collection.difficulty.takeUnless {
        collection.mode == NazoMode.CATEGORY_CLIMB.name
    }
    val length = when (collection.mode) {
        NazoMode.SURVIVAL.name -> "∞"
        NazoMode.SUDDEN_DEATH.name -> "1 life"
        NazoMode.BLITZ.name -> "60s"
        else -> collection.amount.takeIf { it > 0 }?.toString()
    }
    return listOfNotNull(
        quizCollectionHeadline(collection),
        mode,
        difficulty,
        length,
    ).joinToString(" · ")
}

internal fun quizCollectionDetail(collection: QuizCollection): String {
    val mode = NazoMode.entries.firstOrNull { it.name == collection.mode }?.label ?: "Quiz"
    val length = when (collection.mode) {
        NazoMode.QUIZ.name, NazoMode.CATEGORY_CLIMB.name, NazoMode.REVERSE_QUIZ.name,
        NazoMode.CONFIDENCE.name, NazoMode.VERSUS.name ->
            "${collection.amount} question${if (collection.amount == 1) "" else "s"}"
        NazoMode.GUESSING.name ->
            "${collection.amount} round${if (collection.amount == 1) "" else "s"}"
        NazoMode.SURVIVAL.name -> "Endless"
        NazoMode.SUDDEN_DEATH.name -> "One life"
        NazoMode.BLITZ.name -> "60 seconds"
        else -> ""
    }
    val difficulty = collection.difficulty.takeUnless {
        collection.mode == NazoMode.CATEGORY_CLIMB.name
    }.orEmpty()
    return listOf(mode, difficulty, length).filter { it.isNotBlank() }.joinToString(" • ")
}

internal enum class CollectionLoadStep(val label: String) {
    Mode("SETTING MODE"),
    Topic("TYPING TOPIC"),
    Difficulty("SETTING DIFFICULTY"),
    Length("SETTING LENGTH"),
}

internal data class CollectionLoadProgress(
    val collectionId: String,
    val step: CollectionLoadStep,
)

/** Bounded, Unicode-safe frames for the staged topic typing effect. */
internal fun collectionTopicRevealFrames(
    topic: String,
    maxFrames: Int = 24,
): List<String> {
    require(maxFrames > 0)
    val codePoints = topic.codePoints().toArray()
    if (codePoints.isEmpty()) return listOf("")
    val frameCount = minOf(codePoints.size, maxFrames)
    return (1..frameCount).map { frame ->
        val visibleCount = (frame * codePoints.size + frameCount - 1) / frameCount
        buildString {
            repeat(visibleCount) { index -> appendCodePoint(codePoints[index]) }
        }
    }
}

/** Unicode-safe, bounded type-in frames for a topic chosen from a chip. */
internal fun topicSelectionRevealFrames(
    topic: String,
    motionAllowed: Boolean,
): List<String> = if (motionAllowed) {
    collectionTopicRevealFrames(topic, maxFrames = 18)
} else {
    listOf(topic)
}

/** Keeps short names readable while bounding long-name animation time. */
internal fun topicSelectionFrameDelayMillis(frameCount: Int): Long =
    (420L / frameCount.coerceAtLeast(1)).coerceIn(24L, 56L)

internal fun topicSelectionDisplayTopic(
    committedTopic: String,
    pendingSelection: String?,
): String = pendingSelection ?: committedTopic

/** Places the editable cursor after every staged frame, including surrogate pairs. */
internal fun topicSelectionFieldValue(topic: String): TextFieldValue = TextFieldValue(
    text = topic,
    selection = TextRange(topic.length),
)

private data class AnimatedTopicEntry(
    val value: TextFieldValue,
    val selectedTopic: String,
    val onManualChange: (TextFieldValue) -> Unit,
    val onSelection: (String) -> Unit,
)

/**
 * Selects a chip immediately, then animates its text before committing the
 * final topic. Intermediate frames remain local so partial names such as
 * "One P" cannot flash validation errors or enter recent-topic history.
 */
@Composable
private fun rememberAnimatedTopicEntry(
    topic: String,
    reduceMotion: Boolean,
    onTopicChange: (String) -> Unit,
    onSelectionComplete: () -> Unit,
): AnimatedTopicEntry {
    val scope = rememberCoroutineScope()
    val latestTopicChange by rememberUpdatedState(onTopicChange)
    val latestSelectionComplete by rememberUpdatedState(onSelectionComplete)
    var fillJob by remember { mutableStateOf<Job?>(null) }
    var fieldValue by remember { mutableStateOf(topicSelectionFieldValue(topic)) }
    var selectionAnimating by remember { mutableStateOf(false) }
    var pendingSelection by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(topic) {
        if (!selectionAnimating && fieldValue.text != topic) {
            fieldValue = topicSelectionFieldValue(topic)
        }
    }
    LaunchedEffect(topic, pendingSelection, selectionAnimating) {
        val selected = pendingSelection
        if (
            !selectionAnimating &&
            selected != null &&
            topic.trim().equals(selected.trim(), ignoreCase = true)
        ) {
            pendingSelection = null
        }
    }

    return AnimatedTopicEntry(
        value = fieldValue,
        selectedTopic = topicSelectionDisplayTopic(topic, pendingSelection),
        onManualChange = { value ->
            val wasAnimating = selectionAnimating
            val textChanged = value.text != fieldValue.text
            fillJob?.cancel()
            fillJob = null
            selectionAnimating = false
            pendingSelection = null
            if (textChanged) {
                fieldValue = value
                latestTopicChange(value.text)
            } else if (wasAnimating) {
                // A cursor-only gesture cancels staging without committing a
                // partial chip label to validation or recent-topic history.
                fieldValue = topicSelectionFieldValue(topic)
            } else {
                fieldValue = value
            }
        },
        onSelection = { selected ->
            fillJob?.cancel()
            fillJob = null
            pendingSelection = selected
            val frames = topicSelectionRevealFrames(selected, motionAllowed = !reduceMotion)
            fieldValue = topicSelectionFieldValue(frames.first())
            if (reduceMotion) {
                selectionAnimating = false
                latestTopicChange(selected)
                latestSelectionComplete()
            } else {
                selectionAnimating = true
                fillJob = scope.launch {
                    val frameDelay = topicSelectionFrameDelayMillis(frames.size)
                    frames.drop(1).forEach { frame ->
                        delay(frameDelay)
                        fieldValue = topicSelectionFieldValue(frame)
                    }
                    latestTopicChange(selected)
                    selectionAnimating = false
                    fillJob = null
                    latestSelectionComplete()
                }
            }
        },
    )
}

private val HOME_TOPIC_STARTERS = listOf(
    "Naruto",
    "One Piece",
    "Jujutsu Kaisen",
    "Characters",
)

/** Curated empty-state starters, then a bounded autocomplete tray while typing. */
internal fun homeTopicSuggestions(topic: String, available: List<String>): List<String> {
    val query = topic.trim()
    if (query.isEmpty()) {
        return HOME_TOPIC_STARTERS.mapNotNull { starter ->
            available.firstOrNull { it.equals(starter, ignoreCase = true) }
        }
    }
    return available.filter { it.contains(query, ignoreCase = true) }.take(8)
}

/**
 * Defensive display boundary for the durable recent-topic trail.
 *
 * Normal gameplay already stores this list newest-first and deduplicated, but
 * restored older backups can contain whitespace, casing variants, or the
 * internal Unknown fallback. Home never lets those crowd the one-tap row.
 */
internal fun homeRecentTopics(topics: List<String>): List<String> = topics.asSequence()
    .map(String::trim)
    .filter { it.isNotEmpty() && !it.equals("Unknown", ignoreCase = true) }
    .distinctBy { it.lowercase(Locale.ROOT) }
    .take(QuizStats.RECENT_TOPIC_LIMIT)
    .toList()

/** Focused Home gives the active suggestion tray sole ownership of this space. */
internal fun focusedHomeRecentTopicsVisible(
    recentTopics: List<String>,
    topicFieldFocused: Boolean,
): Boolean = recentTopics.isNotEmpty() && !topicFieldFocused

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    apiKeyActive: Boolean,
    /** A key is stored but nothing is generation-ready (no model selected). */
    apiKeyPresentWithoutModel: Boolean = false,
    activeProvider: String? = null,
    offline: Boolean = false,
    networkAvailable: Boolean = true,
    /** Exact generated setup that remains playable while offline. */
    cachedSetupAvailable: Boolean = false,
    /** Generate-button tap effect: SPARKLE_TWINKLE or SPARKLE_METEORS. */
    sparkleStyle: String = SPARKLE_TWINKLE,
    onSettingsClick: () -> Unit = {},
    profileName: String = "",
    profilePictureUri: String? = null,
    onProfileClick: () -> Unit = {},
    onStartQuiz: (topic: String, difficulty: String, count: Int) -> Unit,
    /** Lets the app-level overlay cover navigation before this launch action runs. */
    onLaunchPortal: (QuizLaunchOrigin, String, () -> Unit) -> Unit = { _, _, launch -> launch() },
    topic: String = "",
    recentTopics: List<String> = emptyList(),
    difficultyName: String = Difficulty.MEDIUM.name,
    questionCount: Int = 5,
    onTopicChange: (String) -> Unit = {},
    onDifficultyChange: (String) -> Unit = {},
    onQuestionCountChange: (Int) -> Unit = {},
    mode: String = NazoMode.QUIZ.name,
    onModeChange: (String) -> Unit = {},
    guessingRounds: Int = 3,
    onGuessingRoundsChange: (Int) -> Unit = {},
    quizCollections: List<QuizCollection> = emptyList(),
    challengePacks: List<ChallengePack> = emptyList(),
    challengePackProgress: List<ChallengePackProgress> = emptyList(),
    onStartChallengePack: (ChallengePack) -> Unit = {},
    onDeleteCollection: (QuizCollection) -> Boolean = { false },
    onRestoreCollection: (QuizCollection, Int) -> Boolean = { _, _ -> false },
    /** Turns false before AnimatedContent disposes an outgoing Home screen. */
    active: Boolean = true,
    challengePackCount: Int = 0,
    onOpenLibrary: () -> Unit = {},
    classicLayout: Boolean = false,
    onSaveCollection: (QuizCollectionSetup) -> Unit = {},
    onStartGuessing: (topic: String, difficulty: String, rounds: Int) -> Unit = { _, _, _ -> },
    onStartSurvival: (topic: String, difficulty: String) -> Unit = { _, _ -> },
    onStartSuddenDeath: (topic: String, difficulty: String) -> Unit = { _, _ -> },
    onStartCategoryClimb: (topic: String, count: Int) -> Unit = { _, _ -> },
    onStartReverseQuiz: (topic: String, difficulty: String, count: Int) -> Unit = { _, _, _ -> },
    onStartConfidence: (topic: String, difficulty: String, count: Int) -> Unit = { _, _, _ -> },
    onStartBlitz: (topic: String, difficulty: String) -> Unit = { _, _ -> },
    onStartVersus: (topic: String, difficulty: String, count: Int) -> Unit = { _, _, _ -> },
    configuredProviders: List<String> = emptyList(),
    onSelectProvider: (String) -> Unit = {},
    onManageClick: () -> Unit = {},
    dailyCompleted: Boolean = false,
    dailyScore: Int = 0,
    dailyBonus: Int = 0,
    dailyChallengeCode: String? = DailyChallenge.challengeCodeForToday(),
    personalizedFocus: PersonalizedHomeFocus = PersonalizedHomeFocus(
        action = HomeFocusAction.Daily,
        title = "Climb today's Daily Ladder",
        reason = "Five questions with bonus XP.",
    ),
    gentleReturn: GentleReturnPath? = null,
    onGentleReturnAcknowledged: (lastActivityEpochDay: Long) -> Unit = {},
    onPlayDaily: () -> Unit = {},
    streakDays: Int = 0,
    bestStreakDays: Int = 0,
    lastQuizEpochDay: Long? = null,
    streakProtectionTokens: Int = 0,
    streakProtectionProgress: Int = 0,
    protectedStreakEpochDay: Long? = null,
    streakRoutine: StreakRoutine = StreakRoutine.Daily,
    streakRoutineProgress: StreakRoutineProgress = StreakRoutineProgress(
        routine = StreakRoutine.Daily,
        completedDays = 0,
        targetDays = 7,
        playedToday = false,
        isEligibleToday = true,
        remainingOpportunityDays = 1,
    ),
    onStreakRoutineChange: (StreakRoutine) -> Unit = {},
    rivalGhost: RivalGhostProfile? = null,
    totalQuizzes: Int = 0,
    practiceCount: Int = 0,
    onStartPractice: () -> Unit = {},
) {
    val difficulty = Difficulty.valueOf(difficultyName)
    val nazoMode = NazoMode.entries.firstOrNull { it.name == mode } ?: NazoMode.QUIZ
    val displayedRecentTopics = remember(recentTopics) { homeRecentTopics(recentTopics) }
    val currentCollectionSetup = homeCollectionSetup(
        topic = topic,
        mode = nazoMode,
        difficulty = difficulty,
        questionCount = questionCount,
        guessingRounds = guessingRounds,
    )
    val currentSetupSaved = quizCollections.any {
        QuizCollectionPolicy.matches(it, currentCollectionSetup)
    }
    val collectionLimitReached = !currentSetupSaved &&
        quizCollections.size >= QuizCollectionPolicy.MAX_COLLECTIONS
    val localTopicAvailable = remember(topic) {
        LocalQuestionBank.hasQuestionsFor(topic)
    }
    val setupValidation = homeSetupValidation(
        mode = nazoMode,
        topic = topic,
        offline = offline,
        networkAvailable = networkAvailable,
        providerReady = apiKeyActive,
        keyWithoutModel = apiKeyPresentWithoutModel,
        localTopicAvailable = localTopicAvailable,
        cachedSetupAvailable = cachedSetupAvailable,
    )
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberSystemReduceMotion()
    val scope = rememberCoroutineScope()
    var collectionLoadProgress by remember { mutableStateOf<CollectionLoadProgress?>(null) }
    var lastVisibleCollections by remember { mutableStateOf(quizCollections) }
    SideEffect {
        if (quizCollections.isNotEmpty()) lastVisibleCollections = quizCollections
    }
    val collectionUndoState = rememberCollectionUndoState(quizCollections)
    LaunchedEffect(active) {
        if (!active) collectionUndoState.clear()
    }
    val deleteCollection: (QuizCollection) -> Unit = { collection ->
        collectionUndoState.delete(collection, quizCollections, onDeleteCollection)
    }
    val undoCollection: (PendingCollectionUndo) -> Unit = { pending ->
        if (collectionUndoState.restore(pending, quizCollections, onRestoreCollection)) {
            Haptics.soft(context)
        }
    }
    val toggleCurrentCollection: () -> Unit = {
        if (active && collectionLoadProgress == null) {
            val savedCollection = quizCollections.firstOrNull {
                QuizCollectionPolicy.matches(it, currentCollectionSetup)
            }
            val pendingCollection = collectionUndoState.pending.lastOrNull {
                QuizCollectionPolicy.matches(it.collection, currentCollectionSetup)
            }
            when {
                savedCollection != null -> {
                    Haptics.light(context)
                    deleteCollection(savedCollection)
                }
                pendingCollection != null -> undoCollection(pendingCollection)
                !collectionLimitReached -> {
                    Haptics.light(context)
                    onSaveCollection(currentCollectionSetup)
                }
            }
        }
    }
    var showProviderSheet by remember { mutableStateOf(false) }
    var showModeSheet by remember { mutableStateOf(false) }
    var showSetupSheet by remember { mutableStateOf(false) }
    var showGentleReturnSheet by rememberSaveable(gentleReturn?.lastActivityEpochDay) {
        mutableStateOf(gentleReturn != null)
    }
    var focusPortalOrigin by remember { mutableStateOf<QuizLaunchOrigin?>(null) }
    var practicePortalOrigin by remember { mutableStateOf<QuizLaunchOrigin?>(null) }

    fun launchReadyChallenge(
        origin: QuizLaunchOrigin?,
        label: String,
        launch: () -> Unit,
    ) {
        if (origin == null) launch() else onLaunchPortal(origin, label, launch)
    }

    fun launchDailyFromFocus() {
        if (collectionLoadProgress != null || dailyCompleted) return
        launchReadyChallenge(
            origin = focusPortalOrigin,
            label = "Play Daily Ladder",
            launch = onPlayDaily,
        )
    }

    fun launchPersonalizedFocus(focus: PersonalizedHomeFocus = personalizedFocus) {
        if (collectionLoadProgress != null) return
        when (focus.action) {
            HomeFocusAction.Daily -> launchDailyFromFocus()
            HomeFocusAction.Practice -> launchReadyChallenge(
                origin = focusPortalOrigin,
                label = "Practice your misses",
                launch = onStartPractice,
            )
            HomeFocusAction.TopicQuiz -> {
                val focusDifficulty = Difficulty.entries.firstOrNull {
                    it.label.equals(focus.difficulty, ignoreCase = true)
                } ?: Difficulty.ADAPTIVE
                onModeChange(NazoMode.QUIZ.name)
                onTopicChange(focus.topic)
                onDifficultyChange(focusDifficulty.name)
                onQuestionCountChange(focus.questionCount)
                launchReadyChallenge(
                    origin = focusPortalOrigin.takeIf { offline },
                    label = focus.title,
                ) {
                    onStartQuiz(
                        focus.topic,
                        focusDifficulty.label,
                        focus.questionCount,
                    )
                }
            }
        }
    }

    fun applyCollection(collection: QuizCollection) {
        if (collectionLoadProgress != null) return
        val savedMode = NazoMode.entries.firstOrNull { it.name == collection.mode } ?: return
        val savedDifficulty = Difficulty.entries.firstOrNull {
            it.label.equals(collection.difficulty, ignoreCase = true)
        } ?: return
        val supportedDifficulty = homeDifficultyForMode(savedMode, savedDifficulty)
        fun applyLength() {
            when (homeCountControls(savedMode)) {
                HomeCountControls.Questions -> onQuestionCountChange(collection.amount)
                HomeCountControls.Rounds -> onGuessingRoundsChange(collection.amount)
                HomeCountControls.None -> Unit
            }
        }

        Haptics.light(context)
        focusManager.clearFocus()
        if (reduceMotion) {
            onModeChange(savedMode.name)
            onTopicChange(collection.topic)
            onDifficultyChange(supportedDifficulty.name)
            applyLength()
            return
        }

        collectionLoadProgress = CollectionLoadProgress(collection.id, CollectionLoadStep.Mode)
        scope.launch {
            try {
                onModeChange(savedMode.name)
                delay(240)

                collectionLoadProgress = CollectionLoadProgress(
                    collection.id,
                    CollectionLoadStep.Topic,
                )
                onTopicChange("")
                val topicFrames = collectionTopicRevealFrames(collection.topic)
                val frameDelay = (520L / topicFrames.size.coerceAtLeast(1)).coerceIn(18L, 48L)
                topicFrames.forEach { frame ->
                    onTopicChange(frame)
                    delay(frameDelay)
                }
                delay(80)

                collectionLoadProgress = CollectionLoadProgress(
                    collection.id,
                    CollectionLoadStep.Difficulty,
                )
                onDifficultyChange(supportedDifficulty.name)
                delay(240)

                if (homeCountControls(savedMode) != HomeCountControls.None) {
                    collectionLoadProgress = CollectionLoadProgress(
                        collection.id,
                        CollectionLoadStep.Length,
                    )
                    applyLength()
                    delay(180)
                }
            } finally {
                collectionLoadProgress = null
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val modeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val setupSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gentleReturnSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Smooth dismiss helpers let each slide-down finish before its sheet unmounts.
    fun dismissSheet(onComplete: () -> Unit = {}) {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            showProviderSheet = false
            onComplete()
        }
    }

    fun dismissModeSheet(onComplete: () -> Unit = {}) {
        scope.launch {
            modeSheetState.hide()
        }.invokeOnCompletion {
            showModeSheet = false
            onComplete()
        }
    }

    fun dismissGentleReturn(startNextStep: Boolean = false) {
        val returnPath = gentleReturn ?: return
        scope.launch {
            gentleReturnSheetState.hide()
        }.invokeOnCompletion {
            showGentleReturnSheet = false
            onGentleReturnAcknowledged(returnPath.lastActivityEpochDay)
            if (startNextStep) launchPersonalizedFocus(returnPath.nextStep)
        }
    }

    val landscape = isLandscape()
    val avatarOverscrollEffect = rememberOverscrollEffect()
    val videoAvatarOverscrolling = avatarOverscrollEffect?.isInProgress == true

    // Keep the last non-null copy mounted while AnimatedVisibility runs its
    // exit. Reading the nullable live value inside the animation used to drop
    // the warning content one frame before its container could fade/shrink.
    val retainedProviderMessage = retainedValidationMessage(setupValidation.providerMessage)

    // Home is a launchpad: the custom builder is always ahead of reusable
    // content. Packs and Collections live one tap away in Play Library.
    val providerSetupNotice: @Composable () -> Unit = {
        AnimatedVisibility(
            visible = setupValidation.providerMessage != null,
            enter = if (reduceMotion) {
                fadeIn(tween(1))
            } else {
                fadeIn(tween(150, easing = FastOutSlowInEasing)) +
                    expandVertically(tween(220, easing = FastOutSlowInEasing))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(1))
            } else {
                fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                    shrinkVertically(tween(220, easing = FastOutSlowInEasing))
            },
            label = "providerSetupValidation",
        ) {
            retainedProviderMessage?.let { message ->
                Column {
                    Spacer(Modifier.height(8.dp))
                    SetupValidationNotice(
                        message = message,
                        onClick = if (!offline && networkAvailable) {
                            { showProviderSheet = true }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    val launchpadLeftContent: @Composable () -> Unit = {
        Spacer(Modifier.height(16.dp))

        HomeHeader(
            onSettingsClick = onSettingsClick,
            profileName = profileName,
            profilePictureUri = profilePictureUri,
            onProfileClick = onProfileClick,
            videoAvatarOverscrolling = videoAvatarOverscrolling,
        )

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ApiKeyBadge(
                active = apiKeyActive,
                activeProvider = activeProvider,
                offline = offline,
                keyWithoutModel = apiKeyPresentWithoutModel,
                onClick = if (offline) null else ({ showProviderSheet = true }),
            )
            Spacer(Modifier.weight(1f))
            if (homeStreakChipVisible(streakDays, streakProtectionTokens, streakProtectionProgress)) {
                StreakFlameChip(
                    streakDays = streakDays,
                    bestStreakDays = bestStreakDays,
                    lastQuizEpochDay = lastQuizEpochDay,
                    streakProtectionTokens = streakProtectionTokens,
                    streakProtectionProgress = streakProtectionProgress,
                    protectedStreakEpochDay = protectedStreakEpochDay,
                    streakRoutine = streakRoutine,
                    streakRoutineProgress = streakRoutineProgress,
                    onStreakRoutineChange = onStreakRoutineChange,
                    totalQuizzes = totalQuizzes,
                )
            }
        }
        providerSetupNotice()

        Spacer(Modifier.height(14.dp))
        HomeGameLaunchpad(
            mode = nazoMode,
            topic = topic,
            recentTopics = displayedRecentTopics,
            difficulty = difficulty,
            questionCount = questionCount,
            guessingRounds = guessingRounds,
            sparkleStyle = sparkleStyle,
            validation = setupValidation,
            setupSaved = currentSetupSaved,
            collectionLimitReached = collectionLimitReached,
            rivalGhost = rivalGhost,
            onModeClick = {
                Haptics.light(context)
                showModeSheet = true
            },
            onSetupClick = {
                Haptics.light(context)
                showSetupSheet = true
            },
            onTopicChange = onTopicChange,
            onSaveSetup = toggleCurrentCollection,
            onLaunchPortal = onLaunchPortal,
            onStart = {
                when (nazoMode) {
                    NazoMode.GUESSING -> onStartGuessing(topic, difficulty.label, guessingRounds)
                    NazoMode.SURVIVAL -> onStartSurvival(topic, difficulty.label)
                    NazoMode.SUDDEN_DEATH -> onStartSuddenDeath(topic, difficulty.label)
                    NazoMode.CATEGORY_CLIMB -> onStartCategoryClimb(topic, questionCount)
                    NazoMode.REVERSE_QUIZ -> onStartReverseQuiz(topic, difficulty.label, questionCount)
                    NazoMode.CONFIDENCE -> onStartConfidence(topic, difficulty.label, questionCount)
                    NazoMode.BLITZ -> onStartBlitz(topic, difficulty.label)
                    NazoMode.VERSUS -> onStartVersus(topic, difficulty.label, questionCount)
                    else -> onStartQuiz(topic, difficulty.label, questionCount)
                }
            },
        )
    }

    val launchpadRightContent: @Composable () -> Unit = {
        if (landscape) Spacer(Modifier.height(16.dp))
        PersonalizedHomeFocusCard(
            focus = personalizedFocus,
            dailyCompleted = dailyCompleted,
            dailyScore = dailyScore,
            dailyBonus = dailyBonus,
            dailyChallengeCode = dailyChallengeCode,
            enabled = true,
            motionAllowed = !reduceMotion,
            onPrimaryClick = { launchPersonalizedFocus() },
            onDailyClick = ::launchDailyFromFocus,
            modifier = Modifier.onGloballyPositioned { coordinates ->
                focusPortalOrigin = QuizLaunchOrigin.from(coordinates.boundsInRoot())
            },
        )

        Spacer(Modifier.height(12.dp))
        HomeQuickPaths(
            challengePackCount = challengePackCount,
            collectionCount = quizCollections.size,
            practiceCount = practiceCount,
            practiceSurface = homePracticeSurface(
                mode = nazoMode,
                practiceCount = practiceCount,
                focusAction = personalizedFocus.action,
            ),
            onOpenLibrary = onOpenLibrary,
            onPractice = { origin ->
                launchReadyChallenge(
                    origin = origin,
                    label = "Practice your misses",
                    launch = onStartPractice,
                )
            },
        )
        Spacer(Modifier.height(16.dp))
    }

    // The classic option intentionally reconstructs the familiar pre-launchpad
    // hierarchy, including its on-Home pack and Collection shelves. It shares
    // the same durable setup state and launch coordinator as the new default.
    val classicLeftContent: @Composable () -> Unit = {
        Spacer(Modifier.height(16.dp))
        HomeHeader(
            onSettingsClick = onSettingsClick,
            profileName = profileName,
            profilePictureUri = profilePictureUri,
            onProfileClick = onProfileClick,
            videoAvatarOverscrolling = videoAvatarOverscrolling,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ApiKeyBadge(
                active = apiKeyActive,
                activeProvider = activeProvider,
                offline = offline,
                keyWithoutModel = apiKeyPresentWithoutModel,
                onClick = if (offline) null else ({ showProviderSheet = true }),
            )
            Spacer(Modifier.weight(1f))
            if (homeStreakChipVisible(streakDays, streakProtectionTokens, streakProtectionProgress)) {
                StreakFlameChip(
                    streakDays = streakDays,
                    bestStreakDays = bestStreakDays,
                    lastQuizEpochDay = lastQuizEpochDay,
                    streakProtectionTokens = streakProtectionTokens,
                    streakProtectionProgress = streakProtectionProgress,
                    protectedStreakEpochDay = protectedStreakEpochDay,
                    streakRoutine = streakRoutine,
                    streakRoutineProgress = streakRoutineProgress,
                    onStreakRoutineChange = onStreakRoutineChange,
                    totalQuizzes = totalQuizzes,
                )
            }
        }
        providerSetupNotice()
        Spacer(Modifier.height(16.dp))
        PersonalizedHomeFocusCard(
            focus = personalizedFocus,
            dailyCompleted = dailyCompleted,
            dailyScore = dailyScore,
            dailyBonus = dailyBonus,
            dailyChallengeCode = dailyChallengeCode,
            enabled = collectionLoadProgress == null,
            motionAllowed = !reduceMotion,
            onPrimaryClick = { launchPersonalizedFocus() },
            onDailyClick = ::launchDailyFromFocus,
            modifier = Modifier.onGloballyPositioned { coordinates ->
                focusPortalOrigin = QuizLaunchOrigin.from(coordinates.boundsInRoot())
            },
        )
        Spacer(Modifier.height(16.dp))
        SectionLabel("MODE")
        Spacer(Modifier.height(8.dp))
        AnimatedContent(
            targetState = nazoMode,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(90)) togetherWith fadeOut(tween(70))
                } else {
                    (slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it / 4 } + fadeIn())
                        .togetherWith(slideOutVertically { -it / 4 } + fadeOut())
                }
            },
            label = "classicModeIdentity",
        ) { selectedMode ->
            ModeIdentityCard(
                mode = selectedMode,
                onClick = {
                    Haptics.light(context)
                    showModeSheet = true
                },
            )
        }
    }

    val classicRightContent: @Composable () -> Unit = {
        if (landscape) Spacer(Modifier.height(16.dp))

        if (challengePacks.isNotEmpty()) {
            ChallengePackShelf(
                packs = challengePacks,
                progress = challengePackProgress,
                motionAllowed = !reduceMotion,
                onStart = { pack, origin ->
                    if (collectionLoadProgress == null) {
                        Haptics.light(context)
                        onLaunchPortal(origin, "Start ${pack.title}") {
                            onStartChallengePack(pack)
                        }
                    }
                },
            )
            Spacer(Modifier.height(16.dp))
        }

        val displayedCollections = if (quizCollections.isNotEmpty()) {
            quizCollections
        } else {
            lastVisibleCollections
        }
        AnimatedVisibility(
            visible = quizCollections.isNotEmpty(),
            enter = if (reduceMotion) {
                fadeIn(tween(90))
            } else {
                fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                    )
            },
            exit = if (reduceMotion) {
                fadeOut(tween(70))
            } else {
                fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                    )
            },
            label = "classicCollectionsShelfVisibility",
        ) {
            Column(Modifier.fillMaxWidth()) {
                QuizCollectionsShelf(
                    collections = displayedCollections,
                    motionAllowed = !reduceMotion,
                    loadProgress = collectionLoadProgress,
                    onApply = ::applyCollection,
                    onDelete = { collection ->
                        if (active && collectionLoadProgress == null) {
                            Haptics.light(context)
                            deleteCollection(collection)
                        }
                    },
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        TopicInputCard(
            topic = topic,
            recentTopics = displayedRecentTopics,
            validationMessage = setupValidation.topicMessage,
            onTopicChange = onTopicChange,
        )
        Spacer(Modifier.height(16.dp))
        ChallengeSetupCard(
            mode = nazoMode,
            difficulty = difficulty,
            questionCount = questionCount,
            guessingRounds = guessingRounds,
            reduceMotion = reduceMotion,
            setupSaved = currentSetupSaved,
            collectionLimitReached = collectionLimitReached,
            collectionLoading = collectionLoadProgress != null,
            onSaveSetup = toggleCurrentCollection,
            onDifficultySelected = { level ->
                if (difficulty != level) Haptics.light(context)
                onDifficultyChange(level.name)
            },
            onQuestionCountSelected = { count ->
                if (questionCount != count) Haptics.light(context)
                onQuestionCountChange(count)
            },
            onGuessingRoundsSelected = { count ->
                if (guessingRounds != count) Haptics.light(context)
                onGuessingRoundsChange(count)
            },
        )

        AnimatedVisibility(
            visible = rivalGhost != null && nazoMode == NazoMode.QUIZ,
            enter = fadeIn(tween(if (reduceMotion) 90 else 180)) +
                expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = tween(if (reduceMotion) 1 else 240),
                ),
            exit = fadeOut(tween(if (reduceMotion) 70 else 140)) +
                shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = tween(if (reduceMotion) 1 else 200),
                ),
            label = "classicFriendlyRivalVisibility",
        ) {
            rivalGhost?.let { ghost ->
                Column(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(14.dp))
                    FriendlyRivalHomeCard(profile = ghost)
                }
            }
        }

        val practiceSurface = homePracticeSurface(
            mode = nazoMode,
            practiceCount = practiceCount,
            focusAction = personalizedFocus.action,
        )
        AnimatedVisibility(
            visible = practiceSurface != HomePracticeSurface.Hidden,
            enter = if (reduceMotion) {
                fadeIn(tween(90))
            } else {
                fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = tween(240, easing = FastOutSlowInEasing),
                    )
            },
            exit = if (reduceMotion) {
                fadeOut(tween(70))
            } else {
                fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    )
            },
            label = "classicPracticeVisibility",
        ) {
            Column(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(14.dp))
                when (practiceSurface) {
                    HomePracticeSurface.Clear -> ContextualEmptyStateCard(
                        state = ContextualEmptyState.PracticeClear,
                        accent = NazoSuccess,
                    )
                    HomePracticeSurface.Action -> PracticeMissesButton(
                        practiceCount = practiceCount,
                        onClick = {
                            launchReadyChallenge(
                                origin = practicePortalOrigin,
                                label = "Practice your misses",
                                launch = onStartPractice,
                            )
                        },
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            practicePortalOrigin = QuizLaunchOrigin.from(coordinates.boundsInRoot())
                        },
                    )
                    HomePracticeSurface.Hidden -> Unit
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        GenerateButton(
            sparkleStyle = sparkleStyle,
            portalEnabled = homeLaunchUsesPortal(setupValidation.launchRoute),
            onLaunchPortal = onLaunchPortal,
            enabled = collectionLoadProgress == null && setupValidation.canLaunch,
            label = if (collectionLoadProgress != null) {
                "Applying saved setup…"
            } else {
                homePrimaryLaunchLabel(nazoMode, setupValidation.launchRoute)
            },
            onClick = {
                when (nazoMode) {
                    NazoMode.GUESSING -> onStartGuessing(topic, difficulty.label, guessingRounds)
                    NazoMode.SURVIVAL -> onStartSurvival(topic, difficulty.label)
                    NazoMode.SUDDEN_DEATH -> onStartSuddenDeath(topic, difficulty.label)
                    NazoMode.CATEGORY_CLIMB -> onStartCategoryClimb(topic, questionCount)
                    NazoMode.REVERSE_QUIZ -> onStartReverseQuiz(topic, difficulty.label, questionCount)
                    NazoMode.CONFIDENCE -> onStartConfidence(topic, difficulty.label, questionCount)
                    NazoMode.BLITZ -> onStartBlitz(topic, difficulty.label)
                    NazoMode.VERSUS -> onStartVersus(topic, difficulty.label, questionCount)
                    else -> onStartQuiz(topic, difficulty.label, questionCount)
                }
            },
        )
        Spacer(Modifier.height(16.dp))
    }

    val leftContent: @Composable () -> Unit =
        if (classicLayout) classicLeftContent else launchpadLeftContent
    val rightContent: @Composable () -> Unit =
        if (classicLayout) classicRightContent else launchpadRightContent

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (landscape) {
            // Two-column landscape layout.
            //
            // Each pane owns its OWN scroll state. Putting the Row inside one
            // shared verticalScroll made both columns move together, so the
            // shorter side dragged empty space past the taller one — and the
            // Row was then measured with infinite height, which defeats the
            // weight(1f) split.
            val leftScroll = rememberScrollState()
            val rightScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 900.dp) // Generous width constraint for landscape
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        // Keep the platform stretch. While it is active the
                        // app-level MP4 layer yields to the in-tree poster, so
                        // one circle stretches with the rest of the pane.
                        .verticalScroll(leftScroll, overscrollEffect = avatarOverscrollEffect)
                        .padding(bottom = 20.dp)
                ) {
                    leftContent()
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rightScroll)
                        .padding(bottom = 20.dp)
                ) {
                    rightContent()
                }
            }
        } else {
            val scrollState = rememberScrollState()
            // Render the standard single-column layout in portrait
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    // Preserve the platform stretch; its progress temporarily
                    // swaps the native video layer for the transformed poster.
                    .verticalScroll(scrollState, overscrollEffect = avatarOverscrollEffect)
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp)
            ) {
                leftContent()
                // Spacer separating the sections dynamically when in portrait
                Spacer(Modifier.height(16.dp))
                rightContent()
            }
        }

        CollectionUndoHost(
            pending = collectionUndoState.pending.takeIf { active }.orEmpty(),
            onUndo = undoCollection,
            bottomPadding = if (landscape) 16.dp else 96.dp,
        )

        if (showGentleReturnSheet && gentleReturn != null) {
            NazoModalSheet(
                onDismissRequest = {
                    showGentleReturnSheet = false
                    onGentleReturnAcknowledged(gentleReturn.lastActivityEpochDay)
                },
                sheetState = gentleReturnSheetState,
            ) {
                NazoSheetColumn {
                    NazoSheetHeader(
                        icon = Icons.Filled.Favorite,
                        title = "Welcome back",
                        subtitle = "Your progress waited for you.",
                    )
                    Spacer(Modifier.height(18.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(NazoPrimary.copy(alpha = 0.09f))
                            .padding(16.dp),
                    ) {
                        Text(
                            text = gentleReturn.recapTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = NazoTextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = gentleReturn.recapDetail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NazoTextSecondary,
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "ONE EASY NEXT STEP",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = gentleReturn.nextStep.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = gentleReturn.nextStep.reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                    )
                    Spacer(Modifier.height(18.dp))
                    val returnActionInteraction = remember { MutableInteractionSource() }
                    val returnActionShape = rememberNazoRoundedCornerMorphShape(
                        interactionSource = returnActionInteraction,
                        restingCorner = 16.dp,
                        pressedCorner = 8.dp,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(returnActionShape)
                            .background(NazoPrimary, returnActionShape)
                            .clickable(
                                interactionSource = returnActionInteraction,
                                indication = LocalIndication.current,
                            ) {
                                Haptics.light(context)
                                dismissGentleReturn(startNextStep = true)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Start this quick step",
                            style = MaterialTheme.typography.labelLarge,
                            color = NazoOnPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    TextButton(
                        onClick = { dismissGentleReturn() },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("Continue to Home", color = NazoTextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        if (showModeSheet) {
            NazoModalSheet(
                onDismissRequest = { showModeSheet = false },
                sheetState = modeSheetState,
            ) {
                NazoSheetColumn {
                    NazoSheetHeader(
                        icon = Icons.Filled.SportsEsports,
                        title = "Choose a game mode",
                        subtitle = "Nine ways to play, one Nazo identity",
                    )
                    Spacer(Modifier.height(16.dp))
                    NazoMode.entries.forEach { candidate ->
                        ModePickerCard(
                            mode = candidate,
                            selected = candidate == nazoMode,
                            onClick = {
                                if (candidate != nazoMode) Haptics.light(context)
                                dismissModeSheet {
                                    if (candidate != nazoMode) {
                                        onModeChange(candidate.name)
                                        val supported = homeDifficultyForMode(candidate, difficulty)
                                        if (supported != difficulty) onDifficultyChange(supported.name)
                                    }
                                }
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    NazoSecondaryButton(
                        onClick = { dismissModeSheet() },
                        modifier = Modifier.fillMaxWidth(),
                        muted = true,
                    ) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        if (showSetupSheet && !classicLayout) {
            NazoModalSheet(
                onDismissRequest = { showSetupSheet = false },
                sheetState = setupSheetState,
            ) {
                NazoSheetColumn {
                    NazoSheetHeader(
                        icon = Icons.Filled.Tune,
                        title = "Difficulty & length",
                        subtitle = challengeSummary(
                            nazoMode,
                            difficulty,
                            questionCount,
                            guessingRounds,
                        ),
                    )
                    Spacer(Modifier.height(18.dp))
                    if (nazoMode == NazoMode.CATEGORY_CLIMB) {
                        Text(
                            text = "Difficulty rises automatically from Broad Knowledge to Specialist.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NazoTextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(NazoPrimary.copy(alpha = 0.08f))
                                .padding(12.dp),
                        )
                    } else {
                        ChallengeGroupLabel(
                            title = "DIFFICULTY",
                            supporting = if (adaptiveDifficultyAvailable(nazoMode)) {
                                "Fixed or responsive"
                            } else {
                                "Choose your pace"
                            },
                        )
                        Spacer(Modifier.height(8.dp))
                        ChallengeDifficultyRail(
                            mode = nazoMode,
                            selected = difficulty,
                            onSelected = { level ->
                                if (difficulty != level) Haptics.light(context)
                                onDifficultyChange(level.name)
                            },
                        )
                    }
                    when (homeCountControls(nazoMode)) {
                        HomeCountControls.Questions -> ChallengeCountGroup(
                            title = "QUESTIONS",
                            supporting = "Pick a run length",
                            values = listOf(5, 10, 15),
                            selected = questionCount,
                            captions = listOf("Quick", "Standard", "Long"),
                            onSelected = { value ->
                                if (questionCount != value) Haptics.light(context)
                                onQuestionCountChange(value)
                            },
                        )
                        HomeCountControls.Rounds -> ChallengeCountGroup(
                            title = "ROUNDS",
                            supporting = "Choose your session",
                            values = listOf(1, 3, 5),
                            selected = guessingRounds,
                            captions = listOf("Quick", "Standard", "Marathon"),
                            onSelected = { value ->
                                if (guessingRounds != value) Haptics.light(context)
                                onGuessingRoundsChange(value)
                            },
                        )
                        HomeCountControls.None -> Unit
                    }
                    Spacer(Modifier.height(18.dp))
                    val doneInteraction = remember { MutableInteractionSource() }
                    val doneShape = rememberNazoRoundedCornerMorphShape(
                        interactionSource = doneInteraction,
                        restingCorner = 16.dp,
                        pressedCorner = 8.dp,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(doneShape)
                            .background(NazoPrimary, doneShape)
                            .clickable(
                                interactionSource = doneInteraction,
                                indication = LocalIndication.current,
                            ) {
                                Haptics.light(context)
                                showSetupSheet = false
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelLarge,
                            color = NazoOnPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }
        }

        if (showProviderSheet) {
            NazoModalSheet(
                onDismissRequest = { showProviderSheet = false },
                sheetState = sheetState,
            ) {
                NazoSheetColumn {
                    NazoSheetHeader(
                        icon = Icons.Filled.Key,
                        title = "Switch API key",
                        subtitle = "Choose which configured provider generates your quizzes.",
                    )
                    Spacer(Modifier.height(16.dp))
                    
                    if (configuredProviders.isEmpty()) {
                        ContextualEmptyStateCard(
                            state = ContextualEmptyState.ProviderMissing,
                        )
                        Spacer(Modifier.height(14.dp))
                        val setupInteraction = remember { MutableInteractionSource() }
                        val setupShape = rememberNazoRoundedCornerMorphShape(
                            interactionSource = setupInteraction,
                            restingCorner = 14.dp,
                            pressedCorner = 7.dp,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(setupShape)
                                .background(NazoPrimary, setupShape)
                                .clickable(
                                    interactionSource = setupInteraction,
                                    indication = LocalIndication.current,
                                ) {
                                    dismissSheet { onManageClick() }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Set up API keys",
                                color = NazoOnPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        configuredProviders.forEach { id ->
                            val name = PROVIDER_DISPLAY[id] ?: id
                            val icon = PROVIDER_ICONS[id] ?: Icons.Filled.Settings
                            val isSel = id == activeProvider
                            val interactionSource = remember(id) { MutableInteractionSource() }
                            val indication = LocalIndication.current
                            val shape = rememberNazoRoundedCornerMorphShape(
                                interactionSource = interactionSource,
                                restingCorner = 14.dp,
                                pressedCorner = 7.dp,
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(
                                        if (isSel) NazoPrimary.copy(alpha = 0.08f) else Color.Transparent,
                                        shape,
                                    )
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = indication,
                                    ) {
                                        dismissSheet { onSelectProvider(id) }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) NazoPrimary.copy(alpha = 0.15f) else NazoSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = "$name logo",
                                        tint = if (isSel) NazoPrimary else NazoTextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = name,
                                    modifier = Modifier.weight(1f),
                                    color = if (isSel) NazoPrimary else NazoTextPrimary,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                )
                                if (isSel) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected",
                                        tint = NazoPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.08f))
                        }
                        Spacer(Modifier.height(16.dp))
                        val manageInteraction = remember { MutableInteractionSource() }
                        val manageShape = rememberNazoRoundedCornerMorphShape(
                            interactionSource = manageInteraction,
                            restingCorner = 14.dp,
                            pressedCorner = 7.dp,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(manageShape)
                                .background(NazoPillUnselected, manageShape)
                                .clickable(
                                    interactionSource = manageInteraction,
                                    indication = LocalIndication.current,
                                ) {
                                    dismissSheet { onManageClick() }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Manage keys in settings",
                                color = NazoTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val cancelInteraction = remember { MutableInteractionSource() }
                    val cancelShape = rememberNazoRoundedCornerMorphShape(
                        interactionSource = cancelInteraction,
                        restingCorner = 12.dp,
                        pressedCorner = 6.dp,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(cancelShape)
                            .clickable(
                                interactionSource = cancelInteraction,
                                indication = LocalIndication.current,
                            ) {
                                dismissSheet()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Cancel",
                            color = NazoTextSecondary,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    onSettingsClick: () -> Unit,
    profileName: String,
    profilePictureUri: String?,
    onProfileClick: () -> Unit,
    videoAvatarOverscrolling: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Brand lockup: the same custom brush mark as the default launcher,
        // rather than a system-font approximation. Deliberately NOT pill-shaped—
        // pills on this screen mean "status or selection". The fixed bottle-
        // green tile keeps the identity stable across user-selected app accents.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF1B4135)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_mark_nazo_brand),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Nazo",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.weight(1f))
        ProfileAvatar(
            name = profileName,
            pictureUri = profilePictureUri,
            size = 42.dp,
            onClick = onProfileClick,
            videoOverlaySuppressed = videoAvatarOverscrolling,
            anchorId = AvatarAnchorId.Home,
            modifier = Modifier.size(42.dp),
        )
    }
}

/**
 * Provider status pill.
 *
 * [active] means GENERATION-READY — a provider with both a key and a selected
 * model, i.e. exactly what the generator would use. It is not "a key exists":
 * that was the old behaviour and it lied, because a saved key with no model
 * chosen still sends the user to the "AI missing" dialog when they press
 * Generate. [keyWithoutModel] covers that gap explicitly so the pill can say
 * what is actually wrong.
 */
@Composable
private fun ApiKeyBadge(
    active: Boolean,
    activeProvider: String? = null,
    offline: Boolean = false,
    keyWithoutModel: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    // Amber for the "nearly there" state: it is not an error (the key is valid
    // and saved) but it is not ready either, so neither the green nor the red
    // treatment would be honest.
    val warn = Color(0xFFFF8F00)
    val (bg, dot, text) = when {
        offline -> Triple(NazoPillUnselected, NazoTextSecondary, NazoTextSecondary)
        active -> Triple(NazoBadge, NazoPrimary, NazoPrimary)
        keyWithoutModel -> Triple(warn.copy(alpha = 0.12f), warn, warn)
        else -> Triple(NazoErrorBg, NazoError, NazoError)
    }
    val label = when {
        offline -> "Offline mode"
        active -> activeProvider?.let { PROVIDER_DISPLAY[it] ?: it } ?: "API Key active"
        keyWithoutModel -> "Choose a model"
        else -> "API Key inactive"
    }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        enabled = onClick != null,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), shape)
            .then(
                if (onClick != null) Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                ) else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dot)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = text,
        )
        if (onClick != null) {
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = text,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun retainedValidationMessage(message: String?): String? {
    var lastNonNull by remember { mutableStateOf(message) }
    SideEffect {
        if (message != null) lastNonNull = message
    }
    return message ?: lastNonNull
}

@Composable
private fun SetupValidationNotice(
    message: String,
    onClick: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoErrorBg, shape)
            .border(1.dp, NazoError.copy(alpha = 0.28f), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .semantics { contentDescription = message }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = NazoError,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = NazoError,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "FIX",
                style = MaterialTheme.typography.labelSmall,
                color = NazoError,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
            )
        }
    }
}

private val PROVIDER_DISPLAY = mapOf(
    "gemini" to "Google Gemini",
    "openrouter" to "OpenRouter",
    "opencode" to "OpenCode Zen",
)

private val PROVIDER_ICONS = mapOf(
    "gemini" to Icons.Filled.AutoAwesome,
    "openrouter" to Icons.Filled.Api,
    "opencode" to Icons.Filled.Code,
)

/**
 * Daily streak flame: a quiet chip whose flame burns hotter as the streak
 * grows — amber for days 1–2, deep orange for 3–6, red-hot (and slightly
 * bigger) from a full week. Fixed semantic colors on purpose: fire reads as
 * fire in every accent/theme.
 */
@Composable
private fun StreakFlameChip(
    streakDays: Int,
    bestStreakDays: Int,
    lastQuizEpochDay: Long?,
    streakProtectionTokens: Int,
    streakProtectionProgress: Int,
    protectedStreakEpochDay: Long?,
    streakRoutine: StreakRoutine,
    streakRoutineProgress: StreakRoutineProgress,
    onStreakRoutineChange: (StreakRoutine) -> Unit,
    totalQuizzes: Int,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val reduceMotion = rememberSystemReduceMotion()
    val flameColor = when {
        streakDays >= 7 -> Color(0xFFE53935) // red-hot
        streakDays >= 3 -> Color(0xFFFF6D00) // deep orange
        else -> Color(0xFFFFA000)            // amber
    }
    val flameSize = when {
        streakDays >= 7 -> 24.dp
        streakDays >= 3 -> 21.dp
        else -> 18.dp
    }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(interactionSource)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(flameColor.copy(alpha = 0.12f), shape)
            .border(1.dp, flameColor.copy(alpha = 0.35f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
            ) {
                Haptics.soft(context)
                expanded = true
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Animated flame.
        //
        // The motion is deliberately irregular: three sine waves at unrelated
        // frequencies drive squash, lean and lift, so the flame never repeats
        // on an obvious beat the way a single pulse would. It is also NOT a
        // scale pulse — the Daily Challenge card already uses that pattern, and
        // two pulses on one screen read as a glitch.
        //
        // graphicsLayer is a DRAW-phase read of the animation value, so the
        // flicker never recomposes this chip (let alone HomeScreen) — it only
        // redraws the icon.
        val t = if (reduceMotion || streakDays <= 0) {
            0f
        } else {
            val flicker = rememberInfiniteTransition(label = "streakFlame")
            flicker.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(2200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "streakFlamePhase",
            ).value
        }
        Icon(
            imageVector = if (streakDays > 0) {
                Icons.Filled.LocalFireDepartment
            } else {
                Icons.Filled.Shield
            },
            contentDescription = null,
            tint = flameColor,
            modifier = Modifier
                .size(flameSize)
                .graphicsLayer {
                    if (streakDays > 0) {
                        // Pivot at the base: a flame is anchored to what it burns.
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        val stretch = 1f + 0.07f * sin(t)
                        scaleY = stretch
                        scaleX = 1f - 0.05f * sin(t + 0.6f)
                        rotationZ = 2.4f * sin(t * 0.73f + 1.1f)
                        translationY = -0.6f * size.height * 0.01f * sin(t * 1.31f)
                    }
                },
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (streakRoutine != StreakRoutine.Daily) {
                streakRoutineProgress.compactLabel
            } else when {
                streakDays == 1 -> "1-day streak"
                streakDays > 1 -> "$streakDays-day streak"
                else -> "Streak shield"
            },
            color = flameColor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (streakProtectionTokens > 0) {
            Spacer(Modifier.width(7.dp))
            if (streakDays > 0) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "$streakProtectionTokens streak shields ready",
                    tint = NazoPrimary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = "$streakProtectionTokens",
                color = NazoPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        } else if (streakDays == 0) {
            Spacer(Modifier.width(7.dp))
            Text(
                text = "$streakProtectionProgress/${StreakProtection.GAMES_PER_TOKEN}",
                color = NazoPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }

    if (expanded) {
        StreakDetailSheet(
            streakDays = streakDays,
            bestStreakDays = bestStreakDays,
            lastQuizEpochDay = lastQuizEpochDay,
            streakProtectionTokens = streakProtectionTokens,
            streakProtectionProgress = streakProtectionProgress,
            protectedStreakEpochDay = protectedStreakEpochDay,
            streakRoutine = streakRoutine,
            streakRoutineProgress = streakRoutineProgress,
            onStreakRoutineChange = onStreakRoutineChange,
            totalQuizzes = totalQuizzes,
            flameColor = flameColor,
            onDismiss = { expanded = false },
        )
    }
}

/**
 * The expanded streak card.
 *
 * Rendered in the shared bottom sheet rather than inline on Home, so expanding
 * the chip never reflows the mode cards. Momentum, protection, and routine are
 * grouped into aligned tables; bounded scrolling keeps every row and the close
 * action reachable in short landscape windows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StreakDetailSheet(
    streakDays: Int,
    bestStreakDays: Int,
    lastQuizEpochDay: Long?,
    streakProtectionTokens: Int,
    streakProtectionProgress: Int,
    protectedStreakEpochDay: Long?,
    streakRoutine: StreakRoutine,
    streakRoutineProgress: StreakRoutineProgress,
    onStreakRoutineChange: (StreakRoutine) -> Unit,
    totalQuizzes: Int,
    flameColor: Color,
    onDismiss: () -> Unit,
) {
    val today = QuizStats.localEpochDay()
    val playedToday = lastQuizEpochDay == today
    // Best is stored separately and can lag the current run on the very day a
    // record is set, so show whichever is actually larger.
    val best = maxOf(bestStreakDays, streakDays)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    NazoModalSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        NazoSheetColumn {
            NazoSheetHeader(
                icon = if (streakDays > 0) Icons.Filled.LocalFireDepartment else Icons.Filled.Shield,
                title = "Streak & routine",
                subtitle = "Review your momentum, protection, and active-day goal.",
            )
            Spacer(Modifier.height(16.dp))
            StreakOverviewTable(
                streakDays = streakDays,
                best = best,
                totalQuizzes = totalQuizzes,
                playedToday = playedToday,
                flameColor = flameColor,
            )
            Spacer(Modifier.height(12.dp))
            StreakProtectionTable(
                protectionTokens = streakProtectionTokens,
                protectionProgress = streakProtectionProgress,
                protectedYesterday = protectedStreakEpochDay == today - 1,
            )
            Spacer(Modifier.height(12.dp))
            StreakRoutineTable(
                selectedRoutine = streakRoutine,
                progress = streakRoutineProgress,
                onRoutineChange = onStreakRoutineChange,
            )
            Spacer(Modifier.height(16.dp))
            NazoSecondaryButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                muted = true,
            ) {
                Text("Close")
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StreakOverviewTable(
    streakDays: Int,
    best: Int,
    totalQuizzes: Int,
    playedToday: Boolean,
    flameColor: Color,
) {
    StreakSectionTable(
        title = "MOMENTUM",
        subtitle = "Your current run and all-time activity",
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StreakArt(streakDays = streakDays, flameColor = flameColor)
            Spacer(Modifier.width(14.dp))
            StreakHeadline(streakDays, flameColor)
        }
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        StreakTableValueRow(
            icon = Icons.Filled.EmojiEvents,
            label = "Best streak",
            value = if (best == 1) "1 day" else "$best days",
            tint = flameColor,
        )
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        StreakTableValueRow(
            icon = Icons.Filled.Quiz,
            label = "Quizzes played",
            value = "$totalQuizzes",
            tint = flameColor,
        )
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        StreakTableValueRow(
            icon = if (playedToday) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
            label = "Today",
            value = if (playedToday) "Done" else "Not yet",
            tint = if (playedToday) flameColor else NazoTextSecondary,
        )
        if (!playedToday) {
            HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
            StreakTableNote(
                icon = Icons.Filled.Info,
                text = if (streakDays > 0) {
                    "Play a quiz today to keep this streak moving."
                } else {
                    "Complete games to start a streak and earn protection."
                },
            )
        }
    }
}

@Composable
private fun StreakProtectionTable(
    protectionTokens: Int,
    protectionProgress: Int,
    protectedYesterday: Boolean,
) {
    val inventoryFull = protectionTokens >= StreakProtection.MAX_TOKENS
    val progress = if (inventoryFull) {
        1f
    } else {
        protectionProgress.toFloat() / StreakProtection.GAMES_PER_TOKEN
    }
    StreakSectionTable(
        title = "PROTECTION",
        subtitle = "Shields automatically cover an eligible missed day",
    ) {
        StreakTableValueRow(
            icon = Icons.Filled.Shield,
            label = "Shields ready",
            value = "$protectionTokens / ${StreakProtection.MAX_TOKENS}",
            tint = NazoPrimary,
        )
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (inventoryFull) "INVENTORY" else "NEXT SHIELD",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (inventoryFull) {
                        "FULL"
                    } else {
                        "$protectionProgress/${StreakProtection.GAMES_PER_TOKEN} GAMES"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = NazoPrimary,
                trackColor = NazoTextSecondary.copy(alpha = 0.12f),
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = if (inventoryFull) {
                    "Shields are spent automatically when they are needed."
                } else {
                    "Complete games to earn the next shield."
                },
                color = NazoTextSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (protectedYesterday) {
            HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
            StreakTableNote(
                icon = Icons.Filled.VerifiedUser,
                text = "A shield protected your streak yesterday.",
                emphasized = true,
            )
        }
    }
}

@Composable
private fun StreakRoutineTable(
    selectedRoutine: StreakRoutine,
    progress: StreakRoutineProgress,
    onRoutineChange: (StreakRoutine) -> Unit,
) {
    StreakSectionTable(
        title = "ROUTINE",
        subtitle = "Choose the active-day rhythm that fits your week",
    ) {
        Column(Modifier.selectableGroup()) {
            StreakRoutine.entries.forEachIndexed { index, routine ->
                StreakRoutineOption(
                    routine = routine,
                    selected = routine == selectedRoutine,
                    progress = if (routine == selectedRoutine) progress else null,
                    onClick = { onRoutineChange(routine) },
                )
                if (index != StreakRoutine.entries.lastIndex) {
                    HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
                }
            }
        }
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        StreakTableNote(
            icon = Icons.Filled.Info,
            text = "Changing routine never erases your best streak or spends a shield.",
        )
    }
}

@Composable
private fun StreakSectionTable(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoBackground, shape)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.14f), shape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NazoSurfaceVariant)
                .padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.10f))
        content()
    }
}

@Composable
private fun StreakTableValueRow(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(11.dp))
        Text(
            text = label,
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = NazoTextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StreakTableNote(
    icon: ImageVector,
    text: String,
    emphasized: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (emphasized) NazoPrimary.copy(alpha = 0.07f) else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (emphasized) NazoPrimary else NazoTextSecondary,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = text,
            color = if (emphasized) NazoPrimary else NazoTextSecondary,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun StreakRoutineOption(
    routine: StreakRoutine,
    selected: Boolean,
    progress: StreakRoutineProgress?,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) NazoPrimary.copy(alpha = 0.09f) else Color.Transparent)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    Haptics.soft(context)
                    onClick()
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
            contentDescription = null,
            tint = if (selected) NazoPrimary else NazoTextSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = routine.title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) NazoPrimary else NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = routine.description,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        if (progress != null) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = "${progress.completedDays}/${progress.targetDays}",
                style = MaterialTheme.typography.labelLarge,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/**
 * Decorative flame badge. Concentric rings behind a large flame, with the same
 * three-sine flicker as the chip so the two clearly belong together.
 */
@Composable
private fun StreakArt(streakDays: Int, flameColor: Color) {
    val outer = 84.dp
    val flame = 40.dp
    val reduceMotion = rememberSystemReduceMotion()
    val t = if (reduceMotion || streakDays <= 0) {
        0f
    } else {
        val glow = rememberInfiniteTransition(label = "streakArt")
        glow.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "streakArtPhase",
        ).value
    }
    Box(
        modifier = Modifier.size(outer),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(flameColor.copy(alpha = 0.10f)),
        )
        Box(
            modifier = Modifier
                .size(outer * 0.72f)
                .clip(CircleShape)
                .background(flameColor.copy(alpha = 0.16f)),
        )
        Icon(
            imageVector = if (streakDays > 0) Icons.Filled.LocalFireDepartment else Icons.Filled.Shield,
            contentDescription = null,
            tint = flameColor,
            modifier = Modifier
                .size(flame)
                .graphicsLayer {
                    if (streakDays > 0) {
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        scaleY = 1f + 0.08f * sin(t)
                        scaleX = 1f - 0.05f * sin(t + 0.6f)
                        rotationZ = 2.6f * sin(t * 0.73f + 1.1f)
                    }
                },
        )
    }
}

@Composable
private fun StreakHeadline(streakDays: Int, flameColor: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = if (streakDays > 0) "$streakDays" else "Shield",
            color = flameColor,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = when {
                streakDays == 1 -> "day streak"
                streakDays > 1 -> "days in a row"
                else -> "protection earned through play"
            },
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

internal const val MODE_SIGNATURE_HORIZONTAL_INSET_DP = 8

private val MODE_ICONS = mapOf(
    NazoMode.QUIZ to Icons.Filled.Quiz,
    NazoMode.CATEGORY_CLIMB to Icons.Filled.TrendingUp,
    NazoMode.REVERSE_QUIZ to Icons.Filled.SwapHoriz,
    NazoMode.GUESSING to Icons.Filled.ImageSearch,
    NazoMode.SURVIVAL to Icons.Filled.Whatshot,
    NazoMode.SUDDEN_DEATH to Icons.Filled.HeartBroken,
    NazoMode.CONFIDENCE to Icons.Filled.PsychologyAlt,
    NazoMode.BLITZ to Icons.Filled.Timer,
    NazoMode.VERSUS to Icons.Filled.Groups,
)

/** The selected identity is also Home's sole mode-selection control. */
@Composable
private fun ModeIdentityCard(
    mode: NazoMode,
    onClick: () -> Unit,
) {
    val identity = modeIdentitySpec(mode)
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 20.dp,
        pressedCorner = 10.dp,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurface.copy(alpha = 0.72f), shape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.22f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${mode.label.uppercase()}  •  ${identity.eyebrow}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = identity.headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = identity.cues.joinToString("  •  "),
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                ModeSignature(mode)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "CHANGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Choose game mode",
                        tint = NazoPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Rich sheet row. [ModeSignature] is intentionally reused here so the future
 * personality animations have one obvious home instead of a second visual
 * system that can drift away from the selected card.
 */
@Composable
private fun ModePickerCard(
    mode: NazoMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val identity = modeIdentitySpec(mode)
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) NazoPrimary.copy(alpha = 0.58f)
        else NazoTextSecondary.copy(alpha = 0.12f),
        animationSpec = tween(220),
        label = "modePickerBorder",
    )
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 22.dp,
        pressedCorner = 11.dp,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) NazoPrimary.copy(alpha = 0.08f) else NazoBackground.copy(alpha = 0.58f),
                shape,
            )
            .border(if (selected) 1.5.dp else 1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (selected) NazoPrimary.copy(alpha = 0.16f) else NazoSurfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MODE_ICONS[mode] ?: Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = if (selected) NazoPrimary else NazoTextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) NazoPrimary else NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = identity.eyebrow,
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected mode",
                    tint = NazoPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = identity.headline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = identity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    lineHeight = 18.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            ModeSignature(mode)
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            identity.cues.forEach { cue -> ModeCuePill(cue, selected) }
        }
    }
}

@Composable
private fun ModeCuePill(text: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) NazoPrimary.copy(alpha = 0.12f)
                else NazoSurfaceVariant
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NazoPrimary else NazoTextSecondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun ModeSignature(mode: NazoMode) {
    Box(
        modifier = Modifier
            .width(88.dp)
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NazoBackground.copy(alpha = 0.88f))
            .border(1.dp, NazoPrimary.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .padding(horizontal = MODE_SIGNATURE_HORIZONTAL_INSET_DP.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (mode) {
            NazoMode.QUIZ -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(NazoPrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Quiz, null, tint = NazoPrimary, modifier = Modifier.size(17.dp))
                }
                Spacer(Modifier.width(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(26.dp, 20.dp, 24.dp).forEachIndexed { index, width ->
                        Box(
                            Modifier
                                .width(width)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (index == 0) NazoPrimary
                                    else NazoTextSecondary.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
            }
            NazoMode.CATEGORY_CLIMB -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "CLIMB",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    listOf(7.dp, 11.dp, 15.dp, 19.dp).forEachIndexed { index, height ->
                        Box(
                            Modifier
                                .width(12.dp)
                                .height(height)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(NazoPrimary.copy(alpha = 0.34f + index * 0.18f))
                        )
                    }
                }
            }
            NazoMode.REVERSE_QUIZ -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "ANSWER",
                    color = NazoPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "A",
                        color = NazoTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NazoPrimary,
                        modifier = Modifier.padding(horizontal = 5.dp).size(16.dp),
                    )
                    Text(
                        text = "Q",
                        color = NazoPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
            NazoMode.GUESSING -> Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NazoSurfaceVariant)
                    .border(1.dp, NazoPrimary.copy(alpha = 0.36f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "?",
                    color = NazoPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black,
                )
                Icon(
                    imageVector = Icons.Filled.ImageSearch,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).size(13.dp),
                )
            }
            NazoMode.SURVIVAL -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "LIVES",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = NazoError,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
            NazoMode.SUDDEN_DEATH -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ONE LIFE",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoError,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = NazoError,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "2× XP",
                        color = NazoPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                    )
                }
            }
            NazoMode.CONFIDENCE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ANSWER → RATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.35.sp,
                    fontSize = 9.sp,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("?", "~", "!").forEach { mark ->
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(NazoPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mark,
                                color = NazoPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
            NazoMode.BLITZ -> Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Timer, null, tint = NazoPrimary, modifier = Modifier.size(23.dp))
                Spacer(Modifier.width(5.dp))
                Column {
                    Text("60", color = NazoTextPrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { index ->
                            Box(
                                Modifier
                                    .width((10 - index).dp)
                                    .height(2.dp)
                                    .background(NazoPrimary.copy(alpha = 1f - index * 0.16f))
                            )
                        }
                    }
                }
            }
            NazoMode.VERSUS -> Row(verticalAlignment = Alignment.CenterVertically) {
                VersusMiniPlayer("P1", active = true)
                Text(
                    text = "VS",
                    color = NazoTextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                VersusMiniPlayer("P2", active = false)
            }
        }
    }
}

@Composable
private fun VersusMiniPlayer(label: String, active: Boolean) {
    Box(
        modifier = Modifier
            .size(25.dp)
            .clip(CircleShape)
            .background(if (active) NazoPrimary else NazoPillUnselected),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) NazoOnPrimary else NazoTextSecondary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NazoTextSecondary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun HomeGameLaunchpad(
    mode: NazoMode,
    topic: String,
    recentTopics: List<String>,
    difficulty: Difficulty,
    questionCount: Int,
    guessingRounds: Int,
    sparkleStyle: String,
    validation: HomeSetupValidation,
    setupSaved: Boolean,
    collectionLimitReached: Boolean,
    rivalGhost: RivalGhostProfile?,
    onModeClick: () -> Unit,
    onSetupClick: () -> Unit,
    onTopicChange: (String) -> Unit,
    onSaveSetup: () -> Unit,
    onLaunchPortal: (QuizLaunchOrigin, String, () -> Unit) -> Unit,
    onStart: () -> Unit,
) {
    val identity = modeIdentitySpec(mode)
    val cardShape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NazoSurface, cardShape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), cardShape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(NazoPrimary.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.SportsEsports,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CREATE A GAME",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                )
                Text(
                    text = "Everything needed to start",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
            SaveSetupButton(
                saved = setupSaved,
                limitReached = collectionLimitReached,
                loading = false,
                onClick = onSaveSetup,
            )
        }

        Spacer(Modifier.height(11.dp))
        CompactLaunchpadSelector(
            icon = MODE_ICONS[mode] ?: Icons.Filled.Quiz,
            eyebrow = "MODE",
            title = mode.label,
            supporting = identity.eyebrow,
            contentDescription = "Change game mode",
            onClick = onModeClick,
        )

        Spacer(Modifier.height(9.dp))
        CompactTopicField(
            topic = topic,
            recentTopics = recentTopics,
            validationMessage = validation.topicMessage,
            onTopicChange = onTopicChange,
        )

        Spacer(Modifier.height(9.dp))
        CompactLaunchpadSelector(
            icon = Icons.Filled.Tune,
            eyebrow = "DIFFICULTY & LENGTH",
            title = challengeSummary(mode, difficulty, questionCount, guessingRounds),
            supporting = "Tap to adjust",
            contentDescription = "Change difficulty and game length",
            onClick = onSetupClick,
        )

        NazoTransientMessage(
            value = rivalGhost.takeIf { mode == NazoMode.QUIZ },
            modifier = Modifier.fillMaxWidth(),
            label = "launchpadFriendlyRivalVisibility",
        ) { visibleRival ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(9.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NazoPrimary.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = null,
                        tint = NazoPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Friendly rival target",
                        style = MaterialTheme.typography.labelMedium,
                        color = NazoTextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${visibleRival.correct}/${visibleRival.totalQuestions}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NazoPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GenerateButton(
            label = homePrimaryLaunchLabel(mode, validation.launchRoute),
            sparkleStyle = sparkleStyle,
            portalEnabled = homeLaunchUsesPortal(validation.launchRoute),
            enabled = validation.canLaunch,
            onLaunchPortal = onLaunchPortal,
            onClick = onStart,
        )
    }
}

@Composable
private fun CompactLaunchpadSelector(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    supporting: String,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 17.dp,
        pressedCorner = 8.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(NazoPrimary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = NazoPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = supporting,
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NazoTextSecondary,
        )
    }
}

@Composable
private fun CompactTopicField(
    topic: String,
    recentTopics: List<String>,
    validationMessage: String?,
    onTopicChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberSystemReduceMotion()
    val allSuggestions = remember { LocalQuestionBank.suggestions() }
    val suggestions = remember(topic, allSuggestions) {
        homeTopicSuggestions(topic, allSuggestions)
    }
    val retainedMessage = retainedValidationMessage(validationMessage)
    var focused by remember { mutableStateOf(false) }
    val animatedTopic = rememberAnimatedTopicEntry(
        topic = topic,
        reduceMotion = reduceMotion,
        onTopicChange = onTopicChange,
        onSelectionComplete = { focusManager.clearFocus() },
    )
    val fieldShape = RoundedCornerShape(17.dp)
    Column {
        BasicTextField(
            value = animatedTopic.value,
            onValueChange = animatedTopic.onManualChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
            cursorBrush = SolidColor(NazoPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = validationMessage?.let {
                        "Challenge topic. $it"
                    } ?: "Challenge topic, optional"
                }
                .onFocusChanged { focused = it.isFocused },
            decorationBox = { innerField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 58.dp)
                        .background(
                            when {
                                validationMessage != null -> NazoErrorBg
                                focused -> NazoPrimary.copy(alpha = 0.09f)
                                else -> NazoSurfaceVariant
                            },
                            fieldShape,
                        )
                        .border(
                            1.dp,
                            when {
                                validationMessage != null -> NazoError.copy(alpha = 0.46f)
                                focused -> NazoPrimary.copy(alpha = 0.46f)
                                else -> NazoTextSecondary.copy(alpha = 0.10f)
                            },
                            fieldShape,
                        )
                        .padding(start = 13.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = when {
                            validationMessage != null -> NazoError
                            focused -> NazoPrimary
                            else -> NazoTextSecondary
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOPIC • OPTIONAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                validationMessage != null -> NazoError
                                focused -> NazoPrimary
                                else -> NazoTextSecondary
                            },
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        )
                        Box {
                            if (animatedTopic.value.text.isEmpty()) {
                                Text(
                                    text = "Anime, character, arc, or mixed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NazoTextSecondary,
                                    maxLines = 1,
                                )
                            }
                            innerField()
                        }
                    }
                    if (animatedTopic.value.text.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                animatedTopic.onManualChange(topicSelectionFieldValue(""))
                            },
                            modifier = Modifier.size(42.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear topic",
                                tint = NazoTextSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            },
        )
        AnimatedVisibility(
            visible = focusedHomeRecentTopicsVisible(recentTopics, focused),
            enter = if (reduceMotion) {
                fadeIn(tween(1))
            } else {
                fadeIn(tween(150, easing = FastOutSlowInEasing)) +
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    )
            },
            exit = if (reduceMotion) {
                fadeOut(tween(1))
            } else {
                fadeOut(tween(120, easing = FastOutSlowInEasing)) +
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                    )
            },
            label = "focusedHomeRecentTopics",
        ) {
            Column(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(5.dp))
                RecentTopicsRow(
                    topics = recentTopics,
                    selectedTopic = animatedTopic.selectedTopic,
                    onTopicSelected = animatedTopic.onSelection,
                )
            }
        }
        AnimatedVisibility(
            visible = validationMessage != null,
            enter = if (reduceMotion) {
                fadeIn(tween(1))
            } else {
                fadeIn(tween(150, easing = FastOutSlowInEasing)) +
                    expandVertically(tween(220, easing = FastOutSlowInEasing))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(1))
            } else {
                fadeOut(tween(160, easing = FastOutSlowInEasing)) +
                    shrinkVertically(tween(220, easing = FastOutSlowInEasing))
            },
            label = "topicSetupValidation",
        ) {
            retainedMessage?.let { message ->
                Column {
                    Spacer(Modifier.height(7.dp))
                    SetupValidationNotice(message = message)
                }
            }
        }
        AnimatedVisibility(
            visible = focused && suggestions.isNotEmpty(),
            enter = if (reduceMotion) {
                fadeIn(tween(1))
            } else {
                fadeIn(tween(150, easing = FastOutSlowInEasing)) +
                    expandVertically(tween(220, easing = FastOutSlowInEasing))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(1))
            } else {
                fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                    shrinkVertically(tween(220, easing = FastOutSlowInEasing))
            },
            label = "compactTopicSuggestions",
        ) {
            val trayShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 7.dp)
                    .clip(trayShape)
                    .background(NazoSurfaceVariant, trayShape)
                    .border(1.dp, NazoPrimary.copy(alpha = 0.22f), trayShape)
                    .horizontalScroll(rememberScrollState())
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                suggestions.take(6).forEach { suggestion ->
                    TopicSuggestionChip(
                        suggestion = suggestion,
                        onClick = { animatedTopic.onSelection(suggestion) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeQuickPaths(
    challengePackCount: Int,
    collectionCount: Int,
    practiceCount: Int,
    practiceSurface: HomePracticeSurface,
    onOpenLibrary: () -> Unit,
    onPractice: (QuizLaunchOrigin) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (practiceSurface) {
            HomePracticeSurface.Action -> {
                var practiceBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
                HomeQuickPathCard(
                    icon = Icons.Filled.School,
                    eyebrow = "PRACTICE",
                    title = "$practiceCount misses",
                    contentDescription = "Practice $practiceCount missed questions",
                    onClick = { onPractice(QuizLaunchOrigin.from(practiceBounds)) },
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { practiceBounds = it.boundsInRoot() },
                )
            }
            HomePracticeSurface.Clear -> PracticeDeckClearQuickCard(
                modifier = Modifier.weight(1f),
            )
            HomePracticeSurface.Hidden -> Unit
        }
        HomeQuickPathCard(
            icon = Icons.Filled.CollectionsBookmark,
            eyebrow = "PLAY LIBRARY",
            title = "$challengePackCount curated • $collectionCount saved",
            contentDescription = "Open Play Library",
            onClick = onOpenLibrary,
            modifier = Modifier.weight(
                if (practiceSurface == HomePracticeSurface.Hidden) 2f else 1f
            ),
        )
    }
}

@Composable
private fun PracticeDeckClearQuickCard(modifier: Modifier = Modifier) {
    val copy = contextualEmptyStateCopy(ContextualEmptyState.PracticeClear)
    val shape = RoundedCornerShape(19.dp)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(shape)
            .background(NazoSurface, shape)
            .border(1.dp, NazoSuccess.copy(alpha = 0.24f), shape)
            .clearAndSetSemantics {
                contentDescription = "${copy.title}. ${copy.supporting}"
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContextualEmptyStateArtwork(
            state = ContextualEmptyState.PracticeClear,
            accent = NazoSuccess,
            modifier = Modifier.size(width = 48.dp, height = 42.dp),
        )
        Spacer(Modifier.width(7.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "PRACTICE",
                style = MaterialTheme.typography.labelSmall,
                color = NazoSuccess,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = "Deck clear",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HomeQuickPathCard(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 19.dp,
        pressedCorner = 9.dp,
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(shape)
            .background(NazoSurface, shape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.22f), shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(NazoPrimary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = NazoPrimary, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = NazoTextSecondary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
            )
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NazoTextSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun TopicInputCard(
    topic: String,
    recentTopics: List<String>,
    validationMessage: String?,
    onTopicChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberSystemReduceMotion()
    val allSuggestions = remember { LocalQuestionBank.suggestions() }
    var focused by remember { mutableStateOf(false) }
    val animatedTopic = rememberAnimatedTopicEntry(
        topic = topic,
        reduceMotion = reduceMotion,
        onTopicChange = onTopicChange,
        onSelectionComplete = { focusManager.clearFocus() },
    )
    val suggestions = remember(topic, allSuggestions) {
        homeTopicSuggestions(topic, allSuggestions)
    }
    val showSuggestions = focused && suggestions.isNotEmpty()
    val cardShape = RoundedCornerShape(24.dp)
    val fieldShape = RoundedCornerShape(18.dp)
    val darkError = Color(0xFFFFB4AB)
    val fieldBorder by animateColorAsState(
        targetValue = when {
            validationMessage != null -> darkError.copy(alpha = 0.72f)
            focused -> NazoOnDarkCard.copy(alpha = 0.62f)
            else -> NazoOnDarkCard.copy(alpha = 0.18f)
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "topicFieldBorder",
    )
    val fieldBackground by animateColorAsState(
        targetValue = when {
            validationMessage != null -> darkError.copy(alpha = 0.13f)
            focused -> NazoOnDarkCard.copy(alpha = 0.13f)
            else -> NazoOnDarkCard.copy(alpha = 0.08f)
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "topicFieldBackground",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        NazoDarkCard,
                        NazoDarkCardAccent.copy(alpha = 0.96f),
                    ),
                ),
                shape = cardShape,
            )
            .border(1.dp, NazoOnDarkCard.copy(alpha = 0.14f), cardShape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NazoOnDarkCard.copy(alpha = 0.10f))
                    .border(
                        1.dp,
                        NazoOnDarkCard.copy(alpha = 0.16f),
                        RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = NazoOnDarkCard,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CHALLENGE FOCUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoOnDarkCardMuted,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Choose an anime or theme",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoOnDarkCard,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(8.dp))
            TopicStatusBadge(
                ready = topic.isNotBlank() && validationMessage == null,
                invalid = validationMessage != null,
            )
        }

        Spacer(Modifier.height(13.dp))

        BasicTextField(
            value = animatedTopic.value,
            onValueChange = animatedTopic.onManualChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() },
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = NazoOnDarkCard,
                fontWeight = FontWeight.SemiBold,
            ),
            cursorBrush = SolidColor(NazoOnDarkCard),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = validationMessage?.let {
                        "Challenge topic. $it"
                    } ?: "Challenge topic, optional"
                }
                .onFocusChanged { focused = it.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(fieldShape)
                        .background(fieldBackground, fieldShape)
                        .border(1.dp, fieldBorder, fieldShape)
                        .defaultMinSize(minHeight = 58.dp)
                        .padding(start = 14.dp, end = 9.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = when {
                            validationMessage != null -> darkError
                            focused -> NazoOnDarkCard
                            else -> NazoOnDarkCardMuted
                        },
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (animatedTopic.value.text.isEmpty()) {
                            Text(
                                text = "Anime, character, arc, or theme",
                                style = MaterialTheme.typography.bodyLarge,
                                color = NazoOnDarkCardMuted,
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                    if (animatedTopic.value.text.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        val clearInteraction = remember { MutableInteractionSource() }
                        val clearShape = rememberNazoPillCornerMorphShape(
                            interactionSource = clearInteraction,
                            pressedCornerPercent = 28f,
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(clearShape)
                                .background(NazoOnDarkCard.copy(alpha = 0.12f), clearShape)
                                .clickable(
                                    interactionSource = clearInteraction,
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                ) {
                                    animatedTopic.onManualChange(topicSelectionFieldValue(""))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear topic",
                                tint = NazoOnDarkCard,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            },
        )

        if (recentTopics.isNotEmpty()) {
            Spacer(Modifier.height(5.dp))
            RecentTopicsRow(
                topics = recentTopics,
                selectedTopic = animatedTopic.selectedTopic,
                onTopicSelected = animatedTopic.onSelection,
                onDarkSurface = true,
            )
        }

        Spacer(Modifier.height(7.dp))
        AnimatedContent(
            targetState = validationMessage,
            transitionSpec = {
                val contentTransition = if (reduceMotion) {
                    fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                } else {
                    (fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 5 })
                        .togetherWith(
                            fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                                slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { -it / 5 },
                        )
                }
                contentTransition.using(
                    SizeTransform(clip = false) { _, _ ->
                        if (reduceMotion) snap() else tween(220, easing = FastOutSlowInEasing)
                    },
                )
            },
            label = "classicTopicValidationCopy",
        ) { message ->
            Row(
                modifier = Modifier.semantics {
                    message?.let { contentDescription = it }
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = when {
                        message != null -> Icons.Filled.ErrorOutline
                        topic.isBlank() -> Icons.Filled.Shuffle
                        else -> Icons.Filled.CheckCircle
                    },
                    contentDescription = null,
                    tint = if (message != null) darkError else NazoOnDarkCardMuted,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = message ?: if (topic.isBlank()) {
                        "Leave blank for a mixed challenge"
                    } else {
                        "Your challenge will center on this focus"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (message != null) darkError else NazoOnDarkCardMuted,
                    fontWeight = if (message != null) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        AnimatedVisibility(
            visible = showSuggestions,
            enter = if (reduceMotion) {
                fadeIn(tween(90))
            } else {
                fadeIn(tween(160, easing = FastOutSlowInEasing)) +
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                    )
            },
            exit = if (reduceMotion) {
                fadeOut(tween(70))
            } else {
                fadeOut(tween(120, easing = FastOutSlowInEasing)) +
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(180, easing = FastOutSlowInEasing),
                    )
            },
            label = "topicSuggestionsVisibility",
        ) {
            Column(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(13.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (topic.isBlank()) "START WITH" else "MATCHES",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoOnDarkCardMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "TAP TO USE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoOnDarkCardMuted.copy(alpha = 0.78f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestions.forEach { suggestion ->
                        TopicSuggestionChip(
                            suggestion = suggestion,
                            onDarkSurface = true,
                            onClick = { animatedTopic.onSelection(suggestion) },
                        )
                    }
                }
            }
        }
    }
}

private enum class TopicStatusBadgeState { Invalid, Ready, Optional }

@Composable
private fun TopicStatusBadge(ready: Boolean, invalid: Boolean = false) {
    val reduceMotion = rememberSystemReduceMotion()
    val state = when {
        invalid -> TopicStatusBadgeState.Invalid
        ready -> TopicStatusBadgeState.Ready
        else -> TopicStatusBadgeState.Optional
    }
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            val contentTransition = if (reduceMotion) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else {
                fadeIn(tween(160, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(130, easing = FastOutSlowInEasing))
            }
            contentTransition.using(
                SizeTransform(clip = false) { _, _ ->
                    if (reduceMotion) snap() else tween(190, easing = FastOutSlowInEasing)
                },
            )
        },
        label = "topicStatusBadge",
    ) { current ->
        val error = current == TopicStatusBadgeState.Invalid
        val isReady = current == TopicStatusBadgeState.Ready
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    when {
                        error -> Color(0xFFFFB4AB).copy(alpha = 0.14f)
                        isReady -> NazoOnDarkCard.copy(alpha = 0.14f)
                        else -> NazoOnDarkCard.copy(alpha = 0.08f)
                    },
                )
                .border(
                    1.dp,
                    when {
                        error -> Color(0xFFFFB4AB).copy(alpha = 0.30f)
                        isReady -> NazoOnDarkCard.copy(alpha = 0.24f)
                        else -> NazoOnDarkCard.copy(alpha = 0.12f)
                    },
                    RoundedCornerShape(50),
                )
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = when {
                    error -> Icons.Filled.ErrorOutline
                    isReady -> Icons.Filled.Check
                    else -> Icons.Filled.Edit
                },
                contentDescription = null,
                tint = when {
                    error -> Color(0xFFFFB4AB)
                    isReady -> NazoOnDarkCard
                    else -> NazoOnDarkCardMuted
                },
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = when {
                    error -> "FIX TOPIC"
                    isReady -> "READY"
                    else -> "OPTIONAL"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    error -> Color(0xFFFFB4AB)
                    isReady -> NazoOnDarkCard
                    else -> NazoOnDarkCardMuted
                },
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RecentTopicsRow(
    topics: List<String>,
    selectedTopic: String,
    onTopicSelected: (String) -> Unit,
    onDarkSurface: Boolean = false,
) {
    val labelColor = if (onDarkSurface) NazoOnDarkCardMuted else NazoTextSecondary
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "RECENT",
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.width(7.dp))
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(
                items = topics,
                key = { it.lowercase(Locale.ROOT) },
            ) { recentTopic ->
                RecentTopicChip(
                    topic = recentTopic,
                    selected = selectedTopic.trim().equals(recentTopic, ignoreCase = true),
                    onDarkSurface = onDarkSurface,
                    onClick = { onTopicSelected(recentTopic) },
                )
            }
        }
    }
}

@Composable
private fun RecentTopicChip(
    topic: String,
    selected: Boolean,
    onDarkSurface: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember(topic) { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 30f,
    )
    val background = when {
        onDarkSurface && selected -> NazoPrimary.copy(alpha = 0.20f)
        onDarkSurface -> NazoOnDarkCard.copy(alpha = 0.08f)
        selected -> NazoPrimary.copy(alpha = 0.20f)
        else -> NazoSurfaceVariant
    }
    val border = when {
        onDarkSurface && selected -> NazoPrimary.copy(alpha = 0.56f)
        onDarkSurface -> NazoOnDarkCard.copy(alpha = 0.15f)
        selected -> NazoPrimary.copy(alpha = 0.46f)
        else -> NazoTextSecondary.copy(alpha = 0.12f)
    }
    val foreground = when {
        selected -> NazoPrimary
        onDarkSurface -> NazoOnDarkCard
        else -> NazoTextPrimary
    }
    Box(
        modifier = Modifier
            // Keep a forgiving tap target while drawing a much smaller pill.
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                // The border shape already carries press feedback. Avoid a
                // second dark indication beneath that morph on recent pills.
                indication = null,
                role = Role.Button,
                onClickLabel = "Use recent topic $topic",
                onClick = onClick,
            )
            .semantics {
                contentDescription = if (selected) {
                    "Recent topic $topic, selected"
                } else {
                    "Use recent topic $topic"
                }
            }
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(shape)
                .background(background, shape)
                .border(1.dp, border, shape)
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = topic,
                style = MaterialTheme.typography.labelMedium,
                color = foreground,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp),
            )
        }
    }
}

@Composable
private fun TopicSuggestionChip(
    suggestion: String,
    onDarkSurface: Boolean = false,
    onClick: () -> Unit,
) {
    val interactionSource = remember(suggestion) { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    val background = if (onDarkSurface) {
        NazoOnDarkCard.copy(alpha = 0.10f)
    } else {
        NazoPrimary.copy(alpha = 0.13f)
    }
    val border = if (onDarkSurface) {
        NazoOnDarkCard.copy(alpha = 0.16f)
    } else {
        NazoPrimary.copy(alpha = 0.34f)
    }
    val iconColor = if (onDarkSurface) NazoOnDarkCardMuted else NazoPrimary
    val textColor = if (onDarkSurface) NazoOnDarkCard else NazoTextPrimary
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .background(background, shape)
            .border(1.dp, border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = suggestion,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun QuizCollectionsShelf(
    collections: List<QuizCollection>,
    motionAllowed: Boolean,
    loadProgress: CollectionLoadProgress?,
    onApply: (QuizCollection) -> Unit,
    onDelete: (QuizCollection) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel("COLLECTIONS")
            Spacer(Modifier.weight(1f))
            Text(
                text = "${collections.size}/${QuizCollectionPolicy.MAX_COLLECTIONS} SAVED",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = collections,
                key = { it.id },
            ) { collection ->
                QuizCollectionPresetChip(
                    collection = collection,
                    loadStep = loadProgress
                        ?.takeIf { it.collectionId == collection.id }
                        ?.step,
                    enabled = loadProgress == null,
                    onApply = { onApply(collection) },
                    onDelete = { onDelete(collection) },
                    modifier = if (motionAllowed) Modifier.animateItem() else Modifier,
                )
            }
        }
    }
}

@Composable
private fun QuizCollectionPresetChip(
    collection: QuizCollection,
    loadStep: CollectionLoadStep?,
    enabled: Boolean,
    onApply: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember(collection.id) { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 30f,
    )
    val summary = quizCollectionPresetSummary(collection)
    Row(
        modifier = modifier
            .widthIn(min = 190.dp, max = 330.dp)
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(NazoSurface.copy(alpha = 0.84f), shape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onApply,
            )
            .padding(start = 13.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (loadStep == null) Icons.Filled.Bookmark else Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(8.dp))
        AnimatedContent(
            targetState = loadStep?.label ?: summary,
            transitionSpec = {
                (fadeIn(tween(120)) + slideInVertically(tween(150)) { it / 3 })
                    .togetherWith(fadeOut(tween(90)) + slideOutVertically { -it / 3 })
            },
            label = "collectionPreset_${collection.id}",
            modifier = Modifier.weight(1f),
        ) { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (loadStep == null) NazoTextPrimary else NazoPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onDelete,
            enabled = enabled,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Delete $summary preset",
                tint = NazoTextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SaveSetupButton(
    saved: Boolean,
    limitReached: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 13.dp,
        pressedCorner = 7.dp,
    )
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 52.dp)
            .clip(shape)
            .background(
                if (saved && !loading) NazoPrimary.copy(alpha = 0.12f) else NazoSurfaceVariant,
                shape,
            )
            .clickable(
                enabled = !limitReached && !loading,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = when {
                loading -> Icons.Filled.AutoAwesome
                saved -> Icons.Filled.Bookmark
                else -> Icons.Filled.BookmarkBorder
            },
            contentDescription = when {
                loading -> "Applying saved setup"
                saved -> "Remove saved setup from collections"
                limitReached -> "Collection limit reached; delete a saved setup first"
                else -> "Save setup to collections"
            },
            tint = if (limitReached) NazoTextSecondary else NazoPrimary,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = when {
                loading -> "WAIT"
                saved -> "UNSAVE"
                limitReached -> "FULL"
                else -> "SAVE"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (limitReached) NazoTextSecondary else NazoPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
private fun ChallengeSetupCard(
    mode: NazoMode,
    difficulty: Difficulty,
    questionCount: Int,
    guessingRounds: Int,
    reduceMotion: Boolean,
    setupSaved: Boolean,
    collectionLimitReached: Boolean,
    collectionLoading: Boolean,
    onSaveSetup: () -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
    onQuestionCountSelected: (Int) -> Unit,
    onGuessingRoundsSelected: (Int) -> Unit,
) {
    val cardShape = RoundedCornerShape(22.dp)
    val summary = challengeSummary(mode, difficulty, questionCount, guessingRounds)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NazoSurface, cardShape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.20f), cardShape)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NazoPrimary.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CHALLENGE SETUP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NazoPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(2.dp))
                AnimatedContent(
                    targetState = summary,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(90)) togetherWith fadeOut(tween(70))
                        } else {
                            (fadeIn(tween(160, easing = FastOutSlowInEasing)) +
                                slideInVertically(
                                    tween(180, easing = FastOutSlowInEasing),
                                ) { it / 3 })
                                .togetherWith(
                                    fadeOut(tween(120, easing = FastOutSlowInEasing)) +
                                        slideOutVertically(
                                            tween(150, easing = FastOutSlowInEasing),
                                        ) { -it / 3 },
                                )
                        }
                    },
                    label = "challengeSummary",
                ) { value ->
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            SaveSetupButton(
                saved = setupSaved,
                limitReached = collectionLimitReached,
                loading = collectionLoading,
                onClick = onSaveSetup,
            )
        }

        Spacer(Modifier.height(16.dp))
        if (mode == NazoMode.CATEGORY_CLIMB) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NazoPrimary.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.TrendingUp,
                    contentDescription = null,
                    tint = NazoPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = "Difficulty rises automatically across four themed tiers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        } else {
            ChallengeGroupLabel(
                title = "DIFFICULTY",
                supporting = if (adaptiveDifficultyAvailable(mode)) "Fixed or responsive" else "Choose your pace",
            )
            Spacer(Modifier.height(8.dp))
            ChallengeDifficultyRail(
                mode = mode,
                selected = difficulty,
                onSelected = onDifficultySelected,
            )
        }

        // Count controls are part of this one setup surface rather than a
        // disconnected pill row. Its animated height keeps the card and every
        // sibling below it moving as one unit when a mode has no count choice.
        AnimatedContent(
            targetState = homeCountControls(mode),
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                val transform = if (reduceMotion) {
                    fadeIn(tween(90)) togetherWith fadeOut(tween(70))
                } else {
                    (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 10 })
                        .togetherWith(
                            fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                                slideOutVertically(
                                    tween(180, easing = FastOutSlowInEasing),
                                ) { -it / 10 },
                        )
                }
                transform.using(
                    SizeTransform(clip = false) { _, _ ->
                        if (reduceMotion) snap() else tween(
                            durationMillis = 240,
                            easing = FastOutSlowInEasing,
                        )
                    },
                )
            },
            label = "challengeCountControls",
        ) { controls ->
            when (controls) {
                HomeCountControls.Questions -> ChallengeCountGroup(
                    title = "QUESTIONS",
                    supporting = "Pick a run length",
                    values = listOf(5, 10, 15),
                    selected = questionCount,
                    captions = listOf("Quick", "Standard", "Long"),
                    onSelected = onQuestionCountSelected,
                )

                HomeCountControls.Rounds -> ChallengeCountGroup(
                    title = "ROUNDS",
                    supporting = "Choose your session",
                    values = listOf(1, 3, 5),
                    selected = guessingRounds,
                    captions = listOf("Quick", "Standard", "Marathon"),
                    onSelected = onGuessingRoundsSelected,
                )

                HomeCountControls.None -> Spacer(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ChallengeGroupLabel(title: String, supporting: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = supporting,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ChallengeDifficultyRail(
    mode: NazoMode,
    selected: Difficulty,
    onSelected: (Difficulty) -> Unit,
) {
    val fixedDifficulties = Difficulty.entries.filterNot { it == Difficulty.ADAPTIVE }
    val selectedFixedIndex = fixedDifficulties.indexOf(selected).takeIf { it >= 0 }
    Column(modifier = Modifier.selectableGroup()) {
        NazoSlidingSegmentedRow(
            optionCount = fixedDifficulties.size,
            selectedIndex = selectedFixedIndex,
            segmentHeight = 70.dp,
        ) {
            fixedDifficulties.forEach { level ->
                ChallengeDifficultyOption(
                    difficulty = level,
                    selected = selected == level,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelected(level) },
                )
            }
        }
        if (adaptiveDifficultyAvailable(mode)) {
            Spacer(Modifier.height(8.dp))
            AdaptiveDifficultyOption(
                selected = selected == Difficulty.ADAPTIVE,
                onClick = { onSelected(Difficulty.ADAPTIVE) },
            )
        }
    }
}

@Composable
private fun AdaptiveDifficultyOption(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 16.dp,
        pressedCorner = 8.dp,
    )
    val container by animateColorAsState(
        targetValue = if (selected) NazoPrimary else NazoPrimary.copy(alpha = 0.08f),
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "adaptiveDifficultyContainer",
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary else NazoTextPrimary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "adaptiveDifficultyForeground",
    )
    val supporting by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary.copy(alpha = 0.82f) else NazoTextSecondary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "adaptiveDifficultySupporting",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 62.dp)
            .clip(shape)
            .background(container, shape)
            .border(
                1.dp,
                if (selected) NazoPrimary else NazoPrimary.copy(alpha = 0.24f),
                shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = if (selected) NazoOnPrimary else NazoPrimary,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Adaptive",
                style = MaterialTheme.typography.labelLarge,
                color = foreground,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Responds to accuracy, pace, hints, and misses",
                style = MaterialTheme.typography.labelSmall,
                color = supporting,
                maxLines = 2,
            )
        }
        Text(
            text = "AUTO",
            style = MaterialTheme.typography.labelSmall,
            color = supporting,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
private fun ChallengeDifficultyOption(
    difficulty: Difficulty,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary else NazoTextPrimary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "challengeDifficultyForeground_${difficulty.name}",
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary else NazoPrimary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "challengeDifficultyIcon_${difficulty.name}",
    )
    val icon = when (difficulty) {
        Difficulty.EASY -> Icons.Filled.Lightbulb
        Difficulty.MEDIUM -> Icons.Filled.TrackChanges
        Difficulty.HARD -> Icons.Filled.LocalFireDepartment
        Difficulty.OTAKU_MASTER -> Icons.Filled.WorkspacePremium
        Difficulty.ADAPTIVE -> Icons.Filled.AutoAwesome
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 3.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = difficulty.label,
            style = MaterialTheme.typography.labelMedium,
            color = foreground,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp,
            maxLines = 2,
        )
    }
}

@Composable
private fun ChallengeCountGroup(
    title: String,
    supporting: String,
    values: List<Int>,
    selected: Int,
    captions: List<String>,
    onSelected: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(16.dp))
        ChallengeGroupLabel(title = title, supporting = supporting)
        Spacer(Modifier.height(8.dp))
        NazoSlidingSegmentedRow(
            optionCount = values.size,
            selectedIndex = values.indexOf(selected).takeIf { it >= 0 },
            segmentHeight = 62.dp,
            modifier = Modifier.selectableGroup(),
        ) {
            values.forEachIndexed { index, value ->
                ChallengeCountOption(
                    value = value,
                    caption = captions.getOrElse(index) { "" },
                    selected = selected == value,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelected(value) },
                )
            }
        }
    }
}

@Composable
private fun ChallengeCountOption(
    value: Int,
    caption: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary else NazoTextPrimary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "challengeCountForeground_$value",
    )
    val secondary by animateColorAsState(
        targetValue = if (selected) NazoOnPrimary.copy(alpha = 0.76f) else NazoTextSecondary,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "challengeCountSecondary_$value",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = foreground,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = secondary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/**
 * One stable Home slot for the recommendation policy. Daily stays one tap away
 * when another action wins, avoiding another full-height section on long Home.
 */
@Composable
private fun PersonalizedHomeFocusCard(
    focus: PersonalizedHomeFocus,
    dailyCompleted: Boolean,
    dailyScore: Int,
    dailyBonus: Int,
    dailyChallengeCode: String?,
    enabled: Boolean,
    motionAllowed: Boolean,
    onPrimaryClick: () -> Unit,
    onDailyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 22.dp,
        pressedCorner = 11.dp,
        enabled = enabled,
    )
    val accent = when (focus.action) {
        HomeFocusAction.Daily -> NazoPrimary
        HomeFocusAction.Practice -> MaterialTheme.colorScheme.tertiary
        HomeFocusAction.TopicQuiz -> NazoPrimary
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(accent.copy(alpha = 0.18f), NazoSurface),
                ),
                shape,
            )
            .border(1.dp, accent.copy(alpha = 0.34f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = indication,
            ) {
                Haptics.light(context)
                onPrimaryClick()
            }
            .animateContentSize(tween(if (motionAllowed) 260 else 1))
            .padding(16.dp),
    ) {
        AnimatedContent(
            targetState = focus,
            transitionSpec = {
                if (!motionAllowed) {
                    fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                } else {
                    (fadeIn(tween(180)) + slideInVertically(tween(240)) { it / 5 })
                        .togetherWith(fadeOut(tween(130)) + slideOutVertically(tween(200)) { -it / 6 })
                        .using(SizeTransform(clip = false))
                }
            },
            label = "personalizedHomeFocus",
        ) { recommendation ->
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when (recommendation.action) {
                                HomeFocusAction.Daily -> Icons.Filled.Bolt
                                HomeFocusAction.Practice -> Icons.Filled.School
                                HomeFocusAction.TopicQuiz -> Icons.Filled.AutoAwesome
                            },
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "NEXT FOR YOU",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = recommendation.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = NazoTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = recommendation.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoTextSecondary,
                            maxLines = 2,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = when (recommendation.action) {
                                HomeFocusAction.Daily -> "Play daily ladder"
                                HomeFocusAction.Practice -> "Practice missed questions"
                                HomeFocusAction.TopicQuiz -> "Start recommended quiz"
                            },
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val metaLines = personalizedFocusMetaLines(
                        action = recommendation.action,
                        dailyChallengeCode = dailyChallengeCode,
                        difficulty = recommendation.difficulty,
                        questionCount = recommendation.questionCount,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = accent.copy(alpha = 0.12f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            metaLines.forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                    if (recommendation.action != HomeFocusAction.Daily) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            if (dailyCompleted) {
                                DailyCompletedBadge(
                                    score = dailyScore,
                                    bonus = dailyBonus,
                                    challengeCode = dailyChallengeCode,
                                    motionAllowed = motionAllowed,
                                    modifier = Modifier
                                        .widthIn(max = 232.dp)
                                        .fillMaxWidth(),
                                )
                            } else {
                                val dailyInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = NazoPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier.clickable(
                                        enabled = enabled,
                                        interactionSource = dailyInteraction,
                                        indication = LocalIndication.current,
                                    ) {
                                        Haptics.light(context)
                                        onDailyClick()
                                    },
                                ) {
                                    Text(
                                        text = dailyChallengeCode?.let { "Set $it" } ?: "Daily ready",
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                            .then(
                                                if (motionAllowed) {
                                                    Modifier.basicMarquee(repeatDelayMillis = 1_200)
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NazoPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = if (motionAllowed) {
                                            TextOverflow.Clip
                                        } else {
                                            TextOverflow.Ellipsis
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

internal fun personalizedFocusMetaLines(
    action: HomeFocusAction,
    dailyChallengeCode: String?,
    difficulty: String,
    questionCount: Int,
): List<String> = when (action) {
    HomeFocusAction.Daily -> listOf(
        dailyChallengeCode?.let { "SET $it · 3 STAGES" } ?: "WARM-UP → CLIMB → SUMMIT"
    )
    HomeFocusAction.Practice -> listOf("OFFLINE", "PRACTICE")
    HomeFocusAction.TopicQuiz -> listOf("${difficulty.uppercase()} · $questionCount Q")
}

internal const val DAILY_COMPLETED_DETAIL_MAX_LINES = 1

internal fun dailyCompletedChallengeLabel(challengeCode: String?): String? =
    challengeCode?.trim()?.takeIf(String::isNotEmpty)?.let { "SET $it" }

internal fun dailyCompletedDetailLabel(
    score: Int,
    total: Int,
    bonus: Int,
    challengeCode: String?,
): String = buildList {
    add("$score/${total.coerceAtLeast(0)}")
    if (bonus > 0) add("+$bonus XP")
    dailyCompletedChallengeLabel(challengeCode)?.let(::add)
}.joinToString(" · ")

@Composable
private fun DailyCompletedBadge(
    score: Int,
    bonus: Int,
    challengeCode: String?,
    motionAllowed: Boolean,
    modifier: Modifier = Modifier,
) {
    val copy = contextualEmptyStateCopy(
        state = ContextualEmptyState.DailyComplete,
        dailyScore = score,
        dailyTotal = DailyChallenge.QUESTION_COUNT,
        dailyBonus = bonus,
    )
    val detailLabel = dailyCompletedDetailLabel(
        score = score,
        total = DailyChallenge.QUESTION_COUNT,
        bonus = bonus,
        challengeCode = challengeCode,
    )
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            // The parent gives this badge the row's remaining lane. Its two
            // text lines stay fixed while only the overflowing detail travels.
            .clip(shape)
            .background(NazoSuccess.copy(alpha = 0.11f), shape)
            .border(1.dp, NazoSuccess.copy(alpha = 0.24f), shape)
            .clearAndSetSemantics {
                contentDescription = buildString {
                    append("${copy.title}. ${copy.supporting}")
                    challengeCode?.let { append(". Challenge set $it.") }
                }
            }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContextualEmptyStateArtwork(
            state = ContextualEmptyState.DailyComplete,
            accent = NazoSuccess,
            modifier = Modifier.size(width = 34.dp, height = 28.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DAILY CLEARED",
                style = MaterialTheme.typography.labelSmall,
                color = NazoSuccess,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.45.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detailLabel,
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = DAILY_COMPLETED_DETAIL_MAX_LINES,
                softWrap = false,
                overflow = if (motionAllowed) TextOverflow.Clip else TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (motionAllowed) {
                            Modifier.basicMarquee(repeatDelayMillis = 1_200)
                        } else {
                            Modifier
                        }
                    ),
            )
        }
    }
}

/**
 * Corner-only expressive prototype. The Row keeps its original measurement and
 * full touch target; only the clipping outline and matching border interpolate.
 */
@Composable
private fun PracticeMissesButton(
    practiceCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val expressivePress = rememberNazoExpressivePressState(interactionSource)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val cornerPercent = nazoExpressiveCornerPercent(expressivePress.progress)
                shape = RoundedCornerShape(cornerPercent.roundToInt())
                clip = true
            }
            .drawWithContent {
                val cornerPercent = nazoExpressiveCornerPercent(expressivePress.progress)
                val radius = size.minDimension * cornerPercent / 100f
                drawRoundRect(
                    color = NazoSurface,
                    cornerRadius = CornerRadius(radius, radius),
                )
                drawContent()

                val strokeWidth = 1.dp.toPx()
                val inset = strokeWidth / 2f
                val borderRadius = (radius - inset).coerceAtLeast(0f)
                drawRoundRect(
                    color = NazoPrimary.copy(alpha = 0.35f),
                    topLeft = Offset(inset, inset),
                    size = Size(
                        width = size.width - strokeWidth,
                        height = size.height - strokeWidth,
                    ),
                    cornerRadius = CornerRadius(borderRadius, borderRadius),
                    style = Stroke(width = strokeWidth),
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
            ) {
                Haptics.light(context)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.School,
            contentDescription = null,
            tint = NazoPrimary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Practice your misses ($practiceCount)",
            color = NazoPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun GenerateButton(
    label: String,
    sparkleStyle: String,
    portalEnabled: Boolean,
    enabled: Boolean = true,
    onLaunchPortal: (QuizLaunchOrigin, String, () -> Unit) -> Unit,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberSystemReduceMotion()

    // Tap sequence: one quick sparkle acknowledges the press, then the root
    // portal takes over the motion. `launching` also guards against a second
    // tap queueing a second quiz during that hand-off.
    var launching by remember { mutableStateOf(false) }
    var portalOrigin by remember { mutableStateOf<QuizLaunchOrigin?>(null) }
    val twinkle = remember { Animatable(0f) }

    fun enterLaunchPortal() {
        if (!portalEnabled) {
            // AI generation and Guessing already own a real loading/preparing
            // destination. Keep the button acknowledgement, then enter that
            // flow directly instead of flashing a second full-screen message.
            onClick()
            return
        }
        val origin = portalOrigin
        if (origin == null) {
            // Layout coordinates are normally available long before a tap. If
            // they are not (for example during a rotation frame), never strand
            // the user's action waiting for decorative motion.
            onClick()
        } else {
            onLaunchPortal(origin, label, onClick)
        }
    }

    // The button used to give no visual feedback at all — only haptics — so a
    // press was invisible. Three layers now respond to touch:
    //   1. a spring scale-down while held (the "physical" press),
    //   2. a brightening overlay + lifted elevation that track the press,
    //   3. a slow sheen that sweeps across the face, hinting it is tappable.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.97f else 1f,
        // Springy on release so it feels responsive rather than sluggish.
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "generate_press_scale",
    )
    val pressOverlay by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.16f else 0f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "generate_press_overlay",
    )
    val elevation by animateDpAsState(
        targetValue = if (pressed && !reduceMotion) 1.dp else 8.dp,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "generate_press_elevation",
    )
    val enabledAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.72f,
        animationSpec = if (reduceMotion) snap() else {
            tween(durationMillis = 180, easing = FastOutSlowInEasing)
        },
        label = "generate_enabled_alpha",
    )

    // Idle sheen: a soft highlight that travels left-to-right on a long loop,
    // with a pause between sweeps so it reads as a gentle shine, not a spinner.
    val sheenX = if (reduceMotion) {
        -0.35f
    } else {
        val sheen = rememberInfiniteTransition(label = "generate_sheen")
        val animatedSheen by sheen.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = keyframes<Float> {
                    durationMillis = 4200
                    // Dwell off-screen, sweep across, then hold before repeating.
                    (-0.35f) at 0
                    (-0.35f) at 1400
                    1.35f at 3000 using LinearEasing
                    1.35f at 4200
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "generate_sheen_x",
        )
        animatedSheen
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .onGloballyPositioned { coordinates ->
                portalOrigin = QuizLaunchOrigin.from(coordinates.boundsInRoot())
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = enabledAlpha
            }
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(18.dp),
                ambientColor = NazoPrimary,
                spotColor = NazoPrimary,
            )
            .clip(RoundedCornerShape(18.dp))
            .background(NazoPrimary)
            // Sheen sits above the fill but below the label, and is skipped
            // while pressed so the two effects never overlap.
            .drawWithContent {
                drawContent()
                if (enabled && !pressed && !reduceMotion) {
                    val bandWidth = size.width * 0.38f
                    val center = size.width * sheenX
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                NazoOnPrimary.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            startX = center - bandWidth / 2f,
                            endX = center + bandWidth / 2f,
                        ),
                    )
                }
            }
            // Press brightening, drawn over everything.
            .drawWithContent {
                drawContent()
                if (pressOverlay > 0f) {
                    drawRect(color = NazoOnPrimary.copy(alpha = pressOverlay))
                }
                // The shower sweeps the full button, so it is drawn here rather
                // than on the icon. Clipped by the button's rounded shape.
                if (sparkleStyle == SPARKLE_METEORS && twinkle.value > 0f) {
                    drawMeteorShower(
                        progress = twinkle.value,
                        buttonSize = size,
                        tint = NazoOnPrimary,
                    )
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                // The scale + brighten IS the feedback; a ripple on top would
                // clash with the sheen.
                indication = null,
            ) {
                if (launching) return@clickable
                launching = true
                Haptics.light(context)
                if (reduceMotion) {
                    // The action stays immediate under Remove animations; no
                    // decorative sheen, press transform, sparkle or delay.
                    enterLaunchPortal()
                    launching = false
                    return@clickable
                }
                scope.launch {
                    twinkle.snapTo(0f)
                    // A compact acknowledgement is enough now that the portal
                    // carries the launch itself. Meteors still get a slightly
                    // wider window so their direction remains readable.
                    val duration = if (sparkleStyle == SPARKLE_METEORS) 240 else 180
                    twinkle.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = duration, easing = LinearEasing),
                    )
                    delay(30)
                    enterLaunchPortal()
                    // Reset so returning Home shows a clean, untwinkled icon.
                    twinkle.snapTo(0f)
                    launching = false
                }
            },
    ) {
        // "Start ..." modes keep the magnifier; the quiz modes get the
        // sparkle, which is drawn on a Canvas so each star can twinkle on its
        // own schedule (a plain Icon can only be transformed as a whole).
        val t = twinkle.value
        if (label.startsWith("Start")) {
            // Same pulse, applied to the single glyph.
            val pulse = sin(t * PI.toFloat())
            val iconScale = 1f + 0.25f * pulse
            Icon(
                imageVector = Icons.Filled.ImageSearch,
                contentDescription = null,
                tint = NazoOnPrimary,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        } else {
            Canvas(modifier = Modifier.size(20.dp)) {
                drawTwinklingStars(
                    progress = t,
                    baseColor = NazoOnPrimary,
                    boxSize = size,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = NazoOnPrimary,
            fontWeight = FontWeight.Bold,
        )
    }
}
