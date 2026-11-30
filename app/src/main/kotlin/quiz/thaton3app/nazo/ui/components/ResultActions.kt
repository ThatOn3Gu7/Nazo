package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary

/**
 * Quiet destinations that follow the one primary Results action.
 *
 * Review and Home use one shared compact row everywhere they can coexist. A
 * result with only one utility action keeps the familiar full-width control.
 * This leaves Rematch/Replay or Practice misses as the single accent action,
 * while navigation and inspection remain visible without competing with it.
 */
@Composable
fun ResultUtilityActions(
    onReviewAnswers: (() -> Unit)?,
    onHomeClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (onReviewAnswers == null && onHomeClick == null) return

    val context = LocalContext.current
    val paired = onReviewAnswers != null && onHomeClick != null
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (paired) 10.dp else 0.dp),
    ) {
        onReviewAnswers?.let { review ->
            ResultUtilityButton(
                label = "Review Answers",
                icon = {
                    Icon(
                        imageVector = Icons.Filled.FactCheck,
                        contentDescription = null,
                        tint = NazoTextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                },
                paired = paired,
                onClick = {
                    Haptics.light(context)
                    review()
                },
            )
        }
        onHomeClick?.let { home ->
            ResultUtilityButton(
                label = "Back to Home",
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        tint = NazoTextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                },
                paired = paired,
                onClick = {
                    Haptics.light(context)
                    home()
                },
            )
        }
    }
}

@Composable
private fun RowScope.ResultUtilityButton(
    label: String,
    icon: @Composable () -> Unit,
    paired: Boolean,
    onClick: () -> Unit,
) {
    NazoSecondaryButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(if (paired) 64.dp else 56.dp),
        containerColor = NazoBackground,
        muted = true,
        contentPadding = PaddingValues(
            horizontal = if (paired) 8.dp else 16.dp,
            vertical = 8.dp,
        ),
    ) {
        icon()
        Spacer(Modifier.width(if (paired) 6.dp else 8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
