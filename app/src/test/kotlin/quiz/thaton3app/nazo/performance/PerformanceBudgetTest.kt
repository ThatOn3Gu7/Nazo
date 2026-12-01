package quiz.thaton3app.nazo.performance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceBudgetTest {

    @Test
    fun frameHistogramReportsBoundedP95SlowAndFrozenFrames() {
        val accumulator = FrameTimeAccumulator()
        listOf(8L, 16L, 17L, 33L, 801L).forEach { millis ->
            accumulator.record(millis * 1_000_000L)
        }
        accumulator.record(20_000_000L, droppedReports = 3)

        val summary = accumulator.snapshot()

        assertEquals(6L, summary.frameCount)
        assertEquals(801L, summary.p95UpperBoundMs)
        assertEquals(801L, summary.maxFrameMs)
        assertEquals(2L, summary.slowFrameCount)
        assertEquals(1L, summary.frozenFrameCount)
        assertEquals(3L, summary.droppedMetricReports)
        assertNull(PerformanceBudget.framesWithinBudget(summary))
    }

    @Test
    fun frameBudgetNeedsEnoughEvidenceAndPassesASmoothWindow() {
        val accumulator = FrameTimeAccumulator()
        repeat(100) { accumulator.record(12_000_000L) }

        val summary = accumulator.snapshot()

        assertEquals(16L, summary.p95UpperBoundMs)
        assertEquals(0.0, summary.slowFramePercent, 0.0)
        assertEquals(true, PerformanceBudget.framesWithinBudget(summary))
    }

    @Test
    fun frameBudgetRejectsPersistentSlowFrames() {
        val accumulator = FrameTimeAccumulator()
        repeat(80) { accumulator.record(12_000_000L) }
        repeat(20) { accumulator.record(40_000_000L) }

        val summary = accumulator.snapshot()

        assertEquals(50L, summary.p95UpperBoundMs)
        assertEquals(20.0, summary.slowFramePercent, 0.0)
        assertEquals(false, PerformanceBudget.framesWithinBudget(summary))
    }

    @Test
    fun imageBudgetUsesTwentyPercentWithSafeFloorAndCeiling() {
        val mib = 1024L * 1024L

        assertEquals(16L * mib, PerformanceBudget.imageBudgetBytes(32L * mib))
        assertEquals(40L * mib, PerformanceBudget.imageBudgetBytes(200L * mib))
        assertEquals(64L * mib, PerformanceBudget.imageBudgetBytes(1024L * mib))
    }

    @Test
    fun batterySaverAndAccessibilityBothSettleDecorativeMotion() {
        val unrestricted = motionBudgetDecision(false, false)
        val accessibility = motionBudgetDecision(true, false)
        val saver = motionBudgetDecision(false, true)

        assertFalse(unrestricted.reduceMotion)
        assertTrue(unrestricted.compliant)
        assertTrue(accessibility.reduceMotion)
        assertTrue(accessibility.compliant)
        assertTrue(saver.reduceMotion)
        assertTrue(saver.compliant)
        assertFalse(
            MotionBudgetDecision(
                reduceMotion = false,
                accessibilityRequested = true,
                batterySaverRequested = false,
            ).compliant
        )
    }

    @Test
    fun batteryDeltaRequiresStableChargingAndValidSamples() {
        assertEquals(-3, comparableBatteryDeltaPercent(80, 77, chargingStateStable = true))
        assertNull(comparableBatteryDeltaPercent(80, 77, chargingStateStable = false))
        assertNull(comparableBatteryDeltaPercent(null, 77, chargingStateStable = true))
        assertNull(comparableBatteryDeltaPercent(101, 77, chargingStateStable = true))
    }

    @Test
    fun startupBudgetDistinguishesMissingFastAndSlowMeasurements() {
        assertNull(PerformanceBudget.startupWithinBudget(null))
        assertEquals(true, PerformanceBudget.startupWithinBudget(1_200L))
        assertEquals(false, PerformanceBudget.startupWithinBudget(2_001L))
    }
}
