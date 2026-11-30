package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicMasteryTest {

    @Test
    fun topicKeysStayCanonicalAcrossProviderCasingAndWhitespaceChanges() {
        val stats = QuizStats().record(
            difficulty = "Medium",
            questions = listOf(
                question("Naruto", "First"),
                question(" naruto ", "Second"),
                question("NARUTO", "Third"),
            ),
            userAnswers = listOf("Correct", "Wrong", "Correct"),
        )

        assertEquals(mapOf("Naruto" to 3), stats.animeAnswered)
        assertEquals(mapOf("Naruto" to 2), stats.animeCorrect)
        assertEquals("101", stats.animeRecentOutcomes["Naruto"])
        assertEquals(listOf("NARUTO"), stats.recentTopics)
        assertEquals("Naruto", stats.topicMastery().single().topic)
    }

    @Test
    fun masteryMapPrioritizesUsefulNextStepsAndKeepsMixedPlaySecondary() {
        fun row(
            topic: String,
            status: TopicMasteryStatus,
            confidence: Int,
            answered: Int = 5,
            misconceptions: Int = 0,
        ) = TopicMastery(
            topic = topic,
            answered = answered,
            correct = 3,
            accuracyPercent = 60,
            recentAccuracyPercent = 60,
            confidencePercent = confidence,
            trendDeltaPercent = 0,
            status = status,
            misconceptions = misconceptions,
        )

        val map = topicMasteryMap(
            listOf(
                row("Strong", TopicMasteryStatus.Strong, 90, answered = 10),
                row("Mixed topics", TopicMasteryStatus.NeedsPractice, 10),
                row("Practice", TopicMasteryStatus.NeedsPractice, 42, misconceptions = 1),
                row("Improving", TopicMasteryStatus.Improving, 61),
                row("Building", TopicMasteryStatus.Building, 55),
            ),
        )

        assertEquals("Practice", map.recommendedTopic?.topic)
        assertEquals("Practice", map.topics.first().topic)
        assertTrue(map.topics.indexOfFirst { it.topic == "Mixed topics" } >= 0)
        assertEquals(1, map.strongCount)
        assertEquals(1, map.improvingCount)
        assertEquals(2, map.needsPracticeCount)
        assertEquals(1, map.buildingCount)
        assertTrue(map.averageConfidencePercent in 0..100)
    }

    @Test
    fun completedQuizKeepsOnlyTheLatestEightOrderedOutcomesPerTopic() {
        val outcomes = listOf(false, false, true, true, true, false, true, true, true, true)
        val questions = outcomes.indices.map { index -> question("Naruto", "Question $index") }
        val answers = outcomes.map { correct -> if (correct) "Correct" else "Wrong" }

        val stats = QuizStats().record("Medium", questions, answers)

        assertEquals(10, stats.animeAnswered["Naruto"])
        assertEquals(7, stats.animeCorrect["Naruto"])
        assertEquals("11101111", stats.animeRecentOutcomes["Naruto"])
    }

    @Test
    fun masteryDistinguishesStrongImprovingWeakAndBuildingTopics() {
        val stats = QuizStats(
            totalQuestionsAnswered = 26,
            totalCorrect = 19,
            animeAnswered = mapOf(
                "Strong" to 8,
                "Improving" to 8,
                "Needs work" to 8,
                "Building" to 2,
            ),
            animeCorrect = mapOf(
                "Strong" to 7,
                "Improving" to 4,
                "Needs work" to 6,
                "Building" to 2,
            ),
            animeRecentOutcomes = mapOf(
                "Strong" to "11111110",
                "Improving" to "00001111",
                "Needs work" to "11111100",
                "Building" to "11",
            ),
        )

        val mastery = stats.topicMastery().associateBy(TopicMastery::topic)

        assertEquals(TopicMasteryStatus.Strong, mastery.getValue("Strong").status)
        assertEquals(TopicMasteryStatus.Improving, mastery.getValue("Improving").status)
        assertEquals(TopicMasteryStatus.NeedsPractice, mastery.getValue("Needs work").status)
        assertEquals(75, mastery.getValue("Needs work").accuracyPercent)
        assertEquals(50, mastery.getValue("Needs work").recentAccuracyPercent)
        assertEquals(TopicMasteryStatus.Building, mastery.getValue("Building").status)
        assertEquals(100, mastery.getValue("Improving").trendDeltaPercent)
        assertEquals(100, mastery.getValue("Improving").recentAccuracyPercent)

        val highlights = topicMasteryHighlights(mastery.values.toList(), limit = 4)
        assertEquals(4, highlights.map(TopicMastery::status).distinct().size)
    }

    @Test
    fun legacyAggregateStatsStillProduceAUsefulConfidenceSignal() {
        val mastery = QuizStats(
            totalQuestionsAnswered = 6,
            totalCorrect = 5,
            animeAnswered = mapOf("One Piece" to 6),
            animeCorrect = mapOf("One Piece" to 5),
        ).topicMastery().single()

        assertEquals(83, mastery.accuracyPercent)
        assertEquals(83, mastery.recentAccuracyPercent)
        assertTrue(mastery.confidencePercent >= 65)
        assertEquals(TopicMasteryStatus.Strong, mastery.status)
    }

    @Test
    fun confidenceEvidenceSeparatesLuckyAccuracyFromGenuineMastery() {
        val base = QuizStats(
            totalQuestionsAnswered = 16,
            totalCorrect = 16,
            animeAnswered = mapOf("Known" to 8, "Lucky" to 8),
            animeCorrect = mapOf("Known" to 8, "Lucky" to 8),
            animeRecentOutcomes = mapOf("Known" to "11111111", "Lucky" to "11111111"),
            animeConfidenceEvidence = mapOf("Known" to "KKKKKKKK", "Lucky" to "LLLLLLLL"),
        )

        val mastery = base.topicMastery().associateBy(TopicMastery::topic)
        val known = mastery.getValue("Known")
        val lucky = mastery.getValue("Lucky")

        assertEquals(TopicMasteryStatus.Strong, known.status)
        assertEquals(TopicMasteryStatus.Building, lucky.status)
        assertEquals(8, lucky.uncertainCorrect)
        assertTrue(known.confidencePercent > lucky.confidencePercent)
    }

    @Test
    fun confidentlyHeldMissForcesPracticeAndAcknowledgedGapRemainsVisible() {
        val stats = QuizStats(
            totalQuestionsAnswered = 12,
            totalCorrect = 10,
            animeAnswered = mapOf("Misconception" to 6, "Gap" to 6),
            animeCorrect = mapOf("Misconception" to 5, "Gap" to 5),
            animeRecentOutcomes = mapOf("Misconception" to "111110", "Gap" to "111110"),
            animeConfidenceEvidence = mapOf("Misconception" to "KKKKKM", "Gap" to "KKKKKG"),
        )

        val mastery = stats.topicMastery().associateBy(TopicMastery::topic)

        assertEquals(TopicMasteryStatus.NeedsPractice, mastery.getValue("Misconception").status)
        assertEquals(1, mastery.getValue("Misconception").misconceptions)
        assertEquals(1, mastery.getValue("Gap").acknowledgedGaps)
    }

    @Test
    fun guessingRoundsFeedTheSameRecentMasteryWindowInPlayedOrder() {
        val stats = QuizStats().recordGuessing(
            difficulty = "Hard",
            topic = "Bleach",
            answered = 4,
            correct = 2,
            outcomes = listOf(false, true, false, true),
        )

        assertEquals("0101", stats.animeRecentOutcomes["Bleach"])
    }

    private fun question(anime: String, text: String) = Question(
        anime = anime,
        text = text,
        options = listOf("Correct", "Wrong"),
        correctAnswer = "Correct",
        explanation = "Explanation",
    )
}
