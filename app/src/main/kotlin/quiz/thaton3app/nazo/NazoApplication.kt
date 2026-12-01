package quiz.thaton3app.nazo

import android.app.Application
import android.content.Context
import quiz.thaton3app.nazo.crash.CrashReporter
import quiz.thaton3app.nazo.performance.PerformanceMonitor

/** Process entry point so crashes in activities, receivers, or background work share one handler. */
class NazoApplication : Application() {
    override fun attachBaseContext(base: Context) {
        PerformanceMonitor.markProcessStart()
        super.attachBaseContext(base)
    }

    override fun onCreate() {
        super.onCreate()
        // The recovery screen lives in an isolated process. Installing the
        // handler there could turn a recovery-UI bug into an endless loop.
        if (!CrashReporter.isRecoveryProcess()) {
            CrashReporter.install(this)
            CrashReporter.note("Nazo process started")
        }
    }
}
