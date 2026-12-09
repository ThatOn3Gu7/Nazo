package quiz.thaton3app.nazo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.data.settings.QuizCollection
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.NazoTransientMessage
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal const val COLLECTION_UNDO_WINDOW_MILLIS = 10_000L

internal data class PendingCollectionUndo(
    val collection: QuizCollection,
    val originalIndex: Int,
)

/** Shared, screen-owned collection removal action used by Home and Play Library. */
@Composable
internal fun BoxScope.CollectionUndoHost(
    pending: PendingCollectionUndo?,
    onUndo: (PendingCollectionUndo) -> Unit,
    bottomPadding: Dp = 16.dp,
) {
    NazoTransientMessage(
        value = pending,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(start = 20.dp, end = 20.dp, bottom = bottomPadding),
        label = "collectionRemovalUndo",
    ) { retained ->
        CollectionUndoBar(
            collection = retained.collection,
            undoAvailable = pending == retained,
            onUndo = { onUndo(retained) },
        )
    }
}

@Composable
private fun CollectionUndoBar(
    collection: QuizCollection,
    undoAvailable: Boolean,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .background(NazoSurface, shape)
            .border(1.dp, NazoPrimary.copy(alpha = 0.28f), shape)
            .padding(start = 13.dp, top = 10.dp, end = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(NazoPrimary.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Restore,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Collection removed",
                style = MaterialTheme.typography.labelLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = quizCollectionPresetSummary(collection),
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        NazoSecondaryButton(
            onClick = onUndo,
            enabled = undoAvailable,
            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Restore,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("Undo")
        }
    }
}
