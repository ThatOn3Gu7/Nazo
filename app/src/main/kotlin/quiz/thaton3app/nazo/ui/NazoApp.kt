package quiz.thaton3app.nazo.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import java.util.UUID
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.ui.components.LocalRetainedStateStore
import quiz.thaton3app.nazo.ui.components.RetainedStateStore
import quiz.thaton3app.nazo.ui.components.rememberPowerSaveMode
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import quiz.thaton3app.nazo.IntroStyle
import quiz.thaton3app.nazo.LauncherIconSwitcher
import quiz.thaton3app.nazo.R
import quiz.thaton3app.nazo.achievements.Achievement
import quiz.thaton3app.nazo.achievements.AchievementEngine
import quiz.thaton3app.nazo.challenge.ChallengePack
import quiz.thaton3app.nazo.challenge.ChallengePackCatalog
import quiz.thaton3app.nazo.challenge.ChallengePackProgressStore
import quiz.thaton3app.nazo.challenge.ChallengePackResult
import quiz.thaton3app.nazo.crash.CrashReporter
import quiz.thaton3app.nazo.progression.PlayerProgression
import quiz.thaton3app.nazo.progression.streakRoutineProgress
import quiz.thaton3app.nazo.progression.ProgressionReward
import quiz.thaton3app.nazo.daily.DailyChallenge
import quiz.thaton3app.nazo.daily.DailyStore
import quiz.thaton3app.nazo.data.AdaptiveAttempt
import quiz.thaton3app.nazo.data.AdaptiveDifficulty
import quiz.thaton3app.nazo.data.AdaptiveQuizState
import quiz.thaton3app.nazo.data.AdaptiveTier
import quiz.thaton3app.nazo.data.BossQuestion
import quiz.thaton3app.nazo.data.CategoryClimb
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.data.ConfidenceMode
import quiz.thaton3app.nazo.data.ConfidenceResponse
import quiz.thaton3app.nazo.data.ConfidenceRunSummary
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuestionIdentity
import quiz.thaton3app.nazo.data.QuizEngine
import quiz.thaton3app.nazo.data.ReverseQuiz
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.SuddenDeath
import quiz.thaton3app.nazo.data.topicMastery
import quiz.thaton3app.nazo.data.weeklyLearningRecap
import quiz.thaton3app.nazo.data.backup.BackupScheduler
import quiz.thaton3app.nazo.data.remote.ApiClient
import quiz.thaton3app.nazo.data.remote.Connectivity
import quiz.thaton3app.nazo.data.remote.ModelFallbackPolicy
import quiz.thaton3app.nazo.data.remote.QuestionQualityScorer
import quiz.thaton3app.nazo.data.remote.QuizCache
import quiz.thaton3app.nazo.data.remote.QuizCacheLookup
import quiz.thaton3app.nazo.data.settings.AccessibilityPolicy
import quiz.thaton3app.nazo.data.settings.AccessibilityPreferences
import quiz.thaton3app.nazo.data.settings.ApiKeyStore
import quiz.thaton3app.nazo.data.settings.BackupPrefs
import quiz.thaton3app.nazo.data.settings.GentleReturnPreferences
import quiz.thaton3app.nazo.data.settings.MissedQuestionsStore
import quiz.thaton3app.nazo.data.settings.ProfilePreferences
import quiz.thaton3app.nazo.data.settings.QuestionHistoryStore
import quiz.thaton3app.nazo.data.settings.QuizCollection
import quiz.thaton3app.nazo.data.settings.QuizCollectionSetup
import quiz.thaton3app.nazo.data.settings.QuizCollectionStore
import quiz.thaton3app.nazo.data.settings.QuizStatsStore
import quiz.thaton3app.nazo.data.settings.StreakRoutinePreferences
import quiz.thaton3app.nazo.data.settings.ThemePreferences
import quiz.thaton3app.nazo.data.profile.AutomaticCoverState
import quiz.thaton3app.nazo.data.profile.AutomaticCoverStore
import quiz.thaton3app.nazo.data.profile.CoverVisual
import quiz.thaton3app.nazo.data.profile.resolveCoverVisual
import quiz.thaton3app.nazo.modes.guessing_game.GuessApiClient
import quiz.thaton3app.nazo.modes.guessing_game.GuessImageFetcher
import quiz.thaton3app.nazo.modes.guessing_game.GuessPayload
import quiz.thaton3app.nazo.modes.guessing_game.GuessPhase
import quiz.thaton3app.nazo.modes.guessing_game.GuessRoundResult
import quiz.thaton3app.nazo.modes.guessing_game.GuessScoring
import quiz.thaton3app.nazo.modes.guessing_game.GuessingPlayScreen
import quiz.thaton3app.nazo.modes.guessing_game.GuessingResultsScreen
import quiz.thaton3app.nazo.performance.PerformanceMonitor
import quiz.thaton3app.nazo.performance.motionBudgetDecision
import quiz.thaton3app.nazo.records.RecordsStore
import quiz.thaton3app.nazo.records.RivalGhostPolicy
import quiz.thaton3app.nazo.records.RivalGhostResult
import quiz.thaton3app.nazo.records.RivalGhostSetup
import quiz.thaton3app.nazo.records.RivalGhostStore
import quiz.thaton3app.nazo.reminders.ReminderScheduler
import quiz.thaton3app.nazo.session.ActiveGuessSession
import quiz.thaton3app.nazo.session.ActiveQuizSession
import quiz.thaton3app.nazo.session.ActiveSessionStore
import quiz.thaton3app.nazo.session.GameplayCompletionEvent
import quiz.thaton3app.nazo.session.GameplayTimerPhase
import quiz.thaton3app.nazo.session.GameplayTimerState
import quiz.thaton3app.nazo.session.GuessCompletionEvent
import quiz.thaton3app.nazo.session.QuizCompletionEvent
import quiz.thaton3app.nazo.session.SavedGameplayTimer
import quiz.thaton3app.nazo.session.SavedGuessPhase
import quiz.thaton3app.nazo.session.SessionEventLedger
import quiz.thaton3app.nazo.session.SessionMemory
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.components.AiMissingDialog
import quiz.thaton3app.nazo.ui.components.AmbientBackground
import quiz.thaton3app.nazo.ui.components.AvatarAnchorId
import quiz.thaton3app.nazo.ui.components.AvatarAnchorRegistry
import quiz.thaton3app.nazo.ui.components.AvatarFrameCache
import quiz.thaton3app.nazo.ui.components.AvatarVideoHost
import quiz.thaton3app.nazo.ui.components.CHANGELOG_ID
import quiz.thaton3app.nazo.ui.components.ScreenNavigationSlideFraction
import quiz.thaton3app.nazo.ui.components.ScreenNavigationTransitionDurationMs
import quiz.thaton3app.nazo.ui.components.prepareCoverArtwork
import quiz.thaton3app.nazo.ui.components.LocalAvatarAnchorRegistry
import quiz.thaton3app.nazo.ui.components.LocalTopicUnavailableDialog
import quiz.thaton3app.nazo.ui.components.PersistentAvatarVideo
import quiz.thaton3app.nazo.ui.components.QuizLaunchOrigin
import quiz.thaton3app.nazo.ui.components.QuizLaunchPortal
import quiz.thaton3app.nazo.ui.components.avatarOverlayTransform
import quiz.thaton3app.nazo.ui.components.resolveAvatarWinnerScreen
import quiz.thaton3app.nazo.ui.components.FloatingParticlesBackground
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoBottomNav
import quiz.thaton3app.nazo.ui.components.NazoRailWidth
import quiz.thaton3app.nazo.ui.components.NazoTab
import quiz.thaton3app.nazo.ui.components.OfflineWarningDialog
import quiz.thaton3app.nazo.ui.components.StartupMode
import quiz.thaton3app.nazo.ui.components.SettingsSpotlightRequest
import quiz.thaton3app.nazo.ui.components.WhatsNewSheet
import quiz.thaton3app.nazo.ui.components.WhatsNewStore
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.home.gentleReturnPath
import quiz.thaton3app.nazo.ui.home.personalizedHomeFocus
import quiz.thaton3app.nazo.ui.launch.IntroOverlay
import quiz.thaton3app.nazo.ui.mode.ModeLaunchRoute
import quiz.thaton3app.nazo.ui.mode.NazoMode
import quiz.thaton3app.nazo.ui.mode.resolveLaunchRoute
import quiz.thaton3app.nazo.ui.onboarding.OnboardingPrefs
import quiz.thaton3app.nazo.ui.onboarding.OnboardingScreen
import quiz.thaton3app.nazo.ui.screens.*
import quiz.thaton3app.nazo.ui.launch.DeckLaunchCause
import quiz.thaton3app.nazo.ui.launch.DeckLaunchCoordinator
import quiz.thaton3app.nazo.ui.launch.DeckLaunchEvent
import quiz.thaton3app.nazo.ui.launch.DeckLaunchSource
import quiz.thaton3app.nazo.ui.launch.DeckLaunchState
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary
import quiz.thaton3app.nazo.ui.theme.NazoTheme
import quiz.thaton3app.nazo.ui.theme.decodeCustomPaletteSet
import quiz.thaton3app.nazo.ui.theme.encodeCustomPalette
import quiz.thaton3app.nazo.widget.NazoWidgetProvider

// Every destination in the app. One shared subtle slide/fade transition serves
// taps, back arrows, and the progress-driven predictive-back preview.
/**
 * Shortest time a generation loading card stays up before an error may replace
 * it. Comfortably longer than the card's own 160 ms fade-out + 220 ms fade-in,
 * so a retry that fails instantly (no connection) still plays the full
 * Error -> Loading -> Error transition instead of jerking in place.
 */
private const val MIN_LOADING_MS = 900L

/**
 * Kept separate per structural Settings layout. During rotation AnimatedContent
 * briefly composes both layouts; sharing one ScrollState lets their different
 * max ranges overwrite each other and can leave the landscape list clamped.
 */
private val LocalSettingsScrollState = staticCompositionLocalOf<ScrollState> {
    error("Settings scroll state was not provided")
}

internal fun settingsScrollTransferOffset(outgoingValue: Int, incomingMaxValue: Int): Int =
    outgoingValue.coerceIn(0, incomingMaxValue.coerceAtLeast(0))

sealed interface Screen {
    data object Home : Screen
    data object PlayLibrary : Screen
    data object Profile : Screen
    data object Settings : Screen
    data object AiProvider : Screen
    data object Statistics : Screen
    data object TopicMasteryMap : Screen
    data object WeeklyLearningRecap : Screen
    data object Appearance : Screen
    data object Accessibility : Screen
    data object BackupRestore : Screen
    data object AppUpdates : Screen
    data object About : Screen
    data object Changelog : Screen
    data object Licenses : Screen
    data object Credits : Screen
    data object Quiz : Screen
    data object Results : Screen
    data object Loading : Screen
    data object Review : Screen
    data object GuessingGame : Screen
    data object GuessingResults : Screen
    data object VersusHandoff : Screen
    data object VersusResults : Screen
    data object VersusReview : Screen
}

/**
 * Profile's decorative visual work is tied to transition REST, not merely to
 * the navigation stack's destination. [AnimatedContent] composes both screens
 * while moving between them; starting gradient clocks and new media decoders
 * during ordinary entry steals the frames needed by the screen animation.
 *
 * Already-visible media is a separate decision: keep an outgoing/predictive
 * cover surface and GIF moving through an uncommitted scrub. Defer creating a
 * NEW cover surface or starting a newly-entering GIF until ordinary Profile
 * entry has settled; prepared still frames occupy their bounds in the meantime.
 */
internal data class ProfileRenderPolicy(
    val activeVisualWork: Boolean,
    val liveCoverSurfaceAllowed: Boolean,
    /**
     * GIF/WebP playback follows the foreground Profile through an uncommitted
     * predictive-back scrub. A new Profile still waits for entry settlement so
     * navigation never starts a second animated drawable during overlap.
     */
    val avatarAnimationAllowed: Boolean,
    /**
     * Unlike decorative clocks, a playing cover is visible feedback. Keep it
     * live while Profile remains the foreground destination — including an
     * uncommitted predictive-back scrub — and pause only when the pop commits.
     */
    val coverVideoPlaybackAllowed: Boolean,
)

internal fun profileRenderPolicy(
    currentScreen: Screen,
    transitionCurrent: Screen,
    transitionTarget: Screen,
    predictiveBackTarget: Screen?,
): ProfileRenderPolicy {
    val atRest = currentScreen == Screen.Profile &&
        transitionCurrent == Screen.Profile &&
        transitionTarget == Screen.Profile &&
        predictiveBackTarget == null
    val ordinaryEntry = predictiveBackTarget == null &&
        currentScreen == Screen.Profile &&
        transitionCurrent != Screen.Profile
    return ProfileRenderPolicy(
        activeVisualWork = atRest,
        liveCoverSurfaceAllowed = !ordinaryEntry,
        avatarAnimationAllowed = currentScreen == Screen.Profile && !ordinaryEntry,
        coverVideoPlaybackAllowed = currentScreen == Screen.Profile,
    )
}

/**
 * Session-scoped one-shot gate for the normal quiz result choreography.
 *
 * AnimatedContent may dispose Results after Review is opened and compose it
 * again for an ordinary or predictive back preview. Compose-local `remember`
 * cannot distinguish that reconstruction from a newly completed quiz, so the
 * owner above the navigation transition records whether this run's entrance
 * has already started.
 */
internal class QuizCompleteEntranceGate {
    private var pending = false

    fun armForCompletedQuiz() {
        pending = true
    }

    fun shouldPlayEntrance(): Boolean = pending

    fun markEntranceStarted() {
        pending = false
    }
}

/**
 * The one navigation visual language used by both committed navigation and
 * predictive back. A predictive gesture does not substitute a different full-
 * width transition: `SeekableTransitionState.seekTo(progress)` scrubs this same
 * restrained 8% slide and fade as far as the finger has travelled.
 *
 * [direction] is +1 when the target enters from the right and -1 when it enters
 * from the left. [targetZIndex] keeps pushes above and back targets behind the
 * screen being dismissed without changing the motion itself. Android Remove
 * animations keeps the same connected fade but sets the slide to zero and
 * shortens the settle, rather than forcing vestibular motion.
 */
internal const val ReducedMotionNavigationDurationMs = 90

internal fun screenNavigationSlideFraction(reduceMotion: Boolean): Float =
    if (reduceMotion) 0f else ScreenNavigationSlideFraction

internal fun screenNavigationDurationMs(reduceMotion: Boolean): Int =
    if (reduceMotion) ReducedMotionNavigationDurationMs
    else ScreenNavigationTransitionDurationMs

private const val PredictiveBackCueStartFraction = 0.04f
private const val PredictiveBackCueEndFraction = 0.22f
private const val PredictiveBackCueShellFadeFraction = 0.24f
private const val PredictiveBackCueLabelStartFraction = 0.34f
private const val PredictiveBackCueLabelEndFraction = 0.80f
internal const val PredictiveBackCueIntentGateMs = 200
internal const val PredictiveBackCueEntryDurationMs = 160
internal const val PredictiveBackCueExitDurationMs = 220

/**
 * A short, stable identity for the destination underneath a predictive-back
 * scrub. The cue describes the route the stack will reveal; it deliberately
 * does not depend on transient mode copy inside either overlapping screen.
 */
internal fun Screen.predictiveBackTitle(): String = when (this) {
    Screen.Home -> "Home"
    Screen.PlayLibrary -> "Play Library"
    Screen.Profile -> "Profile"
    Screen.Settings -> "Settings"
    Screen.AiProvider -> "AI Provider"
    Screen.Statistics -> "Statistics"
    Screen.TopicMasteryMap -> "Topic Mastery Map"
    Screen.WeeklyLearningRecap -> "Weekly Learning Recap"
    Screen.Appearance -> "Appearance"
    Screen.Accessibility -> "Accessibility Studio"
    Screen.BackupRestore -> "Backup & Restore"
    Screen.AppUpdates -> "App updates"
    Screen.About -> "About"
    Screen.Changelog -> "Changelogs"
    Screen.Licenses -> "Licenses"
    Screen.Credits -> "Credits"
    Screen.Quiz -> "Quiz"
    Screen.Results -> "Results"
    Screen.Loading -> "Loading"
    Screen.Review -> "Answer Review"
    Screen.GuessingGame -> "Guessing Game"
    Screen.GuessingResults -> "Guessing Results"
    Screen.VersusHandoff -> "Versus Handoff"
    Screen.VersusResults -> "Versus Results"
    Screen.VersusReview -> "Versus Review"
}

internal data class PredictiveBackDestinationCue(
    val label: String,
    /** Linear gesture/exit value retained so dismissal can reverse the entrance. */
    val reveal: Float,
    /** Eased geometry value used to grow the cue from a dot into its full pill. */
    val expansion: Float,
    val shellAlpha: Float,
    val labelAlpha: Float,
    val scale: Float,
)

/**
 * Converts system gesture progress into the cue's bounded local timeline. The
 * delay avoids flashing the indicator for tiny accidental edge movements.
 */
internal fun predictiveBackCueReveal(progress: Float): Float = (
    (progress.coerceIn(0f, 1f) - PredictiveBackCueStartFraction) /
        (PredictiveBackCueEndFraction - PredictiveBackCueStartFraction)
).coerceIn(0f, 1f)

/** Limits a newly admitted gesture to the dot-first entrance ramp. */
internal fun predictiveBackCueVisibleReveal(
    progress: Float,
    entryCeiling: Float,
): Float = minOf(
    predictiveBackCueReveal(progress),
    entryCeiling.coerceIn(0f, 1f),
)

/**
 * Builds either side of the same reversible visual sequence. Near zero, the
 * shell is a tiny circle with no legible text. It then opens in both axes while
 * the destination label forms inside it; walking [reveal] back to zero removes
 * the label first, closes the shell into that circle, and only then fades it.
 */
internal fun predictiveBackDestinationCueForReveal(
    target: Screen,
    reveal: Float,
): PredictiveBackDestinationCue {
    val boundedReveal = reveal.coerceIn(0f, 1f)
    val expansion = FastOutSlowInEasing.transform(boundedReveal)
    return PredictiveBackDestinationCue(
        label = "Back to ${target.predictiveBackTitle()}",
        reveal = boundedReveal,
        expansion = expansion,
        shellAlpha = (boundedReveal / PredictiveBackCueShellFadeFraction).coerceIn(0f, 1f),
        labelAlpha = (
            (boundedReveal - PredictiveBackCueLabelStartFraction) /
                (PredictiveBackCueLabelEndFraction - PredictiveBackCueLabelStartFraction)
        ).coerceIn(0f, 1f),
        scale = 0.78f +
            (0.22f * (boundedReveal / PredictiveBackCueShellFadeFraction).coerceIn(0f, 1f)),
    )
}

/**
 * Makes the destination identity arrive with the shared transition rather than
 * flashing at gesture start. The system progress is clamped so cancellation
 * and unusual OEM event ranges cannot overshoot the cue's visual bounds.
 */
internal fun predictiveBackDestinationCue(
    target: Screen?,
    progress: Float,
    gestureInProgress: Boolean,
): PredictiveBackDestinationCue? {
    if (!gestureInProgress || target == null) return null
    return predictiveBackDestinationCueForReveal(
        target = target,
        reveal = predictiveBackCueReveal(progress),
    )
}

private fun subtleScreenNavigationTransform(
    direction: Int,
    targetZIndex: Float,
    reduceMotion: Boolean,
): ContentTransform {
    val slideFraction = screenNavigationSlideFraction(reduceMotion)
    val durationMs = screenNavigationDurationMs(reduceMotion)
    val enter = slideInHorizontally(
        initialOffsetX = { width ->
            (width * slideFraction * direction).roundToInt()
        },
        animationSpec = tween(
            durationMs,
            easing = FastOutSlowInEasing,
        ),
    ) + fadeIn(
        animationSpec = tween(
            durationMs,
            easing = FastOutSlowInEasing,
        ),
    )
    val exit = slideOutHorizontally(
        targetOffsetX = { width ->
            (-width * slideFraction * direction).roundToInt()
        },
        animationSpec = tween(
            durationMs,
            easing = FastOutSlowInEasing,
        ),
    ) + fadeOut(
        animationSpec = tween(
            durationMs,
            easing = FastOutSlowInEasing,
        ),
    )
    return (enter togetherWith exit).apply {
        this.targetContentZIndex = targetZIndex
    }
}

/**
 * The Settings sub-screens that can render in the DETAIL pane of the landscape
 * list-detail layout. Anything else (quiz, results, ...) is full-screen and
 * returns null so it takes over the whole window.
 */
private fun Screen.asSettingsDetail(): Screen? = when (this) {
    Screen.AiProvider,
    Screen.Statistics,
    Screen.TopicMasteryMap,
    Screen.WeeklyLearningRecap,
    Screen.Appearance,
    Screen.Accessibility,
    Screen.BackupRestore,
    Screen.AppUpdates,
    Screen.About,
    // Nested Statistics/About routes stay in the same detail pane rather than
    // taking over the window in landscape.
    Screen.Changelog,
    Screen.Licenses,
    Screen.Credits -> this
    else -> null
}

internal data class NazoNavigationChromeTarget(
    val selectedTab: NazoTab?,
    val visible: Boolean,
)

/** Selection is retained for Settings details even when portrait hides the bar. */
internal fun nazoNavigationChromeTarget(
    screen: Screen,
    landscape: Boolean,
    showOnboarding: Boolean,
): NazoNavigationChromeTarget {
    val settingsDetail = screen.asSettingsDetail() != null
    val selectedTab = when {
        screen == Screen.Home -> NazoTab.Home
        screen == Screen.Settings || settingsDetail -> NazoTab.Settings
        else -> null
    }
    val visible = !showOnboarding && (
        screen == Screen.Home ||
            screen == Screen.Settings ||
            (landscape && settingsDetail)
        )
    return NazoNavigationChromeTarget(selectedTab = selectedTab, visible = visible)
}

/**
 * Detail routes pushed from another detail route, rather than directly from
 * the Settings list. They stack on their parent so Back returns to the screen
 * that opened them instead of skipping straight to Settings.
 */
private fun Screen.stacksOnSettingsDetail(): Boolean =
    this == Screen.TopicMasteryMap || this == Screen.WeeklyLearningRecap ||
        this == Screen.Changelog || this == Screen.Licenses || this == Screen.Credits

/** Shown in the detail pane before the user has picked a settings section. */
@Composable
private fun SettingsDetailPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Pick a section on the left",
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
        )
    }
}

private data class LocalTopicMissRequest(
    val topic: String,
    val difficulty: String,
    val count: Int,
    val mode: String,
)

private data class PendingQuizLaunch(
    val id: Long,
    val origin: QuizLaunchOrigin,
    val label: String,
    val launch: () -> Unit,
)

private data class GenerationCredentials(
    val provider: String,
    val key: String,
    val model: String,
)

private data class GenerationRequest(
    val topic: String,
    val difficulty: String,
    val count: Int,
    val provider: String,
    val key: String,
    val model: String,
    /** Null for ordinary mode decks; otherwise the reserved final question's tier. */
    val finaleDifficulty: String? = null,
    /** Requests and preserves a broad-to-specialist four-tier deck. */
    val categoryClimb: Boolean = false,
    /** Transforms the generated source deck into answer-first question matching. */
    val reverseQuiz: Boolean = false,
    /** True when this request is the automatic one-shot retry with another model. */
    val isFallback: Boolean = false,
    val fallbackFromModel: String? = null,
    val fallbackCause: String? = null,
)

private data class GameplayEventResult(
    val beforeStats: QuizStats,
    val afterStats: QuizStats,
    val beforeBonusXp: Int,
    val beforeAchievements: List<Achievement>,
    val previousBest: Int = -1,
    val newRecord: Boolean = false,
    val dailyBonus: Int = 0,
    val challengeResult: ChallengePackResult? = null,
    val rivalResult: RivalGhostResult? = null,
)

/**
 * Opens a link (or a mailto:) in whatever app handles it.
 *
 * Wrapped in runCatching because a device with no browser — or no mail client
 * for a mailto: — throws ActivityNotFoundException, and a dead link should not
 * crash the About screen.
 */
private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

@Composable
fun NazoApp(launchDailyChallenge: Boolean = false) {
    val context = LocalContext.current
    val activeSessionStore = remember { ActiveSessionStore(context.applicationContext) }
    val sessionEventLedger = remember { SessionEventLedger(context.applicationContext) }
    // SharedPreferences, rather than a saved-instance-state Bundle, carries the
    // exact generated payload safely across process death without risking the
    // Binder transaction limit. The store rejects corrupt/expired snapshots.
    // If completion reached the durable ledger before a process death, the old
    // active checkpoint is no longer resumable; its event will replay instead.
    val restoredSession = remember {
        activeSessionStore.load()?.takeUnless { snapshot ->
            sessionEventLedger.hasCompletion(snapshot.sessionId).also { completed ->
                if (completed) activeSessionStore.clear()
            }
        }
    }
    val restoredQuiz = restoredSession as? ActiveQuizSession
    val restoredGuess = restoredSession as? ActiveGuessSession
    val restoredAtEpochMs = remember { System.currentTimeMillis() }
    val restoredAtElapsedMs = remember { SystemClock.elapsedRealtime() }
    fun restoreTimer(
        phase: GameplayTimerPhase,
        remainingMs: Long,
        savedAtEpochMs: Long,
    ): GameplayTimerState = GameplayTimerState.restore(
        saved = SavedGameplayTimer(phase, remainingMs),
        savedAtEpochMs = savedAtEpochMs,
        nowEpochMs = restoredAtEpochMs,
        nowElapsedMs = restoredAtElapsedMs,
    )

    val apiKeyStore = remember { ApiKeyStore(context) }
    val themePrefs = remember { ThemePreferences(context) }
    val streakRoutinePrefs = remember { StreakRoutinePreferences(context) }
    var streakRoutine by remember { mutableStateOf(streakRoutinePrefs.routine) }
    val accessibilityPrefs = remember { AccessibilityPreferences(context.applicationContext) }
    val statsStore = remember { QuizStatsStore(context.applicationContext) }
    var quizStats by remember { mutableStateOf(statsStore.get()) }
    val gentleReturnPreferences = remember {
        GentleReturnPreferences(context.applicationContext)
    }
    var acknowledgedReturnActivityDay by remember {
        mutableStateOf(gentleReturnPreferences.acknowledgedActivityEpochDay)
    }
    val quizCollectionStore = remember { QuizCollectionStore(context.applicationContext) }
    var quizCollections by remember { mutableStateOf(quizCollectionStore.get()) }
    val challengePackStore = remember { ChallengePackProgressStore(context.applicationContext) }
    var challengePackProgress by remember { mutableStateOf(challengePackStore.get()) }
    var activeChallengePackId by remember { mutableStateOf(restoredQuiz?.challengePackId) }
    var lastChallengePackResult by remember { mutableStateOf<ChallengePackResult?>(null) }
    // Personal bests (Phase 4): separate tiny store; previous best is captured
    // right before a finished run is submitted so the results screens can show
    // either the "New Record!" badge or the standing best as a caption.
    val recordsStore = remember { RecordsStore(context.applicationContext) }
    val rivalGhostStore = remember { RivalGhostStore(context.applicationContext) }
    var rivalGhosts by remember { mutableStateOf(rivalGhostStore.get()) }
    var activeRivalSetup by remember { mutableStateOf(restoredQuiz?.rivalSetup) }
    var activeRivalGhost by remember {
        mutableStateOf(
            restoredQuiz?.rivalSetup?.let { setup ->
                rivalGhosts.firstOrNull { RivalGhostPolicy.matches(it, setup) }
            }
        )
    }
    var lastRivalGhostResult by remember { mutableStateOf<RivalGhostResult?>(null) }
    var quizPrevBest by remember { mutableIntStateOf(-1) }
    var quizNewRecord by remember { mutableStateOf(false) }
    var guessPrevBest by remember { mutableIntStateOf(-1) }
    var guessNewRecord by remember { mutableStateOf(false) }
    // Daily challenge (Phase 5): flag marks the in-flight quiz as today's
    // daily; the earned bonus is surfaced on the results screen.
    val dailyStore = remember { DailyStore(context.applicationContext) }
    var isDailyQuiz by remember { mutableStateOf(restoredQuiz?.daily ?: false) }
    var quizDailyEpochDay by remember { mutableStateOf(restoredQuiz?.dailyEpochDay) }
    var quizDailyChallengeCode by remember {
        mutableStateOf(restoredQuiz?.dailyChallengeCode)
    }
    var lastDailyBonus by remember { mutableIntStateOf(0) }
    var lastBossBonus by remember { mutableIntStateOf(0) }
    var lastSuddenDeathBonus by remember { mutableIntStateOf(0) }
    // Accessibility Studio: all assists are durable, local, and applied live.
    var appReduceMotion by remember { mutableStateOf(accessibilityPrefs.reduceMotion) }
    var highContrast by remember { mutableStateOf(accessibilityPrefs.highContrast) }
    var accessibilityTextScale by remember { mutableStateOf(accessibilityPrefs.textScale) }
    var timerAssist by remember { mutableStateOf(accessibilityPrefs.timerAssist) }
    var classicHomeLayout by remember { mutableStateOf(accessibilityPrefs.classicHomeLayout) }
    var hapticsEnabled by remember { mutableStateOf(accessibilityPrefs.hapticsEnabled) }
    // Sound effects remain in their original store for backward compatibility,
    // but their controls now live beside the other feedback assists.
    var soundEnabled by remember { mutableStateOf(Sounds.isEnabled(context)) }
    var soundTheme by remember { mutableStateOf(Sounds.getTheme(context)) }
    // Daily reminder notification (final polish pack): opt-in, evening-only.
    var remindersEnabled by remember { mutableStateOf(ReminderScheduler.isEnabled(context)) }
    val profilePrefs = remember { ProfilePreferences(context) }
    var profileName by remember { mutableStateOf(profilePrefs.username) }
    var profilePictureUri by remember { mutableStateOf(profilePrefs.profilePictureUri) }
    // Cover banner image (Profile only): null = no stored photo.
    var coverPictureUri by remember { mutableStateOf(profilePrefs.coverPictureUri) }
    // Built-in cover preset id (photo_*/gradient_*); null = gallery/default.
    // Stored SEPARATELY from the photo uri so presets never discard it.
    var coverPresetId by remember { mutableStateOf(profilePrefs.coverPresetId) }
    var automaticCoverEnabled by remember {
        mutableStateOf(profilePrefs.automaticCoverEnabled)
    }
    var automaticCoverState by remember {
        mutableStateOf<AutomaticCoverState>(
            AutomaticCoverStore.cachedArtifact(context, profilePictureUri)
                ?.let(AutomaticCoverState::Ready)
                ?: AutomaticCoverState.Idle
        )
    }
    var automaticCoverPreviewActive by remember { mutableStateOf(false) }

    // Video avatars prepare BEFORE any screen asks for them: as soon as the
    // saved URI is known (app start, avatar change, backup restore), kick off
    // codec setup and a background poster-frame decode. By the time Home,
    // Profile or a predictive-back preview composes an avatar view, the
    // player is already preparing and the poster is usually cached — so the
    // surface handoff paints real content immediately instead of an empty
    // circle. Both calls are idempotent/async (never block this effect), and
    // an avatar that isn't a video releases any idle player instead.
    LaunchedEffect(profilePictureUri) {
        AvatarVideoHost.prepareForAvatar(context, profilePictureUri)
        AvatarFrameCache.warmFromDisc(context, profilePictureUri)
    }

    // Automatic artifacts are generated only while selected or when the cover
    // sheet explicitly requests a preview. A source-key guard in ProfileScreen
    // prevents the old avatar's artifact from flashing during replacement.
    LaunchedEffect(profilePictureUri, automaticCoverEnabled, automaticCoverPreviewActive) {
        val source = profilePictureUri
        val cached = AutomaticCoverStore.cachedArtifact(context, source)
        if (cached != null) {
            automaticCoverState = AutomaticCoverState.Ready(cached)
            return@LaunchedEffect
        }
        if (!automaticCoverEnabled && !automaticCoverPreviewActive) {
            AutomaticCoverStore.discardAll(context)
            automaticCoverState = AutomaticCoverState.Idle
            return@LaunchedEffect
        }

        automaticCoverState = source?.let(AutomaticCoverState::Preparing)
            ?: AutomaticCoverState.Unavailable(
                sourceUri = null,
                message = "Add a photo or MP4 video avatar to preview automatic matching.",
            )
        if (source == null) {
            AutomaticCoverStore.discardAll(context)
            return@LaunchedEffect
        }

        AutomaticCoverStore.prepare(context, source)
            .onSuccess { artifact ->
                if (profilePictureUri == artifact.sourceUri) {
                    automaticCoverState = AutomaticCoverState.Ready(artifact)
                }
            }
            .onFailure { failure ->
                if (profilePictureUri == source) {
                    AutomaticCoverStore.discardAll(context)
                    val message = failure.message
                        ?: "Couldn't prepare an automatic cover from that avatar."
                    automaticCoverState = AutomaticCoverState.Unavailable(source, message)
                    if (automaticCoverEnabled) {
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                }
            }
    }

    // Validate the retained manual medium even when a preset currently sits on
    // top of it. A dead private path should not survive indefinitely in prefs.
    LaunchedEffect(coverPictureUri) {
        val uri = coverPictureUri ?: return@LaunchedEffect
        val localPath = runCatching { Uri.parse(uri).path }.getOrNull()
        if (uri.startsWith("file://") &&
            (localPath.isNullOrBlank() || !java.io.File(localPath).isFile)
        ) {
            coverPictureUri = null
            profilePrefs.coverPictureUri = null
            Toast.makeText(
                context,
                "Your saved cover is no longer available.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    // Prepare only the RESOLVED cover while Home is idle. Photos enter Coil's
    // exact request cache and videos enter the bounded poster cache; no live
    // decoder is created here. This moves disk/metadata work off the first
    // Home -> Profile transition without wasting work on a hidden manual medium.
    val activeAutomaticArtifact =
        (automaticCoverState as? AutomaticCoverState.Ready)?.artifact
            ?.takeIf { it.sourceUri == profilePictureUri }
    val activeCoverVisual: CoverVisual = remember(
        coverPictureUri,
        coverPresetId,
        automaticCoverEnabled,
        activeAutomaticArtifact,
    ) {
        resolveCoverVisual(
            galleryUri = coverPictureUri,
            presetId = coverPresetId,
            automaticEnabled = automaticCoverEnabled,
            automaticArtifact = activeAutomaticArtifact,
        )
    }
    LaunchedEffect(activeCoverVisual) {
        prepareCoverArtwork(context, activeCoverVisual)
    }
    val backupPrefs = remember { BackupPrefs(context) }
    val settingsPortraitScrollState = rememberScrollState()
    val settingsLandscapeScrollState = rememberScrollState()

    // First-launch onboarding tour (ui/onboarding). Shown as an overlay above
    // the app until completed/skipped, then never again (persisted flag).
    val onboardingPrefs = remember { OnboardingPrefs(context) }
    var showOnboarding by remember { mutableStateOf(!onboardingPrefs.completed) }

    // Persistent question anti-repeat memory (survives launches; the
    // session-scoped layer stays in SessionMemory).
    val questionHistory = remember { QuestionHistoryStore(context.applicationContext) }
    // Generated decks are an expiring, backup-excluded snapshot. Loading once
    // here makes exact recent setups available after process death and offline.
    remember { QuizCache.initialize(context.applicationContext) }
    // Practice deck: questions the player has missed and not yet re-mastered.
    val missedStore = remember { MissedQuestionsStore(context.applicationContext) }
    var missedCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        BackupScheduler.apply(context, backupPrefs.autoBackupFrequency)
        // Re-arm the reminder worker if the pref survived a backup/restore
        // onto a device where the WorkManager job was never scheduled.
        ReminderScheduler.syncSchedule(context.applicationContext)
    }

    // Offline / online mode.
    //
    // `offlineMode` is THE offline state and the single source of truth: the
    // Settings switch shows it, and every game path branches on it. It is
    // session-only (never persisted).
    //
    // This used to be `forceOffline || detectedOffline`, which broke two ways:
    // detection could not be turned off (the switch was powerless while the
    // network was down), and the switch itself read `forceOffline` alone, so it
    // showed OFF while the app was actually running offline. Detection now
    // *drives* the switch instead of overriding it.
    var offlineMode by remember { mutableStateOf(false) }
    // Last probe result. Not part of the mode — it only tells us whether an
    // online attempt can actually succeed.
    var networkOffline by remember { mutableStateOf(false) }
    // Shown when the user asks for something online while the network is down.
    var offlineDialogMode by remember { mutableStateOf<StartupMode?>(null) }
    var showAiMissingDialog by remember { mutableStateOf(false) }
    var pendingQuizRequest by remember { mutableStateOf<Triple<String, String, Int>?>(null) }
    val isOfflineMode = offlineMode

    // Re-runnable connectivity probe. Bumping the counter re-runs it.
    var connectivityProbe by remember { mutableIntStateOf(0) }
    // Tracks the previous probe result so we can act on TRANSITIONS only.
    var wasNetworkOffline by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(connectivityProbe) {
        val offline = !Connectivity.isOnline(context)
        networkOffline = offline
        // Auto-enable offline mode when connectivity is LOST (including at
        // launch), silently — no startup popup. Keying on the transition, not
        // the raw state, is what lets the user switch back to online mode while
        // still disconnected: with the network unchanged there is no
        // transition, so nothing re-enables the switch behind their back.
        if (offline && wasNetworkOffline != true) {
            offlineMode = true
        }
        wasNetworkOffline = offline
    }

    // Re-probe whenever the app returns to the foreground: the usual way
    // connectivity comes back is the user leaving to fix Wi-Fi and returning.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                connectivityProbe++
                // The day can roll over while the app sits in the background,
                // which is exactly how a streak gets broken. Re-reading on
                // resume lets QuizStatsStore.get() apply the streak expiry, so
                // coming back the day after a missed day shows the reset
                // immediately instead of a stale number.
                quizStats = statsStore.get()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // In-app changelog: one-time "What's new" sheet after an update. A true
    // first launch (onboarding shown) marks the current changelog as seen
    // silently — a brand-new user needs no diff.
    val whatsNewStore = remember { WhatsNewStore(context.applicationContext) }
    var showWhatsNew by remember { mutableStateOf(false) }
    LaunchedEffect(showOnboarding, offlineDialogMode) {
        if (showOnboarding) {
            whatsNewStore.lastSeenId = CHANGELOG_ID
        } else if (offlineDialogMode == null && whatsNewStore.lastSeenId != CHANGELOG_ID) {
            delay(700) // let the intro/home settle first
            showWhatsNew = true
        }
    }

    var themeMode by remember { mutableStateOf(themePrefs.mode) }
    var accentName by remember { mutableStateOf(themePrefs.accent) }
    var customPalette by remember {
        mutableStateOf(
            decodeCustomPaletteSet(
                light = themePrefs.customLightPalette,
                dark = themePrefs.customDarkPalette,
            )
        )
    }
    var navBarFloating by remember { mutableStateOf(themePrefs.floatingNavBar) }
    var backgroundStyle by remember { mutableStateOf(themePrefs.backgroundStyle) }
    var selectedTitleId by remember { mutableStateOf(themePrefs.selectedTitleId) }
    var celebrationStyle by remember { mutableStateOf(themePrefs.celebrationStyle) }
    var sparkleStyle by remember { mutableStateOf(themePrefs.sparkleStyle) }
    // sanitize(): an update can retire an icon variant, leaving the saved pref
    // pointing at a manifest component that no longer exists.
    var appIcon by remember {
        mutableStateOf(
            LauncherIconSwitcher.sanitize(context, themePrefs.appIcon)
                .also { if (it != themePrefs.appIcon) themePrefs.appIcon = it }
        )
    }

    // Launcher-icon theme sync now happens silently when the app is backgrounded
    // (see MainActivity.onStop); no in-app prompt is shown. The Appearance toggle
    // (iconFollowsOsTheme) just persists the preference.

    // Home-screen quiz preset (topic / difficulty / count) is hoisted to this
    // always-composed root so the user's last selection survives navigating into a
    // quiz and back. rememberSaveable keeps it across process death too. (A
    // rememberSaveable placed *inside* HomeScreen did not restore under the
    // AnimatedContent swap, so the source of truth lives here.)
    var homeTopic by rememberSaveable { mutableStateOf("") }
    var homeDifficultyName by rememberSaveable { mutableStateOf(Difficulty.MEDIUM.name) }
    var homeQuestionCount by rememberSaveable { mutableStateOf(5) }

    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    // Navigation back-stack: `navigationStack` is the source of truth for where we are and
    // where "back" should return to. Both the system back (gesture / hardware button) and the
    // in-app back arrows pop this stack, so a user always returns to the screen they came from.
    val restoredDestination = when {
        restoredQuiz?.destination == ActiveQuizSession.Destination.VERSUS_HANDOFF -> Screen.VersusHandoff
        restoredQuiz != null -> Screen.Quiz
        restoredGuess != null -> Screen.GuessingGame
        else -> null
    }
    val navigationStack = remember {
        mutableStateListOf<Screen>().apply {
            add(Screen.Home)
            restoredDestination?.let(::add)
        }
    }
    val currentScreen = navigationStack.last()
    LaunchedEffect(currentScreen) {
        CrashReporter.note("Screen opened: ${currentScreen.predictiveBackTitle()}")
    }
    var settingsSpotlightToken by remember { mutableIntStateOf(0) }
    var settingsSpotlightRequest by remember {
        mutableStateOf<SettingsSpotlightRequest?>(null)
    }
    // +1 pushes toward deeper content (new screen enters from the right), -1
    // returns toward Home (target enters from the left). Predictive back keeps
    // using the gesture edge and ignores this ordinary-navigation direction.
    var ordinaryNavigationDirection by remember { mutableIntStateOf(1) }
    // Video-avatar anchor slots (which circle the persistent app-level
    // video surface is positioned over). Remembered next to the navigation
    // state: it outlives every screen swap by design.
    val avatarAnchorRegistry = remember { AvatarAnchorRegistry() }
    // Screen content width (post rail-inset) for the overlay's replicated
    // subtle navigation slide; probed from the screens AnimatedContent.
    var screensWidthPx by remember { mutableIntStateOf(0) }

    // Dialog state that has to outlive the portrait <-> landscape layout swap.
    // Remembered HERE, above the layout-mode AnimatedContent, so it is not part
    // of the subtree that rotation replaces. See RetainedState.kt.
    val retainedState = remember { RetainedStateStore() }
    // Rotation does not change currentScreen, so this never fires on rotate --
    // only on real navigation, which preserves the old behaviour of leaving a
    // screen closing its dialogs. Settings is kept because it stays composed as
    // the master pane while a detail screen is open in landscape.
    LaunchedEffect(currentScreen) {
        retainedState.forgetAllExcept(
            listOf(currentScreen.toString(), Screen.Settings.toString())
        )
    }
    var backPressedOnce by remember { mutableStateOf(false) }

    // Predictive back: the system gesture drives the screen transition directly.
    // SeekableTransitionState lets BackEventCompat.progress scrub the real
    // AnimatedContent transition (the same mechanism Navigation Compose uses
    // for its predictive-back pop previews), so the shared subtle slide/fade
    // tracks gesture progress while the screen behind is revealed. Committing
    // settles to the popped screen; cancelling settles back to where we were. The state is
    // remembered HERE, above the layout-mode AnimatedContent, so it is bound
    // to its Transition exactly once and survives layout swaps.
    val screenTransitionState = remember { SeekableTransitionState<Screen>(Screen.Home) }
    val screenTransition = rememberTransition(
        transitionState = screenTransitionState,
        label = "nazoScreenTransition",
    )
    var predictiveBackInProgress by remember { mutableStateOf(false) }
    var predictiveBackTarget by remember { mutableStateOf<Screen?>(null) }
    var predictiveBackEdgeDirection by remember { mutableIntStateOf(1) }
    // The cancel-settle coroutine, if one is running. A new gesture must cancel
    // it before touching screenTransitionState: the settle's frame loop holds
    // no animation mutator between its seekTo calls, so nothing else can stop
    // it, and its leftover seekTo/snapTo would otherwise land mid-gesture.
    // Side channel only — never read during composition.
    var settleJob by remember { mutableStateOf<Job?>(null) }
    // Layout-mode derivation, hoisted from the content area so the back handler
    // and the content branches share one definition: the full-screen screen
    // transition (the one the gesture seeks) is only composed while the
    // landscape Settings list-detail layout is NOT active.
    val settingsDetail = currentScreen.asSettingsDetail()
    val showListDetail = isLandscape() && !showOnboarding &&
        (currentScreen == Screen.Settings || settingsDetail != null)
    val profilePolicy = profileRenderPolicy(
        currentScreen = currentScreen,
        transitionCurrent = screenTransitionState.currentState,
        transitionTarget = screenTransitionState.targetState,
        predictiveBackTarget = predictiveBackTarget,
    )
    // Set this before either AnimatedContent child composes. Anchors then see
    // the correct capture policy in the very first transition/settlement frame,
    // rather than briefly publishing transformed placement as resting bounds.
    avatarAnchorRegistry.captureEnabled =
        screenTransitionState.currentState == screenTransitionState.targetState

    // Keep the seekable transition aligned with ordinary directional motion,
    // and settle any interrupted predictive gesture. Commit: currentScreen is
    // already the popped screen,
    // so animateTo continues the same segment to completion (unchanged).
    // Cancel: reverse the scrub on the SAME segment, frame-stepped exactly
    // like the finger, instead of letting animateTo flip the segment — the
    // flip runs the transition's target-change path, whose initial-value
    // alignment animates toward the former target's declared enter offset,
    // which shows as a small directional bounce before the settle. snapTo then
    // normalizes the state machine at rest (a visual no-op at fraction 0), so
    // the next navigation starts from
    // a clean segment rather than a stale one.
    LaunchedEffect(currentScreen, predictiveBackInProgress) {
        val settle = coroutineContext[Job]
        settleJob = settle
        try {
            if (!predictiveBackInProgress) {
                val cancelledTo = predictiveBackTarget
                if (cancelledTo != null && cancelledTo == screenTransitionState.targetState &&
                    currentScreen != screenTransitionState.targetState
                ) {
                    val durationNanos =
                        ScreenNavigationTransitionDurationMs * 1_000_000L
                    val startNanos = withFrameNanos { it }
                    val from = screenTransitionState.fraction
                    var value = from
                    while (value > 0f) {
                        val elapsedNanos = (withFrameNanos { it } - startNanos).coerceAtLeast(0L)
                        // Ownership check: this loop may only overwrite the
                        // fraction it last wrote itself. If the live fraction
                        // has moved — a new gesture's snapTo/seekTo took over —
                        // abandon the settle without its final snapTo and leave
                        // the state to its new owner. The captured `from`
                        // timeline must never overwrite newer progress.
                        if (screenTransitionState.fraction != value) return@LaunchedEffect
                        val t = FastOutSlowInEasing.transform(
                            (elapsedNanos.toFloat() / durationNanos).coerceIn(0f, 1f)
                        )
                        value = from * (1f - t)
                        screenTransitionState.seekTo(value, cancelledTo)
                    }
                    screenTransitionState.snapTo(currentScreen)
                } else {
                    screenTransitionState.animateTo(currentScreen)
                }
                // Cleared after the settle so the transitionSpec can still pick the
                // matching commit/cancel variant while the settle plays.
                if (predictiveBackTarget != null) predictiveBackTarget = null
            }
        } finally {
            if (settleJob === settle) settleJob = null
        }
    }

    fun navigate(screen: Screen) {
        // Already on it — nothing to do.
        if (navigationStack.lastOrNull() == screen) return
        // Settings hub behaves like a "single top" destination: browsing
        // Appearance → back → Statistics → back → About used to push a fresh
        // Settings entry each time, so the stack grew
        // Home > Settings > Appearance > Settings > Statistics > ... and back
        // out of the last sub-screen replayed every earlier one before finally
        // leaving Settings. Popping to the existing entry keeps the stack at
        // Home > Settings > <sub-screen>, so one back always leaves the
        // sub-screen and the next one leaves Settings.
        // Scoped deliberately to the settings hub. Gameplay screens legitimately
        // recur in one journey (Quiz > Results > Quiz again), and popping back
        // to the earlier entry there would throw away the Results the player is
        // returning from.
        if (screen == Screen.Settings || screen.asSettingsDetail() != null) {
            val existing = navigationStack.indexOf(screen)
            if (existing >= 0) {
                ordinaryNavigationDirection = -1
                while (navigationStack.lastIndex > existing) {
                    navigationStack.removeAt(navigationStack.lastIndex)
                }
                return
            }
            // Entering a sibling sub-screen directly from another one (only
            // possible in the landscape list-detail layout) should REPLACE it,
            // not stack on it.
            if (navigationStack.lastOrNull()?.asSettingsDetail() != null &&
                screen.asSettingsDetail() != null &&
                !screen.stacksOnSettingsDetail()
            ) {
                ordinaryNavigationDirection = 1
                navigationStack[navigationStack.lastIndex] = screen
                return
            }
        }
        ordinaryNavigationDirection = 1
        navigationStack.add(screen)
    }
    fun replace(screen: Screen) {
        if (navigationStack.isNotEmpty()) {
            ordinaryNavigationDirection = 1
            navigationStack[navigationStack.lastIndex] = screen
        }
    }
    fun goBack() {
        if (navigationStack.size > 1) {
            ordinaryNavigationDirection = -1
            navigationStack.removeAt(navigationStack.lastIndex)
        }
    }
    fun goHome() {
        ordinaryNavigationDirection = -1
        navigationStack.clear()
        navigationStack.add(Screen.Home)
    }

    // System/back-arrow exits from active gameplay are explicit quits just like
    // the screens' close buttons. Clear synchronously so a completed back
    // gesture followed by immediate process death cannot resurrect the run.
    fun goBackClearingActiveSession() {
        activeSessionStore.clear()
        activeChallengePackId = null
        lastChallengePackResult = null
        goBack()
    }

    // Leaving Home cancels the "press back again to exit" flag; it also auto-resets after 2s.
    LaunchedEffect(currentScreen) {
        if (currentScreen != Screen.Home) backPressedOnce = false
        // Practice-deck badge stays fresh every time Home comes back.
        if (currentScreen == Screen.Home) missedCount = missedStore.count()
    }
    LaunchedEffect(backPressedOnce) {
        if (backPressedOnce) {
            delay(2000)
            backPressedOnce = false
        }
    }

    val activity = context as? Activity
    val systemReduceMotion = rememberSystemReduceMotion()
    val accessibilityReduceMotion = AccessibilityPolicy.reduceMotion(
        systemReduceMotion,
        appReduceMotion,
    )
    val batterySaverActive = rememberPowerSaveMode()
    val motionBudget = motionBudgetDecision(
        accessibilityRequested = accessibilityReduceMotion,
        batterySaverActive = batterySaverActive,
    )
    val reduceMotion = motionBudget.reduceMotion
    LaunchedEffect(
        motionBudget.accessibilityRequested,
        motionBudget.batterySaverRequested,
        motionBudget.reduceMotion,
    ) {
        PerformanceMonitor.recordMotionPolicy(
            accessibilityRequested = motionBudget.accessibilityRequested,
            batterySaverRequested = motionBudget.batterySaverRequested,
            effectiveReduction = motionBudget.reduceMotion,
        )
    }

    // The local-bank launch cover lives above the shared navigation tree, so
    // Home and Quiz remain single live instances. AI-backed starts bypass it
    // and enter their existing Loading destination directly.
    var quizLaunchCounter by remember { mutableLongStateOf(0L) }
    var pendingQuizLaunch by remember { mutableStateOf<PendingQuizLaunch?>(null) }
    var quizLaunchDestinationHiddenAt by remember { mutableLongStateOf(0L) }

    fun requestQuizLaunch(origin: QuizLaunchOrigin, label: String, launch: () -> Unit) {
        if (reduceMotion) {
            launch()
        } else if (pendingQuizLaunch == null) {
            val id = ++quizLaunchCounter
            quizLaunchDestinationHiddenAt = 0L
            pendingQuizLaunch = PendingQuizLaunch(id, origin, label, launch)
        }
    }

    PredictiveBackHandler(enabled = true) { progress ->
        val backTarget = navigationStack.getOrNull(navigationStack.lastIndex - 1)
        // Preview only when the full-screen screen transition is on screen and
        // a real screen sits behind this one: not at the Home root
        // (double-back-to-exit), not behind the blocking dialogs, and not under
        // reduced motion (the preview is decorative; navigation is unaffected).
        val canPreview = backTarget != null &&
            pendingQuizLaunch == null &&
            offlineDialogMode == null &&
            !showAiMissingDialog &&
            !showListDetail &&
            !reduceMotion

        predictiveBackTarget = if (canPreview) backTarget else null
        predictiveBackInProgress = canPreview

        try {
            if (canPreview) {
                // A cancelled gesture's settle may still be scrubbing its way
                // home. Cancel it before touching the transition (its frame
                // loop holds no mutator between seekTo calls, so it is
                // otherwise unstoppable), then land the state at rest. snapTo
                // also serialises behind any settle seekTo that is mid-flight
                // (the mutator mutex waits for it to die), so when it returns
                // the transition belongs to this gesture.
                //
                // Every gesture must then seek a segment built for its own
                // direction. seekTo reuses the previous segment when the target
                // is unchanged (it only snaps the fraction), so a previous
                // gesture's segment — with its slide direction baked into the
                // enter/exit animations — would leak into this one: a left-edge
                // cancel immediately followed by a right-edge swipe reused the
                // left direction. snapTo lands the transition on the current
                // screen first (a fast no-op when it is already at rest), so the
                // first seekTo below always builds a fresh segment that picks up
                // this gesture's direction.
                settleJob?.cancel()
                screenTransitionState.snapTo(currentScreen)
                // Let one full composition pass land the snapTo above before
                // seeking. The handler otherwise seeks in the same dispatch
                // (the first progress event is already buffered), and the two
                // write-passes coalesce into one composition that sees the same
                // (currentState, targetState, segment) gesture 1 already
                // composed: the animation updater is then never re-invoked, the
                // seek's resetSnapValue marker is never consumed, and every
                // seekTo becomes a silent no-op — a frozen preview until some
                // later state change unsticks it. Frame callbacks run before
                // each frame's composition, so two ticks guarantee the snapTo
                // writes (and the composition acknowledgement of the target
                // state) are applied before the first seekTo below.
                withFrameNanos { }
                withFrameNanos { }
            }

            progress.collect { event ->
                if (canPreview && backTarget != null) {
                    if (BuildConfig.DEBUG) {
                        Log.d("NazoPredictiveBack", "progress=${event.progress}")
                    }
                    predictiveBackEdgeDirection =
                        if (event.swipeEdge == BackEventCompat.EDGE_RIGHT) -1 else 1
                    screenTransitionState.seekTo(event.progress, backTarget)
                }
            }

            // Gesture completed (or a hardware/back-key press arrived with no
            // gesture progress): run the same decision logic as always. The
            // sub-second launch portal has already claimed its action, so a
            // back event during that cover is ignored rather than starting a
            // quiz after Home has exited.
            if (pendingQuizLaunch != null) {
                Unit
            } else if (offlineDialogMode != null) {
                offlineDialogMode = null
            } else if (showAiMissingDialog) {
                // Preserve the existing non-dismissible AI configuration dialog.
            } else if (navigationStack.size > 1) {
                if (currentScreen == Screen.Quiz ||
                    currentScreen == Screen.VersusHandoff ||
                    currentScreen == Screen.GuessingGame
                ) {
                    goBackClearingActiveSession()
                } else {
                    goBack()
                }
            } else {
                // Home keeps Nazo's existing double-back-to-exit behavior.
                if (backPressedOnce) {
                    activity?.finish()
                } else {
                    backPressedOnce = true
                    Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }
        } finally {
            predictiveBackInProgress = false
            if (!canPreview) predictiveBackTarget = null
        }
    }
    var questions by remember { mutableStateOf(restoredQuiz?.questions ?: emptyList()) }
    var userAnswers by remember { mutableStateOf(restoredQuiz?.userAnswers ?: emptyList()) }
    var confidenceResponses by remember {
        mutableStateOf(restoredQuiz?.confidenceResponses ?: emptyList())
    }
    var confidenceHintsRemaining by remember {
        mutableIntStateOf(restoredQuiz?.confidenceHintsRemaining ?: -1)
    }
    var confidenceCurrentHintUsed by remember {
        mutableStateOf(restoredQuiz?.confidenceCurrentHintUsed == true)
    }
    var pendingConfidenceAnswer by remember {
        mutableStateOf(restoredQuiz?.confidencePendingAnswer)
    }
    var pendingConfidenceAssisted by remember {
        mutableStateOf(restoredQuiz?.confidencePendingAssisted == true)
    }
    var pendingConfidenceResponse by remember {
        mutableStateOf(restoredQuiz?.confidencePendingResponse)
    }
    var lastConfidenceSummary by remember { mutableStateOf<ConfidenceRunSummary?>(null) }
    var currentQuestionIndex by remember {
        mutableIntStateOf(restoredQuiz?.currentQuestionIndex ?: 0)
    }
    var score by remember { mutableIntStateOf(restoredQuiz?.score ?: 0) }
    var quizDifficulty by remember { mutableStateOf(restoredQuiz?.difficulty ?: "Medium") }
    var adaptiveQuizState by remember {
        mutableStateOf(restoredQuiz?.adaptiveState ?: AdaptiveQuizState())
    }
    // Question-based modes share one play flow and persist this discriminator.
    var quizMode by remember { mutableStateOf(restoredQuiz?.mode ?: "normal") }
    var bossEnabled by remember { mutableStateOf(restoredQuiz?.bossEnabled ?: false) }
    fun activeQuestionDifficulty(): String = when {
        BossQuestion.isFinale(bossEnabled, currentQuestionIndex, questions.size) ->
            questions.getOrNull(currentQuestionIndex)?.difficulty ?: quizDifficulty
        quizMode == CategoryClimb.MODE ->
            questions.getOrNull(currentQuestionIndex)?.difficulty
                ?: CategoryClimb.tierForQuestion(currentQuestionIndex, questions.size).difficulty.label
        AdaptiveDifficulty.isAdaptive(quizDifficulty) ->
            questions.getOrNull(currentQuestionIndex)?.difficulty ?: adaptiveQuizState.tier.label
        else -> quizDifficulty
    }
    val restoredQuizDowntimeMs = restoredQuiz?.let {
        (restoredAtEpochMs - it.savedAtEpochMs).coerceAtLeast(0L)
    } ?: 0L
    var quizElapsedBaseMs by remember {
        mutableLongStateOf((restoredQuiz?.quizElapsedMs ?: 0L) + restoredQuizDowntimeMs)
    }
    var quizStartedAt by remember {
        mutableLongStateOf(if (restoredQuiz != null) restoredAtElapsedMs else 0L)
    }
    var pendingQuizAnswer by remember { mutableStateOf(restoredQuiz?.pendingAnswer) }
    var pendingQuizTimeUp by remember { mutableStateOf(restoredQuiz?.pendingTimeUp ?: false) }
    // Blitz shares the timer machine but keeps one run-wide clock instead of
    // restarting per question.
    var blitzTimer by remember {
        mutableStateOf(
            restoredQuiz?.takeIf { it.mode == "blitz" }?.let {
                restoreTimer(
                    phase = it.blitzTimerPhase,
                    remainingMs = it.blitzRemainingMs,
                    savedAtEpochMs = it.savedAtEpochMs,
                )
            } ?: GameplayTimerState.notStarted()
        )
    }
    var questionTimer by remember {
        mutableStateOf(
            restoredQuiz?.let {
                restoreTimer(
                    phase = it.questionTimerPhase,
                    remainingMs = it.questionRemainingMs,
                    savedAtEpochMs = it.savedAtEpochMs,
                )
            } ?: GameplayTimerState.notStarted()
        )
    }
    // Completion time is a result snapshot, not a value recalculated from the
    // current clock. Predictive-back seeking recomposes both screens on every
    // progress frame, so deriving elapsed time in Results made a cancelled
    // preview visibly restart the finished quiz's timer.
    var quizFinishedAt by remember { mutableLongStateOf(0L) }

    fun restartQuestionClock() {
        val baseSeconds = QuizEngine.specFor(activeQuestionDifficulty()).secondsPerQuestion
        val seconds = AccessibilityPolicy.seconds(baseSeconds, timerAssist)
        questionTimer = GameplayTimerState.running(
            durationMs = seconds * 1_000L,
            nowElapsedMs = SystemClock.elapsedRealtime(),
        )
        pendingQuizAnswer = null
        pendingQuizTimeUp = false
        confidenceCurrentHintUsed = false
        pendingConfidenceAnswer = null
        pendingConfidenceAssisted = false
        pendingConfidenceResponse = null
    }

    fun restartQuizClock() {
        confidenceResponses = emptyList()
        confidenceHintsRemaining = -1
        lastConfidenceSummary = null
        quizElapsedBaseMs = 0L
        quizStartedAt = SystemClock.elapsedRealtime()
        quizFinishedAt = 0L
        blitzTimer = GameplayTimerState.notStarted()
        restartQuestionClock()
    }

    fun freezeQuizClock() {
        if (quizFinishedAt == 0L) quizFinishedAt = SystemClock.elapsedRealtime()
    }

    // Lives above AnimatedContent so reconstructing Results as Review's back
    // target cannot replay completion sounds, confetti, haptics, or entrances.
    val quizCompleteEntranceGate = remember { QuizCompleteEntranceGate() }
    // State-layer guards: callbacks can be dispatched twice before a button's
    // next disabled/removed frame, so progression itself owns idempotence.
    val quizProgressionGate = remember { QuizProgressionGate() }
    val guessProgressionGate = remember { GuessProgressionGate() }
    var quizSessionId by remember { mutableStateOf(restoredQuiz?.sessionId.orEmpty()) }
    var guessSessionId by remember { mutableStateOf(restoredGuess?.sessionId.orEmpty()) }

    fun startQuizGameplaySession() {
        quizSessionId = UUID.randomUUID().toString()
        quizProgressionGate.startSession()
    }

    fun startGuessGameplaySession() {
        guessSessionId = UUID.randomUUID().toString()
        guessProgressionGate.startSession()
    }

    // Transient summary for the game that just ended. It is derived from the
    // same stores as Statistics/Profile and deliberately never persisted.
    var lastProgressionReward by remember { mutableStateOf<ProgressionReward?>(null) }

    // ---- Question-based game modes (share the quiz screen/flow) ----
    // Finite Quiz/Confidence/Category Climb/Reverse Quiz and endless/timed/party variants.
    // Survival: 3 lives; the run ends on the 3rd wrong answer. Batches of 5
    // keep getting appended (AI when available, local bank otherwise).
    var survivalWrongs by remember { mutableIntStateOf(restoredQuiz?.survivalWrongs ?: 0) }
    var survivalFetching by remember { mutableStateOf(false) }
    // Versus: which player is at the phone (1 or 2) + Player 1's final score.
    var versusStage by remember { mutableIntStateOf(restoredQuiz?.versusStage ?: 1) }
    var versusP1Score by remember { mutableIntStateOf(restoredQuiz?.versusP1Score ?: 0) }
    // P1's picks, frozen at the handoff so the head-to-head review can show
    // both players side by side.
    var versusP1Answers by remember {
        mutableStateOf<List<String?>>(restoredQuiz?.versusP1Answers ?: emptyList())
    }

    // ---- Guessing Game (modes/guessing_game) ----
    // Home-screen mode preset is hoisted here too (like the quiz presets) so the
    // user's last selection survives navigating away and back.
    // Last game mode played/selected is pre-selected on launch (falls back
    // to Quiz for anything stored that isn't a valid mode name).
    var homeMode by rememberSaveable {
        mutableStateOf(
            NazoMode.entries.firstOrNull { it.name == themePrefs.lastMode }?.name
                ?: NazoMode.QUIZ.name
        )
    }
    var guessRounds by rememberSaveable { mutableIntStateOf(3) }
    var guessTopic by remember { mutableStateOf(restoredGuess?.topic ?: "") }
    var guessDifficulty by remember { mutableStateOf(restoredGuess?.difficulty ?: "Medium") }
    var guessPhase by remember {
        mutableStateOf<GuessPhase>(
            when (val phase = restoredGuess?.phase) {
                SavedGuessPhase.Preparing -> GuessPhase.Preparing(restoredGuess.round)
                is SavedGuessPhase.Playing -> GuessPhase.Playing(phase.payload, phase.imageUrl)
                is SavedGuessPhase.Error -> GuessPhase.Error(phase.message, phase.offline)
                null -> GuessPhase.Idle
            }
        )
    }
    // "blur" | "pixel" — the guessing game's image reveal style (Appearance).
    var guessRevealStyle by remember { mutableStateOf(themePrefs.guessRevealStyle) }
    // Whether the guessing game auto-crops mystery images to the character's
    // face + upper body (Appearance → Guessing Game).
    var guessAutoCrop by remember { mutableStateOf(themePrefs.guessAutoCrop) }
    var guessRound by remember { mutableIntStateOf(restoredGuess?.round ?: 1) }
    var guessTotalRounds by remember { mutableIntStateOf(restoredGuess?.totalRounds ?: 3) }
    var guessScore by remember { mutableIntStateOf(restoredGuess?.score ?: 0) }
    var guessResults by remember {
        mutableStateOf<List<GuessRoundResult>>(restoredGuess?.results ?: emptyList())
    }
    // Outcome of the CURRENT round (null until the player answers or time runs
    // out) — drives the in-place reveal on the play screen.
    var guessRoundResult by remember { mutableStateOf(restoredGuess?.roundResult) }
    var guessRoundTimer by remember {
        mutableStateOf(
            restoredGuess?.let {
                restoreTimer(
                    phase = it.roundTimerPhase,
                    remainingMs = it.roundRemainingMs,
                    savedAtEpochMs = it.savedAtEpochMs,
                )
            } ?: GameplayTimerState.notStarted()
        )
    }
    // Targets already played this game, so the AI keeps picking something new.
    // (Round-target anti-repeat moved to session/SessionMemory.guessAvoidList()
    // — it now spans ALL guessing games this launch, not just one game, and
    // shares the per-session lifecycle with the quiz question memory.)
    // In-flight round generation (AI call + image fetch) — cancelled on quit
    // so a stale round can never write into a newer game's state.
    var guessJob by remember { mutableStateOf<Job?>(null) }
    // Same role as generationToken. The existing stale-check compares round
    // numbers, which cannot tell two attempts at the SAME round apart — exactly
    // what tapping Retry produces — so a cancelled attempt could still write its
    // error over the new attempt's Preparing card.
    var guessToken by remember { mutableStateOf(0) }
    // Same dwell clock as loadingShownAt, for the guessing game's Preparing card.
    var guessPreparingAt by remember { mutableStateOf(0L) }
    // Next-round prefetch: while round N is loading / being played, round
    // N+1's AI answer set + mystery image are already being built in the
    // background, so "Next Round" is usually instant (see
    // kickGuessPrefetch / guessNext).
    //  - [guessPrefetch]    = a finished, not-yet-consumed round
    //  - [guessPrefetchJob] = the in-flight build; when it completes AFTER
    //    the player tapped Next, it hands the round straight to Playing
    var guessPrefetch by remember { mutableStateOf<PrefetchedGuessRound?>(null) }
    var guessPrefetchJob by remember { mutableStateOf<Job?>(null) }

    val scope = rememberCoroutineScope()
    var deckLaunchState by remember {
        mutableStateOf<DeckLaunchState>(DeckLaunchState.Idle)
    }
    var deckLaunchAttempt by remember { mutableIntStateOf(0) }
    // Monotonic id of the newest generation execution. A retry or fallback
    // bumps it, so an older provider response that finishes later can tell it
    // has been superseded and drop its result instead of racing the new one. A
    // plain Job reference is not enough here: the auto-fallback path re-enters
    // launchGeneration from
    // INSIDE the running job, so cancelling "the previous job" would cancel the
    // very coroutine doing the cancelling.
    var generationToken by remember { mutableStateOf(0) }
    // Kept only so leaving the screen can stop a request that is still running.
    var generationJob by remember { mutableStateOf<Job?>(null) }
    // When the current Loading state began, so a failure that arrives almost
    // instantly can still be held long enough for the spinner to be seen.
    var loadingShownAt by remember { mutableStateOf(0L) }
    var generationRequest by remember { mutableStateOf<GenerationRequest?>(null) }
    var localTopicMiss by remember { mutableStateOf<LocalTopicMissRequest?>(null) }
    var aiGenerated by remember { mutableStateOf(restoredQuiz?.aiGenerated ?: false) }
    // Cache keys (provider:model:topic:difficulty:count) for AI question-sets that have already
    // been ANSWERED this session. If a regeneration hits a cache entry that's in here, we bypass
    // the cache and pull a fresh set from the API — so "Generate AI quiz" again doesn't repeat
    // questions the user just did. Session-only (in-memory), so a relaunch starts fresh anyway.
    var answeredKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    fun transitionDeckLaunch(event: DeckLaunchEvent) {
        deckLaunchState = DeckLaunchCoordinator.transition(deckLaunchState, event)
    }

    fun beginDeckLaunch(): Int {
        val attemptId = ++deckLaunchAttempt
        transitionDeckLaunch(DeckLaunchEvent.Start(attemptId))
        return attemptId
    }

    fun beginDeckRetry(provider: String, model: String): Int {
        val attemptId = ++deckLaunchAttempt
        transitionDeckLaunch(
            DeckLaunchEvent.Retry(
                attemptId = attemptId,
                provider = provider,
                model = model,
            ),
        )
        return attemptId
    }

    fun cancelDeckLaunch() {
        generationToken++
        generationJob?.cancel()
        deckLaunchState.attemptId.takeIf { it > 0 }?.let { attemptId ->
            transitionDeckLaunch(DeckLaunchEvent.Cancel(attemptId))
        }
    }

    fun beginImmediateLocalDeck(): Int {
        val attemptId = beginDeckLaunch()
        transitionDeckLaunch(
            DeckLaunchEvent.PrepareLocal(
                attemptId = attemptId,
                cause = DeckLaunchCause.Initial,
            ),
        )
        return attemptId
    }

    fun completeImmediateLocalDeck(attemptId: Int) {
        transitionDeckLaunch(
            DeckLaunchEvent.Succeed(
                attemptId = attemptId,
                source = DeckLaunchSource.Local,
                cause = DeckLaunchCause.Initial,
            ),
        )
    }

    /**
     * Holds the caller until the loading card has been on screen for
     * [MIN_LOADING_MS].
     *
     * Retrying with no connection fails in about a millisecond, so the state
     * went Error -> Loading -> Error within a single frame: the cross-fade never
     * ran and the user saw one jarring jerk instead of a retry. Waiting out the
     * remainder makes the spinner genuinely appear and the return to the error
     * card read as a deliberate transition. A slow failure waits for nothing,
     * since the deadline has long passed by the time it returns.
     */
    suspend fun awaitMinimumLoading() {
        val elapsed = SystemClock.elapsedRealtime() - loadingShownAt
        if (elapsed < MIN_LOADING_MS) delay(MIN_LOADING_MS - elapsed)
    }

    /** [awaitMinimumLoading] for the guessing game's Preparing card. */
    suspend fun awaitMinimumPreparing() {
        val elapsed = SystemClock.elapsedRealtime() - guessPreparingAt
        if (elapsed < MIN_LOADING_MS) delay(MIN_LOADING_MS - elapsed)
    }

    fun achievementsFor(stats: QuizStats) = AchievementEngine.compute(
        stats = stats,
        hasPerfectQuiz = listOf("Easy", "Medium", "Hard", "Otaku Master", "Adaptive", "Daily")
            .any { recordsStore.quizBestPercent(it) >= 100 },
        dailiesCompleted = dailyStore.completedCount(),
        suddenDeathBest = recordsStore.suddenDeathBest(),
    )

    fun captureProgressionReward(
        beforeStats: QuizStats,
        afterStats: QuizStats,
        beforeBonusXp: Int,
        beforeAchievements: List<quiz.thaton3app.nazo.achievements.Achievement>,
    ) {
        val reward = PlayerProgression.rewardBetween(
            before = PlayerProgression.from(beforeStats, beforeBonusXp),
            after = PlayerProgression.from(afterStats, dailyStore.totalBonusXp()),
            beforeAchievements = beforeAchievements,
            afterAchievements = achievementsFor(afterStats),
        )
        lastProgressionReward = reward.copy(
            streakProtectionEarned = PlayerProgression.streakProtectionEarnedBetween(
                beforeStats,
                afterStats,
            ),
        )
    }

    /** Applies one durable completion event to every derived store, then acknowledges it. */
    fun applyGameplayCompletion(event: GameplayCompletionEvent): GameplayEventResult {
        val beforeStats = statsStore.get()
        val beforeBonusXp = dailyStore.totalBonusXp()
        val beforeAchievements = achievementsFor(beforeStats)
        var previousBest = -1
        var newRecord = false
        var dailyBonus = 0
        var challengeResult: ChallengePackResult? = null
        var rivalResult: RivalGhostResult? = null

        when (event) {
            is QuizCompletionEvent -> {
                check(
                    statsStore.record(
                        difficulty = event.difficulty,
                        questions = event.questions,
                        userAnswers = event.userAnswers,
                        bonusXpEarned = event.bonusXpEarned,
                        confidenceResponses = event.confidenceResponses,
                        eventId = event.eventId,
                    ) || statsStore.hasAppliedEvent(event.eventId)
                ) { "Unable to persist quiz completion stats" }
                val score = event.correctCount
                if (event.challengePackId != null) {
                    challengeResult = challengePackStore.submit(
                        packId = event.challengePackId,
                        score = score,
                        eventId = event.eventId,
                    )
                    challengePackProgress = challengePackStore.get()
                    previousBest = challengeResult.previousBest?.let { previous ->
                        (previous * 100) / challengeResult.pack.questionCount
                    } ?: -1
                } else {
                    when (event.mode) {
                        ConfidenceMode.MODE -> {
                            previousBest = recordsStore.confidenceBestPercent(event.difficulty)
                            newRecord = recordsStore.submitConfidence(
                                event.difficulty,
                                score,
                                event.questions.size,
                            )
                        }
                        CategoryClimb.MODE -> {
                            previousBest = recordsStore.categoryClimbBestPercent()
                            newRecord = recordsStore.submitCategoryClimb(score, event.questions.size)
                        }
                        ReverseQuiz.MODE -> {
                            previousBest = recordsStore.reverseQuizBestPercent(event.difficulty)
                            newRecord = recordsStore.submitReverseQuiz(
                                event.difficulty,
                                score,
                                event.questions.size,
                            )
                        }
                        "survival" -> {
                            previousBest = recordsStore.survivalBest()
                            newRecord = recordsStore.submitSurvival(score)
                        }
                        SuddenDeath.MODE -> {
                            previousBest = recordsStore.suddenDeathBest()
                            newRecord = recordsStore.submitSuddenDeath(score)
                        }
                        "blitz" -> {
                            previousBest = recordsStore.blitzBest()
                            newRecord = recordsStore.submitBlitz(score)
                        }
                        else -> {
                            previousBest = recordsStore.quizBestPercent(event.difficulty)
                            newRecord = recordsStore.submitQuiz(
                                event.difficulty,
                                score,
                                event.questions.size,
                            )
                        }
                    }
                }
                if (event.mode !in setOf("survival", SuddenDeath.MODE, "blitz")) {
                    val speedMode = when {
                        event.dailyEpochDay != null -> "Daily"
                        event.challengePackId != null -> "Challenge Pack"
                        event.mode == ConfidenceMode.MODE -> "Confidence"
                        event.mode == CategoryClimb.MODE -> "Category Climb"
                        event.mode == ReverseQuiz.MODE -> "Reverse Quiz"
                        else -> "Quiz"
                    }
                    recordsStore.submitSpeed(
                        mode = speedMode,
                        difficulty = event.difficulty,
                        questionCount = event.questions.size,
                        correctCount = score,
                        elapsedMillis = event.elapsedMillis,
                    )
                }
                event.dailyEpochDay?.let { epochDay ->
                    dailyBonus = dailyStore.recordCompletionForDay(
                        epochDay = epochDay,
                        correct = score,
                        total = event.questions.size,
                        eventId = event.eventId,
                        challengeCode = checkNotNull(event.dailyChallengeCode),
                    )
                }
                rivalResult = event.rivalSetup?.let { setup ->
                    rivalGhostStore.submit(
                        setup = setup,
                        correct = score,
                        totalQuestions = event.questions.size,
                        elapsedMillis = event.elapsedMillis,
                        eventId = event.eventId,
                    ).also {
                        rivalGhosts = rivalGhostStore.get()
                    }
                }
            }
            is GuessCompletionEvent -> {
                check(
                    statsStore.recordGuessing(
                        difficulty = event.difficulty,
                        topic = event.topic,
                        answered = event.outcomes.size,
                        correct = event.correctCount,
                        outcomes = event.outcomes,
                        eventId = event.eventId,
                    ) || statsStore.hasAppliedEvent(event.eventId)
                ) { "Unable to persist guessing completion stats" }
                previousBest = recordsStore.guessBestPoints(event.difficulty, event.totalRounds)
                newRecord = recordsStore.submitGuess(
                    event.difficulty,
                    event.totalRounds,
                    event.points,
                )
            }
        }

        recordsStore.recordStreakMilestones(
            previousBest = event.previousBestStreak,
            currentBest = event.resultingBestStreak,
            eventId = event.eventId,
        )
        val afterStats = statsStore.get()
        check(sessionEventLedger.markApplied(event.eventId) ||
            sessionEventLedger.hasCompletion(event.sessionId))
        quizStats = afterStats
        NazoWidgetProvider.refreshAll(context.applicationContext)
        return GameplayEventResult(
            beforeStats = beforeStats,
            afterStats = afterStats,
            beforeBonusXp = beforeBonusXp,
            beforeAchievements = beforeAchievements,
            previousBest = previousBest,
            newRecord = newRecord,
            dailyBonus = dailyBonus,
            challengeResult = challengeResult,
            rivalResult = rivalResult,
        )
    }

    // Replay is silent: durable stats/rewards are repaired before the player
    // starts another game, while one-shot Results choreography is not replayed.
    LaunchedEffect(Unit) {
        sessionEventLedger.pendingEvents().forEach(::applyGameplayCompletion)
    }

    fun runLocal(
        topic: String,
        difficulty: String,
        count: Int,
        attemptId: Int = deckLaunchState.attemptId,
        cause: DeckLaunchCause = DeckLaunchCause.Initial,
    ) {
        val activeAttempt = attemptId.takeIf { it > 0 } ?: beginDeckLaunch()
        transitionDeckLaunch(
            DeckLaunchEvent.PrepareLocal(
                attemptId = activeAttempt,
                cause = cause,
            ),
        )
        // Anti-repeat (session + persistent history): over-fetch from the
        // bank, prefer questions the player hasn't answered this launch OR
        // in the recent past, and only top up with seen ones when the pool
        // is exhausted — a small topic must still fill a full quiz.
        val pool = when {
            quizMode == CategoryClimb.MODE -> {
                val candidates = LocalQuestionBank.getAdaptiveQuestions(count * 12, topic)
                if (topic.isBlank()) CategoryClimb.singleThemeCandidates(candidates) else candidates
            }
            AdaptiveDifficulty.isAdaptive(difficulty) ->
                LocalQuestionBank.getAdaptiveQuestions(count * 4, topic)
            else -> LocalQuestionBank.getQuestions(count * 4, topic, difficulty)
        }
        if (pool.isEmpty()) {
            offlineDialogMode = null
            transitionDeckLaunch(
                DeckLaunchEvent.Fail(
                    attemptId = activeAttempt,
                    message = "No local questions are available for this topic.",
                    canUseLocal = false,
                ),
            )
            localTopicMiss = LocalTopicMissRequest(topic, difficulty, count, quizMode)
            return
        }
        localTopicMiss = null
        fun unseenFirst(candidates: List<Question>): List<Question> {
            val (seen, fresh) = candidates.partition {
                SessionMemory.isQuestionSeen(it) || questionHistory.isSeen(it)
            }
            return fresh + seen
        }
        val bossTarget = BossQuestion.targetTier(difficulty, adaptiveQuizState.tier)
        val bossPool = if (bossEnabled) {
            LocalQuestionBank.getQuestions(count * 2, topic, bossTarget.label)
        } else {
            emptyList()
        }
        val selected = if (quizMode == CategoryClimb.MODE) {
            val fresh = pool.filterNot {
                SessionMemory.isQuestionSeen(it) || questionHistory.isSeen(it)
            }
            CategoryClimb.arrangeDeck(
                candidates = if (fresh.size >= count) fresh else unseenFirst(pool),
                count = count,
            )
        } else if (quizMode == ReverseQuiz.MODE) {
            ReverseQuiz.selectSourceDeck(unseenFirst(pool), count)
        } else {
            BossQuestion.buildLocalDeck(
                regularCandidates = unseenFirst(pool),
                bossCandidates = unseenFirst(bossPool),
                count = count,
                enabled = bossEnabled,
                difficulty = difficulty,
                adaptiveTarget = adaptiveQuizState.tier,
            )
        }
        val ordered = if (
            quizMode != CategoryClimb.MODE && AdaptiveDifficulty.isAdaptive(difficulty)
        ) {
            AdaptiveDifficulty.prioritizeNextQuestion(
                questions = selected,
                answeredQuestionIndex = -1,
                target = adaptiveQuizState.tier,
                lockFinalQuestion = bossEnabled,
            )
        } else {
            selected
        }
        val playable = if (quizMode == ReverseQuiz.MODE) {
            if (ordered.size < count) emptyList() else ReverseQuiz.transformDeck(ordered)
        } else {
            ordered
        }
        if (playable.isEmpty()) {
            offlineDialogMode = null
            transitionDeckLaunch(
                DeckLaunchEvent.Fail(
                    attemptId = activeAttempt,
                    message = "The local question set could not fill this game.",
                    canUseLocal = false,
                ),
            )
            localTopicMiss = LocalTopicMissRequest(topic, difficulty, count, quizMode)
            return
        }
        questions = playable
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        transitionDeckLaunch(
            DeckLaunchEvent.Succeed(
                attemptId = activeAttempt,
                source = DeckLaunchSource.Local,
                cause = cause,
            ),
        )
        // Score-and-time races begin when the first question is ready, never
        // while a provider or local deck is still being prepared.
        restartQuizClock()
        startQuizGameplaySession()
        if (navigationStack.last() in setOf(Screen.Loading, Screen.Results)) {
            replace(Screen.Quiz)
        } else {
            navigate(Screen.Quiz)
        }
    }

    fun generationCacheKey(req: GenerationRequest): String = QuizCache.key(
        req.provider,
        req.model,
        req.topic,
        req.difficulty,
        req.count,
        req.finaleDifficulty,
        req.categoryClimb,
        req.reverseQuiz,
    )

    /**
     * Launches a policy-approved generated cache entry without touching the provider.
     * Online launches require a recent, mostly-unseen deck; offline launches may
     * use an older exact-setup snapshot, but both still pass the quality gate.
     */
    fun launchCachedDeck(
        req: GenerationRequest,
        attemptId: Int,
        cause: DeckLaunchCause,
        offlineFallback: Boolean,
    ): Boolean {
        val cacheKey = generationCacheKey(req)
        if (!offlineFallback && cacheKey in answeredKeys) return false
        val lookup = QuizCache.lookup(
            key = cacheKey,
            requestedCount = req.count,
            offline = offlineFallback,
            isSeen = { question ->
                SessionMemory.isQuestionSeen(question) || questionHistory.isSeen(question)
            },
        )
        val cached = (lookup as? QuizCacheLookup.Hit)?.questions ?: return false

        // Defense in depth for persisted entries written by an older build or
        // damaged after storage: weak cache content is evicted, never played.
        val approvedCache = QuestionQualityScorer.filterBatch(cached).accepted
        if (approvedCache.size < req.count) {
            QuizCache.remove(cacheKey)
            return false
        }
        val (seen, fresh) = approvedCache.partition {
            SessionMemory.isQuestionSeen(it) || questionHistory.isSeen(it)
        }
        val prioritized = if (req.categoryClimb && fresh.size >= req.count) {
            fresh
        } else {
            fresh + seen
        }
        val shuffled = prioritized.take(approvedCache.size).map { it.withShuffledOptions() }
        val selected = when {
            req.categoryClimb -> CategoryClimb.arrangeDeck(shuffled, req.count)
            req.reverseQuiz -> ReverseQuiz.selectSourceDeck(shuffled, req.count)
            else -> BossQuestion.arrangeGeneratedDeck(
                candidates = shuffled,
                enabled = req.finaleDifficulty != null,
                difficulty = req.difficulty,
                adaptiveTarget = adaptiveQuizState.tier,
                preferredFinalIdentity = approvedCache.lastOrNull()?.identity,
            )
        }
        val ordered = if (
            !req.categoryClimb && AdaptiveDifficulty.isAdaptive(req.difficulty)
        ) {
            AdaptiveDifficulty.prioritizeNextQuestion(
                questions = selected,
                answeredQuestionIndex = -1,
                target = adaptiveQuizState.tier,
                lockFinalQuestion = req.finaleDifficulty != null,
            )
        } else {
            selected
        }
        val playable = when {
            req.reverseQuiz && ordered.size < req.count -> emptyList()
            req.reverseQuiz -> ReverseQuiz.transformDeck(ordered)
            else -> ordered
        }
        if (playable.size < req.count) {
            QuizCache.remove(cacheKey)
            return false
        }

        questions = playable
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = true
        localTopicMiss = null
        transitionDeckLaunch(
            DeckLaunchEvent.Succeed(
                attemptId = attemptId,
                source = DeckLaunchSource.Cache,
                cause = cause,
            ),
        )
        restartQuizClock()
        startQuizGameplaySession()
        when {
            offlineFallback -> Toast.makeText(
                context,
                "Using a saved AI quiz while offline.",
                Toast.LENGTH_SHORT,
            ).show()
            req.isFallback -> Toast.makeText(
                context,
                "${req.fallbackFromModel ?: "The selected model"} failed; using ${req.model} for this quiz.",
                Toast.LENGTH_LONG,
            ).show()
        }
        if (navigationStack.last() in setOf(Screen.Loading, Screen.Results)) {
            replace(Screen.Quiz)
        } else {
            navigate(Screen.Quiz)
        }
        return true
    }

    fun launchGeneration(
        req: GenerationRequest,
        attemptId: Int,
        cause: DeckLaunchCause,
    ) {
        if (cause == DeckLaunchCause.Initial) {
            transitionDeckLaunch(
                DeckLaunchEvent.CheckCache(
                    attemptId = attemptId,
                    provider = req.provider,
                    model = req.model,
                    cause = cause,
                ),
            )
        }
        val cacheKey = generationCacheKey(req)
        if (
            launchCachedDeck(
                req = req,
                attemptId = attemptId,
                cause = cause,
                offlineFallback = false,
            )
        ) return
        if (cause == DeckLaunchCause.Initial) {
            transitionDeckLaunch(
                DeckLaunchEvent.Generate(
                    attemptId = attemptId,
                    provider = req.provider,
                    model = req.model,
                ),
            )
        }
        // Only (re)start the dwell clock when the spinner is actually appearing.
        // The auto-fallback re-enters here mid-flight; restarting it there would
        // stack a second delay onto one user-visible loading period.
        if (cause != DeckLaunchCause.Fallback) {
            loadingShownAt = SystemClock.elapsedRealtime()
        }
        if (navigationStack.last() != Screen.Loading) {
            if (navigationStack.last() == Screen.Results) replace(Screen.Loading)
            else navigate(Screen.Loading)
        }
        // Supersede any previous attempt (a retry tapped while one was still
        // running) so only the newest request can settle the state.
        // Claim this attempt. ApiClient wraps its work in runCatching, which
        // swallows CancellationException, so even a cancelled attempt returns a
        // (failed) Result — without this gate it would paint an error over the
        // newer attempt's loading card.
        val token = ++generationToken
        generationJob = scope.launch {
            ApiClient.generateQuiz(
                req.provider, req.key, req.model, req.topic, req.difficulty, req.count,
                // Avoid list = persistent history (recent past launches) +
                // this session's questions, deduped, capped for prompt size.
                avoidQuestions = (
                    questionHistory.recentForPrompt(20) + SessionMemory.questionAvoidList()
                ).distinctBy(QuestionIdentity::legacyTextKey).takeLast(40),
                finaleDifficulty = req.finaleDifficulty,
                categoryClimb = req.categoryClimb,
            )
                .onSuccess { qs ->
                    if (token != generationToken) return@onSuccess
                    if (qs.isEmpty()) {
                        runLocal(
                            topic = req.topic,
                            difficulty = req.difficulty,
                            count = req.count,
                            attemptId = attemptId,
                            cause = DeckLaunchCause.Fallback,
                        )
                        return@onSuccess
                    }
                    QuizCache.put(cacheKey, qs)
                    // Belt and braces: even with the prompt avoid list, put any
                    // question the player already answered this session last.
                    val (seen, fresh) = qs.partition { SessionMemory.isQuestionSeen(it) }
                    val prioritized = if (req.categoryClimb && fresh.size >= req.count) fresh else fresh + seen
                    val shuffled = prioritized.take(qs.size).map { it.withShuffledOptions() }
                    val selected = if (req.categoryClimb) {
                        CategoryClimb.arrangeDeck(shuffled, req.count)
                    } else if (req.reverseQuiz) {
                        ReverseQuiz.selectSourceDeck(shuffled, req.count)
                    } else {
                        BossQuestion.arrangeGeneratedDeck(
                            candidates = shuffled,
                            enabled = req.finaleDifficulty != null,
                            difficulty = req.difficulty,
                            adaptiveTarget = adaptiveQuizState.tier,
                            preferredFinalIdentity = qs.lastOrNull()?.identity,
                        )
                    }
                    val ordered = if (
                        !req.categoryClimb && AdaptiveDifficulty.isAdaptive(req.difficulty)
                    ) {
                        AdaptiveDifficulty.prioritizeNextQuestion(
                            questions = selected,
                            answeredQuestionIndex = -1,
                            target = adaptiveQuizState.tier,
                            lockFinalQuestion = req.finaleDifficulty != null,
                        )
                    } else {
                        selected
                    }
                    val playable = if (req.reverseQuiz && ordered.size < req.count) {
                        emptyList()
                    } else if (req.reverseQuiz) {
                        ReverseQuiz.transformDeck(ordered)
                    } else {
                        ordered
                    }
                    if (playable.isEmpty()) {
                        runLocal(
                            topic = req.topic,
                            difficulty = req.difficulty,
                            count = req.count,
                            attemptId = attemptId,
                            cause = DeckLaunchCause.Fallback,
                        )
                        return@onSuccess
                    }
                    questions = playable
                    userAnswers = emptyList()
                    currentQuestionIndex = 0
                    score = 0
                    aiGenerated = true
                    transitionDeckLaunch(
                        DeckLaunchEvent.Succeed(
                            attemptId = attemptId,
                            source = DeckLaunchSource.Generated,
                            cause = cause,
                        ),
                    )
                    restartQuizClock()
                    startQuizGameplaySession()
                    if (req.isFallback) {
                        Toast.makeText(
                            context,
                            "${req.fallbackFromModel ?: "The selected model"} failed; using ${req.model} for this quiz.",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                    replace(Screen.Quiz)
                }
                .onFailure { e ->
                    if (token != generationToken) return@onFailure
                    val failureMessage = e.message ?: "Something went wrong."
                    // One alternate MODEL on the same provider is useful only
                    // when the selected model is missing or returned an
                    // unusable payload. Auth, billing/quota, rate-limit,
                    // network, request and provider failures are surfaced
                    // immediately: changing models cannot safely fix them and
                    // would create an unexpected extra request.
                    val altModel = ModelFallbackPolicy.selectAlternate(
                        currentModel = req.model,
                        availableModels = apiKeyStore.getModels(req.provider).map { it.id },
                        failure = e,
                        alternateAlreadyAttempted = req.isFallback,
                    )
                    if (altModel != null) {
                        val retry = req.copy(
                            model = altModel,
                            isFallback = true,
                            fallbackFromModel = req.model,
                            fallbackCause = failureMessage,
                        )
                        generationRequest = retry
                        transitionDeckLaunch(
                            DeckLaunchEvent.Fallback(
                                attemptId = attemptId,
                                provider = req.provider,
                                failedModel = req.model,
                                alternateModel = altModel,
                            ),
                        )
                        launchGeneration(
                            req = retry,
                            attemptId = attemptId,
                            cause = DeckLaunchCause.Fallback,
                        )
                        return@onFailure
                    }
                    val msg = if (req.isFallback) {
                        "${req.fallbackFromModel ?: "The selected model"} failed: " +
                            "${req.fallbackCause ?: "unknown error"}\n" +
                            "Alternate ${req.model} also failed: $failureMessage"
                    } else {
                        failureMessage
                    }
                    awaitMinimumLoading()
                    // Re-check: the user may have cancelled during the dwell.
                    if (token != generationToken) return@onFailure
                    transitionDeckLaunch(
                        DeckLaunchEvent.Fail(
                            attemptId = attemptId,
                            message = msg,
                            isModelError = msg.contains("model", ignoreCase = true),
                            canUseLocal = true,
                        ),
                    )
                }
        }
    }

    fun prepareFriendlyRival(topic: String, difficulty: String, count: Int) {
        val setup = RivalGhostPolicy.normalize(
            RivalGhostSetup(topic = topic, difficulty = difficulty, questionCount = count),
        )
        activeRivalSetup = setup
        activeRivalGhost = rivalGhosts.firstOrNull { RivalGhostPolicy.matches(it, setup) }
        lastRivalGhostResult = null
    }

    fun clearFriendlyRival() {
        activeRivalSetup = null
        activeRivalGhost = null
        lastRivalGhostResult = null
    }

    fun clearChallengePack() {
        activeChallengePackId = null
        lastChallengePackResult = null
    }

    fun applyCollectionFromLibrary(collection: QuizCollection) {
        val savedMode = NazoMode.entries.firstOrNull { it.name == collection.mode } ?: return
        val savedDifficulty = Difficulty.entries.firstOrNull {
            it.label.equals(collection.difficulty, ignoreCase = true)
        } ?: return
        val supportedDifficulty = homeDifficultyForMode(savedMode, savedDifficulty)
        homeMode = savedMode.name
        themePrefs.lastMode = savedMode.name
        homeTopic = collection.topic
        homeDifficultyName = supportedDifficulty.name
        when (homeCountControls(savedMode)) {
            HomeCountControls.Questions -> homeQuestionCount = collection.amount
            HomeCountControls.Rounds -> guessRounds = collection.amount
            HomeCountControls.None -> Unit
        }
        goHome()
        Toast.makeText(context, "${quizCollectionHeadline(collection)} setup ready", Toast.LENGTH_SHORT).show()
    }

    fun startChallengePack(pack: ChallengePack) {
        val attemptId = beginDeckLaunch()
        transitionDeckLaunch(
            DeckLaunchEvent.PrepareLocal(
                attemptId = attemptId,
                cause = DeckLaunchCause.Initial,
            ),
        )
        themePrefs.lastMode = NazoMode.QUIZ.name
        clearFriendlyRival()
        activeChallengePackId = pack.id
        lastChallengePackResult = null
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "normal"
        adaptiveQuizState = AdaptiveQuizState()
        bossEnabled = false
        quizDifficulty = pack.difficulty
        questions = pack.questions
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        generationRequest = null
        transitionDeckLaunch(
            DeckLaunchEvent.Succeed(
                attemptId = attemptId,
                source = DeckLaunchSource.Local,
                cause = DeckLaunchCause.Initial,
            ),
        )
        restartQuizClock()
        startQuizGameplaySession()
        if (navigationStack.last() in setOf(Screen.Loading, Screen.Results)) {
            replace(Screen.Quiz)
        } else {
            navigate(Screen.Quiz)
        }
    }

    fun generationCredentials(): GenerationCredentials? {
        val provider = apiKeyStore.getGenerationProvider() ?: return null
        val key = apiKeyStore.getKey(provider)?.takeIf { it.isNotBlank() } ?: return null
        val model = apiKeyStore.getModel(provider)?.takeIf { it.isNotBlank() } ?: return null
        return GenerationCredentials(provider, key, model)
    }

    /** Routes every question-backed mode through its declared capability contract. */
    fun launchModeDeck(
        mode: NazoMode,
        topic: String,
        difficulty: String,
        count: Int,
        onProviderRequired: () -> Unit = {
            pendingQuizRequest = Triple(topic, difficulty, count)
            showAiMissingDialog = true
        },
        request: (GenerationCredentials) -> GenerationRequest,
    ) {
        val attemptId = beginDeckLaunch()
        val credentials = generationCredentials()
        when (
            mode.resolveLaunchRoute(
                offlineMode = isOfflineMode,
                networkAvailable = !networkOffline,
                providerReady = credentials != null,
            )
        ) {
            ModeLaunchRoute.Local -> {
                // An exact persisted AI deck is more useful than discarding a
                // custom topic when generation is unavailable. Stale cache use
                // is offline-only; a miss falls through to the built-in bank.
                val cachedRequest = credentials?.let(request)
                if ((isOfflineMode || networkOffline) && cachedRequest != null) {
                    generationRequest = cachedRequest
                    transitionDeckLaunch(
                        DeckLaunchEvent.CheckCache(
                            attemptId = attemptId,
                            provider = cachedRequest.provider,
                            model = cachedRequest.model,
                            cause = DeckLaunchCause.Initial,
                        ),
                    )
                    if (
                        launchCachedDeck(
                            req = cachedRequest,
                            attemptId = attemptId,
                            cause = DeckLaunchCause.Initial,
                            offlineFallback = true,
                        )
                    ) return
                }
                generationRequest = null
                if (!isOfflineMode && networkOffline) {
                    offlineDialogMode = StartupMode.OFFLINE
                }
                runLocal(
                    topic = topic,
                    difficulty = difficulty,
                    count = count,
                    attemptId = attemptId,
                )
            }
            ModeLaunchRoute.Ai -> {
                val ready = checkNotNull(credentials)
                val generation = request(ready)
                generationRequest = generation
                launchGeneration(
                    req = generation,
                    attemptId = attemptId,
                    cause = DeckLaunchCause.Initial,
                )
            }
            ModeLaunchRoute.NeedsProvider -> {
                transitionDeckLaunch(
                    DeckLaunchEvent.Fail(
                        attemptId = attemptId,
                        message = "Set up an AI provider before starting this mode.",
                        canUseLocal = true,
                    ),
                )
                onProviderRequired()
            }
            ModeLaunchRoute.NeedsConnection -> {
                transitionDeckLaunch(
                    DeckLaunchEvent.Fail(
                        attemptId = attemptId,
                        message = "This mode needs an internet connection.",
                        canUseLocal = false,
                    ),
                )
                // Question-backed modes currently all declare a local source;
                // keep this defensive branch non-crashing if a future mode does not.
                offlineDialogMode = StartupMode.OFFLINE
            }
        }
    }

    fun startQuiz(topic: String, difficulty: String, count: Int) {
        themePrefs.lastMode = NazoMode.QUIZ.name
        clearChallengePack()
        prepareFriendlyRival(topic, difficulty, count)
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "normal"
        adaptiveQuizState = if (AdaptiveDifficulty.isAdaptive(difficulty)) {
            val masteryTopic = topic.trim().ifBlank { "Mixed topics" }
            val topicMastery = quizStats.topicMastery().firstOrNull { mastery ->
                mastery.topic.equals(masteryTopic, ignoreCase = true)
            }
            AdaptiveDifficulty.startingState(topicMastery)
        } else {
            AdaptiveQuizState()
        }
        bossEnabled = true
        // Set BEFORE the offline early-return: this branch used to skip both
        // assignments, so offline quizzes inherited the PREVIOUS game's
        // difficulty (wrong timer/hints/stats/records) and a stale start time.
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(NazoMode.QUIZ, topic, difficulty, count) { ready ->
            GenerationRequest(
                topic = topic,
                difficulty = difficulty,
                count = count,
                provider = ready.provider,
                key = ready.key,
                model = ready.model,
                finaleDifficulty = BossQuestion.targetTier(
                    difficulty,
                    adaptiveQuizState.tier,
                ).label,
            )
        }
    }

    fun startCategoryClimb(topic: String, count: Int) {
        themePrefs.lastMode = NazoMode.CATEGORY_CLIMB.name
        clearChallengePack()
        clearFriendlyRival()
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = CategoryClimb.MODE
        adaptiveQuizState = AdaptiveQuizState()
        bossEnabled = false
        quizDifficulty = CategoryClimb.LABEL
        restartQuizClock()
        val generationDifficulty = "Adaptive"
        launchModeDeck(
            mode = NazoMode.CATEGORY_CLIMB,
            topic = topic,
            difficulty = generationDifficulty,
            count = count,
            onProviderRequired = {
                pendingQuizRequest = Triple(topic, generationDifficulty, count)
                showAiMissingDialog = true
            },
        ) { ready ->
            GenerationRequest(
                topic = topic,
                difficulty = generationDifficulty,
                count = count,
                provider = ready.provider,
                key = ready.key,
                model = ready.model,
                categoryClimb = true,
            )
        }
    }

    fun startReverseQuiz(topic: String, difficulty: String, count: Int) {
        themePrefs.lastMode = NazoMode.REVERSE_QUIZ.name
        clearChallengePack()
        clearFriendlyRival()
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = ReverseQuiz.MODE
        adaptiveQuizState = AdaptiveQuizState()
        bossEnabled = false
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(NazoMode.REVERSE_QUIZ, topic, difficulty, count) { ready ->
            GenerationRequest(
                topic = topic,
                difficulty = difficulty,
                count = count,
                provider = ready.provider,
                key = ready.key,
                model = ready.model,
                reverseQuiz = true,
            )
        }
    }

    fun startConfidence(topic: String, difficulty: String, count: Int) {
        themePrefs.lastMode = NazoMode.CONFIDENCE.name
        clearChallengePack()
        clearFriendlyRival()
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = ConfidenceMode.MODE
        adaptiveQuizState = AdaptiveQuizState()
        bossEnabled = false
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(NazoMode.CONFIDENCE, topic, difficulty, count) { ready ->
            GenerationRequest(
                topic = topic,
                difficulty = difficulty,
                count = count,
                provider = ready.provider,
                key = ready.key,
                model = ready.model,
            )
        }
    }

    /**
     * Daily Challenge (Phase 5): a fixed, date-seeded 5-question set from the
     * local bank — bypasses AI generation entirely, so it works offline and
     * with no provider. Runs through the normal quiz flow (timer, stats,
     * streak, records under the "Daily" difficulty); completion is detected
     * in [answer] and banks the bonus XP.
     */
    fun startDailyChallenge() {
        val attemptId = beginImmediateLocalDeck()
        clearChallengePack()
        clearFriendlyRival()
        val dailyEpochDay = DailyChallenge.todayEpochDay()
        questions = DailyChallenge.questionsFor(dailyEpochDay)
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        completeImmediateLocalDeck(attemptId)
        quizDifficulty = "Daily"
        isDailyQuiz = true
        quizDailyEpochDay = dailyEpochDay
        quizDailyChallengeCode = DailyChallenge.challengeCodeFor(dailyEpochDay)
        quizMode = "normal"
        bossEnabled = false
        restartQuizClock()
        startQuizGameplaySession()
        navigate(Screen.Quiz)
    }

    /**
     * Practice deck: replays up to 10 questions the player previously got
     * wrong (MissedQuestionsStore). Fully offline, no provider needed. Runs
     * through the normal quiz flow; stats land under the "Practice"
     * difficulty and correctly answered questions graduate out of the deck.
     */
    fun startPractice() {
        val set = missedStore.practiceSet(10)
        if (set.isEmpty()) return
        val attemptId = beginImmediateLocalDeck()
        clearChallengePack()
        clearFriendlyRival()
        questions = set
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        completeImmediateLocalDeck(attemptId)
        quizDifficulty = "Practice"
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "normal"
        bossEnabled = false
        restartQuizClock()
        startQuizGameplaySession()
        navigate(Screen.Quiz)
    }

    /** Immediately retries only the wrong answers from the result on screen. */
    fun startMistakeRematch() {
        val set = instantMistakeRematchQuestions(questions, userAnswers)
        if (set.isEmpty()) return
        val attemptId = beginImmediateLocalDeck()
        clearChallengePack()
        clearFriendlyRival()
        questions = set.map(Question::withShuffledOptions)
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        completeImmediateLocalDeck(attemptId)
        quizDifficulty = "Practice"
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "normal"
        bossEnabled = false
        restartQuizClock()
        startQuizGameplaySession()
        // Replace the completed result instead of stacking Quiz above it. The
        // rematch's own completion can then replace Quiz and Back still goes Home.
        replace(Screen.Quiz)
    }

    // ---- Survival / Sudden Death / Blitz / Versus (reuse quiz play + grading) ----

    fun endlessQuestionModeActive(): Boolean =
        quizMode == "survival" || quizMode == SuddenDeath.MODE

    /** Appends a fresh batch of local-bank questions, skipping anything already loaded or seen. */
    fun appendLocalSurvivalBatch() {
        val loaded = questions.map { it.identity }.toSet()
        val pool = LocalQuestionBank.getQuestions(40, homeTopic, quizDifficulty)
            .filter { it.identity !in loaded }
        val (seen, fresh) = pool.partition {
            SessionMemory.isQuestionSeen(it) || questionHistory.isSeen(it)
        }
        questions = questions + (fresh + seen).take(5)
    }

    /**
     * Endless-mode top-up: keeps Survival and Sudden Death a batch ahead. Online with
     * a provider it fetches 5 more AI questions in the background; otherwise
     * (or on failure) the local bank fills in — a run never starves.
     */
    fun survivalTopUp() {
        if (survivalFetching) return
        val req = generationRequest
        if (!isOfflineMode && req != null && aiGenerated) {
            survivalFetching = true
            scope.launch {
                ApiClient.generateQuiz(
                    req.provider, req.key, req.model, req.topic, req.difficulty, 5,
                    avoidQuestions = (
                        questionHistory.recentForPrompt(20) + SessionMemory.questionAvoidList()
                    ).distinctBy(QuestionIdentity::legacyTextKey).takeLast(40),
                )
                    .onSuccess { qs ->
                        if (endlessQuestionModeActive()) {
                            val loaded = questions.map { it.identity }.toSet()
                            val fresh = qs.filter {
                                it.identity !in loaded && !SessionMemory.isQuestionSeen(it)
                            }
                            if (fresh.isNotEmpty()) {
                                questions = questions + fresh.map { it.withShuffledOptions() }
                            } else {
                                appendLocalSurvivalBatch()
                            }
                        }
                        survivalFetching = false
                    }
                    .onFailure {
                        if (endlessQuestionModeActive()) appendLocalSurvivalBatch()
                        survivalFetching = false
                    }
            }
        } else {
            appendLocalSurvivalBatch()
        }
    }

    /** Ends a survival run: fold answered questions into stats, check the longest-run record. */
    fun finishSurvival() {
        if (quizMode != "survival") return // double-fire guard
        quizMode = "survival-done" // also blocks any in-flight top-up from appending
        val answered = questions.take(userAnswers.size)
        val finishedAnswers = userAnswers
        val finishedDifficulty = quizDifficulty
        val beforeStats = statsStore.get()
        val afterStats = beforeStats.record(finishedDifficulty, answered, finishedAnswers)
        freezeQuizClock()
        val event = QuizCompletionEvent(
            sessionId = quizSessionId,
            createdAtEpochMillis = System.currentTimeMillis(),
            mode = "survival",
            difficulty = finishedDifficulty,
            questions = answered,
            userAnswers = finishedAnswers,
            elapsedMillis = quizElapsedMillis(
                quizStartedAt,
                quizFinishedAt,
                quizElapsedBaseMs,
            ),
            previousBestStreak = beforeStats.bestStreakDays,
            resultingBestStreak = afterStats.bestStreakDays,
        )
        check(sessionEventLedger.append(event) || sessionEventLedger.hasCompletion(quizSessionId))
        activeSessionStore.clear()
        val applied = applyGameplayCompletion(event)
        // The quiz screen may still render one exit-transition frame — keep the
        // index inside the truncated list.
        currentQuestionIndex = (userAnswers.size - 1).coerceAtLeast(0)
        questions = answered.ifEmpty { questions.take(1) } // Results/Review only see what was actually played
        quizPrevBest = applied.previousBest
        quizNewRecord = applied.newRecord
        lastDailyBonus = 0
        lastBossBonus = 0
        lastSuddenDeathBonus = 0
        captureProgressionReward(
            applied.beforeStats,
            applied.afterStats,
            applied.beforeBonusXp,
            applied.beforeAchievements,
        )
        quizCompleteEntranceGate.armForCompletedQuiz()
        replace(Screen.Results)
    }

    fun startSurvival(topic: String, difficulty: String) {
        clearChallengePack()
        clearFriendlyRival()
        themePrefs.lastMode = NazoMode.SURVIVAL.name
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "survival"
        bossEnabled = false
        survivalWrongs = 0
        survivalFetching = false
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(NazoMode.SURVIVAL, topic, difficulty, 5) { ready ->
            GenerationRequest(
                topic,
                difficulty,
                5,
                ready.provider,
                ready.key,
                ready.model,
            )
        }
    }

    /** Ends on the first miss and banks one extra 10 XP for every correct answer. */
    fun finishSuddenDeath() {
        if (quizMode != SuddenDeath.MODE) return
        quizMode = SuddenDeath.DONE_MODE
        val answered = questions.take(userAnswers.size)
        val finishedAnswers = userAnswers
        val finishedDifficulty = quizDifficulty
        val bonusXp = SuddenDeath.bonusXp(score)
        val beforeStats = statsStore.get()
        val afterStats = beforeStats.record(
            difficulty = finishedDifficulty,
            questions = answered,
            userAnswers = finishedAnswers,
            bonusXpEarned = bonusXp,
        )
        freezeQuizClock()
        val event = QuizCompletionEvent(
            sessionId = quizSessionId,
            createdAtEpochMillis = System.currentTimeMillis(),
            mode = SuddenDeath.MODE,
            difficulty = finishedDifficulty,
            questions = answered,
            userAnswers = finishedAnswers,
            bonusXpEarned = bonusXp,
            elapsedMillis = quizElapsedMillis(
                quizStartedAt,
                quizFinishedAt,
                quizElapsedBaseMs,
            ),
            previousBestStreak = beforeStats.bestStreakDays,
            resultingBestStreak = afterStats.bestStreakDays,
        )
        check(sessionEventLedger.append(event) || sessionEventLedger.hasCompletion(quizSessionId))
        activeSessionStore.clear()
        val applied = applyGameplayCompletion(event)
        currentQuestionIndex = (userAnswers.size - 1).coerceAtLeast(0)
        questions = answered.ifEmpty { questions.take(1) }
        quizPrevBest = applied.previousBest
        quizNewRecord = applied.newRecord
        lastDailyBonus = 0
        lastBossBonus = 0
        lastSuddenDeathBonus = bonusXp
        captureProgressionReward(
            applied.beforeStats,
            applied.afterStats,
            applied.beforeBonusXp,
            applied.beforeAchievements,
        )
        quizCompleteEntranceGate.armForCompletedQuiz()
        replace(Screen.Results)
    }

    fun startSuddenDeath(topic: String, difficulty: String) {
        clearChallengePack()
        clearFriendlyRival()
        themePrefs.lastMode = NazoMode.SUDDEN_DEATH.name
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = SuddenDeath.MODE
        bossEnabled = false
        survivalWrongs = 0
        survivalFetching = false
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(
            NazoMode.SUDDEN_DEATH,
            topic,
            difficulty,
            SuddenDeath.INITIAL_BATCH_SIZE,
        ) { ready ->
            GenerationRequest(
                topic,
                difficulty,
                SuddenDeath.INITIAL_BATCH_SIZE,
                ready.provider,
                ready.key,
                ready.model,
            )
        }
    }

    /** Ends a blitz run (time-up or pool exhausted): stats + most-in-60s record. */
    fun finishBlitz() {
        if (quizMode != "blitz") return // double-fire guard (time-up races an answer)
        if (blitzTimer.phase != GameplayTimerPhase.EXPIRED) {
            blitzTimer = blitzTimer.freeze(SystemClock.elapsedRealtime())
        }
        quizMode = "blitz-done"
        val answered = questions.take(userAnswers.size)
        val finishedAnswers = userAnswers
        val beforeStats = statsStore.get()
        val afterStats = beforeStats.record("Blitz", answered, finishedAnswers)
        freezeQuizClock()
        val event = QuizCompletionEvent(
            sessionId = quizSessionId,
            createdAtEpochMillis = System.currentTimeMillis(),
            mode = "blitz",
            difficulty = "Blitz",
            questions = answered,
            userAnswers = finishedAnswers,
            elapsedMillis = quizElapsedMillis(
                quizStartedAt,
                quizFinishedAt,
                quizElapsedBaseMs,
            ),
            previousBestStreak = beforeStats.bestStreakDays,
            resultingBestStreak = afterStats.bestStreakDays,
        )
        check(sessionEventLedger.append(event) || sessionEventLedger.hasCompletion(quizSessionId))
        activeSessionStore.clear()
        val applied = applyGameplayCompletion(event)
        // Time-up can land mid-question: clamp the index and never leave the
        // list empty, since the quiz screen may render one more exit frame.
        currentQuestionIndex = (userAnswers.size - 1).coerceAtLeast(0)
        questions = answered.ifEmpty { questions.take(1) }
        quizPrevBest = applied.previousBest
        quizNewRecord = applied.newRecord
        lastDailyBonus = 0
        lastBossBonus = 0
        lastSuddenDeathBonus = 0
        captureProgressionReward(
            applied.beforeStats,
            applied.afterStats,
            applied.beforeBonusXp,
            applied.beforeAchievements,
        )
        quizCompleteEntranceGate.armForCompletedQuiz()
        replace(Screen.Results)
    }

    fun startBlitz(topic: String, difficulty: String) {
        val attemptId = beginImmediateLocalDeck()
        clearChallengePack()
        clearFriendlyRival()
        themePrefs.lastMode = NazoMode.BLITZ.name
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "blitz"
        bossEnabled = false
        quizDifficulty = "Blitz"
        restartQuizClock()
        // Blitz is instant + offline by design: a big local-bank pool, unseen
        // questions first. The chosen difficulty picks the pool.
        val pool = LocalQuestionBank.getQuestions(80, topic, difficulty)
        if (pool.isEmpty()) {
            transitionDeckLaunch(
                DeckLaunchEvent.Fail(
                    attemptId = attemptId,
                    message = "No local questions are available for this topic.",
                    canUseLocal = false,
                ),
            )
            localTopicMiss = LocalTopicMissRequest(topic, difficulty, count = 60, mode = "blitz")
            return
        }
        localTopicMiss = null
        val (seen, fresh) = pool.partition {
            SessionMemory.isQuestionSeen(it) || questionHistory.isSeen(it)
        }
        questions = (fresh + seen).take(60)
        userAnswers = emptyList()
        currentQuestionIndex = 0
        score = 0
        aiGenerated = false
        completeImmediateLocalDeck(attemptId)
        // Blitz stays a fixed competitive 60-second mode; Timer assist applies
        // to per-question clocks and Guessing rounds instead.
        blitzTimer = GameplayTimerState.running(
            durationMs = 60_000L,
            nowElapsedMs = SystemClock.elapsedRealtime(),
        )
        startQuizGameplaySession()
        if (navigationStack.last() == Screen.Results) replace(Screen.Quiz)
        else navigate(Screen.Quiz)
    }

    fun startVersus(topic: String, difficulty: String, count: Int) {
        clearChallengePack()
        clearFriendlyRival()
        themePrefs.lastMode = NazoMode.VERSUS.name
        isDailyQuiz = false
        quizDailyEpochDay = null
        quizDailyChallengeCode = null
        quizMode = "versus"
        bossEnabled = false
        versusStage = 1
        versusP1Score = 0
        versusP1Answers = emptyList()
        quizDifficulty = difficulty
        restartQuizClock()
        launchModeDeck(NazoMode.VERSUS, topic, difficulty, count) { ready ->
            GenerationRequest(
                topic,
                difficulty,
                count,
                ready.provider,
                ready.key,
                ready.model,
            )
        }
    }

    // Launcher-shortcut deep link ("Daily" on app-icon long-press): jump straight
    // into today's challenge once on launch — but never over the first-run
    // onboarding, and not when today's daily is already cleared (Home then shows
    // the completed card as usual).
    LaunchedEffect(Unit) {
        if (restoredSession == null && launchDailyChallenge &&
            !showOnboarding && !dailyStore.isCompletedToday()
        ) {
            startDailyChallenge()
        }
    }

    fun answer(ticket: QuizProgressionTicket, isCorrect: Boolean, selected: String?) {
        // A finished run's screen can still fire one queued answer during the
        // exit transition (blitz auto-advance, double-tap) — ignore it.
        if (
            quizMode == "blitz-done" ||
            quizMode == "survival-done" ||
            quizMode == SuddenDeath.DONE_MODE
        ) return
        val currentStage = if (quizMode == "versus") versusStage else 0
        if (!quizProgressionGate.tryConsume(ticket, currentStage, currentQuestionIndex)) return
        // Anti-repeat: the moment a question is answered (right OR wrong)
        // it's remembered — for this launch (SessionMemory) AND across
        // launches (QuestionHistoryStore). Quitting mid-quiz still counts
        // the ones already faced. Applies to quiz, daily and offline.
        questions.getOrNull(currentQuestionIndex)?.let { q ->
            val rememberedQuestion = if (quizMode == ReverseQuiz.MODE) {
                ReverseQuiz.sourcePrompt(q)?.let { sourcePrompt ->
                    q.copy(text = sourcePrompt).withStableIdentity(
                        QuestionIdentity.create(q.anime, sourcePrompt)
                    )
                } ?: q
            } else {
                q
            }
            SessionMemory.recordQuestion(rememberedQuestion)
            questionHistory.record(rememberedQuestion)
            // Practice deck: a miss joins the deck; a correct answer anywhere
            // graduates it out. Versus is excluded — guest answers must not
            // pollute the owner's deck.
            if (quizMode != "versus") {
                if (isCorrect) missedStore.recordCorrect(q) else missedStore.recordMiss(q)
            }
        }
        userAnswers = userAnswers + selected
        if (quizMode == ConfidenceMode.MODE) {
            confidenceResponses = confidenceResponses +
                (pendingConfidenceResponse ?: ConfidenceResponse(rating = null))
        }
        if (isCorrect) score++

        // ---- SUDDEN DEATH: one miss ends the streak ----
        if (quizMode == SuddenDeath.MODE) {
            if (SuddenDeath.runEnds(isCorrect)) {
                finishSuddenDeath()
                return
            }
            if (currentQuestionIndex >= questions.size - 3) survivalTopUp()
            if (currentQuestionIndex < questions.lastIndex) {
                currentQuestionIndex++
                restartQuestionClock()
            } else {
                appendLocalSurvivalBatch()
                if (currentQuestionIndex < questions.lastIndex) {
                    currentQuestionIndex++
                    restartQuestionClock()
                } else {
                    finishSuddenDeath()
                }
            }
            return
        }

        // ---- SURVIVAL: 3 lives, endless horizon ----
        if (quizMode == "survival") {
            // The wrong was already counted at grading time (onLifeLost) —
            // this tap only advances or ends the run.
            if (survivalWrongs >= 3) {
                finishSurvival()
                return
            }
            // Keep at least a batch ahead; background AI fetch or local fill.
            if (currentQuestionIndex >= questions.size - 3) survivalTopUp()
            if (currentQuestionIndex < questions.lastIndex) {
                currentQuestionIndex++
                restartQuestionClock()
            } else {
                // Horizon caught up with us — try an instant local fill.
                appendLocalSurvivalBatch()
                if (currentQuestionIndex < questions.lastIndex) {
                    currentQuestionIndex++
                    restartQuestionClock()
                } else {
                    finishSurvival() // pool truly exhausted
                }
            }
            return
        }

        // ---- BLITZ: only the clock (or an empty pool) ends the run ----
        if (quizMode == "blitz") {
            if (currentQuestionIndex < questions.lastIndex) {
                currentQuestionIndex++
                restartQuestionClock()
            } else {
                finishBlitz()
            }
            return
        }

        // ---- VERSUS: stage 1 → handoff; stage 2 → head-to-head results ----
        if (quizMode == "versus") {
            if (currentQuestionIndex < questions.lastIndex) {
                currentQuestionIndex++
                restartQuestionClock()
            } else if (versusStage == 1) {
                versusP1Score = score
                versusP1Answers = userAnswers
                // Same questions for Player 2, options re-shuffled; P1's
                // score is kept secret until the results screen.
                questions = questions.map { it.withShuffledOptions() }
                userAnswers = emptyList()
                currentQuestionIndex = 0
                score = 0
                versusStage = 2
                pendingQuizAnswer = null
                pendingQuizTimeUp = false
                questionTimer = GameplayTimerState.notStarted()
                replace(Screen.VersusHandoff)
            } else {
                // Party mode: intentionally NO stats/records writes.
                activeSessionStore.clear()
                replace(Screen.VersusResults)
            }
            return
        }

        if (currentQuestionIndex < questions.lastIndex) {
            if (AdaptiveDifficulty.isAdaptive(quizDifficulty)) {
                questions = AdaptiveDifficulty.prioritizeNextQuestion(
                    questions = questions,
                    answeredQuestionIndex = currentQuestionIndex,
                    target = adaptiveQuizState.tier,
                    lockFinalQuestion = bossEnabled,
                )
            }
            currentQuestionIndex++
            restartQuestionClock()
        } else {
            // Mark this AI question-set as "already answered this session" so a later
            // regeneration with the same params bypasses the cache and fetches fresh ones.
            if (aiGenerated) {
                generationRequest?.let {
                    answeredKeys = answeredKeys + QuizCache.key(
                        it.provider,
                        it.model,
                        it.topic,
                        it.difficulty,
                        it.count,
                        it.finaleDifficulty,
                        it.categoryClimb,
                        it.reverseQuiz,
                    )
                }
            }
            // Quiz finished — fold the result into the persisted stats.
            val finishedQuestions = questions
            val finishedAnswers = userAnswers
            val finishedConfidenceResponses = confidenceResponses
            val finishedDifficulty = quizDifficulty
            val beforeStats = statsStore.get()
            val bossBonus = BossQuestion.bonusXp(bossEnabled, isCorrect)
            val afterStats = beforeStats.record(
                difficulty = finishedDifficulty,
                questions = finishedQuestions,
                userAnswers = finishedAnswers,
                bonusXpEarned = bossBonus,
                confidenceResponses = finishedConfidenceResponses,
            )
            freezeQuizClock()
            val elapsedMillis = quizElapsedMillis(
                quizStartedAt,
                quizFinishedAt,
                quizElapsedBaseMs,
            )
            val event = QuizCompletionEvent(
                sessionId = quizSessionId,
                createdAtEpochMillis = System.currentTimeMillis(),
                mode = quizMode,
                difficulty = finishedDifficulty,
                questions = finishedQuestions,
                userAnswers = finishedAnswers,
                bonusXpEarned = bossBonus,
                confidenceResponses = finishedConfidenceResponses,
                dailyEpochDay = quizDailyEpochDay,
                dailyChallengeCode = quizDailyChallengeCode,
                elapsedMillis = elapsedMillis,
                challengePackId = activeChallengePackId,
                rivalSetup = activeRivalSetup?.copy(questionCount = finishedQuestions.size),
                previousBestStreak = beforeStats.bestStreakDays,
                resultingBestStreak = afterStats.bestStreakDays,
            )
            check(sessionEventLedger.append(event) || sessionEventLedger.hasCompletion(quizSessionId))
            activeSessionStore.clear()
            val applied = applyGameplayCompletion(event)

            // Curated packs own a separate durable best/completion track. They
            // still contribute to normal quiz statistics, but do not overwrite
            // the broad difficulty personal-best table.
            lastChallengePackResult = applied.challengeResult
            if (lastChallengePackResult != null) {
                challengePackProgress = challengePackStore.get()
            }
            quizPrevBest = applied.previousBest
            quizNewRecord = applied.newRecord
            lastDailyBonus = applied.dailyBonus
            lastBossBonus = bossBonus
            lastSuddenDeathBonus = 0
            lastConfidenceSummary = if (quizMode == ConfidenceMode.MODE) {
                ConfidenceRunSummary.from(
                    questions = finishedQuestions,
                    userAnswers = finishedAnswers,
                    responses = finishedConfidenceResponses,
                )
            } else {
                null
            }
            lastRivalGhostResult = applied.rivalResult
            if (lastRivalGhostResult != null) {
                rivalGhosts = rivalGhostStore.get()
            }
            captureProgressionReward(
                applied.beforeStats,
                applied.afterStats,
                applied.beforeBonusXp,
                applied.beforeAchievements,
            )
            // REPLACE the quiz screen (don't push on top of it): the finished
            // quiz must not stay on the back-stack, otherwise the system back
            // gesture from the results screen returns to the last question.
            // Back from Results now lands on Home. (Guessing mode already did
            // this via replace(Screen.GuessingResults).)
            quizCompleteEntranceGate.armForCompletedQuiz()
            replace(Screen.Results)
        }
    }

    // ---- Guessing Game orchestration (all UI lives in modes/guessing_game) ----

    /** Cancels an in-flight next-round prefetch and drops a stored one. */
    fun clearGuessPrefetch() {
        guessPrefetchJob?.cancel()
        guessPrefetchJob = null
        guessPrefetch = null
    }

    /**
     * Starts the next round's AI call + image fetch in the background while
     * the current round is in play. No visible UI changes when it runs —
     * the payoff shows up in [guessNext]:
     *
     *  - player still in round N when it finishes  → stashed in
     *    [guessPrefetch]; "Next Round" skips the preparing screen entirely
     *  - player ALREADY tapped Next when it finishes → handed straight to
     *    [GuessPhase.Playing] (the preparing screen was only shown briefly)
     *  - it FAILS while the player is still in N → silent (tapping Next
     *    regenerates on demand); visible error only when the player is
     *    already waiting on the preparing screen.
     *
     * The avoid list is snapshotted at kick time — round N's target was
     * recorded by [beginGuessRoundJob] before this is called, so the
     * prefetched round never repeats it.
     */
    fun kickGuessPrefetch(startedRound: Int) {
        if (startedRound >= guessTotalRounds) return // last round — nothing to build
        if (guessPrefetchJob != null || guessPrefetch != null) return // already in flight / done
        val credentials = generationCredentials()
        val route = NazoMode.GUESSING.resolveLaunchRoute(
            offlineMode = isOfflineMode,
            networkAvailable = !networkOffline,
            providerReady = credentials != null,
        )
        if (route != ModeLaunchRoute.Ai || credentials == null) return
        val (provider, key, model) = credentials
        val avoid = SessionMemory.guessAvoidList()
        val targetRound = startedRound + 1
        guessPrefetchJob = scope.launch {
            // Stays "in flight" until the round is FULLY built (AI + image),
            // so that:
            //  - a "Next" tap during this window doesn't double-generate
            //    the same round (see guessNext's in-flight branch), and
            //  - quitting the game can cancel the work (clearGuessPrefetch).
            // generateGuessRound never throws (runCatching) — Result is the
            // only outcome; a cancellation ends the job, and the CANCELLER
            // (clearGuessPrefetch) owns the handle in that case.
            val result = GuessApiClient.generateGuessRound(
                provider, key, model, guessTopic, guessDifficulty, avoid,
            )
            var chainNext = false
            if (result.isSuccess) {
                val payload = result.getOrThrow()
                // Pre-fetch the image BYTES as well: the one-slot cache in
                // GuessImageFetcher then serves them to the play screen the
                // instant the round is handed over — no second network
                // round-trip before the countdown can start.
                // (fetchImageBytes is a BLOCKING plain-HTTP call — run it on
                // IO; fetchImageUrl is suspend and hops to IO itself.)
                val url = GuessImageFetcher.fetchImageUrl(
                    payload.targetEntity, payload.aliases, payload.imageQuery,
                    topic = guessTopic,
                )
                if (url != null) withContext(Dispatchers.IO) { GuessImageFetcher.fetchImageBytes(url) }
                // Record for the avoid list of any FUTURE round (this
                // prefetch's own list was snapshotted before it ran).
                SessionMemory.recordGuessTarget(payload.displayAnswer())
                payload.aliases.forEach { SessionMemory.recordGuessTarget(it) }
                if (guessRound == targetRound) {
                    // Player already tapped Next — the preparing screen is
                    // showing; hand the finished round over directly.
                    guessRoundResult = null
                    guessRoundTimer = GameplayTimerState.notStarted()
                    guessPhase = GuessPhase.Playing(payload, url)
                    // Keep the chain alive: this round was built by the
                    // prefetch, not beginGuessRoundJob, so kick ITS next
                    // round — AFTER the handle is cleared below, so the new
                    // job's handle survives.
                    chainNext = true
                } else {
                    // Still playing the previous round — stash for the
                    // instant "Next Round".
                    guessPrefetch = PrefetchedGuessRound(targetRound, payload, url)
                }
            } else {
                if (guessRound == targetRound) {
                    // Player already tapped Next and is waiting on the
                    // preparing screen — surface the error so its
                    // "Try again" path works, but not before the card has
                    // been visible for the usual minimum.
                    awaitMinimumPreparing()
                    if (guessRound == targetRound) {
                        guessPhase = GuessPhase.Error(
                            result.exceptionOrNull()?.message ?: "Something went wrong.",
                            isOffline = false,
                        )
                    }
                }
                // Otherwise silent: the player is still in round N, and
                // tapping Next regenerates N+1 on demand.
            }
            guessPrefetchJob = null
            if (chainNext) kickGuessPrefetch(targetRound)
        }
    }

    /**
     * The round job: AI answer set, then mystery image, then Playing.
     * Kicks the NEXT round's background build as soon as the current round's
     * payload exists (before its image fetch) — see [kickGuessPrefetch].
     */
    fun beginGuessRoundJob(provider: String, key: String, model: String) {
        guessRoundResult = null
        guessRoundTimer = GameplayTimerState.notStarted()
        guessPhase = GuessPhase.Preparing(guessRound)
        guessPreparingAt = SystemClock.elapsedRealtime()
        val startedRound = guessRound
        guessJob?.cancel()
        val token = ++guessToken
        guessJob = scope.launch {
            GuessApiClient.generateGuessRound(
                provider, key, model, guessTopic, guessDifficulty, SessionMemory.guessAvoidList(),
            )
                .onSuccess { payload ->
                    // A cancelled / stale job (quit, retry, or a newer round
                    // started) must not write into another attempt's state.
                    if (token != guessToken || guessRound != startedRound) return@onSuccess
                    // Teach ALL later rounds this session (any game) not to
                    // repeat this round's target or its aliases — BEFORE the
                    // next-round prefetch snapshots its avoid list.
                    SessionMemory.recordGuessTarget(payload.displayAnswer())
                    payload.aliases.forEach { SessionMemory.recordGuessTarget(it) }
                    // Next-round prefetch: while the image below loads — and
                    // then while the player plays — build round N+1 in the
                    // background so "Next Round" is usually instant.
                    kickGuessPrefetch(startedRound)
                    // Image URL is best-effort: null just means the play screen
                    // shows its drawn placeholder instead of a fetched image.
                    val url = GuessImageFetcher.fetchImageUrl(
                        payload.targetEntity, payload.aliases, payload.imageQuery,
                        topic = guessTopic,
                    )
                    if (token != guessToken || guessRound != startedRound) return@onSuccess
                    guessPhase = GuessPhase.Playing(payload, url)
                }
                .onFailure { e ->
                    if (token != guessToken || guessRound != startedRound) return@onFailure
                    val msg = e.message ?: "Something went wrong."
                    awaitMinimumPreparing()
                    if (token != guessToken || guessRound != startedRound) return@onFailure
                    guessPhase = GuessPhase.Error(msg, isOffline = false)
                }
        }
    }

    /**
     * Shows the Preparing card for [MIN_LOADING_MS] before failing.
     *
     * These two checks are local — no network call — so they used to swap the
     * error card for itself in the same frame, which is exactly the "instant
     * jerk" the retry was meant to avoid. Routing them through Preparing makes
     * a retry with no connection look like a real attempt.
     */
    fun failGuessAfterPreparing(message: String, offline: Boolean) {
        guessRoundResult = null
        guessPhase = GuessPhase.Preparing(guessRound)
        guessPreparingAt = SystemClock.elapsedRealtime()
        val token = ++guessToken
        guessJob?.cancel()
        guessJob = scope.launch {
            awaitMinimumPreparing()
            if (token != guessToken) return@launch
            guessPhase = GuessPhase.Error(message, isOffline = offline)
        }
    }

    fun prepareGuessRound() {
        val credentials = generationCredentials()
        when (
            NazoMode.GUESSING.resolveLaunchRoute(
                offlineMode = isOfflineMode,
                networkAvailable = !networkOffline,
                providerReady = credentials != null,
            )
        ) {
            ModeLaunchRoute.NeedsConnection, ModeLaunchRoute.Local -> {
                failGuessAfterPreparing(
                    "Guessing Game needs an internet connection to fetch the answer set and the mystery image.",
                    offline = true,
                )
            }
            ModeLaunchRoute.NeedsProvider -> {
                failGuessAfterPreparing(
                    "Set up an AI provider key and model first " +
                        "(Settings → AI & Model Configuration), then start a guessing game.",
                    offline = false,
                )
            }
            ModeLaunchRoute.Ai -> {
                val ready = checkNotNull(credentials)
                // A retry / fresh start invalidates any in-flight or stored
                // prefetch of the now-stale next round.
                clearGuessPrefetch()
                beginGuessRoundJob(ready.provider, ready.key, ready.model)
            }
        }
    }

    fun startGuessing(topic: String, difficulty: String, rounds: Int) {
        clearChallengePack()
        clearFriendlyRival()
        themePrefs.lastMode = NazoMode.GUESSING.name
        guessTopic = topic
        guessDifficulty = difficulty
        guessTotalRounds = rounds.coerceIn(1, 15)
        guessRound = 1
        guessScore = 0
        guessResults = emptyList()
        guessRoundResult = null
        guessRoundTimer = GameplayTimerState.notStarted()
        startGuessGameplaySession()
        if (navigationStack.last() != Screen.GuessingGame) navigate(Screen.GuessingGame)
        prepareGuessRound()
    }

    fun guessRoundComplete(correct: Boolean, answerText: String?, remainingMs: Long) {
        val payload = (guessPhase as? GuessPhase.Playing)?.payload ?: return
        if (guessRoundResult != null) return // one shot per round
        val now = SystemClock.elapsedRealtime()
        guessRoundTimer = when {
            remainingMs <= 0L -> guessRoundTimer.expire()
            guessRoundTimer.phase == GameplayTimerPhase.NOT_STARTED ->
                GameplayTimerState.frozen(remainingMs)
            else -> guessRoundTimer.freeze(now)
        }
        val durationMs = AccessibilityPolicy.millis(
            GuessScoring.durationMsFor(guessDifficulty),
            timerAssist,
        )
        val frac = if (durationMs > 0) (remainingMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
        val points = if (correct) {
            GuessScoring.pointsFor(GuessScoring.specFor(guessDifficulty).basePoints, frac)
        } else {
            0
        }
        val result = GuessRoundResult(
            round = guessRound,
            target = payload.displayAnswer(),
            aliases = payload.aliases,
            imageQuery = payload.imageQuery,
            correct = correct,
            answerText = answerText,
            points = points,
            remainingFraction = frac,
        )
        guessRoundResult = result
        guessScore += points
        guessResults = guessResults + result
    }

    fun guessNext(ticket: GuessProgressionTicket) {
        val last = guessResults.lastOrNull() ?: return
        if (last.round != guessRound || guessRoundResult?.round != guessRound) return
        if (!guessProgressionGate.tryConsume(ticket, guessRound)) return
        // All rounds are always played — a miss reveals the answer and moves
        // on; the game ends once the last round is finished.
        val finished = last.round >= guessTotalRounds
        if (finished) {
            // Game over — drop any lingering prefetch state (defensive: the
            // last round never kicks one, but a stale job must not outlive
            // the game).
            clearGuessPrefetch()
            // Game complete — fold the result into the shared stats, exactly
            // like a finished quiz (level/XP, streak, difficulty, topics).
            val finishedDifficulty = guessDifficulty
            val finishedTopic = guessTopic
            val finishedAnswered = guessResults.size
            val finishedCorrect = guessResults.count { it.correct }
            val finishedOutcomes = guessResults.map { it.correct }
            val beforeStats = statsStore.get()
            val afterStats = beforeStats.recordGuessing(
                finishedDifficulty,
                finishedTopic,
                finishedAnswered,
                finishedCorrect,
                finishedOutcomes,
            )
            val event = GuessCompletionEvent(
                sessionId = guessSessionId,
                createdAtEpochMillis = System.currentTimeMillis(),
                difficulty = finishedDifficulty,
                topic = finishedTopic,
                outcomes = finishedOutcomes,
                points = guessScore,
                totalRounds = guessTotalRounds,
                previousBestStreak = beforeStats.bestStreakDays,
                resultingBestStreak = afterStats.bestStreakDays,
            )
            check(sessionEventLedger.append(event) || sessionEventLedger.hasCompletion(guessSessionId))
            activeSessionStore.clear()
            val applied = applyGameplayCompletion(event)
            // Personal best check (previous best captured first for the caption).
            guessPrevBest = applied.previousBest
            guessNewRecord = applied.newRecord
            captureProgressionReward(
                applied.beforeStats,
                applied.afterStats,
                applied.beforeBonusXp,
                applied.beforeAchievements,
            )
            guessPhase = GuessPhase.Idle
            replace(Screen.GuessingResults)
        } else {
            guessRound++
            guessRoundResult = null
            guessRoundTimer = GameplayTimerState.notStarted()
            val prebuilt = guessPrefetch
            guessPrefetch = null
            if (prebuilt != null && prebuilt.round == guessRound) {
                // The background job already built this round while the
                // player was playing the last one — straight into the game,
                // no preparing screen.
                guessRoundTimer = GameplayTimerState.notStarted()
                guessPhase = GuessPhase.Playing(prebuilt.payload, prebuilt.url)
                // Keep the prefetch chain alive for the round AFTER this one
                // (guarded: skips on the last round / a missing provider /
                // an existing in-flight build).
                kickGuessPrefetch(guessRound)
            } else if (guessPrefetchJob != null) {
                // A prefetch is already producing EXACTLY this round — it
                // will set Playing (or Error) the moment it finishes. Do NOT
                // start a second generation job (double API cost for the
                // same round); the preparing screen shows meanwhile, which
                // is shorter than a cold start because the work is underway.
                guessPhase = GuessPhase.Preparing(guessRound)
            } else {
                // No prefetch in flight (skipped — provider not configured,
                // last-round guard, or a failed build) — generate now.
                prepareGuessRound()
            }
        }
    }

    // Resume asynchronous work that cannot itself survive process death. Exact
    // already-generated quiz questions / guessing payloads came from the
    // checkpoint above; only a round that was still Preparing is regenerated.
    LaunchedEffect(restoredSession) {
        when (restoredSession) {
            is ActiveQuizSession -> {
                quizProgressionGate.startSession()
                restoredSession.questions
                    .take(restoredSession.currentQuestionIndex)
                    .forEach { question ->
                        val rememberedQuestion = if (restoredSession.mode == ReverseQuiz.MODE) {
                            ReverseQuiz.sourcePrompt(question)?.let { sourcePrompt ->
                                question.copy(text = sourcePrompt).withStableIdentity(
                                    QuestionIdentity.create(
                                        question.anime,
                                        sourcePrompt,
                                    )
                                )
                            } ?: question
                        } else {
                            question
                        }
                        SessionMemory.recordQuestion(rememberedQuestion)
                    }
            }
            is ActiveGuessSession -> {
                guessProgressionGate.startSession()
                restoredSession.results.forEach {
                    SessionMemory.recordGuessTarget(it.target)
                    it.aliases.forEach(SessionMemory::recordGuessTarget)
                }
                when {
                    restoredSession.phase == SavedGuessPhase.Preparing -> prepareGuessRound()
                    restoredSession.phase is SavedGuessPhase.Playing &&
                        restoredSession.roundResult == null -> kickGuessPrefetch(guessRound)
                }
            }
            null -> Unit
        }
    }

    // Persist only authoritative gameplay state. Decorative animation, open
    // dialogs, ordinary hint presentation, image bitmaps and prefetch jobs are absent;
    // Confidence hint use is retained because it changes assisted mastery evidence.
    LaunchedEffect(
        currentScreen,
        questions,
        userAnswers,
        confidenceResponses,
        confidenceHintsRemaining,
        confidenceCurrentHintUsed,
        pendingConfidenceAnswer,
        pendingConfidenceAssisted,
        pendingConfidenceResponse,
        currentQuestionIndex,
        score,
        quizDifficulty,
        adaptiveQuizState,
        bossEnabled,
        activeRivalSetup,
        activeChallengePackId,
        quizMode,
        aiGenerated,
        isDailyQuiz,
        quizDailyChallengeCode,
        pendingQuizAnswer,
        pendingQuizTimeUp,
        questionTimer,
        survivalWrongs,
        blitzTimer,
        versusStage,
        versusP1Score,
        versusP1Answers,
        guessTopic,
        guessDifficulty,
        guessTotalRounds,
        guessRound,
        guessScore,
        guessResults,
        guessRoundResult,
        guessPhase,
        guessRoundTimer,
    ) {
        val nowElapsed = SystemClock.elapsedRealtime()
        val nowEpoch = System.currentTimeMillis()
        when {
            (currentScreen == Screen.Quiz || currentScreen == Screen.VersusHandoff) &&
                questions.isNotEmpty() &&
                quizMode !in setOf("survival-done", "blitz-done", SuddenDeath.DONE_MODE) -> {
                val elapsed = quizElapsedBaseMs +
                    (nowElapsed - quizStartedAt).coerceAtLeast(0L)
                val questionTimerSnapshot = questionTimer.snapshot(nowElapsed)
                val blitzTimerSnapshot = blitzTimer.snapshot(nowElapsed)
                activeSessionStore.save(
                    ActiveQuizSession(
                        savedAtEpochMs = nowEpoch,
                        sessionId = quizSessionId,
                        destination = if (currentScreen == Screen.VersusHandoff) {
                            ActiveQuizSession.Destination.VERSUS_HANDOFF
                        } else {
                            ActiveQuizSession.Destination.QUIZ
                        },
                        mode = quizMode,
                        questions = questions,
                        userAnswers = userAnswers,
                        currentQuestionIndex = currentQuestionIndex,
                        score = score,
                        difficulty = quizDifficulty,
                        aiGenerated = aiGenerated,
                        daily = isDailyQuiz,
                        dailyEpochDay = quizDailyEpochDay,
                        dailyChallengeCode = quizDailyChallengeCode,
                        pendingAnswer = pendingQuizAnswer,
                        pendingTimeUp = pendingQuizTimeUp,
                        questionRemainingMs = questionTimerSnapshot.remainingMs,
                        quizElapsedMs = elapsed,
                        survivalWrongs = survivalWrongs,
                        blitzRemainingMs = blitzTimerSnapshot.remainingMs,
                        versusStage = versusStage,
                        versusP1Score = versusP1Score,
                        versusP1Answers = versusP1Answers,
                        adaptiveState = adaptiveQuizState.takeIf {
                            AdaptiveDifficulty.isAdaptive(quizDifficulty)
                        },
                        bossEnabled = bossEnabled,
                        rivalSetup = activeRivalSetup?.copy(questionCount = questions.size),
                        challengePackId = activeChallengePackId,
                        confidenceResponses = confidenceResponses,
                        confidenceHintsRemaining = confidenceHintsRemaining,
                        confidenceCurrentHintUsed = confidenceCurrentHintUsed,
                        confidencePendingAnswer = pendingConfidenceAnswer,
                        confidencePendingAssisted = pendingConfidenceAssisted,
                        confidencePendingResponse = pendingConfidenceResponse,
                        questionTimerPhase = questionTimerSnapshot.phase,
                        blitzTimerPhase = blitzTimerSnapshot.phase,
                    )
                )
            }
            currentScreen == Screen.GuessingGame && guessPhase != GuessPhase.Idle -> {
                val savedPhase = when (val phase = guessPhase) {
                    is GuessPhase.Playing -> SavedGuessPhase.Playing(phase.payload, phase.imageUrl)
                    is GuessPhase.Preparing -> SavedGuessPhase.Preparing
                    is GuessPhase.Error -> SavedGuessPhase.Error(phase.message, phase.isOffline)
                    GuessPhase.Idle -> return@LaunchedEffect
                }
                val roundTimerSnapshot = guessRoundTimer.snapshot(nowElapsed)
                activeSessionStore.save(
                    ActiveGuessSession(
                        savedAtEpochMs = nowEpoch,
                        sessionId = guessSessionId,
                        topic = guessTopic,
                        difficulty = guessDifficulty,
                        totalRounds = guessTotalRounds,
                        round = guessRound,
                        score = guessScore,
                        results = guessResults,
                        roundResult = guessRoundResult,
                        phase = savedPhase,
                        roundTimerStarted = roundTimerSnapshot.phase !=
                            GameplayTimerPhase.NOT_STARTED,
                        roundRemainingMs = roundTimerSnapshot.remainingMs,
                        roundTimerPhase = roundTimerSnapshot.phase,
                    )
                )
            }
        }
    }

    var selectedProvider by remember { mutableStateOf(apiKeyStore.getSelectedProvider()) }
    val activeProvider = selectedProvider ?: apiKeyStore.getActiveProvider()
    val configuredProviders = apiKeyStore.getConfiguredProviders()
    // Authoritative readiness, read from the same store the capability router uses.
    // Keyed on selectedProvider so picking a provider/model in the sheet
    // refreshes the pill immediately.
    val generationProvider = remember(selectedProvider, configuredProviders) {
        apiKeyStore.getGenerationProvider()
    }
    val keyWithoutUsableModel = remember(selectedProvider, configuredProviders) {
        apiKeyStore.hasKeyButNoUsableModel()
    }

    val rootFocusManager = LocalFocusManager.current
    // Landscape moves the nav bar to a right-edge rail; screens that show it
    // must inset their content so nothing sits underneath.
    val landscape = isLandscape()
    LaunchedEffect(landscape) {
        val outgoing = if (landscape) settingsPortraitScrollState else settingsLandscapeScrollState
        val incoming = if (landscape) settingsLandscapeScrollState else settingsPortraitScrollState

        // End any fling owned by the layout being replaced. More importantly,
        // the incoming list owns a different MutatorMutex/max range, so an old
        // portrait fling can never block landscape input (or vice versa).
        outgoing.scroll { }
        withFrameNanos { }
        incoming.scrollTo(settingsScrollTransferOffset(outgoing.value, incoming.maxValue))
    }
    NazoTheme(
        darkTheme = isDark,
        accentId = accentName,
        themeMode = themeMode,
        reduceMotion = reduceMotion,
        highContrast = highContrast,
        textScaleMultiplier = accessibilityTextScale.multiplier,
        customPalette = customPalette,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                // App-wide keyboard etiquette: tapping any dead space (outside
                // buttons/fields) clears focus, which dismisses the IME. Taps
                // consumed by children (fields, buttons) never reach this.
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { rootFocusManager.clearFocus() })
                }
        ) {
            // Base color + animated floating particles live OUTSIDE AnimatedContent so the
            // animation never resets on screen changes. Screens render transparent on top,
            // letting the particles drift behind their content.
            Box(modifier = Modifier.fillMaxSize().background(NazoBackground))
            AmbientBackground(
                modifier = Modifier.fillMaxSize(),
                style = backgroundStyle,
            )
            // Screens that show the rail must not draw under it. Only Home and
            // Settings show it, so the inset is applied per-screen rather than
            // stealing width from full-screen screens like the quiz.
            val railInset = if (landscape && !showOnboarding &&
                (currentScreen == Screen.Home || currentScreen == Screen.Settings ||
                    currentScreen.asSettingsDetail() != null)
            ) NazoRailWidth else 0.dp

            val selectedHomeRival = if (homeMode == NazoMode.QUIZ.name) {
                Difficulty.entries.firstOrNull { it.name == homeDifficultyName }?.let { level ->
                    val setup = RivalGhostSetup(
                        topic = homeTopic,
                        difficulty = level.label,
                        questionCount = homeQuestionCount,
                    )
                    rivalGhosts.firstOrNull { RivalGhostPolicy.matches(it, setup) }
                }
            } else {
                null
            }
            val homeDailyCompleted = dailyStore.isCompletedToday()
            val currentHomeFocus = personalizedHomeFocus(
                stats = quizStats,
                dailyCompleted = homeDailyCompleted,
                practiceCount = missedCount,
                streakRoutine = streakRoutine,
            )
            val currentGentleReturn = gentleReturnPath(
                stats = quizStats,
                nextStep = currentHomeFocus,
                acknowledgedActivityEpochDay = acknowledgedReturnActivityDay,
            )
            val cachedHomeSetupAvailable = run {
                if (!isOfflineMode && !networkOffline) return@run false
                val provider = generationProvider ?: return@run false
                val model = apiKeyStore.getModel(provider)?.takeIf(String::isNotBlank)
                    ?: return@run false
                val mode = NazoMode.entries.firstOrNull { it.name == homeMode }
                    ?: return@run false
                val selectedDifficulty = Difficulty.entries
                    .firstOrNull { it.name == homeDifficultyName }
                    ?.label
                    ?: Difficulty.MEDIUM.label
                val cacheCount = when (mode) {
                    NazoMode.SURVIVAL -> 5
                    NazoMode.SUDDEN_DEATH -> SuddenDeath.INITIAL_BATCH_SIZE
                    NazoMode.QUIZ, NazoMode.CATEGORY_CLIMB, NazoMode.REVERSE_QUIZ,
                    NazoMode.CONFIDENCE, NazoMode.VERSUS -> homeQuestionCount
                    NazoMode.GUESSING, NazoMode.BLITZ -> return@run false
                }
                val cacheDifficulty = if (mode == NazoMode.CATEGORY_CLIMB) {
                    "Adaptive"
                } else {
                    selectedDifficulty
                }
                val finaleDifficulty = if (mode == NazoMode.QUIZ) {
                    val adaptiveTarget = if (AdaptiveDifficulty.isAdaptive(cacheDifficulty)) {
                        val masteryTopic = homeTopic.trim().ifBlank { "Mixed topics" }
                        val mastery = quizStats.topicMastery().firstOrNull {
                            it.topic.equals(masteryTopic, ignoreCase = true)
                        }
                        AdaptiveDifficulty.startingState(mastery).tier
                    } else {
                        AdaptiveTier.MEDIUM
                    }
                    BossQuestion.targetTier(cacheDifficulty, adaptiveTarget).label
                } else {
                    null
                }
                val key = QuizCache.key(
                    provider = provider,
                    model = model,
                    topic = homeTopic,
                    difficulty = cacheDifficulty,
                    count = cacheCount,
                    finaleDifficulty = finaleDifficulty,
                    categoryClimb = mode == NazoMode.CATEGORY_CLIMB,
                    reverseQuiz = mode == NazoMode.REVERSE_QUIZ,
                )
                QuizCache.hasUsableOfflineEntry(key, cacheCount)
            }

            // The screen switch is reused twice: once full-screen, and once as the
            // DETAIL pane of the landscape Settings list-detail layout. Declaring
            // it as a local composable lambda keeps a single source of truth.
            val renderScreen: @Composable (Screen) -> Unit = { screen ->
                when (screen) {
                    Screen.Home -> HomeScreen(
                        // Generation-ready, not merely "a key exists" — this is
                        // the same resolution the capability router performs,
                        // so the pill and the Generate button can never disagree.
                        apiKeyActive = generationProvider != null,
                        apiKeyPresentWithoutModel = keyWithoutUsableModel,
                        activeProvider = generationProvider ?: activeProvider,
                        offline = isOfflineMode,
                        networkAvailable = !networkOffline,
                        cachedSetupAvailable = cachedHomeSetupAvailable,
                        sparkleStyle = sparkleStyle,
                        configuredProviders = configuredProviders,
                        onSelectProvider = { id ->
                            apiKeyStore.saveSelectedProvider(id)
                            selectedProvider = id
                        },
                        onManageClick = { navigate(Screen.AiProvider) },
                        onSettingsClick = { navigate(Screen.Settings) },
                        profileName = profileName,
                        profilePictureUri = profilePictureUri,
                        onProfileClick = { navigate(Screen.Profile) },
                        onStartQuiz = { topic, difficulty, count -> startQuiz(topic, difficulty, count) },
                        onLaunchPortal = ::requestQuizLaunch,
                        topic = homeTopic,
                        recentTopics = quizStats.recentTopics,
                        difficultyName = homeDifficultyName,
                        questionCount = homeQuestionCount,
                        onTopicChange = { homeTopic = it },
                        onDifficultyChange = { homeDifficultyName = it },
                        onQuestionCountChange = { homeQuestionCount = it },
                        mode = homeMode,
                        onModeChange = { homeMode = it; themePrefs.lastMode = it },
                        guessingRounds = guessRounds,
                        onGuessingRoundsChange = { guessRounds = it },
                        quizCollections = quizCollections,
                        challengePacks = ChallengePackCatalog.all,
                        challengePackProgress = challengePackProgress,
                        onStartChallengePack = ::startChallengePack,
                        onDeleteCollection = { collection ->
                            val deleted = quizCollectionStore.delete(collection.id)
                            quizCollections = quizCollectionStore.get()
                            deleted
                        },
                        onRestoreCollection = { collection, originalIndex ->
                            val restored = quizCollectionStore.restore(collection, originalIndex)
                            quizCollections = quizCollectionStore.get()
                            restored
                        },
                        active = currentScreen == Screen.Home,
                        challengePackCount = ChallengePackCatalog.all.size,
                        onOpenLibrary = { navigate(Screen.PlayLibrary) },
                        classicLayout = classicHomeLayout,
                        onSaveCollection = { setup: QuizCollectionSetup ->
                            quizCollectionStore.save(setup)
                            quizCollections = quizCollectionStore.get()
                        },
                        onStartGuessing = { topic, difficulty, rounds -> startGuessing(topic, difficulty, rounds) },
                        onStartSurvival = { topic, difficulty -> startSurvival(topic, difficulty) },
                        onStartSuddenDeath = { topic, difficulty ->
                            startSuddenDeath(topic, difficulty)
                        },
                        onStartCategoryClimb = { topic, count ->
                            startCategoryClimb(topic, count)
                        },
                        onStartReverseQuiz = { topic, difficulty, count ->
                            startReverseQuiz(topic, difficulty, count)
                        },
                        onStartConfidence = { topic, difficulty, count ->
                            startConfidence(topic, difficulty, count)
                        },
                        onStartBlitz = { topic, difficulty -> startBlitz(topic, difficulty) },
                        onStartVersus = { topic, difficulty, count -> startVersus(topic, difficulty, count) },
                        dailyCompleted = homeDailyCompleted,
                        dailyScore = dailyStore.lastScore(),
                        dailyBonus = dailyStore.lastBonus(),
                        dailyChallengeCode = if (homeDailyCompleted) {
                            dailyStore.lastChallengeCode()
                        } else {
                            DailyChallenge.challengeCodeForToday()
                        },
                        personalizedFocus = currentHomeFocus,
                        gentleReturn = currentGentleReturn,
                        onGentleReturnAcknowledged = { activityDay ->
                            acknowledgedReturnActivityDay = activityDay
                            gentleReturnPreferences.acknowledgedActivityEpochDay = activityDay
                        },
                        onPlayDaily = { startDailyChallenge() },
                        streakDays = quizStats.currentStreakDays,
                        bestStreakDays = quizStats.bestStreakDays,
                        lastQuizEpochDay = quizStats.lastQuizEpochDay,
                        streakProtectionTokens = quizStats.streakProtectionTokens,
                        streakProtectionProgress = quizStats.streakProtectionProgress,
                        protectedStreakEpochDay = quizStats.protectedStreakEpochDay,
                        streakRoutine = streakRoutine,
                        streakRoutineProgress = quizStats.streakRoutineProgress(streakRoutine),
                        onStreakRoutineChange = { routine ->
                            streakRoutine = routine
                            streakRoutinePrefs.routine = routine
                        },
                        rivalGhost = selectedHomeRival,
                        totalQuizzes = quizStats.totalQuizzes,
                        practiceCount = missedCount,
                        onStartPractice = { startPractice() },
                    )

                    Screen.PlayLibrary -> PlayLibraryScreen(
                        packs = ChallengePackCatalog.all,
                        packProgress = challengePackProgress,
                        collections = quizCollections,
                        onStartPack = { pack, origin ->
                            requestQuizLaunch(origin, "Start ${pack.title}") {
                                startChallengePack(pack)
                            }
                        },
                        onApplyCollection = ::applyCollectionFromLibrary,
                        onDeleteCollection = { collection ->
                            val deleted = quizCollectionStore.delete(collection.id)
                            quizCollections = quizCollectionStore.get()
                            deleted
                        },
                        onRestoreCollection = { collection, originalIndex ->
                            val restored = quizCollectionStore.restore(collection, originalIndex)
                            quizCollections = quizCollectionStore.get()
                            restored
                        },
                        onBackClick = { goBack() },
                        active = currentScreen == Screen.PlayLibrary,
                    )

                    Screen.Settings -> SettingsScreen(
                        scrollState = LocalSettingsScrollState.current,
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                        onOpenAiProvider = {
                            settingsSpotlightRequest = null
                            navigate(Screen.AiProvider)
                        },
                        onOpenStatistics = {
                            settingsSpotlightRequest = null
                            navigate(Screen.Statistics)
                        },
                        onOpenAppearance = {
                            settingsSpotlightRequest = null
                            navigate(Screen.Appearance)
                        },
                        onOpenAccessibility = {
                            settingsSpotlightRequest = null
                            navigate(Screen.Accessibility)
                        },
                        onOpenBackupRestore = {
                            settingsSpotlightRequest = null
                            navigate(Screen.BackupRestore)
                        },
                        onOpenAppUpdates = {
                            settingsSpotlightRequest = null
                            navigate(Screen.AppUpdates)
                        },
                        onOpenAbout = {
                            settingsSpotlightRequest = null
                            navigate(Screen.About)
                        },
                        forceOffline = offlineMode,
                        onForceOfflineChange = { v ->
                            // The user's choice always wins, even with no network.
                            // Going online while disconnected is allowed on
                            // purpose: the app simply explains itself when an
                            // online action is actually attempted.
                            offlineMode = v
                            if (!v) connectivityProbe++
                        },
                        remindersEnabled = remindersEnabled,
                        onRemindersEnabledChange = { v ->
                            remindersEnabled = v
                            ReminderScheduler.setEnabled(context.applicationContext, v)
                        },
                        spotlightRequest = settingsSpotlightRequest,
                        onOpenSearchResult = { result ->
                            settingsSpotlightToken += 1
                            settingsSpotlightRequest = SettingsSpotlightRequest(
                                targetId = result.id,
                                token = settingsSpotlightToken,
                            )
                            when (result.route) {
                                SettingsSearchRoute.Settings -> Unit
                                SettingsSearchRoute.AiProvider -> navigate(Screen.AiProvider)
                                SettingsSearchRoute.Appearance -> navigate(Screen.Appearance)
                                SettingsSearchRoute.Accessibility -> navigate(Screen.Accessibility)
                                SettingsSearchRoute.AppUpdates -> navigate(Screen.AppUpdates)
                                SettingsSearchRoute.BackupRestore -> navigate(Screen.BackupRestore)
                            }
                        },
                    )

                    Screen.Profile -> {
                        val dailiesCompleted = dailyStore.completedCount()
                        val bonusXp = dailyStore.totalBonusXp()
                        val achievements = remember(quizStats, dailiesCompleted) {
                            achievementsFor(quizStats)
                        }
                        val progression = remember(quizStats, bonusXp) {
                            PlayerProgression.from(quizStats, bonusXp)
                        }
                        ProfileScreen(
                            username = profileName,
                            profilePictureUri = profilePictureUri,
                            coverPictureUri = coverPictureUri,
                            coverPresetId = coverPresetId,
                            automaticCoverEnabled = automaticCoverEnabled,
                            automaticCoverState = automaticCoverState,
                            screenActive = profilePolicy.activeVisualWork,
                            avatarAnimationAllowed = profilePolicy.avatarAnimationAllowed,
                            coverVideoSurfaceAllowed = profilePolicy.liveCoverSurfaceAllowed,
                            coverVideoPlaybackAllowed = profilePolicy.coverVideoPlaybackAllowed,
                            quizStats = quizStats,
                            progression = progression,
                            selectedTitleId = selectedTitleId,
                            achievementsUnlocked = achievements.count { it.unlocked },
                            achievementCount = achievements.size,
                            offline = offlineMode,
                            onBack = { goBack() },
                            onUsernameChange = { name ->
                                profileName = name
                                profilePrefs.username = name
                            },
                            onProfilePictureChange = { uri ->
                                profilePictureUri = uri
                                profilePrefs.profilePictureUri = uri
                            },
                            onCoverPictureChange = { uri ->
                                coverPictureUri = uri
                                profilePrefs.coverPictureUri = uri
                            },
                            onCoverPresetChange = { id ->
                                coverPresetId = id
                                profilePrefs.coverPresetId = id
                            },
                            onAutomaticCoverChange = { enabled ->
                                automaticCoverEnabled = enabled
                                profilePrefs.automaticCoverEnabled = enabled
                            },
                            onPrepareAutomaticCover = {
                                automaticCoverPreviewActive = true
                            },
                            onStopPreparingAutomaticCover = {
                                automaticCoverPreviewActive = false
                            },
                            onNavigateToStatistics = { navigate(Screen.Statistics) },
                            onNavigateToSettings = { navigate(Screen.Settings) },
                        )
                    }

                    Screen.AiProvider -> AiProviderScreen(
                        apiKeyStore = apiKeyStore,
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                        onSaved = { goBack() },
                        spotlightRequest = settingsSpotlightRequest,
                    )

                    Screen.Statistics -> {
                        // Memoised: this walks every achievement rule and hits
                        // the records/daily stores on each call. Inline as a
                        // parameter it re-ran on every recomposition of the
                        // screen (scrolling, theme change). The inputs only
                        // change when a quiz is recorded, so key on those.
                        val dailiesCompleted = dailyStore.completedCount()
                        val bonusXp = dailyStore.totalBonusXp()
                        val achievements = remember(quizStats, dailiesCompleted) {
                            achievementsFor(quizStats)
                        }
                        val progression = remember(quizStats, bonusXp) {
                            PlayerProgression.from(quizStats, bonusXp)
                        }
                        val personalBestEvents = remember(quizStats) {
                            recordsStore.personalBestTimeline()
                        }
                        StatisticsScreen(
                            stats = quizStats,
                            bonusXp = bonusXp,
                            progression = progression,
                            achievements = achievements,
                            personalBestEvents = personalBestEvents,
                            onBackClick = { goBack() },
                            onHomeClick = { goHome() },
                            onOpenMasteryMap = { navigate(Screen.TopicMasteryMap) },
                            onOpenWeeklyRecap = { navigate(Screen.WeeklyLearningRecap) },
                        )
                    }

                    Screen.TopicMasteryMap -> {
                        val mastery = remember(quizStats) { quizStats.topicMastery() }
                        TopicMasteryMapScreen(
                            mastery = mastery,
                            onBackClick = { goBack() },
                            onHomeClick = { goHome() },
                            onPracticeTopic = { displayedTopic ->
                                val practiceTopic = displayedTopic.takeUnless {
                                    it.equals("Mixed topics", ignoreCase = true)
                                }.orEmpty()
                                homeMode = NazoMode.QUIZ.name
                                themePrefs.lastMode = NazoMode.QUIZ.name
                                homeTopic = practiceTopic
                                homeDifficultyName = Difficulty.ADAPTIVE.name
                                homeQuestionCount = 5
                                startQuiz(practiceTopic, Difficulty.ADAPTIVE.label, 5)
                            },
                        )
                    }

                    Screen.WeeklyLearningRecap -> {
                        val today = QuizStats.localEpochDay()
                        val recap = remember(quizStats, today) {
                            quizStats.weeklyLearningRecap(today)
                        }
                        WeeklyLearningRecapScreen(
                            recap = recap,
                            onBackClick = { goBack() },
                            onHomeClick = { goHome() },
                            onStartNextStep = { displayedTopic ->
                                val practiceTopic = displayedTopic.takeUnless {
                                    it.equals("Mixed topics", ignoreCase = true)
                                }.orEmpty()
                                homeMode = NazoMode.QUIZ.name
                                themePrefs.lastMode = NazoMode.QUIZ.name
                                homeTopic = practiceTopic
                                homeDifficultyName = Difficulty.ADAPTIVE.name
                                homeQuestionCount = 5
                                startQuiz(practiceTopic, Difficulty.ADAPTIVE.label, 5)
                            },
                        )
                    }

                    Screen.Appearance -> AppearanceScreen(
                        currentMode = themeMode,
                        currentAccent = accentName,
                        onModeChange = { themeMode = it; themePrefs.mode = it },
                        onAccentChange = {
                            accentName = it
                            themePrefs.accent = it
                            NazoWidgetProvider.refreshAll(context)
                        },
                        customPalette = customPalette,
                        onCustomPaletteChange = { palette ->
                            customPalette = palette
                            themePrefs.saveCustomPalettes(
                                light = encodeCustomPalette(palette.light),
                                dark = encodeCustomPalette(palette.dark),
                            )
                        },
                        floatingNavBar = navBarFloating,
                        onFloatingNavBarChange = {
                            navBarFloating = it
                            themePrefs.floatingNavBar = it
                        },
                        revealStyle = guessRevealStyle,
                        onRevealStyleChange = {
                            guessRevealStyle = it
                            themePrefs.guessRevealStyle = it
                        },
                        guessAutoCrop = guessAutoCrop,
                        onGuessAutoCropChange = {
                            guessAutoCrop = it
                            themePrefs.guessAutoCrop = it
                        },
                        backgroundStyle = backgroundStyle,
                        onBackgroundStyleChange = {
                            backgroundStyle = it
                            themePrefs.backgroundStyle = it
                        },
                        playerLevel = PlayerProgression.from(
                            quizStats,
                            dailyStore.totalBonusXp(),
                        ).level,
                        selectedTitleId = selectedTitleId,
                        onSelectedTitleChange = { id ->
                            selectedTitleId = id
                            themePrefs.selectedTitleId = id
                        },
                        celebrationStyle = celebrationStyle,
                        onCelebrationStyleChange = {
                            celebrationStyle = it
                            themePrefs.celebrationStyle = it
                        },
                        sparkleStyle = sparkleStyle,
                        onSparkleStyleChange = {
                            sparkleStyle = it
                            themePrefs.sparkleStyle = it
                        },
                        iconFollowsOsTheme = themePrefs.iconFollowsOsTheme,
                        onIconFollowsOsThemeChange = { enabled ->
                            // Just persist the preference; the actual swap happens silently
                            // when the app is backgrounded (MainActivity.onStop).
                            themePrefs.iconFollowsOsTheme = enabled
                        },
                        appIcon = appIcon,
                        onAppIconChange = { id ->
                            appIcon = id
                            themePrefs.appIcon = id
                            // A custom icon and "follow the OS theme" are mutually
                            // exclusive — picking one turns the automatic mode off.
                            themePrefs.iconFollowsOsTheme = false
                            LauncherIconSwitcher.select(context, id)
                            // Disabling the alias that launched this task makes Android
                            // tear the task down; finishing ourselves makes that graceful
                            // and predictable instead of looking like a crash.
                            (context as? Activity)?.finishAndRemoveTask()
                        },
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                        spotlightRequest = settingsSpotlightRequest,
                    )

                    Screen.Accessibility -> AccessibilityScreen(
                        reduceMotion = appReduceMotion,
                        systemReduceMotion = systemReduceMotion,
                        onReduceMotionChange = { enabled ->
                            appReduceMotion = enabled
                            accessibilityPrefs.reduceMotion = enabled
                        },
                        highContrast = highContrast,
                        onHighContrastChange = { enabled ->
                            highContrast = enabled
                            accessibilityPrefs.highContrast = enabled
                        },
                        textScale = accessibilityTextScale,
                        onTextScaleChange = { scale ->
                            accessibilityTextScale = scale
                            accessibilityPrefs.textScale = scale
                        },
                        timerAssist = timerAssist,
                        onTimerAssistChange = { assist ->
                            timerAssist = assist
                            accessibilityPrefs.timerAssist = assist
                        },
                        classicHomeLayout = classicHomeLayout,
                        onClassicHomeLayoutChange = { enabled ->
                            classicHomeLayout = enabled
                            accessibilityPrefs.classicHomeLayout = enabled
                        },
                        hapticsEnabled = hapticsEnabled,
                        onHapticsEnabledChange = { enabled ->
                            hapticsEnabled = enabled
                            Haptics.setEnabled(context, enabled)
                        },
                        soundEnabled = soundEnabled,
                        onSoundEnabledChange = { enabled ->
                            soundEnabled = enabled
                            Sounds.setEnabled(context, enabled)
                        },
                        soundTheme = soundTheme,
                        onSoundThemeChange = { theme ->
                            soundTheme = theme
                            Sounds.setTheme(context, theme)
                        },
                        onBackClick = { goBack() },
                        spotlightRequest = settingsSpotlightRequest,
                    )

                    Screen.BackupRestore -> BackupRestoreScreen(
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                        onRestored = {
                            // A backup just landed durably in SharedPreferences.
                            // Everything below was read from prefs at startup and
                            // cached here — re-read it all or the app keeps showing
                            // pre-restore data until the next launch. The two list
                            // stores cache their contents in memory too, so they get
                            // an explicit reload() or their next write would put the
                            // stale pre-restore list back on disk.
                            questionHistory.reload()
                            missedStore.reload()
                            missedCount = missedStore.count()
                            quizStats = statsStore.get()
                            quizCollections = quizCollectionStore.get()
                            challengePackProgress = challengePackStore.get()
                            rivalGhosts = rivalGhostStore.get()
                            profileName = profilePrefs.username
                            profilePictureUri = profilePrefs.profilePictureUri
                            coverPictureUri = profilePrefs.coverPictureUri
                            coverPresetId = profilePrefs.coverPresetId
                            automaticCoverEnabled = profilePrefs.automaticCoverEnabled
                            streakRoutine = streakRoutinePrefs.routine
                            acknowledgedReturnActivityDay =
                                gentleReturnPreferences.acknowledgedActivityEpochDay
                            themeMode = themePrefs.mode
                            accentName = themePrefs.accent
                            customPalette = decodeCustomPaletteSet(
                                light = themePrefs.customLightPalette,
                                dark = themePrefs.customDarkPalette,
                            )
                            navBarFloating = themePrefs.floatingNavBar
                            backgroundStyle = themePrefs.backgroundStyle
                            selectedTitleId = themePrefs.selectedTitleId
                            celebrationStyle = themePrefs.celebrationStyle
                            sparkleStyle = themePrefs.sparkleStyle
                            guessRevealStyle = themePrefs.guessRevealStyle
                            guessAutoCrop = themePrefs.guessAutoCrop
                            appReduceMotion = accessibilityPrefs.reduceMotion
                            highContrast = accessibilityPrefs.highContrast
                            accessibilityTextScale = accessibilityPrefs.textScale
                            timerAssist = accessibilityPrefs.timerAssist
                            classicHomeLayout = accessibilityPrefs.classicHomeLayout
                            hapticsEnabled = accessibilityPrefs.hapticsEnabled
                            soundEnabled = Sounds.isEnabled(context)
                            soundTheme = Sounds.getTheme(context)
                            appIcon = LauncherIconSwitcher.sanitize(context, themePrefs.appIcon)
                            selectedProvider = apiKeyStore.getSelectedProvider()
                            // Re-arm or cancel the reminder worker to match the
                            // restored pref (syncSchedule only runs at app start).
                            ReminderScheduler.setEnabled(
                                context.applicationContext,
                                ReminderScheduler.isEnabled(context.applicationContext),
                            )
                        },
                        spotlightRequest = settingsSpotlightRequest,
                    )

                    Screen.AppUpdates -> AppUpdatesScreen(
                        onBackClick = { goBack() },
                        spotlightRequest = settingsSpotlightRequest,
                    )

                    Screen.About -> AboutScreen(
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                        onOpenChangelog = { navigate(Screen.Changelog) },
                        onOpenLicenses = { navigate(Screen.Licenses) },
                        onOpenCredits = { navigate(Screen.Credits) },
                    )

                    Screen.Changelog -> ChangelogScreen(
                        onBackClick = { goBack() },
                    )

                    Screen.Licenses -> LicensesScreen(
                        onBackClick = { goBack() },
                        onOpenUrl = { url -> openExternalUrl(context, url) },
                    )

                    Screen.Credits -> CreditsScreen(
                        onBackClick = { goBack() },
                        onOpenUrl = { url -> openExternalUrl(context, url) },
                    )

                    Screen.Quiz -> ActiveQuizScreen(
                        question = questions[currentQuestionIndex],
                        currentQuestionIndex = currentQuestionIndex,
                        progressionTicket = quizProgressionGate.ticket(
                            stage = if (quizMode == "versus") versusStage else 0,
                            questionIndex = currentQuestionIndex,
                        ),
                        questionTimer = questionTimer,
                        restoredAnswer = pendingQuizAnswer,
                        restoredTimeUp = pendingQuizTimeUp,
                        totalQuestions = questions.size,
                        restoredConfidenceAnswer = pendingConfidenceAnswer,
                        restoredConfidenceAssisted = pendingConfidenceAssisted,
                        restoredConfidenceHintsLeft = confidenceHintsRemaining.takeIf { it >= 0 },
                        restoredConfidenceHintUsed = confidenceCurrentHintUsed,
                        restoredConfidenceResponse = pendingConfidenceResponse,
                        currentScore = score,
                        // Build the first question under the opaque portal, but
                        // do not run its decorative infinite clocks until the
                        // collapse is gone and owns no competing frame-time work.
                        decorativeMotionAllowed = pendingQuizLaunch == null,
                        rivalGhost = activeRivalGhost,
                        challengePack = ChallengePackCatalog.find(activeChallengePackId),
                        quizStartedAtMs = quizStartedAt,
                        quizElapsedBaseMs = quizElapsedBaseMs,
                        difficulty = activeQuestionDifficulty(),
                        timerAssist = timerAssist,
                        adaptive = AdaptiveDifficulty.isAdaptive(quizDifficulty),
                        adaptiveNextDifficulty = adaptiveQuizState.tier.label,
                        adaptiveMessage = AdaptiveDifficulty.statusMessage(adaptiveQuizState),
                        isAiGenerated = aiGenerated,
                        bossFinale = BossQuestion.isFinale(
                            bossEnabled,
                            currentQuestionIndex,
                            questions.size,
                        ),
                        hasBossFinale = bossEnabled && questions.isNotEmpty(),
                        bossBonusXp = BossQuestion.BONUS_XP,
                        endless = endlessQuestionModeActive(),
                        livesLeft = if (quizMode == SuddenDeath.MODE) {
                            SuddenDeath.livesLeft(survivalWrongs)
                        } else {
                            3 - survivalWrongs
                        },
                        suddenDeath = quizMode == SuddenDeath.MODE,
                        confidenceMode = quizMode == ConfidenceMode.MODE,
                        categoryClimb = quizMode == CategoryClimb.MODE,
                        reverseQuiz = quizMode == ReverseQuiz.MODE,
                        playerLabel = if (quizMode == "versus") "P$versusStage" else null,
                        daily = isDailyQuiz,
                        blitzTimer = blitzTimer.takeIf { quizMode == "blitz" },
                        blitzDurationMs = 60_000L,
                        onBlitzTimeUp = {
                            blitzTimer = blitzTimer.expire()
                            finishBlitz()
                        },
                        // Hearts settle at GRADE time (wrong pick / timeout),
                        // not at the Next tap — the chip drops at once and the
                        // fatal question's button can say "Finish Quiz".
                        onLifeLost = {
                            if (quizMode == "survival" || quizMode == SuddenDeath.MODE) {
                                survivalWrongs++
                            }
                        },
                        onConfidenceHintStateChanged = { remaining, usedOnCurrentQuestion ->
                            confidenceHintsRemaining = remaining
                            confidenceCurrentHintUsed = usedOnCurrentQuestion
                        },
                        onConfidenceAnswerLocked = { answer, remainingMs, assisted ->
                            questionTimer = GameplayTimerState.frozen(remainingMs)
                            pendingConfidenceAnswer = answer
                            pendingConfidenceAssisted = assisted
                            pendingConfidenceResponse = null
                        },
                        onQuestionGraded = {
                                selected, timeUp, hintUsed, remainingFraction, confidenceResponse ->
                            val firstGrade = pendingQuizAnswer == null && !pendingQuizTimeUp
                            if (firstGrade && AdaptiveDifficulty.isAdaptive(quizDifficulty)) {
                                adaptiveQuizState = AdaptiveDifficulty.recordAttempt(
                                    state = adaptiveQuizState,
                                    attempt = AdaptiveAttempt(
                                        correct = !timeUp &&
                                            selected == questions[currentQuestionIndex].correctAnswer,
                                        remainingFraction = remainingFraction,
                                        usedHint = hintUsed,
                                        timedOut = timeUp,
                                    ),
                                )
                            }
                            questionTimer = if (timeUp) {
                                questionTimer.expire()
                            } else {
                                questionTimer.freeze(SystemClock.elapsedRealtime())
                            }
                            pendingQuizAnswer = selected
                            pendingQuizTimeUp = timeUp
                            pendingConfidenceAnswer = null
                                                pendingConfidenceAssisted = false
                            pendingConfidenceResponse = confidenceResponse
                        },
                        onNextQuestion = { ticket, isCorrect, selected ->
                            answer(ticket, isCorrect, selected)
                        },
                        onTimerPaused = {
                            val now = SystemClock.elapsedRealtime()
                            questionTimer = questionTimer.pause(now)
                            if (quizMode == "blitz") blitzTimer = blitzTimer.pause(now)
                        },
                        onTimerResumed = { pausedMillis ->
                            val now = SystemClock.elapsedRealtime()
                            questionTimer = questionTimer.resume(now)
                            if (quizMode == "blitz") blitzTimer = blitzTimer.resume(now)
                            // Results use this host-level monotonic span. Shift
                            // its origin so confirmation time is not play time.
                            if (quizStartedAt > 0L && quizFinishedAt == 0L) {
                                quizStartedAt += pausedMillis
                            }
                        },
                        onCloseClick = {
                            activeSessionStore.clear()
                            clearChallengePack()
                            goHome()
                        },
                    )

                    Screen.Results -> QuizCompleteScreen(
                        score = score,
                        totalQuestions = questions.size,
                        timeSpent = formatQuizElapsed(
                            quizStartedAt,
                            quizFinishedAt,
                            quizElapsedBaseMs,
                        ),
                        difficulty = quizDifficulty,
                        elapsedMillis = quizElapsedMillis(
                            quizStartedAt,
                            quizFinishedAt,
                            quizElapsedBaseMs,
                        ),
                        bestPercent = quizPrevBest,
                        isNewRecord = quizNewRecord,
                        daily = isDailyQuiz,
                        dailyChallengeCode = quizDailyChallengeCode,
                        dailyBonusXp = lastDailyBonus,
                        bossBonusXp = lastBossBonus,
                        suddenDeathBonusXp = lastSuddenDeathBonus,
                        adaptiveFinalDifficulty = adaptiveQuizState.tier.label.takeIf {
                            AdaptiveDifficulty.isAdaptive(quizDifficulty)
                        },
                        adaptiveAdjustmentCount = adaptiveQuizState.shiftCount,
                        confidenceSummary = lastConfidenceSummary,
                        progressionReward = lastProgressionReward,
                        rivalGhostResult = lastRivalGhostResult,
                        challengePackResult = lastChallengePackResult,
                        mistakeCount = instantMistakeRematchQuestions(
                            questions,
                            userAnswers,
                        ).size,
                        modeLabel = when (quizMode) {
                            "survival", "survival-done" -> "Survival"
                            SuddenDeath.MODE, SuddenDeath.DONE_MODE -> SuddenDeath.LABEL
                            ConfidenceMode.MODE -> ConfidenceMode.LABEL
                            CategoryClimb.MODE -> CategoryClimb.LABEL
                            ReverseQuiz.MODE -> ReverseQuiz.LABEL
                            "blitz", "blitz-done" -> "Blitz"
                            else -> "Challenge Pack".takeIf { activeChallengePackId != null }
                        },
                        playEntranceSequence =
                            quizCompleteEntranceGate.shouldPlayEntrance(),
                        onEntranceSequenceStarted = {
                            quizCompleteEntranceGate.markEntranceStarted()
                        },
                        onPlayAnother = {
                            when (quizMode) {
                                "survival", "survival-done" ->
                                    startSurvival(homeTopic, quizDifficulty)
                                SuddenDeath.MODE, SuddenDeath.DONE_MODE ->
                                    startSuddenDeath(homeTopic, quizDifficulty)
                                ConfidenceMode.MODE ->
                                    startConfidence(homeTopic, quizDifficulty, questions.size)
                                CategoryClimb.MODE ->
                                    startCategoryClimb(homeTopic, questions.size)
                                ReverseQuiz.MODE ->
                                    startReverseQuiz(homeTopic, quizDifficulty, questions.size)
                                "blitz", "blitz-done" ->
                                    startBlitz(homeTopic, homeDifficultyForMode(
                                        NazoMode.BLITZ,
                                        Difficulty.entries.firstOrNull {
                                            it.label == homeDifficultyName ||
                                                it.name == homeDifficultyName
                                        } ?: Difficulty.MEDIUM,
                                    ).label)
                                else -> ChallengePackCatalog.find(activeChallengePackId)
                                    ?.let(::startChallengePack)
                                    ?: goHome()
                            }
                        },
                        onHomeClick = {
                            clearChallengePack()
                            goHome()
                        },
                        onPracticeMistakes = { startMistakeRematch() },
                        onReviewAnswers = { navigate(Screen.Review) },
                        onSettingsClick = { navigate(Screen.Settings) },
                    )

                    Screen.VersusHandoff -> VersusHandoffScreen(
                        p1Score = versusP1Score,
                        totalQuestions = questions.size,
                        onPlayer2Ready = {
                            restartQuestionClock()
                            replace(Screen.Quiz)
                        },
                    )

                    Screen.VersusResults -> VersusResultsScreen(
                        p1Score = versusP1Score,
                        p2Score = score,
                        totalQuestions = questions.size,
                        topic = homeTopic,
                        difficulty = quizDifficulty,
                        onPlayAgain = {
                            startVersus(homeTopic, quizDifficulty, questions.size)
                        },
                        onReviewAnswers = { navigate(Screen.VersusReview) },
                        onHomeClick = { goHome() },
                    )

                    Screen.VersusReview -> VersusReviewScreen(
                        questions = questions,
                        p1Answers = versusP1Answers,
                        p2Answers = userAnswers,
                        p1Score = versusP1Score,
                        p2Score = score,
                        onBackClick = { goBack() },
                    )

                    Screen.Loading -> LoadingScreen(
                        state = deckLaunchState,
                        // Every retry gets a new logical attempt id. The
                        // coordinator then rejects any late completion from
                        // the failed/cancelled attempt before navigation can run.
                        onRetry = {
                            generationRequest?.let { request ->
                                val retry = request.copy(
                                    isFallback = false,
                                    fallbackFromModel = null,
                                    fallbackCause = null,
                                )
                                generationRequest = retry
                                val attemptId = beginDeckRetry(retry.provider, retry.model)
                                launchGeneration(
                                    req = retry,
                                    attemptId = attemptId,
                                    cause = DeckLaunchCause.Retry,
                                )
                            }
                        },
                        onUseLocal = {
                            generationRequest?.let { request ->
                                runLocal(
                                    topic = request.topic,
                                    difficulty = request.difficulty,
                                    count = request.count,
                                    cause = DeckLaunchCause.Fallback,
                                )
                            }
                        },
                        onCancel = {
                            cancelDeckLaunch()
                            goHome()
                        },
                        onHomeClick = {
                            cancelDeckLaunch()
                            goHome()
                        },
                        onSettingsClick = {
                            cancelDeckLaunch()
                            replace(Screen.Settings)
                        },
                        availableModels = generationRequest?.provider?.let {
                            apiKeyStore.getModels(it)
                        } ?: emptyList(),
                        currentModel = generationRequest?.model ?: "",
                        onChangeModel = { model ->
                            generationRequest?.let { request ->
                                apiKeyStore.saveModel(request.provider, model)
                                val next = request.copy(
                                    model = model,
                                    isFallback = false,
                                    fallbackFromModel = null,
                                    fallbackCause = null,
                                )
                                generationRequest = next
                                val attemptId = beginDeckRetry(next.provider, next.model)
                                launchGeneration(
                                    req = next,
                                    attemptId = attemptId,
                                    cause = DeckLaunchCause.Retry,
                                )
                            }
                        },
                    )

                    Screen.Review -> ReviewAnswersScreen(
                        questions = questions,
                        userAnswers = userAnswers,
                        contextLabel = ChallengePackCatalog.find(activeChallengePackId)?.let {
                            "CURATED PACK • ${it.title}"
                        },
                        onBackClick = { goBack() },
                        onHomeClick = { goHome() },
                    )

                    Screen.GuessingGame -> GuessingPlayScreen(
                        topic = guessTopic,
                        difficultyLabel = guessDifficulty,
                        round = guessRound,
                        progressionTicket = guessProgressionGate.ticket(guessRound),
                        roundTimer = guessRoundTimer,
                        totalRounds = guessTotalRounds,
                        score = guessScore,
                        phase = guessPhase,
                        roundResult = guessRoundResult,
                        timerAssist = timerAssist,
                        revealStyle = guessRevealStyle,
                        autoCrop = guessAutoCrop,
                        onRetryRound = { prepareGuessRound() },
                        onOpenSettings = { navigate(Screen.Settings) },
                        onQuit = {
                            // Bump the token too: a job waiting out the
                            // minimum-preparing dwell would otherwise still
                            // write its error after we have left.
                            guessToken++
                            guessJob?.cancel()
                            clearGuessPrefetch()
                            guessPhase = GuessPhase.Idle
                            activeSessionStore.clear()
                            goHome()
                        },
                        onRoundTimerStarted = {
                            if (guessRoundTimer.phase == GameplayTimerPhase.NOT_STARTED) {
                                guessRoundTimer = GameplayTimerState.running(
                                    durationMs = AccessibilityPolicy.millis(
                                        GuessScoring.durationMsFor(guessDifficulty),
                                        timerAssist,
                                    ),
                                    nowElapsedMs = SystemClock.elapsedRealtime(),
                                )
                            }
                        },
                        onTimerPaused = {
                            guessRoundTimer = guessRoundTimer.pause(SystemClock.elapsedRealtime())
                        },
                        onTimerResumed = {
                            guessRoundTimer = guessRoundTimer.resume(SystemClock.elapsedRealtime())
                        },
                        onRoundComplete = { correct, answerText, remainingMs ->
                            guessRoundComplete(correct, answerText, remainingMs)
                        },
                        onNextRound = { ticket -> guessNext(ticket) },
                    )

                    Screen.GuessingResults -> GuessingResultsScreen(
                        score = guessScore,
                        results = guessResults,
                        topic = guessTopic,
                        difficulty = guessDifficulty,
                        bestPoints = guessPrevBest,
                        isNewRecord = guessNewRecord,
                        progressionReward = lastProgressionReward,
                        onPlayAgain = {
                            goBack()
                            startGuessing(guessTopic, guessDifficulty, guessTotalRounds)
                        },
                        onHomeClick = { goHome() },
                    )
                }
            }

            // Landscape Settings uses a LIST-DETAIL layout: the settings list
            // stays on the left while the chosen sub-screen renders on the
            // right, so switching between sub-screens is one tap instead of
            // back-then-forward. Portrait keeps the normal full-screen push.
            // (settingsDetail / showListDetail are derived next to the
            // navigation state, above — shared with the back handler.)

            // Screens below are re-created when showListDetail flips on
            // rotation; rememberRetained reaches past that swap to the store
            // held at the top of NazoApp, so an open dialog carries over.
            CompositionLocalProvider(
                LocalRetainedStateStore provides retainedState,
                LocalAvatarAnchorRegistry provides avatarAnchorRegistry,
                LocalSettingsScrollState provides settingsPortraitScrollState,
            ) {

            // The Home <-> landscape-Settings switch is a STRUCTURAL change:
            // one branch is a full-screen AnimatedContent, the other a
            // master/detail Row. An `if` between them replaced the whole
            // subtree in a single frame, which read as a hard cut even though
            // both branches animate internally.
            //
            // Wrapping the branch choice in its own AnimatedContent cross-fades
            // the two layout modes. The target is the BOOLEAN, so this only
            // animates when the layout mode actually changes — Home -> Quiz
            // still uses the inner screen transition, and Settings -> a detail
            // screen still uses the detail transition, neither of which is
            // disturbed.
            AnimatedContent(
                targetState = showListDetail,
                transitionSpec = {
                    // Same language and durations as the screen transition, so
                    // the mode switch does not stand out from normal navigation.
                    fadeIn(animationSpec = tween(if (reduceMotion) 90 else 220)) togetherWith
                        fadeOut(animationSpec = tween(if (reduceMotion) 70 else 160))
                },
                label = "layoutModeTransition",
            ) { listDetail ->
                if (listDetail) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = railInset)
                            .then(
                                if (offlineDialogMode != null || showAiMissingDialog) Modifier.blur(16.dp)
                                else Modifier
                            ),
                    ) {
                        // Master: always the settings list. It intentionally
                        // owns a different ScrollState from the full-width
                        // branch because both branches overlap during rotation.
                        Box(modifier = Modifier.weight(0.42f)) {
                            CompositionLocalProvider(
                                LocalSettingsScrollState provides settingsLandscapeScrollState,
                            ) {
                                renderScreen(Screen.Settings)
                            }
                        }
                        // Detail: the selected sub-screen, or a hint when none is.
                        Box(modifier = Modifier.weight(0.58f)) {
                            AnimatedContent(
                                targetState = settingsDetail,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(if (reduceMotion) 90 else 200)) togetherWith
                                        fadeOut(animationSpec = tween(if (reduceMotion) 70 else 140))
                                },
                                label = "settingsDetailTransition",
                            ) { detail ->
                                if (detail == null) {
                                    SettingsDetailPlaceholder()
                                } else {
                                    renderScreen(detail)
                                }
                            }
                        }
                    }
                } else {
                    screenTransition.AnimatedContent(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = railInset)
                            .then(if (offlineDialogMode != null || showAiMissingDialog) Modifier.blur(16.dp) else Modifier)
                            // Content-area width for the avatar overlay's
                            // replicated subtle slide: the same post-padding
                            // width slideInHorizontally uses for its 8% offset.
                            .onGloballyPositioned { coords ->
                                val w = coords.size.width
                                if (w > 0 && w != screensWidthPx) screensWidthPx = w
                            },
                        transitionSpec = {
                            when {
                                predictiveBackTarget != null && targetState == predictiveBackTarget -> {
                                    // Scrub the SAME subtle back transition used by a
                                    // back arrow. The gesture edge only mirrors its
                                    // direction; distance, alpha, easing, and duration
                                    // are shared with ordinary navigation.
                                    subtleScreenNavigationTransform(
                                        direction = -predictiveBackEdgeDirection,
                                        targetZIndex = -1f,
                                        reduceMotion = reduceMotion,
                                    ).using(null)
                                }

                                predictiveBackTarget != null && initialState == predictiveBackTarget -> {
                                    // If Compose flips the segment while cancelling,
                                    // use the exact inverse of that same subtle motion
                                    // so the current screen returns without a style
                                    // switch or full-width retreat.
                                    subtleScreenNavigationTransform(
                                        direction = predictiveBackEdgeDirection,
                                        targetZIndex = 1f,
                                        reduceMotion = reduceMotion,
                                    ).using(null)
                                }

                                else -> {
                                    // Ordinary push/pop: both screens move as stable,
                                    // full-size layers. Disabling AnimatedContent's
                                    // SizeTransform is important here — Profile's
                                    // media may become ready during the overlap, but
                                    // that must never animate container measurement.
                                    val direction = ordinaryNavigationDirection
                                    subtleScreenNavigationTransform(
                                        direction = direction,
                                        targetZIndex = if (direction > 0) 1f else -1f,
                                        reduceMotion = reduceMotion,
                                    ).using(null)
                                }
                            }
                        },
                    ) { screen ->
                        renderScreen(screen)
                    }
                }
            }
            } // CompositionLocalProvider(...)

            // ------------------------------------------------------------
            // Persistent video-avatar overlay: ONE app-level TextureView,
            // positioned over whichever screen's avatar slot is active.
            // Sits above the screens (it draws the circle) and below every
            // dialog/sheet/onboarding block below, so scrims cover it the
            // same way they cover the in-screen slot. Lives in its own small
            // composable so the per-frame transition reads below don't
            // recompose the whole NazoApp root on every animation frame.
            // ------------------------------------------------------------
            AvatarOverlayLayer(
                uri = profilePictureUri,
                registry = avatarAnchorRegistry,
                currentScreen = currentScreen,
                transitionState = screenTransitionState,
                predictiveBackTarget = predictiveBackTarget,
                edgeDirection = predictiveBackEdgeDirection,
                ordinaryDirection = ordinaryNavigationDirection,
                screensWidthPx = screensWidthPx,
                railInset = railInset,
                blurBlocking = offlineDialogMode != null || showAiMissingDialog,
                reduceMotion = reduceMotion,
            )

            // Name the route being uncovered without putting per-frame gesture
            // reads back into this large root composition. Like the avatar
            // overlay, this leaf alone follows the seekable transition fraction.
            PredictiveBackDestinationCueLayer(
                target = predictiveBackTarget,
                gestureInProgress = predictiveBackInProgress,
                transitionState = screenTransitionState,
            )

            // The bottom nav lives OUTSIDE AnimatedContent, for the same reason
            // AmbientBackground does: anything inside gets torn down and rebuilt
            // on every screen change, so its animation state is destroyed.
            //
            // It used to be rendered by HomeScreen and SettingsScreen separately.
            // Those are two DIFFERENT composables that never coexist — switching
            // tabs disposed one and created the other, so animateColorAsState /
            // animateContentSize always started at their target value and the
            // expand/collapse transition could never be seen. One shared instance
            // here survives the swap, so the pill genuinely animates between tabs.
            //
            // Keep the navigation host composed even while its bar is hidden.
            // AnimatedVisibility can then continue or reverse the same motion
            // when fast push/pop navigation changes the target mid-flight.
            val navTarget = nazoNavigationChromeTarget(
                screen = currentScreen,
                landscape = landscape,
                showOnboarding = showOnboarding,
            )
            var retainedNavTab by rememberSaveable { mutableStateOf(NazoTab.Home) }
            LaunchedEffect(navTarget.selectedTab) {
                navTarget.selectedTab?.let { retainedNavTab = it }
            }
            NazoBottomNav(
                selected = navTarget.selectedTab ?: retainedNavTab,
                visible = navTarget.visible,
                reduceMotion = reduceMotion,
                // Hoisted state, NOT a preference read inside the bar, so
                // flipping the Appearance toggle restyles it instantly.
                floating = navBarFloating,
                onHomeClick = { if (currentScreen != Screen.Home) goHome() },
                onSettingsClick = { if (currentScreen != Screen.Settings) navigate(Screen.Settings) },
                modifier = Modifier
                    // Landscape turns the bar into a right-edge rail, so it
                    // anchors to the end rather than the bottom.
                    .align(if (landscape) Alignment.CenterEnd else Alignment.BottomCenter)
                    // Match the blur AnimatedContent gets behind a startup
                    // dialog; the bar used to be inside a screen and so was
                    // blurred with it.
                    .then(
                        if (offlineDialogMode != null || showAiMissingDialog) Modifier.blur(16.dp)
                        else Modifier
                    ),
            )


            // No longer a *startup* popup — the app now drops into offline
            // mode silently. This appears only when the user asks for
            // something online while the network is actually down.
            if (offlineDialogMode != null) {
                OfflineWarningDialog(
                    mode = offlineDialogMode!!,
                    onGoOffline = {
                        offlineMode = true
                        offlineDialogMode = null
                    },
                    onContinue = { offlineDialogMode = null },
                )
            }

            // One-time "What's new" sheet after an update (in-app changelog).
            // Only over Home, never over dialogs/onboarding; dismissing marks
            // the current changelog id as seen.
            if (showWhatsNew && currentScreen == Screen.Home && !showOnboarding) {
                WhatsNewSheet(
                    onDismiss = {
                        whatsNewStore.lastSeenId = CHANGELOG_ID
                        showWhatsNew = false
                    },
                )
            }

            if (showAiMissingDialog) {
                AiMissingDialog(
                    onGoOffline = {
                        offlineMode = true
                        showAiMissingDialog = false
                        pendingQuizRequest?.let { (t, d, c) ->
                            runLocal(t, d, c)
                        }
                        pendingQuizRequest = null
                    },
                )
            }

            localTopicMiss?.let { request ->
                LocalTopicUnavailableDialog(
                    topic = request.topic,
                    onChangeTopic = {
                        localTopicMiss = null
                        cancelDeckLaunch()
                        goHome()
                    },
                    onUseAnyTopic = {
                        localTopicMiss = null
                        quizMode = request.mode
                        if (request.mode == "blitz") {
                            startBlitz(topic = "", difficulty = request.difficulty)
                        } else {
                            runLocal(topic = "", difficulty = request.difficulty, count = request.count)
                        }
                    },
                )
            }

            // Drawn after screens, navigation, media and launch-time dialogs:
            // this is one cover over the one live app tree, never a second app
            // composition. Home only requests it for known local-bank starts.
            pendingQuizLaunch?.let { request ->
                QuizLaunchPortal(
                    requestId = request.id,
                    origin = request.origin,
                    sourceLabel = request.label,
                    motionAllowed = !reduceMotion,
                    onCovered = {
                        quizLaunchDestinationHiddenAt = SystemClock.elapsedRealtime()
                        request.launch()
                    },
                    onFinished = {
                        if (pendingQuizLaunch?.id == request.id) {
                            val hiddenMillis = (
                                SystemClock.elapsedRealtime() - quizLaunchDestinationHiddenAt
                            ).coerceAtLeast(0L)
                            // Local timers start when the destination is built
                            // under the opaque portal. Give that hidden slice
                            // back so every mode begins at its honest full time.
                            if (hiddenMillis > 0L) {
                                if (quizStartedAt > 0L && quizFinishedAt == 0L) {
                                    quizStartedAt += hiddenMillis
                                }
                                questionTimer = questionTimer.extendBy(hiddenMillis)
                                if (quizMode == "blitz") {
                                    blitzTimer = blitzTimer.extendBy(hiddenMillis)
                                }
                            }
                            quizLaunchDestinationHiddenAt = 0L
                            pendingQuizLaunch = null
                        }
                    },
                )
            }

            // Onboarding sits above the app content/dialogs but BELOW the
            // cold-start intro, so the 謎 animation plays over it and fades
            // out to reveal the tour on a true first launch. The tour is also
            // a setup wizard: theme/accent/reveal changes apply LIVE (same
            // state + persistence as AppearanceScreen), a verified provider
            // key refreshes `selectedProvider`, and "Play Now" launches the
            // user's very first game straight from the tour.
            AnimatedVisibility(
                visible = showOnboarding,
                enter = fadeIn(tween(if (reduceMotion) 90 else 180)),
                exit = if (reduceMotion) {
                    fadeOut(tween(90))
                } else {
                    // Let the tour become a rounded foreground card before it
                    // clears Home. Delaying the fade makes the hand-off readable
                    // without turning it into a full-screen theatrical sweep.
                    scaleOut(
                        targetScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 0.42f),
                        animationSpec = tween(340, easing = FastOutSlowInEasing),
                    ) + slideOutVertically(
                        animationSpec = tween(340, easing = FastOutSlowInEasing),
                        targetOffsetY = { -it / 18 },
                    ) + fadeOut(
                        animationSpec = tween(
                            durationMillis = 260,
                            delayMillis = 70,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                },
                label = "onboardingOverlayVisibility",
            ) {
                val exitCorner by transition.animateDp(
                    transitionSpec = {
                        tween(
                            durationMillis = if (reduceMotion) 90 else 300,
                            easing = FastOutSlowInEasing,
                        )
                    },
                    label = "onboardingExitCorner",
                ) { state ->
                    if (state == EnterExitState.Visible || reduceMotion) 0.dp else 30.dp
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            shape = RoundedCornerShape(exitCorner)
                            clip = exitCorner > 0.dp
                        },
                ) {
                    OnboardingScreen(
                        isDark = isDark,
                        themeMode = themeMode,
                        onThemeModeChange = { themeMode = it; themePrefs.mode = it },
                        accentId = accentName,
                        onAccentChange = { accentName = it; themePrefs.accent = it },
                        revealStyle = guessRevealStyle,
                        onRevealStyleChange = {
                            guessRevealStyle = it
                            themePrefs.guessRevealStyle = it
                        },
                        backgroundStyle = backgroundStyle,
                        onBackgroundStyleChange = {
                            backgroundStyle = it
                            themePrefs.backgroundStyle = it
                        },
                        celebrationStyle = celebrationStyle,
                        onCelebrationStyleChange = {
                            celebrationStyle = it
                            themePrefs.celebrationStyle = it
                        },
                        floatingNavBar = navBarFloating,
                        onFloatingNavBarChange = {
                            navBarFloating = it
                            themePrefs.floatingNavBar = it
                        },
                        iconFollowsOsTheme = themePrefs.iconFollowsOsTheme,
                        onIconFollowsOsThemeChange = { enabled ->
                            // Just persist the preference; the actual swap happens silently
                            // when the app is backgrounded (MainActivity.onStop).
                            themePrefs.iconFollowsOsTheme = enabled
                        },
                        soundEnabled = soundEnabled,
                        onSoundEnabledChange = { v ->
                            soundEnabled = v
                            Sounds.setEnabled(context, v)
                        },
                        remindersEnabled = remindersEnabled,
                        onRemindersEnabledChange = { v ->
                            remindersEnabled = v
                            ReminderScheduler.setEnabled(context.applicationContext, v)
                        },
                        forceOffline = offlineMode,
                        onForceOfflineChange = { v ->
                            // The user's choice always wins, even with no network.
                            // Going online while disconnected is allowed on
                            // purpose: the app simply explains itself when an
                            // online action is actually attempted.
                            offlineMode = v
                            if (!v) connectivityProbe++
                        },
                        onProvidersChanged = {
                            selectedProvider = apiKeyStore.getSelectedProvider()
                        },
                        onPlayNow = { mode, topic ->
                            onboardingPrefs.completed = true
                            showOnboarding = false
                            homeTopic = topic
                            if (mode == "GUESSING") {
                                homeMode = NazoMode.GUESSING.name
                                startGuessing(topic, "Medium", 3)
                            } else if (mode == "SURVIVAL") {
                                homeMode = NazoMode.SURVIVAL.name
                                startSurvival(topic, "Medium")
                            } else if (mode == "SUDDEN_DEATH") {
                                homeMode = NazoMode.SUDDEN_DEATH.name
                                startSuddenDeath(topic, "Medium")
                            } else if (mode == "CONFIDENCE") {
                                homeMode = NazoMode.CONFIDENCE.name
                                startConfidence(topic, "Medium", 5)
                            } else if (mode == "BLITZ") {
                                homeMode = NazoMode.BLITZ.name
                                startBlitz(topic, "Medium")
                            } else if (mode == "VERSUS") {
                                homeMode = NazoMode.VERSUS.name
                                startVersus(topic, "Medium", 5)
                            } else {
                                homeMode = NazoMode.QUIZ.name
                                startQuiz(topic, "Medium", 5)
                            }
                        },
                        onFinish = {
                            onboardingPrefs.completed = true
                            showOnboarding = false
                        },
                    )
                }
            }

            // KEEP LAST: the cold-start intro must be the final child of this
            // Box so it draws ON TOP of everything, including the onboarding
            // overlay. It previously sat before the onboarding block, so on a
            // true first launch the (opaque) tour covered it and the splash
            // zoom-through animation played invisibly underneath — the classic
            // "intro only works after setup" bug.
            // Continue the system splash's color: when a custom app icon is active
            // its flat splash color carries into the zoom-through, so there's no
            // color jump between the two. The follow-OS-theme pair passes null and
            // keeps the Sumi Ember bottle-green/forest-black grounds.
            val introIcon = if (themePrefs.iconFollowsOsTheme) null
            else LauncherIconSwitcher.option(appIcon)
            IntroOverlay(
                isDark = isDark,
                backgroundColor = introIcon?.splashColor?.let { Color(it) },
                mark = introIcon?.introMark ?: R.drawable.ic_mark_nazo_silhouette,
                style = introIcon?.introStyle ?: IntroStyle.WARP,
            )
        }
    }
}

/**
 * Small-scope reader for predictive-back progress. Keeping the cue in a leaf
 * means each finger movement redraws only this pill, not the whole app root.
 *
 * A short intent gate separates an ordinary back flick from a gesture someone
 * is holding long enough to inspect. Fast swipes finish before [gatedTarget]
 * exists, so they never compose even a one-frame fill. Once admitted, the
 * gesture scrubs the opening directly, capped by a brief entry ramp so a
 * gesture already far along cannot pop in as a complete pill. On release or
 * cancellation, [exitReveal] retains the last visible frame and walks the same
 * timeline backward instead of dropping the composable on the commit frame.
 */
@Composable
private fun PredictiveBackDestinationCueLayer(
    target: Screen?,
    gestureInProgress: Boolean,
    transitionState: SeekableTransitionState<Screen>,
) {
    val gestureTarget = target.takeIf { gestureInProgress }
    var gatedTarget by remember { mutableStateOf<Screen?>(null) }
    val entryCeiling = remember { Animatable(0f) }
    val exitReveal = remember { Animatable(0f) }
    var retainedTarget by remember { mutableStateOf<Screen?>(null) }

    // A casual flick normally commits before this delay completes. Because the
    // effect is cancelled as soon as the gesture ends, that route never enters
    // the visual state and therefore has nothing to flash during dismissal.
    LaunchedEffect(gestureTarget) {
        gatedTarget = null
        if (gestureTarget != null) {
            delay(PredictiveBackCueIntentGateMs.toLong())
            // Reset before publishing the target. Otherwise a new gesture could
            // inherit the previous gesture's fully-open entry ceiling for one
            // composition and recreate the exact flash this gate prevents.
            entryCeiling.snapTo(0f)
            gatedTarget = gestureTarget
        }
    }

    LaunchedEffect(gatedTarget) {
        val destination = gatedTarget
        if (destination != null) {
            retainedTarget = destination
            val entryJob = launch {
                entryCeiling.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = PredictiveBackCueEntryDurationMs,
                        easing = LinearEasing,
                    ),
                )
            }
            try {
                // `minOf` preserves gesture scrubbing after the ramp catches
                // up, while rate-limiting the first visible frame to a dot.
                snapshotFlow {
                    predictiveBackCueVisibleReveal(
                        progress = transitionState.fraction,
                        entryCeiling = entryCeiling.value,
                    )
                }.collect { exitReveal.snapTo(it) }
            } finally {
                entryJob.cancel()
            }
        } else if (retainedTarget != null) {
            exitReveal.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = PredictiveBackCueExitDurationMs,
                    easing = LinearEasing,
                ),
            )
            retainedTarget = null
        }
    }

    val activeCue = gatedTarget?.let { destination ->
        predictiveBackDestinationCueForReveal(
            target = destination,
            reveal = predictiveBackCueVisibleReveal(
                progress = transitionState.fraction,
                entryCeiling = entryCeiling.value,
            ),
        )
    }
    val cue = activeCue ?: retainedTarget?.let { destination ->
        predictiveBackDestinationCueForReveal(
            target = destination,
            reveal = exitReveal.value,
        )
    } ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 12.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        PredictiveBackDestinationCuePill(cue)
    }
}

/**
 * Clips a full-size, unscaled label through a shell whose measured width and
 * height expand from a 12 dp circle. Avoiding a scale transform on the text is
 * what makes the letters look revealed rather than horizontally squashed.
 */
@Composable
private fun PredictiveBackDestinationCuePill(
    cue: PredictiveBackDestinationCue,
) {
    val shape = RoundedCornerShape(50.dp)
    val collapsedDiameter = 12.dp
    val horizontalPadding = 16.dp
    val verticalPadding = 9.dp
    Layout(
        content = {
            Text(
                text = cue.label,
                modifier = Modifier.graphicsLayer { alpha = cue.labelAlpha },
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false,
            )
        },
        modifier = Modifier
            .graphicsLayer {
                alpha = cue.shellAlpha
                scaleX = cue.scale
                scaleY = cue.scale
                this.shape = shape
                clip = true
            }
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = shape,
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                shape = shape,
            ),
    ) { measurables, constraints ->
        val text = measurables.single().measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val collapsedPx = collapsedDiameter.roundToPx()
        val expandedWidth = text.width + (horizontalPadding.roundToPx() * 2)
        val expandedHeight = text.height + (verticalPadding.roundToPx() * 2)
        val width = (
            collapsedPx + ((expandedWidth - collapsedPx) * cue.expansion)
        ).roundToInt().coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (
            collapsedPx + ((expandedHeight - collapsedPx) * cue.expansion)
        ).roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            text.placeRelative(
                x = (width - text.width) / 2,
                y = (height - text.height) / 2,
            )
        }
    }
}

/**
 * Small-scope reader for the screen transition, feeding the persistent
 * video-avatar overlay. Kept separate from [NazoApp] so the per-frame
 * `fraction` read invalidates only this leaf instead of the whole root
 * composition during navigation and predictive-back gestures.
 *
 * The transform it computes mirrors the screen `transitionSpec` above
 * (co-located rule: change one, change the other — the unit tests in
 * AvatarOverlayTest are the tripwire).
 */
@Composable
private fun AvatarOverlayLayer(
    uri: String?,
    registry: AvatarAnchorRegistry,
    currentScreen: Screen,
    transitionState: SeekableTransitionState<Screen>,
    predictiveBackTarget: Screen?,
    edgeDirection: Int,
    ordinaryDirection: Int,
    screensWidthPx: Int,
    railInset: Dp,
    blurBlocking: Boolean,
    reduceMotion: Boolean,
) {
    val transitioning = transitionState.currentState != transitionState.targetState
    val winner = resolveAvatarWinnerScreen(
        currentScreen = currentScreen,
        currentState = transitionState.currentState,
        targetState = transitionState.targetState,
        predictiveTarget = predictiveBackTarget,
    )
    val transform = avatarOverlayTransform(
        fraction = transitionState.fraction,
        transitioning = transitioning,
        predictiveTargetPresent = predictiveBackTarget != null,
        targetIsPredictive = predictiveBackTarget != null &&
            transitionState.targetState == predictiveBackTarget,
        initialIsPredictive = predictiveBackTarget != null &&
            transitionState.currentState == predictiveBackTarget,
        winnerIsTarget = winner == transitionState.targetState,
        edgeDirection = edgeDirection,
        ordinaryDirection = ordinaryDirection,
        containerWidth = screensWidthPx.toFloat(),
        slideFraction = screenNavigationSlideFraction(reduceMotion),
    )
    PersistentAvatarVideo(
        uri = uri,
        registry = registry,
        winnerId = when (winner) {
            Screen.Home -> AvatarAnchorId.Home
            Screen.Profile -> AvatarAnchorId.Profile
            else -> null
        },
        alpha = transform.alpha,
        slideX = transform.slideX,
        railInset = railInset,
        blurBlocking = blurBlocking,
    )
}

internal fun instantMistakeRematchQuestions(
    questions: List<Question>,
    answers: List<String?>,
): List<Question> = questions.asSequence()
    .zip(answers.asSequence())
    .filter { (question, answer) -> answer != question.correctAnswer }
    .map { (question, _) -> question }
    .distinctBy(Question::identity)
    .toList()

internal fun quizElapsedMillis(
    startedAt: Long,
    finishedAt: Long,
    elapsedBeforeStartMs: Long = 0L,
): Long {
    if (startedAt <= 0L || finishedAt <= 0L) return 0L
    // The live span comes from elapsedRealtime(), not currentTimeMillis(). A
    // restored process contributes its checkpointed prefix separately, so a
    // reboot/process restart cannot make an AI quiz's result clock restart.
    return elapsedBeforeStartMs.coerceAtLeast(0L) +
        (finishedAt - startedAt).coerceAtLeast(0L)
}

internal fun formatQuizElapsed(
    startedAt: Long,
    finishedAt: Long,
    elapsedBeforeStartMs: Long = 0L,
): String {
    val secs = (
        quizElapsedMillis(startedAt, finishedAt, elapsedBeforeStartMs) / 1000L
    ).toInt()
    return "${secs / 60}m ${secs % 60}s"
}



/**
 * A fully built guessing round produced by the next-round prefetch (the
 * background job that runs while the previous round is in play): the AI
 * payload plus its resolved image URL, ready to hand straight to
 * [GuessPhase.Playing] the moment the player taps "Next Round" — or
 * immediately, when the prefetch finishes right after the tap.
 */
private data class PrefetchedGuessRound(
    val round: Int,
    val payload: GuessPayload,
    val url: String?,
)
