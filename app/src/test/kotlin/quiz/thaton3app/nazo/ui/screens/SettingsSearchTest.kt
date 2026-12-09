package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchTest {
    @Test
    fun searchReturnsTheActualHapticControlAndItsBreadcrumb() {
        val result = settingsSearchResults("haptic feedback").single()

        assertEquals(SettingsSearchIds.HapticFeedback, result.id)
        assertEquals("Haptic feedback", result.title)
        assertEquals(
            "Settings › Accessibility studio › Feedback",
            result.breadcrumb,
        )
    }

    @Test
    fun commonAppearanceLanguageResolvesToTheSpecificSettingGroup() {
        assertEquals(
            listOf(SettingsSearchIds.ThemeMode),
            settingsSearchResults("dark mode").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.AccentColor),
            settingsSearchResults("accent colour").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.AccentColor),
            settingsSearchResults("custom hex palette").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.SystemAppIcon),
            settingsSearchResults("system icon").map(SettingsSearchEntry::id),
        )
    }

    @Test
    fun rootQuickControlsShareThePlayAndServicesBreadcrumb() {
        val offline = settingsSearchResults("offline mode").single()
        val reminder = settingsSearchResults("daily reminder").single()

        assertEquals("Settings › Play & services", offline.breadcrumb)
        assertEquals("Settings › Play & services", reminder.breadcrumb)
    }

    @Test
    fun updateSearchOpensTheDedicatedDestinationAndSpecificPreferences() {
        assertEquals(
            listOf(SettingsSearchIds.AppUpdates),
            settingsSearchResults("download update").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.UpdateFrequency),
            settingsSearchResults("custom interval").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.PrereleaseUpdates),
            settingsSearchResults("beta release candidate").map(SettingsSearchEntry::id),
        )
        assertTrue(
            settingsSearchResults("automatic update checks").all {
                it.route == SettingsSearchRoute.AppUpdates
            },
        )
    }

    @Test
    fun providerSearchCanBeBroadOrProviderSpecific() {
        assertEquals(
            listOf(
                SettingsSearchIds.GeminiProvider,
                SettingsSearchIds.OpenRouterProvider,
                SettingsSearchIds.OpenCodeProvider,
            ),
            settingsSearchResults("api model").map(SettingsSearchEntry::id),
        )
        assertTrue(
            settingsSearchResults("api").none {
                it.id == SettingsSearchIds.HapticFeedback
            },
        )
        assertEquals(
            listOf(SettingsSearchIds.OpenRouterProvider),
            settingsSearchResults("openrouter key").map(SettingsSearchEntry::id),
        )
    }

    @Test
    fun backupSearchNamesTheExactActionInsteadOfOnlyItsScreen() {
        assertEquals(
            listOf(SettingsSearchIds.CreateBackup),
            settingsSearchResults("backup export").map(SettingsSearchEntry::id),
        )
        assertEquals(
            listOf(SettingsSearchIds.AutoBackupFrequency),
            settingsSearchResults("backup frequency").map(SettingsSearchEntry::id),
        )
    }

    @Test
    fun matchingIsCaseInsensitiveTokenizedAndCatalogIdsAreUnique() {
        assertEquals(
            listOf(SettingsSearchIds.OpenRouterProvider),
            settingsSearchResults("  OPENROUTER   KEY ").map(SettingsSearchEntry::id),
        )
        assertTrue(settingsSearchResults("setting that does not exist").isEmpty())
        assertTrue(settingsSearchResults("   ").isEmpty())
        assertEquals(
            settingsSearchCatalog.size,
            settingsSearchCatalog.map(SettingsSearchEntry::id).distinct().size,
        )
    }
}
