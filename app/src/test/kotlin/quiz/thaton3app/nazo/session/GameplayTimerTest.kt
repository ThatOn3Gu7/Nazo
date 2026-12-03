package quiz.thaton3app.nazo.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameplayTimerTest {
    @Test
    fun `running countdown uses one monotonic deadline`() {
        val timer = GameplayTimerState.running(durationMs = 30_000L, nowElapsedMs = 1_000L)

        assertTrue(timer.isRunning)
        assertEquals(30_000L, timer.remainingAt(1_000L))
        assertEquals(17_500L, timer.remainingAt(13_500L))
        assertEquals(0L, timer.remainingAt(40_000L))
        assertEquals(
            SavedGameplayTimer(GameplayTimerPhase.EXPIRED, 0L),
            timer.snapshot(40_000L),
        )
    }

    @Test
    fun `pause and resume preserve exact remaining time without double extension`() {
        val running = GameplayTimerState.running(durationMs = 20_000L, nowElapsedMs = 5_000L)
        val paused = running.pause(nowElapsedMs = 11_250L)

        assertEquals(GameplayTimerPhase.PAUSED, paused.phase)
        assertEquals(13_750L, paused.remainingAt(90_000L))

        val resumed = paused.resume(nowElapsedMs = 100_000L)
        assertEquals(GameplayTimerPhase.RUNNING, resumed.phase)
        assertEquals(13_750L, resumed.remainingAt(100_000L))
        assertEquals(10_000L, resumed.remainingAt(103_750L))
    }

    @Test
    fun `answer freeze never resumes and keeps scoring value`() {
        val frozen = GameplayTimerState.running(10_000L, 1_000L)
            .freeze(nowElapsedMs = 4_250L)

        assertEquals(GameplayTimerPhase.FROZEN, frozen.phase)
        assertEquals(6_750L, frozen.remainingAt(999_999L))
        assertEquals(frozen, frozen.resume(nowElapsedMs = 1_000_000L))
        assertFalse(frozen.isRunning)
    }

    @Test
    fun `process restore charges downtime only to a running timer`() {
        val savedAt = 2_000_000L
        val nowEpoch = savedAt + 4_000L
        val nowElapsed = 50_000L

        val running = GameplayTimerState.restore(
            saved = SavedGameplayTimer(GameplayTimerPhase.RUNNING, 12_000L),
            savedAtEpochMs = savedAt,
            nowEpochMs = nowEpoch,
            nowElapsedMs = nowElapsed,
        )
        val paused = GameplayTimerState.restore(
            saved = SavedGameplayTimer(GameplayTimerPhase.PAUSED, 12_000L),
            savedAtEpochMs = savedAt,
            nowEpochMs = nowEpoch,
            nowElapsedMs = nowElapsed,
        )
        val frozen = GameplayTimerState.restore(
            saved = SavedGameplayTimer(GameplayTimerPhase.FROZEN, 12_000L),
            savedAtEpochMs = savedAt,
            nowEpochMs = nowEpoch,
            nowElapsedMs = nowElapsed,
        )

        assertEquals(8_000L, running.remainingAt(nowElapsed))
        assertEquals(12_000L, paused.remainingAt(nowElapsed + 50_000L))
        assertEquals(12_000L, frozen.remainingAt(nowElapsed + 50_000L))
    }

    @Test
    fun `running timer restored after its deadline is expired exactly once`() {
        val restored = GameplayTimerState.restore(
            saved = SavedGameplayTimer(GameplayTimerPhase.RUNNING, 3_000L),
            savedAtEpochMs = 10_000L,
            nowEpochMs = 14_000L,
            nowElapsedMs = 100L,
        )

        assertEquals(GameplayTimerPhase.EXPIRED, restored.phase)
        assertEquals(0L, restored.remainingAt(100L))
        assertEquals(restored, restored.pause(100L))
        assertEquals(restored, restored.resume(100L))
    }

    @Test
    fun `expiration delivery is gated by the persisted gameplay outcome`() {
        val due = GameplayTimerState.running(1_000L, 5_000L)
            .expirationAt(nowElapsedMs = 6_000L, alreadyDelivered = false)

        assertEquals(GameplayTimerPhase.EXPIRED, due.timer.phase)
        assertTrue(due.shouldDeliver)
        assertFalse(
            due.timer.expirationAt(
                nowElapsedMs = 99_000L,
                alreadyDelivered = true,
            ).shouldDeliver
        )
        assertFalse(
            GameplayTimerState.frozen(0L).expirationAt(
                nowElapsedMs = 99_000L,
                alreadyDelivered = false,
            ).shouldDeliver
        )
    }

    @Test
    fun `persisted phase value invariants distinguish frozen zero from expiration`() {
        assertEquals(
            0L,
            SavedGameplayTimer(GameplayTimerPhase.FROZEN, 0L).remainingMs,
        )
        listOf(GameplayTimerPhase.RUNNING, GameplayTimerPhase.PAUSED).forEach { phase ->
            try {
                SavedGameplayTimer(phase, 0L)
                throw AssertionError("$phase with zero time should be invalid")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
        }
    }

    @Test
    fun `wall clock rollback cannot award extra running time`() {
        val restored = GameplayTimerState.restore(
            saved = SavedGameplayTimer(GameplayTimerPhase.RUNNING, 5_000L),
            savedAtEpochMs = 20_000L,
            nowEpochMs = 10_000L,
            nowElapsedMs = 500L,
        )

        assertEquals(5_000L, restored.remainingAt(500L))
    }

    @Test
    fun `hidden launch cover extends only a live deadline`() {
        val running = GameplayTimerState.running(10_000L, 1_000L)
        val extended = running.extendBy(2_500L)
        val paused = running.pause(2_000L)

        assertEquals(12_500L, extended.remainingAt(1_000L))
        assertEquals(paused, paused.extendBy(2_500L))
    }
}
