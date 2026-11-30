package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PortraitGameplayFrameMaxWidth = 960.dp
private val LandscapeGameplayFrameMaxWidth = 1_200.dp
private val PortraitGameplayReadingMaxWidth = 720.dp
private val LandscapeGameplayReadingMaxWidth = 1_080.dp
private val GameplayReadingHorizontalInset = 20.dp

/** Full gameplay chrome may use this width for mode, progress, and live metrics. */
internal fun gameplayFrameMaxWidth(landscape: Boolean): Dp =
    if (landscape) LandscapeGameplayFrameMaxWidth else PortraitGameplayFrameMaxWidth

/** Questions, options, images, and explanations stay inside this readable lane. */
internal fun gameplayReadingMaxWidth(landscape: Boolean): Dp =
    if (landscape) LandscapeGameplayReadingMaxWidth else PortraitGameplayReadingMaxWidth

/** Reading surfaces that apply their own 20.dp horizontal inset use this outer width. */
internal fun gameplayReadingSurfaceMaxWidth(landscape: Boolean): Dp =
    gameplayReadingMaxWidth(landscape) +
        GameplayReadingHorizontalInset + GameplayReadingHorizontalInset

/**
 * Centers gameplay on wide windows without stretching reading content forever.
 * Callers keep mode and progress chrome in this wider frame, then constrain the
 * actual reading surface with [gameplayReadingMaxWidth].
 */
@Composable
internal fun NazoGameplayFrame(
    landscape: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .widthIn(max = gameplayFrameMaxWidth(landscape))
            .fillMaxWidth(),
        content = content,
    )
}
