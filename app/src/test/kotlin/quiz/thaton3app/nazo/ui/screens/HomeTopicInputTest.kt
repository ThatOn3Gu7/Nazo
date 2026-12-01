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
    fun selectedTopicsTypeInWithBoundedUnicodeSafeFrames() {
        assertEquals(
            listOf("O", "On", "One"),
            topicSelectionRevealFrames("One", motionAllowed = true),
        )
        assertEquals(
            listOf("A", "A😀", "A😀B"),
            topicSelectionRevealFrames("A😀B", motionAllowed = true),
        )
        assertEquals(
            listOf("One Piece"),
            topicSelectionRevealFrames("One Piece", motionAllowed = false),
        )
        assertTrue(topicSelectionRevealFrames("A".repeat(40), motionAllowed = true).size <= 18)
        assertTrue(topicSelectionFrameDelayMillis(frameCount = 1) in 24L..56L)
        assertTrue(topicSelectionFrameDelayMillis(frameCount = 18) in 24L..56L)
    }

    @Test
    fun chipSelectionHighlightsImmediatelyAndKeepsTheCursorAtEachFrameEnd() {
        assertEquals(
            "One Piece",
            topicSelectionDisplayTopic(
                committedTopic = "Naruto",
                pendingSelection = "One Piece",
            ),
        )
        assertEquals(
            "Naruto",
            topicSelectionDisplayTopic(
                committedTopic = "Naruto",
                pendingSelection = null,
            ),
        )

        topicSelectionRevealFrames("A😀B", motionAllowed = true).forEach { frame ->
            val fieldValue = topicSelectionFieldValue(frame)
            assertEquals(frame, fieldValue.text)
            assertEquals(frame.length, fieldValue.selection.start)
            assertEquals(frame.length, fieldValue.selection.end)
        }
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
