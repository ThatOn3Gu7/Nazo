package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileNicknameFallbackTest {

    @Test
    fun `provider failure names provider and preserves current-name context`() {
        val failure = nicknameProviderFailure("gemini")

        assertEquals("Google Gemini", failure.providerName)
        assertTrue(failure.message.contains("couldn't generate a username"))
        assertTrue(failure.message.contains("current name is unchanged"))
    }

    @Test
    fun `unknown provider still gets useful generic recovery copy`() {
        val failure = nicknameProviderFailure("future-provider")

        assertEquals("The AI provider", failure.providerName)
        assertTrue(failure.message.startsWith("The AI provider couldn't"))
    }

    @Test
    fun `local fallback stays available after the active error is cleared`() {
        val failed = NicknameFallbackSession().providerFailed("openrouter")

        val afterLocalSuggestion = failed.clearActiveError()
        val afterAnotherAttemptStarts = afterLocalSuggestion.clearActiveError()

        assertEquals("OpenRouter", afterLocalSuggestion.localFallback?.providerName)
        assertEquals(null, afterLocalSuggestion.activeError)
        assertEquals("OpenRouter", afterAnotherAttemptStarts.localFallback?.providerName)
    }

    @Test
    fun `a new sheet session starts without the previous local fallback`() {
        val previousSession = NicknameFallbackSession().providerFailed("gemini")
        val reopenedSession = NicknameFallbackSession()

        assertTrue(previousSession.localFallback != null)
        assertEquals(null, reopenedSession.localFallback)
        assertEquals(null, reopenedSession.activeError)
    }

    @Test
    fun `local fallback skips current and previous suggestions case insensitively`() {
        val candidates = ArrayDeque(listOf("CurrentName", "oldname", "FreshName"))

        val selected = nextLocalNickname(
            current = "currentname",
            previousSuggestions = listOf("OldName"),
            candidate = candidates::removeFirst,
        )

        assertEquals("FreshName", selected)
    }

    @Test
    fun `local fallback bounds a repeating candidate source`() {
        var calls = 0

        val selected = nextLocalNickname(
            current = "Repeated",
            previousSuggestions = emptyList(),
            candidate = {
                calls += 1
                "Repeated"
            },
            maxAttempts = 4,
        )

        assertEquals("Repeated", selected)
        assertEquals(4, calls)
    }
}
