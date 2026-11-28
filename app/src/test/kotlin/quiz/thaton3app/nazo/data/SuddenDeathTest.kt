package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuddenDeathTest {

    @Test
    fun `first wrong answer is fatal while correct answers continue the run`() {
        assertFalse(SuddenDeath.runEnds(correct = true))
        assertTrue(SuddenDeath.runEnds(correct = false))
        assertEquals(1, SuddenDeath.livesLeft(wrongs = 0))
        assertEquals(0, SuddenDeath.livesLeft(wrongs = 1))
        assertEquals(0, SuddenDeath.livesLeft(wrongs = 4))
    }

    @Test
    fun `hardcore bonus doubles normal correct answer xp without rewarding a miss`() {
        assertEquals(0, SuddenDeath.bonusXp(0))
        assertEquals(50, SuddenDeath.bonusXp(5))
        assertEquals(100, SuddenDeath.bonusXp(10))
        assertEquals(0, SuddenDeath.bonusXp(-3))
    }
}
