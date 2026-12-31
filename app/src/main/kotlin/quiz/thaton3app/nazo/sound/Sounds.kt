package quiz.thaton3app.nazo.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * The available sound-effect voices (Settings → Accessibility studio → Sound style).
 *
 * Every effect in [Sounds] is synthesised from the same note sequences, so a
 * theme changes only the TIMBRE and ENVELOPE — the waveform, how fast the note
 * decays, how soft the attack and release are, how much neighbouring notes in a
 * phrase overlap, and a per-theme gain that keeps all four at a similar
 * perceived loudness. Nothing here is an audio asset, so adding voices costs no
 * APK size, and every existing caller picks the choice up for free.
 *
 * CHIME is the default and remains the softest, warmest voice — tuned to read
 * like a gentle "ding" rather than a dry digital blip. ARCADE deliberately
 * keeps its hard-edged retro crunch; the other themes keep their own
 * character too. See [Sounds.correctCue] for the one effect most players will
 * hear most often.
 *
 * @param wave     waveform shape, see [Sounds.oscillator]
 * @param decay    exponential decay rate across the note; higher = shorter
 * @param attackMs fade-in, which stops the note clicking at onset
 * @param releaseMs fade-out at the very end of the note (a short raised-cosine
 *   taper to exact silence), which stops the note clicking at its tail — the
 *   main source of the old "clank" — regardless of how [decay] is tuned
 * @param legatoMs how far the next note's onset overlaps the previous note's
 *   release when several notes play as one phrase (see [Sounds.notes]); 0
 *   keeps notes fully separate, which is what ARCADE's retro blips want
 * @param gain     peak amplitude, tuned so no theme is noticeably louder
 */
enum class SoundTheme(
    val id: String,
    val label: String,
    val blurb: String,
    internal val wave: String,
    internal val decay: Double,
    internal val attackMs: Int,
    internal val releaseMs: Int,
    internal val legatoMs: Int,
    internal val gain: Double,
) {
    CHIME("chime", "Chime", "Soft, warm bell-like tones — the default Nazo sound", "chime", 2.2, 10, 45, 32, 0.30),
    ARCADE("arcade", "Arcade", "Crunchy 8-bit square-wave blips", "square", 1.2, 1, 8, 0, 0.20),
    MARIMBA("marimba", "Marimba", "Warm wooden mallet notes that fade fast", "sine", 6.0, 2, 30, 10, 0.34),
    BELL("bell", "Bell", "Bright glassy bells with a long ring", "bell", 2.0, 4, 55, 28, 0.28),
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

/**
 * Sound effects (Phase 7) — OPT-IN, off by default (Settings → Accessibility studio).
 *
 * Mirrors the Haptics API shape: normal fire-and-forget calls no-op unless the
 * user enabled sounds. The Sound style picker is the deliberate exception: its
 * one-off [preview] plays while the switch is off so users can audition a voice
 * without enabling effects throughout the app. There are NO audio assets: every
 * effect is a short soft-synth tone rendered once into PCM, cached, and played
 * through a short-lived static AudioTrack on a dedicated daemon thread — zero
 * work on the UI thread, zero APK size cost, no third-party libraries.
 *
 * The note sequences below define WHAT is played; the user's [SoundTheme]
 * defines what it sounds like. Because the theme is resolved inside [play],
 * every call site in the app follows the setting without knowing it exists.
 */
object Sounds {

    private const val PREFS = "nazo_sound"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_THEME = "theme"
    private const val SAMPLE_RATE = 22050

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, enabled).apply()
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
            key = "correct",
            isPreview = true,
            themeOverride = theme,
        ) { selectedTheme ->
            correctCue(selectedTheme)
        }

    /**
     * Warm "ding~dong" (E5 → A5) — one connected legato phrase rather than two
     * separate hits, so it reads as a single soft chime instead of a blip.
     */
    fun correct(context: Context) =
        play(context, "correct") { theme -> correctCue(theme) }

    /** Soft descending "wah" (Eb4 → Bb3) — also used for time-up. */
    fun wrong(context: Context) =
        play(context, "wrong") { t -> notes(t, 311.13 to 90, 233.08 to 190) }

    /** Game-complete arpeggio (C5 E5 G5 C6). */
    fun complete(context: Context) =
        play(context, "complete") { t -> notes(t, 523.25 to 85, 659.25 to 85, 783.99 to 85, 1046.5 to 240) }

    /** New-record fanfare (G5 C6 E6) — fires with the badge pop. */
    fun record(context: Context) =
        play(context, "record") { t -> notes(t, 783.99 to 95, 1046.5 to 95, 1318.5 to 320) }

    /**
     * Per-variant celebration cue, paired with the victory confetti
     * (Appearance → Celebrations). Queued on the same worker as [complete],
     * so it plays right AFTER the completion arpeggio instead of over it.
     */
    fun celebration(context: Context, style: String) = when (style) {
        // One big pop: short bright hit + ring-out.
        "burst" -> play(context, "celeb_burst") { t -> notes(t, 1046.5 to 60, 1568.0 to 200) }
        // Fountain: quick rising run.
        "festive" -> play(context, "celeb_festive") { t -> notes(t, 523.25 to 60, 659.25 to 60, 783.99 to 60, 1046.5 to 60, 1318.5 to 180) }
        // Shower: gentle falling twinkle.
        "rain" -> play(context, "celeb_rain") { t -> notes(t, 1318.5 to 80, 1046.5 to 80, 880.0 to 80, 659.25 to 200) }
        // Two cannons: low pop, then high pop.
        "cannons" -> play(context, "celeb_cannons") { t -> notes(t, 392.0 to 70, 783.99 to 70, 392.0 to 70, 1046.5 to 180) }
        // Staggered pops climbing like fireworks.
        "fireworks" -> play(context, "celeb_fireworks") { t -> notes(t, 1046.5 to 55, 1318.5 to 55, 1568.0 to 55, 2093.0 to 160) }
        else -> Unit // "none" or unknown → silence
    }

    // ------------------------------------------------------------------

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "nazo-sounds").apply { isDaemon = true }
    }

    /**
     * Rendered PCM, keyed by THEME AND effect — the same effect sounds
     * different per theme, so the theme id has to be part of the key or a
     * switch would keep replaying the previously cached voice.
     */
    private val cache = ConcurrentHashMap<String, ShortArray>()

    private fun play(
        context: Context,
        key: String,
        isPreview: Boolean = false,
        themeOverride: SoundTheme? = null,
        build: (SoundTheme) -> ShortArray,
    ) {
        if (!shouldPlaySound(soundEnabled = isEnabled(context), isPreview = isPreview)) return
        // Read on the caller's thread: it is a cheap SharedPreferences hit and
        // it means a theme change applies to the very next sound. Picker previews
        // instead receive the clicked theme directly, avoiding persistence races.
        val theme = themeOverride ?: getTheme(context)
        executor.execute {
            runCatching {
                val pcm = cache.getOrPut("${theme.id}:$key") { build(theme) }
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                // Static mode: wait out the clip on this worker (plays are
                // serialized anyway), then free the native track.
                Thread.sleep((pcm.size * 1000L / SAMPLE_RATE) + 40)
                track.release()
            }
        }
    }

    /**
     * Shared cue so gameplay and picker previews can never drift apart.
     *
     * Deliberately longer and more legato than a plain "blip-blip": the rising
     * fourth (E5 → A5) overlaps its own tail via [SoundTheme.legatoMs], so it
     * plays back as one soft connected "ding~dong" — the warm, rounded feel a
     * correct answer should have — instead of two short disconnected hits.
     */
    private fun correctCue(theme: SoundTheme): ShortArray =
        notes(theme, 659.25 to 150, 880.0 to 320)

    /**
     * One sample of the theme's waveform for [freqHz] at time [t] seconds,
     * normalised to roughly ±1 so [SoundTheme.gain] alone controls level.
     */
    private fun oscillator(theme: SoundTheme, freqHz: Double, t: Double): Double = when (theme.wave) {
        // A tight three-voice unison (±0.6% detune) plus a quiet octave above
        // and a softer sub-octave below. The slight detune is what makes a
        // real chime sound rounded instead of a sterile single sine — the
        // same gentle "beating" a physical strike produces naturally — while
        // the sub-octave adds body/warmth without adding any harshness.
        "chime" -> {
            val unison = (
                sin(2 * PI * freqHz * t) +
                    sin(2 * PI * freqHz * 1.006 * t) +
                    sin(2 * PI * freqHz * 0.994 * t)
                ) / 3.0
            val octaveUp = 0.28 * sin(2 * PI * 2.0 * freqHz * t)
            val octaveDown = 0.14 * sin(2 * PI * 0.5 * freqHz * t)
            (unison + octaveUp + octaveDown) / 1.42
        }
        // Square wave: all odd harmonics, the classic chiptune buzz. Trimmed to
        // 0.75 because a full-scale square is far louder than a sine.
        "square" -> if (sin(2 * PI * freqHz * t) >= 0) 0.75 else -0.75
        // Pure sine: no harmonics at all, which with a fast decay reads as a
        // wooden mallet.
        "sine" -> sin(2 * PI * freqHz * t)
        // Inharmonic partials (2.76x, 5.4x) are what makes a struck bell sound
        // metallic rather than musical; trimmed slightly from the original mix
        // so the ring stays bright without tipping into harsh.
        "bell" -> {
            val phase = 2 * PI * freqHz * t
            (sin(phase) + 0.45 * sin(2.76 * phase) + 0.20 * sin(5.40 * phase)) / 1.65
        }
        else -> sin(2 * PI * freqHz * t)
    }

    /**
     * Renders a note sequence in [theme]: (frequencyHz to durationMs) pairs.
     *
     * Every note gets its own soft attack, exponential decay, AND an explicit
     * raised-cosine release that tapers it to exact silence — the release is
     * what the original engine was missing, and its absence is what made every
     * cue sound like it ended on a hard digital "click" no matter how the
     * decay was tuned. When [SoundTheme.legatoMs] is non-zero, consecutive
     * notes are additively cross-faded over that window (release of one note
     * fading out under the attack of the next) instead of placed back-to-back,
     * so a multi-note cue reads as one connected phrase rather than separate
     * blips.
     */
    private fun notes(theme: SoundTheme, vararg parts: Pair<Double, Int>): ShortArray {
        val noteSamples = parts.map { (_, durMs) -> (durMs * SAMPLE_RATE) / 1000 }
        val overlap = ((SAMPLE_RATE * theme.legatoMs) / 1000)
            .coerceAtMost((noteSamples.minOrNull() ?: 0) / 2)
            .coerceAtLeast(0)
        val total = noteSamples.sum() - overlap * (parts.size - 1).coerceAtLeast(0)
        val mix = DoubleArray(total.coerceAtLeast(1))

        var cursor = 0
        parts.forEachIndexed { index, (freq, _) ->
            val n = noteSamples[index]
            val attack = min(n, (SAMPLE_RATE * theme.attackMs) / 1000).coerceAtLeast(1)
            val release = min(n, (SAMPLE_RATE * theme.releaseMs) / 1000).coerceAtLeast(1)
            for (i in 0 until n) {
                val t = i.toDouble() / SAMPLE_RATE
                val attackEnv = if (i < attack) i.toDouble() / attack else 1.0
                val decayEnv = exp(-theme.decay * i / n)
                val releaseEnv = if (i >= n - release) {
                    val x = (i - (n - release)).toDouble() / release
                    0.5 * (1 + cos(PI * x))
                } else {
                    1.0
                }
                val env = attackEnv * decayEnv * releaseEnv
                mix[cursor + i] += oscillator(theme, freq, t) * env * theme.gain
            }
            cursor += n - overlap
        }

        return ShortArray(mix.size) { i ->
            (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
