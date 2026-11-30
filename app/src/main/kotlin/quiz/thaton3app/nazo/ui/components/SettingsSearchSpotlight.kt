package quiz.thaton3app.nazo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.delay
import quiz.thaton3app.nazo.ui.theme.NazoPrimary

data class SettingsSpotlightRequest(
    val targetId: String,
    val token: Int,
)

/**
 * Brings a settings control into view and briefly pulses only its outer edge.
 * The request token lets the same search result replay on a later visit.
 */
internal fun Modifier.settingsSearchSpotlight(
    targetId: String,
    request: SettingsSpotlightRequest?,
    cornerRadius: Dp = 18.dp,
): Modifier = composed {
    val requester = remember(targetId) { BringIntoViewRequester() }
    val edgeAlpha = remember(targetId) { Animatable(0f) }
    var targetSize by remember(targetId) { mutableStateOf(IntSize.Zero) }
    val view = LocalView.current
    val reduceMotion = rememberSystemReduceMotion()
    val active = request?.targetId == targetId

    LaunchedEffect(request) {
        if (!active) return@LaunchedEffect
        delay(if (reduceMotion) 1L else 180L)
        val systemBars = ViewCompat.getRootWindowInsets(view)?.getInsets(
            WindowInsetsCompat.Type.systemBars(),
        )
        val viewportHeight = (
            view.height - (systemBars?.top ?: 0) - (systemBars?.bottom ?: 0)
        ).coerceAtLeast(0)
        if (viewportHeight > 0 && targetSize.height > 0) {
            // Expanding the requested rectangle equally above and below asks
            // every enclosing scroll container to place the real control in
            // the viewport's centre. At either scroll limit Compose naturally
            // settles as close as possible, so bottom-most controls stay low
            // instead of attempting an impossible overscroll.
            val verticalSpace = (
                (viewportHeight - targetSize.height) / 2f
            ).coerceAtLeast(0f)
            requester.bringIntoView(
                Rect(
                    left = 0f,
                    top = -verticalSpace,
                    right = targetSize.width.toFloat(),
                    bottom = targetSize.height + verticalSpace,
                ),
            )
        } else {
            requester.bringIntoView()
        }
        edgeAlpha.snapTo(1f)
        if (reduceMotion) {
            delay(900L)
            edgeAlpha.snapTo(0f)
        } else {
            edgeAlpha.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 1_650
                    1f at 0
                    0.18f at 360
                    1f at 720
                    0.18f at 1_080
                    0f at 1_650
                },
            )
        }
    }

    this
        .bringIntoViewRequester(requester)
        .onSizeChanged { targetSize = it }
        .drawWithContent {
            drawContent()
            if (edgeAlpha.value > 0f) {
                val strokeWidth = 3.dp.toPx()
                drawRoundRect(
                    color = NazoPrimary.copy(alpha = edgeAlpha.value),
                    topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2f, strokeWidth / 2f),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - strokeWidth).coerceAtLeast(0f),
                        height = (size.height - strokeWidth).coerceAtLeast(0f),
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx()),
                    style = Stroke(width = strokeWidth),
                )
            }
        }
        .then(
            if (active) {
                Modifier.semantics { stateDescription = "Search result highlighted" }
            } else {
                Modifier
            },
        )
}
