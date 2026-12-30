package quiz.thaton3app.nazo.sound

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundWarmUpTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun firstAnswerAndEveryPickerThemeArePreparedAtProcessStart() {
        val selected = SoundTheme.MARIMBA
        val plan = initialSoundWarmUpPlan(selected)

        assertEquals(SoundWarmUpItem(selected, SoundCue.CORRECT), plan[0])
        assertEquals(SoundWarmUpItem(selected, SoundCue.WRONG), plan[1])
        SoundTheme.values().forEach { theme ->
            assertTrue(plan.contains(SoundWarmUpItem(theme, SoundCue.CORRECT)))
        }
        SoundCue.values().forEach { cue ->
            assertTrue(plan.contains(SoundWarmUpItem(selected, cue)))
        }
        assertFalse(plan.contains(SoundWarmUpItem(SoundTheme.BELL, SoundCue.WRONG)))
        assertEquals(SoundCue.values().size + SoundTheme.values().size - 1, plan.size)
    }

    @Test
    fun onlyStalePickerPreviewsAreSuperseded() {
        assertTrue(isCurrentSoundRequest(previewRequestId = null, latestPreviewRequestId = 8L))
        assertTrue(isCurrentSoundRequest(previewRequestId = 8L, latestPreviewRequestId = 8L))
        assertFalse(isCurrentSoundRequest(previewRequestId = 7L, latestPreviewRequestId = 8L))
    }

    @Test
    fun runtimePreparesStaticTracksAndWaitsForRealPlaybackCompletion() {
        val activity = source("app/src/main/kotlin/quiz/thaton3app/nazo/MainActivity.kt")
        val sounds = source("app/src/main/kotlin/quiz/thaton3app/nazo/sound/Sounds.kt")

        assertTrue(activity.contains("Sounds.warmUp(applicationContext)"))
        assertTrue(sounds.contains("preparedClips"))
        assertTrue(sounds.contains("AudioTrack.MODE_STATIC"))
        assertTrue(sounds.contains("AudioTrack.WRITE_BLOCKING"))
        assertTrue(sounds.contains("track.playbackHeadPosition >= clip.pcm.size"))
        assertFalse(sounds.contains("Thread.sleep((pcm.size * 1000L / SAMPLE_RATE)"))
    }

    private fun source(path: String): String = File(repoRoot, path).readText()
}
