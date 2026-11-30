package quiz.thaton3app.nazo.ui.launch

/** Why the current deck preparation path is running. */
enum class DeckLaunchCause {
    Initial,
    Retry,
    Fallback,
}

/** Durable identity of the source that ultimately supplied a playable deck. */
enum class DeckLaunchSource {
    Local,
    Cache,
    Generated,
}

/**
 * One explicit state model for every question-deck launch.
 *
 * Network jobs and navigation remain Android concerns owned by NazoApp; this
 * model makes their decisions observable and rejects stale/late events by
 * attempt id. In particular, cancellation is terminal for an attempt, so a
 * provider response that arrives afterwards cannot become Ready.
 */
sealed interface DeckLaunchState {
    val attemptId: Int

    data object Idle : DeckLaunchState {
        override val attemptId: Int = 0
    }

    data class Resolving(
        override val attemptId: Int,
    ) : DeckLaunchState

    data class PreparingLocal(
        override val attemptId: Int,
        val cause: DeckLaunchCause,
    ) : DeckLaunchState

    data class CheckingCache(
        override val attemptId: Int,
        val provider: String,
        val model: String,
        val cause: DeckLaunchCause,
    ) : DeckLaunchState

    data class Generating(
        override val attemptId: Int,
        val provider: String,
        val model: String,
    ) : DeckLaunchState

    data class Retrying(
        override val attemptId: Int,
        val provider: String,
        val model: String,
    ) : DeckLaunchState

    data class FallingBack(
        override val attemptId: Int,
        val provider: String,
        val failedModel: String,
        val alternateModel: String,
    ) : DeckLaunchState

    data class Ready(
        override val attemptId: Int,
        val source: DeckLaunchSource,
        val cause: DeckLaunchCause,
    ) : DeckLaunchState

    data class Failed(
        override val attemptId: Int,
        val message: String,
        val isModelError: Boolean,
        val canUseLocal: Boolean,
    ) : DeckLaunchState

    data class Cancelled(
        override val attemptId: Int,
    ) : DeckLaunchState
}

sealed interface DeckLaunchEvent {
    data object Reset : DeckLaunchEvent

    data class Start(val attemptId: Int) : DeckLaunchEvent

    data class PrepareLocal(
        val attemptId: Int,
        val cause: DeckLaunchCause,
    ) : DeckLaunchEvent

    data class CheckCache(
        val attemptId: Int,
        val provider: String,
        val model: String,
        val cause: DeckLaunchCause,
    ) : DeckLaunchEvent

    data class Generate(
        val attemptId: Int,
        val provider: String,
        val model: String,
    ) : DeckLaunchEvent

    data class Retry(
        val attemptId: Int,
        val provider: String,
        val model: String,
    ) : DeckLaunchEvent

    data class Fallback(
        val attemptId: Int,
        val provider: String,
        val failedModel: String,
        val alternateModel: String,
    ) : DeckLaunchEvent

    data class Succeed(
        val attemptId: Int,
        val source: DeckLaunchSource,
        val cause: DeckLaunchCause,
    ) : DeckLaunchEvent

    data class Fail(
        val attemptId: Int,
        val message: String,
        val isModelError: Boolean = false,
        val canUseLocal: Boolean = true,
    ) : DeckLaunchEvent

    data class Cancel(val attemptId: Int) : DeckLaunchEvent
}

object DeckLaunchCoordinator {
    fun transition(
        current: DeckLaunchState,
        event: DeckLaunchEvent,
    ): DeckLaunchState {
        if (event == DeckLaunchEvent.Reset) return DeckLaunchState.Idle

        if (event is DeckLaunchEvent.Start) {
            return if (event.attemptId > current.attemptId) {
                DeckLaunchState.Resolving(event.attemptId)
            } else {
                current
            }
        }

        if (event is DeckLaunchEvent.Retry) {
            return if (event.attemptId > current.attemptId) {
                DeckLaunchState.Retrying(
                    attemptId = event.attemptId,
                    provider = event.provider,
                    model = event.model,
                )
            } else {
                current
            }
        }

        val eventAttempt = event.attemptIdOrNull() ?: return current
        if (eventAttempt != current.attemptId) return current
        if (current is DeckLaunchState.Cancelled || current is DeckLaunchState.Ready) {
            return current
        }

        return when (event) {
            is DeckLaunchEvent.PrepareLocal -> DeckLaunchState.PreparingLocal(
                attemptId = event.attemptId,
                cause = event.cause,
            )
            is DeckLaunchEvent.CheckCache -> DeckLaunchState.CheckingCache(
                attemptId = event.attemptId,
                provider = event.provider,
                model = event.model,
                cause = event.cause,
            )
            is DeckLaunchEvent.Generate -> DeckLaunchState.Generating(
                attemptId = event.attemptId,
                provider = event.provider,
                model = event.model,
            )
            is DeckLaunchEvent.Fallback -> DeckLaunchState.FallingBack(
                attemptId = event.attemptId,
                provider = event.provider,
                failedModel = event.failedModel,
                alternateModel = event.alternateModel,
            )
            is DeckLaunchEvent.Succeed -> DeckLaunchState.Ready(
                attemptId = event.attemptId,
                source = event.source,
                cause = event.cause,
            )
            is DeckLaunchEvent.Fail -> DeckLaunchState.Failed(
                attemptId = event.attemptId,
                message = event.message,
                isModelError = event.isModelError,
                canUseLocal = event.canUseLocal,
            )
            is DeckLaunchEvent.Cancel -> DeckLaunchState.Cancelled(event.attemptId)
            DeckLaunchEvent.Reset,
            is DeckLaunchEvent.Start,
            is DeckLaunchEvent.Retry -> current
        }
    }
}

private fun DeckLaunchEvent.attemptIdOrNull(): Int? = when (this) {
    DeckLaunchEvent.Reset -> null
    is DeckLaunchEvent.Start -> attemptId
    is DeckLaunchEvent.PrepareLocal -> attemptId
    is DeckLaunchEvent.CheckCache -> attemptId
    is DeckLaunchEvent.Generate -> attemptId
    is DeckLaunchEvent.Retry -> attemptId
    is DeckLaunchEvent.Fallback -> attemptId
    is DeckLaunchEvent.Succeed -> attemptId
    is DeckLaunchEvent.Fail -> attemptId
    is DeckLaunchEvent.Cancel -> attemptId
}
