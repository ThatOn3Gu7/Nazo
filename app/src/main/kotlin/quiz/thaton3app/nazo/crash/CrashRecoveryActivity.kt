package quiz.thaton3app.nazo.crash

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import quiz.thaton3app.nazo.MainActivity
import quiz.thaton3app.nazo.data.settings.ThemePreferences
import quiz.thaton3app.nazo.ui.theme.NazoTypography
import quiz.thaton3app.nazo.ui.theme.resolveAccent
import java.text.DateFormat
import java.util.Date

/** Minimal isolated UI that remains available even when the main app process has failed. */
class CrashRecoveryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferredId = intent?.getStringExtra(ExtraReportId)
        val report = CrashReportStore.loadPending(this, preferredId)
        // Reading these two non-sensitive values keeps Recovery Mode recognizably Nazo
        // without initializing the failed process's navigation or feature state.
        val themePreferences = runCatching { ThemePreferences(this) }.getOrNull()
        val themeMode = runCatching { themePreferences?.mode }.getOrNull() ?: "system"
        val accentId = runCatching { themePreferences?.accent }.getOrNull() ?: "mint"
        setContent {
            CrashRecoveryTheme(
                themeMode = themeMode,
                accentId = accentId,
            ) {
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

internal fun recoveryUsesDarkTheme(themeMode: String, systemDark: Boolean): Boolean =
    when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

@Composable
private fun CrashRecoveryTheme(
    themeMode: String,
    accentId: String,
    content: @Composable () -> Unit,
) {
    val darkTheme = recoveryUsesDarkTheme(themeMode, isSystemInDarkTheme())
    val palette = remember(accentId, darkTheme) { resolveAccent(accentId, darkTheme) }
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.badge,
            onPrimaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.textPlaceholder,
            outlineVariant = palette.pillUnselected,
            error = palette.error,
            errorContainer = palette.errorBg,
            onErrorContainer = palette.error,
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.badge,
            onPrimaryContainer = palette.textPrimary,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.textPlaceholder,
            outlineVariant = palette.pillUnselected,
            error = palette.error,
            errorContainer = palette.errorBg,
            onErrorContainer = palette.error,
        )
    }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        window.setBackgroundDrawable(ColorDrawable(palette.background.toArgb()))
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.Transparent.toArgb()
        @Suppress("DEPRECATION")
        window.navigationBarColor = palette.surface.toArgb()
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NazoTypography,
        content = content,
    )
}

/**
 * Recovery is deliberately report-first. A second design review of NextPlayer,
 * Neko, ReadYou, F-Droid, and Book's Story found a consistent pattern: inherit
 * the app theme, use one calm Material surface hierarchy, show useful diagnostic
 * text in the main flow, and separate recovery from optional reporting. Nazo
 * follows that pattern without initializing feature state or uploading data.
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
            .background(MaterialTheme.colorScheme.background),
    ) {
        // One restrained wash of the selected Nazo accent ties the header and
        // surfaces together in either theme without competing decorative colors.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0f),
                        )
                    )
                )
        )

        Column(Modifier.fillMaxSize()) {
            RecoveryTopBar()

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
                onRestart = onRestart,
                onClose = onClose,
                onShare = onShare,
            )
        }
    }
}

@Composable
private fun RecoveryTopBar() {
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(14.dp),
                    ),
                ) {
                    Icon(
                        Icons.Filled.BugReport,
                        contentDescription = null,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        "Nazo Recovery",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "Private on-device report",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            .background(MaterialTheme.colorScheme.errorContainer)
            .border(
                1.dp,
                MaterialTheme.colorScheme.error.copy(alpha = 0.28f),
                RoundedCornerShape(999.dp),
            )
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.error)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            if (report == null) "APP STOPPED · REPORT INCOMPLETE" else "APP STOPPED · REPORT READY",
            color = MaterialTheme.colorScheme.error,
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
        color = MaterialTheme.colorScheme.onBackground,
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
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(20.dp),
            ),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(78.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.error)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "WHAT FAILED",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    report?.exceptionName ?: "Crash details unavailable",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                report?.message?.takeIf(String::isNotBlank)?.let { message ->
                    Spacer(Modifier.height(5.dp))
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Crash report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "Local · redacted · selectable",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            SelectionContainer {
                Text(
                    text = reportText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .horizontalScroll(rememberScrollState())
                        .padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                RoundedCornerShape(20.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Nothing is uploaded automatically. The ZIP contains this redacted report " +
                    "with app, build, device, and recent screen information—never quiz " +
                    "answers or saved API keys.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun RecoveryActionDock(
    canShare: Boolean,
    onRestart: () -> Unit,
    onClose: () -> Unit,
    onShare: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 9.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            "Restart",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("Close app", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = onShare,
                    enabled = canShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Share crash report (.zip)")
                }
            }
        }
    }
}
