package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ui.mode.ModeLaunchRoute
import quiz.thaton3app.nazo.ui.mode.NazoMode

class HomeSetupValidationTest {

    @Test
    fun onlineGenerationExplainsMissingProviderOrModelBeforeLaunch() {
        val noProvider = validate(
            mode = NazoMode.QUIZ,
            providerReady = false,
        )
        assertFalse(noProvider.canLaunch)
        assertEquals(ModeLaunchRoute.NeedsProvider, noProvider.launchRoute)
        assertTrue(noProvider.providerMessage.orEmpty().contains("provider key"))
        assertNull(noProvider.topicMessage)

        val noModel = validate(
            mode = NazoMode.CONFIDENCE,
            providerReady = false,
            keyWithoutModel = true,
        )
        assertFalse(noModel.canLaunch)
        assertTrue(noModel.providerMessage.orEmpty().contains("Choose a model"))
    }

    @Test
    fun readyOnlineProviderAcceptsAFreeTextTopic() {
        val result = validate(
            mode = NazoMode.REVERSE_QUIZ,
            providerReady = true,
            localTopicAvailable = false,
        )

        assertTrue(result.canLaunch)
        assertEquals(ModeLaunchRoute.Ai, result.launchRoute)
        assertNull(result.topicMessage)
        assertNull(result.providerMessage)
    }

    @Test
    fun everyLocalRouteExplainsAnUnavailableTopicBesideTheField() {
        listOf(
            NazoMode.QUIZ,
            NazoMode.CATEGORY_CLIMB,
            NazoMode.REVERSE_QUIZ,
            NazoMode.CONFIDENCE,
            NazoMode.SURVIVAL,
            NazoMode.SUDDEN_DEATH,
            NazoMode.VERSUS,
        ).forEach { mode ->
            val result = validate(
                mode = mode,
                offline = true,
                providerReady = true,
                localTopicAvailable = false,
            )
            assertFalse("$mode should block an unavailable local topic", result.canLaunch)
            assertTrue(result.topicMessage.orEmpty().contains("built-in question bank"))
            assertNull(result.providerMessage)
        }

        val blitz = validate(
            mode = NazoMode.BLITZ,
            providerReady = true,
            localTopicAvailable = false,
        )
        assertFalse(blitz.canLaunch)
        assertTrue(blitz.topicMessage.orEmpty().contains("mixed anime"))
    }

    @Test
    fun exactCachedSetupKeepsACustomTopicAvailableOffline() {
        val result = validate(
            mode = NazoMode.QUIZ,
            offline = true,
            providerReady = true,
            localTopicAvailable = false,
            cachedSetupAvailable = true,
        )

        assertTrue(result.canLaunch)
        assertEquals(ModeLaunchRoute.Local, result.launchRoute)
        assertNull(result.topicMessage)
    }

    @Test
    fun blankOrAvailableLocalTopicRemainsLaunchable() {
        assertTrue(
            validate(
                mode = NazoMode.QUIZ,
                topic = "",
                offline = true,
                providerReady = false,
                localTopicAvailable = true,
            ).canLaunch,
        )
        assertTrue(
            validate(
                mode = NazoMode.BLITZ,
                topic = "Naruto",
                providerReady = false,
                localTopicAvailable = true,
            ).canLaunch,
        )
    }

    @Test
    fun localFallbackModesValidateTopicWhenProviderIsAbsent() {
        val available = validate(
            mode = NazoMode.SURVIVAL,
            providerReady = false,
            localTopicAvailable = true,
        )
        assertTrue(available.canLaunch)
        assertEquals(ModeLaunchRoute.Local, available.launchRoute)

        val unavailable = validate(
            mode = NazoMode.VERSUS,
            providerReady = false,
            localTopicAvailable = false,
        )
        assertFalse(unavailable.canLaunch)
        assertTrue(unavailable.topicMessage.orEmpty().contains("built-in question bank"))
    }

    @Test
    fun disconnectedQuestionModesUseLocalValidationEvenWithAProvider() {
        val result = validate(
            mode = NazoMode.CATEGORY_CLIMB,
            networkAvailable = false,
            providerReady = true,
            localTopicAvailable = false,
        )

        assertFalse(result.canLaunch)
        assertTrue(result.topicMessage.orEmpty().contains("built-in question bank"))
        assertNull(result.providerMessage)
    }

    @Test
    fun guessingExplainsEachOnlineRequirementWithoutCheckingLocalTopics() {
        val offline = validate(
            mode = NazoMode.GUESSING,
            offline = true,
            providerReady = true,
        )
        assertFalse(offline.canLaunch)
        assertTrue(offline.providerMessage.orEmpty().contains("Offline mode"))

        val disconnected = validate(
            mode = NazoMode.GUESSING,
            networkAvailable = false,
            providerReady = true,
        )
        assertFalse(disconnected.canLaunch)
        assertEquals(ModeLaunchRoute.NeedsConnection, disconnected.launchRoute)
        assertTrue(disconnected.providerMessage.orEmpty().contains("internet connection"))

        val noProvider = validate(
            mode = NazoMode.GUESSING,
            providerReady = false,
        )
        assertFalse(noProvider.canLaunch)
        assertTrue(noProvider.providerMessage.orEmpty().contains("provider key"))

        val ready = validate(
            mode = NazoMode.GUESSING,
            providerReady = true,
            localTopicAvailable = false,
        )
        assertTrue(ready.canLaunch)
        assertNull(ready.topicMessage)
    }

    @Test
    fun longUnavailableTopicIsBoundedInTheVisibleMessage() {
        val topic = "A".repeat(100)
        val result = validate(
            mode = NazoMode.BLITZ,
            topic = topic,
            providerReady = false,
            localTopicAvailable = false,
        )

        assertFalse(result.canLaunch)
        assertTrue(result.topicMessage.orEmpty().contains("…"))
        assertFalse(result.topicMessage.orEmpty().contains(topic))
    }

    private fun validate(
        mode: NazoMode,
        topic: String = "Unshipped Topic",
        offline: Boolean = false,
        networkAvailable: Boolean = true,
        providerReady: Boolean,
        keyWithoutModel: Boolean = false,
        localTopicAvailable: Boolean = true,
        cachedSetupAvailable: Boolean = false,
    ) = homeSetupValidation(
        mode = mode,
        topic = topic,
        offline = offline,
        networkAvailable = networkAvailable,
        providerReady = providerReady,
        keyWithoutModel = keyWithoutModel,
        localTopicAvailable = localTopicAvailable,
        cachedSetupAvailable = cachedSetupAvailable,
    )
}
