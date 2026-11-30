package quiz.thaton3app.nazo.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class GameplayHeaderTest {
    @Test
    fun metricsKeepPlayerScoreAndTimerInOneStableOrder() {
        val metrics = gameplayHeaderMetrics(
            GameplayHeaderState(
                modeLabel = "Versus",
                progressLabel = "Question 3 of 10",
                contextLabel = "Naruto",
                playerLabel = "P2",
                scoreLabel = "2 correct",
                timerSeconds = 9,
            ),
        )

        assertEquals(
            listOf(
                GameplayHeaderMetric(GameplayHeaderMetricKind.Player, "P2"),
                GameplayHeaderMetric(GameplayHeaderMetricKind.Score, "2 correct"),
                GameplayHeaderMetric(GameplayHeaderMetricKind.Timer, "9s"),
            ),
            metrics,
        )
    }

    @Test
    fun timerFormattingHandlesMinuteBoundaryAndNeverShowsNegativeTime() {
        assertEquals("1:00", gameplayHeaderTimerLabel(60))
        assertEquals("1:01", gameplayHeaderTimerLabel(61))
        assertEquals("5s", gameplayHeaderTimerLabel(5))
        assertEquals("0s", gameplayHeaderTimerLabel(-1))
    }

    @Test
    fun absentOptionalMetricsDoNotLeaveEmptyHeaderChips() {
        assertEquals(
            emptyList<GameplayHeaderMetric>(),
            gameplayHeaderMetrics(
                GameplayHeaderState(
                    modeLabel = "Quiz",
                    progressLabel = "Question 1 of 5",
                    contextLabel = "Mixed anime",
                ),
            ),
        )
    }
}
