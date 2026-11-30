package quiz.thaton3app.nazo.records

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

class ConfidenceRecordsTest {

    @Test
    fun confidenceAccuracyHasADurableRecordNamespaceSeparateFromQuiz() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs)

        assertTrue(store.submitQuiz("Hard", correct = 4, total = 5))
        assertTrue(store.submitConfidence("Hard", correct = 3, total = 5))

        assertEquals(80, store.quizBestPercent("Hard"))
        assertEquals(60, store.confidenceBestPercent("Hard"))
        assertFalse(store.submitConfidence("Hard", correct = 2, total = 5))
        assertEquals(60, RecordsStore(prefs).confidenceBestPercent("Hard"))
        assertEquals(80, RecordsStore(prefs).quizBestPercent("Hard"))
    }
}
