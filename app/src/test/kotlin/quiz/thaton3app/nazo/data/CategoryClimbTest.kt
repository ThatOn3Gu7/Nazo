package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryClimbTest {
    @Test
    fun finiteRunAlwaysMovesFromBroadKnowledgeToSpecialist() {
        val tiers = (0 until 10).map { CategoryClimb.tierForQuestion(it, 10) }

        assertEquals(CategoryClimb.Tier.BROAD_KNOWLEDGE, tiers.first())
        assertEquals(CategoryClimb.Tier.SPECIALIST, tiers.last())
        assertEquals(tiers.sortedBy { it.ordinal }, tiers)
        assertEquals(CategoryClimb.Tier.entries.toSet(), tiers.toSet())
    }

    @Test
    fun progressCountsQuestionsInsideTheCurrentTier() {
        val progress = CategoryClimb.progressForQuestion(questionIndex = 4, questionCount = 10)

        assertEquals(CategoryClimb.Tier.CORE_THEME, progress.tier)
        assertEquals(2, progress.tierNumber)
        assertEquals(2, progress.questionInTier)
        assertEquals(2, progress.questionsInTier)
    }

    @Test
    fun deckArrangementPrefersTheDifficultyAssignedToEachTier() {
        val candidates = listOf(
            question(1, "Hard"),
            question(2, "Otaku Master"),
            question(3, "Medium"),
            question(4, "Easy"),
            question(5, "Otaku Master"),
            question(6, "Hard"),
            question(7, "Easy"),
            question(8, "Medium"),
        )

        val arranged = CategoryClimb.arrangeDeck(candidates, count = 8)

        assertEquals(8, arranged.size)
        arranged.forEachIndexed { index, question ->
            assertEquals(
                CategoryClimb.tierForQuestion(index, arranged.size).difficulty.label,
                question.difficulty,
            )
        }
        assertEquals(arranged.size, arranged.map(Question::identity).distinct().size)
    }

    @Test
    fun blankTopicCanResolveToOneCoherentThemeWithTheBroadestTierCoverage() {
        val mixed = listOf(
            question(1, "Easy", anime = "Naruto"),
            question(2, "Medium", anime = "Naruto"),
            question(3, "Hard", anime = "Naruto"),
            question(4, "Easy", anime = "One Piece"),
            question(5, "Medium", anime = "One Piece"),
        )

        val focused = CategoryClimb.singleThemeCandidates(mixed)

        assertEquals(3, focused.size)
        assertTrue(focused.all { it.anime == "Naruto" })
    }

    @Test
    fun sparseThemeBorrowsNearestAvailableTierWithoutDuplicating() {
        val arranged = CategoryClimb.arrangeDeck(
            candidates = listOf(question(1, "Medium"), question(2, "Medium")),
            count = 5,
        )

        assertEquals(2, arranged.size)
        assertTrue(arranged.all { it.difficulty == "Medium" })
        assertEquals(2, arranged.map(Question::identity).distinct().size)
    }

    private fun question(id: Int, difficulty: String, anime: String = "Theme") = Question(
        id = id,
        anime = anime,
        theme = "LORE",
        difficulty = difficulty,
        text = "Question $id?",
        options = listOf("A$id", "B$id", "C$id", "D$id"),
        correctAnswer = "A$id",
        explanation = "Because.",
    )
}
