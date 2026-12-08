package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsLayoutContractTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }
    private val source = File(
        repoRoot,
        "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/SettingsScreen.kt",
    ).readText()
    private val rootLayout = source
        .substringAfter("fun SettingsScreen(")
        .substringBefore("private fun SettingsSearchField(")

    @Test
    fun `root settings use two cohesive divided tables`() {
        assertTrue(rootLayout.contains("SectionLabel(\"PLAY & SERVICES\")"))
        assertTrue(rootLayout.contains("SectionLabel(\"APP & DATA\")"))
        assertEquals(2, Regex("SettingsCard \\{").findAll(rootLayout).count())
        assertFalse(rootLayout.contains("SectionLabel(\"AI & ENGINE\")"))
        assertFalse(rootLayout.contains("SectionLabel(\"MODE\")"))
        assertFalse(rootLayout.contains("SectionLabel(\"REMINDERS\")"))
        assertFalse(rootLayout.contains("SectionLabel(\"GENERAL\")"))
        assertFalse(rootLayout.contains("SectionLabel(\"INFO\")"))
    }

    @Test
    fun `play controls remain together with their original behavior`() {
        val provider = rootLayout.indexOf("title = \"AI provider & API keys\"")
        val offline = rootLayout.indexOf("title = \"Offline mode\"")
        val reminder = rootLayout.indexOf("title = \"Daily reminder\"")

        assertTrue(provider >= 0)
        assertTrue(provider < offline)
        assertTrue(offline < reminder)
        assertTrue(rootLayout.contains("onClick = onOpenAiProvider"))
        assertTrue(rootLayout.contains("onCheckedChange = onForceOfflineChange"))
        assertTrue(rootLayout.contains("onCheckedChange = changeReminderSetting"))
        assertTrue(rootLayout.contains("SettingsSearchIds.OfflineMode"))
        assertTrue(rootLayout.contains("SettingsSearchIds.DailyReminder"))
    }

    @Test
    fun `app destinations form one ordered table with discoverable updates`() {
        val appearance = rootLayout.indexOf("title = \"Appearance\"")
        val accessibility = rootLayout.indexOf("title = \"Accessibility studio\"")
        val statistics = rootLayout.indexOf("title = \"Statistics\"")
        val backup = rootLayout.indexOf("title = \"Backup & Restore\"")
        val updates = rootLayout.indexOf("title = \"App updates\"")
        val about = rootLayout.indexOf("title = \"About\"")

        assertTrue(appearance >= 0)
        assertTrue(appearance < accessibility)
        assertTrue(accessibility < statistics)
        assertTrue(statistics < backup)
        assertTrue(backup < updates)
        assertTrue(updates < about)
        assertTrue(rootLayout.contains("onClick = onOpenAppUpdates"))
        assertTrue(rootLayout.contains("Icons.Filled.SystemUpdateAlt"))
    }
}
