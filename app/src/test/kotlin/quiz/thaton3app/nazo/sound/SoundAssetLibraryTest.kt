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
            listOf("Nazo Signature", "Neon Circuit", "Hearthwood", "Astral Veil"),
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
        SoundCue.values().forEach { cue ->
            val frameCounts = themeStems.map { theme ->
                decodePcm16Wave(File(rawDirectory, "sfx_${theme}_${cue.key}.wav").readBytes()).size
            }
            assertTrue("${cue.key} still shares one temporal template", frameCounts.toSet().size >= 3)
        }

        actualFiles.forEach { asset ->
            val pcm = decodePcm16Wave(asset.readBytes())
            val durationMillis = pcm.size * 1_000L / SOUND_SAMPLE_RATE
            val peak = pcm.maxOf { sample -> kotlin.math.abs(sample.toInt()) }
            val meanSquare = pcm.sumOf { sample ->
                sample.toLong() * sample.toLong()
            }.toDouble() / pcm.size
            val rms = kotlin.math.sqrt(meanSquare)

            assertTrue("${asset.name} is unexpectedly short", durationMillis >= 320L)
            assertTrue("${asset.name} is unexpectedly long", durationMillis <= 1_750L)
            assertTrue("${asset.name} is effectively silent", rms >= 2_400.0)
            assertTrue("${asset.name} has no useful transient", peak >= 7_500)
            assertTrue("${asset.name} clips", peak < Short.MAX_VALUE)
            assertTrue("${asset.name} duplicates another cue", fingerprints.add(pcm.contentHashCode()))
        }
    }

    @Test
    fun correctFeedbackMeetsItsThemesMinimumAttackCount() {
        // Pixel, Softwood, and Prism keep the energetic six-note flourish, but
        // Nazo Signature (the default) deliberately trades that for a softer,
        // warmer two-note legato "ding~dong" — a rapid multi-note run read as
        // a busy, artificial "clank" rather than a single rewarding chime.
        // Mirrors MIN_CORRECT_ATTACKS in tools/generate_sound_assets.py.
        val minimumAttacks = mapOf(
            "nazo" to 2,
            "pixel" to 6,
            "softwood" to 6,
            "prism" to 6,
        )
        minimumAttacks.forEach { (theme, minimum) ->
            val pcm = decodePcm16Wave(
                File(rawDirectory, "sfx_${theme}_correct.wav").readBytes(),
            )
            assertTrue(
                "$theme correct feedback has only ${countDistinctAttacks(pcm)} attacks, needs $minimum",
                countDistinctAttacks(pcm) >= minimum,
            )
        }
    }

    @Test
    fun offlineRendererUsesSeveralSoundModelsAndDedicatedThemeScores() {
        val generator = File(repoRoot, "tools/generate_sound_assets.py").readText()

        listOf(
            "modal_impact(",
            "karplus_pluck(",
            "fm_voice(",
            "paper_snap(",
            "rainstick(",
            "sparkle_cluster(",
            "synthetic_space(",
            "render_nazo(",
            "render_pixel(",
            "render_softwood(",
            "render_prism(",
        ).forEach { technique ->
            assertTrue("Missing procedural technique: $technique", generator.contains(technique))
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

    /** Counts separated rises in 5 ms RMS windows; the initial attack is implicit. */
    private fun countDistinctAttacks(pcm: ShortArray): Int {
        val windowSize = SOUND_SAMPLE_RATE / 200
        val energies = pcm.asList().chunked(windowSize)
            .filter { it.size == windowSize }
            .map { window ->
                kotlin.math.sqrt(
                    window.sumOf { sample -> sample.toLong() * sample.toLong() }.toDouble() /
                        window.size,
                )
            }
        val rises = energies.zipWithNext { previous, current -> current - previous }
        val threshold = (rises.maxOrNull() ?: return 0) * 0.20
        val minimumSpacing = 7 // 35 ms: one onset, not several resonant cycles.
        val peaks = mutableListOf<Int>()

        for (index in 1 until rises.lastIndex) {
            val isPeak = rises[index] >= threshold &&
                rises[index] >= rises[index - 1] &&
                rises[index] > rises[index + 1]
            if (isPeak && (peaks.isEmpty() || index - peaks.last() >= minimumSpacing)) {
                peaks += index
            }
        }
        return peaks.size + 1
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
