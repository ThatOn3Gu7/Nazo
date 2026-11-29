package quiz.thaton3app.nazo.ui.mode

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineCapabilityTest {

    private val providerRequired = setOf(
        NazoMode.QUIZ,
        NazoMode.CATEGORY_CLIMB,
        NazoMode.REVERSE_QUIZ,
        NazoMode.CONFIDENCE,
        NazoMode.GUESSING,
    )
    private val localFallback = setOf(
        NazoMode.SURVIVAL,
        NazoMode.SUDDEN_DEATH,
        NazoMode.VERSUS,
    )

    @Test
    fun everyModeDeclaresItsOfflineAndOnlineContract() {
        NazoMode.entries.filterNot { it == NazoMode.GUESSING }.forEach { mode ->
            assertTrue("$mode should declare packaged play", mode.offlineCapability.worksOffline)
            assertEquals(
                LocalPlaySource.BuiltInQuestionBank,
                mode.offlineCapability.localSource,
            )
        }
        assertFalse(NazoMode.GUESSING.offlineCapability.worksOffline)
        assertNull(NazoMode.GUESSING.offlineCapability.localSource)

        providerRequired.forEach { mode ->
            assertEquals(
                OnlineProviderPolicy.Required,
                mode.offlineCapability.onlineProviderPolicy,
            )
        }
        localFallback.forEach { mode ->
            assertEquals(
                OnlineProviderPolicy.PreferAiWithLocalFallback,
                mode.offlineCapability.onlineProviderPolicy,
            )
        }
        assertEquals(
            OnlineProviderPolicy.AlwaysLocal,
            NazoMode.BLITZ.offlineCapability.onlineProviderPolicy,
        )
    }

    @Test
    fun offlineModeUsesPackagedContentOrExplainsTheOnlineOnlyMode() {
        NazoMode.entries.filterNot { it == NazoMode.GUESSING }.forEach { mode ->
            assertEquals(
                "$mode offline route",
                ModeLaunchRoute.Local,
                mode.resolveLaunchRoute(
                    offlineMode = true,
                    networkAvailable = true,
                    providerReady = true,
                ),
            )
        }
        assertEquals(
            ModeLaunchRoute.NeedsConnection,
            NazoMode.GUESSING.resolveLaunchRoute(
                offlineMode = true,
                networkAvailable = true,
                providerReady = true,
            ),
        )
    }

    @Test
    fun missingNetworkUsesTheSameDeclaredOfflineCapability() {
        NazoMode.entries.filterNot { it == NazoMode.GUESSING }.forEach { mode ->
            assertEquals(
                "$mode disconnected route",
                ModeLaunchRoute.Local,
                mode.resolveLaunchRoute(
                    offlineMode = false,
                    networkAvailable = false,
                    providerReady = true,
                ),
            )
        }
        assertEquals(
            ModeLaunchRoute.NeedsConnection,
            NazoMode.GUESSING.resolveLaunchRoute(
                offlineMode = false,
                networkAvailable = false,
                providerReady = true,
            ),
        )
    }

    @Test
    fun onlineReadyProviderUsesAiExceptForAlwaysLocalBlitz() {
        NazoMode.entries.filterNot { it == NazoMode.BLITZ }.forEach { mode ->
            assertEquals(
                "$mode ready-provider route",
                ModeLaunchRoute.Ai,
                mode.resolveLaunchRoute(
                    offlineMode = false,
                    networkAvailable = true,
                    providerReady = true,
                ),
            )
        }
        assertEquals(
            ModeLaunchRoute.Local,
            NazoMode.BLITZ.resolveLaunchRoute(
                offlineMode = false,
                networkAvailable = true,
                providerReady = true,
            ),
        )
    }

    @Test
    fun missingProviderBlocksRequiredModesAndFallsBackOnlyWhereDeclared() {
        providerRequired.forEach { mode ->
            assertEquals(
                "$mode missing-provider route",
                ModeLaunchRoute.NeedsProvider,
                mode.resolveLaunchRoute(
                    offlineMode = false,
                    networkAvailable = true,
                    providerReady = false,
                ),
            )
        }
        localFallback.forEach { mode ->
            assertEquals(
                "$mode local fallback route",
                ModeLaunchRoute.Local,
                mode.resolveLaunchRoute(
                    offlineMode = false,
                    networkAvailable = true,
                    providerReady = false,
                ),
            )
        }
        assertEquals(
            ModeLaunchRoute.Local,
            NazoMode.BLITZ.resolveLaunchRoute(
                offlineMode = false,
                networkAvailable = true,
                providerReady = false,
            ),
        )
    }
}
