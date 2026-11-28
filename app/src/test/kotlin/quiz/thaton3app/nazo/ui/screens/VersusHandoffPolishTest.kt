package quiz.thaton3app.nazo.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersusHandoffPolishTest {

    @Test
    fun handoffMovesEmphasisAndDirectionFromPlayerOneToPlayerTwo() {
        val start = versusHandoffVisualState(0f)
        val middle = versusHandoffVisualState(0.5f)
        val end = versusHandoffVisualState(1f)

        assertEquals(1f, start.playerOneEmphasis, 0.0001f)
        assertEquals(0.28f, start.playerTwoEmphasis, 0.0001f)
        assertEquals(-1f, start.arrowOffsetFraction, 0.0001f)
        assertEquals(0f, middle.arrowOffsetFraction, 0.0001f)
        assertEquals(1f, end.arrowOffsetFraction, 0.0001f)
        assertEquals(0.28f, end.playerOneEmphasis, 0.0001f)
        assertEquals(1f, end.playerTwoEmphasis, 0.0001f)
        assertEquals(0.5f, middle.wipeBoundaryFraction, 0.0001f)
        assertTrue(middle.wipeBoundaryFraction < start.wipeBoundaryFraction)
        assertTrue(end.wipeBoundaryFraction < middle.wipeBoundaryFraction)
    }

    @Test
    fun handoffClampsProgressAndRemovesItsClockForReducedMotion() {
        assertEquals(versusHandoffVisualState(0f), versusHandoffVisualState(-4f))
        assertEquals(versusHandoffVisualState(1f), versusHandoffVisualState(4f))
        assertEquals(
            VersusHandoffWipeDurationMs,
            versusHandoffWipeDurationMillis(motionAllowed = true),
        )
        assertEquals(0, versusHandoffWipeDurationMillis(motionAllowed = false))
    }
}
