package quiz.thaton3app.nazo.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameplayFrameTest {
    @Test
    fun portraitKeepsReadingNarrowerThanGameplayChrome() {
        assertEquals(960.dp, gameplayFrameMaxWidth(landscape = false))
        assertEquals(720.dp, gameplayReadingMaxWidth(landscape = false))
        assertEquals(760.dp, gameplayReadingSurfaceMaxWidth(landscape = false))
        assertTrue(
            gameplayReadingSurfaceMaxWidth(landscape = false) <
                gameplayFrameMaxWidth(landscape = false),
        )
    }

    @Test
    fun landscapeUsesWideChromeButBoundsEachTwoPaneReadingLane() {
        assertEquals(1_200.dp, gameplayFrameMaxWidth(landscape = true))
        assertEquals(1_080.dp, gameplayReadingMaxWidth(landscape = true))
        assertEquals(1_120.dp, gameplayReadingSurfaceMaxWidth(landscape = true))
        assertTrue(
            gameplayReadingSurfaceMaxWidth(landscape = true) <
                gameplayFrameMaxWidth(landscape = true),
        )
    }
}
