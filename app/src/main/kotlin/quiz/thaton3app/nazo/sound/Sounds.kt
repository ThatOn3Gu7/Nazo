package quiz.thaton3app.nazo.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import android.os.SystemClock
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * The available sound-effect voices (Settings → Accessibility studio → Sound style).
 *
 * Every effect in [Sounds] is synthesised from the same note sequences, so a
 * theme changes only the TIMBRE — the waveform, how fast the note decays, how
 * sharp the attack is, and a per-theme gain that keeps all four at a similar
 * perceived loudness. Nothing here is an audio asset, so adding voices costs no
 * APK size, and every existing caller picks the choice up for free.
 *
 * [CHIME] reproduces the original sound exactly (verified sample-for-sample
 * against the previous implementation) and remains the default, so an existing
 * user hears no change until they pick something else.
 *
 * @param wave waveform shape, see [Sounds.waveform]
 * @param decay exponential decay rate across the note; higher = shorter
 * @param attackMs fade-in, which stops the note clicking at onset
 * @param gain peak amplitude, tuned so no theme is noticeably louder
 */
enum class SoundTheme(
    val id: String,
    val label: String,
    val blurb: String,
    internal val wave: String,
    internal val decay: Double,
    internal val attackMs: Int,
    internal val gain: Double,
) {
    CHIME("chime", "Chime", "Soft bell-like tones — the original Nazo sound", "chime", 3.0, 4, 0.32),
    ARCADE("arcade", "Arcade", "Crunchy 8-bit square-wave blips", "square", 1.2, 1, 0.20),
    MARIMBA("marimba", "Marimba", "Warm wooden mallet notes that fade fast", "sine", 6.0, 2, 0.34),
    BELL("bell", "Bell", "Bright glassy bells with a long ring", "bell", 2.0, 4, 0.28),
    ;

    companion object {
        val DEFAULT = CHIME

        /** Unknown/absent ids fall back to the default rather than throwing. */
        fun fromId(id: String?): SoundTheme = values().firstOrNull { it.id == id } ?: DEFAULT
    }
}

/** A picker preview is intentional feedback, not globally enabled gameplay audio. */
internal fun shouldPlaySound(soundEnabled: Boolean, isPreview: Boolean): Boolean =
    soundEnabled || isPreview

internal enum class SoundCue(val key: String) {
    CORRECT("correct"),
    WRONG("wrong"),
    COMPLETE("complete"),
    RECORD("record"),
    CELEBRATION_BURST("celeb_burst"),
    CELEBRATION_FESTIVE("celeb_festive"),
    CELEBRATION_RAIN("celeb_rain"),
    CELEBRATION_CANNONS("celeb_cannons"),
    CELEBRATION_FIREWORKS("celeb_fireworks"),
}

internal data class SoundWarmUpItem(
    val theme: SoundTheme,
    val cue: SoundCue,
)

/**
 * Prime the two possible first-answer cues first, every picker voice second,
 * then the rest of the selected voice. Distinct keeps the selected correct cue
 * from being prepared twice.
 */
internal fun initialSoundWarmUpPlan(selectedTheme: SoundTheme): List<SoundWarmUpItem> =
    buildList {
        add(SoundWarmUpItem(selectedTheme, SoundCue.CORRECT))
        add(SoundWarmUpItem(selectedTheme, SoundCue.WRONG))
        SoundTheme.values().forEach { add(SoundWarmUpItem(it, SoundCue.CORRECT)) }
        SoundCue.values().forEach { add(SoundWarmUpItem(selectedTheme, it)) }
    }.distinct()

/** Regular cues always run; only a newer picker tap supersedes an old preview. */
internal fun isCurrentSoundRequest(previewRequestId: Long?, latestPreviewRequestId: Long): Boolean =
    previewRequestId == null || previewRequestId == latestPreviewRequestId

/**
 * Sound effects (Phase 7) — opt-in, off by default (Settings → Accessibility studio).
 *
 * Normal calls no-op unless sound is enabled. Picker previews intentionally
 * bypass that switch. PCM and static AudioTracks are prepared in the background
 * at process start, so the first answer or picker tap does not also pay for
 * synthesis and native track setup. Playback completion follows AudioTrack's
 * actual head position rather than a wall-clock sleep; a cold Android audio path
 * therefore cannot make Nazo release the first track before it is heard.
 */
object Sounds {

    private const val PREFS = "nazo_sound"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_THEME = "theme"
    private const val SAMPLE_RATE = 22050
    private const val PLAYBACK_POLL_MILLIS = 4L
    private const val COLD_START_GRACE_MILLIS = 1_500L

    private val warmUpStarted = AtomicBoolean(false)
    private val latestPreviewRequestId = AtomicLong(0L)

    private val prepareExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(
            {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
                runnable.run()
            },
            "nazo-sound-prepare",
        ).apply { isDaemon = true }
    }
    private val playbackExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(
            {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                runnable.run()
            },
            "nazo-sound-playback",
        ).apply { isDaemon = true }
    }

    /** Rendered PCM and native static tracks are both keyed by theme + cue. */
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val preparedClips = ConcurrentHashMap<String, PreparedClip>()

    private class PreparedClip(
        val pcm: ShortArray,
        var track: AudioTrack,
        var hasPlayed: Boolean = false,
    )

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (enabled) prepareTheme(getTheme(context))
    }

    /** The selected voice; [SoundTheme.DEFAULT] for anyone who never chose one. */
    fun getTheme(context: Context): SoundTheme =
        SoundTheme.fromId(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_THEME, null)
        )

    fun setTheme(context: Context, theme: SoundTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme.id).apply()
        prepareTheme(theme)
    }

    /**
     * Starts once from [quiz.thaton3app.nazo.MainActivity]. Work stays off the
     * main thread and runs even when gameplay sound is disabled because the
     * Accessibility picker can always audition its voices.
     */
    fun warmUp(context: Context) {
        if (!warmUpStarted.compareAndSet(false, true)) return
        val selectedTheme = getTheme(context.applicationContext)
        prepareExecutor.execute {
            initialSoundWarmUpPlan(selectedTheme).forEach { item ->
                prepareClip(item.theme, item.cue)
            }
        }
    }

    /**
     * Audition cue for the Sound style picker. It uses the same notes as
     * [correct], but intentionally bypasses the master switch for this one tap.
     * Passing the clicked [theme] guarantees the preview matches the option even
     * before its preference write has reached disk.
     */
    fun preview(context: Context, theme: SoundTheme = getTheme(context)) =
        play(
            context = context,
            cue = SoundCue.CORRECT,
            isPreview = true,
            themeOverride = theme,
        )

    /** Bright little up-chime (E5 → A5). */
    fun correct(context: Context) = play(context, SoundCue.CORRECT)

    /** Soft descending "wah" (Eb4 → Bb3) — also used for time-up. */
    fun wrong(context: Context) = play(context, SoundCue.WRONG)

    /** Game-complete arpeggio (C5 E5 G5 C6). */
    fun complete(context: Context) = play(context, SoundCue.COMPLETE)

    /** New-record fanfare (G5 C6 E6) — fires with the badge pop. */
    fun record(context: Context) = play(context, SoundCue.RECORD)

    /**
     * Per-variant celebration cue, paired with the victory confetti. Calls stay
     * serialized after [complete], preserving the existing Results sequence.
     */
    fun celebration(context: Context, style: String) {
        val cue = when (style) {
            "burst" -> SoundCue.CELEBRATION_BURST
            "festive" -> SoundCue.CELEBRATION_FESTIVE
            "rain" -> SoundCue.CELEBRATION_RAIN
            "cannons" -> SoundCue.CELEBRATION_CANNONS
            "fireworks" -> SoundCue.CELEBRATION_FIREWORKS
            else -> return // "none" or unknown → silence
        }
        play(context, cue)
    }

    private fun prepareTheme(theme: SoundTheme) {
        prepareExecutor.execute {
            SoundCue.values().forEach { cue -> prepareClip(theme, cue) }
        }
    }

    private fun play(
        context: Context,
        cue: SoundCue,
        isPreview: Boolean = false,
        themeOverride: SoundTheme? = null,
    ) {
        if (!shouldPlaySound(soundEnabled = isEnabled(context), isPreview = isPreview)) return
        val theme = themeOverride ?: getTheme(context)
        val previewRequestId = if (isPreview) latestPreviewRequestId.incrementAndGet() else null

        playbackExecutor.execute {
            if (!isCurrentSoundRequest(previewRequestId, latestPreviewRequestId.get())) {
                return@execute
            }
            runCatching {
                val cacheKey = cacheKey(theme, cue)
                val clip = preparedClips[cacheKey] ?: prepareClip(theme, cue) ?: return@runCatching
                playPreparedClip(cacheKey, clip, previewRequestId)
            }
        }
    }

    /**
     * Creates a fully written MODE_STATIC track. If warm-up and an unusually
     * early tap race, only one prepared clip wins and the duplicate is released.
     */
    private fun prepareClip(theme: SoundTheme, cue: SoundCue): PreparedClip? {
        val key = cacheKey(theme, cue)
        preparedClips[key]?.let { return it }
        return runCatching {
            val pcm = pcmCache.computeIfAbsent(key) { renderCue(theme, cue) }
            val candidate = PreparedClip(pcm = pcm, track = createTrack(pcm))
            val existing = preparedClips.putIfAbsent(key, candidate)
            if (existing != null) {
                candidate.track.release()
                existing
            } else {
                candidate
            }
        }.getOrNull()
    }

    private fun createTrack(pcm: ShortArray): AudioTrack {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * Short.SIZE_BYTES)
            .build()
        return try {
            val written = track.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
            check(written == pcm.size) { "AudioTrack accepted $written of ${pcm.size} frames" }
            track
        } catch (failure: Throwable) {
            track.release()
            throw failure
        }
    }

    private fun playPreparedClip(
        cacheKey: String,
        clip: PreparedClip,
        previewRequestId: Long?,
    ) {
        var track = clip.track
        if (clip.hasPlayed) {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            }
            if (track.reloadStaticData() != AudioTrack.SUCCESS) {
                track.release()
                track = createTrack(clip.pcm)
                clip.track = track
                clip.hasPlayed = false
            }
        }

        track.play()
        clip.hasPlayed = true
        val expectedMillis = clip.pcm.size * 1_000L / SAMPLE_RATE
        val deadline = SystemClock.uptimeMillis() + expectedMillis + COLD_START_GRACE_MILLIS
        var completed = false
        var superseded = false

        while (SystemClock.uptimeMillis() < deadline) {
            if (!isCurrentSoundRequest(previewRequestId, latestPreviewRequestId.get())) {
                superseded = true
                break
            }
            if (track.playbackHeadPosition >= clip.pcm.size) {
                completed = true
                break
            }
            Thread.sleep(PLAYBACK_POLL_MILLIS)
        }
        runCatching { track.stop() }

        // A real timeout means the cached native track is unhealthy. Rebuild it
        // next time. Superseded previews are healthy and merely stopped early.
        if (!completed && !superseded && preparedClips.remove(cacheKey, clip)) {
            track.release()
        }
    }

    private fun cacheKey(theme: SoundTheme, cue: SoundCue): String =
        "${theme.id}:${cue.key}"

    private fun renderCue(theme: SoundTheme, cue: SoundCue): ShortArray = when (cue) {
        SoundCue.CORRECT -> notes(theme, 659.25 to 70, 880.0 to 160)
        SoundCue.WRONG -> notes(theme, 311.13 to 90, 233.08 to 190)
        SoundCue.COMPLETE -> notes(
            theme,
            523.25 to 85,
            659.25 to 85,
            783.99 to 85,
            1046.5 to 240,
        )
        SoundCue.RECORD -> notes(theme, 783.99 to 95, 1046.5 to 95, 1318.5 to 320)
        SoundCue.CELEBRATION_BURST -> notes(theme, 1046.5 to 60, 1568.0 to 200)
        SoundCue.CELEBRATION_FESTIVE -> notes(
            theme,
            523.25 to 60,
            659.25 to 60,
            783.99 to 60,
            1046.5 to 60,
            1318.5 to 180,
        )
        SoundCue.CELEBRATION_RAIN -> notes(
            theme,
            1318.5 to 80,
            1046.5 to 80,
            880.0 to 80,
            659.25 to 200,
        )
        SoundCue.CELEBRATION_CANNONS -> notes(
            theme,
            392.0 to 70,
            783.99 to 70,
            392.0 to 70,
            1046.5 to 180,
        )
        SoundCue.CELEBRATION_FIREWORKS -> notes(
            theme,
            1046.5 to 55,
            1318.5 to 55,
            1568.0 to 55,
            2093.0 to 160,
        )
    }

    /**
     * One sample of the theme's waveform at [phase] radians, normalised to
     * roughly ±1 so [SoundTheme.gain] alone controls level.
     *
     * CHIME is the original "sine + quiet 2nd harmonic" voice and must stay
     * exactly as it was.
     */
    private fun waveform(theme: SoundTheme, phase: Double): Double = when (theme.wave) {
        // Sine plus a quiet octave — soft and bell-like.
        "chime" -> (sin(phase) + 0.35 * sin(2 * phase)) / 1.35
        // Square wave: all odd harmonics, the classic chiptune buzz. Trimmed to
        // 0.75 because a full-scale square is far louder than a sine.
        "square" -> if (sin(phase) >= 0) 0.75 else -0.75
        // Pure sine: no harmonics at all, which with a fast decay reads as a
        // wooden mallet.
        "sine" -> sin(phase)
        // Inharmonic partials (2.76x, 5.4x) are what makes a struck bell sound
        // metallic rather than musical.
        "bell" -> (sin(phase) + 0.50 * sin(2.76 * phase) + 0.25 * sin(5.40 * phase)) / 1.75
        else -> sin(phase)
    }

    /** Renders a note sequence in [theme]: (frequencyHz to durationMs) pairs. */
    private fun notes(theme: SoundTheme, vararg parts: Pair<Double, Int>): ShortArray {
        val total = parts.sumOf { (it.second * SAMPLE_RATE) / 1000 }
        val out = ShortArray(total)
        var offset = 0
        parts.forEach { (freq, durMs) ->
            val n = (durMs * SAMPLE_RATE) / 1000
            val attack = min(n, (SAMPLE_RATE * theme.attackMs) / 1000).coerceAtLeast(1)
            for (i in 0 until n) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = (if (i < attack) i.toDouble() / attack else 1.0) *
                    exp(-theme.decay * i / n)
                val sample = waveform(theme, 2 * PI * freq * t)
                out[offset + i] =
                    (sample * env * theme.gain * Short.MAX_VALUE).toInt().toShort()
            }
            offset += n
        }
        return out
    }
}
