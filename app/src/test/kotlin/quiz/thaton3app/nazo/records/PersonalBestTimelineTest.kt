package quiz.thaton3app.nazo.records

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

class PersonalBestTimelineTest {

    @Test
    fun `accuracy timeline records only strict positive improvements newest first`() {
        val prefs = FakeSharedPreferences()
        var now = 1_000L
        val store = RecordsStore(prefs) { now++ }

        assertTrue(store.submitQuiz("Hard", correct = 3, total = 5))
        assertFalse(store.submitQuiz("Hard", correct = 2, total = 5))
        assertTrue(store.submitQuiz("Hard", correct = 4, total = 5))

        val timeline = RecordsStore(prefs).personalBestTimeline()
        assertEquals(listOf("80%", "60%"), timeline.map { it.valueLabel })
        assertTrue(timeline.all { it.kind == PersonalBestKind.Accuracy })
        assertEquals("Hard · 4 / 5 correct", timeline.first().detail)
    }

    @Test
    fun `speed records compare only the same fair setup`() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs) { 2_000L }

        assertFalse(store.submitSpeed("Quiz", "Medium", 5, 4, 20_000L))
        assertTrue(store.submitSpeed("Quiz", "Medium", 5, 5, 30_000L))
        assertFalse(store.submitSpeed("Quiz", "Medium", 5, 5, 31_000L))
        assertTrue(store.submitSpeed("Quiz", "Medium", 5, 5, 25_000L))
        assertTrue(store.submitSpeed("Quiz", "Medium", 10, 10, 55_000L))
        assertFalse(store.submitSpeed("Quiz", "Medium", 0, 0, 10_000L))

        assertEquals(
            listOf("5.5s avg", "5.0s avg", "6.0s avg"),
            store.personalBestTimeline().map { it.valueLabel },
        )
    }

    @Test
    fun `survival blitz and meaningful streak thresholds join one timeline`() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs) { 3_000L }

        assertTrue(store.submitSurvival(8))
        assertTrue(store.submitBlitz(12))
        assertEquals(2, store.recordStreakMilestones(previousBest = 6, currentBest = 14))
        assertEquals(0, store.recordStreakMilestones(previousBest = 14, currentBest = 14))

        val timeline = store.personalBestTimeline()
        assertEquals(
            listOf(PersonalBestKind.Streak, PersonalBestKind.Streak, PersonalBestKind.Blitz, PersonalBestKind.Survival),
            timeline.map { it.kind },
        )
        assertEquals(listOf("14 days", "7 days"), timeline.take(2).map { it.valueLabel })
    }

    @Test
    fun `replayed completion event cannot duplicate streak milestone timeline rows`() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs) { 4_000L }

        assertEquals(
            2,
            store.recordStreakMilestones(6, 14, eventId = "completion:streak-session"),
        )
        assertEquals(
            0,
            RecordsStore(prefs).recordStreakMilestones(
                6,
                14,
                eventId = "completion:streak-session",
            ),
        )
        assertEquals(2, RecordsStore(prefs).personalBestTimeline().size)
    }

    @Test
    fun `timeline codec rejects corrupt rows and remains bounded`() {
        val events = List(55) { index ->
            PersonalBestEvent(
                kind = PersonalBestKind.Speed,
                title = "Record $index",
                detail = "Setup",
                valueLabel = "$index seconds",
                achievedAtEpochMillis = index.toLong(),
            )
        }
        val encoded = PersonalBestTimelineJson.encode(events)
        val decoded = PersonalBestTimelineJson.decode(encoded)

        assertEquals(40, decoded.size)
        assertEquals("Record 0", decoded.first().title)
        assertTrue(PersonalBestTimelineJson.decode("not json").isEmpty())
        assertTrue(PersonalBestTimelineJson.decode("[null,{},42]").isEmpty())
    }
}
