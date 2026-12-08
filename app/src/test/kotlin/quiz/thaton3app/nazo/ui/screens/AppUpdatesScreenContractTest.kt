package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdatesScreenContractTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }
    private val updates = File(
        repoRoot,
        "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppUpdatesScreen.kt",
    ).readText()
    private val about = File(
        repoRoot,
        "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AboutScreen.kt",
    ).readText()
    private val navigation = File(
        repoRoot,
        "app/src/main/kotlin/quiz/thaton3app/nazo/ui/NazoApp.kt",
    ).readText()
    private val settings = File(
        repoRoot,
        "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/SettingsScreen.kt",
    ).readText()

    @Test
    fun `updates are a discoverable settings destination rather than about sheet`() {
        assertTrue(navigation.contains("data object AppUpdates : Screen"))
        assertTrue(navigation.contains("Screen.AppUpdates -> AppUpdatesScreen("))
        assertTrue(navigation.contains("navigate(Screen.AppUpdates)"))
        assertTrue(settings.contains("title = \"App updates\""))
        assertTrue(settings.contains("icon = Icons.Filled.SystemUpdateAlt"))
        assertTrue(settings.contains("SettingsSearchRoute.AppUpdates"))
        assertFalse(about.contains("Updates & Settings"))
        assertFalse(about.contains("UpdateMenuContent"))
        assertFalse(about.contains("showUpdate"))
    }

    @Test
    fun `dedicated page retains release download automation and workflow functions`() {
        assertTrue(updates.contains("fetchLatestRelease("))
        assertTrue(updates.contains("UpdateDownloader.downloadApk"))
        assertTrue(updates.contains("UpdateDownloader.install(context)"))
        assertTrue(updates.contains("UpdateScheduler.apply(context, schedule)"))
        assertTrue(updates.contains("updatePrefs.includePrereleases = include"))
        assertTrue(updates.contains("WorkflowBuildBrowserContent("))
        assertTrue(updates.contains("WorkflowArtifactInstaller.verify"))
        assertTrue(updates.contains("UpdateDownloader.deleteApkFiles"))
    }

    @Test
    fun `page has animated status and purpose built release visuals`() {
        assertTrue(updates.contains("private fun UpdateStatusHero("))
        assertTrue(updates.contains("Brush.linearGradient"))
        assertTrue(updates.contains("AnimatedContent("))
        assertTrue(updates.contains("NazoTransientMessage("))
        assertTrue(updates.contains("private fun AvailableReleaseCard("))
        assertTrue(updates.contains("Icons.Filled.CloudDownload"))
        assertTrue(updates.contains("Icons.Filled.AccountTree"))
        assertTrue(updates.contains("Icons.Filled.CleaningServices"))
        assertTrue(updates.contains("title = \"AUTOMATION\""))
        assertTrue(updates.contains("title = \"RELEASE LAB\""))
    }
}
