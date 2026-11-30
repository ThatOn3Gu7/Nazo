package quiz.thaton3app.nazo.ui.launch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckLaunchCoordinatorTest {
    @Test
    fun localLaunchHasAnExplicitPreparingAndReadySource() {
        var state: DeckLaunchState = DeckLaunchState.Idle
        state = DeckLaunchCoordinator.transition(state, DeckLaunchEvent.Start(1))
        assertEquals(DeckLaunchState.Resolving(1), state)

        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.PrepareLocal(1, DeckLaunchCause.Initial),
        )
        assertEquals(
            DeckLaunchState.PreparingLocal(1, DeckLaunchCause.Initial),
            state,
        )

        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Succeed(
                attemptId = 1,
                source = DeckLaunchSource.Local,
                cause = DeckLaunchCause.Initial,
            ),
        )
        assertEquals(
            DeckLaunchState.Ready(
                attemptId = 1,
                source = DeckLaunchSource.Local,
                cause = DeckLaunchCause.Initial,
            ),
            state,
        )
    }

    @Test
    fun cacheAndGeneratedDecksRemainDistinctOutcomes() {
        var cached: DeckLaunchState = DeckLaunchState.Idle
        cached = DeckLaunchCoordinator.transition(cached, DeckLaunchEvent.Start(1))
        cached = DeckLaunchCoordinator.transition(
            cached,
            DeckLaunchEvent.CheckCache(
                attemptId = 1,
                provider = "Gemini",
                model = "flash",
                cause = DeckLaunchCause.Initial,
            ),
        )
        assertTrue(cached is DeckLaunchState.CheckingCache)
        cached = DeckLaunchCoordinator.transition(
            cached,
            DeckLaunchEvent.Succeed(1, DeckLaunchSource.Cache, DeckLaunchCause.Initial),
        )
        assertEquals(DeckLaunchSource.Cache, (cached as DeckLaunchState.Ready).source)

        var generated: DeckLaunchState = DeckLaunchState.Idle
        generated = DeckLaunchCoordinator.transition(generated, DeckLaunchEvent.Start(2))
        generated = DeckLaunchCoordinator.transition(
            generated,
            DeckLaunchEvent.Generate(2, "Gemini", "flash"),
        )
        assertTrue(generated is DeckLaunchState.Generating)
        generated = DeckLaunchCoordinator.transition(
            generated,
            DeckLaunchEvent.Succeed(2, DeckLaunchSource.Generated, DeckLaunchCause.Initial),
        )
        assertEquals(
            DeckLaunchSource.Generated,
            (generated as DeckLaunchState.Ready).source,
        )
    }

    @Test
    fun retryAndAutomaticModelFallbackAreExplicit() {
        var state: DeckLaunchState = DeckLaunchState.Failed(
            attemptId = 1,
            message = "model unavailable",
            isModelError = true,
            canUseLocal = true,
        )
        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Retry(2, "OpenRouter", "model-a"),
        )
        assertEquals(
            DeckLaunchState.Retrying(2, "OpenRouter", "model-a"),
            state,
        )

        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Fallback(
                attemptId = 2,
                provider = "OpenRouter",
                failedModel = "model-a",
                alternateModel = "model-b",
            ),
        )
        assertEquals(
            DeckLaunchState.FallingBack(2, "OpenRouter", "model-a", "model-b"),
            state,
        )
    }

    @Test
    fun cancellationAndAttemptIdsRejectLateResults() {
        var state: DeckLaunchState = DeckLaunchState.Idle
        state = DeckLaunchCoordinator.transition(state, DeckLaunchEvent.Start(1))
        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Generate(1, "Gemini", "flash"),
        )
        state = DeckLaunchCoordinator.transition(state, DeckLaunchEvent.Cancel(1))
        assertEquals(DeckLaunchState.Cancelled(1), state)

        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Succeed(1, DeckLaunchSource.Generated, DeckLaunchCause.Initial),
        )
        assertEquals(DeckLaunchState.Cancelled(1), state)

        state = DeckLaunchCoordinator.transition(state, DeckLaunchEvent.Start(2))
        state = DeckLaunchCoordinator.transition(
            state,
            DeckLaunchEvent.Fail(1, "late failure"),
        )
        assertEquals(DeckLaunchState.Resolving(2), state)
    }
}
