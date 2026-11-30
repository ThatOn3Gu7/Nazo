package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicMasteryCrownTest {

    @Test
    fun `crowns require sustained evidence across all visible signals`() {
        assertEquals(TopicCrownTier.None, topicCrownProgress(topic()).tier)
        assertEquals(
            TopicCrownTier.Bronze,
            topicCrownProgress(topic(answers = 10, accuracy = 70, recent = 65, confidence = 60)).tier,
        )
        assertEquals(
            TopicCrownTier.Silver,
            topicCrownProgress(topic(answers = 25, accuracy = 80, recent = 75, confidence = 75)).tier,
        )
        assertEquals(
            TopicCrownTier.Gold,
            topicCrownProgress(topic(answers = 50, accuracy = 90, recent = 85, confidence = 85)).tier,
        )
    }

    @Test
    fun `recent decay or confident misconception lowers the derived crown`() {
        val decayedRecent = topicCrownProgress(
            topic(answers = 50, accuracy = 92, recent = 74, confidence = 88),
        )
        assertEquals(TopicCrownTier.Bronze, decayedRecent.tier)
        assertTrue(decayedRecent.maintenanceText!!.contains("65%+"))

        val misconception = topicCrownProgress(
            topic(answers = 50, accuracy = 95, recent = 95, confidence = 95, misconceptions = 1),
        )
        assertEquals(TopicCrownTier.None, misconception.tier)
        assertNull(misconception.maintenanceText)
    }

    @Test
    fun `next requirement and maintenance rule are explicit`() {
        val bronze = topicCrownProgress(
            topic(answers = 12, accuracy = 75, recent = 70, confidence = 70),
        )

        assertEquals(TopicCrownTier.Silver, bronze.nextTier)
        assertTrue(bronze.requirementText.contains("25 answers"))
        assertTrue(bronze.requirementText.contains("80% overall"))
        assertTrue(bronze.maintenanceText!!.contains("no confident misconception"))
    }

    private fun topic(
        answers: Int = 5,
        accuracy: Int = 60,
        recent: Int = 60,
        confidence: Int = 50,
        misconceptions: Int = 0,
    ) = TopicMastery(
        topic = "Frieren",
        answered = answers,
        correct = answers * accuracy / 100,
        accuracyPercent = accuracy,
        recentAccuracyPercent = recent,
        confidencePercent = confidence,
        trendDeltaPercent = 0,
        status = TopicMasteryStatus.Building,
        misconceptions = misconceptions,
    )
}
