package quiz.thaton3app.nazo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import quiz.thaton3app.nazo.ui.theme.NazoPillUnselected
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal enum class SlidingSelectionDirection { Stationary, TowardStart, TowardEnd }

internal fun slidingSelectionDirection(
    previousIndex: Int,
    selectedIndex: Int,
): SlidingSelectionDirection = when {
    selectedIndex > previousIndex -> SlidingSelectionDirection.TowardEnd
    selectedIndex < previousIndex -> SlidingSelectionDirection.TowardStart
    else -> SlidingSelectionDirection.Stationary
}

internal data class SlidingIndicatorEdges(
    val leading: Float,
    val trailing: Float,
    val alpha: Float,
)

/**
 * Drives either axis of a physical indicator between arbitrary measured bounds.
 * The destination-facing edge uses a quicker spring while the rear edge follows
 * with a softer spring, producing the same elastic travel for equal segments
 * and variable-size navigation items.
 */
@Composable
internal fun rememberSlidingIndicatorEdges(
    selectionKey: Int?,
    targetLeading: Float?,
    targetTrailing: Float?,
    reduceMotionOverride: Boolean? = null,
): SlidingIndicatorEdges {
    val systemReduceMotion = rememberSystemReduceMotion()
    val reduceMotion = reduceMotionOverride ?: systemReduceMotion
    val hasTarget = selectionKey != null && targetLeading != null && targetTrailing != null
    val normalizedLeading = if (targetLeading != null && targetTrailing != null) {
        minOf(targetLeading, targetTrailing)
    } else {
        null
    }
    val normalizedTrailing = if (targetLeading != null && targetTrailing != null) {
        maxOf(targetLeading, targetTrailing)
    } else {
        null
    }
    val initialLeading = normalizedLeading ?: 0f
    val initialTrailing = normalizedTrailing ?: initialLeading
    val leadingEdge = remember { Animatable(initialLeading) }
    val trailingEdge = remember { Animatable(initialTrailing) }
    var previousSelectionKey by remember { mutableIntStateOf(selectionKey ?: 0) }
    var activeDirection by remember {
        mutableStateOf(SlidingSelectionDirection.Stationary)
    }
    var hadVisibleSelection by remember { mutableStateOf(hasTarget) }
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (hasTarget) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(120),
        label = "slidingSelectionIndicatorAlpha",
    )

    LaunchedEffect(
        selectionKey,
        normalizedLeading,
        normalizedTrailing,
        reduceMotion,
    ) {
        if (!hasTarget || selectionKey == null ||
            normalizedLeading == null || normalizedTrailing == null
        ) {
            hadVisibleSelection = false
            return@LaunchedEffect
        }
        if (reduceMotion || !hadVisibleSelection) {
            leadingEdge.snapTo(normalizedLeading)
            trailingEdge.snapTo(normalizedTrailing)
            previousSelectionKey = selectionKey
            activeDirection = SlidingSelectionDirection.Stationary
            hadVisibleSelection = true
            return@LaunchedEffect
        }

        val direction = if (previousSelectionKey != selectionKey) {
            slidingSelectionDirection(previousSelectionKey, selectionKey).also {
                activeDirection = it
                previousSelectionKey = selectionKey
            }
        } else {
            // Variable-size targets (the floating navigation labels) can keep
            // changing while the selection travels. Preserve the original
            // direction so those measurement updates do not flatten the
            // front-edge/rear-edge stretch into a stationary resize.
            activeDirection
        }
        val frontEdgeSpring = spring<Float>(
            dampingRatio = 0.78f,
            stiffness = 620f,
        )
        val rearEdgeSpring = spring<Float>(
            dampingRatio = 0.90f,
            stiffness = 320f,
        )
        val settledSpring = spring<Float>(
            dampingRatio = 0.86f,
            stiffness = 480f,
        )
        val leadingAnimation = launch {
            leadingEdge.animateTo(
                targetValue = normalizedLeading,
                animationSpec = when (direction) {
                    SlidingSelectionDirection.TowardStart -> frontEdgeSpring
                    SlidingSelectionDirection.TowardEnd -> rearEdgeSpring
                    SlidingSelectionDirection.Stationary -> settledSpring
                },
            )
        }
        val trailingAnimation = launch {
            trailingEdge.animateTo(
                targetValue = normalizedTrailing,
                animationSpec = when (direction) {
                    SlidingSelectionDirection.TowardStart -> rearEdgeSpring
                    SlidingSelectionDirection.TowardEnd -> frontEdgeSpring
                    SlidingSelectionDirection.Stationary -> settledSpring
                },
            )
        }
        leadingAnimation.join()
        trailingAnimation.join()
        if (previousSelectionKey == selectionKey) {
            activeDirection = SlidingSelectionDirection.Stationary
        }
    }

    return SlidingIndicatorEdges(
        leading = leadingEdge.value,
        trailing = trailingEdge.value,
        alpha = indicatorAlpha,
    )
}

@Composable
private fun rememberSlidingIndicatorEdges(
    optionCount: Int,
    selectedIndex: Int?,
    indicatorExtent: Float,
    stepExtent: Float,
): SlidingIndicatorEdges {
    val currentIndex = selectedIndex?.coerceIn(0, optionCount - 1)
    val targetLeading = currentIndex?.times(stepExtent)
    return rememberSlidingIndicatorEdges(
        selectionKey = currentIndex,
        targetLeading = targetLeading,
        targetTrailing = targetLeading?.plus(indicatorExtent),
    )
}

/** Equal-width horizontal selector with one elastic, traveling indicator. */
@Composable
internal fun NazoSlidingSegmentedRow(
    optionCount: Int,
    selectedIndex: Int?,
    segmentHeight: Dp,
    modifier: Modifier = Modifier,
    containerColor: Color = NazoPillUnselected.copy(alpha = 0.58f),
    borderColor: Color = NazoTextSecondary.copy(alpha = 0.10f),
    indicatorColor: Color = NazoPrimary,
    railShape: Shape = RoundedCornerShape(18.dp),
    indicatorShape: Shape = RoundedCornerShape(14.dp),
    content: @Composable RowScope.() -> Unit,
) {
    require(optionCount > 0)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(segmentHeight + 8.dp)
            .clip(railShape)
            .background(containerColor, railShape)
            .border(1.dp, borderColor, railShape)
            .padding(4.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val segmentWidth = maxWidth.value / optionCount
            val edges = rememberSlidingIndicatorEdges(
                optionCount = optionCount,
                selectedIndex = selectedIndex,
                indicatorExtent = segmentWidth,
                stepExtent = segmentWidth,
            )
            val indicatorWidth = (edges.trailing - edges.leading)
                .coerceAtLeast(segmentWidth * 0.55f)
            Box(
                modifier = Modifier
                    .offset(x = edges.leading.dp)
                    .width(indicatorWidth.dp)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = edges.alpha }
                    .background(indicatorColor, indicatorShape),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                content = content,
            )
        }
    }
}

/** Equal-height vertical selector using the same elastic travel as the row. */
@Composable
internal fun NazoSlidingSegmentedColumn(
    optionCount: Int,
    selectedIndex: Int?,
    segmentHeight: Dp,
    itemSpacing: Dp = 0.dp,
    modifier: Modifier = Modifier,
    containerColor: Color = NazoPillUnselected.copy(alpha = 0.58f),
    borderColor: Color = NazoTextSecondary.copy(alpha = 0.10f),
    indicatorColor: Color = NazoPrimary,
    railShape: Shape = RoundedCornerShape(18.dp),
    indicatorShape: Shape = RoundedCornerShape(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    require(optionCount > 0)
    val contentHeight = (
        segmentHeight.value * optionCount + itemSpacing.value * (optionCount - 1)
    ).dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(contentHeight + 8.dp)
            .clip(railShape)
            .background(containerColor, railShape)
            .border(1.dp, borderColor, railShape)
            .padding(4.dp),
    ) {
        val segmentHeightValue = segmentHeight.value
        val stepHeightValue = segmentHeightValue + itemSpacing.value
        val edges = rememberSlidingIndicatorEdges(
            optionCount = optionCount,
            selectedIndex = selectedIndex,
            indicatorExtent = segmentHeightValue,
            stepExtent = stepHeightValue,
        )
        val indicatorHeight = (edges.trailing - edges.leading)
            .coerceAtLeast(segmentHeightValue * 0.55f)
        Box(
            modifier = Modifier
                .offset(y = edges.leading.dp)
                .height(indicatorHeight.dp)
                .fillMaxWidth()
                .graphicsLayer { alpha = edges.alpha }
                .background(indicatorColor, indicatorShape),
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            content = content,
        )
    }
}
