package quiz.thaton3app.nazo.records

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

class SuddenDeathRecordsTest {

    @Test
    fun `first run persists even at zero and only longer clean streaks become records`() {
        val prefs = FakeSharedPreferences()
        val store = RecordsStore(prefs)

        assertEquals(-1, store.suddenDeathBest())
        assertFalse(store.submitSuddenDeath(0))
        assertEquals(0, store.suddenDeathBest())

        assertTrue(store.submitSuddenDeath(5))
        assertEquals(5, store.suddenDeathBest())
        assertFalse(store.submitSuddenDeath(3))
        assertEquals(5, RecordsStore(prefs).suddenDeathBest())
    }
}
