package quiz.thaton3app.nazo.reminders

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderNotificationIconTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun `daily reminder uses a dedicated Nazo mark instead of the updater glyph`() {
        val reminderSource = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/reminders/Reminders.kt",
        ).readText()
        val updateSource = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/data/UpdateCheckWorker.kt",
        ).readText()

        assertTrue(reminderSource.contains(".setSmallIcon(R.drawable.ic_nazo_notification)"))
        assertFalse(reminderSource.contains(".setSmallIcon(R.drawable.ic_update_notification)"))
        assertTrue(updateSource.contains(".setSmallIcon(R.drawable.ic_update_notification)"))
    }

    @Test
    fun `notification mark supplies compact alpha capable assets at every density`() {
        val densitySizes = linkedMapOf(
            "mdpi" to 24,
            "hdpi" to 36,
            "xhdpi" to 48,
            "xxhdpi" to 72,
            "xxxhdpi" to 96,
        )

        densitySizes.forEach { (density, expectedSize) ->
            val icon = File(
                repoRoot,
                "app/src/main/res/drawable-$density/ic_nazo_notification.png",
            )
            assertTrue(icon.isFile)
            val bytes = icon.readBytes()

            assertTrue(bytes.size > 1_024)
            assertTrue(bytes.copyOfRange(0, PNG_SIGNATURE.size).contentEquals(PNG_SIGNATURE))
            assertEquals(expectedSize, pngInt(bytes, 16))
            assertEquals(expectedSize, pngInt(bytes, 20))
            assertEquals(6, bytes[25].toInt()) // PNG RGBA retains transparent status-bar edges.
        }
    }

    private fun pngInt(bytes: ByteArray, offset: Int): Int =
        ByteBuffer.wrap(bytes, offset, Int.SIZE_BYTES)
            .order(ByteOrder.BIG_ENDIAN)
            .int

    private companion object {
        val PNG_SIGNATURE = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
        )
    }
}
