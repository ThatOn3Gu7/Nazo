package quiz.thaton3app.nazo

import android.app.Application
import quiz.thaton3app.nazo.crash.CrashReporter

/** Process entry point so crashes in activities, receivers, or background work share one handler. */
class NazoApplication : Application() {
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
