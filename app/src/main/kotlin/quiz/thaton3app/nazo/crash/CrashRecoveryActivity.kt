package quiz.thaton3app.nazo.crash

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import quiz.thaton3app.nazo.MainActivity
import java.text.DateFormat
import java.util.Date

/** Minimal isolated UI that remains available even when the main app process has failed. */
class CrashRecoveryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferredId = intent?.getStringExtra(ExtraReportId)
        val report = CrashReportStore.loadPending(this, preferredId)
        setContent {
            CrashRecoveryTheme {
                CrashRecoveryScreen(
                    report = report,
                    onRestart = { restartNazo(report?.id) },
                    onClose = { closeNazo(report?.id) },
                    onShare = { shareReport(report) },
                    onCopy = { copyDetails(report) },
                )
            }
        }
    }

    private fun restartNazo(reportId: String?) {
        CrashReportStore.acknowledge(this, reportId)
        startActivity(
            Intent(this, MainActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            )
        )
        finishAndRemoveTask()
    }

    private fun closeNazo(reportId: String?) {
        CrashReportStore.acknowledge(this, reportId)
        finishAndRemoveTask()
    }

    private fun shareReport(report: StoredCrashReport?) {
        val archive = report?.zipFile
        if (archive == null || !archive.isFile) {
            Toast.makeText(this, "Crash archive is unavailable", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                archive,
            )
            val share = Intent(Intent.ACTION_SEND)
                .setType("application/zip")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .putExtra(Intent.EXTRA_SUBJECT, "Nazo crash report ${report.id}")
                .setClipData(ClipData.newRawUri("Nazo crash report", uri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(share, "Share private crash report"))
        }.onFailure {
            Toast.makeText(this, "No app could share the crash archive", Toast.LENGTH_LONG).show()
        }
    }

    private fun copyDetails(report: StoredCrashReport?) {
        val details = report?.details ?: return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Nazo crash details", details))
        Toast.makeText(this, "Crash details copied", Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val ExtraReportId = "nazo.crash.REPORT_ID"

        fun openPending(context: Context) {
            context.startActivity(
                Intent(context, CrashRecoveryActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }
    }
}

private val CrashBackground = Color(0xFF090B14)
private val CrashSurface = Color(0xFF151927)
private val CrashSurfaceSoft = Color(0xFF1D2233)
private val CrashAccent = Color(0xFFFF6B7D)
private val CrashBlue = Color(0xFF8CA8FF)
private val CrashText = Color(0xFFF7F7FC)
private val CrashTextMuted = Color(0xFFB5B9CA)

@Composable
private fun CrashRecoveryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CrashAccent,
            onPrimary = Color(0xFF3C0610),
            background = CrashBackground,
            onBackground = CrashText,
            surface = CrashSurface,
            onSurface = CrashText,
            surfaceVariant = CrashSurfaceSoft,
            onSurfaceVariant = CrashTextMuted,
        ),
        content = content,
    )
}

@Composable
private fun CrashRecoveryScreen(
    report: StoredCrashReport?,
    onRestart: () -> Unit,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
) {
    var detailsExpanded by remember { mutableStateOf(false) }
    val occurredAt = remember(report?.occurredAtEpochMillis) {
        report?.occurredAtEpochMillis?.let { epoch ->
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM)
                .format(Date(epoch))
        } ?: "Report time unavailable"
    }
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF16102A), CrashBackground, Color(0xFF101827))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(CrashAccent.copy(alpha = 0.15f))
                        .border(1.dp, CrashAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Icon(
                        Icons.Filled.BugReport,
                        contentDescription = null,
                        tint = CrashAccent,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        "RECOVERY MODE",
                        color = CrashAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                    )
                    Text(
                        "Nazo ran into a problem",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = CrashText,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "The app closed unexpectedly. Your saved progress is kept where possible, " +
                    "and a private technical report was created on this device.",
                style = MaterialTheme.typography.bodyLarge,
                color = CrashTextMuted,
                lineHeight = 24.sp,
            )
            Spacer(Modifier.height(18.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = CrashSurface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        report?.exceptionName ?: "Crash details unavailable",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrashText,
                        fontWeight = FontWeight.SemiBold,
                    )
                    report?.message?.let { message ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrashTextMuted,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    IncidentValue("Occurred", occurredAt)
                    IncidentValue("Report", report?.id ?: "Not saved")
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Nothing is sent automatically. Review the details before sharing.",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrashBlue,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = CrashSurface.copy(alpha = 0.82f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Technical details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (detailsExpanded) "Stack trace and recent app events" else
                                    "Tap to inspect the local report",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrashTextMuted,
                            )
                        }
                        TextButton(
                            onClick = { detailsExpanded = !detailsExpanded },
                            enabled = report != null,
                        ) {
                            Text(if (detailsExpanded) "Hide" else "View")
                        }
                    }
                    if (detailsExpanded && report != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                report.details.take(24_000),
                                modifier = Modifier.padding(14.dp),
                                color = Color(0xFFD7DBE8),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                            )
                        }
                        TextButton(onClick = onCopy) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Copy full details")
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrashAccent,
                    contentColor = Color(0xFF37050D),
                ),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(Modifier.width(9.dp))
                Text("Restart Nazo", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onShare,
                enabled = report?.zipFile?.isFile == true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(17.dp),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(Modifier.width(9.dp))
                Text("Share crash report (.zip)")
            }
            TextButton(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Close app", color = CrashTextMuted)
            }
            Text(
                "Reports contain app/build/device information, a redacted stack trace, and " +
                    "a small list of app lifecycle events—not quiz answers or API keys.",
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = CrashTextMuted.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun IncidentValue(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = CrashTextMuted)
        Spacer(Modifier.width(18.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            color = CrashText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
