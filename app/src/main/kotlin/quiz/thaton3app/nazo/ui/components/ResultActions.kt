package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

/** An optional replay/Home alternative that sits above the primary result action. */
data class ResultAlternativeAction(
    val label: String,
    val icon: ImageVector,
    val accent: Boolean,
    val onClick: () -> Unit,
)

/**
 * Balances result utilities without leaving a single orphan tile. Three short
 * destinations share one row; four actions become a stable two-by-two grid.
 */
internal fun resultSupportActionRowSizes(actionCount: Int): List<Int> = when {
    actionCount <= 0 -> emptyList()
    actionCount <= 3 -> listOf(actionCount)
    actionCount % 2 == 0 -> List(actionCount / 2) { 2 }
    else -> listOf(3) + List((actionCount - 3) / 2) { 2 }
}

private sealed interface ResultSupportItem {
    data class Destination(
        val label: String,
        val icon: ImageVector,
        val accent: Boolean,
        val onClick: () -> Unit,
    ) : ResultSupportItem

    data class Share(val content: ShareResultCardContent) : ResultSupportItem
}

/**
 * Shared hierarchy for every game result:
 *
 *  1. compact alternatives/navigation/share in a balanced row or grid;
 *  2. the privacy promise attached to Share;
 *  3. one full-width primary action at the bottom, closest to the thumb.
 *
 * Moving Review, Home, and Share beside one another removes the old stack of
 * full-width bricks while keeping every destination visible. The filled action
 * remains unmistakable and long replay/practice labels retain the full width.
 */
@Composable
fun ResultActionLayout(
    shareContent: ShareResultCardContent,
    onReviewAnswers: (() -> Unit)?,
    onHomeClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    alternativeAction: ResultAlternativeAction? = null,
    primaryAction: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ResultSupportActions(
            shareContent = shareContent,
            alternativeAction = alternativeAction,
            onReviewAnswers = onReviewAnswers,
            onHomeClick = onHomeClick,
        )
        Spacer(Modifier.height(12.dp))
        primaryAction()
    }
}

@Composable
private fun ResultSupportActions(
    shareContent: ShareResultCardContent,
    alternativeAction: ResultAlternativeAction?,
    onReviewAnswers: (() -> Unit)?,
    onHomeClick: (() -> Unit)?,
) {
    val context = LocalContext.current
    val actions = buildList<ResultSupportItem> {
        alternativeAction?.let { alternative ->
            add(
                ResultSupportItem.Destination(
                    label = alternative.label,
                    icon = alternative.icon,
                    accent = alternative.accent,
                    onClick = alternative.onClick,
                )
            )
        }
        onReviewAnswers?.let { review ->
            add(
                ResultSupportItem.Destination(
                    label = "Review",
                    icon = Icons.Filled.FactCheck,
                    accent = false,
                    onClick = review,
                )
            )
        }
        onHomeClick?.let { home ->
            add(
                ResultSupportItem.Destination(
                    label = "Home",
                    icon = Icons.Outlined.Home,
                    accent = false,
                    onClick = home,
                )
            )
        }
        add(ResultSupportItem.Share(shareContent))
    }

    var actionIndex = 0
    val rows = resultSupportActionRowSizes(actions.size)
    rows.forEachIndexed { rowIndex, rowSize ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(rowSize) {
                when (val action = actions[actionIndex++]) {
                    is ResultSupportItem.Destination -> ResultCompactActionButton(
                        label = action.label,
                        icon = action.icon,
                        accent = action.accent,
                        onClick = {
                            Haptics.light(context)
                            action.onClick()
                        },
                        modifier = Modifier.weight(1f),
                    )

                    is ResultSupportItem.Share -> ShareResultButton(
                        content = action.content,
                        compact = true,
                        showPrivacyNote = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (rowIndex < rows.lastIndex) Spacer(Modifier.height(8.dp))
    }

    Spacer(Modifier.height(7.dp))
    Text(
        text = RESULT_CARD_PRIVACY_NOTE,
        modifier = Modifier.fillMaxWidth(),
        color = NazoTextSecondary,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ResultCompactActionButton(
    label: String,
    icon: ImageVector,
    accent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (accent) NazoPrimary else NazoTextPrimary
    NazoSecondaryButton(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        containerColor = NazoBackground,
        muted = !accent,
        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
