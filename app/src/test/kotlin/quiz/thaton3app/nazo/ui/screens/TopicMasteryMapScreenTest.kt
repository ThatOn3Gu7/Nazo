package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.TopicMastery
import quiz.thaton3app.nazo.data.TopicMasteryStatus
import quiz.thaton3app.nazo.data.topicMasteryMap

class TopicMasteryMapScreenTest {

    @Test
    fun filterTransitionStaggerIsShortBoundedAndRemovedWithReducedMotion() {
        assertEquals(0, masteryMapItemStaggerDelayMillis(index = 0, reduceMotion = false))
        assertEquals(84, masteryMapItemStaggerDelayMillis(index = 3, reduceMotion = false))
        assertEquals(140, masteryMapItemStaggerDelayMillis(index = 50, reduceMotion = false))
        assertEquals(0, masteryMapItemStaggerDelayMillis(index = 3, reduceMotion = true))
    }

    @Test
    fun filtersCombineStatusAndCaseInsensitiveTopicSearch() {
        val map = topicMasteryMap(
            listOf(
                mastery("Naruto", TopicMasteryStatus.NeedsPractice),
                mastery("Naruto Shippuden", TopicMasteryStatus.Improving),
                mastery("Bleach", TopicMasteryStatus.NeedsPractice),
            ),
        )

        assertEquals(
            listOf("Naruto"),
            visibleMasteryTopics(
                map = map,
                status = TopicMasteryStatus.NeedsPractice,
                query = "NARU",
            ).map(TopicMastery::topic),
        )
        assertEquals(
            setOf("Naruto", "Naruto Shippuden"),
            visibleMasteryTopics(map, status = null, query = "naruto")
                .map(TopicMastery::topic)
                .toSet(),
        )
        assertTrue(
            visibleMasteryTopics(
                map,
                status = TopicMasteryStatus.Strong,
                query = "",
            ).isEmpty(),
        )
    }

    private fun mastery(topic: String, status: TopicMasteryStatus) = TopicMastery(
        topic = topic,
        answered = 5,
        correct = 3,
        accuracyPercent = 60,
        recentAccuracyPercent = 60,
        confidencePercent = 55,
        trendDeltaPercent = 0,
        status = status,
    )
}
