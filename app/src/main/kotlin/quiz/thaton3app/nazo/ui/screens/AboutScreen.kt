package quiz.thaton3app.nazo.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import quiz.thaton3app.nazo.ui.components.rememberRetained
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.pm.PackageInfoCompat
import coil.Coil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.data.GITHUB_REPO
import quiz.thaton3app.nazo.ui.components.NazoQuietButton
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.performance.PerformanceBudget
import quiz.thaton3app.nazo.performance.PerformanceMonitor
import quiz.thaton3app.nazo.performance.PerformanceSnapshot
import quiz.thaton3app.nazo.ui.components.NazoModalSheet
import quiz.thaton3app.nazo.ui.components.NazoSheetColumn
import quiz.thaton3app.nazo.ui.components.NazoSheetHeader
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoPillUnselected
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

private const val FEEDBACK_EMAIL = "socialzoneop@gmail.com"
private const val BUG_TEMPLATE = "bug_report.yml"
private const val FEATURE_TEMPLATE = "feature_request.yml"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onOpenChangelog: () -> Unit = {},
    onOpenLicenses: () -> Unit = {},
    onOpenCredits: () -> Unit = {},
) {
    val context = LocalContext.current

    val packageInfo = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
    }
    val versionName = remember(packageInfo) { packageInfo?.versionName ?: "3.0" }
    val versionCodeStr = remember(packageInfo) {
        packageInfo?.let { info ->
            PackageInfoCompat.getLongVersionCode(info).toString()
        } ?: "1"
    }
    val installDateStr = remember(packageInfo) {
        packageInfo?.firstInstallTime?.let { time ->
            if (time > 0) {
                SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(time))
            } else "Unknown"
        } ?: "Unknown"
    }

    // Rotation swaps the whole layout subtree, discarding plain `remember` and
    // closing any open dialog. rememberRetained holds these above that swap so
    // the dialog survives the orientation change. See RetainedState.kt.
    var showFeedback by rememberRetained("About.showFeedback") { false }
    val feedbackSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var performanceReport by rememberRetained<PerformanceSnapshot?>(
        "About.performanceReport"
    ) { null }
    val performanceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun onOpenBrowser(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun capturePerformanceReport() {
        runCatching {
            PerformanceMonitor.sampleImageLoader(
                owner = "coil-global-cache",
                imageLoader = Coil.imageLoader(context),
            )
        }
        performanceReport = PerformanceMonitor.snapshot(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                // Landscape needs real breathing room at the end of the scroll:
                // the window is short, so without it the final card stops flush
                // against the bottom edge and looks clipped.
                .padding(bottom = if (isLandscape()) 48.dp else 12.dp)
        ) {
            Spacer(Modifier.height(28.dp))
            ScreenHeader(title = "About", onBackClick = onBackClick)
            Spacer(Modifier.height(20.dp))

            HeroCard(versionName = versionName, versionCode = versionCodeStr)

            Spacer(Modifier.height(24.dp))
            SectionLabel("SUPPORT & SOURCE")
            Spacer(Modifier.height(10.dp))

            SettingsCard {
                ActionRow(
                    icon = Icons.Filled.ChatBubbleOutline,
                    title = "Send Feedback",
                    subtitle = "Report issues or share ideas",
                    onClick = { showFeedback = true }
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Filled.Code,
                    title = "GitHub Repository",
                    subtitle = "View source code",
                    onClick = { onOpenBrowser("https://github.com/$GITHUB_REPO") }
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("THE PROJECT")
            Spacer(Modifier.height(10.dp))

            SettingsCard {
                ActionRow(
                    icon = Icons.AutoMirrored.Filled.ListAlt,
                    title = "Changelogs",
                    subtitle = "What changed in every version",
                    onClick = onOpenChangelog
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Filled.PersonOutline,
                    title = "Credits",
                    subtitle = "Lead developer & contributors",
                    onClick = onOpenCredits
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Filled.Balance,
                    title = "Licenses",
                    subtitle = "GPL-3.0 and open-source libraries",
                    onClick = onOpenLicenses
                )
            }

            Spacer(Modifier.height(24.dp))
            SectionLabel("BUILD INFO")
            Spacer(Modifier.height(10.dp))

            SettingsCard {
                ActionRow(
                    icon = Icons.Filled.Event,
                    title = "Installed Date",
                    subtitle = "First launch of the app",
                    trailingText = installDateStr,
                    onClick = { /* Non-clickable stat row */ }
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Filled.Tag,
                    title = "Version code",
                    subtitle = "This build's version code",
                    trailingText = versionCodeStr,
                    onClick = { /* Non-clickable stat row */ }
                )
                RowDivider()
                ActionRow(
                    icon = Icons.Filled.Speed,
                    title = "Performance budget",
                    subtitle = "Startup, frames, image memory, battery, and motion",
                    trailingText = "Local",
                    onClick = ::capturePerformanceReport,
                )
                if (BuildConfig.WORKFLOW_BUILD_SHA.isNotBlank()) {
                    RowDivider()
                    ActionRow(
                        icon = Icons.Filled.Science,
                        title = "Workflow snapshot",
                        subtitle = buildString {
                            append(BuildConfig.WORKFLOW_BUILD_BRANCH.ifBlank { "GitHub Actions" })
                            if (BuildConfig.WORKFLOW_BUILD_RUN_NUMBER.isNotBlank()) {
                                append(" · run #${BuildConfig.WORKFLOW_BUILD_RUN_NUMBER}")
                            }
                        },
                        trailingText = BuildConfig.WORKFLOW_BUILD_SHA.take(7),
                        onClick = {
                            val runId = BuildConfig.WORKFLOW_BUILD_RUN_ID
                            if (runId.isNotBlank()) {
                                onOpenBrowser(
                                    "https://github.com/$GITHUB_REPO/actions/runs/$runId"
                                )
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    performanceReport?.let { report ->
        NazoModalSheet(
            onDismissRequest = { performanceReport = null },
            sheetState = performanceSheetState,
        ) {
            PerformanceBudgetSheetContent(
                report = report,
                onRefresh = ::capturePerformanceReport,
                onCopy = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                        as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("Nazo performance report", report.asText())
                    )
                    Toast.makeText(context, "Performance report copied", Toast.LENGTH_SHORT).show()
                },
            )
        }
    }

    if (showFeedback) {
        NazoModalSheet(
            onDismissRequest = { showFeedback = false },
            sheetState = feedbackSheetState,
        ) {
            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Filled.ChatBubbleOutline,
                    title = "Send feedback",
                    subtitle = "Choose the route that best matches what you want to share.",
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Reports go to the public issue tracker, so you can follow progress " +
                        "and see if someone already raised it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary,
                )
                Spacer(Modifier.height(16.dp))
                FeedbackChoice(
                    icon = Icons.Filled.BugReport,
                    title = "Report an issue",
                    subtitle = "Something is broken or behaving oddly",
                    onClick = {
                        showFeedback = false
                        openIssueForm(context, BUG_TEMPLATE)
                    },
                )
                Spacer(Modifier.height(10.dp))
                FeedbackChoice(
                    icon = Icons.Filled.Lightbulb,
                    title = "Suggest a feature",
                    subtitle = "An idea or improvement for Nazo",
                    onClick = {
                        showFeedback = false
                        openIssueForm(context, FEATURE_TEMPLATE)
                    },
                )
                Spacer(Modifier.height(16.dp))
                // Kept for anyone without a GitHub account.
                NazoQuietButton(
                    onClick = {
                        showFeedback = false
                        sendFeedbackEmail(context)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Email instead")
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }


}

@Composable
private fun PerformanceBudgetSheetContent(
    report: PerformanceSnapshot,
    onRefresh: () -> Unit,
    onCopy: () -> Unit,
) {
    NazoSheetColumn {
        NazoSheetHeader(
            icon = Icons.Filled.Speed,
            title = "Performance budget",
            subtitle = "Live health checks for this app process.",
        )
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Live, process-local diagnostics. Nothing is uploaded or added to backup.",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
            PerformanceMetric(
                title = "Startup",
                value = report.startupDurationMs?.let { "$it ms" } ?: "Collecting",
                detail = "Target ≤ ${PerformanceBudget.STARTUP_TARGET_MS} ms to first app frame.",
                status = report.startupWithinBudget,
            )
            PerformanceMetric(
                title = "Frame time",
                value = if (report.frames.frameCount == 0L) {
                    "Collecting"
                } else {
                    "p95 ${report.frames.p95UpperBoundMs ?: 0L} ms · " +
                        "max ${report.frames.maxFrameMs ?: 0L} ms"
                },
                detail = buildString {
                    append("${report.frames.frameCount} frames · ")
                    append(String.format(Locale.ROOT, "%.1f", report.frames.slowFramePercent))
                    append("% over ${PerformanceBudget.FRAME_TARGET_MS} ms")
                    if (report.frames.frozenFrameCount > 0L) {
                        append(" · ${report.frames.frozenFrameCount} frozen")
                    }
                    if (report.frames.droppedMetricReports > 0L) {
                        append(" · ${report.frames.droppedMetricReports} metric reports dropped")
                    }
                },
                status = report.framesWithinBudget,
            )
            PerformanceMetric(
                title = "Image memory",
                value = "${PerformanceSnapshot.formatBytes(report.currentImageBytes)} current",
                detail = "Peak ${PerformanceSnapshot.formatBytes(report.peakImageBytes)} · " +
                    "budget ${PerformanceSnapshot.formatBytes(report.imageBudgetBytes)}.",
                status = report.imagesWithinBudget,
            )
            PerformanceMetric(
                title = "Battery context",
                value = buildString {
                    append(PerformanceSnapshot.formatDuration(report.foregroundDurationMs))
                    append(" foreground")
                    report.batteryDeltaPercent?.let { delta ->
                        append(" · ")
                        if (delta > 0) append('+')
                        append("$delta% device")
                    }
                },
                detail = if (report.chargingStateStable) {
                    "${report.batteryStartPercent ?: "—"}% → " +
                        "${report.batteryCurrentPercent ?: "—"}% · " +
                        "Battery Saver ${if (report.powerSaverActive) "on" else "off"}. " +
                        "Device change is context, not app attribution."
                } else {
                    "Charging changed during this process, so no comparable delta is shown."
                },
                status = null,
            )
            PerformanceMetric(
                title = "Reduced motion",
                value = if (report.motionCompliant) "Compliant" else "Needs attention",
                detail = buildString {
                    append("Accessibility request: ")
                    append(if (report.accessibilityReduceMotion) "on" else "off")
                    append(" · saver reduction: ")
                    append(if (report.batterySaverMotion) "on" else "off")
                    append(" · ${report.motionPolicyChecks} policy checks")
                    if (report.motionPolicyViolations > 0L) {
                        append(" · ${report.motionPolicyViolations} violations")
                    }
                },
                status = report.motionCompliant,
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NazoSecondaryButton(
                onClick = onRefresh,
                modifier = Modifier.weight(1f),
            ) {
                Text("Refresh")
            }
            NazoPrimaryButton(
                onClick = onCopy,
                modifier = Modifier.weight(1f),
            ) {
                Text("Copy report")
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun PerformanceMetric(
    title: String,
    value: String,
    detail: String,
    status: Boolean?,
) {
    val statusColor = when (status) {
        true -> NazoSuccess
        false -> NazoError
        null -> NazoTextSecondary
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NazoSurfaceVariant.copy(alpha = 0.72f))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Bold,
            )
            status?.let {
                Text(
                    if (it) "ON BUDGET" else "OVER BUDGET",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
    }
}

// region Helpers

private fun openUrl(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

/** One tappable option in the feedback chooser. */
@Composable
private fun FeedbackChoice(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 16.dp,
        pressedCorner = 8.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NazoSurfaceVariant, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = NazoPrimary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NazoTextSecondary)
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = NazoTextSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Device/app details appended to a new issue so reports are actionable. */
private fun environmentBlock(context: android.content.Context): String {
    val pkgInfo = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }.getOrNull()
    val versionName = pkgInfo?.versionName ?: "?"
    val versionCode = pkgInfo?.let { PackageInfoCompat.getLongVersionCode(it) }
    return buildString {
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("Architecture: ${Build.SUPPORTED_ABIS.joinToString()}")
        appendLine("App: Nazo $versionName (code $versionCode)")
    }
}

/**
 * Opens GitHub's "new issue" form for the chosen template.
 *
 * Feedback goes to the public tracker rather than the developer's inbox, so it
 * is searchable, can be linked from a release, and does not depend on the user
 * having a mail client configured.
 *
 * The device block is passed as a query parameter matching the template's
 * field id; GitHub ignores parameters it does not recognise, so this stays
 * harmless if a template is renamed.
 */
private fun openIssueForm(context: android.content.Context, template: String) {
    val environment = Uri.encode(environmentBlock(context))
    val url = "https://github.com/$GITHUB_REPO/issues/new" +
        "?template=$template" +
        if (template == BUG_TEMPLATE) "&device=$environment" else ""
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
    }
}

/** Last-resort path for users who would rather email than open GitHub. */
private fun sendFeedbackEmail(context: android.content.Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, "Nazo Feedback")
        putExtra(
            Intent.EXTRA_TEXT,
            environmentBlock(context) + "\n--- Write your feedback after this line ---\n\n",
        )
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "No email app installed", Toast.LENGTH_SHORT).show()
    }
}

// endregion

@Composable
private fun ScreenHeader(title: String, onBackClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 28f,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(NazoSurface, shape)
                .border(1.dp, NazoTextSecondary.copy(alpha = 0.1f), shape),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NazoTextPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(16.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = NazoTextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HeroCard(versionName: String, versionCode: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(NazoPillUnselected),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "謎", // Nazo (Mystery/Puzzle)
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 36.sp),
                color = NazoPrimary,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Nazo",
            style = MaterialTheme.typography.headlineMedium,
            color = NazoTextPrimary,
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(NazoSurfaceVariant)
                .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Version $versionName (code $versionCode)",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextPrimary,
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "An anime quiz companion that turns any series, arc or theme into AI-generated questions — with your own API keys, stored securely on this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = NazoTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NazoPrimary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 12.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
        content = content,
    )
}

@Composable
private fun RowDivider() {
    // 12% grey — the one divider style across Settings, Backup & Restore and
    // these screens. A NazoBackground "etched" line is invisible in dark theme.
    HorizontalDivider(
        color = NazoTextSecondary.copy(alpha = 0.12f),
        thickness = 1.5.dp,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingText: String? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(NazoBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NazoTextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
        }
        Spacer(Modifier.width(8.dp))

        if (trailingText != null) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        } else {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = NazoTextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}


