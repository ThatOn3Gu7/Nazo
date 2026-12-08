package quiz.thaton3app.nazo.ui.screens

import android.Manifest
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdateAlt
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import quiz.thaton3app.nazo.BuildConfig
import quiz.thaton3app.nazo.data.CustomUpdateInterval
import quiz.thaton3app.nazo.data.GITHUB_REPO
import quiz.thaton3app.nazo.data.UpdateDownloader
import quiz.thaton3app.nazo.data.UpdateFrequency
import quiz.thaton3app.nazo.data.UpdateIntervalUnit
import quiz.thaton3app.nazo.data.UpdatePrefs
import quiz.thaton3app.nazo.data.UpdateSchedule
import quiz.thaton3app.nazo.data.UpdateScheduler
import quiz.thaton3app.nazo.data.WorkflowArtifactInstaller
import quiz.thaton3app.nazo.data.WorkflowBuild
import quiz.thaton3app.nazo.data.WorkflowBuildArtifact
import quiz.thaton3app.nazo.data.currentVersionName
import quiz.thaton3app.nazo.data.displayLabel
import quiz.thaton3app.nazo.data.fetchLatestRelease
import quiz.thaton3app.nazo.data.isNewerVersion
import quiz.thaton3app.nazo.data.loadWorkflowBuildCatalog
import quiz.thaton3app.nazo.data.pluralLabel
import quiz.thaton3app.nazo.data.readCachedWorkflowBuildCatalog
import quiz.thaton3app.nazo.data.singularLabel
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoDangerButton
import quiz.thaton3app.nazo.ui.components.NazoModalSheet
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.NazoSheetColumn
import quiz.thaton3app.nazo.ui.components.NazoSheetHeader
import quiz.thaton3app.nazo.ui.components.NazoTransientMessage
import quiz.thaton3app.nazo.ui.components.SettingsSpotlightRequest
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.components.rememberHapticBack
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberRetained
import quiz.thaton3app.nazo.ui.components.settingsSearchSpotlight
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

private sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data object UpToDate : AppUpdateState
    data object Error : AppUpdateState
    data class Available(
        val tag: String,
        val htmlUrl: String,
        val releaseNotes: String,
        val directApkUrl: String?,
        val apkSizeBytes: Long = -1L,
        val prerelease: Boolean = false,
    ) : AppUpdateState
}

private sealed interface AppUpdateDownloadState {
    data object Idle : AppUpdateDownloadState
    data class Running(val downloaded: Long, val total: Long) : AppUpdateDownloadState
    data object Done : AppUpdateDownloadState
    data class Failed(val message: String) : AppUpdateDownloadState
}

private data class UpdateStatusPresentation(
    val eyebrow: String,
    val title: String,
    val detail: String,
    val icon: ImageVector,
    val accent: Color,
)

private fun updateStatusPresentation(
    state: AppUpdateState,
    includePrereleases: Boolean,
): UpdateStatusPresentation = when (state) {
    AppUpdateState.Idle -> UpdateStatusPresentation(
        eyebrow = "READY",
        title = "Your update center",
        detail = "Check GitHub for the newest compatible Nazo release.",
        icon = Icons.Filled.SystemUpdateAlt,
        accent = NazoPrimary,
    )
    AppUpdateState.Checking -> UpdateStatusPresentation(
        eyebrow = "CHECKING GITHUB",
        title = "Looking for a newer build",
        detail = "Comparing the installed version with the selected release channel.",
        icon = Icons.Filled.Sync,
        accent = NazoPrimary,
    )
    AppUpdateState.UpToDate -> UpdateStatusPresentation(
        eyebrow = "UP TO DATE",
        title = "You have the latest ${if (includePrereleases) "eligible" else "stable"} release",
        detail = "Nazo will keep following your automatic check schedule.",
        icon = Icons.Filled.CheckCircle,
        accent = NazoSuccess,
    )
    AppUpdateState.Error -> UpdateStatusPresentation(
        eyebrow = "CHECK INTERRUPTED",
        title = "GitHub could not be reached",
        detail = "Your installed app is unchanged. Check the connection and try again.",
        icon = Icons.Filled.Error,
        accent = NazoError,
    )
    is AppUpdateState.Available -> UpdateStatusPresentation(
        eyebrow = if (state.prerelease) "PRE-RELEASE AVAILABLE" else "UPDATE AVAILABLE",
        title = "Nazo ${state.tag.removePrefix("v")} is ready",
        detail = if (state.prerelease) {
            "A newer test release matches your selected channel."
        } else {
            "A newer stable release is available to download."
        },
        icon = Icons.Filled.NewReleases,
        accent = NazoPrimary,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdatesScreen(
    onBackClick: () -> Unit = {},
    spotlightRequest: SettingsSpotlightRequest? = null,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val currentVersion = remember { currentVersionName(context) ?: BuildConfig.VERSION_NAME }
    val updatePrefs = remember(context) { UpdatePrefs(context) }

    var updateState by rememberRetained<AppUpdateState>("AppUpdates.state") {
        AppUpdateState.Idle
    }
    var checkLabel by rememberRetained("AppUpdates.checkLabel") { "Check now" }
    var downloadState by remember { mutableStateOf<AppUpdateDownloadState>(AppUpdateDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }

    var frequency by remember { mutableStateOf(updatePrefs.updateFrequency) }
    var customInterval by remember { mutableStateOf(updatePrefs.customUpdateInterval) }
    var includePrereleases by remember { mutableStateOf(updatePrefs.includePrereleases) }
    var customIntervalText by rememberRetained("AppUpdates.customIntervalText") {
        customInterval.value.toString()
    }
    var customIntervalUnit by rememberRetained("AppUpdates.customIntervalUnit") {
        customInterval.unit
    }
    var editingCustomFrequency by rememberRetained("AppUpdates.editingCustom") { false }
    var showFrequencyChooser by rememberRetained("AppUpdates.showFrequencyChooser") { false }
    val frequencyChooserSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showWorkflowBuilds by rememberRetained("AppUpdates.showWorkflowBuilds") { false }
    val workflowBuildsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var workflowCatalogState by rememberRetained<WorkflowCatalogState>(
        "AppUpdates.workflowCatalogState"
    ) {
        readCachedWorkflowBuildCatalog(context)?.let(WorkflowCatalogState::Loaded)
            ?: WorkflowCatalogState.Idle
    }
    var selectedWorkflowRunId by rememberRetained<Long?>(
        "AppUpdates.selectedWorkflowRunId"
    ) { null }
    var workflowInstallState by remember {
        mutableStateOf<WorkflowInstallState>(WorkflowInstallState.Idle)
    }
    var workflowDownloadJob by remember { mutableStateOf<Job?>(null) }

    var apkFilesToClean by rememberRetained<List<java.io.File>>(
        "AppUpdates.apkFilesToClean"
    ) { emptyList() }
    var showCleanupConfirm by rememberRetained("AppUpdates.showCleanupConfirm") { false }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* WorkManager independently checks permission before notifying. */ }

    fun requestNotificationPermission() {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun openBrowser(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun checkForUpdates() {
        if (updateState is AppUpdateState.Checking) return
        scope.launch {
            updateState = AppUpdateState.Checking
            delay(700L)
            val latest = fetchLatestRelease(
                repo = GITHUB_REPO,
                includePrereleases = includePrereleases,
            )
            if (latest == null) {
                updateState = AppUpdateState.Error
                checkLabel = "Retry"
                return@launch
            }
            updateState = if (isNewerVersion(latest.tag, currentVersion)) {
                AppUpdateState.Available(
                    tag = latest.tag,
                    htmlUrl = latest.htmlUrl,
                    releaseNotes = latest.body,
                    directApkUrl = latest.apkUrl,
                    apkSizeBytes = latest.apkSizeBytes,
                    prerelease = latest.prerelease,
                )
            } else {
                checkLabel = "Check again"
                AppUpdateState.UpToDate
            }
        }
    }

    fun startDownload(apkUrl: String, expectedSize: Long) {
        if (downloadState is AppUpdateDownloadState.Running) return
        downloadState = AppUpdateDownloadState.Running(0L, expectedSize)
        downloadJob = scope.launch {
            try {
                UpdateDownloader.downloadApk(context, apkUrl) { downloaded, total ->
                    downloadState = AppUpdateDownloadState.Running(
                        downloaded = downloaded,
                        total = if (total > 0L) total else expectedSize,
                    )
                }
                downloadState = AppUpdateDownloadState.Done
                UpdateDownloader.install(context)
            } catch (cancelled: CancellationException) {
                downloadState = AppUpdateDownloadState.Idle
                throw cancelled
            } catch (error: Exception) {
                downloadState = AppUpdateDownloadState.Failed(
                    error.message ?: "Download failed"
                )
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
                if (
                    selectedWorkflowRunId == null ||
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
        if (
            workflowInstallState is WorkflowInstallState.Downloading ||
            workflowInstallState is WorkflowInstallState.Verifying
        ) return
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

    fun closeFrequencyChooser() {
        scope.launch {
            frequencyChooserSheetState.hide()
            showFrequencyChooser = false
        }
    }

    fun applyBuiltInFrequency(value: UpdateFrequency) {
        require(value != UpdateFrequency.CUSTOM)
        val schedule = UpdateSchedule(value, customInterval)
        frequency = value
        updatePrefs.updateSchedule = schedule
        UpdateScheduler.apply(context, schedule)
        closeFrequencyChooser()
    }

    fun saveCustomFrequency() {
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

    fun promptApkCleanup() {
        val found = UpdateDownloader.findApkFiles(appContext)
        if (found.isEmpty()) {
            Toast.makeText(context, "No downloaded APKs to clean up", Toast.LENGTH_SHORT).show()
        } else {
            apkFilesToClean = found
            showCleanupConfirm = true
        }
    }

    LaunchedEffect(Unit) {
        if (updateState == AppUpdateState.Checking) {
            updateState = AppUpdateState.Idle
            checkLabel = "Check now"
        }
        (workflowCatalogState as? WorkflowCatalogState.Loading)?.let { loading ->
            workflowCatalogState = loading.previous?.let(WorkflowCatalogState::Loaded)
                ?: WorkflowCatalogState.Idle
        }
        if (
            workflowInstallState is WorkflowInstallState.Downloading ||
            workflowInstallState is WorkflowInstallState.Verifying
        ) {
            workflowInstallState = WorkflowInstallState.Idle
        }
        requestNotificationPermission()
        if (updateState is AppUpdateState.Idle) checkForUpdates()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = if (isLandscape()) 48.dp else 28.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            AppUpdatesHeader(onBackClick = onBackClick)
            Spacer(Modifier.height(20.dp))

            UpdateStatusHero(
                state = updateState,
                currentVersion = currentVersion,
                includePrereleases = includePrereleases,
                checkLabel = checkLabel,
                onCheck = ::checkForUpdates,
                modifier = Modifier.settingsSearchSpotlight(
                    SettingsSearchIds.AppUpdates,
                    spotlightRequest,
                    cornerRadius = 28.dp,
                ),
            )

            NazoTransientMessage(
                value = updateState as? AppUpdateState.Available,
                label = "appUpdateAvailableRelease",
            ) { available ->
                Column {
                    Spacer(Modifier.height(18.dp))
                    AvailableReleaseCard(
                        available = available,
                        currentVersion = currentVersion,
                        downloadState = downloadState,
                        onStartDownload = ::startDownload,
                        onCancelDownload = ::cancelDownload,
                        onInstall = { UpdateDownloader.install(context) },
                        onOpenBrowser = ::openBrowser,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            UpdateSectionHeading(
                title = "AUTOMATION",
                subtitle = "Choose how Nazo watches for new releases.",
            )
            Spacer(Modifier.height(10.dp))
            UpdateTable {
                UpdateActionRow(
                    icon = Icons.Filled.Schedule,
                    title = "Automatic update checks",
                    subtitle = "${updateFrequencyLabel(frequency, customInterval)} · " +
                        updateFrequencyDescription(frequency, customInterval),
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.UpdateFrequency,
                        spotlightRequest,
                    ),
                    onClick = {
                        customIntervalText = customInterval.value.toString()
                        customIntervalUnit = customInterval.unit
                        editingCustomFrequency = false
                        showFrequencyChooser = true
                    },
                )
                UpdateRowDivider()
                UpdateSwitchRow(
                    icon = Icons.Filled.Science,
                    title = "Pre-release channel",
                    subtitle = "Include beta and release-candidate versions",
                    checked = includePrereleases,
                    enabled = downloadState !is AppUpdateDownloadState.Running &&
                        updateState !is AppUpdateState.Checking,
                    modifier = Modifier.settingsSearchSpotlight(
                        SettingsSearchIds.PrereleaseUpdates,
                        spotlightRequest,
                    ),
                    onCheckedChange = { include ->
                        if (include != includePrereleases) {
                            includePrereleases = include
                            updatePrefs.includePrereleases = include
                            downloadState = AppUpdateDownloadState.Idle
                            checkLabel = "Check again"
                            checkForUpdates()
                        }
                    },
                )
            }

            Spacer(Modifier.height(24.dp))
            UpdateSectionHeading(
                title = "RELEASE LAB",
                subtitle = "Advanced tools for testing builds and managing installers.",
            )
            Spacer(Modifier.height(10.dp))
            UpdateTable {
                UpdateActionRow(
                    icon = Icons.Filled.AccountTree,
                    title = "Workflow builds",
                    subtitle = "Inspect and install a successful GitHub Actions snapshot",
                    onClick = {
                        showWorkflowBuilds = true
                        val needsRefresh = when (val state = workflowCatalogState) {
                            WorkflowCatalogState.Idle -> true
                            is WorkflowCatalogState.Loaded -> state.catalog.stale
                            else -> false
                        }
                        if (needsRefresh) loadWorkflowBuilds()
                    },
                )
                UpdateRowDivider()
                UpdateActionRow(
                    icon = Icons.Filled.CleaningServices,
                    title = "Downloaded installers",
                    subtitle = "Remove APK files left by release and workflow downloads",
                    onClick = ::promptApkCleanup,
                )
            }

            Spacer(Modifier.height(16.dp))
            UpdateTimingNote()
        }
    }

    if (showFrequencyChooser) {
        val error = CustomUpdateInterval.validationError(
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
                UpdateTable {
                    UpdateFrequency.entries.forEachIndexed { index, option ->
                        val customExpanded = option == UpdateFrequency.CUSTOM &&
                            editingCustomFrequency
                        UpdateFrequencyRow(
                            frequency = option,
                            customInterval = customInterval,
                            selected = option == frequency,
                            expanded = customExpanded,
                            onClick = {
                                if (option == UpdateFrequency.CUSTOM) {
                                    editingCustomFrequency = !editingCustomFrequency
                                } else {
                                    applyBuiltInFrequency(option)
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
                                    UpdateRowDivider()
                                    CustomIntervalEditor(
                                        value = customIntervalText,
                                        unit = customIntervalUnit,
                                        error = error,
                                        onValueChange = { input ->
                                            customIntervalText = input.filter(Char::isDigit).take(6)
                                        },
                                        onUnitChange = { customIntervalUnit = it },
                                        onSave = ::saveCustomFrequency,
                                    )
                                }
                            }
                        }
                        if (index != UpdateFrequency.entries.lastIndex) UpdateRowDivider()
                    }
                }
                Spacer(Modifier.height(12.dp))
                UpdateTimingNote()
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    if (showWorkflowBuilds) {
        NazoModalSheet(
            onDismissRequest = { showWorkflowBuilds = false },
            sheetState = workflowBuildsSheetState,
        ) {
            WorkflowBuildBrowserContent(
                catalogState = workflowCatalogState,
                installState = workflowInstallState,
                installedWorkflowSha = BuildConfig.WORKFLOW_BUILD_SHA,
                selectedRunId = selectedWorkflowRunId,
                onSelectRun = { selectedWorkflowRunId = it },
                onRefresh = { loadWorkflowBuilds(forceRefresh = true) },
                onDownload = ::startWorkflowDownload,
                onCancelDownload = {
                    workflowDownloadJob?.cancel()
                    workflowDownloadJob = null
                },
                onInstallAgain = {
                    if (!WorkflowArtifactInstaller.install(context)) {
                        Toast.makeText(
                            context,
                            "The verified workflow APK is no longer available",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                },
                onOpenWorkflow = ::openBrowser,
                onUseReleaseUpdater = { showWorkflowBuilds = false },
            )
        }
    }

    if (showCleanupConfirm) {
        AlertDialog(
            onDismissRequest = { showCleanupConfirm = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CleaningServices,
                    contentDescription = null,
                    tint = NazoError,
                )
            },
            title = { Text("Remove downloaded installers?") },
            text = {
                val totalBytes = apkFilesToClean.sumOf(java.io.File::length)
                Column {
                    Text(
                        "${apkFilesToClean.size} APK file(s) use ${formatUpdateBytes(totalBytes)}.",
                        color = NazoTextSecondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    apkFilesToClean.forEach { file ->
                        Text(
                            "• ${file.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoTextSecondary,
                        )
                    }
                }
            },
            confirmButton = {
                NazoDangerButton(
                    onClick = {
                        val deleted = UpdateDownloader.deleteApkFiles(apkFilesToClean)
                        showCleanupConfirm = false
                        Toast.makeText(
                            context,
                            "Removed $deleted of ${apkFilesToClean.size} APK file(s)",
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                ) { Text("Remove") }
            },
            dismissButton = {
                NazoSecondaryButton(
                    onClick = { showCleanupConfirm = false },
                    muted = true,
                ) { Text("Keep files") }
            },
        )
    }
}

@Composable
private fun AppUpdatesHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val interaction = remember { MutableInteractionSource() }
        val shape = rememberNazoPillCornerMorphShape(
            interactionSource = interaction,
            pressedCornerPercent = 28f,
        )
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interaction,
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(NazoSurface, shape),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = NazoTextPrimary,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "App updates",
                style = MaterialTheme.typography.titleLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Releases, automation, and installer tools",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(NazoPrimary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.SystemUpdateAlt,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun UpdateStatusHero(
    state: AppUpdateState,
    currentVersion: String,
    includePrereleases: Boolean,
    checkLabel: String,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val presentation = updateStatusPresentation(state, includePrereleases)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            presentation.accent.copy(alpha = 0.22f),
                            NazoSurface,
                            NazoSurfaceVariant.copy(alpha = 0.78f),
                        )
                    )
                )
                .border(
                    1.dp,
                    presentation.accent.copy(alpha = 0.28f),
                    RoundedCornerShape(28.dp),
                )
                .padding(20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = presentation.accent.copy(alpha = 0.16f),
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = presentation.icon,
                                transitionSpec = {
                                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                                },
                                label = "updateStatusIcon",
                            ) { icon ->
                                if (state is AppUpdateState.Checking) {
                                    CircularProgressIndicator(
                                        color = presentation.accent,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = presentation.accent,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = presentation.eyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = presentation.accent,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(3.dp))
                        AnimatedContent(
                            targetState = presentation.title,
                            transitionSpec = {
                                fadeIn(tween(240)) togetherWith fadeOut(tween(160))
                            },
                            label = "updateStatusTitle",
                        ) { title ->
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = NazoTextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = presentation.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary,
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NazoBackground.copy(alpha = 0.72f),
                    ) {
                        Text(
                            text = "INSTALLED  v${currentVersion.removePrefix("v")}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = NazoTextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (state !is AppUpdateState.Available) {
                        NazoPrimaryButton(
                            onClick = onCheck,
                            enabled = state !is AppUpdateState.Checking,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(checkLabel, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableReleaseCard(
    available: AppUpdateState.Available,
    currentVersion: String,
    downloadState: AppUpdateDownloadState,
    onStartDownload: (String, Long) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenBrowser: (String) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NazoSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            NazoPrimary.copy(alpha = 0.20f),
        ),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(NazoPrimary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        tint = NazoPrimary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Release ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (available.prerelease) "Pre-release channel" else "Stable channel",
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoTextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NazoSurfaceVariant.copy(alpha = 0.62f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VersionColumn("Installed", currentVersion, false, Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NazoPrimary,
                    )
                    VersionColumn("Available", available.tag, true, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "WHAT'S NEW",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp),
                shape = RoundedCornerShape(16.dp),
                color = NazoSurfaceVariant.copy(alpha = 0.48f),
            ) {
                Text(
                    text = available.releaseNotes.ifBlank { "No release notes were provided." },
                    modifier = Modifier
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
            Spacer(Modifier.height(16.dp))
            DownloadControls(
                available = available,
                state = downloadState,
                onStartDownload = onStartDownload,
                onCancelDownload = onCancelDownload,
                onInstall = onInstall,
                onOpenBrowser = onOpenBrowser,
            )
        }
    }
}

@Composable
private fun VersionColumn(
    label: String,
    version: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(5.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (highlighted) NazoPrimary else NazoBackground,
        ) {
            Text(
                text = "v${version.removePrefix("v")}",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = if (highlighted) NazoOnPrimary else NazoTextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun DownloadControls(
    available: AppUpdateState.Available,
    state: AppUpdateDownloadState,
    onStartDownload: (String, Long) -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenBrowser: (String) -> Unit,
) {
    when (state) {
        is AppUpdateDownloadState.Running -> {
            val fraction = if (state.total > 0L) {
                (state.downloaded.toFloat() / state.total).coerceIn(0f, 1f)
            } else null
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = NazoPrimary,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Downloading installer",
                    style = MaterialTheme.typography.titleSmall,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            if (fraction == null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = NazoPrimary,
                    trackColor = NazoSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row {
                    Text(
                        text = "${formatUpdateMb(state.downloaded)} / ${formatUpdateMb(state.total)} MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoTextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${(fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = NazoPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            NazoSecondaryButton(
                onClick = onCancelDownload,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Cancel download") }
        }
        AppUpdateDownloadState.Done -> {
            NazoPrimaryButton(
                onClick = onInstall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.InstallMobile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open installer")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "The APK is verified by Android during installation. Tap again if the installer was dismissed.",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        else -> {
            if (state is AppUpdateDownloadState.Failed) {
                Text(
                    text = "Download failed: ${state.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoError,
                )
                Spacer(Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NazoPrimaryButton(
                    onClick = {
                        available.directApkUrl?.let {
                            onStartDownload(it, available.apkSizeBytes)
                        } ?: onOpenBrowser(available.htmlUrl)
                    },
                    modifier = Modifier.weight(1.35f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            available.directApkUrl == null -> "Open release"
                            state is AppUpdateDownloadState.Failed -> "Retry download"
                            else -> "Download update"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                NazoSecondaryButton(
                    onClick = { onOpenBrowser(available.htmlUrl) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Icon(
                        Icons.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("GitHub", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun UpdateSectionHeading(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = NazoPrimary,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
    }
}

@Composable
private fun UpdateTable(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .border(
                1.dp,
                NazoTextSecondary.copy(alpha = 0.09f),
                RoundedCornerShape(22.dp),
            ),
        content = content,
    )
}

@Composable
private fun UpdateRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = NazoTextSecondary.copy(alpha = 0.12f),
    )
}

@Composable
private fun UpdateActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NazoPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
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
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = NazoTextSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun UpdateSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
        enabled = enabled,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = LocalIndication.current,
                onValueChange = {
                    Haptics.soft(context)
                    onCheckedChange(it)
                },
            )
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(NazoPrimary.copy(alpha = if (enabled) 0.12f else 0.05f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) NazoPrimary else NazoTextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) NazoTextPrimary else NazoTextSecondary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun UpdateFrequencyRow(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 0.dp,
        pressedCorner = 12.dp,
    )
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "appUpdateCustomArrow",
    )
    val clickModifier = if (frequency == UpdateFrequency.CUSTOM) {
        Modifier
            .clickable(
                interactionSource = interaction,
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
            interactionSource = interaction,
            indication = LocalIndication.current,
            role = Role.RadioButton,
            onClick = onClick,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) NazoPrimary.copy(alpha = 0.09f) else NazoSurface)
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (frequency == UpdateFrequency.CUSTOM) {
                    "Custom · ${customInterval.displayLabel()}"
                } else {
                    updateFrequencyLabel(frequency, customInterval)
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) NazoPrimary else NazoTextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = updateFrequencyDescription(frequency, customInterval),
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
        if (frequency == UpdateFrequency.CUSTOM) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Hide custom interval" else "Edit custom interval",
                tint = if (selected) NazoPrimary else NazoTextSecondary,
                modifier = Modifier.rotate(arrowRotation),
            )
        }
    }
}

@Composable
private fun CustomIntervalEditor(
    value: String,
    unit: UpdateIntervalUnit,
    error: String?,
    onValueChange: (String) -> Unit,
    onUnitChange: (UpdateIntervalUnit) -> Unit,
    onSave: () -> Unit,
) {
    val parsed = value.toIntOrNull()
    val preview = "Every $value " +
        if (parsed == 1) unit.singularLabel() else unit.pluralLabel()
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
            text = "Choose a whole number and unit from 15 minutes through 90 days.",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repeat every") },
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
                IntervalUnitChoice(
                    unit = option,
                    selected = option == unit,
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
        ) { Text("Use custom schedule") }
    }
}

@Composable
private fun IntervalUnitChoice(
    unit: UpdateIntervalUnit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interaction,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(if (selected) NazoPrimary else NazoSurface, shape)
            .border(
                1.dp,
                if (selected) NazoPrimary else NazoTextSecondary.copy(alpha = 0.22f),
                shape,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                interactionSource = interaction,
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

@Composable
private fun UpdateTimingNote() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NazoSurfaceVariant.copy(alpha = 0.62f),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = NazoPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Automatic checks use the selected interval as a target. Android may run " +
                    "them later to protect battery or wait for a connection.",
                style = MaterialTheme.typography.bodySmall,
                color = NazoTextSecondary,
            )
        }
    }
}

private fun updateFrequencyLabel(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
): String = when (frequency) {
    UpdateFrequency.EVERY_LAUNCH -> "Every time Nazo opens"
    UpdateFrequency.WEEKLY -> "Every 7 days"
    UpdateFrequency.BI_WEEKLY -> "Every 14 days"
    UpdateFrequency.CUSTOM -> customInterval.displayLabel()
    UpdateFrequency.NEVER -> "Manual only"
}

private fun updateFrequencyDescription(
    frequency: UpdateFrequency,
    customInterval: CustomUpdateInterval,
): String = when (frequency) {
    UpdateFrequency.EVERY_LAUNCH -> "Checks once at launch"
    UpdateFrequency.WEEKLY -> "Background check about once a week"
    UpdateFrequency.BI_WEEKLY -> "Background check about once every two weeks"
    UpdateFrequency.CUSTOM -> "Saved as " + customInterval.displayLabel().removePrefix("Every ")
    UpdateFrequency.NEVER -> "Check now remains available"
}

private fun formatUpdateMb(bytes: Long): String =
    String.format(java.util.Locale.US, "%.1f", bytes / 1048576.0)

private fun formatUpdateBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024f * 1024f))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024f)
    else -> "$bytes B"
}
