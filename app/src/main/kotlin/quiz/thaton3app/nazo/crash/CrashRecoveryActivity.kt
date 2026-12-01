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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
            share.clipData = ClipData.newRawUri("Nazo crash report", uri)
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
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
private val CrashSurface = Color(0xFF141827)
private val CrashSurfaceRaised = Color(0xFF1A2031)
private val CrashReportSurface = Color(0xFF0C101B)
private val CrashAccent = Color(0xFFFF7185)
private val CrashAccentDeep = Color(0xFF4A0B18)
private val CrashBlue = Color(0xFF9AAEFF)
private val CrashText = Color(0xFFF8F8FC)
private val CrashTextMuted = Color(0xFFB7BBCB)
private val CrashCodeText = Color(0xFFD9DDEA)

@Composable
private fun CrashRecoveryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CrashAccent,
            onPrimary = CrashAccentDeep,
            background = CrashBackground,
            onBackground = CrashText,
            surface = CrashSurface,
            onSurface = CrashText,
            surfaceVariant = CrashSurfaceRaised,
            onSurfaceVariant = CrashTextMuted,
        ),
        content = content,
    )
}

/**
 * Recovery is deliberately report-first. Mature open-source crash surfaces keep
 * the failure text in the main reading flow (rather than behind disclosure),
 * make copying/sharing adjacent to that text, and leave restart as the clearest
 * recovery action. This screen follows that hierarchy without uploading data.
 */
@Composable
private fun CrashRecoveryScreen(
    report: StoredCrashReport?,
    onRestart: () -> Unit,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
) {
    val occurredAt = remember(report?.occurredAtEpochMillis) {
        report?.occurredAtEpochMillis?.let { epoch ->
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM)
                .format(Date(epoch))
        } ?: "Time unavailable"
    }
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF17112B), CrashBackground, Color(0xFF0D1421)),
                    endY = 1_100f,
                )
            ),
    ) {
        // A restrained recovery glow keeps the isolated process branded without
        // relying on user preferences or assets that may have triggered startup.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CrashAccent.copy(alpha = 0.10f),
                            CrashBlue.copy(alpha = 0.06f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Column(Modifier.fillMaxSize()) {
            RecoveryTopBar(onClose = onClose)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 18.dp, bottom = 28.dp),
                ) {
                    RecoveryIntroduction(report = report)
                    Spacer(Modifier.height(16.dp))
                    IncidentSummary(
                        report = report,
                        occurredAt = occurredAt,
                    )
                    Spacer(Modifier.height(22.dp))
                    CrashReportPanel(
                        report = report,
                        onCopy = onCopy,
                    )
                    Spacer(Modifier.height(14.dp))
                    PrivacyNote()
                }
            }

            RecoveryActionDock(
                canShare = report?.zipFile?.isFile == true,
                onShare = onShare,
                onRestart = onRestart,
            )
        }
    }
}

@Composable
private fun RecoveryTopBar(onClose: () -> Unit) {
    Surface(
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(CrashAccent.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = CrashAccent.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(13.dp),
                        )
                        .padding(9.dp),
                ) {
                    Icon(
                        Icons.Filled.BugReport,
                        contentDescription = null,
                        tint = CrashAccent,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Nazo Recovery",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CrashText,
                    )
                    Text(
                        "Private on-device report",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrashTextMuted,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Close Nazo",
                        tint = CrashTextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecoveryIntroduction(report: StoredCrashReport?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(CrashAccent.copy(alpha = 0.12f))
            .border(1.dp, CrashAccent.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(CrashAccent)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            if (report == null) "APP STOPPED · REPORT INCOMPLETE" else "APP STOPPED · REPORT READY",
            color = CrashAccent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
        )
    }
    Spacer(Modifier.height(13.dp))
    Text(
        "Nazo stopped unexpectedly.",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = CrashText,
        lineHeight = 36.sp,
    )
    Spacer(Modifier.height(7.dp))
    Text(
        if (report == null) {
            "Recovery Mode opened, but Android could not preserve the complete crash report. " +
                "You can still restart Nazo safely."
        } else {
            "The exact report is visible below. Review or copy it now, share it only if " +
                "you choose, then restart with a clean app process."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = CrashTextMuted,
        lineHeight = 24.sp,
    )
}

@Composable
private fun IncidentSummary(
    report: StoredCrashReport?,
    occurredAt: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)),
        color = CrashSurfaceRaised.copy(alpha = 0.94f),
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(CrashAccent)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "WHAT FAILED",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = CrashAccent,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    report?.exceptionName ?: "Crash details unavailable",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CrashText,
                )
                report?.message?.takeIf(String::isNotBlank)?.let { message ->
                    Spacer(Modifier.height(5.dp))
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrashTextMuted,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReportMetadataChip(
                        text = occurredAt,
                        modifier = Modifier.weight(1f),
                    )
                    ReportMetadataChip(
                        text = report?.id?.let { "ID ${it.takeLast(12)}" } ?: "No report ID",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportMetadataChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        style = MaterialTheme.typography.labelSmall,
        color = CrashTextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CrashReportPanel(
    report: StoredCrashReport?,
    onCopy: () -> Unit,
) {
    val reportText = report?.details ?: buildString {
        appendLine("NAZO CRASH REPORT")
        appendLine("=================")
        appendLine("The report could not be recovered.")
    }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Crash report",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = CrashText,
                )
                Text(
                    "Local · redacted · selectable",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrashBlue,
                )
            }
            TextButton(
                onClick = onCopy,
                enabled = report != null,
            ) {
                Icon(
                    Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text("Copy report")
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            color = CrashReportSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = CrashBlue.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(18.dp),
                ),
        ) {
            SelectionContainer {
                Text(
                    text = reportText,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(16.dp),
                    color = CrashCodeText,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    Surface(
        color = CrashBlue.copy(alpha = 0.07f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CrashBlue.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = CrashBlue,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Nothing is uploaded automatically. The ZIP contains this redacted report " +
                    "with app, build, device, and recent screen information—never quiz " +
                    "answers or saved API keys.",
                style = MaterialTheme.typography.bodySmall,
                color = CrashTextMuted,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun RecoveryActionDock(
    canShare: Boolean,
    onShare: () -> Unit,
    onRestart: () -> Unit,
) {
    Surface(
        color = CrashSurface.copy(alpha = 0.98f),
        shadowElevation = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            ),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(
                    "Choose what happens next",
                    style = MaterialTheme.typography.labelMedium,
                    color = CrashTextMuted,
                    modifier = Modifier.padding(bottom = 9.dp),
                )
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrashAccent,
                        contentColor = CrashAccentDeep,
                    ),
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Restart Nazo",
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onShare,
                    enabled = canShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(15.dp),
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Share crash report (.zip)")
                }
            }
        }
    }
}
