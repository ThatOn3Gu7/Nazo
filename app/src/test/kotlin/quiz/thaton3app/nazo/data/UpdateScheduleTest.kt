package quiz.thaton3app.nazo.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateScheduleTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun `built in persisted keys and exact target intervals stay stable`() {
        assertEquals("EVERY_LAUNCH", UpdateFrequency.EVERY_LAUNCH.name)
        assertEquals("WEEKLY", UpdateFrequency.WEEKLY.name)
        assertEquals("BI_WEEKLY", UpdateFrequency.BI_WEEKLY.name)
        assertEquals("NEVER", UpdateFrequency.NEVER.name)
        assertNull(UpdateSchedule(UpdateFrequency.EVERY_LAUNCH).repeatIntervalMinutes)
        assertEquals(
            7L * 24L * 60L,
            UpdateSchedule(UpdateFrequency.WEEKLY).repeatIntervalMinutes,
        )
        assertEquals(
            14L * 24L * 60L,
            UpdateSchedule(UpdateFrequency.BI_WEEKLY).repeatIntervalMinutes,
        )
        assertNull(UpdateSchedule(UpdateFrequency.NEVER).repeatIntervalMinutes)
    }

    @Test
    fun `custom schedule converts minutes hours days and weeks`() {
        assertEquals(
            15L,
            UpdateSchedule(
                UpdateFrequency.CUSTOM,
                CustomUpdateInterval(15, UpdateIntervalUnit.MINUTES),
            ).repeatIntervalMinutes,
        )
        assertEquals(6L * 60L, CustomUpdateInterval(6, UpdateIntervalUnit.HOURS).minutes)
        assertEquals(3L * 24L * 60L, CustomUpdateInterval(3, UpdateIntervalUnit.DAYS).minutes)
        assertEquals(
            2L * 7L * 24L * 60L,
            CustomUpdateInterval(2, UpdateIntervalUnit.WEEKS).minutes,
        )
    }

    @Test
    fun `custom interval enforces WorkManager minimum and ninety day maximum`() {
        assertNull(CustomUpdateInterval.validationError(15, UpdateIntervalUnit.MINUTES))
        assertNull(CustomUpdateInterval.validationError(1, UpdateIntervalUnit.HOURS))
        assertNull(CustomUpdateInterval.validationError(90, UpdateIntervalUnit.DAYS))
        assertNull(CustomUpdateInterval.validationError(12, UpdateIntervalUnit.WEEKS))
        assertEquals(
            "Enter a whole number",
            CustomUpdateInterval.validationError(null, UpdateIntervalUnit.DAYS),
        )
        assertEquals(
            "Use at least 15 minutes",
            CustomUpdateInterval.validationError(14, UpdateIntervalUnit.MINUTES),
        )
        assertEquals(
            "Use at least 1 hour",
            CustomUpdateInterval.validationError(0, UpdateIntervalUnit.HOURS),
        )
        assertEquals(
            "Use no more than 12 weeks",
            CustomUpdateInterval.validationError(13, UpdateIntervalUnit.WEEKS),
        )
    }

    @Test
    fun `invalid stored custom values recover to a useful default`() {
        assertEquals(
            CustomUpdateInterval.Default,
            CustomUpdateInterval.fromStored(14, UpdateIntervalUnit.MINUTES),
        )
        assertEquals(UpdateIntervalUnit.DAYS, UpdateIntervalUnit.fromPersisted("unexpected"))
        assertEquals(
            "Every 15 minutes",
            CustomUpdateInterval(15, UpdateIntervalUnit.MINUTES).displayLabel(),
        )
        assertEquals("Every 3 days", CustomUpdateInterval.Default.displayLabel())
    }

    @Test
    fun `dedicated update screen explains schedules and wires persistence to scheduler`() {
        val updates = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/AppUpdatesScreen.kt",
        ).readText()
        val main = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/MainActivity.kt",
        ).readText()
        val scheduler = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/data/UpdateScheduler.kt",
        ).readText()

        assertTrue(updates.contains("Every time Nazo opens"))
        assertTrue(updates.contains("Every 7 days"))
        assertTrue(updates.contains("Every 14 days"))
        assertTrue(updates.contains("Manual only"))
        assertTrue(updates.contains("CustomIntervalEditor("))
        assertTrue(updates.contains("UpdateFrequency.entries.forEachIndexed"))
        assertTrue(updates.contains("visible = customExpanded"))
        assertTrue(updates.contains("expandVertically(animationSpec = tween(220))"))
        assertTrue(updates.contains("shrinkVertically(animationSpec = tween(220))"))
        val frequencyRow = updates
            .substringAfter("private fun UpdateFrequencyRow(")
            .substringBefore("private fun CustomIntervalEditor(")
        assertTrue(frequencyRow.contains("Icons.Filled.KeyboardArrowDown"))
        assertTrue(frequencyRow.contains(".rotate(arrowRotation)"))
        assertFalse(frequencyRow.contains("Icons.Filled.CheckCircle"))
        assertTrue(updates.contains("updatePrefs.updateSchedule = schedule"))
        assertTrue(updates.contains("Android may run"))
        assertTrue(main.contains("UpdatePrefs(this).updateSchedule"))
        assertTrue(scheduler.contains("schedule.repeatIntervalMinutes"))
        assertTrue(scheduler.contains("TimeUnit.MINUTES"))
    }
}
