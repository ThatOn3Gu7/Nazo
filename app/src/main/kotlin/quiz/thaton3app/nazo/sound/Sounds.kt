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
import quiz.thaton3app.nazo.R

/**
 * The available sound identities (Settings → Accessibility studio → Sound style).
 *
 * Their persisted ids intentionally remain compatible with existing installs
 * and backups. Every bundled cue is rendered offline from an original procedural
 * score: each event has its own synthesis model, composition, material, space,
 * transient, and tail instead of sharing one melody or oscillator recipe.
 */
enum class SoundTheme(
    val id: String,
    val label: String,
    val blurb: String,
) {
    CHIME(
        "chime",
        "Nazo Signature",
        "Warm anime-adventure tactility with paper, breath, and restrained magic",
    ),
    ARCADE(
        "arcade",
        "Neon Circuit",
        "Punchy futuristic pulses, data textures, and controlled glitches",
    ),
    MARIMBA(
        "marimba",
        "Hearthwood",
        "Deep wood, bamboo, hand percussion, and seed-like detail",
    ),
    BELL(
        "bell",
        "Astral Veil",
        "Magical crystal, distant energy, and mysterious ambient space",
    ),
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
 * Prime the two possible first-answer cues first, every picker style second,
 * then the rest of the selected style. Distinct keeps the selected correct cue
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

internal const val SOUND_SAMPLE_RATE = 48_000

/**
 * Decode the small PCM WAV assets without MediaPlayer or a codec startup path.
 * The checked format contract keeps every prepared AudioTrack identical and
 * turns an accidentally malformed replacement asset into a safe silent failure.
 */
internal fun decodePcm16Wave(bytes: ByteArray): ShortArray {
    fun matches(offset: Int, text: String): Boolean =
        offset >= 0 && offset + text.length <= bytes.size &&
            text.indices.all { index -> bytes[offset + index].toInt() == text[index].code }

    fun littleEndianShort(offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or
            ((bytes[offset + 1].toInt() and 0xff) shl 8)

    fun littleEndianInt(offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or
            ((bytes[offset + 1].toInt() and 0xff) shl 8) or
            ((bytes[offset + 2].toInt() and 0xff) shl 16) or
            ((bytes[offset + 3].toInt() and 0xff) shl 24)

    require(bytes.size >= 44 && matches(0, "RIFF") && matches(8, "WAVE")) {
        "Sound asset is not a RIFF/WAVE file"
    }

    var audioFormat = -1
    var channelCount = -1
    var sampleRate = -1
    var bitsPerSample = -1
    var dataOffset = -1
    var dataSize = -1
    var offset = 12

    while (offset + 8 <= bytes.size) {
        val chunkSize = littleEndianInt(offset + 4)
        require(chunkSize >= 0) { "Sound asset contains an invalid WAV chunk" }
        val chunkData = offset + 8
        val chunkEnd = chunkData.toLong() + chunkSize.toLong()
        require(chunkEnd <= bytes.size.toLong()) { "Sound asset contains a truncated WAV chunk" }

        when {
            matches(offset, "fmt ") -> {
                require(chunkSize >= 16) { "Sound asset has an incomplete format chunk" }
                audioFormat = littleEndianShort(chunkData)
                channelCount = littleEndianShort(chunkData + 2)
                sampleRate = littleEndianInt(chunkData + 4)
                bitsPerSample = littleEndianShort(chunkData + 14)
            }
            matches(offset, "data") -> {
                dataOffset = chunkData
                dataSize = chunkSize
            }
        }
        offset = chunkEnd.toInt() + (chunkSize and 1)
    }

    require(audioFormat == 1) { "Sound asset must use uncompressed PCM" }
    require(channelCount == 1) { "Sound asset must be mono" }
    require(sampleRate == SOUND_SAMPLE_RATE) {
        "Sound asset must use a $SOUND_SAMPLE_RATE Hz sample rate"
    }
    require(bitsPerSample == 16) { "Sound asset must use 16-bit samples" }
    require(dataOffset >= 0 && dataSize > 0 && dataSize % Short.SIZE_BYTES == 0) {
        "Sound asset has no complete PCM data"
    }

    return ShortArray(dataSize / Short.SIZE_BYTES) { index ->
        littleEndianShort(dataOffset + index * Short.SIZE_BYTES).toShort()
    }
}

private data class ThemeResources(
    val correct: Int,
    val wrong: Int,
    val complete: Int,
    val record: Int,
    val celebrationBurst: Int,
    val celebrationFestive: Int,
    val celebrationRain: Int,
    val celebrationCannons: Int,
    val celebrationFireworks: Int,
) {
    operator fun get(cue: SoundCue): Int = when (cue) {
        SoundCue.CORRECT -> correct
        SoundCue.WRONG -> wrong
        SoundCue.COMPLETE -> complete
        SoundCue.RECORD -> record
        SoundCue.CELEBRATION_BURST -> celebrationBurst
        SoundCue.CELEBRATION_FESTIVE -> celebrationFestive
        SoundCue.CELEBRATION_RAIN -> celebrationRain
        SoundCue.CELEBRATION_CANNONS -> celebrationCannons
        SoundCue.CELEBRATION_FIREWORKS -> celebrationFireworks
    }
}

private val signatureResources = ThemeResources(
    correct = R.raw.sfx_nazo_correct,
    wrong = R.raw.sfx_nazo_wrong,
    complete = R.raw.sfx_nazo_complete,
    record = R.raw.sfx_nazo_record,
    celebrationBurst = R.raw.sfx_nazo_celeb_burst,
    celebrationFestive = R.raw.sfx_nazo_celeb_festive,
    celebrationRain = R.raw.sfx_nazo_celeb_rain,
    celebrationCannons = R.raw.sfx_nazo_celeb_cannons,
    celebrationFireworks = R.raw.sfx_nazo_celeb_fireworks,
)

private val pixelResources = ThemeResources(
    correct = R.raw.sfx_pixel_correct,
    wrong = R.raw.sfx_pixel_wrong,
    complete = R.raw.sfx_pixel_complete,
    record = R.raw.sfx_pixel_record,
    celebrationBurst = R.raw.sfx_pixel_celeb_burst,
    celebrationFestive = R.raw.sfx_pixel_celeb_festive,
    celebrationRain = R.raw.sfx_pixel_celeb_rain,
    celebrationCannons = R.raw.sfx_pixel_celeb_cannons,
    celebrationFireworks = R.raw.sfx_pixel_celeb_fireworks,
)

private val softwoodResources = ThemeResources(
    correct = R.raw.sfx_softwood_correct,
    wrong = R.raw.sfx_softwood_wrong,
    complete = R.raw.sfx_softwood_complete,
    record = R.raw.sfx_softwood_record,
    celebrationBurst = R.raw.sfx_softwood_celeb_burst,
    celebrationFestive = R.raw.sfx_softwood_celeb_festive,
    celebrationRain = R.raw.sfx_softwood_celeb_rain,
    celebrationCannons = R.raw.sfx_softwood_celeb_cannons,
    celebrationFireworks = R.raw.sfx_softwood_celeb_fireworks,
)

private val prismResources = ThemeResources(
    correct = R.raw.sfx_prism_correct,
    wrong = R.raw.sfx_prism_wrong,
    complete = R.raw.sfx_prism_complete,
    record = R.raw.sfx_prism_record,
    celebrationBurst = R.raw.sfx_prism_celeb_burst,
    celebrationFestive = R.raw.sfx_prism_celeb_festive,
    celebrationRain = R.raw.sfx_prism_celeb_rain,
    celebrationCannons = R.raw.sfx_prism_celeb_cannons,
    celebrationFireworks = R.raw.sfx_prism_celeb_fireworks,
)

private fun resourcesFor(theme: SoundTheme): ThemeResources = when (theme) {
    SoundTheme.CHIME -> signatureResources
    SoundTheme.ARCADE -> pixelResources
    SoundTheme.MARIMBA -> softwoodResources
    SoundTheme.BELL -> prismResources
}

/**
 * Opt-in sound effects (Settings → Accessibility studio).
 *
 * Normal calls no-op unless sound is enabled. Picker previews intentionally
 * bypass that switch. WAV assets and static AudioTracks are prepared in the
 * background at process start, so the first answer or picker tap does not also
 * pay for resource decoding and native track setup. Playback completion follows
 * AudioTrack's actual head position rather than a wall-clock sleep; a cold
 * Android audio path therefore cannot make Nazo release the first track before
 * it is heard.
 */
object Sounds {

    private const val PREFS = "nazo_sound"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_THEME = "theme"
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

    /** Decoded PCM and native static tracks are both keyed by theme + cue. */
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
        if (enabled) prepareTheme(context.applicationContext, getTheme(context))
    }

    /** The selected style; [SoundTheme.DEFAULT] for anyone who never chose one. */
    fun getTheme(context: Context): SoundTheme =
        SoundTheme.fromId(
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_THEME, null)
        )

    fun setTheme(context: Context, theme: SoundTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme.id).apply()
        prepareTheme(context.applicationContext, theme)
    }

    /**
     * Starts once from [quiz.thaton3app.nazo.MainActivity]. Work stays off the
     * main thread and runs even when gameplay sound is disabled because the
     * Accessibility picker can always audition its styles.
     */
    fun warmUp(context: Context) {
        if (!warmUpStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        val selectedTheme = getTheme(appContext)
        prepareExecutor.execute {
            initialSoundWarmUpPlan(selectedTheme).forEach { item ->
                prepareClip(appContext, item.theme, item.cue)
            }
        }
    }

    /**
     * Audition cue for the Sound style picker. It uses the same authored cue as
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

    /** Compact six-attack rising success stinger. */
    fun correct(context: Context) = play(context, SoundCue.CORRECT)

    /** Gentle descending correction cue, also used for time-up. */
    fun wrong(context: Context) = play(context, SoundCue.WRONG)

    /** Restrained four-part game-complete flourish. */
    fun complete(context: Context) = play(context, SoundCue.COMPLETE)

    /** Longer rising record flourish that fires with the badge pop. */
    fun record(context: Context) = play(context, SoundCue.RECORD)

    /** Per-variant cue paired with each victory-confetti identity. */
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

    private fun prepareTheme(context: Context, theme: SoundTheme) {
        prepareExecutor.execute {
            SoundCue.values().forEach { cue -> prepareClip(context, theme, cue) }
        }
    }

    private fun play(
        context: Context,
        cue: SoundCue,
        isPreview: Boolean = false,
        themeOverride: SoundTheme? = null,
    ) {
        if (!shouldPlaySound(soundEnabled = isEnabled(context), isPreview = isPreview)) return
        val appContext = context.applicationContext
        val theme = themeOverride ?: getTheme(context)
        val previewRequestId = if (isPreview) latestPreviewRequestId.incrementAndGet() else null

        playbackExecutor.execute {
            if (!isCurrentSoundRequest(previewRequestId, latestPreviewRequestId.get())) {
                return@execute
            }
            runCatching {
                val cacheKey = cacheKey(theme, cue)
                val clip = preparedClips[cacheKey]
                    ?: prepareClip(appContext, theme, cue)
                    ?: return@runCatching
                playPreparedClip(cacheKey, clip, previewRequestId)
            }
        }
    }

    /**
     * Creates a fully written MODE_STATIC track. If warm-up and an unusually
     * early tap race, only one prepared clip wins and the duplicate is released.
     */
    private fun prepareClip(context: Context, theme: SoundTheme, cue: SoundCue): PreparedClip? {
        val key = cacheKey(theme, cue)
        preparedClips[key]?.let { return it }
        return runCatching {
            val pcm = pcmCache.computeIfAbsent(key) {
                val resourceId = resourcesFor(theme)[cue]
                context.resources.openRawResource(resourceId).use { stream ->
                    decodePcm16Wave(stream.readBytes())
                }
            }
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
                    .setSampleRate(SOUND_SAMPLE_RATE)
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
        val expectedMillis = clip.pcm.size * 1_000L / SOUND_SAMPLE_RATE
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
}
