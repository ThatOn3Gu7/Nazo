package quiz.thaton3app.nazo

import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.doOnPreDraw
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.memory.MemoryCache
import quiz.thaton3app.nazo.LauncherIconSwitcher
import quiz.thaton3app.nazo.crash.CrashRecoveryActivity
import quiz.thaton3app.nazo.crash.CrashReporter
import quiz.thaton3app.nazo.crash.CrashReportStore
import quiz.thaton3app.nazo.data.UpdateDownloader
import quiz.thaton3app.nazo.data.UpdatePrefs
import quiz.thaton3app.nazo.data.profile.ProfileImageStore
import quiz.thaton3app.nazo.data.UpdateScheduler
import quiz.thaton3app.nazo.data.settings.ThemePreferences
import quiz.thaton3app.nazo.performance.PerformanceBudget
import quiz.thaton3app.nazo.performance.PerformanceMonitor
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.NazoApp
import quiz.thaton3app.nazo.widget.NazoWidgetProvider

open class MainActivity : ComponentActivity() {
    private var frameMetricsThread: HandlerThread? = null
    private var frameMetricsListener: Window.OnFrameMetricsAvailableListener? = null
    private var frameMetricsRegistered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Fallback for launches that DON'T come from a per-icon launcher activity
        // (e.g. the Daily Challenge shortcut, which targets MainActivity directly):
        // re-theme so the splash still matches the chosen icon. The starting window
        // itself is already correct whenever a Launcher* entry was tapped, since
        // that component carries the theme in the manifest. Must run before
        // installSplashScreen(), which reads windowSplashScreen* off the theme.
        applyIconSplashTheme()
        // MUST be the first statement after that (before super.onCreate) so the system
        // splash window is installed and handed off before any content is drawn.
        installSplashScreen()
        PerformanceMonitor.markActivityLaunch()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The isolated recovery process is started directly by the uncaught
        // exception handler. If Android blocked that foreground handoff, this
        // durable fallback opens the same report on the next launcher tap.
        if (CrashReportStore.hasPending(this)) {
            CrashReporter.note("Pending crash report opened from launcher fallback")
            CrashRecoveryActivity.openPending(this)
            finish()
            return
        }
        CrashReporter.note("Main activity created")
        // Prepare PCM and native static tracks while the launch UI settles, so
        // the first preview or answer cue is as responsive as every later one.
        Sounds.warmUp(applicationContext)
        // Schedule background update checks per the saved frequency preference.
        UpdateScheduler.apply(this, UpdatePrefs(this).updateSchedule)
        // Successful package replacement normally delivers MY_PACKAGE_REPLACED
        // to the cleanup receiver. This launch-time check is a durable fallback:
        // it deletes only when Android's lastUpdateTime advanced after we opened
        // an installer, never while a downloaded APK is still waiting for retry.
        UpdateDownloader.cleanupCompletedInstall(applicationContext)
        // Safety net for profile-picture drafts: they are deleted as soon as
        // the user backs out of the picker, but a process death mid-edit would
        // strand one in the cache. Only touches cacheDir/profile_drafts.
        ProfileImageStore.clearAllDrafts(this)
        // Animated avatars: register coil-gif's decoders on the singleton
        // ImageLoader BEFORE any composable loads an image. ImageDecoderDecoder
        // (API 28+) handles GIFs and animated WebPs; GifDecoder covers the
        // remaining APIs with Movie. Without this, Coil renders only the first
        // frame of an animated avatar. The process-scoped guard keeps a
        // re-entered activity from discarding the already-built singleton (and
        // its memory cache).
        if (!coilConfigured) {
            coilConfigured = true
            Coil.setImageLoader(object : ImageLoaderFactory {
                override fun newImageLoader(): ImageLoader =
                    ImageLoader.Builder(applicationContext)
                        .memoryCache {
                            MemoryCache.Builder(applicationContext)
                                .maxSizeBytes(
                                    PerformanceBudget.imageBudgetBytes(
                                        Runtime.getRuntime().maxMemory()
                                    ).toInt()
                                )
                                .build()
                        }
                        .components {
                            if (Build.VERSION.SDK_INT >= 28) {
                                add(ImageDecoderDecoder.Factory())
                            } else {
                                add(GifDecoder.Factory())
                            }
                        }
                        .build()
            })
        }
        // Re-render any placed widget from current storage on every launch.
        //
        // This is the supported recovery path after "Clear data". Android does
        // NOT deliver ACTION_PACKAGE_DATA_CLEARED to the package whose own data
        // was cleared, so the app cannot react to the clear itself, and the
        // launcher keeps showing the last RemoteViews it was given — stale
        // streak and Daily text — until something updates the widget. The first
        // launch after a clear is the earliest moment we are allowed to run, so
        // it repaints from the now-empty stores.
        //
        // Do NOT replace this with a self-targeted data-cleared receiver; it
        // will never fire. See NazoWidgetProvider for the full explanation.
        NazoWidgetProvider.refreshAll(applicationContext)
        setContent {
            NazoApp(launchDailyChallenge = intent?.action == ACTION_DAILY)
        }
        window.decorView.doOnPreDraw {
            PerformanceMonitor.markFirstFrame()
            reportFullyDrawn()
        }
    }

    override fun onStart() {
        super.onStart()
        PerformanceMonitor.onForeground(applicationContext)
        startFrameMetrics()
        sampleGlobalImageCache()
    }

    /**
     * Re-themes the window to the splash variant matching the user's chosen app
     * icon, so the post-process-start splash is the same color as the launcher tile.
     *
     * Note this canNOT affect the *starting window* (the frame the system draws
     * before the process exists) — that comes from the launched component's
     * manifest theme, which is why each icon has its own Launcher* activity.
     * This only covers non-icon entry points like the launcher shortcut.
     *
     * Only applies when the icon is NOT following the OS theme — the classic green
     * pair keeps `Theme.Nazo.Splash`, whose background is already day/night aware.
     */
    private fun applyIconSplashTheme() {
        val prefs = ThemePreferences(this)
        if (prefs.iconFollowsOsTheme) return
        // option() already falls back to the classic icon for a retired id, so a
        // stale pref degrades to the default splash rather than crashing.
        LauncherIconSwitcher.option(prefs.appIcon).splashTheme?.let(::setTheme)
    }

    override fun onStop() {
        sampleGlobalImageCache()
        stopFrameMetrics()
        PerformanceMonitor.onBackground(applicationContext)
        super.onStop()
        CrashReporter.note("Main activity stopped")
        // Don't swap during a config-change-driven restart (e.g. rotation).
        if (isChangingConfigurations) return
        syncIconToOsTheme()
    }

    override fun onDestroy() {
        stopFrameMetrics()
        super.onDestroy()
    }

    private fun startFrameMetrics() {
        if (frameMetricsRegistered) return
        val thread = frameMetricsThread ?: HandlerThread("nazo-frame-metrics").also {
            it.start()
            frameMetricsThread = it
        }
        val listener = frameMetricsListener ?: Window.OnFrameMetricsAvailableListener {
                _, metrics, droppedSinceLastInvocation ->
            PerformanceMonitor.recordFrame(
                durationNanos = metrics.getMetric(FrameMetrics.TOTAL_DURATION),
                droppedReports = droppedSinceLastInvocation,
            )
        }.also { frameMetricsListener = it }
        window.addOnFrameMetricsAvailableListener(listener, Handler(thread.looper))
        frameMetricsRegistered = true
    }

    private fun stopFrameMetrics() {
        if (frameMetricsRegistered) {
            frameMetricsListener?.let(window::removeOnFrameMetricsAvailableListener)
            frameMetricsRegistered = false
        }
        frameMetricsThread?.quitSafely()
        frameMetricsThread = null
        frameMetricsListener = null
    }

    private fun sampleGlobalImageCache() {
        runCatching {
            PerformanceMonitor.sampleImageLoader(
                owner = "coil-global-cache",
                imageLoader = Coil.imageLoader(applicationContext),
            )
        }
    }

    // Silently sync the launcher icon to the current OS theme when leaving the app.
    // Never called while the app is visible, because disabling the alias that launched
    // the current session would kill that task.
    private fun syncIconToOsTheme() {
        val prefs = ThemePreferences(this)
        if (!prefs.iconFollowsOsTheme) return
        val desiredNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        if (LauncherIconSwitcher.appliedNight(this) != desiredNight) {
            LauncherIconSwitcher.apply(this, desiredNight)
            prefs.appliedLauncherNight = if (desiredNight) "dark" else "light"
        }
    }

    companion object {
        /** Launcher long-press shortcut (res/xml/shortcuts.xml) → jump into the Daily Challenge. */
        const val ACTION_DAILY = "quiz.thaton3app.nazo.action.DAILY"

        /**
         * Process-scoped: coil's singleton can only be configured once per
         * process without wiping its memory cache, and MainActivity may be
         * re-entered (launcher aliases, the Daily shortcut).
         */
        private var coilConfigured = false
    }
}
