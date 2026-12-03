package quiz.thaton3app.nazo.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.ui.components.NazoTab

/** Lifecycle policy contracts for Profile inside the root AnimatedContent. */
class NazoNavigationTransitionTest {

    @Test
    fun settledProfileRunsVisualWorkAndAllowsLiveCoverSurface() {
        val policy = profileRenderPolicy(
            currentScreen = Screen.Profile,
            transitionCurrent = Screen.Profile,
            transitionTarget = Screen.Profile,
            predictiveBackTarget = null,
        )

        assertTrue(policy.activeVisualWork)
        assertTrue(policy.liveCoverSurfaceAllowed)
        assertTrue(policy.avatarAnimationAllowed)
        assertTrue(policy.coverVideoPlaybackAllowed)
    }

    @Test
    fun preAnimateToFrameIsAlreadyTreatedAsAnOrdinaryProfileEntry() {
        // The stack commits before SeekableTransitionState.animateTo updates
        // targetState. This was the frame that used to start every decoder and
        // gradient clock before Profile even had final bounds.
        val policy = profileRenderPolicy(
            currentScreen = Screen.Profile,
            transitionCurrent = Screen.Home,
            transitionTarget = Screen.Home,
            predictiveBackTarget = null,
        )

        assertFalse(policy.activeVisualWork)
        assertFalse(policy.liveCoverSurfaceAllowed)
        assertFalse(policy.avatarAnimationAllowed)
        // Cover playback is allowed in principle, but no live plane exists
        // until the first settled frame, so the poster remains the only layer.
        assertTrue(policy.coverVideoPlaybackAllowed)
    }

    @Test
    fun ordinaryProfileEntryUsesPosterUntilTransitionSettlement() {
        val policy = profileRenderPolicy(
            currentScreen = Screen.Profile,
            transitionCurrent = Screen.Home,
            transitionTarget = Screen.Profile,
            predictiveBackTarget = null,
        )

        assertFalse(policy.activeVisualWork)
        assertFalse(policy.liveCoverSurfaceAllowed)
        assertFalse(policy.avatarAnimationAllowed)
        assertTrue(policy.coverVideoPlaybackAllowed)
    }

    @Test
    fun ordinaryExitPausesWorkButKeepsExistingSurfaceAttached() {
        val policy = profileRenderPolicy(
            currentScreen = Screen.Home,
            transitionCurrent = Screen.Profile,
            transitionTarget = Screen.Home,
            predictiveBackTarget = null,
        )

        assertFalse(policy.activeVisualWork)
        assertTrue(policy.liveCoverSurfaceAllowed)
        assertFalse(policy.avatarAnimationAllowed)
        assertFalse(policy.coverVideoPlaybackAllowed)
    }

    @Test
    fun predictiveBackKeepsCurrentGifAndCoverVideoPlaying() {
        val policy = profileRenderPolicy(
            currentScreen = Screen.Profile,
            transitionCurrent = Screen.Profile,
            transitionTarget = Screen.Home,
            predictiveBackTarget = Screen.Home,
        )

        // Decorative clocks can stand down during the scrub, but already
        // visible GIF/WebP and video media advance until the gesture commits.
        assertFalse(policy.activeVisualWork)
        assertTrue(policy.liveCoverSurfaceAllowed)
        assertTrue(policy.avatarAnimationAllowed)
        assertTrue(policy.coverVideoPlaybackAllowed)
    }

    @Test
    fun reducedMotionKeepsNavigationConnectedWithoutSliding() {
        assertEquals(0f, screenNavigationSlideFraction(reduceMotion = true), 0f)
        assertEquals(
            quiz.thaton3app.nazo.ui.components.ScreenNavigationSlideFraction,
            screenNavigationSlideFraction(reduceMotion = false),
            0f,
        )
        assertTrue(
            screenNavigationDurationMs(reduceMotion = true) <
                screenNavigationDurationMs(reduceMotion = false)
        )
    }

    @Test
    fun navigationChromeHidesForPortraitDetailsButRetainsItsSettingsSelection() {
        assertEquals(
            NazoNavigationChromeTarget(selectedTab = NazoTab.Home, visible = true),
            nazoNavigationChromeTarget(
                screen = Screen.Home,
                landscape = false,
                showOnboarding = false,
            ),
        )
        assertEquals(
            NazoNavigationChromeTarget(selectedTab = NazoTab.Settings, visible = false),
            nazoNavigationChromeTarget(
                screen = Screen.Appearance,
                landscape = false,
                showOnboarding = false,
            ),
        )
        assertEquals(
            NazoNavigationChromeTarget(selectedTab = NazoTab.Settings, visible = true),
            nazoNavigationChromeTarget(
                screen = Screen.Appearance,
                landscape = true,
                showOnboarding = false,
            ),
        )
        assertEquals(
            NazoNavigationChromeTarget(selectedTab = NazoTab.Home, visible = false),
            nazoNavigationChromeTarget(
                screen = Screen.Home,
                landscape = false,
                showOnboarding = true,
            ),
        )
    }

    @Test
    fun predictiveBackCueNamesTheDestinationBeingRevealed() {
        assertEquals("Home", Screen.Home.predictiveBackTitle())
        assertEquals("Play Library", Screen.PlayLibrary.predictiveBackTitle())
        assertEquals("Settings", Screen.Settings.predictiveBackTitle())
        assertEquals("Results", Screen.Results.predictiveBackTitle())
        assertEquals("Answer Review", Screen.Review.predictiveBackTitle())

        val cue = predictiveBackDestinationCue(
            target = Screen.Home,
            progress = 1f,
            gestureInProgress = true,
        )
        requireNotNull(cue)
        assertEquals("Back to Home", cue.label)
        assertEquals(1f, cue.reveal, 0f)
        assertEquals(1f, cue.expansion, 0f)
        assertEquals(1f, cue.shellAlpha, 0f)
        assertEquals(1f, cue.labelAlpha, 0f)
        assertEquals(1f, cue.scale, 0f)
    }

    @Test
    fun predictiveBackCueOnlyMaterializesDuringAnActivePreview() {
        assertEquals(
            null,
            predictiveBackDestinationCue(
                target = null,
                progress = 0.5f,
                gestureInProgress = true,
            ),
        )
        assertEquals(
            null,
            predictiveBackDestinationCue(
                target = Screen.Home,
                progress = 0.5f,
                gestureInProgress = false,
            ),
        )

        val starting = requireNotNull(
            predictiveBackDestinationCue(
                target = Screen.Home,
                progress = 0f,
                gestureInProgress = true,
            )
        )
        val forming = requireNotNull(
            predictiveBackDestinationCue(
                target = Screen.Home,
                progress = 0.13f,
                gestureInProgress = true,
            )
        )
        val revealed = requireNotNull(
            predictiveBackDestinationCue(
                target = Screen.Home,
                progress = 0.22f,
                gestureInProgress = true,
            )
        )
        val clamped = requireNotNull(
            predictiveBackDestinationCue(
                target = Screen.Home,
                progress = 2f,
                gestureInProgress = true,
            )
        )
        assertEquals(0f, starting.reveal, 0f)
        assertEquals(0f, starting.expansion, 0f)
        assertEquals(0f, starting.shellAlpha, 0f)
        assertEquals(0f, starting.labelAlpha, 0f)
        assertEquals(0.78f, starting.scale, 0f)

        // The shell becomes established while the clipped destination letters
        // are still forming, so the entrance reads as dot → pill → label.
        assertTrue(forming.reveal in 0f..1f)
        assertTrue(forming.expansion in 0f..1f)
        assertEquals(1f, forming.shellAlpha, 0f)
        assertTrue(forming.labelAlpha >= 0f && forming.labelAlpha < 1f)
        assertEquals(1f, revealed.reveal, 0f)
        assertEquals(1f, revealed.expansion, 0f)
        assertEquals(1f, revealed.shellAlpha, 0f)
        assertEquals(1f, revealed.labelAlpha, 0f)
        assertEquals(1f, revealed.scale, 0f)
        assertEquals(revealed, clamped)
    }

    @Test
    fun predictiveBackCueIntentGateKeepsFastFlicksInvisible() {
        // A completed gesture before this dwell never publishes gatedTarget.
        assertEquals(200, PredictiveBackCueIntentGateMs)
        assertTrue(PredictiveBackCueEntryDurationMs > 0)
        assertTrue(PredictiveBackCueEntryDurationMs < PredictiveBackCueIntentGateMs)

        // Even if Android's screen preview is already at 100%, opening the gate
        // starts at an invisible dot instead of flashing a complete pill.
        assertEquals(
            0f,
            predictiveBackCueVisibleReveal(progress = 1f, entryCeiling = 0f),
            0f,
        )
        assertEquals(
            0.1f,
            predictiveBackCueVisibleReveal(progress = 1f, entryCeiling = 0.1f),
            0f,
        )
        assertEquals(
            1f,
            predictiveBackCueVisibleReveal(progress = 1f, entryCeiling = 1f),
            0f,
        )
    }

    @Test
    fun predictiveBackCueDismissalReversesThroughTheDotState() {
        val open = predictiveBackDestinationCueForReveal(Screen.Settings, 1f)
        val closing = predictiveBackDestinationCueForReveal(Screen.Settings, 0.5f)
        val dot = predictiveBackDestinationCueForReveal(Screen.Settings, 0.1f)
        val gone = predictiveBackDestinationCueForReveal(Screen.Settings, 0f)

        assertEquals("Back to Settings", open.label)
        assertTrue(open.expansion > closing.expansion)
        assertTrue(closing.expansion > dot.expansion)
        assertTrue(dot.expansion > gone.expansion)
        assertEquals(0f, dot.labelAlpha, 0f)
        assertTrue(dot.shellAlpha > 0f)
        assertEquals(0f, gone.shellAlpha, 0f)
        assertTrue(PredictiveBackCueExitDurationMs > 0)
        assertTrue(
            PredictiveBackCueExitDurationMs <=
                quiz.thaton3app.nazo.ui.components.ScreenNavigationTransitionDurationMs
        )
    }

    @Test
    fun settingsRotationTransfersOnlyAReachableScrollOffset() {
        assertEquals(640, settingsScrollTransferOffset(outgoingValue = 640, incomingMaxValue = 900))
        assertEquals(420, settingsScrollTransferOffset(outgoingValue = 640, incomingMaxValue = 420))
        assertEquals(0, settingsScrollTransferOffset(outgoingValue = 640, incomingMaxValue = -1))
    }

    @Test
    fun quizCompleteEntranceGateIsConsumedForReviewBackPreviews() {
        val gate = QuizCompleteEntranceGate()

        assertFalse(gate.shouldPlayEntrance())
        gate.armForCompletedQuiz()
        assertTrue(gate.shouldPlayEntrance())

        gate.markEntranceStarted()
        assertFalse(gate.shouldPlayEntrance())
        // Repeated ordinary/predictive back compositions remain settled.
        assertFalse(gate.shouldPlayEntrance())

        // A later completed quiz owns a fresh one-shot entrance.
        gate.armForCompletedQuiz()
        assertTrue(gate.shouldPlayEntrance())
    }

    @Test
    fun quizElapsedLabelUsesTheFrozenCompletionSnapshot() {
        val startedAt = 10_000L
        val finishedAt = 75_999L

        assertEquals(65_999L, quizElapsedMillis(startedAt, finishedAt))
        assertEquals("1m 5s", formatQuizElapsed(startedAt, finishedAt))
        // Predictive-back progress may recompose Results long after this point,
        // but there is deliberately no current-clock input to advance the label.
        assertEquals("1m 5s", formatQuizElapsed(startedAt, finishedAt))
        assertEquals("0m 0s", formatQuizElapsed(0L, finishedAt))
        assertEquals("0m 0s", formatQuizElapsed(startedAt, 0L))
        assertEquals("0m 0s", formatQuizElapsed(finishedAt, startedAt))
        // A process-restored run contributes its checkpointed prefix exactly
        // once, then continues on the new monotonic span.
        assertEquals(95_999L, quizElapsedMillis(startedAt, finishedAt, 30_000L))
        assertEquals("1m 35s", formatQuizElapsed(startedAt, finishedAt, 30_000L))
    }
}
