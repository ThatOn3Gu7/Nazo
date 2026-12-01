package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.weight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

/** Explicit sheet recovery when a requested topic has no built-in questions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalTopicUnavailableDialog(
    topic: String,
    onChangeTopic: () -> Unit,
    onUseAnyTopic: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    NazoModalSheet(
        onDismissRequest = onChangeTopic,
        sheetState = sheetState,
    ) {
        NazoSheetColumn {
            NazoSheetHeader(
                icon = Icons.Filled.Info,
                title = "No local questions found",
                subtitle = "The selected topic is not available in Nazo's built-in bank.",
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "There are no packaged questions matching “$topic”. Choose another " +
                    "topic, or explicitly start an all-anime quiz.",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NazoSecondaryButton(
                    onClick = onUseAnyTopic,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Use any topic")
                }
                NazoPrimaryButton(
                    onClick = onChangeTopic,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Change topic")
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
