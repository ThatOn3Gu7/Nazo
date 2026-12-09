package quiz.thaton3app.nazo.ui.screens

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.zIndex
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import quiz.thaton3app.nazo.data.settings.QuizCollection
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

internal const val COLLECTION_UNDO_WINDOW_MILLIS = 10_000L
private const val COLLECTION_UNDO_EXIT_MILLIS = 220L

internal data class PendingCollectionUndo(
    val collection: QuizCollection,
    val originalIndex: Int,
    val expiresAtElapsedMillis: Long,
) {
    val key: String
        get() = "${collection.id}:$expiresAtElapsedMillis"
}

/**
 * Screen-local pending removals plus the full collection order they came from.
 *
 * The retained order still includes collections waiting for Undo. That lets
 * several cards be restored in any order without later deletions collapsing
 * all of their former positions onto the same current-list index.
 */
internal class CollectionUndoState(
    initialCollections: List<QuizCollection>,
    private val nowElapsedMillis: () -> Long,
) {
    var pending by mutableStateOf<List<PendingCollectionUndo>>(emptyList())
        private set

    private var logicalOrder = initialCollections.map(QuizCollection::id)

    fun sync(collections: List<QuizCollection>) {
        logicalOrder = reconcileCollectionUndoOrder(
            retainedOrder = logicalOrder,
            activeOrder = collections.map(QuizCollection::id),
            pendingIds = pending.map { it.collection.id },
        )
    }

    fun delete(
        collection: QuizCollection,
        collections: List<QuizCollection>,
        onDelete: (QuizCollection) -> Boolean,
    ): Boolean {
        val originalIndex = collections.indexOfFirst { it.id == collection.id }
        if (originalIndex < 0) return false
        sync(collections)
        if (!onDelete(collection)) return false
        pending = pending.filterNot { it.collection.id == collection.id } +
            PendingCollectionUndo(
                collection = collection,
                originalIndex = originalIndex,
                expiresAtElapsedMillis = nowElapsedMillis() + COLLECTION_UNDO_WINDOW_MILLIS,
            )
        return true
    }

    fun restore(
        item: PendingCollectionUndo,
        collections: List<QuizCollection>,
        onRestore: (QuizCollection, Int) -> Boolean,
    ): Boolean {
        if (pending.none { it.key == item.key }) return false
        sync(collections)
        val activeIds = collections.map(QuizCollection::id).toSet()
        val logicalIndex = logicalOrder.indexOf(item.collection.id)
        val restoreIndex = if (logicalIndex >= 0) {
            logicalOrder.take(logicalIndex).count { it in activeIds }
        } else {
            item.originalIndex.coerceIn(0, collections.size)
        }
        if (!onRestore(item.collection, restoreIndex)) return false
        pending = pending.filterNot { it.key == item.key }
        return true
    }

    fun expire(item: PendingCollectionUndo) {
        if (pending.none { it.key == item.key }) return
        pending = pending.filterNot { it.key == item.key }
        logicalOrder = logicalOrder.filterNot { it == item.collection.id }
    }

    fun clear() {
        pending = emptyList()
        logicalOrder = emptyList()
    }

    fun remainingMillis(item: PendingCollectionUndo): Long =
        (item.expiresAtElapsedMillis - nowElapsedMillis()).coerceAtLeast(0L)
}

internal fun reconcileCollectionUndoOrder(
    retainedOrder: List<String>,
    activeOrder: List<String>,
    pendingIds: List<String>,
): List<String> {
    val allowed = (activeOrder + pendingIds).toSet()
    val result = retainedOrder.filter { it in allowed }.distinct().toMutableList()
    activeOrder.forEachIndexed { index, id ->
        if (id in result) return@forEachIndexed
        val next = activeOrder.drop(index + 1).firstOrNull { it in result }
        if (next != null) {
            result.add(result.indexOf(next), id)
        } else {
            val previous = activeOrder.take(index).lastOrNull { it in result }
            if (previous == null) result.add(id)
            else result.add(result.indexOf(previous) + 1, id)
        }
    }
    return result
}

internal fun collectionUndoProgress(
    expiresAtElapsedMillis: Long,
    nowElapsedMillis: Long,
): Float = ((expiresAtElapsedMillis - nowElapsedMillis).toFloat() /
    COLLECTION_UNDO_WINDOW_MILLIS.toFloat()).coerceIn(0f, 1f)

@Composable
internal fun rememberCollectionUndoState(
    collections: List<QuizCollection>,
): CollectionUndoState {
    val state = remember {
        CollectionUndoState(
            initialCollections = collections,
            nowElapsedMillis = { SystemClock.elapsedRealtime() },
        )
    }
    SideEffect { state.sync(collections) }

    val pending = state.pending
    LaunchedEffect(pending) {
        coroutineScope {
            pending.forEach { item ->
                launch {
                    delay(state.remainingMillis(item))
                    state.expire(item)
                }
            }
        }
    }
    return state
}

/** Shared, screen-owned collection removal stack used by Home and Play Library. */
@Composable
internal fun BoxScope.CollectionUndoHost(
    pending: List<PendingCollectionUndo>,
    onUndo: (PendingCollectionUndo) -> Unit,
    bottomPadding: Dp = 16.dp,
) {
    var retained by remember { mutableStateOf(pending) }
    SideEffect {
        val activeByKey = pending.associateBy(PendingCollectionUndo::key)
        val merged = retained.map { activeByKey[it.key] ?: it } +
            pending.filter { candidate -> retained.none { it.key == candidate.key } }
        if (merged != retained) retained = merged
    }
    LaunchedEffect(pending) {
        delay(COLLECTION_UNDO_EXIT_MILLIS)
        val activeKeys = pending.map(PendingCollectionUndo::key).toSet()
        retained = retained.filter { it.key in activeKeys }
    }

    val reduceMotion = rememberSystemReduceMotion()
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = bottomPadding)
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = if (reduceMotion) 90 else 220,
                    easing = FastOutSlowInEasing,
                ),
            ),
        verticalArrangement = Arrangement.spacedBy((-8).dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        retained.forEachIndexed { index, item ->
            key(item.key) {
                val available = pending.any { it.key == item.key }
                AnimatedVisibility(
                    visible = available,
                    modifier = Modifier.zIndex(index.toFloat()),
                    enter = if (reduceMotion) {
                        fadeIn(tween(90))
                    } else {
                        fadeIn(tween(160, easing = FastOutSlowInEasing)) +
                            expandVertically(
                                expandFrom = Alignment.Bottom,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                            )
                    },
                    exit = if (reduceMotion) {
                        fadeOut(tween(70))
                    } else {
                        fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                            shrinkVertically(
                                shrinkTowards = Alignment.Bottom,
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                            )
                    },
                    label = "collectionRemovalUndoCard",
                ) {
                    CollectionUndoBar(
                        pending = item,
                        undoAvailable = available,
                        onUndo = { onUndo(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionUndoBar(
    pending: PendingCollectionUndo,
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
            .padding(start = 11.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(NazoPrimary.copy(alpha = 0.14f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Restore,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Collection removed",
                style = MaterialTheme.typography.labelLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = quizCollectionPresetSummary(pending.collection),
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        TimedUndoButton(
            pending = pending,
            enabled = undoAvailable,
            onClick = onUndo,
        )
    }
}

@Composable
private fun TimedUndoButton(
    pending: PendingCollectionUndo,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val remaining = (pending.expiresAtElapsedMillis - SystemClock.elapsedRealtime())
        .coerceAtLeast(0L)
    val progress = remember(pending.key) {
        Animatable(
            collectionUndoProgress(
                expiresAtElapsedMillis = pending.expiresAtElapsedMillis,
                nowElapsedMillis = SystemClock.elapsedRealtime(),
            ),
        )
    }
    LaunchedEffect(pending.key) {
        progress.snapTo(
            collectionUndoProgress(
                expiresAtElapsedMillis = pending.expiresAtElapsedMillis,
                nowElapsedMillis = SystemClock.elapsedRealtime(),
            ),
        )
        if (remaining > 0L) {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = remaining.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                    easing = LinearEasing,
                ),
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 16.dp,
        pressedCorner = 8.dp,
        enabled = enabled,
    )
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 92.dp, minHeight = 48.dp)
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .drawBehind {
                val fraction = progress.value.coerceIn(0f, 1f)
                drawRect(
                    color = NazoPrimary.copy(alpha = 0.12f),
                    size = Size(size.width * fraction, size.height),
                )
                val trackHeight = 3.dp.toPx()
                drawRect(
                    color = NazoPrimary.copy(alpha = 0.16f),
                    topLeft = Offset(0f, size.height - trackHeight),
                    size = Size(size.width, trackHeight),
                )
                drawRect(
                    color = NazoPrimary.copy(alpha = 0.82f),
                    topLeft = Offset(0f, size.height - trackHeight),
                    size = Size(size.width * fraction, trackHeight),
                )
            }
            .border(1.5.dp, NazoPrimary.copy(alpha = if (enabled) 0.58f else 0.24f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Restore,
            contentDescription = null,
            tint = if (enabled) NazoPrimary else NazoTextSecondary,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Undo",
            color = if (enabled) NazoPrimary else NazoTextSecondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}
