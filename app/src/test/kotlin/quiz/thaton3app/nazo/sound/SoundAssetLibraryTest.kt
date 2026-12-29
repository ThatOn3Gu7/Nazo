package quiz.thaton3app.nazo.sound

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundAssetLibraryTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }
    private val rawDirectory = File(repoRoot, "app/src/main/res/raw")

    @Test
    fun persistedThemeIdsStayCompatibleWhilePlayerFacingIdentitiesImprove() {
        assertEquals(listOf("chime", "arcade", "marimba", "bell"), SoundTheme.values().map { it.id })
        assertEquals(
            listOf("Nazo Signature", "Pixel Pop", "Softwood", "Prism"),
            SoundTheme.values().map { it.label },
        )
        assertEquals(SoundTheme.CHIME, SoundTheme.DEFAULT)
    }

    @Test
    fun everyThemeAndEventHasAnOriginalPcmAsset() {
        val themeStems = listOf("nazo", "pixel", "softwood", "prism")
        val expectedNames = themeStems.flatMap { theme ->
            SoundCue.values().map { cue -> "sfx_${theme}_${cue.key}.wav" }
        }.sorted()
        val actualFiles = rawDirectory.listFiles()
            .orEmpty()
            .filter { it.name.startsWith("sfx_") && it.extension == "wav" }
            .sortedBy { it.name }

        assertEquals(expectedNames, actualFiles.map { it.name })
        assertEquals(36, actualFiles.size)

        val fingerprints = mutableSetOf<Int>()
        actualFiles.forEach { asset ->
            val pcm = decodePcm16Wave(asset.readBytes())
            val durationMillis = pcm.size * 1_000L / SOUND_SAMPLE_RATE
            val peak = pcm.maxOf { sample -> kotlin.math.abs(sample.toInt()) }

            assertTrue("${asset.name} is unexpectedly short", durationMillis >= 380L)
            assertTrue("${asset.name} is unexpectedly long", durationMillis <= 1_100L)
            assertTrue("${asset.name} is effectively silent", peak >= 16_000)
            assertTrue("${asset.name} clips", peak < Short.MAX_VALUE)
            assertTrue("${asset.name} duplicates another cue", fingerprints.add(pcm.contentHashCode()))
        }
    }

    @Test
    fun runtimeDecodesAssetsInsteadOfSynthesizingOnTheDevice() {
        val sounds = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/sound/Sounds.kt",
        ).readText()

        assertTrue(sounds.contains("openRawResource(resourceId)"))
        assertTrue(sounds.contains("decodePcm16Wave(stream.readBytes())"))
        assertFalse(sounds.contains("private fun renderCue"))
        assertFalse(sounds.contains("private fun waveform"))
        assertFalse(sounds.contains("private fun notes("))
    }

    @Test
    fun wavDecoderRejectsAnInvalidOrUnexpectedFormat() {
        val valid = File(rawDirectory, "sfx_nazo_correct.wav").readBytes()
        val invalidHeader = valid.copyOf().apply { this[0] = 'N'.code.toByte() }
        val stereo = valid.copyOf().apply {
            this[22] = 2
            this[23] = 0
        }

        assertNotEquals(0, decodePcm16Wave(valid).size)
        assertFailsRequirement { decodePcm16Wave(invalidHeader) }
        assertFailsRequirement { decodePcm16Wave(stereo) }
    }

    private fun assertFailsRequirement(block: () -> Unit) {
        var failed = false
        try {
            block()
        } catch (_: IllegalArgumentException) {
            failed = true
        }
        assertTrue(failed)
    }
}
