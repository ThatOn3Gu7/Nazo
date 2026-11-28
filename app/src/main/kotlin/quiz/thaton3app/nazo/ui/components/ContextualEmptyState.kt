package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal enum class ContextualEmptyState {
    PracticeClear,
    HistoryEmpty,
    ProviderMissing,
    DailyComplete,
}

internal data class ContextualEmptyStateCopy(
    val title: String,
    val supporting: String,
)

internal fun contextualEmptyStateCopy(
    state: ContextualEmptyState,
    dailyScore: Int = 0,
    dailyTotal: Int = 5,
    dailyBonus: Int = 0,
): ContextualEmptyStateCopy = when (state) {
    ContextualEmptyState.PracticeClear -> ContextualEmptyStateCopy(
        title = "Practice deck clear",
        supporting = "Missed questions will wait here for a focused retry.",
    )
    ContextualEmptyState.HistoryEmpty -> ContextualEmptyStateCopy(
        title = "No play history yet",
        supporting = "Finish a game to begin charting accuracy, mastery, streaks, and XP.",
    )
    ContextualEmptyState.ProviderMissing -> ContextualEmptyStateCopy(
        title = "No AI provider configured",
        supporting = "Add an API key and choose a model to generate fresh online quizzes.",
    )
    ContextualEmptyState.DailyComplete -> ContextualEmptyStateCopy(
        title = "Daily Ladder cleared",
        supporting = buildString {
            append("$dailyScore/${dailyTotal.coerceAtLeast(0)} at the summit")
            if (dailyBonus > 0) append(" · +$dailyBonus XP secured")
            append(". Come back tomorrow for a new climb.")
        },
    )
}

/**
 * Small theme-aware drawings for states that previously collapsed into plain
 * text or disappeared completely. They are static by design: the illustration
 * adds identity without starting another motion clock or requiring an asset.
 */
@Composable
internal fun ContextualEmptyStateArtwork(
    state: ContextualEmptyState,
    modifier: Modifier = Modifier,
    accent: Color = NazoPrimary,
) {
    val surface = NazoSurface
    val surfaceVariant = NazoSurfaceVariant
    val muted = NazoTextSecondary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val unit = minOf(w, h)
        val stroke = (unit * 0.026f).coerceAtLeast(1f)
        val outline = Stroke(
            width = stroke,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val round = CornerRadius(unit * 0.1f)

        drawCircle(
            color = accent.copy(alpha = 0.09f),
            radius = unit * 0.46f,
            center = Offset(w * 0.5f, h * 0.51f),
        )

        when (state) {
            ContextualEmptyState.PracticeClear -> {
                val tray = Path().apply {
                    moveTo(w * 0.18f, h * 0.34f)
                    lineTo(w * 0.27f, h * 0.73f)
                    quadraticBezierTo(w * 0.29f, h * 0.81f, w * 0.39f, h * 0.81f)
                    lineTo(w * 0.61f, h * 0.81f)
                    quadraticBezierTo(w * 0.71f, h * 0.81f, w * 0.73f, h * 0.73f)
                    lineTo(w * 0.82f, h * 0.34f)
                }
                drawPath(tray, color = muted.copy(alpha = 0.7f), style = outline)
                drawLine(
                    color = muted.copy(alpha = 0.42f),
                    start = Offset(w * 0.25f, h * 0.61f),
                    end = Offset(w * 0.75f, h * 0.61f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = surface,
                    radius = unit * 0.22f,
                    center = Offset(w * 0.5f, h * 0.43f),
                )
                drawCircle(
                    color = accent.copy(alpha = 0.16f),
                    radius = unit * 0.2f,
                    center = Offset(w * 0.5f, h * 0.43f),
                )
                drawCircle(
                    color = accent,
                    radius = unit * 0.2f,
                    center = Offset(w * 0.5f, h * 0.43f),
                    style = outline,
                )
                val check = Path().apply {
                    moveTo(w * 0.39f, h * 0.43f)
                    lineTo(w * 0.47f, h * 0.52f)
                    lineTo(w * 0.63f, h * 0.32f)
                }
                drawPath(check, color = accent, style = outline)
                drawCircle(accent.copy(alpha = 0.65f), unit * 0.025f, Offset(w * 0.24f, h * 0.22f))
                drawCircle(accent.copy(alpha = 0.45f), unit * 0.018f, Offset(w * 0.78f, h * 0.18f))
            }

            ContextualEmptyState.HistoryEmpty -> {
                drawRoundRect(
                    color = surfaceVariant.copy(alpha = 0.78f),
                    topLeft = Offset(w * 0.2f, h * 0.18f),
                    size = Size(w * 0.55f, h * 0.57f),
                    cornerRadius = round,
                )
                drawRoundRect(
                    color = muted.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.2f, h * 0.18f),
                    size = Size(w * 0.55f, h * 0.57f),
                    cornerRadius = round,
                    style = outline,
                )
                drawRoundRect(
                    color = surface,
                    topLeft = Offset(w * 0.27f, h * 0.25f),
                    size = Size(w * 0.55f, h * 0.57f),
                    cornerRadius = round,
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.27f, h * 0.25f),
                    size = Size(w * 0.55f, h * 0.57f),
                    cornerRadius = round,
                    style = outline,
                )
                val path = Path().apply {
                    moveTo(w * 0.35f, h * 0.65f)
                    lineTo(w * 0.45f, h * 0.53f)
                    lineTo(w * 0.57f, h * 0.59f)
                    lineTo(w * 0.73f, h * 0.38f)
                }
                drawPath(path, color = accent, style = outline)
                listOf(
                    Offset(w * 0.35f, h * 0.65f),
                    Offset(w * 0.45f, h * 0.53f),
                    Offset(w * 0.57f, h * 0.59f),
                    Offset(w * 0.73f, h * 0.38f),
                ).forEach { point ->
                    drawCircle(surface, unit * 0.035f, point)
                    drawCircle(accent, unit * 0.035f, point, style = outline)
                }
            }

            ContextualEmptyState.ProviderMissing -> {
                val nodes = listOf(
                    Offset(w * 0.2f, h * 0.3f),
                    Offset(w * 0.8f, h * 0.28f),
                    Offset(w * 0.79f, h * 0.73f),
                )
                nodes.forEach { point ->
                    drawCircle(accent.copy(alpha = 0.13f), unit * 0.075f, point)
                    drawCircle(accent.copy(alpha = 0.65f), unit * 0.075f, point, style = outline)
                }
                drawLine(
                    muted.copy(alpha = 0.4f),
                    Offset(w * 0.27f, h * 0.33f),
                    Offset(w * 0.37f, h * 0.39f),
                    stroke,
                    StrokeCap.Round,
                )
                drawLine(
                    muted.copy(alpha = 0.4f),
                    Offset(w * 0.63f, h * 0.39f),
                    Offset(w * 0.72f, h * 0.32f),
                    stroke,
                    StrokeCap.Round,
                )
                drawLine(
                    muted.copy(alpha = 0.4f),
                    Offset(w * 0.63f, h * 0.63f),
                    Offset(w * 0.72f, h * 0.7f),
                    stroke,
                    StrokeCap.Round,
                )
                drawRoundRect(
                    color = surface,
                    topLeft = Offset(w * 0.35f, h * 0.28f),
                    size = Size(w * 0.3f, h * 0.48f),
                    cornerRadius = round,
                )
                drawRoundRect(
                    color = accent.copy(alpha = 0.75f),
                    topLeft = Offset(w * 0.35f, h * 0.28f),
                    size = Size(w * 0.3f, h * 0.48f),
                    cornerRadius = round,
                    style = outline,
                )
                drawCircle(
                    color = accent.copy(alpha = 0.16f),
                    radius = unit * 0.075f,
                    center = Offset(w * 0.5f, h * 0.45f),
                )
                drawCircle(
                    color = accent,
                    radius = unit * 0.075f,
                    center = Offset(w * 0.5f, h * 0.45f),
                    style = outline,
                )
                drawLine(
                    color = accent,
                    start = Offset(w * 0.5f, h * 0.52f),
                    end = Offset(w * 0.5f, h * 0.64f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }

            ContextualEmptyState.DailyComplete -> {
                val mountain = Path().apply {
                    moveTo(w * 0.1f, h * 0.79f)
                    lineTo(w * 0.37f, h * 0.42f)
                    lineTo(w * 0.52f, h * 0.62f)
                    lineTo(w * 0.7f, h * 0.27f)
                    lineTo(w * 0.91f, h * 0.79f)
                    close()
                }
                drawPath(mountain, color = accent.copy(alpha = 0.12f))
                drawPath(mountain, color = accent.copy(alpha = 0.78f), style = outline)
                drawLine(
                    color = accent,
                    start = Offset(w * 0.7f, h * 0.27f),
                    end = Offset(w * 0.7f, h * 0.09f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                val flag = Path().apply {
                    moveTo(w * 0.7f, h * 0.1f)
                    lineTo(w * 0.84f, h * 0.16f)
                    lineTo(w * 0.7f, h * 0.22f)
                    close()
                }
                drawPath(flag, color = accent.copy(alpha = 0.8f))
                drawCircle(
                    color = surface,
                    radius = unit * 0.14f,
                    center = Offset(w * 0.45f, h * 0.48f),
                )
                drawCircle(
                    color = accent.copy(alpha = 0.16f),
                    radius = unit * 0.13f,
                    center = Offset(w * 0.45f, h * 0.48f),
                )
                val check = Path().apply {
                    moveTo(w * 0.38f, h * 0.48f)
                    lineTo(w * 0.43f, h * 0.54f)
                    lineTo(w * 0.53f, h * 0.41f)
                }
                drawPath(check, color = accent, style = outline)
            }
        }
    }
}

@Composable
internal fun ContextualEmptyStateCard(
    state: ContextualEmptyState,
    modifier: Modifier = Modifier,
    accent: Color = NazoPrimary,
    copy: ContextualEmptyStateCopy = contextualEmptyStateCopy(state),
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurfaceVariant.copy(alpha = 0.72f), shape)
            .border(1.dp, accent.copy(alpha = 0.24f), shape)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContextualEmptyStateArtwork(
            state = state,
            accent = accent,
            modifier = Modifier.size(width = 82.dp, height = 64.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = copy.title,
                style = MaterialTheme.typography.titleSmall,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = copy.supporting,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
    }
}
