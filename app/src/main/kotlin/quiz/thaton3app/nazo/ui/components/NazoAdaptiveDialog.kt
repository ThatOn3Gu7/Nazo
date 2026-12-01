package quiz.thaton3app.nazo.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue

/**
 * A retained modal action surface using Nazo's bottom-sheet presentation in
 * every orientation.
 *
 * The historical name is kept because gameplay and backup flows already share
 * this lifecycle wrapper. Unlike the old portrait implementation, every form
 * factor now gets the same drag handle, bounded scrolling and edge-to-edge
 * sheet hierarchy. [dismissible] still blocks drag, scrim and back dismissal
 * for strict backup/restore confirmations. [onDismissed] runs only after the
 * sheet has finished hiding, so gameplay can navigate without replacing the
 * screen beneath an animating surface.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NazoAdaptiveDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    dismissible: Boolean = true,
    onDismissed: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val latestVisible by rememberUpdatedState(visible)
    val latestOnDismissed by rememberUpdatedState(onDismissed)
    var sheetComposed by remember { mutableStateOf(visible) }
    var hadVisibleContent by remember { mutableStateOf(visible) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            dismissible || target != SheetValue.Hidden || !latestVisible
        },
    )

    LaunchedEffect(visible) {
        if (visible) {
            hadVisibleContent = true
            sheetComposed = true
        } else if (sheetComposed) {
            if (sheetState.currentValue != SheetValue.Hidden) sheetState.hide()
            sheetComposed = false
            if (hadVisibleContent) {
                hadVisibleContent = false
                latestOnDismissed()
            }
        }
    }

    if (!sheetComposed) return
    NazoModalSheet(
        onDismissRequest = { if (dismissible) onDismiss() },
        sheetState = sheetState,
    ) {
        NazoSheetColumn { content() }
    }
}
