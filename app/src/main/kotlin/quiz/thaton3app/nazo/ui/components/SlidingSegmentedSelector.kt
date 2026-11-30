package quiz.thaton3app.nazo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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

/**
 * Equal-width segmented selector with one physical indicator instead of one
 * independently fading background per option.
 *
 * The edge facing the destination uses a quicker spring while the rear edge
 * follows with a softer spring. Long jumps therefore stretch in their travel
 * direction, glide across the rail, and settle back to one segment.
 */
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
    val reduceMotion = rememberSystemReduceMotion()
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
            val currentIndex = selectedIndex?.coerceIn(0, optionCount - 1)
            val initialIndex = currentIndex ?: 0
            val leadingEdge = remember(optionCount, maxWidth.value) {
                Animatable(initialIndex * segmentWidth)
            }
            val trailingEdge = remember(optionCount, maxWidth.value) {
                Animatable((initialIndex + 1) * segmentWidth)
            }
            var previousIndex by remember(optionCount, maxWidth.value) {
                mutableIntStateOf(initialIndex)
            }
            var hadVisibleSelection by remember(optionCount, maxWidth.value) {
                androidx.compose.runtime.mutableStateOf(currentIndex != null)
            }
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (currentIndex == null) 0f else 1f,
                animationSpec = if (reduceMotion) snap() else tween(120),
                label = "slidingSelectionIndicatorAlpha",
            )

            LaunchedEffect(currentIndex, reduceMotion, segmentWidth) {
                if (currentIndex == null) {
                    hadVisibleSelection = false
                    return@LaunchedEffect
                }
                val targetLeading = currentIndex * segmentWidth
                val targetTrailing = (currentIndex + 1) * segmentWidth
                if (reduceMotion || !hadVisibleSelection) {
                    leadingEdge.snapTo(targetLeading)
                    trailingEdge.snapTo(targetTrailing)
                    previousIndex = currentIndex
                    hadVisibleSelection = true
                    return@LaunchedEffect
                }

                val direction = slidingSelectionDirection(previousIndex, currentIndex)
                previousIndex = currentIndex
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
                launch {
                    leadingEdge.animateTo(
                        targetValue = targetLeading,
                        animationSpec = when (direction) {
                            SlidingSelectionDirection.TowardStart -> frontEdgeSpring
                            SlidingSelectionDirection.TowardEnd -> rearEdgeSpring
                            SlidingSelectionDirection.Stationary -> settledSpring
                        },
                    )
                }
                launch {
                    trailingEdge.animateTo(
                        targetValue = targetTrailing,
                        animationSpec = when (direction) {
                            SlidingSelectionDirection.TowardStart -> rearEdgeSpring
                            SlidingSelectionDirection.TowardEnd -> frontEdgeSpring
                            SlidingSelectionDirection.Stationary -> settledSpring
                        },
                    )
                }
            }

            val indicatorWidth = (trailingEdge.value - leadingEdge.value)
                .coerceAtLeast(segmentWidth * 0.55f)
            Box(
                modifier = Modifier
                    .offset(x = leadingEdge.value.dp)
                    .width(indicatorWidth.dp)
                    .fillMaxHeight()
                    .graphicsLayer { alpha = indicatorAlpha }
                    .background(indicatorColor, indicatorShape),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                content = content,
            )
        }
    }
}
