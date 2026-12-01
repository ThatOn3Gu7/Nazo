package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTopicInputTest {

    private val available = listOf(
        "Characters",
        "Jujutsu Kaisen",
        "Naruto",
        "One Piece",
        "Powers",
        "Story",
        "Naruto Shippuden",
        "One-Punch Man",
        "Pokémon",
        "Sailor Moon",
        "Spy x Family",
        "Sports",
        "Studio Ghibli",
    )

    @Test
    fun blankTopicOffersCuratedStartersInAStableOrder() {
        assertEquals(
            listOf("Naruto", "One Piece", "Jujutsu Kaisen", "Characters"),
            homeTopicSuggestions("   ", available),
        )
    }

    @Test
    fun typedTopicMatchesCaseInsensitivelyAndCapsTheTray() {
        assertEquals(
            listOf("Naruto", "Naruto Shippuden"),
            homeTopicSuggestions("  NARUTO ", available),
        )
        assertEquals(8, homeTopicSuggestions("s", available).size)
    }

    @Test
    fun curatedStartersAreOnlyOfferedWhenTheyExist() {
        assertEquals(
            listOf("Naruto", "Characters"),
            homeTopicSuggestions("", listOf("Characters", "Naruto")),
        )
    }

    @Test
    fun focusedHomeGivesSuggestionsExclusiveUseOfTheTopicTray() {
        val recentTopics = listOf("Naruto", "One Piece")

        assertTrue(focusedHomeRecentTopicsVisible(recentTopics, topicFieldFocused = false))
        assertFalse(focusedHomeRecentTopicsVisible(recentTopics, topicFieldFocused = true))
        assertFalse(focusedHomeRecentTopicsVisible(emptyList(), topicFieldFocused = false))
    }

    @Test
    fun recentTopicRowTrimsDeduplicatesAndKeepsTheNewestSix() {
        assertEquals(
            listOf(
                "Naruto",
                "One Piece",
                "Bleach",
                "Jujutsu Kaisen",
                "Demon Slayer",
                "Spy x Family",
            ),
            homeRecentTopics(
                listOf(
                    "  Naruto  ",
                    "naruto",
                    "",
                    " unknown ",
                    "One Piece",
                    "Bleach",
                    "Jujutsu Kaisen",
                    "Demon Slayer",
                    "Spy x Family",
                    "Sailor Moon",
                ),
            ),
        )
    }
}
