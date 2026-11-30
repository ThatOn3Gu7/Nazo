package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {
    @Test
    fun appearanceCanBeFoundByThemeAndAccentLanguage() {
        assertEquals(
            listOf(SettingsSearchTarget.Appearance),
            settingsSearchResults("theme accent").map(SettingsSearchEntry::target),
        )
    }

    @Test
    fun soundAndLargeTextRouteToAccessibilityStudio() {
        assertEquals(
            listOf(SettingsSearchTarget.Accessibility),
            settingsSearchResults("sound").map(SettingsSearchEntry::target),
        )
        assertEquals(
            listOf(SettingsSearchTarget.Accessibility),
            settingsSearchResults("large text").map(SettingsSearchEntry::target),
        )
    }

    @Test
    fun providerAndBackupAcceptTheWordsPlayersActuallyUse() {
        assertEquals(
            listOf(SettingsSearchTarget.AiProvider),
            settingsSearchResults("api model").map(SettingsSearchEntry::target),
        )
        assertEquals(
            listOf(SettingsSearchTarget.BackupRestore),
            settingsSearchResults("export history").map(SettingsSearchEntry::target),
        )
    }

    @Test
    fun matchingIsCaseInsensitiveTokenizedAndDeterministic() {
        assertEquals(
            listOf(SettingsSearchTarget.AiProvider),
            settingsSearchResults("  OPENROUTER   KEY ").map(SettingsSearchEntry::target),
        )
        assertTrue(settingsSearchResults("setting that does not exist").isEmpty())
        assertTrue(settingsSearchResults("   ").isEmpty())
    }
}
