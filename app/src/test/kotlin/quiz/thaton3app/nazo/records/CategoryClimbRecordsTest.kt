package quiz.thaton3app.nazo.records

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

class CategoryClimbRecordsTest {
    @Test
    fun climbAccuracyUsesItsOwnDurableRecordNamespace() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs)

        assertEquals(-1, store.categoryClimbBestPercent())
        assertTrue(store.submitCategoryClimb(correct = 7, total = 10))
        assertEquals(70, store.categoryClimbBestPercent())
        assertFalse(store.submitCategoryClimb(correct = 3, total = 5))
        assertEquals(70, RecordsStore(prefs).categoryClimbBestPercent())
        assertEquals(-1, store.quizBestPercent("Category Climb"))
    }
}
