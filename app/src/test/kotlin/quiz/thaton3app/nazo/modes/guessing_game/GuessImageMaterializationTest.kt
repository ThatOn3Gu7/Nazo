package quiz.thaton3app.nazo.modes.guessing_game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessImageMaterializationTest {

    @Test
    fun materializationClampsToCoveredAndSettledEndpoints() {
        val before = guessImageMaterializationState(-2f)
        val start = guessImageMaterializationState(0f)
        val middle = guessImageMaterializationState(0.5f)
        val end = guessImageMaterializationState(1f)
        val after = guessImageMaterializationState(3f)

        assertEquals(start, before)
        assertEquals(end, after)
        assertEquals(0f, start.progress, 0.0001f)
        assertEquals(0.5f, middle.progress, 0.0001f)
        assertEquals(1f, end.progress, 0.0001f)
        assertEquals(0.28f, middle.sweepAlpha, 0.0001f)
        assertEquals(0f, start.sweepAlpha, 0.0001f)
        assertEquals(0f, end.sweepAlpha, 0.0001f)
    }

    @Test
    fun everyBandStartsCoveredAndEndsClear() {
        repeat(GuessImageMaterializationBandCount) { index ->
            assertEquals(1f, guessImageMaterializationBandAlpha(0f, index), 0.0001f)
            assertEquals(0f, guessImageMaterializationBandAlpha(1f, index), 0.0001f)
        }
    }

    @Test
    fun bandsClearMonotonicallyFromTopToBottom() {
        val samples = listOf(0f, 0.2f, 0.5f, 0.8f, 1f)
        repeat(GuessImageMaterializationBandCount) { index ->
            val alpha = samples.map { guessImageMaterializationBandAlpha(it, index) }
            assertTrue(alpha.zipWithNext().all { (current, next) -> next <= current })
        }

        val midpoint = List(GuessImageMaterializationBandCount) { index ->
            guessImageMaterializationBandAlpha(0.5f, index)
        }
        assertTrue(midpoint.zipWithNext().all { (upper, lower) -> upper <= lower })
    }

    @Test
    fun reducedMotionRemovesTheMaterializationClock() {
        assertEquals(
            GuessImageMaterializationDurationMs,
            guessImageMaterializationDurationMillis(motionAllowed = true),
        )
        assertEquals(0, guessImageMaterializationDurationMillis(motionAllowed = false))
    }
}
