package quiz.thaton3app.nazo.ui.components

import android.graphics.Paint as AndroidPaint
import android.graphics.Rect as AndroidRect
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.tappableElement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quiz.thaton3app.nazo.data.settings.ThemePreferences
import quiz.thaton3app.nazo.ui.theme.NazoNavBar
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

enum class NazoTab { Home, Settings }

/**
 * Splits the bottom system inset around the docked navigation surface.
 *
 * Three-button navigation reports its occupied area as tappable: that part must
 * sit OUTSIDE the app bar so neither its colour nor controls extend under the
 * system buttons. Gesture navigation is non-tappable: only the app bar's
 * content is inset, preserving the intentional full-bleed colour behind the
 * gesture handle.
 */
internal data class NazoNavigationInsetLayers(
    val outsideSurfacePx: Int,
    val insideSurfacePx: Int,
)

internal fun nazoNavigationInsetLayers(
    navigationBarPx: Int,
    tappableElementPx: Int,
): NazoNavigationInsetLayers {
    val navigation = navigationBarPx.coerceAtLeast(0)
    val outside = tappableElementPx.coerceIn(0, navigation)
    return NazoNavigationInsetLayers(
        outsideSurfacePx = outside,
        insideSurfacePx = navigation - outside,
    )
}

internal enum class NazoNavigationExitEdge { Bottom, End }

internal fun nazoNavigationExitEdge(landscape: Boolean): NazoNavigationExitEdge =
    if (landscape) NazoNavigationExitEdge.End else NazoNavigationExitEdge.Bottom

internal enum class NazoNavigationSelectionAxis { Horizontal, Vertical }

internal fun nazoNavigationSelectionAxis(landscape: Boolean): NazoNavigationSelectionAxis =
    if (landscape) NazoNavigationSelectionAxis.Vertical
    else NazoNavigationSelectionAxis.Horizontal

internal data class NazoFloatingSelectionBounds(
    val home: Rect,
    val settings: Rect,
)

/**
 * Final portrait bounds for each floating selection.
 *
 * The labels reveal by changing layout width, so measuring the currently
 * visible item would give the traveling highlight a different destination on
 * every animation frame. These end bounds let it begin one uninterrupted trip
 * while the selected label reveals beneath it.
 */
internal fun nazoFloatingBarSelectionBounds(
    collapsedItemWidthPx: Float,
    homeLabelWidthPx: Float,
    settingsLabelWidthPx: Float,
    homeExpandedHeightPx: Float,
    settingsExpandedHeightPx: Float,
    itemSpacingPx: Float,
): NazoFloatingSelectionBounds {
    val collapsedWidth = collapsedItemWidthPx.coerceAtLeast(0f)
    val spacing = itemSpacingPx.coerceAtLeast(0f)
    val settingsLeft = collapsedWidth + spacing
    return NazoFloatingSelectionBounds(
        home = Rect(
            left = 0f,
            top = 0f,
            right = collapsedWidth + homeLabelWidthPx.coerceAtLeast(0f),
            bottom = homeExpandedHeightPx.coerceAtLeast(0f),
        ),
        settings = Rect(
            left = settingsLeft,
            top = 0f,
            right = settingsLeft + collapsedWidth + settingsLabelWidthPx.coerceAtLeast(0f),
            bottom = settingsExpandedHeightPx.coerceAtLeast(0f),
        ),
    )
}

/** Same stable-destination calculation for the floating landscape rail. */
internal fun nazoFloatingRailSelectionBounds(
    collapsedItemHeightPx: Float,
    homeLabelHeightPx: Float,
    settingsLabelHeightPx: Float,
    homeExpandedWidthPx: Float,
    settingsExpandedWidthPx: Float,
    itemSpacingPx: Float,
): NazoFloatingSelectionBounds {
    val collapsedHeight = collapsedItemHeightPx.coerceAtLeast(0f)
    val spacing = itemSpacingPx.coerceAtLeast(0f)
    val settingsTop = collapsedHeight + spacing
    return NazoFloatingSelectionBounds(
        home = Rect(
            left = 0f,
            top = 0f,
            right = homeExpandedWidthPx.coerceAtLeast(0f),
            bottom = collapsedHeight + homeLabelHeightPx.coerceAtLeast(0f),
        ),
        settings = Rect(
            left = 0f,
            top = settingsTop,
            right = settingsExpandedWidthPx.coerceAtLeast(0f),
            bottom = settingsTop + collapsedHeight + settingsLabelHeightPx.coerceAtLeast(0f),
        ),
    )
}

internal enum class NazoRailOutsideInsets { NavigationBars, TappableElements }

internal data class NazoRailInsetPolicy(
    val outsideInsets: NazoRailOutsideInsets,
    val keepGestureInsetInsideSurface: Boolean,
)

/**
 * A floating rail keeps every system inset outside its painted capsule. This
 * leaves the same six-dp content gap at the top and bottom. A docked rail may
 * continue its surface behind a non-tappable gesture area, matching the docked
 * portrait bar while keeping tappable system controls outside.
 */
internal fun nazoRailInsetPolicy(floating: Boolean): NazoRailInsetPolicy =
    if (floating) {
        NazoRailInsetPolicy(
            outsideInsets = NazoRailOutsideInsets.NavigationBars,
            keepGestureInsetInsideSurface = false,
        )
    } else {
        NazoRailInsetPolicy(
            outsideInsets = NazoRailOutsideInsets.TappableElements,
            keepGestureInsetInsideSurface = true,
        )
    }

/**
 * Makes the bar's whole surface an opaque hit target.
 *
 * The bar is a plain [Row]: only the two tab pills were interactive, so taps on
 * the bar's padding, its rounded shoulders, or the gap between the pills fell
 * straight through to whatever sat behind it (mode cards, the Generate button).
 *
 * `detectTapGestures {}` registers the entire Row as a pointer-input node and
 * consumes taps that land on it. The tabs keep working because they are
 * descendants, and Compose hit-tests descendants before their parent.
 */
private fun Modifier.blockTouchThrough(): Modifier =
    this.pointerInput(Unit) { detectTapGestures { /* absorb: not a tab */ } }

/** Shared duration for the floating bar's tab transition (tint + label reveal). */
private const val TAB_ANIM_MS = 280
private val NAV_ICON_SIZE = 18.dp
private val NAV_ITEM_HORIZONTAL_PADDING = 18.dp
private val NAV_ITEM_VERTICAL_PADDING = 9.dp
private val NAV_LABEL_GAP = 7.dp
private val FLOATING_RAIL_HORIZONTAL_PADDING = 9.dp
private val FLOATING_RAIL_VERTICAL_PADDING = 12.dp
private val FLOATING_RAIL_LABEL_GAP = 6.dp
private val RAIL_ITEM_SPACING = 6.dp

/** Pre-measured ink metrics for a stacked label. */
private data class LetterMetrics(
    val chars: List<Char>,
    val bounds: List<AndroidRect>,
    val width: Float,
    val height: Float,
)

@Composable
private fun rememberLetterMetrics(
    text: String,
    fontSizeSp: Float,
    letterSpacing: Dp,
): LetterMetrics {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSizeSp.sp.toPx() }
    val spacingPx = with(density) { letterSpacing.toPx() }
    return remember(text, fontSizePx, spacingPx) {
        val chars = text.uppercase().toList()
        val paint = AndroidPaint().apply {
            textSize = fontSizePx
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bounds = chars.map { char ->
            AndroidRect().also { rect ->
                paint.getTextBounds(char.toString(), 0, 1, rect)
            }
        }
        var totalHeight = spacingPx * (chars.size - 1).coerceAtLeast(0)
        var maxWidth = 0f
        bounds.forEach { rect ->
            totalHeight += rect.height().toFloat()
            maxWidth = maxOf(maxWidth, rect.width().toFloat())
        }
        LetterMetrics(chars, bounds, maxWidth, totalHeight)
    }
}

/**
 * Draws [text] as a vertical stack of UPPERCASE letters whose total height is
 * exactly the sum of the drawn glyph heights plus [letterSpacing] between them.
 *
 * Why this is not a Text (or a Column of Texts): every Compose Text lays out on
 * a baseline and reserves the FONT's ascent and descent on each line, whether
 * the glyph uses that space or not. "SETTINGS" therefore reserved descender
 * room it never fills, leaving a dead strip below the last letter inside the
 * selected pill, while "HOME" happened to hide it. includeFontPadding = false
 * and LineHeightStyle.Trim do not remove this: Trim only affects the first and
 * last line of a single Text, and font padding is a different quantity from the
 * ascent/descent reserve.
 *
 * Measuring the real INK bounds with Paint.getTextBounds — the tight rectangle
 * the glyph actually covers — and drawing each letter at its own offset gives a
 * stack that ends flush with the final glyph, so the pill hugs it identically
 * whatever the word.
 */
@Composable
private fun StackedLetters(
    text: String,
    color: Color,
    fontSizeSp: Float,
    letterSpacing: Dp,
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSizeSp.sp.toPx() }
    val spacingPx = with(density) { letterSpacing.toPx() }
    val metrics = rememberLetterMetrics(text, fontSizeSp, letterSpacing)
    val argb: Int = color.toArgb()
    Canvas(
        modifier = Modifier.size(
            width = with(density) { metrics.width.toDp() },
            height = with(density) { metrics.height.toDp() },
        )
    ) {
        val paint = AndroidPaint().apply {
            textSize = fontSizePx
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            this.color = argb
        }
        drawIntoCanvas { canvas ->
            var y = 0f
            metrics.chars.forEachIndexed { i, ch ->
                val b = metrics.bounds[i]
                // getTextBounds is relative to the drawing origin, so shifting
                // by -left / -top puts the ink's own top-left at (x, y).
                val x = (metrics.width - b.width()) / 2f - b.left
                canvas.nativeCanvas.drawText(ch.toString(), x, y - b.top, paint)
                y += b.height().toFloat() + spacingPx
            }
        }
    }
}

@Composable
fun NazoBottomNav(
    selected: NazoTab,
    modifier: Modifier = Modifier,
    floating: Boolean? = null,
    visible: Boolean = true,
    reduceMotion: Boolean = false,
    onHomeClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    // The style is normally passed in from NazoApp's hoisted state so toggling
    // it in Appearance restyles the bar IMMEDIATELY. Reading the preference
    // here instead (as this used to) meant the new value was only picked up
    // when something else forced a recomposition — in practice a screen change
    // — so the bar kept its old style until the user navigated.
    // The fallback read keeps standalone previews/callers working.
    val resolvedFloating = floating ?: ThemePreferences(LocalContext.current).floatingNavBar
    val landscape = isLandscape()
    val edge = nazoNavigationExitEdge(landscape)
    val enter = when {
        reduceMotion -> fadeIn(animationSpec = tween(1))
        edge == NazoNavigationExitEdge.End -> slideInHorizontally(
            initialOffsetX = { width -> width },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        else -> slideInVertically(
            initialOffsetY = { height -> height },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }
    val exit = when {
        reduceMotion -> fadeOut(animationSpec = tween(1))
        edge == NazoNavigationExitEdge.End -> slideOutHorizontally(
            targetOffsetX = { width -> width },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        else -> slideOutVertically(
            targetOffsetY = { height -> height },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    // This host is never conditionally removed by NazoApp. AnimatedVisibility
    // therefore retains its transition while hidden and can reverse from the
    // current offset if navigation changes again before either spring settles.
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
        label = "nazoNavigationVisibility",
    ) {
        NazoBottomNavContent(
            selected = selected,
            floating = resolvedFloating,
            landscape = landscape,
            reduceMotion = reduceMotion,
            onHomeClick = onHomeClick,
            onSettingsClick = onSettingsClick,
        )
    }
}

@Composable
private fun NazoBottomNavContent(
    selected: NazoTab,
    floating: Boolean,
    landscape: Boolean,
    reduceMotion: Boolean,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    // Landscape: the bar becomes a RAIL on the right edge. A bottom bar costs
    // ~56dp of the scarcest dimension in landscape, where vertical space is
    // what the content actually needs; the right edge is cheap by comparison.
    // Labels stack under their icons so the rail stays narrow.
    if (landscape) {
        NazoNavRail(
            selected = selected,
            floating = floating,
            reduceMotion = reduceMotion,
            onHomeClick = onHomeClick,
            onSettingsClick = onSettingsClick,
        )
        return
    }

    val density = LocalDensity.current
    val insetLayers = nazoNavigationInsetLayers(
        navigationBarPx = WindowInsets.navigationBars.getBottom(density),
        tappableElementPx = WindowInsets.tappableElement.getBottom(density),
    )
    val outsideSurface = with(density) { insetLayers.outsideSurfacePx.toDp() }
    val insideSurface = with(density) { insetLayers.insideSurfacePx.toDp() }

    if (floating) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 14.dp)
                // Only the pill itself blocks touches; the transparent area
                // beside it stays interactive, which is the point of floating.
                .blockTouchThrough()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(50), clip = false)
                .background(NazoNavBar, RoundedCornerShape(50))
                .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItems(
                selected = selected,
                isFloating = true,
                itemSpacing = 2.dp,
                reduceMotion = reduceMotion,
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
            )
        }
    } else {
        val cornerRadius = 24.dp
        val overhang = 14.dp 
        
        Row(
            modifier = Modifier
                // Keep the WHOLE bar above a tappable three-button navigation
                // area. This padding must precede the background modifier or
                // the bar's colour still paints underneath the system buttons.
                .padding(bottom = outsideSurface)
                // The docked bar spans the full width and is opaque, so nothing
                // behind it should be reachable — see blockTouchThrough().
                .blockTouchThrough()
                .background(
                    color = NazoNavBar,
                    shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
                )
                // Gesture navigation has no tappable system-button area, so its
                // smaller inset remains inside the surface: controls stay clear
                // while the colour can continue behind the gesture handle.
                .padding(bottom = insideSurface)
                .padding(horizontal = cornerRadius + overhang)
                .padding(top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItems(
                selected = selected,
                isFloating = false,
                itemSpacing = 32.dp,
                reduceMotion = reduceMotion,
                onHomeClick = onHomeClick,
                onSettingsClick = onSettingsClick,
            )
        }
    }
}

/**
 * The landscape navigation rail: the same two tabs, stacked vertically against
 * the right edge with each label sitting under its icon.
 *
 * Mirrors the bar's two looks — `floating` gives a detached rounded pill,
 * otherwise it is a solid surface anchored to the edge.
 */
@Composable
private fun NazoNavRail(
    selected: NazoTab,
    floating: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val insetPolicy = nazoRailInsetPolicy(floating)
    val tappableNavigationInsets = WindowInsets.tappableElement
    val gestureNavigationInsets = WindowInsets.navigationBars.exclude(tappableNavigationInsets)
    val outsideNavigationInsets = when (insetPolicy.outsideInsets) {
        NazoRailOutsideInsets.NavigationBars -> WindowInsets.navigationBars
        NazoRailOutsideInsets.TappableElements -> tappableNavigationInsets
    }
    val shape = if (floating) {
        RoundedCornerShape(50)
    } else {
        RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
    }

    var homeBounds by remember(floating) { mutableStateOf<Rect?>(null) }
    var settingsBounds by remember(floating) { mutableStateOf<Rect?>(null) }
    val density = LocalDensity.current
    val homeLetterMetrics = rememberLetterMetrics("Home", fontSizeSp = 10f, letterSpacing = 3.dp)
    val settingsLetterMetrics = rememberLetterMetrics("Settings", fontSizeSp = 10f, letterSpacing = 3.dp)
    val floatingTargets = with(density) {
        val iconSize = NAV_ICON_SIZE.toPx()
        val horizontalPadding = FLOATING_RAIL_HORIZONTAL_PADDING.toPx() * 2f
        val collapsedHeight = iconSize + FLOATING_RAIL_VERTICAL_PADDING.toPx() * 2f
        nazoFloatingRailSelectionBounds(
            collapsedItemHeightPx = collapsedHeight,
            homeLabelHeightPx = FLOATING_RAIL_LABEL_GAP.toPx() + homeLetterMetrics.height,
            settingsLabelHeightPx = FLOATING_RAIL_LABEL_GAP.toPx() + settingsLetterMetrics.height,
            homeExpandedWidthPx = horizontalPadding + maxOf(iconSize, homeLetterMetrics.width),
            settingsExpandedWidthPx = horizontalPadding + maxOf(iconSize, settingsLetterMetrics.width),
            itemSpacingPx = RAIL_ITEM_SPACING.toPx(),
        )
    }
    val indicatorHomeBounds = if (floating) floatingTargets.home else homeBounds
    val indicatorSettingsBounds = if (floating) floatingTargets.settings else settingsBounds
    Box(
        modifier = modifier
            // Floating capsules keep every navigation inset outside the painted
            // surface. That prevents a bottom gesture inset from becoming an
            // oversized internal gap beneath the selected Settings pill.
            // Docked rails retain their split tappable/gesture treatment.
            .windowInsetsPadding(outsideNavigationInsets)
            .then(if (floating) Modifier.padding(end = 12.dp) else Modifier)
            // Width of the widest item, so both can fill it equally.
            .then(if (floating) Modifier else Modifier.width(IntrinsicSize.Max))
            .blockTouchThrough()
            .then(
                if (floating) {
                    Modifier.shadow(elevation = 6.dp, shape = shape, clip = false)
                } else {
                    Modifier
                }
            )
            .background(NazoNavBar, shape)
            .then(
                if (floating) {
                    Modifier.border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), shape)
                } else {
                    Modifier
                }
            )
            // Only a docked rail keeps the non-tappable gesture inset inside
            // its surface. Floating already placed that inset outside, leaving
            // its top and bottom content padding visually symmetric.
            .then(
                if (insetPolicy.keepGestureInsetInsideSurface) {
                    Modifier.windowInsetsPadding(gestureNavigationInsets)
                } else {
                    Modifier
                }
            )
            .padding(
                horizontal = if (floating) 6.dp else 8.dp,
                vertical = if (floating) 6.dp else 10.dp,
            ),
    ) {
        NazoNavigationSelectionIndicator(
            selected = selected,
            homeBounds = indicatorHomeBounds,
            settingsBounds = indicatorSettingsBounds,
            axis = nazoNavigationSelectionAxis(landscape = true),
            reduceMotion = reduceMotion,
            shape = if (floating) RoundedCornerShape(50) else RoundedCornerShape(18.dp),
        )
        Column(
            modifier = if (floating) Modifier else Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(RAIL_ITEM_SPACING),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Docked rail: both items get the SAME width so their selected fill
            // is identical. The floating rail keeps its hugging capsule.
            val itemWidth = if (floating) Modifier else Modifier.fillMaxWidth()
            NazoNavRailItem(
                icon = Icons.Filled.Home,
                label = "Home",
                selected = selected == NazoTab.Home,
                isFloating = floating,
                reduceMotion = reduceMotion,
                modifier = itemWidth.then(
                    if (floating) Modifier else Modifier.onGloballyPositioned {
                        homeBounds = it.boundsInParent()
                    },
                ),
                onClick = onHomeClick,
            )
            NazoNavRailItem(
                icon = Icons.Filled.Settings,
                label = "Settings",
                selected = selected == NazoTab.Settings,
                isFloating = floating,
                reduceMotion = reduceMotion,
                modifier = itemWidth.then(
                    if (floating) Modifier else Modifier.onGloballyPositioned {
                        settingsBounds = it.boundsInParent()
                    },
                ),
                onClick = onSettingsClick,
            )
        }
    }
}

/**
 * One rail tab: icon above, label below.
 *
 * The docked rail keeps both labels visible. The floating rail mirrors the
 * portrait capsule and reveals only the selected label.
 */
@Composable
private fun NazoNavRailItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    isFloating: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val targetTint = if (selected) NazoOnPrimary else NazoTextSecondary
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = if (reduceMotion) snap() else {
            tween(TAB_ANIM_MS, easing = FastOutSlowInEasing)
        },
        label = "rail_tint",
    )
    val labelAnimationMillis = if (reduceMotion) 1 else TAB_ANIM_MS

    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = if (isFloating) {
        rememberNazoPillCornerMorphShape(interactionSource)
    } else {
        rememberNazoRoundedCornerMorphShape(
            interactionSource = interactionSource,
            restingCorner = 18.dp,
            pressedCorner = 9.dp,
        )
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
            ) {
                Haptics.light(context)
                onClick()
            }
            .padding(
                horizontal = if (isFloating) FLOATING_RAIL_HORIZONTAL_PADDING else 8.dp,
                vertical = if (isFloating) FLOATING_RAIL_VERTICAL_PADDING else 10.dp,
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = animatedTint,
            modifier = Modifier.size(if (isFloating) NAV_ICON_SIZE else 20.dp),
        )

        // Same rule as the portrait pill: floating shows the label only for the
        // SELECTED tab, so the capsule grows as it gains the tab and shrinks to
        // a bare icon as it loses it. The rail's long axis is vertical, so the
        // expand/collapse must be VERTICAL here (the portrait pill uses the
        // horizontal pair for exactly the same reason, mirrored).
        AnimatedVisibility(
            visible = !isFloating || selected,
            enter = expandVertically(
                animationSpec = tween(labelAnimationMillis, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ) + fadeIn(animationSpec = tween(labelAnimationMillis)),
            exit = shrinkVertically(
                animationSpec = tween(labelAnimationMillis, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(animationSpec = tween((labelAnimationMillis / 2).coerceAtLeast(1))),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(FLOATING_RAIL_LABEL_GAP))
                StackedLetters(
                    text = label,
                    color = animatedTint,
                    fontSizeSp = 10f,
                    letterSpacing = 3.dp,
                )
            }
        }
    }
}

@Composable
private fun NazoNavigationSelectionIndicator(
    selected: NazoTab,
    homeBounds: Rect?,
    settingsBounds: Rect?,
    axis: NazoNavigationSelectionAxis,
    reduceMotion: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
) {
    val target = when (selected) {
        NazoTab.Home -> homeBounds
        NazoTab.Settings -> settingsBounds
    }
    val density = LocalDensity.current
    val targetLeading = target?.let { bounds ->
        with(density) {
            when (axis) {
                NazoNavigationSelectionAxis.Horizontal -> bounds.left.toDp().value
                NazoNavigationSelectionAxis.Vertical -> bounds.top.toDp().value
            }
        }
    }
    val targetTrailing = target?.let { bounds ->
        with(density) {
            when (axis) {
                NazoNavigationSelectionAxis.Horizontal -> bounds.right.toDp().value
                NazoNavigationSelectionAxis.Vertical -> bounds.bottom.toDp().value
            }
        }
    }
    val edges = rememberSlidingIndicatorEdges(
        selectionKey = selected.ordinal,
        targetLeading = targetLeading,
        targetTrailing = targetTrailing,
        reduceMotionOverride = reduceMotion,
    )
    if (target == null) return

    val targetLeft = with(density) { target.left.toDp() }
    val targetTop = with(density) { target.top.toDp() }
    val targetWidth = with(density) { target.width.toDp() }
    val targetHeight = with(density) { target.height.toDp() }
    val indicatorExtent = (edges.trailing - edges.leading).coerceAtLeast(1f).dp
    Box(
        modifier = when (axis) {
            NazoNavigationSelectionAxis.Horizontal -> Modifier
                .offset(x = edges.leading.dp, y = targetTop)
                .width(indicatorExtent)
                .height(targetHeight)
            NazoNavigationSelectionAxis.Vertical -> Modifier
                .offset(x = targetLeft, y = edges.leading.dp)
                .width(targetWidth)
                .height(indicatorExtent)
        }
            .graphicsLayer { alpha = edges.alpha }
            .background(NazoPrimary, shape),
    )
}

@Composable
private fun NavItems(
    selected: NazoTab,
    isFloating: Boolean,
    itemSpacing: Dp,
    reduceMotion: Boolean,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    var homeBounds by remember(isFloating) { mutableStateOf<Rect?>(null) }
    var settingsBounds by remember(isFloating) { mutableStateOf<Rect?>(null) }
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val selectedLabelStyle = MaterialTheme.typography.bodyMedium.copy(
        fontWeight = FontWeight.SemiBold,
    )
    val homeLabelSize = remember(textMeasurer, selectedLabelStyle) {
        textMeasurer.measure(text = "Home", style = selectedLabelStyle, maxLines = 1).size
    }
    val settingsLabelSize = remember(textMeasurer, selectedLabelStyle) {
        textMeasurer.measure(text = "Settings", style = selectedLabelStyle, maxLines = 1).size
    }
    val floatingTargets = with(density) {
        val iconSize = NAV_ICON_SIZE.toPx()
        val verticalPadding = NAV_ITEM_VERTICAL_PADDING.toPx() * 2f
        nazoFloatingBarSelectionBounds(
            collapsedItemWidthPx = iconSize + NAV_ITEM_HORIZONTAL_PADDING.toPx() * 2f,
            homeLabelWidthPx = NAV_LABEL_GAP.toPx() + homeLabelSize.width,
            settingsLabelWidthPx = NAV_LABEL_GAP.toPx() + settingsLabelSize.width,
            homeExpandedHeightPx = verticalPadding + maxOf(iconSize, homeLabelSize.height.toFloat()),
            settingsExpandedHeightPx = verticalPadding + maxOf(iconSize, settingsLabelSize.height.toFloat()),
            itemSpacingPx = itemSpacing.toPx(),
        )
    }
    val indicatorHomeBounds = if (isFloating) floatingTargets.home else homeBounds
    val indicatorSettingsBounds = if (isFloating) floatingTargets.settings else settingsBounds
    Box {
        NazoNavigationSelectionIndicator(
            selected = selected,
            homeBounds = indicatorHomeBounds,
            settingsBounds = indicatorSettingsBounds,
            axis = nazoNavigationSelectionAxis(landscape = false),
            reduceMotion = reduceMotion,
            shape = RoundedCornerShape(50),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NazoNavItem(
                icon = Icons.Filled.Home,
                label = "Home",
                selected = selected == NazoTab.Home,
                isFloating = isFloating,
                reduceMotion = reduceMotion,
                modifier = if (isFloating) Modifier else Modifier.onGloballyPositioned {
                    homeBounds = it.boundsInParent()
                },
                onClick = onHomeClick,
            )
            NazoNavItem(
                icon = Icons.Filled.Settings,
                label = "Settings",
                selected = selected == NazoTab.Settings,
                isFloating = isFloating,
                reduceMotion = reduceMotion,
                modifier = if (isFloating) Modifier else Modifier.onGloballyPositioned {
                    settingsBounds = it.boundsInParent()
                },
                onClick = onSettingsClick,
            )
        }
    }
}

@Composable
private fun NazoNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    isFloating: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val targetTint = if (selected) NazoOnPrimary else NazoTextSecondary
    val animatedTint by animateColorAsState(
        targetValue = targetTint,
        animationSpec = if (reduceMotion) snap() else {
            tween(TAB_ANIM_MS, easing = FastOutSlowInEasing)
        },
        label = "nav_tint",
    )
    val labelAnimationMillis = if (reduceMotion) 1 else TAB_ANIM_MS

    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current
    val shape = rememberNazoPillCornerMorphShape(interactionSource)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = indication,
            ) {
                Haptics.light(context)
                onClick()
            }
            .padding(
                horizontal = NAV_ITEM_HORIZONTAL_PADDING,
                vertical = NAV_ITEM_VERTICAL_PADDING,
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = animatedTint,
            modifier = Modifier.size(NAV_ICON_SIZE),
        )

        // Floating navigation keeps only the selected label. Its reveal still
        // shapes the compact capsule, but the highlight travels toward the
        // pre-measured FINAL bounds instead of chasing this changing width.
        AnimatedVisibility(
            visible = !isFloating || selected,
            enter = expandHorizontally(
                animationSpec = tween(labelAnimationMillis, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Start,
            ) + fadeIn(animationSpec = tween(labelAnimationMillis)),
            exit = shrinkHorizontally(
                animationSpec = tween(labelAnimationMillis, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Start,
            ) + fadeOut(animationSpec = tween((labelAnimationMillis / 2).coerceAtLeast(1))),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(NAV_LABEL_GAP))
                Text(
                    text = label,
                    color = animatedTint,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}
