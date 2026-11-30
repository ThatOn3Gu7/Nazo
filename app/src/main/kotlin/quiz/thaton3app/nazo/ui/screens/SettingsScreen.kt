package quiz.thaton3app.nazo.ui.screens

import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.theme.*

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

internal enum class SettingsSearchTarget {
    AiProvider,
    OfflineMode,
    DailyReminder,
    Statistics,
    Appearance,
    Accessibility,
    BackupRestore,
    About,
}

internal data class SettingsSearchEntry(
    val target: SettingsSearchTarget,
    val section: String,
    val title: String,
    val subtitle: String,
    val aliases: Set<String> = emptySet(),
) {
    internal val searchableText: String = buildString {
        append(section)
        append(' ')
        append(title)
        append(' ')
        append(subtitle)
        aliases.forEach {
            append(' ')
            append(it)
        }
    }.lowercase(Locale.ROOT)
}

internal val settingsSearchCatalog: List<SettingsSearchEntry> = listOf(
    SettingsSearchEntry(
        target = SettingsSearchTarget.AiProvider,
        section = "AI & Engine",
        title = "AI Provider & API Keys",
        subtitle = "Gemini, OpenRouter, OpenCode, provider keys, and model settings",
        aliases = setOf("api", "model", "generation", "online provider"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.OfflineMode,
        section = "Mode",
        title = "Offline mode",
        subtitle = "Use the local question library without API calls",
        aliases = setOf("local questions", "no network", "connection"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.DailyReminder,
        section = "Reminders",
        title = "Daily reminder",
        subtitle = "Evening notification for an unplayed Daily Challenge",
        aliases = setOf("notification", "nudge", "daily challenge"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.Statistics,
        section = "General",
        title = "Statistics",
        subtitle = "Questions answered, accuracy, streaks, and learning insights",
        aliases = setOf("stats", "history", "mastery", "weekly recap"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.Appearance,
        section = "General",
        title = "Appearance",
        subtitle = "Theme, light and dark mode, accent colors, and visual style",
        aliases = setOf("green", "palette", "colour", "system theme"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.Accessibility,
        section = "General",
        title = "Accessibility studio",
        subtitle = "Sound, haptics, motion, contrast, text size, timers, and controls",
        aliases = setOf(
            "audio", "sound effects", "sound style", "vibration", "reduce motion",
            "large text", "talkback", "timer assist", "classic home",
        ),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.BackupRestore,
        section = "General",
        title = "Backup & Restore",
        subtitle = "Export or import quiz history and custom settings",
        aliases = setOf("backup", "restore", "transfer", "file", "save data"),
    ),
    SettingsSearchEntry(
        target = SettingsSearchTarget.About,
        section = "Info",
        title = "About",
        subtitle = "App version, changelog, licenses, and credits",
        aliases = setOf("information", "open source", "privacy"),
    ),
)

internal fun settingsSearchResults(query: String): List<SettingsSearchEntry> {
    val terms = query.trim()
        .lowercase(Locale.ROOT)
        .split(Regex("\\s+"))
        .filter(String::isNotBlank)
    if (terms.isEmpty()) return emptyList()
    return settingsSearchCatalog.filter { entry ->
        terms.all { term -> entry.searchableText.contains(term) }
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
    onOpenAbout: () -> Unit = {},
    forceOffline: Boolean = false,
    onForceOfflineChange: (Boolean) -> Unit = {},
    remindersEnabled: Boolean = false,
    onRemindersEnabledChange: (Boolean) -> Unit = {},
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(searchQuery) { settingsSearchResults(searchQuery) }
    val context = LocalContext.current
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
    val openSearchTarget: (SettingsSearchTarget) -> Unit = { target ->
        when (target) {
            SettingsSearchTarget.AiProvider -> onOpenAiProvider()
            SettingsSearchTarget.Statistics -> onOpenStatistics()
            SettingsSearchTarget.Appearance -> onOpenAppearance()
            SettingsSearchTarget.Accessibility -> onOpenAccessibility()
            SettingsSearchTarget.BackupRestore -> onOpenBackupRestore()
            SettingsSearchTarget.About -> onOpenAbout()
            SettingsSearchTarget.OfflineMode,
            SettingsSearchTarget.DailyReminder -> Unit
        }
    }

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
                onBackClick = onBackClick,
            )

            Spacer(Modifier.height(18.dp))
            SettingsSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onClear = { searchQuery = "" },
            )

            Spacer(Modifier.height(24.dp))
            if (searchQuery.isNotBlank()) {
                SettingsSearchResults(
                    query = searchQuery,
                    results = searchResults,
                    forceOffline = forceOffline,
                    onForceOfflineChange = onForceOfflineChange,
                    remindersEnabled = remindersEnabled,
                    onRemindersEnabledChange = changeReminderSetting,
                    onOpenTarget = openSearchTarget,
                )
                Spacer(Modifier.height(32.dp))
                return@Column
            }

            SectionLabel("AI & ENGINE")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Filled.VpnKey,
                    title = "AI Provider & API Keys",
                    subtitle = "Configure Gemini, OpenRouter, OpenCode, and model settings",
                    onClick = onOpenAiProvider,
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            SectionLabel("MODE")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsSwitchRow(
                    icon = Icons.Filled.SignalWifiOff,
                    title = "Offline mode",
                    subtitle = "Use the local question library only — no API calls",
                    checked = forceOffline,
                    onCheckedChange = onForceOfflineChange,
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            SectionLabel("REMINDERS")
            Spacer(Modifier.height(8.dp))
            // Enabling the daily reminder needs POST_NOTIFICATIONS on Android 13+.
            // The toggle turns on either way; the worker independently re-checks the
            // permission before posting, so a later grant/revoke just works.
            SettingsCard {
                SettingsSwitchRow(
                    icon = Icons.Filled.Notifications,
                    title = "Daily reminder",
                    subtitle = "One evening nudge when today's challenge is unplayed",
                    checked = remindersEnabled,
                    onCheckedChange = changeReminderSetting,
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            SectionLabel("GENERAL")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Filled.BarChart,
                    title = "Statistics",
                    subtitle = "Total questions answered, accuracy rate, and streaks",
                    onClick = onOpenStatistics,
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    title = "Appearance",
                    subtitle = "Theme options, green accent shades",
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
                    icon = Icons.Filled.Backup,
                    title = "Backup & Restore",
                    subtitle = "Export or import your quiz history and custom settings",
                    onClick = onOpenBackupRestore,
                )
            }
            
            Spacer(Modifier.height(24.dp))
            
            SectionLabel("INFO")
            Spacer(Modifier.height(8.dp))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = "About",
                    subtitle = "App version ${BuildConfig.VERSION_NAME} & credits",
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
    onClear: () -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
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
                tint = NazoTextSecondary,
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear settings search",
                        tint = NazoTextSecondary,
                    )
                }
            }
        } else {
            null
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
    forceOffline: Boolean,
    onForceOfflineChange: (Boolean) -> Unit,
    remindersEnabled: Boolean,
    onRemindersEnabledChange: (Boolean) -> Unit,
    onOpenTarget: (SettingsSearchTarget) -> Unit,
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
                text = "Try theme, sound, provider, backup, or accessibility.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
        }
        return
    }

    SettingsCard {
        results.forEachIndexed { index, entry ->
            if (index > 0) RowDivider()
            val subtitle = "${entry.section} · ${entry.subtitle}"
            when (entry.target) {
                SettingsSearchTarget.OfflineMode -> SettingsSwitchRow(
                    icon = Icons.Filled.SignalWifiOff,
                    title = entry.title,
                    subtitle = subtitle,
                    checked = forceOffline,
                    onCheckedChange = onForceOfflineChange,
                )
                SettingsSearchTarget.DailyReminder -> SettingsSwitchRow(
                    icon = Icons.Filled.Notifications,
                    title = entry.title,
                    subtitle = subtitle,
                    checked = remindersEnabled,
                    onCheckedChange = onRemindersEnabledChange,
                )
                else -> SettingsRow(
                    icon = settingsSearchIcon(entry.target),
                    title = entry.title,
                    subtitle = subtitle,
                    onClick = { onOpenTarget(entry.target) },
                )
            }
        }
    }
}

private fun settingsSearchIcon(target: SettingsSearchTarget): ImageVector = when (target) {
    SettingsSearchTarget.AiProvider -> Icons.Filled.VpnKey
    SettingsSearchTarget.OfflineMode -> Icons.Filled.SignalWifiOff
    SettingsSearchTarget.DailyReminder -> Icons.Filled.Notifications
    SettingsSearchTarget.Statistics -> Icons.Filled.BarChart
    SettingsSearchTarget.Appearance -> Icons.Filled.Palette
    SettingsSearchTarget.Accessibility -> Icons.Filled.AccessibilityNew
    SettingsSearchTarget.BackupRestore -> Icons.Filled.Backup
    SettingsSearchTarget.About -> Icons.Filled.Info
}

@Composable
private fun SettingsHeader(
    onBackClick: () -> Unit
) {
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
            fontWeight = FontWeight.Bold
        )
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
        modifier = Modifier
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

