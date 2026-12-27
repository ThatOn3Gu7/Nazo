package quiz.thaton3app.nazo.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AppShortcut
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.DesktopMac
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import quiz.thaton3app.nazo.ui.components.rememberRetained
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import quiz.thaton3app.nazo.AppIconOption
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_CLOUDS
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BRANCHES
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BRANCHES
import quiz.thaton3app.nazo.ambient.SAKURA_PETAL_SILHOUETTES
import quiz.thaton3app.nazo.ambient.SAKURA_VEIN_COORDINATES
import quiz.thaton3app.nazo.ambient.SNOWFLAKE_GEOMETRIES
import quiz.thaton3app.nazo.ambient.distantStormCloudX
import quiz.thaton3app.nazo.ambient.distantStormFlashStrength
import quiz.thaton3app.nazo.ambient.distantStormUsesRightBolt
import quiz.thaton3app.nazo.ambient.nearbySakuraGlow
import quiz.thaton3app.nazo.LauncherIconSwitcher
import quiz.thaton3app.nazo.R
import quiz.thaton3app.nazo.progression.LevelReward
import quiz.thaton3app.nazo.progression.LevelRewardCatalog
import quiz.thaton3app.nazo.ui.components.CELEBRATION_STYLES
import quiz.thaton3app.nazo.ui.components.CelebrationStyle
import quiz.thaton3app.nazo.ui.components.DistantStormPalette
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoBottomNav
import quiz.thaton3app.nazo.ui.components.NazoConfirmButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.NazoModalSheet
import quiz.thaton3app.nazo.ui.components.NazoSheetColumn
import quiz.thaton3app.nazo.ui.components.NazoSlidingSegmentedRow
import quiz.thaton3app.nazo.ui.components.NazoSheetHeader
import quiz.thaton3app.nazo.ui.components.NazoTab
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.components.SettingsSpotlightRequest
import quiz.thaton3app.nazo.ui.components.SnowPalette
import quiz.thaton3app.nazo.ui.components.distantStormPaletteFor
import quiz.thaton3app.nazo.ui.components.settingsSearchSpotlight
import quiz.thaton3app.nazo.ui.components.snowPaletteFor
import quiz.thaton3app.nazo.ui.components.SPARKLE_METEORS
import quiz.thaton3app.nazo.ui.components.SPARKLE_STYLES
import quiz.thaton3app.nazo.ui.components.SPARKLE_TWINKLE
import quiz.thaton3app.nazo.ui.components.SparkleStyle
import quiz.thaton3app.nazo.ui.components.drawCelebrationPreview
import quiz.thaton3app.nazo.ui.components.drawMeteorShower
import quiz.thaton3app.nazo.ui.components.drawTwinklingStars
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.theme.*
import quiz.thaton3app.nazo.ui.theme.Accents
import quiz.thaton3app.nazo.ui.theme.previewColors

// Mock data enums for the prototype state
private enum class ThemeMode(val mode: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
}

/** Registry of the ambient background effects (id, label, one-line blurb). */
private data class BackgroundEffect(val id: String, val label: String, val blurb: String)

private val BACKGROUND_EFFECTS = listOf(
    BackgroundEffect("none", "None", "Clean, still backdrop — no moving particles"),
    BackgroundEffect("shapes", "Floating Shapes", "Drifting geometric particles"),
    BackgroundEffect("constellation", "Constellation Web", "Twinkling stars linked by glowing lines"),
    BackgroundEffect("rain", "Sakura Rain", "Wind-swept petals that briefly gather below"),
    BackgroundEffect("snow", "Snowfall", "Glowing snowflakes that drift, settle, and fade"),
    BackgroundEffect("storm", "Distant Storm", "Slow cloud banks with rare, branching lightning"),
    BackgroundEffect("orbs", "Glowing Orbs", "Soft wandering gradient orbs"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    currentMode: String = "system",
    currentAccent: String = "mint",
    onModeChange: (String) -> Unit = {},
    onAccentChange: (String) -> Unit = {},
    customPalette: CustomPaletteSet = DefaultCustomPaletteSet,
    onCustomPaletteChange: (CustomPaletteSet) -> Unit = {},
    iconFollowsOsTheme: Boolean = true,
    onIconFollowsOsThemeChange: (Boolean) -> Unit = {},
    appIcon: String = LauncherIconSwitcher.ID_LIGHT,
    /** Called with the chosen icon id once the user confirms the app restart. */
    onAppIconChange: (String) -> Unit = {},
    floatingNavBar: Boolean = false,
    onFloatingNavBarChange: (Boolean) -> Unit = {},
    revealStyle: String = "pixel",
    onRevealStyleChange: (String) -> Unit = {},
    guessAutoCrop: Boolean = true,
    onGuessAutoCropChange: (Boolean) -> Unit = {},
    backgroundStyle: String = "shapes",
    onBackgroundStyleChange: (String) -> Unit = {},
    playerLevel: Int = 1,
    selectedTitleId: String? = null,
    onSelectedTitleChange: (String?) -> Unit = {},
    celebrationStyle: String = "burst",
    onCelebrationStyleChange: (String) -> Unit = {},
    sparkleStyle: String = SPARKLE_TWINKLE,
    onSparkleStyleChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    spotlightRequest: SettingsSpotlightRequest? = null,
) {
    val context = LocalContext.current
    val reduceMotion = rememberSystemReduceMotion()
    val visualTheme = LocalNazoThemeVisualState.current
    // Theme preferences update immediately, but the selector previews must stay
    // on the captured source frame until the reveal installs its target tree.
    // The screenshot mask then makes each swatch/card update exactly when the
    // corner wave reaches it instead of before PixelCopy runs.
    val visualMode = if (visualTheme.isProvided) visualTheme.themeMode else currentMode
    val isDark = if (visualTheme.isProvided) {
        visualTheme.darkTheme
    } else {
        when (currentMode) {
            "dark" -> true
            "light" -> false
            else -> isSystemInDarkTheme()
        }
    }

    var iconFollowsOsThemeChecked by remember { mutableStateOf(iconFollowsOsTheme) }
    var floatingNavBarChecked by remember { mutableStateOf(floatingNavBar) }
    var guessAutoCropChecked by remember { mutableStateOf(guessAutoCrop) }
    // Rotation swaps the whole layout subtree, discarding plain `remember` and
    // closing any open dialog. rememberRetained holds these above that swap so
    // the dialog survives the orientation change. See RetainedState.kt.
    var showEffectsSheet by rememberRetained("Appearance.showEffectsSheet") { false }
    val effectsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCustomPaletteSheet by rememberRetained("Appearance.showCustomPaletteSheet") { false }
    val customPaletteSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customPaletteDraft by rememberRetained("Appearance.customPaletteDraft") { customPalette }
    var customPaletteDarkMode by rememberRetained("Appearance.customPaletteDarkMode") { isDark }
    var customPaletteRole by rememberRetained("Appearance.customPaletteRole") {
        CustomPaletteRole.Accent
    }
    var showCelebrationSheet by rememberRetained("Appearance.showCelebrationSheet") { false }
    val celebrationSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showIconSheet by rememberRetained("Appearance.showIconSheet") { false }
    var showTitleSheet by rememberRetained("Appearance.showTitleSheet") { false }
    var showSparkleSheet by rememberRetained("Appearance.showSparkleSheet") { false }
    val iconSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val titleSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sparkleSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // Icon awaiting the "the app will close" confirmation, or null.
    var pendingIcon by rememberRetained<AppIconOption?>("Appearance.pendingIcon") { null }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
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
                        .size(40.dp)
                        .clip(backShape)
                        .background(NazoSurface, backShape),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NazoTextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleLarge,
                    color = NazoTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            
            // --- THEME MODE SECTION ---
            SectionHeader("THEME MODE")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsSearchSpotlight(
                        SettingsSearchIds.ThemeMode,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    ),
            ) {
            ThemeModeRow(
                icon = Icons.Outlined.DesktopMac,
                title = "System Default",
                subtitle = "Follow device setting",
                isSelected = visualMode == ThemeMode.System.mode,
                celestial = "cycle",
                reduceMotion = reduceMotion,
                pauseCelestial = visualTheme.modeChangePending,
                onClick = { Haptics.soft(context); onModeChange(ThemeMode.System.mode) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemeModeRow(
                icon = Icons.Outlined.LightMode,
                title = "Light",
                subtitle = "Mint daylight surface",
                isSelected = visualMode == ThemeMode.Light.mode,
                celestial = "sun",
                reduceMotion = reduceMotion,
                pauseCelestial = visualTheme.modeChangePending,
                onClick = { Haptics.soft(context); onModeChange(ThemeMode.Light.mode) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemeModeRow(
                icon = Icons.Outlined.ModeNight,
                title = "Dark",
                subtitle = "Deep forest surface",
                isSelected = visualMode == ThemeMode.Dark.mode,
                celestial = "moon",
                reduceMotion = reduceMotion,
                pauseCelestial = visualTheme.modeChangePending,
                onClick = { Haptics.soft(context); onModeChange(ThemeMode.Dark.mode) }
            )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- COLOR ACCENTS SECTION ---
            SectionHeader("COLOR ACCENTS")
            
            Column(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.AccentColor,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val defaultAccent = Accents.firstOrNull { it.id == "mint" } ?: Accents.first()
                    ColorAccentCircle(
                        previewColors = previewColors(defaultAccent.id, isDark),
                        isSelected = currentAccent == defaultAccent.id,
                        reduceMotion = reduceMotion,
                        onClick = { Haptics.soft(context); onAccentChange(defaultAccent.id) }
                    )
                    CustomPaletteAccentCircle(
                        previewColors = previewColors(
                            id = CUSTOM_ACCENT_ID,
                            dark = isDark,
                            customPalette = customPalette,
                        ),
                        isSelected = currentAccent == CUSTOM_ACCENT_ID,
                        reduceMotion = reduceMotion,
                        onClick = {
                            Haptics.soft(context)
                            customPaletteDraft = customPalette
                            customPaletteDarkMode = isDark
                            customPaletteRole = CustomPaletteRole.Accent
                            showCustomPaletteSheet = true
                        },
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(32.dp)
                            .align(Alignment.CenterVertically),
                        color = NazoTextSecondary.copy(alpha = 0.25f)
                    )
                    Accents.filter { it.id != "mint" }.forEach { accent ->
                        ColorAccentCircle(
                            previewColors = previewColors(accent.id, isDark),
                            isSelected = currentAccent == accent.id,
                            reduceMotion = reduceMotion,
                            onClick = { Haptics.soft(context); onAccentChange(accent.id) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = buildAnnotatedString {
                        append("Each accent themes the whole app — background, cards, toggles and text. The painter’s palette opens the experimental custom studio.\nCurrently using ")
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(customPaletteDisplayName(currentAccent))
                        }
                        append(".")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- LEVEL-UNLOCKED PROFILE TITLES ---
            SectionHeader("PROFILE TITLE")

            val equippedTitle = LevelRewardCatalog.equipped(selectedTitleId, playerLevel)
            val nextTitle = LevelRewardCatalog.next(playerLevel)
            val titleInteraction = remember { MutableInteractionSource() }
            val titleShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = titleInteraction,
                restingCorner = 24.dp,
                pressedCorner = 12.dp,
            )
            Row(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.ProfileTitle,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(titleShape)
                    .background(NazoSurface, titleShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), titleShape)
                    .clickable(
                        interactionSource = titleInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.soft(context)
                        showTitleSheet = true
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(NazoPrimary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = NazoPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = equippedTitle?.title ?: "No title equipped",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = nextTitle?.let { "Next reward: Level ${it.level} · ${it.title}" }
                            ?: "Every profile title is unlocked",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Choose profile title",
                    tint = NazoTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- APP ICON SECTION ---
            SectionHeader("APP ICON")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            ) {
                LayoutToggleRow(
                    title = "Match icon to system theme",
                    subtitle = "Switch the launcher icon between light and dark with your device theme",
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.SystemAppIcon,
                        spotlightRequest,
                    ),
                    isChecked = iconFollowsOsThemeChecked,
                    onCheckedChange = {
                        iconFollowsOsThemeChecked = it
                        onIconFollowsOsThemeChange(it)
                        // Turning the automatic mode back on overrides any custom
                        // pick, so the custom row below is disabled while it's on.
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Custom icon picker — only meaningful when the icon is NOT following
            // the OS theme, so the row dims and stops responding while that's on.
            val pickerEnabled = !iconFollowsOsThemeChecked
            val selectedIcon = LauncherIconSwitcher.option(appIcon)
            val iconPickerInteraction = remember { MutableInteractionSource() }
            val iconPickerShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = iconPickerInteraction,
                restingCorner = 24.dp,
                pressedCorner = 12.dp,
                enabled = pickerEnabled,
            )
            Row(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.AppIcon,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(iconPickerShape)
                    .background(NazoSurface, iconPickerShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), iconPickerShape)
                    .then(
                        if (pickerEnabled) Modifier.clickable(
                            interactionSource = iconPickerInteraction,
                            indication = LocalIndication.current,
                        ) {
                            Haptics.soft(context)
                            showIconSheet = true
                        } else Modifier
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIconPreview(
                    option = selectedIcon,
                    size = 40.dp,
                    alpha = if (pickerEnabled) 1f else 0.4f,
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Choose app icon",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary.copy(alpha = if (pickerEnabled) 1f else 0.4f),
                    )
                    Text(
                        text = if (pickerEnabled) "Currently: ${selectedIcon.label}"
                        else "Turn off \"Match icon to system theme\" to pick your own",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary.copy(alpha = if (pickerEnabled) 1f else 0.6f),
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = NazoTextSecondary.copy(alpha = if (pickerEnabled) 0.5f else 0.2f),
                    modifier = Modifier.size(24.dp),
                )
            }


            
            Spacer(modifier = Modifier.height(32.dp))

            // --- AMBIENT BACKGROUND ---
            SectionHeader("AMBIENT BACKGROUND")

            // Single entry point — the effect list (with live previews and a
            // "None" option) lives in a bottom sheet that slides up.
            val effectsInteraction = remember { MutableInteractionSource() }
            val effectsShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = effectsInteraction,
                restingCorner = 24.dp,
                pressedCorner = 12.dp,
            )
            Row(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.BackgroundEffects,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(effectsShape)
                    .background(NazoSurface, effectsShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), effectsShape)
                    .clickable(
                        interactionSource = effectsInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.soft(context)
                        showEffectsSheet = true
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = NazoTextPrimary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Background effects",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                    )
                    Text(
                        text = "Currently: " + (BACKGROUND_EFFECTS.firstOrNull { it.id == backgroundStyle }?.label ?: "Floating Shapes"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = NazoTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- CELEBRATIONS ---
            SectionHeader("CELEBRATIONS")

            // Single entry point — the confetti variants (with live previews
            // and a "None" option) live in a bottom sheet, mirroring the
            // ambient-background pattern above.
            val celebrationInteraction = remember { MutableInteractionSource() }
            val celebrationShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = celebrationInteraction,
                restingCorner = 24.dp,
                pressedCorner = 12.dp,
            )
            Row(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.VictoryConfetti,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(celebrationShape)
                    .background(NazoSurface, celebrationShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), celebrationShape)
                    .clickable(
                        interactionSource = celebrationInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.soft(context)
                        showCelebrationSheet = true
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Celebration,
                    contentDescription = null,
                    tint = NazoTextPrimary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Victory confetti",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                    )
                    Text(
                        text = "Currently: " + (CELEBRATION_STYLES.firstOrNull { it.id == celebrationStyle }?.label ?: "Classic Burst"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = NazoTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- GENERATE BUTTON SPARK ---
            val sparkleInteraction = remember { MutableInteractionSource() }
            val sparkleShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = sparkleInteraction,
                restingCorner = 24.dp,
                pressedCorner = 12.dp,
            )
            Row(
                modifier = Modifier
                    .settingsSearchSpotlight(
                        SettingsSearchIds.GenerateSpark,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    )
                    .fillMaxWidth()
                    .clip(sparkleShape)
                    .background(NazoSurface, sparkleShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), sparkleShape)
                    .clickable(
                        interactionSource = sparkleInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.soft(context)
                        showSparkleSheet = true
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = NazoTextPrimary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Generate button spark",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                    )
                    Text(
                        text = "Currently: " + (SPARKLE_STYLES.firstOrNull { it.id == sparkleStyle }?.label ?: "Twinkle"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = NazoTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- LAYOUT SECTION ---
            SectionHeader("LAYOUT")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            ) {
                LayoutToggleRow(
                    title = "Floating navigation bar",
                    subtitle = "Elevated pill that lets the background show around it",
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.FloatingNavigation,
                        spotlightRequest,
                    ),
                    isChecked = floatingNavBarChecked,
                    onCheckedChange = {
                        floatingNavBarChecked = it
                        onFloatingNavBarChange(it)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- GUESSING GAME SECTION ---
            SectionHeader("GUESSING GAME")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsSearchSpotlight(
                        SettingsSearchIds.MysteryRevealStyle,
                        spotlightRequest,
                        cornerRadius = 24.dp,
                    ),
            ) {
            ThemeModeRow(
                icon = Icons.Outlined.BlurOn,
                title = "Blur",
                subtitle = "The mystery image starts foggy and sharpens as time runs out",
                isSelected = revealStyle == "blur",
                reduceMotion = reduceMotion,
                onClick = { Haptics.soft(context); onRevealStyleChange("blur") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemeModeRow(
                icon = Icons.Outlined.GridView,
                title = "Pixelate",
                subtitle = "Starts as a blocky mosaic and resolves into the image",
                isSelected = revealStyle == "pixel",
                reduceMotion = reduceMotion,
                onClick = { Haptics.soft(context); onRevealStyleChange("pixel") }
            )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            ) {
                LayoutToggleRow(
                    title = "Auto-crop mystery images",
                    subtitle = "Reframe each round's image on the character's face and upper body. Off shows the original",
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.AutoCrop,
                        spotlightRequest,
                    ),
                    isChecked = guessAutoCropChecked,
                    onCheckedChange = {
                        guessAutoCropChecked = it
                        onGuessAutoCropChange(it)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // --- EXPERIMENTAL CUSTOM PALETTE STUDIO ---
    if (showCustomPaletteSheet) {
        NazoModalSheet(
            onDismissRequest = { showCustomPaletteSheet = false },
            sheetState = customPaletteSheetState,
        ) {
            val activeDraft = if (customPaletteDarkMode) {
                customPaletteDraft.dark
            } else {
                customPaletteDraft.light
            }
            val activeFallback = if (customPaletteDarkMode) {
                customPalette.dark
            } else {
                customPalette.light
            }
            val previewSpec = activeDraft.normalizedWithFallback(activeFallback)
            val previewPalette = rememberAnimatedCustomPalettePreview(
                target = customNazoColors(previewSpec, customPaletteDarkMode),
                reduceMotion = reduceMotion,
            )
            val invalidCount = customPaletteDraft.invalidColorCount()
            val lightCompatibilityError =
                customPaletteSurfaceCompatibilityError(customPaletteDraft.light)
            val darkCompatibilityError =
                customPaletteSurfaceCompatibilityError(customPaletteDraft.dark)
            val canSave = invalidCount == 0 &&
                lightCompatibilityError == null && darkCompatibilityError == null

            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Outlined.Palette,
                    title = "Custom palette",
                    subtitle = "Mix your own canvas, cards, ink and status colors. Light and dark recipes are saved together.",
                )
                Spacer(modifier = Modifier.height(10.dp))
                CustomPaletteExperimentalBadge()
                Spacer(modifier = Modifier.height(16.dp))

                CustomPaletteModeSelector(
                    dark = customPaletteDarkMode,
                    onDarkChange = {
                        Haptics.soft(context)
                        customPaletteDarkMode = it
                    },
                )
                Spacer(modifier = Modifier.height(14.dp))

                CustomPalettePreview(
                    palette = previewPalette,
                    dark = customPaletteDarkMode,
                )
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "PAINT ROLES",
                    style = MaterialTheme.typography.labelMedium,
                    color = NazoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                CustomPaletteRoleGrid(
                    spec = activeDraft,
                    selectedRole = customPaletteRole,
                    onRoleSelected = {
                        Haptics.soft(context)
                        customPaletteRole = it
                    },
                )
                Spacer(modifier = Modifier.height(14.dp))

                CustomPaletteColorEditor(
                    role = customPaletteRole,
                    value = activeDraft[customPaletteRole],
                    onValueChange = { value ->
                        customPaletteDraft = if (customPaletteDarkMode) {
                            customPaletteDraft.copy(
                                dark = customPaletteDraft.dark.withColor(customPaletteRole, value)
                            )
                        } else {
                            customPaletteDraft.copy(
                                light = customPaletteDraft.light.withColor(customPaletteRole, value)
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Nazo checks label and control contrast when the palette is applied. Your six colors stay the creative source; supporting shades are mixed automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
                if (invalidCount > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$invalidCount invalid ${if (invalidCount == 1) "color" else "colors"} must be fixed before saving.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoError,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                listOf(
                    "Light recipe" to lightCompatibilityError,
                    "Dark recipe" to darkCompatibilityError,
                ).forEach { (mode, error) ->
                    error?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$mode: $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoError,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                NazoSecondaryButton(
                    onClick = {
                        Haptics.soft(context)
                        customPaletteDraft = if (customPaletteDarkMode) {
                            customPaletteDraft.copy(dark = DefaultCustomPaletteSet.dark)
                        } else {
                            customPaletteDraft.copy(light = DefaultCustomPaletteSet.light)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    muted = true,
                ) {
                    Text("Reset ${if (customPaletteDarkMode) "dark" else "light"} recipe")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NazoSecondaryButton(
                        onClick = { showCustomPaletteSheet = false },
                        modifier = Modifier.weight(1f),
                        muted = true,
                    ) {
                        Text("Cancel")
                    }
                    NazoConfirmButton(
                        onClick = {
                            val saved = CustomPaletteSet(
                                light = requireNotNull(customPaletteDraft.light.normalizedOrNull()),
                                dark = requireNotNull(customPaletteDraft.dark.normalizedOrNull()),
                            )
                            onCustomPaletteChange(saved)
                            onAccentChange(CUSTOM_ACCENT_ID)
                            showCustomPaletteSheet = false
                        },
                        modifier = Modifier.weight(1.35f),
                        enabled = canSave,
                    ) {
                        Text("Save & use", maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // --- PROFILE TITLE SHEET ---
    if (showTitleSheet) {
        NazoModalSheet(
            onDismissRequest = { showTitleSheet = false },
            sheetState = titleSheetState,
        ) {
            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Profile title",
                    subtitle = "Titles unlock automatically from your existing XP level. They never cost points or change gameplay.",
                )
                Spacer(modifier = Modifier.height(16.dp))

                ProfileTitleOptionCard(
                    reward = null,
                    selected = LevelRewardCatalog.equipped(selectedTitleId, playerLevel) == null,
                    unlocked = true,
                    onClick = {
                        Haptics.soft(context)
                        onSelectedTitleChange(null)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))

                LevelRewardCatalog.rewards.forEach { reward ->
                    val unlocked = reward.level <= playerLevel
                    ProfileTitleOptionCard(
                        reward = reward,
                        selected = unlocked && selectedTitleId == reward.id,
                        unlocked = unlocked,
                        onClick = {
                            if (unlocked) {
                                Haptics.soft(context)
                                onSelectedTitleChange(reward.id)
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // --- APP ICON SHEET ---
    // Every launcher icon variant is drawn exactly as the adaptive icon renders
    // it (gradient background + its full-color foreground), so what you see in
    // the list is what lands on the home screen. Picking one only stages it:
    // Android kills the task when the active launcher alias is swapped, so the
    // change is confirmed through a dialog that spells out the restart.
    if (showIconSheet) {
        NazoModalSheet(
            onDismissRequest = { showIconSheet = false },
            sheetState = iconSheetState,
        ) {
            NazoSheetColumn() {
                NazoSheetHeader(
                    icon = Icons.Outlined.AppShortcut,
                    title = "App icon",
                    subtitle = "Pick the icon Nazo shows on your home screen. The startup splash and launch animation follow your choice. Applying one closes the app; reopen it and the new icon is there.",
                )
                Spacer(modifier = Modifier.height(16.dp))

                LauncherIconSwitcher.OPTIONS.forEach { option ->
                    AppIconOptionCard(
                        option = option,
                        selected = appIcon == option.id,
                        onClick = {
                            Haptics.soft(context)
                            if (appIcon != option.id) pendingIcon = option
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // --- GENERATE SPARK SHEET ---
    // Each card previews its effect on a miniature Generate button, looping on
    // a shared clock so both styles can be compared before choosing.
    if (showSparkleSheet) {
        NazoModalSheet(
            onDismissRequest = { showSparkleSheet = false },
            sheetState = sparkleSheetState,
        ) {
            val previewProgress = if (reduceMotion) {
                0.55f
            } else {
                val loop = rememberInfiniteTransition(label = "sparkle_preview")
                loop.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes<Float> {
                            durationMillis = 2200
                            0f at 0
                            1f at 900 using LinearEasing
                            1f at 2200            // rest between plays
                        },
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "sparkle_preview_progress",
                ).value
            }

            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Generate button spark",
                    subtitle = "What plays when you tap Generate on the home screen.",
                )
                Spacer(modifier = Modifier.height(16.dp))

                SPARKLE_STYLES.forEach { style ->
                    SparkleOptionCard(
                        style = style,
                        selected = sparkleStyle == style.id,
                        progress = previewProgress,
                        onClick = {
                            Haptics.soft(context)
                            onSparkleStyleChange(style.id)
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // This consequential confirmation intentionally overlays the still-mounted
    // icon picker. A second bottom sheet would stack drag gestures and scrims;
    // replacing the picker would make Cancel lose the user's browsing context.
    pendingIcon?.let { option ->
        AlertDialog(
            onDismissRequest = { pendingIcon = null },
            containerColor = NazoSurface,
            icon = { AppIconPreview(option = option, size = 48.dp) },
            title = {
                Text(
                    text = "Use the ${option.label} icon?",
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "Android has to close Nazo to swap the launcher icon. Your progress is already saved — just tap the new icon to come back.",
                    color = NazoTextSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                NazoConfirmButton(onClick = {
                    Haptics.soft(context)
                    val chosen = option.id
                    pendingIcon = null
                    showIconSheet = false
                    onAppIconChange(chosen)
                }) {
                    Text("Apply & close", fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            },
            dismissButton = {
                NazoSecondaryButton(onClick = { pendingIcon = null }, muted = true) {
                    Text("Cancel", maxLines = 1)
                }
            },
        )
    }

    // --- BACKGROUND EFFECTS SHEET ---
    // Slides up from the bottom (same ModalBottomSheet pattern as the Home
    // provider switcher). Every option card plays a LIVE miniature of its
    // effect inside its own container, so the user can preview all styles at
    // once without committing. Selecting applies instantly and keeps the
    // sheet open for comparison; outside tap / back / swipe-down dismisses.
    if (showEffectsSheet) {
        NazoModalSheet(
            onDismissRequest = { showEffectsSheet = false },
            sheetState = effectsSheetState,
        ) {
            // One shared frame clock drives every preview card; unbounded and
            // monotonic (same seamless-loop principle as AmbientBackground).
            // Lives only while the sheet is composed.
            val previewTime = remember { mutableFloatStateOf(0f) }
            LaunchedEffect(reduceMotion) {
                if (reduceMotion) {
                    previewTime.floatValue = 0f
                    return@LaunchedEffect
                }
                val startNanos = withFrameNanos { it }
                while (true) {
                    withFrameNanos { now ->
                        previewTime.floatValue = (now - startNanos) / 30_000_000_000f
                    }
                }
            }

            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Background effects",
                    subtitle = "Live previews — pick a vibe, or switch effects off entirely.",
                )
                Spacer(modifier = Modifier.height(16.dp))

                BACKGROUND_EFFECTS.forEach { effect ->
                    EffectOptionCard(
                        effect = effect,
                        selected = backgroundStyle == effect.id,
                        time = { previewTime.floatValue },
                        onClick = {
                            Haptics.soft(context)
                            onBackgroundStyleChange(effect.id)
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // --- CELEBRATIONS SHEET ---
    // Same pattern as the background-effects sheet: every option card plays a
    // LIVE miniature of its confetti variant (a looping preview of how the
    // real game-completion celebration behaves), driven by one shared clock.
    // Selecting applies instantly and keeps the sheet open for comparison.
    if (showCelebrationSheet) {
        NazoModalSheet(
            onDismissRequest = { showCelebrationSheet = false },
            sheetState = celebrationSheetState,
        ) {
            val previewTime = remember { mutableFloatStateOf(0f) }
            LaunchedEffect(reduceMotion) {
                if (reduceMotion) {
                    previewTime.floatValue = 0f
                    return@LaunchedEffect
                }
                val startNanos = withFrameNanos { it }
                while (true) {
                    withFrameNanos { now ->
                        previewTime.floatValue = (now - startNanos) / 30_000_000_000f
                    }
                }
            }

            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Outlined.Celebration,
                    title = "Victory confetti",
                    subtitle = "Each preset pairs its own particles and motion — colors follow your accent.",
                )
                Spacer(modifier = Modifier.height(16.dp))

                CELEBRATION_STYLES.forEach { style ->
                    CelebrationOptionCard(
                        style = style,
                        selected = celebrationStyle == style.id,
                        time = { previewTime.floatValue },
                        staticFrame = reduceMotion,
                        onClick = {
                            Haptics.soft(context)
                            onCelebrationStyleChange(style.id)
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    // Same kicker style as Settings' section labels — one hierarchy look
    // across the configuration screens.
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NazoPrimary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
    )
}

@Composable
private fun ProfileTitleOptionCard(
    reward: LevelReward?,
    selected: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 20.dp,
        pressedCorner = 10.dp,
        enabled = unlocked,
    )
    val borderColor = if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.10f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) NazoPrimary.copy(alpha = 0.09f) else NazoSurface,
                shape,
            )
            .border(if (selected) 2.dp else 1.dp, borderColor, shape)
            .clickable(
                enabled = unlocked,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    if (unlocked) NazoPrimary.copy(alpha = 0.12f)
                    else NazoTextSecondary.copy(alpha = 0.08f),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when {
                    !unlocked -> Icons.Outlined.Lock
                    selected -> Icons.Outlined.Check
                    else -> Icons.Outlined.AutoAwesome
                },
                contentDescription = null,
                tint = if (unlocked) NazoPrimary else NazoTextSecondary.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = reward?.title ?: "No title",
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) NazoTextPrimary else NazoTextSecondary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = when {
                    reward == null -> "Keep your profile name unadorned"
                    !unlocked -> "Unlocks at Level ${reward.level}"
                    else -> reward.description
                },
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        if (reward != null && unlocked) {
            Text(
                text = "LV ${reward.level}",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun ThemeModeRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    celestial: String = "", // "" | "sun" | "moon" | "cycle"
    pauseCelestial: Boolean = false,
) {
    val backgroundColor = if (isSelected) NazoDarkCard else NazoSurface
    val contentColor = if (isSelected) Color.White else NazoTextPrimary
    val subtitleColor = if (isSelected) Color.White.copy(alpha = 0.7f) else NazoTextSecondary
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 24.dp,
        pressedCorner = 12.dp,
    )

    // One-shot celestial transit: when this row BECOMES the selected theme,
    // a sun ("sun"), a moon ("moon"), or a full sun-then-moon day/night
    // cycle ("cycle") rises and falls in an arc across the row container.
    // The body enters and exits through the bottom edge (the row's clip does
    // the masking), and progress is read only in the draw phase.
    val transit = remember { Animatable(0f) }
    var wasSelected by remember { mutableStateOf(isSelected) }
    LaunchedEffect(isSelected, reduceMotion, pauseCelestial) {
        val becameSelected = isSelected && !wasSelected
        wasSelected = isSelected
        if (celestial.isEmpty() || reduceMotion || pauseCelestial) {
            transit.snapTo(0f)
            return@LaunchedEffect
        }
        // ALWAYS clear any leftover mid-flight value first: rapid theme
        // switching cancels the previous run mid-animateTo, which would
        // otherwise leave the sun/moon frozen inside the deselected row.
        // This new effect instance runs right after the old one is
        // cancelled, so the reset is deterministic.
        transit.snapTo(0f)
        if (becameSelected) {
            transit.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (celestial == "cycle") 2600 else 1500,
                    easing = LinearEasing,
                ),
            )
            transit.snapTo(0f)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor, shape)
            .drawBehind {
                val p = transit.value
                if (p > 0f && p < 1f) drawCelestialTransit(celestial, p, backgroundColor)
            }
            // Selected rows wear an accent ring (same selection language as the
            // accent circles). The dark-card fill alone is 1.12:1 against the
            // dark surface — invisible as a state — while the ring is 4.33:1.
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.08f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor
            )
        }

        // Radio indicator
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color.White else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isSelected) Color.Transparent else NazoPillUnselected,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = NazoDarkCard,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private val CUSTOM_PALETTE_SWATCHES = listOf(
    "#EF4444", "#F97316", "#EAB308", "#22C55E", "#14B8A6", "#06B6D4",
    "#3B82F6", "#6366F1", "#8B5CF6", "#D946EF", "#EC4899", "#F8FAFC",
    "#CBD5E1", "#64748B", "#334155", "#18181B", "#0F172A", "#000000",
)

private val CUSTOM_PICKER_ENTRY_COLORS = listOf(
    Color(0xFFEF4444),
    Color(0xFFF97316),
    Color(0xFFEAB308),
    Color(0xFF22C55E),
    Color(0xFF06B6D4),
    Color(0xFF3B82F6),
    Color(0xFF8B5CF6),
    Color(0xFFD946EF),
)

@Composable
private fun CustomPaletteExperimentalBadge() {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = NazoPrimary.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            NazoPrimary.copy(alpha = 0.30f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Palette,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "EXPERIMENTAL · SAVED WITH APPEARANCE",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.35.sp,
            )
        }
    }
}

@Composable
private fun CustomPaletteModeSelector(
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
) {
    val options = listOf(false to "Light recipe", true to "Dark recipe")
    NazoSlidingSegmentedRow(
        optionCount = options.size,
        selectedIndex = if (dark) 1 else 0,
        segmentHeight = 42.dp,
        modifier = Modifier.selectableGroup(),
        containerColor = NazoSurfaceVariant,
        indicatorColor = NazoPrimary,
        railShape = RoundedCornerShape(16.dp),
        indicatorShape = RoundedCornerShape(12.dp),
    ) {
        options.forEach { (value, label) ->
            val selected = dark == value
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onDarkChange(value) },
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = if (value) Icons.Outlined.ModeNight else Icons.Outlined.LightMode,
                    contentDescription = null,
                    tint = if (selected) NazoOnPrimary else NazoTextSecondary,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) NazoOnPrimary else NazoTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * The miniature preview cannot use the window-level PixelCopy reveal. Instead,
 * it follows the app's semantic palette morph: the same interpolation, timing,
 * easing, contrast guard, and reduced-motion behavior as an accent transition.
 */
@Composable
private fun rememberAnimatedCustomPalettePreview(
    target: NazoColors,
    reduceMotion: Boolean,
): NazoColors {
    var rendered by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target, reduceMotion) {
        if (rendered == target) return@LaunchedEffect
        if (reduceMotion) {
            progress.snapTo(1f)
            rendered = target
            return@LaunchedEffect
        }

        // Keep the currently displayed intermediate colors when a drag or fast
        // recipe toggle changes the destination, so the preview never jumps.
        val start = rendered
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = AccentPaletteTransitionDurationMs,
                easing = FastOutSlowInEasing,
            ),
        ) {
            rendered = interpolateNazoColors(start, target, value)
        }
        rendered = target
    }

    return rendered
}

@Composable
private fun CustomPalettePreview(
    palette: NazoColors,
    dark: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.background)
            .border(
                width = 1.dp,
                color = palette.textSecondary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(22.dp),
            )
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (dark) "Dark preview" else "Light preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Your Nazo palette",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(palette.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = null,
                    tint = palette.onPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(palette.surface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Cards and readable ink",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Supporting shades are mixed for you",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.primary)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Action",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.onPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomPaletteStatusPreview("SUCCESS", palette.successBg, palette.success)
            CustomPaletteStatusPreview("ERROR", palette.errorBg, palette.error)
        }
    }
}

@Composable
private fun RowScope.CustomPaletteStatusPreview(
    label: String,
    background: Color,
    content: Color,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = content,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CustomPaletteRoleGrid(
    spec: CustomPaletteSpec,
    selectedRole: CustomPaletteRole,
    onRoleSelected: (CustomPaletteRole) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CustomPaletteRole.entries.chunked(2).forEach { roles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                roles.forEach { role ->
                    val selected = role == selectedRole
                    val shape = RoundedCornerShape(14.dp)
                    val swatch = customHexColorOrNull(spec[role]) ?: NazoError
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                if (selected) NazoPrimary.copy(alpha = 0.12f)
                                else NazoSurface,
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) NazoPrimary
                                else NazoTextSecondary.copy(alpha = 0.16f),
                                shape = shape,
                            )
                            .clickable { onRoleSelected(role) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    1.dp,
                                    NazoTextSecondary.copy(alpha = 0.30f),
                                    CircleShape,
                                ),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = role.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) NazoPrimary else NazoTextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
                if (roles.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CustomPalettePickerTrayEntry(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .semantics { contentDescription = "Open visual color picker" }
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .border(
                width = 1.dp,
                color = NazoTextSecondary.copy(alpha = 0.32f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val slice = 360f / CUSTOM_PICKER_ENTRY_COLORS.size
            CUSTOM_PICKER_ENTRY_COLORS.forEachIndexed { index, color ->
                drawArc(
                    color = color,
                    startAngle = index * slice,
                    sweepAngle = slice,
                    useCenter = true,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(NazoSurface.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Colorize,
                contentDescription = null,
                tint = NazoTextPrimary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun CustomPaletteColorEditor(
    role: CustomPaletteRole,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val error = customHexInputError(value)
    val normalized = normalizeCustomHex(value)
    var showVisualPicker by rememberRetained("Appearance.customPaletteVisualPicker") {
        false
    }
    val visualPickerStart = customHexColorOrNull(value) ?: NazoPrimary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.14f), shape)
            .padding(14.dp),
    ) {
        Text(
            text = role.label,
            style = MaterialTheme.typography.titleSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = role.description,
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.uppercase().take(12)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Hex color") },
            placeholder = { Text("#7C3AED") },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(customHexColorOrNull(value) ?: NazoError)
                        .border(1.dp, NazoTextSecondary.copy(alpha = 0.35f), CircleShape),
                )
            },
            supportingText = {
                Text(error ?: "Use #RGB or #RRGGBB. Transparency is not supported.")
            },
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "COLOR TRAY",
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            CustomPalettePickerTrayEntry(
                onClick = { showVisualPicker = true },
            )
            CUSTOM_PALETTE_SWATCHES.forEach { hex ->
                val color = requireNotNull(customHexColorOrNull(hex))
                val selected = normalized == hex
                Box(
                    modifier = Modifier
                        .semantics { contentDescription = "Use color $hex" }
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) NazoPrimary
                            else NazoTextSecondary.copy(alpha = 0.32f),
                            shape = CircleShape,
                        )
                        .clickable { onValueChange(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = readableTextOn(color, 3f, Color.White),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }
    }

    if (showVisualPicker) {
        CustomPaletteColorPickerDialog(
            role = role,
            initialColor = visualPickerStart,
            onDismiss = { showVisualPicker = false },
            onColorSelected = { color ->
                onValueChange(customPickerHex(color))
                showVisualPicker = false
            },
        )
    }
}

internal data class CustomPickerHsv(
    val hue: Float,
    val saturation: Float,
    val value: Float,
)

internal fun customPickerHsv(color: Color): CustomPickerHsv {
    val red = color.red.coerceIn(0f, 1f)
    val green = color.green.coerceIn(0f, 1f)
    val blue = color.blue.coerceIn(0f, 1f)
    val maximum = maxOf(red, green, blue)
    val minimum = minOf(red, green, blue)
    val delta = maximum - minimum
    val rawHue = when {
        delta == 0f -> 0f
        maximum == red -> 60f * ((green - blue) / delta)
        maximum == green -> 60f * (((blue - red) / delta) + 2f)
        else -> 60f * (((red - green) / delta) + 4f)
    }
    val hue = ((rawHue % 360f) + 360f) % 360f
    return CustomPickerHsv(
        hue = hue,
        saturation = if (maximum == 0f) 0f else delta / maximum,
        value = maximum,
    )
}

internal fun customPickerColor(hsv: CustomPickerHsv): Color {
    val hue = ((hsv.hue % 360f) + 360f) % 360f
    val saturation = hsv.saturation.coerceIn(0f, 1f)
    val value = hsv.value.coerceIn(0f, 1f)
    val chroma = value * saturation
    val hueSection = hue / 60f
    val intermediate = chroma * (1f - abs((hueSection % 2f) - 1f))
    val (red, green, blue) = when (hueSection.toInt()) {
        0 -> Triple(chroma, intermediate, 0f)
        1 -> Triple(intermediate, chroma, 0f)
        2 -> Triple(0f, chroma, intermediate)
        3 -> Triple(0f, intermediate, chroma)
        4 -> Triple(intermediate, 0f, chroma)
        else -> Triple(chroma, 0f, intermediate)
    }
    val match = value - chroma
    return Color(red + match, green + match, blue + match)
}

internal fun customPickerHex(color: Color): String {
    fun channel(value: Float): String =
        (value.coerceIn(0f, 1f) * 255f + 0.5f)
            .toInt()
            .toString(16)
            .uppercase()
            .padStart(2, '0')

    return "#${channel(color.red)}${channel(color.green)}${channel(color.blue)}"
}

@Composable
private fun CustomPaletteColorPickerDialog(
    role: CustomPaletteRole,
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit,
) {
    var hsv by remember(initialColor) { mutableStateOf(customPickerHsv(initialColor)) }
    val selectedColor = customPickerColor(hsv)
    val selectedHex = customPickerHex(selectedColor)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Palette,
                contentDescription = null,
                tint = NazoPrimary,
            )
        },
        title = {
            Text(
                text = "Choose ${role.label.lowercase()}",
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            val landscape = isLandscape()
            Column {
                Text(
                    text = "Drag across the color field, then fine-tune the hue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
                Spacer(Modifier.height(if (landscape) 8.dp else 12.dp))
                if (landscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CustomSaturationValueField(
                            hsv = hsv,
                            onHsvChange = { hsv = it },
                            modifier = Modifier
                                .weight(1.15f)
                                .height(132.dp),
                        )
                        CustomColorPickerFineControls(
                            hsv = hsv,
                            selectedColor = selectedColor,
                            selectedHex = selectedHex,
                            onHsvChange = { hsv = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    CustomSaturationValueField(
                        hsv = hsv,
                        onHsvChange = { hsv = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.45f),
                    )
                    Spacer(Modifier.height(14.dp))
                    CustomColorPickerFineControls(
                        hsv = hsv,
                        selectedColor = selectedColor,
                        selectedHex = selectedHex,
                        onHsvChange = { hsv = it },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onColorSelected(selectedColor) }) {
                Text("Use color", color = NazoPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NazoTextSecondary)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = NazoSurface,
        titleContentColor = NazoTextPrimary,
        textContentColor = NazoTextSecondary,
        tonalElevation = 0.dp,
    )
}

@Composable
private fun CustomColorPickerFineControls(
    hsv: CustomPickerHsv,
    selectedColor: Color,
    selectedHex: String,
    onHsvChange: (CustomPickerHsv) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "HUE",
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(6.dp))
        CustomHueSlider(
            hsv = hsv,
            onHsvChange = onHsvChange,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(selectedColor)
                .border(
                    width = 1.dp,
                    color = NazoTextSecondary.copy(alpha = 0.30f),
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = selectedHex,
                style = MaterialTheme.typography.labelLarge,
                color = readableTextOn(selectedColor, 4.5f, Color.White),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun CustomSaturationValueField(
    hsv: CustomPickerHsv,
    onHsvChange: (CustomPickerHsv) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    val currentHsv by rememberUpdatedState(hsv)
    val currentOnHsvChange by rememberUpdatedState(onHsvChange)
    val pureHue = customPickerColor(hsv.copy(saturation = 1f, value = 1f))
    val updateFromPosition: (Offset) -> Unit = { position ->
        if (fieldSize.width > 0 && fieldSize.height > 0) {
            currentOnHsvChange(
                currentHsv.copy(
                    saturation = (position.x / fieldSize.width).coerceIn(0f, 1f),
                    value = (1f - position.y / fieldSize.height).coerceIn(0f, 1f),
                )
            )
        }
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .onSizeChanged { fieldSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    updateFromPosition(down.position)
                    down.consume()
                    var pressed: Boolean
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            updateFromPosition(change.position)
                            change.consume()
                        }
                        pressed = change?.pressed == true
                    } while (pressed)
                }
            }
            .semantics {
                contentDescription = "Saturation and brightness color field"
            },
    ) {
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color.White, pureHue)),
        )
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
        )
        val marker = Offset(
            x = hsv.saturation * size.width,
            y = (1f - hsv.value) * size.height,
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.72f),
            radius = 9.dp.toPx(),
            center = marker,
            style = Stroke(width = 4.dp.toPx()),
        )
        drawCircle(
            color = Color.White,
            radius = 8.dp.toPx(),
            center = marker,
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}

private val CUSTOM_PICKER_HUES = listOf(
    Color.Red,
    Color.Yellow,
    Color.Green,
    Color.Cyan,
    Color.Blue,
    Color.Magenta,
    Color.Red,
)

@Composable
private fun CustomHueSlider(
    hsv: CustomPickerHsv,
    onHsvChange: (CustomPickerHsv) -> Unit,
) {
    var sliderSize by remember { mutableStateOf(IntSize.Zero) }
    val currentHsv by rememberUpdatedState(hsv)
    val currentOnHsvChange by rememberUpdatedState(onHsvChange)
    val updateFromPosition: (Offset) -> Unit = { position ->
        if (sliderSize.width > 0) {
            currentOnHsvChange(
                currentHsv.copy(
                    hue = (position.x / sliderSize.width).coerceIn(0f, 0.9999f) * 360f,
                )
            )
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .clip(RoundedCornerShape(50))
            .onSizeChanged { sliderSize = it }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    updateFromPosition(down.position)
                    down.consume()
                    var pressed: Boolean
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            updateFromPosition(change.position)
                            change.consume()
                        }
                        pressed = change?.pressed == true
                    } while (pressed)
                }
            }
            .semantics { contentDescription = "Hue color slider" },
    ) {
        drawRect(brush = Brush.horizontalGradient(CUSTOM_PICKER_HUES))
        val markerX = (hsv.hue / 360f) * size.width
        drawLine(
            color = Color.Black.copy(alpha = 0.68f),
            start = Offset(markerX, 2.dp.toPx()),
            end = Offset(markerX, size.height - 2.dp.toPx()),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White,
            start = Offset(markerX, 3.dp.toPx()),
            end = Offset(markerX, size.height - 3.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ColorAccentCircle(
    previewColors: List<Color>,
    isSelected: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    centerIcon: ImageVector? = null,
    centerIconDescription: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoPillCornerMorphShape(interactionSource)
    val selectionPulse = remember { Animatable(1f) }
    var wasSelected by remember { mutableStateOf(isSelected) }
    LaunchedEffect(isSelected, reduceMotion) {
        val becameSelected = isSelected && !wasSelected
        wasSelected = isSelected
        selectionPulse.snapTo(1f)
        if (becameSelected && !reduceMotion) {
            selectionPulse.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 320
                    1f at 0
                    1.14f at 120
                    1.06f at 220
                    1f at 320
                },
            )
        }
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = selectionPulse.value
                scaleY = selectionPulse.value
            }
            .size(48.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .then(
                if (isSelected) Modifier.border(2.dp, NazoTextPrimary, shape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val diameter = size.minDimension
            val slice = 360f / previewColors.size
            previewColors.forEachIndexed { i, c ->
                drawArc(
                    color = c,
                    startAngle = i * slice,
                    sweepAngle = slice,
                    useCenter = true,
                    topLeft = Offset(0f, 0f),
                    size = Size(diameter, diameter),
                )
            }
        }
        if (centerIcon != null) {
            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(CircleShape)
                    .background(NazoSurface.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = centerIcon,
                    contentDescription = centerIconDescription,
                    tint = NazoTextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(NazoTextPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected custom palette",
                        tint = NazoBackground,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        } else if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Selected Accent",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CustomPaletteAccentCircle(
    previewColors: List<Color>,
    isSelected: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    ColorAccentCircle(
        previewColors = previewColors,
        isSelected = isSelected,
        reduceMotion = reduceMotion,
        onClick = onClick,
        centerIcon = Icons.Outlined.Palette,
        centerIconDescription = "Open experimental custom palette",
    )
}

@Composable
private fun LayoutToggleRow(
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val trigger: (Boolean) -> Unit = { value ->
        Haptics.soft(context)
        onCheckedChange(value)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .toggleable(
                value = isChecked,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onValueChange = trigger,
            )
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = NazoTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Default theme-accent switch — the same toggle the Settings rows use.
        // (The old dark-card track was 1.41:1 against its unchecked state in
        // the dark theme: on and off looked identical.)
        // The row owns the switch role and interaction so the nested visual
        // switch cannot toggle twice or compete for press feedback.
        Switch(
            checked = isChecked,
            onCheckedChange = null,
        )
    }
}

// ---------------------------------------------------------------------------
// Background-effects sheet: option card + live miniature effect previews
// ---------------------------------------------------------------------------

/**
 * One selectable effect in the sheet. The card's own container doubles as a
 * live preview: a Canvas painted behind the label plays a miniature version
 * of the effect, driven by the sheet's shared clock. `time` is read inside
 * the draw phase only, so the animation never recomposes the card.
 */
@Composable
private fun EffectOptionCard(
    effect: BackgroundEffect,
    selected: Boolean,
    time: () -> Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 18.dp,
        pressedCorner = 9.dp,
    )
    val previewSurface = NazoSurfaceVariant
    val snowPalette = remember(previewSurface) { snowPaletteFor(previewSurface) }
    val stormPalette = remember(previewSurface) { distantStormPaletteFor(previewSurface) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawEffectPreview(effect.id, time(), snowPalette, stormPalette)
        }
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = effect.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = effect.blurb,
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) NazoPrimary else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (selected) Color.Transparent else NazoTextSecondary.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = NazoOnPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

private const val TAU = (2.0 * PI).toFloat()

/**
 * One selectable confetti variant in the Celebrations sheet. Identical
 * anatomy to EffectOptionCard: the card's own Canvas plays a live looping
 * miniature of the celebration behind the label, driven by the shared clock
 * and read only in the draw phase.
 */
@Composable
private fun CelebrationOptionCard(
    style: CelebrationStyle,
    selected: Boolean,
    time: () -> Float,
    staticFrame: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 18.dp,
        pressedCorner = 9.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCelebrationPreview(
                style = style.id,
                t = time(),
                staticFrame = staticFrame,
            )
        }
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = style.blurb,
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) NazoPrimary else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (selected) Color.Transparent else NazoTextSecondary.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = NazoOnPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}


/**
 * Preview card for a Generate-button spark style: renders a miniature of the
 * real button (accent fill, twinkling stars, label) so the choice is literal
 * rather than described.
 */
@Composable
private fun SparkleOptionCard(
    style: SparkleStyle,
    selected: Boolean,
    progress: Float,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 18.dp,
        pressedCorner = 9.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = style.label,
                style = MaterialTheme.typography.titleMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = style.blurb,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            // Miniature Generate button running this style on a loop.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NazoPrimary)
                    .drawWithContent {
                        drawContent()
                        if (style.id == SPARKLE_METEORS) {
                            drawMeteorShower(
                                progress = progress,
                                buttonSize = size,
                                tint = NazoOnPrimary,
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        drawTwinklingStars(
                            progress = progress,
                            baseColor = NazoOnPrimary,
                            boxSize = size,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoOnPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) NazoPrimary else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (selected) Color.Transparent else NazoTextSecondary.copy(alpha = 0.4f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}


private val PREVIEW_SHAPE_GLOW_STROKE = Stroke(width = 8f)
private val PREVIEW_SHAPE_CORE_STROKE = Stroke(width = 3f)

// Constellation preview stars (fractional base positions + drift velocities).
// Top-level so nothing is allocated per frame; the position buffers below are
// reused every draw (UI-thread only, so sharing them across cards is safe).
private val PREVIEW_STAR_X = floatArrayOf(0.10f, 0.30f, 0.52f, 0.68f, 0.88f, 0.42f)
private val PREVIEW_STAR_Y = floatArrayOf(0.30f, 0.72f, 0.26f, 0.62f, 0.38f, 0.48f)
private val PREVIEW_STAR_VX = floatArrayOf(0.8f, -0.6f, 0.7f, -0.9f, 0.5f, 0.65f)
private val PREVIEW_STAR_VY = floatArrayOf(0.5f, 0.7f, -0.6f, 0.4f, -0.8f, -0.5f)
private val PREVIEW_BUF_X = FloatArray(PREVIEW_STAR_X.size)
private val PREVIEW_BUF_Y = FloatArray(PREVIEW_STAR_Y.size)

// Sakura preview trajectories. Keeping the source values and petal silhouette
// at file scope means the animated cards allocate nothing in their draw loop.
private val PREVIEW_SAKURA_X = floatArrayOf(0.08f, 0.20f, 0.34f, 0.47f, 0.59f, 0.71f, 0.83f, 0.94f, 0.27f, 0.67f)
private val PREVIEW_SAKURA_OFFSET = floatArrayOf(0.1f, 2.8f, 1.4f, 4.1f, 0.8f, 3.3f, 1.9f, 4.8f, 5.3f, 5.9f)
private val PREVIEW_SAKURA_DURATION = floatArrayOf(5.6f, 6.8f, 5.1f, 7.2f, 6.1f, 5.4f, 6.6f, 5.8f, 7.5f, 6.3f)
private val PREVIEW_SAKURA_DEPTH = floatArrayOf(0.35f, 0.72f, 0.48f, 0.92f, 0.58f, 0.30f, 0.81f, 0.44f, 0.66f, 0.52f)
private val PREVIEW_SAKURA_PATHS = Array(SAKURA_PETAL_SILHOUETTES.size) { index ->
    previewSakuraPath(SAKURA_PETAL_SILHOUETTES[index].coordinates, shouldClose = true)
}
private val PREVIEW_SAKURA_VEIN = previewSakuraPath(SAKURA_VEIN_COORDINATES, shouldClose = false)
private val PREVIEW_SAKURA_OUTER_GLOW_STROKE =
    Stroke(width = 0.30f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val PREVIEW_SAKURA_INNER_GLOW_STROKE =
    Stroke(width = 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val PREVIEW_SAKURA_VEIN_STROKE = Stroke(width = 0.045f, cap = StrokeCap.Round)

private fun previewSakuraPath(coordinates: FloatArray, shouldClose: Boolean): Path = Path().apply {
    require(coordinates.size >= 8 && (coordinates.size - 2) % 6 == 0)
    moveTo(coordinates[0], coordinates[1])
    var index = 2
    while (index < coordinates.size) {
        cubicTo(
            coordinates[index],
            coordinates[index + 1],
            coordinates[index + 2],
            coordinates[index + 3],
            coordinates[index + 4],
            coordinates[index + 5],
        )
        index += 6
    }
    if (shouldClose) close()
}

private val PREVIEW_SNOW_PATHS = Array(SNOWFLAKE_GEOMETRIES.size) { geometryIndex ->
    Path().apply {
        val segments = SNOWFLAKE_GEOMETRIES[geometryIndex].segments
        var index = 0
        while (index < segments.size) {
            moveTo(segments[index], segments[index + 1])
            lineTo(segments[index + 2], segments[index + 3])
            index += 4
        }
    }
}
private val PREVIEW_SNOW_OUTER_GLOW_STROKE = Stroke(width = 0.32f, cap = StrokeCap.Round)
private val PREVIEW_SNOW_GLOW_STROKE = Stroke(width = 0.19f, cap = StrokeCap.Round)
private val PREVIEW_SNOW_CORE_STROKE = Stroke(width = 0.075f, cap = StrokeCap.Round)

private fun DrawScope.drawStormPreviewPath(
    points: FloatArray,
    lightning: Color,
    flash: Float,
    widthScale: Float,
) {
    var pointIndex = 2
    while (pointIndex < points.size) {
        val start = Offset(points[pointIndex - 2] * size.width, points[pointIndex - 1] * size.height)
        val end = Offset(points[pointIndex] * size.width, points[pointIndex + 1] * size.height)
        drawLine(
            color = lightning.copy(alpha = 0.24f * flash * widthScale),
            start = start,
            end = end,
            strokeWidth = (size.height * 0.12f * widthScale).coerceAtLeast(2f),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lightning.copy(alpha = 0.52f * flash * widthScale),
            start = start,
            end = end,
            strokeWidth = (size.height * 0.050f * widthScale).coerceAtLeast(1.4f),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lightning.copy(alpha = 0.98f * flash * widthScale),
            start = start,
            end = end,
            strokeWidth = (size.height * 0.018f * widthScale).coerceAtLeast(1f),
            cap = StrokeCap.Round,
        )
        pointIndex += 2
    }
}

/**
 * Miniature, sped-up renditions of each ambient style, scaled to the card and
 * drawn at slightly higher alpha than the real backgrounds so they read at
 * preview size. `t` is the sheet's unbounded clock (1.0 = 30s), so — like the
 * real AmbientBackground — every preview is a seamless endless loop.
 */
private fun DrawScope.drawEffectPreview(
    style: String,
    t: Float,
    snowPalette: SnowPalette,
    stormPalette: DistantStormPalette,
) {
    val w = size.width
    val h = size.height
    val canvas = drawContext.canvas
    when (style) {
        "shapes" -> {
            // Drifting circle
            val circleCenter = Offset(
                (0.16f + 0.04f * sin(t * 5f * TAU)) * w,
                (0.55f + 0.16f * cos(t * 4f * TAU)) * h,
            )
            drawCircle(
                color = NazoPrimary.copy(alpha = 0.12f),
                radius = h * 0.17f,
                center = circleCenter,
                style = PREVIEW_SHAPE_GLOW_STROKE,
            )
            drawCircle(
                color = NazoPrimary.copy(alpha = 0.42f),
                radius = h * 0.17f,
                center = circleCenter,
                style = PREVIEW_SHAPE_CORE_STROKE,
            )
            // Rotating square
            val sq = h * 0.14f
            canvas.save()
            canvas.translate(
                (0.48f + 0.05f * cos(t * 6f * TAU + 1.3f)) * w,
                (0.42f + 0.18f * sin(t * 5f * TAU + 0.7f)) * h,
            )
            canvas.rotate(t * 2f * 360f)
            drawRect(
                color = NazoSuccess.copy(alpha = 0.11f),
                topLeft = Offset(-sq, -sq),
                size = Size(sq * 2f, sq * 2f),
                style = PREVIEW_SHAPE_GLOW_STROKE,
            )
            drawRect(
                color = NazoSuccess.copy(alpha = 0.38f),
                topLeft = Offset(-sq, -sq),
                size = Size(sq * 2f, sq * 2f),
                style = PREVIEW_SHAPE_CORE_STROKE,
            )
            canvas.restore()
            // Counter-rotating diamond
            val dm = h * 0.15f
            canvas.save()
            canvas.translate(
                (0.80f + 0.05f * sin(t * 4f * TAU + 2.4f)) * w,
                (0.50f + 0.17f * cos(t * 6f * TAU + 1.9f)) * h,
            )
            canvas.rotate(45f - t * 1.5f * 360f)
            drawRect(
                color = NazoError.copy(alpha = 0.095f),
                topLeft = Offset(-dm, -dm),
                size = Size(dm * 2f, dm * 2f),
                style = PREVIEW_SHAPE_GLOW_STROKE,
            )
            drawRect(
                color = NazoError.copy(alpha = 0.32f),
                topLeft = Offset(-dm, -dm),
                size = Size(dm * 2f, dm * 2f),
                style = PREVIEW_SHAPE_CORE_STROKE,
            )
            canvas.restore()
        }

        "constellation" -> {
            val n = PREVIEW_STAR_X.size
            for (i in 0 until n) {
                PREVIEW_BUF_X[i] = (((PREVIEW_STAR_X[i] + t * PREVIEW_STAR_VX[i] * 6f) % 1f) + 1f) % 1f * w
                PREVIEW_BUF_Y[i] = (((PREVIEW_STAR_Y[i] + t * PREVIEW_STAR_VY[i] * 6f) % 1f) + 1f) % 1f * h
            }
            val maxDist = w * 0.22f
            for (i in 0 until n) {
                for (j in i + 1 until n) {
                    val dist = hypot(PREVIEW_BUF_X[j] - PREVIEW_BUF_X[i], PREVIEW_BUF_Y[j] - PREVIEW_BUF_Y[i])
                    if (dist < maxDist) {
                        drawLine(
                            color = NazoPrimary.copy(alpha = (1f - dist / maxDist) * 0.5f),
                            start = Offset(PREVIEW_BUF_X[i], PREVIEW_BUF_Y[i]),
                            end = Offset(PREVIEW_BUF_X[j], PREVIEW_BUF_Y[j]),
                            strokeWidth = 1.5f,
                        )
                    }
                }
            }
            for (i in 0 until n) {
                val pulse = (sin(t * 40f + i * 1.3f) * 0.4f + 0.6f).coerceIn(0.2f, 1f)
                val c = Offset(PREVIEW_BUF_X[i], PREVIEW_BUF_Y[i])
                drawCircle(color = NazoPrimary.copy(alpha = 0.30f * pulse), radius = 7f, center = c)
                drawCircle(color = NazoPrimary.copy(alpha = 0.85f * pulse), radius = 3.5f, center = c)
            }
        }

        "rain" -> {
            val seconds = t * 30f
            for (i in PREVIEW_SAKURA_X.indices) {
                val duration = PREVIEW_SAKURA_DURATION[i]
                val age = (seconds + PREVIEW_SAKURA_OFFSET[i]) % duration
                val p = age / duration
                val depth = PREVIEW_SAKURA_DEPTH[i]
                val flutter = age * (4.1f + depth * 2.4f) + i * 0.73f
                val x = (
                    PREVIEW_SAKURA_X[i] + p * (0.08f + depth * 0.07f) +
                        sin(age * (1.0f + depth * 0.5f) + i) * (0.035f + depth * 0.025f)
                ) * w
                val y = (-0.16f + p * 1.34f + sin(flutter) * 0.018f) * h
                val petalSize = h * (0.055f + depth * 0.060f)
                val edgeScale = 0.18f + abs(cos(flutter)) * 0.82f
                val color = when (i % 5) {
                    0 -> Color(0xFFFF8EAD)
                    1 -> Color(0xFFFFA9BF)
                    2 -> Color(0xFFF27FA3)
                    3 -> Color(0xFFFFD1DE)
                    else -> Color(0xFFE96F99)
                }
                val silhouette = PREVIEW_SAKURA_PATHS[i % PREVIEW_SAKURA_PATHS.size]
                val individualWidth = 0.88f + (i % 4) * 0.07f
                val individualLength = 0.93f + ((i * 3) % 5) * 0.04f

                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(i * 31f + age * (34f - depth * 13f) + sin(age * 1.3f + i) * 22f)
                canvas.scale(
                    petalSize * edgeScale * individualWidth,
                    petalSize * individualLength,
                )
                val proximity = nearbySakuraGlow(depth)
                if (proximity > 0f) {
                    drawPath(
                        path = silhouette,
                        color = color.copy(alpha = proximity * 0.07f),
                        style = PREVIEW_SAKURA_OUTER_GLOW_STROKE,
                    )
                    drawPath(
                        path = silhouette,
                        color = color.copy(alpha = proximity * 0.11f),
                        style = PREVIEW_SAKURA_INNER_GLOW_STROKE,
                    )
                }
                drawPath(
                    path = silhouette,
                    color = Color(0xFFC83F6D).copy(alpha = 0.42f),
                )
                canvas.scale(0.91f, 0.91f)
                drawPath(
                    path = silhouette,
                    color = color.copy(alpha = 0.70f + depth * 0.20f),
                )
                if (edgeScale > 0.30f) {
                    drawPath(
                        path = PREVIEW_SAKURA_VEIN,
                        color = Color(0xFFC83F6D).copy(alpha = 0.52f + depth * 0.16f),
                        style = PREVIEW_SAKURA_VEIN_STROKE,
                    )
                }
                canvas.restore()
            }

            // A few bounded landing echoes make the new settle-and-fade phase
            // visible without replacing the continuous falling stream.
            repeat(4) { i ->
                val settleAge = (seconds + i * 1.35f) % 6.2f
                val remaining = 1f - settleAge / 6.2f
                val petalSize = h * (0.052f + i * 0.006f)
                val silhouette = PREVIEW_SAKURA_PATHS[(i + 1) % PREVIEW_SAKURA_PATHS.size]
                canvas.save()
                canvas.translate(
                    (0.16f + i * 0.22f + sin(settleAge * 1.2f + i) * 0.006f) * w,
                    (0.965f - (i % 2) * 0.025f) * h,
                )
                canvas.rotate(62f + i * 17f)
                canvas.scale(petalSize * 0.72f, petalSize * 0.72f)
                drawPath(
                    path = silhouette,
                    color = Color(0xFFC83F6D).copy(alpha = 0.32f * remaining * remaining),
                )
                canvas.scale(0.91f, 0.91f)
                drawPath(
                    path = silhouette,
                    color = Color(0xFFFF9FBA).copy(alpha = 0.62f * remaining * remaining),
                )
                canvas.restore()
            }
        }

        "snow" -> {
            val seconds = t * 30f
            repeat(18) { i ->
                val depth = 0.22f + (i % 6) * 0.13f
                val speed = 0.20f + depth * 0.20f
                val phase = (seconds * speed + i * 0.173f) % 1.12f
                val x = (
                    0.04f + (i * 0.137f % 0.92f) +
                        sin(seconds * (0.65f + depth * 0.35f) + i) * (0.018f + depth * 0.014f)
                ) * w
                val y = (phase - 0.08f) * h
                val radius = h * (0.030f + depth * 0.026f)
                val path = PREVIEW_SNOW_PATHS[i % PREVIEW_SNOW_PATHS.size]
                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(i * 37f + seconds * (12f + depth * 18f))
                canvas.scale(radius, radius)
                drawPath(
                    path = path,
                    color = snowPalette.bloom.copy(alpha = 0.055f + depth * 0.035f),
                    style = PREVIEW_SNOW_OUTER_GLOW_STROKE,
                )
                drawPath(
                    path = path,
                    color = snowPalette.bloom.copy(alpha = 0.18f + depth * 0.10f),
                    style = PREVIEW_SNOW_GLOW_STROKE,
                )
                drawPath(
                    path = path,
                    color = snowPalette.core.copy(alpha = 0.55f + depth * 0.28f),
                    style = PREVIEW_SNOW_CORE_STROKE,
                )
                canvas.restore()
            }
            repeat(5) { i ->
                val settleAge = (seconds + i * 1.1f) % 6.8f
                val remaining = 1f - settleAge / 6.8f
                val radius = h * (0.034f + (i % 3) * 0.008f)
                val path = PREVIEW_SNOW_PATHS[(i + 1) % PREVIEW_SNOW_PATHS.size]
                canvas.save()
                canvas.translate((0.12f + i * 0.19f) * w, (0.97f - (i % 2) * 0.02f) * h)
                canvas.rotate(i * 29f)
                canvas.scale(radius, radius)
                val fade = remaining * remaining
                drawPath(
                    path = path,
                    color = snowPalette.bloom.copy(alpha = 0.05f * fade),
                    style = PREVIEW_SNOW_OUTER_GLOW_STROKE,
                )
                drawPath(
                    path = path,
                    color = snowPalette.bloom.copy(alpha = 0.16f * fade),
                    style = PREVIEW_SNOW_GLOW_STROKE,
                )
                drawPath(
                    path = path,
                    color = snowPalette.core.copy(alpha = 0.62f * fade),
                    style = PREVIEW_SNOW_CORE_STROKE,
                )
                canvas.restore()
            }
        }

        "storm" -> {
            val seconds = t * 30f
            DISTANT_STORM_CLOUDS.forEachIndexed { index, cloud ->
                val radius = h * cloud.radiusFraction * 1.55f
                val x = distantStormCloudX(cloud, seconds) * w
                val y = cloud.yFraction * h
                drawCircle(
                    color = stormPalette.haze.copy(alpha = cloud.alpha * 0.42f),
                    radius = radius * 1.30f,
                    center = Offset(x, y),
                )
                drawCircle(
                    color = stormPalette.cloud.copy(alpha = cloud.alpha * 1.35f),
                    radius = radius,
                    center = Offset(x, y),
                )
                if (index % 2 == 0) {
                    drawCircle(
                        color = stormPalette.cloudEdge.copy(alpha = cloud.alpha * 0.34f),
                        radius = radius * 0.62f,
                        center = Offset(x - radius * 0.10f, y - radius * 0.12f),
                    )
                }
            }

            val previewSeconds = seconds * 1.35f
            val flash = 0.08f + distantStormFlashStrength(previewSeconds)
            val right = distantStormUsesRightBolt(previewSeconds)
            val points = if (right) DISTANT_STORM_RIGHT_BOLT else DISTANT_STORM_LEFT_BOLT
            val branches = if (right) DISTANT_STORM_RIGHT_BRANCHES else DISTANT_STORM_LEFT_BRANCHES
            repeat(3) { index ->
                val progress = index / 2f
                val xFraction = if (right) 0.78f - progress * 0.19f
                else 0.22f + progress * 0.19f
                drawCircle(
                    color = stormPalette.lightning.copy(alpha = 0.10f * flash),
                    radius = h * (1.20f - progress * 0.20f),
                    center = Offset(xFraction * w, (0.18f + progress * 0.64f) * h),
                )
            }
            drawStormPreviewPath(
                points = points,
                lightning = stormPalette.lightning,
                flash = flash,
                widthScale = 1f,
            )
            branches.forEach { branch ->
                drawStormPreviewPath(
                    points = branch,
                    lightning = stormPalette.lightning,
                    flash = flash,
                    widthScale = 0.68f,
                )
            }
        }

        "orbs" -> {
            for (i in 0 until 3) {
                val phase = i * 2.1f
                val cx = (0.20f + i * 0.30f + 0.06f * sin(t * 5f * TAU + phase)) * w
                val cy = (0.50f + 0.20f * cos(t * 4f * TAU + phase * 1.3f)) * h
                val color = when (i) {
                    0 -> NazoPrimary
                    1 -> Color(0xFF9C6ADE)
                    else -> Color(0xFFFFA726)
                }
                drawCircle(color = color.copy(alpha = 0.035f), radius = h * 0.72f, center = Offset(cx, cy))
                drawCircle(color = color.copy(alpha = 0.080f), radius = h * 0.50f, center = Offset(cx, cy))
                drawCircle(color = color.copy(alpha = 0.20f), radius = h * 0.30f, center = Offset(cx, cy))
            }
        }

        // "none" -> intentionally draws nothing: the plain card IS the preview.
    }
}

// ---------------------------------------------------------------------------
// Celestial transit — the theme-mode switch animation
// ---------------------------------------------------------------------------
// The body follows a ballistic arc: it rises out of the row's bottom edge on
// the left, peaks at ~20% height mid-row, and sets through the bottom edge on
// the right. Entry/exit masking is free — the row's rounded clip cuts it off.

private fun DrawScope.drawCelestialTransit(kind: String, p: Float, rowColor: Color) {
    when (kind) {
        "sun" -> drawSunTransit(p)
        "moon" -> drawMoonTransit(p, rowColor)
        // "cycle" (System Default): a miniature day/night cycle — the sun
        // crosses with its clouds, dusk falls as they dissolve, then the
        // moon follows with the stars coming out for the night shift.
        "cycle" -> if (p < 0.5f) drawSunTransit(p * 2f) else drawMoonTransit((p - 0.5f) * 2f, rowColor)
    }
}

private fun DrawScope.transitCenter(p: Float, r: Float): Offset {
    val cx = size.width * (0.06f + 0.88f * p)
    val cy = size.height + r * 2f - sin(p * PI.toFloat()) * (size.height * 0.80f + r * 2f)
    return Offset(cx, cy)
}

// Deterministic scatter for the night sky (fractions of the row size).
private val NIGHT_STAR_X = floatArrayOf(0.08f, 0.17f, 0.27f, 0.38f, 0.47f, 0.58f, 0.68f, 0.78f, 0.88f, 0.94f, 0.32f, 0.62f)
private val NIGHT_STAR_Y = floatArrayOf(0.30f, 0.68f, 0.20f, 0.55f, 0.15f, 0.62f, 0.25f, 0.58f, 0.32f, 0.70f, 0.82f, 0.85f)
private val NIGHT_STAR_R = floatArrayOf(0.045f, 0.030f, 0.050f, 0.028f, 0.055f, 0.035f, 0.048f, 0.030f, 0.042f, 0.026f, 0.032f, 0.038f)
private val NIGHT_STAR_PHASE = floatArrayOf(0.0f, 1.1f, 2.3f, 3.2f, 4.4f, 5.1f, 0.7f, 1.9f, 2.8f, 3.9f, 4.8f, 5.7f)

// Drifting daytime clouds: start x, y, scale (fractions / multiplier).
private val CLOUD_X = floatArrayOf(0.20f, 0.58f, 0.86f)
private val CLOUD_Y = floatArrayOf(0.28f, 0.64f, 0.22f)
private val CLOUD_S = floatArrayOf(1.0f, 0.78f, 0.62f)

private fun DrawScope.drawSunTransit(p: Float) {
    val r = size.height * 0.16f
    val env = sin(p * PI.toFloat()) // scenery fade-in/out envelope

    // Clouds drift slowly leftward while the sun crosses to the right.
    // Cloud 1 (index 1) is drawn AFTER the sun so it passes in front.
    drawDayCloud(0, p, env)
    drawDayCloud(2, p, env)

    val c = transitCenter(p, r)
    val gold = Color(0xFFFFC107)
    drawCircle(gold.copy(alpha = 0.20f), r * 1.9f, c)
    drawCircle(gold, r, c)
    // Slowly spinning rays
    val spin = p * PI.toFloat()
    for (i in 0 until 8) {
        val a = spin + i * (PI.toFloat() / 4f)
        drawLine(
            color = gold,
            start = Offset(c.x + cos(a) * r * 1.35f, c.y + sin(a) * r * 1.35f),
            end = Offset(c.x + cos(a) * r * 1.75f, c.y + sin(a) * r * 1.75f),
            strokeWidth = r * 0.22f,
            cap = StrokeCap.Round,
        )
    }

    drawDayCloud(1, p, env)
}

/** One puffy cloud: three lobes unioned into a single path so the
 *  translucent fill stays perfectly uniform (no darker overlap blotches). */
private fun DrawScope.drawDayCloud(i: Int, p: Float, env: Float) {
    val h = size.height
    val rc = h * 0.15f * CLOUD_S[i]
    val cx = (CLOUD_X[i] - (0.10f + i * 0.03f) * p) * size.width
    val cy = CLOUD_Y[i] * h
    val cloud = Path().apply {
        addOval(Rect(cx - rc * 1.8f, cy - rc * 0.45f, cx + rc * 1.8f, cy + rc * 0.75f))
        addOval(Rect(cx - rc * 1.35f, cy - rc * 1.05f, cx - rc * 0.05f, cy + rc * 0.25f))
        addOval(Rect(cx - rc * 0.35f, cy - rc * 1.35f, cx + rc * 1.45f, cy + rc * 0.45f))
    }
    drawPath(cloud, Color.White.copy(alpha = 0.38f * env * (1f - i * 0.12f)))
}

private fun DrawScope.drawMoonTransit(p: Float, rowColor: Color) {
    val r = size.height * 0.16f
    val env = sin(p * PI.toFloat())

    // Star field: fades in as the moon rises, each star twinkling at its
    // own rhythm; every third one gets a little sparkle cross.
    for (i in NIGHT_STAR_X.indices) {
        val sr = NIGHT_STAR_R[i] * size.height
        val sx = NIGHT_STAR_X[i] * size.width
        val sy = NIGHT_STAR_Y[i] * size.height
        val twinkle = 0.4f + 0.6f * (0.5f + 0.5f * sin(p * 14f + NIGHT_STAR_PHASE[i]))
        val alpha = 0.85f * env * twinkle
        drawCircle(Color.White.copy(alpha = alpha), sr, Offset(sx, sy))
        if (i % 3 == 0) {
            val arm = sr * 2.6f
            val sparkle = Color.White.copy(alpha = alpha * 0.55f)
            drawLine(sparkle, Offset(sx - arm, sy), Offset(sx + arm, sy), strokeWidth = sr * 0.4f, cap = StrokeCap.Round)
            drawLine(sparkle, Offset(sx, sy - arm), Offset(sx, sy + arm), strokeWidth = sr * 0.4f, cap = StrokeCap.Round)
        }
    }

    val c = transitCenter(p, r)
    drawCircle(Color(0xFFCDD8F2), r, c)
    // Crescent bite in the row's own colour
    drawCircle(rowColor, r * 0.82f, Offset(c.x + r * 0.52f, c.y - r * 0.40f))
}

/**
 * Miniature of an adaptive launcher icon: the variant's background gradient
 * clipped to the launcher's squircle-ish shape, with the shared foreground
 * mark on top at the same 72/108 inset Android uses.
 */
@Composable
private fun AppIconPreview(
    option: AppIconOption,
    size: androidx.compose.ui.unit.Dp,
    alpha: Float = 1f,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    listOf(Color(option.startColor), Color(option.endColor))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Image(
            // Full-color production art, never the flat silhouette reserved for
            // themed icons and the intro punch-out.
            painter = painterResource(id = option.previewMark),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alpha = alpha,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** One selectable launcher icon in the App icon sheet. */
@Composable
private fun AppIconOptionCard(
    option: AppIconOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 18.dp,
        pressedCorner = 9.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconPreview(option = option, size = 48.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.label,
                style = MaterialTheme.typography.titleMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = option.blurb,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                maxLines = 2,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selected) NazoPrimary else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (selected) Color.Transparent else NazoTextSecondary.copy(alpha = 0.4f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
