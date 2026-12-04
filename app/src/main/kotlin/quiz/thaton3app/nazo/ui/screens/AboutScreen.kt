package quiz.thaton3app.nazo.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import quiz.thaton3app.nazo.ui.components.rememberRetained
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import coil.Coil
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.data.GITHUB_REPO
import quiz.thaton3app.nazo.data.WorkflowArtifactInstaller
import quiz.thaton3app.nazo.data.WorkflowBuild
import quiz.thaton3app.nazo.data.WorkflowBuildArtifact
import quiz.thaton3app.nazo.data.loadWorkflowBuildCatalog
import quiz.thaton3app.nazo.data.readCachedWorkflowBuildCatalog
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoQuietButton
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.NazoTransientMessage
import quiz.thaton3app.nazo.ui.components.NazoDangerButton
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.components.sheetContentMaxHeight
import quiz.thaton3app.nazo.data.CustomUpdateInterval
import quiz.thaton3app.nazo.data.UpdateDownloader
import quiz.thaton3app.nazo.data.UpdateFrequency
import quiz.thaton3app.nazo.data.UpdateIntervalUnit
import quiz.thaton3app.nazo.data.UpdatePrefs
import quiz.thaton3app.nazo.data.UpdateSchedule
import quiz.thaton3app.nazo.data.displayLabel
import quiz.thaton3app.nazo.data.pluralLabel
import quiz.thaton3app.nazo.data.singularLabel
import quiz.thaton3app.nazo.data.UpdateScheduler
import quiz.thaton3app.nazo.data.currentVersionName
import quiz.thaton3app.nazo.data.fetchLatestRelease
import quiz.thaton3app.nazo.performance.PerformanceBudget
import quiz.thaton3app.nazo.performance.PerformanceMonitor
import quiz.thaton3app.nazo.performance.PerformanceSnapshot
import quiz.thaton3app.nazo.data.isNewerVersion
import quiz.thaton3app.nazo.ui.components.NazoBottomNav
import quiz.thaton3app.nazo.ui.components.NazoModalSheet
import quiz.thaton3app.nazo.ui.components.NazoSheetColumn
import quiz.thaton3app.nazo.ui.components.NazoSheetHeader
import quiz.thaton3app.nazo.ui.components.NazoTab
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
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

/** 17.3-style megabyte formatting for the download progress line. */
private fun formatMb(bytes: Long): String = String.format(java.util.Locale.US, "%.1f", bytes / 1048576.0)

private sealed interface UpdateState {
    object Idle : UpdateState
    object Checking : UpdateState
    object UpToDate : UpdateState
    object Error : UpdateState
    data class Available(
        val tag: String,
        val htmlUrl: String,
        val releaseNotes: String,
        val directApkUrl: String?,
        val apkSizeBytes: Long = -1L,
        val prerelease: Boolean = false,
    ) : UpdateState
}

/** In-sheet APK download progress (the in-app replacement for DownloadManager). */
private sealed interface ApkDownloadState {
    object Idle : ApkDownloadState
    data class Running(val downloaded: Long, val total: Long) : ApkDownloadState
    object Done : ApkDownloadState
    data class Failed(val message: String) : ApkDownloadState
}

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
    val scope = rememberCoroutineScope()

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

    // The update sheet is retained together with the release information it
    // renders. Retaining the flag alone would have reopened an empty sheet, so
    // the fetched result and the button label travel with it.
    var showUpdate by rememberRetained("About.showUpdate") { false }
    val updateSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val workflowBuildsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var updateState by rememberRetained<UpdateState>("About.updateState") { UpdateState.Idle }
    var checkLabel by rememberRetained("About.checkLabel") { "Check Now" }
    val updatePrefs = remember(context) { UpdatePrefs(context) }
    var frequency by remember { mutableStateOf(updatePrefs.updateFrequency) }
    var customInterval by remember { mutableStateOf(updatePrefs.customUpdateInterval) }
    var customIntervalText by rememberRetained("About.customUpdateIntervalText") {
        customInterval.value.toString()
    }
    var customIntervalUnit by rememberRetained("About.customUpdateIntervalUnit") {
        customInterval.unit
    }
    var editingCustomFrequency by rememberRetained("About.editingCustomFrequency") { false }
    var includePrereleases by remember { mutableStateOf(updatePrefs.includePrereleases) }
    var showFrequencyChooser by rememberRetained("About.showFrequencyChooser") { false }
    val frequencyChooserSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    // Workflow builds are a separate, manual tester path. They never alter the
    // stable/beta preference or participate in scheduled update checks.
    var showWorkflowBuilds by rememberRetained("About.showWorkflowBuilds") { false }
    var workflowCatalogState by rememberRetained<WorkflowCatalogState>(
        "About.workflowCatalogState"
    ) {
        readCachedWorkflowBuildCatalog(context)?.let { cached ->
            WorkflowCatalogState.Loaded(cached)
        } ?: WorkflowCatalogState.Idle
    }
    var selectedWorkflowRunId by rememberRetained<Long?>(
        "About.selectedWorkflowRunId"
    ) { null }
    var workflowInstallState by remember {
        mutableStateOf<WorkflowInstallState>(WorkflowInstallState.Idle)
    }
    var workflowDownloadJob by remember { mutableStateOf<Job?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* result handled by the OS prompt */ }

    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun startDownload(apkUrl: String, expectedSize: Long) {
        if (downloadState is ApkDownloadState.Running) return
        downloadState = ApkDownloadState.Running(0L, expectedSize)
        downloadJob = scope.launch {
            try {
                UpdateDownloader.downloadApk(context, apkUrl) { downloaded, total ->
                    downloadState = ApkDownloadState.Running(
                        downloaded = downloaded,
                        // Fall back to the release asset's size when the
                        // server didn't send Content-Length.
                        total = if (total > 0) total else expectedSize,
                    )
                }
                downloadState = ApkDownloadState.Done
                // Hand straight to the system installer; the sheet keeps an
                // Install button for when the user dismisses that prompt.
                UpdateDownloader.install(context)
            } catch (ce: CancellationException) {
                downloadState = ApkDownloadState.Idle
                throw ce
            } catch (e: Exception) {
                downloadState = ApkDownloadState.Failed(e.message ?: "Download failed")
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun loadWorkflowBuilds(forceRefresh: Boolean = false) {
        if (workflowCatalogState is WorkflowCatalogState.Loading) return
        val previous = (workflowCatalogState as? WorkflowCatalogState.Loaded)?.catalog
        workflowCatalogState = WorkflowCatalogState.Loading(previous)
        scope.launch {
            workflowCatalogState = try {
                val catalog = loadWorkflowBuildCatalog(
                    context = context,
                    forceRefresh = forceRefresh,
                )
                if (selectedWorkflowRunId == null ||
                    catalog.builds.none { it.runId == selectedWorkflowRunId }
                ) {
                    selectedWorkflowRunId = catalog.builds.firstOrNull()?.runId
                }
                WorkflowCatalogState.Loaded(catalog)
            } catch (error: Exception) {
                WorkflowCatalogState.Failed(
                    error.message ?: "GitHub workflow builds could not be loaded"
                )
            }
        }
    }

    fun startWorkflowDownload(build: WorkflowBuild, artifact: WorkflowBuildArtifact) {
        if (workflowInstallState is WorkflowInstallState.Downloading ||
            workflowInstallState is WorkflowInstallState.Verifying
        ) {
            return
        }
        selectedWorkflowRunId = build.runId
        workflowInstallState = WorkflowInstallState.Downloading(
            runId = build.runId,
            downloaded = 0L,
            total = artifact.sizeBytes,
        )
        workflowDownloadJob = scope.launch {
            try {
                val file = WorkflowArtifactInstaller.downloadApk(
                    context = context,
                    artifact = artifact,
                ) { downloaded, total ->
                    workflowInstallState = WorkflowInstallState.Downloading(
                        runId = build.runId,
                        downloaded = downloaded,
                        total = if (total > 0L) total else artifact.sizeBytes,
                    )
                }
                workflowInstallState = WorkflowInstallState.Verifying(build.runId)
                val verified = withContext(Dispatchers.IO) {
                    WorkflowArtifactInstaller.verify(context, file)
                }
                workflowInstallState = WorkflowInstallState.Ready(
                    runId = build.runId,
                    versionName = verified.versionName,
                    versionCode = verified.versionCode,
                )
                if (!WorkflowArtifactInstaller.install(context)) {
                    Toast.makeText(
                        context,
                        "Verified APK is ready, but Android's installer could not open",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            } catch (cancelled: CancellationException) {
                WorkflowArtifactInstaller.apkFile(context).delete()
                workflowInstallState = WorkflowInstallState.Idle
                throw cancelled
            } catch (error: Exception) {
                WorkflowArtifactInstaller.apkFile(context).delete()
                workflowInstallState = WorkflowInstallState.Failed(
                    runId = build.runId,
                    message = error.message ?: "Workflow APK installation failed",
                )
            }
        }
    }

    fun cancelWorkflowDownload() {
        workflowDownloadJob?.cancel()
        workflowDownloadJob = null
    }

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

    fun openWorkflowBuildsSheet() {
        val needsRefresh = when (val state = workflowCatalogState) {
            WorkflowCatalogState.Idle -> true
            is WorkflowCatalogState.Loaded -> state.catalog.stale
            else -> false
        }
        scope.launch {
            updateSheetState.hide()
            showUpdate = false
            showWorkflowBuilds = true
            if (needsRefresh) loadWorkflowBuilds()
        }
    }

    fun returnToUpdateSheet() {
        scope.launch {
            if (workflowBuildsSheetState.isVisible) {
                workflowBuildsSheetState.hide()
            }
            showWorkflowBuilds = false
            showUpdate = true
        }
    }

    fun closeFrequencyChooser() {
        // Let the chooser settle out before removing it from composition, just
        // like the app's other selection sheets.
        scope.launch {
            frequencyChooserSheetState.hide()
            showFrequencyChooser = false
        }
    }

    fun chooseUpdateFrequency(value: UpdateFrequency) {
        require(value != UpdateFrequency.CUSTOM)
        val schedule = UpdateSchedule(value, customInterval)
        if (value != frequency) {
            frequency = value
            updatePrefs.updateSchedule = schedule
            UpdateScheduler.apply(context, schedule)
        }
        closeFrequencyChooser()
    }

    fun saveCustomUpdateFrequency() {
        val parsed = customIntervalText.toIntOrNull()
        if (CustomUpdateInterval.validationError(parsed, customIntervalUnit) != null) return
        val interval = CustomUpdateInterval(requireNotNull(parsed), customIntervalUnit)
        val schedule = UpdateSchedule(UpdateFrequency.CUSTOM, interval)
        customInterval = interval
        frequency = UpdateFrequency.CUSTOM
        updatePrefs.updateSchedule = schedule
        UpdateScheduler.apply(context, schedule)
        closeFrequencyChooser()
    }

    // A check runs in this screen's CoroutineScope, which the rotation layout
    // swap cancels. Checking therefore can NEVER still be in flight in a newly
    // created composition, so a retained one is stale -- clear it instead of
    // leaving a spinner that never resolves. Runs once per composition, so a
    // check genuinely in progress is untouched.
    LaunchedEffect(Unit) {
        if (updateState == UpdateState.Checking) {
            updateState = UpdateState.Idle
            checkLabel = "Check Now"
        }
        (workflowCatalogState as? WorkflowCatalogState.Loading)?.let { loading ->
            workflowCatalogState = loading.previous?.let { WorkflowCatalogState.Loaded(it) }
                ?: WorkflowCatalogState.Idle
        }
        if (workflowInstallState is WorkflowInstallState.Downloading ||
            workflowInstallState is WorkflowInstallState.Verifying
        ) {
            workflowInstallState = WorkflowInstallState.Idle
        }
    }

    fun checkForUpdates() {
        scope.launch {
            updateState = UpdateState.Checking
            delay(1200) // brief delay so the "Checking" state is visible
            val latest = fetchLatestRelease(
                repo = GITHUB_REPO,
                includePrereleases = includePrereleases,
            )
            if (latest == null) {
                updateState = UpdateState.Error
                checkLabel = "Retry"
                return@launch
            }
            val current = currentVersionName(context)
            if (current == null) {
                updateState = UpdateState.UpToDate
                checkLabel = "Check Again"
                return@launch
            }
            updateState = if (isNewerVersion(latest.tag, current)) {
                UpdateState.Available(
                    tag = latest.tag,
                    htmlUrl = latest.htmlUrl,
                    releaseNotes = latest.body,
                    directApkUrl = latest.apkUrl,
                    apkSizeBytes = latest.apkSizeBytes,
                    prerelease = latest.prerelease,
                )
            } else {
                checkLabel = "Check Again"
                UpdateState.UpToDate
            }
        }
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
                    icon = Icons.Filled.Sync,
                    title = "Updates & Settings",
                    subtitle = "Check for updates from GitHub",
                    onClick = {
                        showUpdate = true
                        requestNotificationPermission()
                        if (updateState is UpdateState.Idle) checkForUpdates()
                    }
                )
                RowDivider()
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

    if (showUpdate) {
        NazoModalSheet(
            onDismissRequest = { showUpdate = false },
            sheetState = updateSheetState,
        ) {
            UpdateMenuContent(
                state = updateState,
                downloadState = downloadState,
                currentVersion = versionName,
                checkLabel = checkLabel,
                onCheckForUpdates = { checkForUpdates() },
                onStartDownload = { apkUrl, size -> startDownload(apkUrl, size) },
                onCancelDownload = { cancelDownload() },
                onInstall = { UpdateDownloader.install(context) },
                onOpenBrowser = { url -> onOpenBrowser(url) },
                frequency = frequency,
                customInterval = customInterval,
                onOpenFrequencyChooser = {
                    customIntervalText = customInterval.value.toString()
                    customIntervalUnit = customInterval.unit
                    editingCustomFrequency = false
                    showFrequencyChooser = true
                },
                onBrowseWorkflowBuilds = { openWorkflowBuildsSheet() },
                includePrereleases = includePrereleases,
                prereleaseToggleEnabled =
                    downloadState !is ApkDownloadState.Running && updateState !is UpdateState.Checking,
                onIncludePrereleasesChange = { include ->
                    if (include != includePrereleases) {
                        includePrereleases = include
                        updatePrefs.includePrereleases = include
                        downloadState = ApkDownloadState.Idle
                        checkLabel = "Check Again"
                        checkForUpdates()
                    }
                },
            )
        }
    }

    if (showWorkflowBuilds) {
        NazoModalSheet(
            onDismissRequest = { returnToUpdateSheet() },
            sheetState = workflowBuildsSheetState,
        ) {
            WorkflowBuildBrowserContent(
                catalogState = workflowCatalogState,
                installState = workflowInstallState,
                installedWorkflowSha = BuildConfig.WORKFLOW_BUILD_SHA,
                selectedRunId = selectedWorkflowRunId,
                onSelectRun = { runId -> selectedWorkflowRunId = runId },
                onRefresh = { loadWorkflowBuilds(forceRefresh = true) },
                onDownload = { build, artifact ->
                    startWorkflowDownload(build, artifact)
                },
                onCancelDownload = { cancelWorkflowDownload() },
                onInstallAgain = {
                    if (!WorkflowArtifactInstaller.install(context)) {
                        Toast.makeText(
                            context,
                            "The verified workflow APK is no longer available",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                },
                onOpenWorkflow = { url -> onOpenBrowser(url) },
                onUseReleaseUpdater = { returnToUpdateSheet() },
            )
        }
    }

    if (showFrequencyChooser) {
        val customIntervalError = CustomUpdateInterval.validationError(
            customIntervalText.toIntOrNull(),
            customIntervalUnit,
        )
        NazoModalSheet(
            onDismissRequest = { showFrequencyChooser = false },
            sheetState = frequencyChooserSheetState,
        ) {
            NazoSheetColumn {
                NazoSheetHeader(
                    icon = Icons.Filled.Schedule,
                    title = "Automatic update checks",
                    subtitle = "Choose when Nazo should look for a new GitHub release.",
                )
                Spacer(Modifier.height(16.dp))
                SettingsCard {
                    UpdateFrequency.entries.forEachIndexed { index, option ->
                        val customExpanded = option == UpdateFrequency.CUSTOM &&
                            editingCustomFrequency
                        UpdateFrequencyOptionRow(
                            frequency = option,
                            customInterval = customInterval,
                            selected = option == frequency,
                            expanded = customExpanded,
                            onClick = {
                                if (option == UpdateFrequency.CUSTOM) {
                                    editingCustomFrequency = !editingCustomFrequency
                                } else {
                                    chooseUpdateFrequency(option)
                                }
                            },
                        )
                        if (option == UpdateFrequency.CUSTOM) {
                            AnimatedVisibility(
                                visible = customExpanded,
                                enter = expandVertically(animationSpec = tween(220)) +
                                    fadeIn(animationSpec = tween(220)),
                                exit = shrinkVertically(animationSpec = tween(220)) +
                                    fadeOut(animationSpec = tween(220)),
                            ) {
                                Column {
                                    RowDivider()
                                    CustomUpdateIntervalEditor(
                                        value = customIntervalText,
                                        unit = customIntervalUnit,
                                        error = customIntervalError,
                                        onValueChange = { input ->
                                            customIntervalText = input.filter(Char::isDigit).take(6)
                                        },
                                        onUnitChange = { customIntervalUnit = it },
                                        onSave = ::saveCustomUpdateFrequency,
                                    )
                                }
                            }
                        }
                        if (index != UpdateFrequency.entries.lastIndex) {
                            RowDivider()
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NazoSurfaceVariant.copy(alpha = 0.65f),
                ) {
                    Text(
                        text = "Background checks use the selected interval as a target. " +
                            "Android may run them later to protect battery or wait for a connection.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoTextSecondary,
                    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateMenuContent(
    state: UpdateState,
    downloadState: ApkDownloadState,
    currentVersion: String,
    checkLabel: String,
    onCheckForUpdates: () -> Unit,
    onStartDownload: (String, Long) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenBrowser: (String) -> Unit,
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
    onOpenFrequencyChooser: () -> Unit,
    onBrowseWorkflowBuilds: () -> Unit,
    includePrereleases: Boolean,
    prereleaseToggleEnabled: Boolean,
    onIncludePrereleasesChange: (Boolean) -> Unit,
) {
    val appContext = LocalContext.current.applicationContext
    // Retained with its file list for the same reason as the sheet around it:
    // a confirm dialog that came back without the files it is about to delete
    // would be both useless and dangerous.
    var apkFilesToClean by rememberRetained<List<File>>("About.apkFilesToClean") { emptyList() }
    var showCleanupConfirm by rememberRetained("About.showCleanupConfirm") { false }

    fun promptApkCleanup() {
        val found = UpdateDownloader.findApkFiles(appContext)
        if (found.isEmpty()) {
            Toast.makeText(appContext, "No APK files to clean up", Toast.LENGTH_SHORT).show()
        } else {
            apkFilesToClean = found
            showCleanupConfirm = true
        }
    }

    // This sheet rolls its own column rather than using NazoSheetColumn, so it
    // needs the same cap + scroll: in landscape the update panel is taller than
    // the window and the buttons at the bottom were unreachable. Uses the
    // shared helper so it also leaves room for the status bar and drag handle,
    // without which the sheet fills the window and judders on a fast fling.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = sheetContentMaxHeight())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        NazoSheetHeader(
            icon = Icons.Filled.NewReleases,
            title = "App updates",
            subtitle = "Installed version $currentVersion",
        )

        Spacer(Modifier.height(16.dp))

        // Status Card with smooth height expansion — a quiet, non-bouncy
        // settle so the moving text stays easy to read.
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    )
                ),
            colors = CardDefaults.cardColors(
                containerColor = NazoSurfaceVariant.copy(alpha = 0.6f),
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Crossfade status header content smoothly
                AnimatedContent(
                    targetState = state,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + expandVertically()) togetherWith
                            (fadeOut(animationSpec = tween(200)) + shrinkVertically())
                    },
                    label = "status_transition",
                ) { targetState ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (targetState) {
                                is UpdateState.Checking -> Icons.Filled.Sync
                                is UpdateState.Available -> Icons.Filled.NewReleases
                                is UpdateState.UpToDate -> Icons.Filled.CheckCircle
                                is UpdateState.Error -> Icons.Filled.Error
                                is UpdateState.Idle -> Icons.Filled.Info
                            },
                            contentDescription = null,
                            tint = if (targetState is UpdateState.Error) {
                                NazoError
                            } else {
                                NazoPrimary
                            },
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = when (targetState) {
                                is UpdateState.Checking -> "Checking GitHub..."
                                is UpdateState.Available -> if (targetState.prerelease) {
                                    "Pre-release ${targetState.tag} is available!"
                                } else {
                                    "Version ${targetState.tag} is available!"
                                }
                                is UpdateState.UpToDate -> if (includePrereleases) {
                                    "No newer release or pre-release is available."
                                } else {
                                    "Nazo is up to date."
                                }
                                is UpdateState.Error -> "Failed to check for updates."
                                is UpdateState.Idle -> "Ready to check."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (targetState is UpdateState.Error) {
                                NazoError
                            } else {
                                NazoTextPrimary
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                // Keep release data mounted through the collapse; otherwise
                // leaving Available clears the panel before its exit can draw.
                NazoTransientMessage(
                    value = state as? UpdateState.Available,
                    label = "availableUpdateDetails",
                ) { availableState ->
                    Column {
                        Spacer(Modifier.height(16.dp))

                        // Current → New version comparison.
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = NazoSurfaceVariant.copy(alpha = 0.5f),
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "Current",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NazoTextSecondary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = NazoBackground,
                                    ) {
                                        Text(
                                            text = "v${currentVersion.removePrefix("v")}",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NazoTextPrimary,
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = NazoPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = if (availableState.prerelease) "Pre-release" else "New",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NazoTextSecondary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = NazoPrimary,
                                    ) {
                                        Text(
                                            text = "v${availableState.tag.removePrefix("v")}",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NazoOnPrimary,
                                        )
                                    }
                                }
                            }
                        }

                        if (availableState.prerelease) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = NazoPrimary.copy(alpha = 0.10f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Science,
                                        contentDescription = null,
                                        tint = NazoPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Pre-release builds may be less stable than public releases.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NazoTextPrimary,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "What's New:",
                            style = MaterialTheme.typography.labelLarge,
                            color = NazoTextSecondary,
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 150.dp)
                                .padding(top = 8.dp),
                            shape = MaterialTheme.shapes.small,
                            color = NazoSurfaceVariant.copy(alpha = 0.5f),
                        ) {
                            Text(
                                text = availableState.releaseNotes.ifBlank { "No release notes provided." },
                                modifier = Modifier
                                    .padding(12.dp)
                                    .verticalScroll(rememberScrollState()),
                                style = MaterialTheme.typography.bodySmall,
                                color = NazoTextSecondary,
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        when (downloadState) {
                            is ApkDownloadState.Running -> {
                                // Live in-sheet progress: bar + MB counter + percent.
                                val total = downloadState.total
                                val fraction = if (total > 0) {
                                    (downloadState.downloaded.toFloat() / total).coerceIn(0f, 1f)
                                } else null
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.5.dp,
                                        color = NazoPrimary,
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Downloading…",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NazoTextPrimary,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                if (fraction != null) {
                                    LinearProgressIndicator(
                                        progress = { fraction },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = NazoPrimary,
                                        trackColor = NazoSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${formatMb(downloadState.downloaded)} / ${formatMb(total)} MB",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NazoTextSecondary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "${(fraction * 100).toInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NazoPrimary,
                                        )
                                    }
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = NazoPrimary,
                                        trackColor = NazoSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${formatMb(downloadState.downloaded)} MB so far",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NazoTextSecondary,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                NazoSecondaryButton(
                                    onClick = onCancelDownload,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Cancel")
                                }
                            }

                            is ApkDownloadState.Done -> {
                                NazoPrimaryButton(
                                    onClick = onInstall,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(
                                        Icons.Filled.InstallMobile,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Install Update")
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Download complete — the installer should have opened. Tap again if you dismissed it.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NazoTextSecondary,
                                )
                            }

                            else -> {
                                if (downloadState is ApkDownloadState.Failed) {
                                    Text(
                                        text = "Download failed: ${downloadState.message}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NazoError,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (availableState.directApkUrl != null) {
                                        NazoPrimaryButton(
                                            onClick = {
                                                onStartDownload(
                                                    availableState.directApkUrl,
                                                    availableState.apkSizeBytes,
                                                )
                                            },
                                            modifier = Modifier.weight(1.35f),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                        ) {
                                            Icon(
                                                Icons.Filled.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (downloadState is ApkDownloadState.Failed) {
                                                    "Retry Download"
                                                } else {
                                                    "Download & Install"
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    } else {
                                        NazoPrimaryButton(
                                            onClick = { onOpenBrowser(availableState.htmlUrl) },
                                            modifier = Modifier.weight(1.35f),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                        ) {
                                            Text(
                                                text = "Download Manually",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    NazoSecondaryButton(
                                        onClick = { onOpenBrowser(availableState.htmlUrl) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    ) {
                                        Text(
                                            text = "View on GitHub",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Animated visibility for Check Now / Retry / Check Again button
                AnimatedVisibility(
                    visible = state !is UpdateState.Checking && state !is UpdateState.Available,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NazoSecondaryButton(onClick = { promptApkCleanup() }, muted = true) {
                                Text(
                                    "Clean up APKs",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            NazoPrimaryButton(onClick = onCheckForUpdates) {
                                Text(checkLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.12f))
        Spacer(Modifier.height(16.dp))

        // Preferences Section
        Text(
            text = "Preferences",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NazoTextPrimary,
        )

        Spacer(Modifier.height(8.dp))

        // This is a normal Nazo settings row rather than a read-only text
        // field. Besides matching every other chooser in the app, plain Text
        // avoids the long-press selection handles exposed by TextField.
        SettingsCard {
            ActionRow(
                icon = Icons.Filled.Science,
                title = "Browse workflow builds",
                subtitle = "Choose a successful GitHub Actions snapshot to install",
                onClick = onBrowseWorkflowBuilds,
            )
            RowDivider()
            ActionRow(
                icon = Icons.Filled.Schedule,
                title = "Automatic update checks",
                subtitle = "${freqLabel(frequency, customInterval)} · " +
                    frequencyDescription(frequency, customInterval),
                onClick = onOpenFrequencyChooser,
            )
            RowDivider()
            UpdatePreferenceSwitchRow(
                icon = Icons.Filled.Science,
                title = "Include pre-release updates",
                subtitle = "Receive beta and release-candidate builds. These may be less stable.",
                checked = includePrereleases,
                enabled = prereleaseToggleEnabled,
                onCheckedChange = onIncludePrereleasesChange,
            )
        }
    }

    // Keep this compact confirmation above the still-mounted update sheet.
    // Opening a second ModalBottomSheet here would stack two drag/scrim state
    // machines; replacing the parent sheet would also make Back discard the
    // updater instead of returning to it.
    if (showCleanupConfirm) {
        AlertDialog(
            onDismissRequest = { showCleanupConfirm = false },
            title = { Text("Clean up APK files?", color = NazoTextPrimary) },
            text = {
                val totalBytes = apkFilesToClean.sumOf { it.length() }
                Column {
                    Text(
                        "Found ${apkFilesToClean.size} APK file(s) totaling ${formatBytes(totalBytes)}:",
                        color = NazoTextSecondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    apkFilesToClean.forEach { file ->
                        Text("• ${file.name}", style = MaterialTheme.typography.bodyMedium, color = NazoTextSecondary)
                    }
                }
            },
            confirmButton = {
                // Deletes files off the device: destructive, so it reads as
                // destructive rather than sharing the accent with Cancel.
                NazoDangerButton(onClick = {
                    val deleted = UpdateDownloader.deleteApkFiles(apkFilesToClean)
                    showCleanupConfirm = false
                    Toast.makeText(
                        appContext,
                        if (deleted == apkFilesToClean.size) "Deleted $deleted APK file(s)"
                        else "Deleted $deleted of ${apkFilesToClean.size} APK file(s)",
                        Toast.LENGTH_SHORT,
                    ).show()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                NazoSecondaryButton(onClick = { showCleanupConfirm = false }, muted = true) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun UpdatePreferenceSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
        enabled = enabled,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onValueChange = { value ->
                    Haptics.soft(context)
                    onCheckedChange(value)
                },
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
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
                tint = if (enabled) NazoTextPrimary else NazoTextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) NazoTextPrimary else NazoTextSecondary.copy(alpha = 0.5f),
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary.copy(alpha = if (enabled) 1f else 0.5f),
            )
        }
        Spacer(Modifier.width(8.dp))
        // The full row owns the switch semantics and callback; the visual
        // Switch stays passive so tapping it cannot fire twice.
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
    }
}

@Composable
private fun UpdateFrequencyOptionRow(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "customFrequencyArrow",
    )
    val clickModifier = if (frequency == UpdateFrequency.CUSTOM) {
        Modifier
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                stateDescription = when {
                    selected && expanded -> "Selected, expanded"
                    selected -> "Selected, collapsed"
                    expanded -> "Expanded"
                    else -> "Collapsed"
                }
            }
    } else {
        Modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            role = Role.RadioButton,
            onClick = onClick,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                color = if (selected) NazoPrimary.copy(alpha = 0.09f) else NazoSurface,
                shape = shape,
            )
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (frequency == UpdateFrequency.CUSTOM) {
                    "Custom · ${customInterval.displayLabel()}"
                } else {
                    freqLabel(frequency, customInterval)
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) NazoPrimary else NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = frequencyDescription(frequency, customInterval),
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        if (frequency == UpdateFrequency.CUSTOM) {
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) {
                    "Hide custom interval"
                } else {
                    "Edit custom interval"
                },
                tint = if (selected) NazoPrimary else NazoTextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(arrowRotation),
            )
        }
    }
}

@Composable
private fun CustomUpdateIntervalEditor(
    value: String,
    unit: UpdateIntervalUnit,
    error: String?,
    onValueChange: (String) -> Unit,
    onUnitChange: (UpdateIntervalUnit) -> Unit,
    onSave: () -> Unit,
) {
    val parsedValue = value.toIntOrNull()
    val preview = "Every $value " +
        if (parsedValue == 1) unit.singularLabel() else unit.pluralLabel()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NazoPrimary.copy(alpha = 0.045f))
            .padding(16.dp),
    ) {
        Text(
            text = "Set your interval",
            style = MaterialTheme.typography.titleSmall,
            color = NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Choose a whole number and a unit. Custom checks can repeat " +
                "from every 15 minutes up to every 90 days.",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repeat every") },
            placeholder = { Text(CustomUpdateInterval.Default.value.toString()) },
            singleLine = true,
            isError = error != null,
            supportingText = { Text(error ?: preview) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UpdateIntervalUnit.entries.forEach { option ->
                UpdateIntervalUnitChoice(
                    unit = option,
                    selected = unit == option,
                    onClick = { onUnitChange(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        NazoPrimaryButton(
            onClick = onSave,
            enabled = error == null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Use custom schedule")
        }
    }
}

@Composable
private fun UpdateIntervalUnitChoice(
    unit: UpdateIntervalUnit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(
                if (selected) NazoPrimary else NazoSurface,
                shape,
            )
            .border(
                1.dp,
                if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.22f),
                shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = unit.pluralLabel().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) NazoOnPrimary else NazoTextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024f * 1024f))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024f)
    else -> "$bytes B"
}

private fun freqLabel(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
): String = when (frequency) {
    UpdateFrequency.EVERY_LAUNCH -> "Every time Nazo opens"
    UpdateFrequency.WEEKLY -> "Every 7 days"
    UpdateFrequency.BI_WEEKLY -> "Every 14 days"
    UpdateFrequency.CUSTOM -> customInterval.displayLabel()
    UpdateFrequency.NEVER -> "Manual only"
}

private fun frequencyDescription(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
): String = when (frequency) {
    UpdateFrequency.EVERY_LAUNCH -> "Checks once at launch; no repeating background check"
    UpdateFrequency.WEEKLY -> "Schedules a background check about once a week"
    UpdateFrequency.BI_WEEKLY -> "Schedules a background check about once every two weeks"
    UpdateFrequency.CUSTOM -> "Background interval saved as " +
        customInterval.displayLabel().removePrefix("Every ")
    UpdateFrequency.NEVER -> "Never checks automatically; Check Now still works"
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


