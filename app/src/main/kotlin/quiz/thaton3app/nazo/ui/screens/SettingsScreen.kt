package quiz.thaton3app.nazo.ui.screens

import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.SettingsSpotlightRequest
import quiz.thaton3app.nazo.ui.components.settingsSearchSpotlight
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.theme.*

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.delay

enum class SettingsSearchRoute {
    Settings,
    AiProvider,
    Appearance,
    Accessibility,
    AppUpdates,
    BackupRestore,
}

internal object SettingsSearchIds {
    const val OfflineMode = "settings.offline"
    const val DailyReminder = "settings.reminder"
    const val AppUpdates = "updates.overview"
    const val UpdateFrequency = "updates.frequency"
    const val PrereleaseUpdates = "updates.prerelease"
    const val GeminiProvider = "provider.gemini"
    const val OpenRouterProvider = "provider.openrouter"
    const val OpenCodeProvider = "provider.opencode"
    const val ThemeMode = "appearance.theme"
    const val AccentColor = "appearance.accent"
    const val ProfileTitle = "appearance.profile_title"
    const val SystemAppIcon = "appearance.app_icon_system"
    const val AppIcon = "appearance.app_icon"
    const val BackgroundEffects = "appearance.background"
    const val VictoryConfetti = "appearance.confetti"
    const val GenerateSpark = "appearance.spark"
    const val FloatingNavigation = "appearance.floating_nav"
    const val MysteryRevealStyle = "appearance.reveal_style"
    const val AutoCrop = "appearance.auto_crop"
    const val ClassicHome = "accessibility.classic_home"
    const val HighContrast = "accessibility.high_contrast"
    const val TextSize = "accessibility.text_size"
    const val ReduceMotion = "accessibility.reduce_motion"
    const val TimerAssist = "accessibility.timer_assist"
    const val HapticFeedback = "accessibility.haptics"
    const val SoundEffects = "accessibility.sound_effects"
    const val SoundStyle = "accessibility.sound_style"
    const val CreateBackup = "backup.create"
    const val RestoreData = "backup.restore"
    const val RestoreAutoBackup = "backup.restore_auto"
    const val AutoBackupFrequency = "backup.frequency"
    const val BackupLocation = "backup.location"
}

data class SettingsSearchEntry(
    val id: String,
    val route: SettingsSearchRoute,
    val title: String,
    val breadcrumb: String,
    val subtitle: String,
    val aliases: Set<String> = emptySet(),
) {
    internal val searchableTokens: Set<String> = buildString {
        append(title)
        append(' ')
        append(breadcrumb)
        append(' ')
        append(subtitle)
        aliases.forEach {
            append(' ')
            append(it)
        }
    }
        .lowercase(Locale.ROOT)
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter(String::isNotBlank)
        .toSet()
}

private fun searchEntry(
    id: String,
    route: SettingsSearchRoute,
    title: String,
    section: String,
    subtitle: String,
    vararg aliases: String,
): SettingsSearchEntry = SettingsSearchEntry(
    id = id,
    route = route,
    title = title,
    breadcrumb = "Settings › ${when (route) {
        SettingsSearchRoute.Settings -> section
        SettingsSearchRoute.AiProvider -> "AI & Model Configuration › $section"
        SettingsSearchRoute.Appearance -> "Appearance › $section"
        SettingsSearchRoute.Accessibility -> "Accessibility studio › $section"
        SettingsSearchRoute.AppUpdates -> "App updates › $section"
        SettingsSearchRoute.BackupRestore -> "Backup & Restore › $section"
    }}",
    subtitle = subtitle,
    aliases = aliases.toSet(),
)

internal val settingsSearchCatalog: List<SettingsSearchEntry> = listOf(
    searchEntry(
        SettingsSearchIds.OfflineMode, SettingsSearchRoute.Settings,
        "Offline mode", "Play & services", "Use the local question library without API calls.",
        "local questions", "no network", "connection",
    ),
    searchEntry(
        SettingsSearchIds.DailyReminder, SettingsSearchRoute.Settings,
        "Daily reminder", "Play & services", "An evening notification for an unplayed Daily Challenge.",
        "notification", "nudge", "daily challenge",
    ),
    searchEntry(
        SettingsSearchIds.AppUpdates, SettingsSearchRoute.AppUpdates,
        "App updates", "Overview", "Check for releases, download updates, and manage update preferences.",
        "update app", "new version", "download update", "github release",
    ),
    searchEntry(
        SettingsSearchIds.UpdateFrequency, SettingsSearchRoute.AppUpdates,
        "Automatic update checks", "Preferences", "Choose a built-in or custom background check schedule.",
        "frequency", "schedule", "interval", "custom timer",
    ),
    searchEntry(
        SettingsSearchIds.PrereleaseUpdates, SettingsSearchRoute.AppUpdates,
        "Pre-release updates", "Preferences", "Include beta and release-candidate versions.",
        "beta", "release candidate", "early builds",
    ),
    searchEntry(
        SettingsSearchIds.GeminiProvider, SettingsSearchRoute.AiProvider,
        "Google Gemini API key & model", "Google Gemini",
        "Configure the key, choose a model, or fetch the available model list.",
        "provider", "api", "gemini", "generation", "online model",
    ),
    searchEntry(
        SettingsSearchIds.OpenRouterProvider, SettingsSearchRoute.AiProvider,
        "OpenRouter API key & model", "OpenRouter",
        "Configure the key, choose a model, or fetch the available model list.",
        "provider", "api", "open router", "generation", "online model",
    ),
    searchEntry(
        SettingsSearchIds.OpenCodeProvider, SettingsSearchRoute.AiProvider,
        "OpenCode Zen API key & model", "OpenCode Zen",
        "Configure the key, choose a model, or fetch the available model list.",
        "provider", "api", "opencode", "open code", "generation", "online model",
    ),
    searchEntry(
        SettingsSearchIds.ThemeMode, SettingsSearchRoute.Appearance,
        "Theme mode", "Theme mode", "Follow the system or choose Light or Dark.",
        "theme", "light mode", "dark mode", "system default",
    ),
    searchEntry(
        SettingsSearchIds.AccentColor, SettingsSearchRoute.Appearance,
        "Accent color", "Color accents", "Choose a built-in palette or mix custom hex colors for canvas, cards, controls, text, success, and error states.",
        "accent", "palette", "colour", "green", "mint", "custom color", "hex", "paint",
    ),
    searchEntry(
        SettingsSearchIds.ProfileTitle, SettingsSearchRoute.Appearance,
        "Profile title", "Profile title", "Equip a title unlocked by your player level.",
        "level title", "equipped title",
    ),
    searchEntry(
        SettingsSearchIds.SystemAppIcon, SettingsSearchRoute.Appearance,
        "Match icon to system theme", "App icon", "Switch between the light and dark launcher icon automatically.",
        "automatic icon", "follow device theme", "system icon",
    ),
    searchEntry(
        SettingsSearchIds.AppIcon, SettingsSearchRoute.Appearance,
        "Custom app icon", "App icon", "Choose Nazo's launcher icon from the available variants.",
        "launcher icon", "home screen icon", "app icon",
    ),
    searchEntry(
        SettingsSearchIds.BackgroundEffects, SettingsSearchRoute.Appearance,
        "Background effects", "Ambient background", "Choose animated shapes, stars, Sakura petals, snowfall, distant lightning, or a still background.",
        "particles", "ambient", "constellation", "sakura rain", "cherry blossom", "snow", "storm", "thunder", "lightning", "orbs", "digital rain",
    ),
    searchEntry(
        SettingsSearchIds.VictoryConfetti, SettingsSearchRoute.Appearance,
        "Victory confetti", "Celebrations", "Choose the end-of-game particle and motion preset.",
        "celebration", "results animation", "confetti", "ribbons", "dots", "diamonds", "star sparks",
    ),
    searchEntry(
        SettingsSearchIds.GenerateSpark, SettingsSearchRoute.Appearance,
        "Generate button spark", "Celebrations", "Choose the effect played when Generate is tapped.",
        "sparkle", "twinkle", "generate animation",
    ),
    searchEntry(
        SettingsSearchIds.FloatingNavigation, SettingsSearchRoute.Appearance,
        "Floating navigation bar", "Layout", "Let the background show around the elevated navigation pill.",
        "bottom navigation", "nav bar", "navigation layout",
    ),
    searchEntry(
        SettingsSearchIds.MysteryRevealStyle, SettingsSearchRoute.Appearance,
        "Mystery image reveal style", "Guessing game", "Choose Blur or Pixelate for mystery images.",
        "blur", "pixelate", "guess reveal",
    ),
    searchEntry(
        SettingsSearchIds.AutoCrop, SettingsSearchRoute.Appearance,
        "Auto-crop mystery images", "Guessing game", "Reframe mystery images around the character.",
        "crop", "face", "guessing image",
    ),
    searchEntry(
        SettingsSearchIds.ClassicHome, SettingsSearchRoute.Accessibility,
        "Classic Home layout", "Layout", "Restore the familiar scrolling Home layout.",
        "old home", "home screen layout",
    ),
    searchEntry(
        SettingsSearchIds.HighContrast, SettingsSearchRoute.Accessibility,
        "High contrast", "Vision", "Raise text and control contrast where the palette allows.",
        "contrast", "visibility", "readability",
    ),
    searchEntry(
        SettingsSearchIds.TextSize, SettingsSearchRoute.Accessibility,
        "Text size", "Vision", "Add a Nazo text-size adjustment on top of Android's font size.",
        "large text", "font size", "extra large",
    ),
    searchEntry(
        SettingsSearchIds.ReduceMotion, SettingsSearchRoute.Accessibility,
        "Reduce motion", "Motion", "Remove decorative movement and shorten animated navigation.",
        "remove animations", "animation", "motion sensitivity",
    ),
    searchEntry(
        SettingsSearchIds.TimerAssist, SettingsSearchRoute.Accessibility,
        "Timer assist", "Timing", "Give timed question modes and Guessing more answer time.",
        "timer", "more time", "relaxed timer",
    ),
    searchEntry(
        SettingsSearchIds.HapticFeedback, SettingsSearchRoute.Accessibility,
        "Haptic feedback", "Feedback", "Vibration for taps, answers, and countdown warnings.",
        "haptic", "vibration", "vibrate", "touch feedback",
    ),
    searchEntry(
        SettingsSearchIds.SoundEffects, SettingsSearchRoute.Accessibility,
        "Sound effects", "Feedback", "Audio cues for answers, results, and new records.",
        "sound", "audio", "mute", "answer sounds",
    ),
    searchEntry(
        SettingsSearchIds.SoundStyle, SettingsSearchRoute.Accessibility,
        "Sound style", "Feedback", "Choose and preview the sound-effect theme.",
        "sound theme", "audio style", "preview sounds",
    ),
    searchEntry(
        SettingsSearchIds.CreateBackup, SettingsSearchRoute.BackupRestore,
        "Create local backup", "Manual backup", "Export Nazo data as a JSON file.",
        "backup", "export", "save data", "transfer",
    ),
    searchEntry(
        SettingsSearchIds.RestoreData, SettingsSearchRoute.BackupRestore,
        "Restore data", "Manual backup", "Import a Nazo backup file from this device.",
        "restore", "import", "backup file", "history",
    ),
    searchEntry(
        SettingsSearchIds.RestoreAutoBackup, SettingsSearchRoute.BackupRestore,
        "Restore from auto-backup", "Manual backup", "Use the last automatic backup on this device.",
        "automatic restore", "recovery",
    ),
    searchEntry(
        SettingsSearchIds.AutoBackupFrequency, SettingsSearchRoute.BackupRestore,
        "Auto-backup frequency", "Automation", "Choose how often automatic backups are generated.",
        "backup schedule", "daily backup", "weekly backup",
    ),
    searchEntry(
        SettingsSearchIds.BackupLocation, SettingsSearchRoute.BackupRestore,
        "Backup location", "Automation", "Show where automatic backups are saved.",
        "backup folder", "file location", "path",
    ),
)

internal fun settingsSearchResults(query: String): List<SettingsSearchEntry> {
    val terms = query.trim()
        .lowercase(Locale.ROOT)
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter(String::isNotBlank)
    if (terms.isEmpty()) return emptyList()
    return settingsSearchCatalog.filter { entry ->
        terms.all { term ->
            entry.searchableTokens.any { searchableToken ->
                searchableToken.startsWith(term)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    scrollState: ScrollState = rememberScrollState(),
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onOpenAiProvider: () -> Unit = {},
    onOpenStatistics: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenAccessibility: () -> Unit = {},
    onOpenBackupRestore: () -> Unit = {},
    onOpenAppUpdates: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    forceOffline: Boolean = false,
    onForceOfflineChange: (Boolean) -> Unit = {},
    remindersEnabled: Boolean = false,
    onRemindersEnabledChange: (Boolean) -> Unit = {},
    spotlightRequest: SettingsSpotlightRequest? = null,
    onOpenSearchResult: (SettingsSearchEntry) -> Unit = {},
) {
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(searchQuery) { settingsSearchResults(searchQuery) }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* The worker independently checks permission before posting. */ }
    val changeReminderSetting: (Boolean) -> Unit = { enabled ->
        if (
            enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        onRemindersEnabledChange(enabled)
    }
    fun closeSearch() {
        focusManager.clearFocus(force = true)
        keyboard?.hide()
        searchActive = false
        searchQuery = ""
    }
    BackHandler(enabled = searchActive) { closeSearch() }

    // Box (not Column) so the content can scroll UNDER the bottom nav, which is
    // drawn by NazoApp on top of this screen. The bottom padding below reserves
    // room for it so the last row is always reachable.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                // Portrait reserves room for the overlaid bottom nav bar.
                // Landscape moves that bar to a RIGHT-EDGE RAIL, so the same
                // 96.dp became dead space and the INFO section could be
                // scrolled up into the middle of the screen. A small inset is
                // all landscape needs.
                .padding(bottom = if (isLandscape()) 16.dp else 96.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            
            SettingsHeader(
                searchActive = searchActive,
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onOpenSearch = { searchActive = true },
                onCloseSearch = ::closeSearch,
                onBackClick = onBackClick,
            )

            Spacer(Modifier.height(24.dp))
            if (searchActive && searchQuery.isNotBlank()) {
                SettingsSearchResults(
                    query = searchQuery,
                    results = searchResults,
                    onResultClick = { result ->
                        closeSearch()
                        onOpenSearchResult(result)
                    },
                )
                Spacer(Modifier.height(32.dp))
                return@Column
            }

            // The root screen uses two strong groups instead of five sparse
            // one-row sections. This keeps the same controls and destinations,
            // but presents them with the shared divided-table vocabulary used
            // by the rest of Nazo's settings surfaces.
            SectionLabel("PLAY & SERVICES")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Filled.VpnKey,
                    title = "AI provider & API keys",
                    subtitle = "Providers, API keys, and model settings",
                    onClick = onOpenAiProvider,
                )
                RowDivider()
                SettingsSwitchRow(
                    icon = Icons.Filled.SignalWifiOff,
                    title = "Offline mode",
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.OfflineMode,
                        spotlightRequest,
                    ),
                    subtitle = "Use built-in questions without API calls",
                    checked = forceOffline,
                    onCheckedChange = onForceOfflineChange,
                )
                RowDivider()
                // Enabling the daily reminder needs POST_NOTIFICATIONS on Android 13+.
                // The toggle turns on either way; the worker independently re-checks the
                // permission before posting, so a later grant/revoke just works.
                SettingsSwitchRow(
                    icon = Icons.Filled.Notifications,
                    title = "Daily reminder",
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.DailyReminder,
                        spotlightRequest,
                    ),
                    subtitle = "Evening nudge for an unplayed Daily Challenge",
                    checked = remindersEnabled,
                    onCheckedChange = changeReminderSetting,
                )
            }

            Spacer(Modifier.height(24.dp))

            SectionLabel("APP & DATA")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    title = "Appearance",
                    subtitle = "Themes, palettes, effects, icons, and layout",
                    onClick = onOpenAppearance,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.AccessibilityNew,
                    title = "Accessibility studio",
                    subtitle = "Motion, contrast, text, timers, haptics, and sound",
                    onClick = onOpenAccessibility,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.BarChart,
                    title = "Statistics",
                    subtitle = "Accuracy, streaks, mastery, records, and progress",
                    onClick = onOpenStatistics,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.Backup,
                    title = "Backup & Restore",
                    subtitle = "Export, restore, and automate local backups",
                    onClick = onOpenBackupRestore,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.SystemUpdateAlt,
                    title = "App updates",
                    subtitle = "Check, install, and schedule new versions",
                    onClick = onOpenAppUpdates,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = "About",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}, licenses, credits, and project details",
                    onClick = onOpenAbout,
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }

}

@Composable
private fun SettingsSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        delay(140L)
        focusRequester.requestFocus()
        keyboard?.show()
    }
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = NazoTextPrimary,
            fontWeight = FontWeight.Medium,
        ),
        placeholder = {
            Text(
                text = "Search settings",
                color = NazoTextSecondary,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = NazoPrimary,
            )
        },
        trailingIcon = {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close settings search",
                    tint = NazoTextSecondary,
                )
            }
        },
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = NazoSurface,
            unfocusedContainerColor = NazoSurface,
            focusedBorderColor = NazoPrimary,
            unfocusedBorderColor = NazoTextSecondary.copy(alpha = 0.18f),
            cursorColor = NazoPrimary,
        ),
    )
}

@Composable
private fun SettingsSearchResults(
    query: String,
    results: List<SettingsSearchEntry>,
    onResultClick: (SettingsSearchEntry) -> Unit,
) {
    SectionLabel(
        if (results.isEmpty()) "NO MATCHES" else {
            "${results.size} ${if (results.size == 1) "RESULT" else "RESULTS"}"
        },
    )
    Spacer(Modifier.height(8.dp))
    if (results.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(NazoSurface)
                .border(
                    1.dp,
                    NazoTextSecondary.copy(alpha = 0.08f),
                    RoundedCornerShape(24.dp),
                )
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = NazoTextSecondary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No setting matches “${query.trim()}”",
                style = MaterialTheme.typography.titleMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Try haptic feedback, dark mode, API key, or backup frequency.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
        }
        return
    }

    SettingsCard {
        results.forEachIndexed { index, entry ->
            if (index > 0) RowDivider()
            SettingsSearchResultRow(
                entry = entry,
                onClick = { onResultClick(entry) },
            )
        }
    }
}

@Composable
private fun SettingsSearchResultRow(
    entry: SettingsSearchEntry,
    onClick: () -> Unit,
) {
    val interactionSource = remember(entry.id) { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NazoPillUnselected),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = settingsSearchIcon(entry.route),
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = entry.breadcrumb,
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = NazoTextSecondary.copy(alpha = 0.55f),
        )
    }
}

private fun settingsSearchIcon(route: SettingsSearchRoute): ImageVector = when (route) {
    SettingsSearchRoute.Settings -> Icons.Filled.Settings
    SettingsSearchRoute.AiProvider -> Icons.Filled.VpnKey
    SettingsSearchRoute.Appearance -> Icons.Filled.Palette
    SettingsSearchRoute.Accessibility -> Icons.Filled.AccessibilityNew
    SettingsSearchRoute.AppUpdates -> Icons.Filled.SystemUpdateAlt
    SettingsSearchRoute.BackupRestore -> Icons.Filled.Backup
}

@Composable
private fun SettingsHeader(
    searchActive: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onBackClick: () -> Unit,
) {
    val reduceMotion = rememberSystemReduceMotion()
    AnimatedContent(
        targetState = searchActive,
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = {
            val duration = if (reduceMotion) 0 else 220
            val exitFadeDuration = if (reduceMotion) 0 else 110
            val exitSizeDuration = if (reduceMotion) 0 else 150
            val transform = if (targetState) {
                (fadeIn(tween(duration)) + expandHorizontally(
                    animationSpec = tween(duration, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.End,
                )) togetherWith
                    (fadeOut(tween(exitFadeDuration)) + shrinkHorizontally(
                        animationSpec = tween(exitSizeDuration),
                        shrinkTowards = Alignment.Start,
                    ))
            } else {
                (fadeIn(tween(duration)) + expandHorizontally(
                    animationSpec = tween(duration, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Start,
                )) togetherWith
                    (fadeOut(tween(exitFadeDuration)) + shrinkHorizontally(
                        animationSpec = tween(exitSizeDuration),
                        shrinkTowards = Alignment.End,
                    ))
            }
            transform.using(SizeTransform(clip = false))
        },
        label = "settingsSearchHeader",
    ) { searching ->
        if (searching) {
            SettingsSearchField(
                query = query,
                onQueryChange = onQueryChange,
                onClose = onCloseSearch,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                val backShape = rememberNazoPillCornerMorphShape(
                    interactionSource = backInteraction,
                    pressedCornerPercent = 28f,
                )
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
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                val searchInteraction = remember { MutableInteractionSource() }
                val searchShape = rememberNazoPillCornerMorphShape(
                    interactionSource = searchInteraction,
                    pressedCornerPercent = 28f,
                )
                IconButton(
                    onClick = onOpenSearch,
                    interactionSource = searchInteraction,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(searchShape)
                        .background(NazoSurface, searchShape),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search settings",
                        tint = NazoTextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text, 
        style = MaterialTheme.typography.labelSmall, 
        color = NazoPrimary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 12.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
        content = content,
    )
}

@Composable
private fun RowDivider() {
    // One divider style across the settings screens (also used by the AI
    // provider list). A NazoBackground "etched" line was 1.21:1 against the
    // dark card — invisible in the dark theme.
    HorizontalDivider(
        color = NazoTextSecondary.copy(alpha = 0.12f),
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NazoPillUnselected),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = NazoPrimary, 
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle, 
                style = MaterialTheme.typography.bodyMedium, 
                color = NazoTextSecondary,
                lineHeight = 18.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = NazoTextSecondary.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val trigger: (Boolean) -> Unit = { value ->
        Haptics.soft(context)
        onCheckedChange(value)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = indication,
                onValueChange = trigger,
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(NazoPillUnselected),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = NazoPrimary, 
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle, 
                style = MaterialTheme.typography.bodyMedium, 
                color = NazoTextSecondary,
                lineHeight = 18.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        // The whole row owns the switch semantics and touch target; keeping the
        // visual Switch passive avoids nested controls firing twice.
        Switch(checked = checked, onCheckedChange = null)
    }
}

