package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoErrorBg
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal data class GameplayHeaderState(
    val modeLabel: String,
    val progressLabel: String,
    val contextLabel: String,
    val playerLabel: String? = null,
    val scoreLabel: String? = null,
    val timerSeconds: Int? = null,
    val sourceLabel: String? = null,
)

internal enum class GameplayHeaderMetricKind { Player, Score, Timer }

internal data class GameplayHeaderMetric(
    val kind: GameplayHeaderMetricKind,
    val label: String,
)

internal fun gameplayHeaderTimerLabel(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    return if (safe >= 60) {
        "${safe / 60}:${(safe % 60).toString().padStart(2, '0')}"
    } else {
        "${safe}s"
    }
}

/** Player identity leads, score follows, and the live timer stays at the edge. */
internal fun gameplayHeaderMetrics(state: GameplayHeaderState): List<GameplayHeaderMetric> =
    buildList {
        state.playerLabel?.takeIf { it.isNotBlank() }?.let {
            add(GameplayHeaderMetric(GameplayHeaderMetricKind.Player, it))
        }
        state.scoreLabel?.takeIf { it.isNotBlank() }?.let {
            add(GameplayHeaderMetric(GameplayHeaderMetricKind.Score, it))
        }
        state.timerSeconds?.let {
            add(GameplayHeaderMetric(GameplayHeaderMetricKind.Timer, gameplayHeaderTimerLabel(it)))
        }
    }

/**
 * Shared orientation surface for every active game. Mode and progress lead;
 * context follows; player, score, timer, and optional mode actions occupy one
 * predictable metric row beneath them.
 */
@Composable
internal fun NazoGameplayHeader(
    state: GameplayHeaderState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeContentDescription: String = "Close",
    actionContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val metrics = remember(state) { gameplayHeaderMetrics(state) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val inlineMetrics = maxWidth >= 600.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            val closeInteraction = remember {
                androidx.compose.foundation.interaction.MutableInteractionSource()
            }
            val closeShape = rememberNazoPillCornerMorphShape(
                interactionSource = closeInteraction,
                pressedCornerPercent = 28f,
            )
            IconButton(
                onClick = onClose,
                interactionSource = closeInteraction,
                modifier = Modifier
                    .size(40.dp)
                    .clip(closeShape)
                    .background(NazoSurface, closeShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = closeContentDescription,
                    tint = NazoTextSecondary,
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.modeLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = NazoPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    state.sourceLabel?.takeIf { it.isNotBlank() }?.let { source ->
                        Spacer(Modifier.size(7.dp))
                        Text(
                            text = source.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NazoPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(NazoPrimary.copy(alpha = 0.13f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = state.progressLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.contextLabel.isNotBlank()) {
                    Text(
                        text = state.contextLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!inlineMetrics && (metrics.isNotEmpty() || actionContent != null)) {
                    Spacer(Modifier.size(7.dp))
                    GameplayHeaderMetricRow(
                        metrics = metrics,
                        timerSeconds = state.timerSeconds,
                        actionContent = actionContent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (inlineMetrics && (metrics.isNotEmpty() || actionContent != null)) {
                Spacer(Modifier.size(12.dp))
                GameplayHeaderMetricRow(
                    metrics = metrics,
                    timerSeconds = state.timerSeconds,
                    actionContent = actionContent,
                )
            }
        }
    }
}

@Composable
private fun GameplayHeaderMetricRow(
    metrics: List<GameplayHeaderMetric>,
    timerSeconds: Int?,
    actionContent: (@Composable RowScope.() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        metrics.forEach { metric ->
            GameplayHeaderMetricChip(
                metric = metric,
                timerSeconds = timerSeconds,
            )
        }
        actionContent?.invoke(this)
    }
}

@Composable
private fun GameplayHeaderMetricChip(
    metric: GameplayHeaderMetric,
    timerSeconds: Int?,
) {
    val urgent = metric.kind == GameplayHeaderMetricKind.Timer &&
        timerSeconds != null && timerSeconds <= 5
    val accent = if (urgent) NazoError else NazoPrimary
    val background = if (urgent) NazoErrorBg else NazoPrimary.copy(alpha = 0.10f)
    val icon: ImageVector = when (metric.kind) {
        GameplayHeaderMetricKind.Player -> Icons.Filled.Groups
        GameplayHeaderMetricKind.Score -> Icons.Filled.Check
        GameplayHeaderMetricKind.Timer -> Icons.Filled.Schedule
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = metric.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (urgent) NazoError else NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
