package quiz.thaton3app.nazo.session

/**
 * Authoritative lifecycle for every player-facing countdown.
 *
 * A running timer is represented by a monotonic deadline while the process is
 * alive. Paused and frozen timers hold an exact remaining duration instead, so
 * neither a quit confirmation nor process restoration can accidentally consume
 * time. Only a running snapshot is reduced by wall-clock downtime on restore.
 */
enum class GameplayTimerPhase {
    NOT_STARTED,
    RUNNING,
    PAUSED,
    FROZEN,
    EXPIRED,
}

/** Process-safe timer payload persisted beside an active game checkpoint. */
data class SavedGameplayTimer(
    val phase: GameplayTimerPhase,
    val remainingMs: Long,
) {
    init {
        require(remainingMs >= 0L) { "Timer remaining duration cannot be negative" }
        when (phase) {
            GameplayTimerPhase.NOT_STARTED,
            GameplayTimerPhase.EXPIRED,
            -> require(remainingMs == 0L) { "$phase timers cannot retain time" }
            GameplayTimerPhase.RUNNING,
            GameplayTimerPhase.PAUSED,
            -> require(remainingMs > 0L) { "$phase timers must retain positive time" }
            GameplayTimerPhase.FROZEN -> Unit // Zero is a valid answered-at-the-buzzer value.
        }
    }
}

/** Result of projecting expiration; owners persist their completion flag. */
data class GameplayTimerExpiration(
    val timer: GameplayTimerState,
    val shouldDeliver: Boolean,
)

/**
 * Immutable countdown state. [deadlineElapsedMs] is meaningful only while
 * [phase] is [GameplayTimerPhase.RUNNING]; [heldRemainingMs] is meaningful for
 * paused/frozen states. Keeping those representations disjoint prevents a
 * pause from being applied twice when a composable resumes.
 */
data class GameplayTimerState private constructor(
    val phase: GameplayTimerPhase,
    private val deadlineElapsedMs: Long = 0L,
    private val heldRemainingMs: Long = 0L,
) {
    init {
        require(deadlineElapsedMs >= 0L)
        require(heldRemainingMs >= 0L)
        when (phase) {
            GameplayTimerPhase.RUNNING -> require(deadlineElapsedMs > 0L && heldRemainingMs == 0L)
            GameplayTimerPhase.PAUSED -> require(deadlineElapsedMs == 0L && heldRemainingMs > 0L)
            GameplayTimerPhase.FROZEN -> require(deadlineElapsedMs == 0L)
            GameplayTimerPhase.NOT_STARTED,
            GameplayTimerPhase.EXPIRED,
            -> require(deadlineElapsedMs == 0L && heldRemainingMs == 0L)
        }
    }

    val isRunning: Boolean get() = phase == GameplayTimerPhase.RUNNING
    val hasStarted: Boolean get() = phase != GameplayTimerPhase.NOT_STARTED

    fun remainingAt(nowElapsedMs: Long): Long = when (phase) {
        GameplayTimerPhase.RUNNING -> (deadlineElapsedMs - nowElapsedMs).coerceAtLeast(0L)
        GameplayTimerPhase.PAUSED,
        GameplayTimerPhase.FROZEN,
        -> heldRemainingMs
        GameplayTimerPhase.NOT_STARTED,
        GameplayTimerPhase.EXPIRED,
        -> 0L
    }

    /**
     * Project a due running timer into [GameplayTimerPhase.EXPIRED] and decide
     * whether its owner still needs the timeout event. [alreadyDelivered] must
     * be the persisted gameplay outcome (pending timeout, round result, or run
     * completion), which keeps recomposition and process restoration idempotent.
     */
    fun expirationAt(
        nowElapsedMs: Long,
        alreadyDelivered: Boolean,
    ): GameplayTimerExpiration {
        val due = phase == GameplayTimerPhase.EXPIRED ||
            (phase == GameplayTimerPhase.RUNNING && remainingAt(nowElapsedMs) == 0L)
        return GameplayTimerExpiration(
            timer = if (due) expired() else this,
            shouldDeliver = due && !alreadyDelivered,
        )
    }

    fun pause(nowElapsedMs: Long): GameplayTimerState {
        if (phase != GameplayTimerPhase.RUNNING) return this
        val remaining = remainingAt(nowElapsedMs)
        return if (remaining > 0L) paused(remaining) else expired()
    }

    fun resume(nowElapsedMs: Long): GameplayTimerState = when (phase) {
        GameplayTimerPhase.PAUSED -> running(heldRemainingMs, nowElapsedMs)
        else -> this
    }

    /** Stop consuming time while preserving the value used for scoring/reveal. */
    fun freeze(nowElapsedMs: Long): GameplayTimerState = when (phase) {
        GameplayTimerPhase.RUNNING -> frozen(remainingAt(nowElapsedMs))
        GameplayTimerPhase.PAUSED -> frozen(heldRemainingMs)
        else -> this
    }

    /** Give hidden UI time back only to an actively running deadline. */
    fun extendBy(hiddenMillis: Long): GameplayTimerState {
        if (phase != GameplayTimerPhase.RUNNING || hiddenMillis <= 0L) return this
        return copy(deadlineElapsedMs = deadlineElapsedMs + hiddenMillis)
    }

    fun expire(): GameplayTimerState = expired()

    fun snapshot(nowElapsedMs: Long): SavedGameplayTimer {
        val remaining = remainingAt(nowElapsedMs)
        val savedPhase = if (phase == GameplayTimerPhase.RUNNING && remaining == 0L) {
            GameplayTimerPhase.EXPIRED
        } else {
            phase
        }
        return SavedGameplayTimer(
            phase = savedPhase,
            remainingMs = if (
                savedPhase == GameplayTimerPhase.NOT_STARTED ||
                savedPhase == GameplayTimerPhase.EXPIRED
            ) {
                0L
            } else {
                remaining
            },
        )
    }

    companion object {
        fun notStarted(): GameplayTimerState = GameplayTimerState(GameplayTimerPhase.NOT_STARTED)

        fun running(durationMs: Long, nowElapsedMs: Long): GameplayTimerState {
            require(durationMs > 0L) { "Running timer duration must be positive" }
            require(nowElapsedMs >= 0L)
            return GameplayTimerState(
                phase = GameplayTimerPhase.RUNNING,
                deadlineElapsedMs = nowElapsedMs + durationMs,
            )
        }

        fun paused(remainingMs: Long): GameplayTimerState {
            require(remainingMs > 0L) { "Paused timer must retain positive time" }
            return GameplayTimerState(
                phase = GameplayTimerPhase.PAUSED,
                heldRemainingMs = remainingMs,
            )
        }

        fun frozen(remainingMs: Long): GameplayTimerState {
            require(remainingMs >= 0L)
            return GameplayTimerState(
                phase = GameplayTimerPhase.FROZEN,
                heldRemainingMs = remainingMs,
            )
        }

        fun expired(): GameplayTimerState = GameplayTimerState(GameplayTimerPhase.EXPIRED)

        /**
         * Rebase a persisted timer onto the new process's monotonic clock.
         * Device wall time is consulted only for a timer that was actively
         * running when saved. User-paused and answer-frozen clocks retain their
         * exact value regardless of process downtime or wall-clock rollback.
         */
        fun restore(
            saved: SavedGameplayTimer,
            savedAtEpochMs: Long,
            nowEpochMs: Long,
            nowElapsedMs: Long,
        ): GameplayTimerState {
            require(savedAtEpochMs >= 0L && nowEpochMs >= 0L && nowElapsedMs >= 0L)
            return when (saved.phase) {
                GameplayTimerPhase.NOT_STARTED -> notStarted()
                GameplayTimerPhase.EXPIRED -> expired()
                GameplayTimerPhase.PAUSED ->
                    if (saved.remainingMs > 0L) paused(saved.remainingMs) else expired()
                GameplayTimerPhase.FROZEN -> frozen(saved.remainingMs)
                GameplayTimerPhase.RUNNING -> {
                    val downtime = (nowEpochMs - savedAtEpochMs).coerceAtLeast(0L)
                    val remaining = (saved.remainingMs - downtime).coerceAtLeast(0L)
                    if (remaining > 0L) running(remaining, nowElapsedMs) else expired()
                }
            }
        }
    }
}
