package quiz.thaton3app.nazo.modes.guessing_game

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import java.nio.ByteBuffer
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import quiz.thaton3app.nazo.data.settings.AccessibilityPolicy
import quiz.thaton3app.nazo.data.settings.TimerAssist
import quiz.thaton3app.nazo.hints.HintEngine
import quiz.thaton3app.nazo.hints.HintPill
import quiz.thaton3app.nazo.hints.HintRevealPill
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.GuessProgressionTicket
import quiz.thaton3app.nazo.ui.components.GameplayAtmosphere
import quiz.thaton3app.nazo.ui.components.GameplayAtmosphereKind
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoQuitDialog
import quiz.thaton3app.nazo.ui.components.WavySpinner
import quiz.thaton3app.nazo.ui.components.isLandscape
import quiz.thaton3app.nazo.ui.components.rememberGameplayQuitPauseState
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.mode.mysteryRevealStage
import quiz.thaton3app.nazo.ui.theme.*
import quiz.thaton3app.nazo.vision.PortraitCrop

/** Fully-blurred at the start of the timer; 0 = fully sharp at the end. */
private const val MAX_BLUR = 28f

/**
 * The active guessing-game screen: a mystery image with an on-device reveal
 * running alongside the per-difficulty countdown (Easy 25s, Medium 20s,
 * Hard 15s, Otaku Master 10s), plus the difficulty's input mode (4 choices
 * on Easy/Medium, fuzzy auto-complete on Hard/Otaku Master). The image
 * starts partially obscured — the starting strength scales with difficulty
 * (50% / 60% / 80% / 100%) — and sharpens as the timer runs out. The
 * obscuration is a blur by default, or a pixelated mosaic when the
 * Appearance settings say so. One shot per round — a correct answer scores
 * with a time bonus, a wrong answer or a timer at 0 reveals the answer; all
 * rounds are always played, then the results screen.
 *
 * All game state lives in the host (NazoApp); this screen is purely reactive
 * to [GuessPhase].
 */
@Composable
internal fun GuessingPlayScreen(
    topic: String,
    difficultyLabel: String,
    round: Int,
    progressionTicket: GuessProgressionTicket,
    roundDeadlineMs: Long,
    totalRounds: Int,
    score: Int,
    phase: GuessPhase,
    roundResult: GuessRoundResult?,
    timerAssist: TimerAssist = TimerAssist.STANDARD,
    revealStyle: String = "pixel",
    // Appearance → Guessing Game: retained for the future crop path.
    autoCrop: Boolean = true,
    onRetryRound: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuit: () -> Unit,
    onRoundTimerStarted: (deadlineMs: Long) -> Unit,
    onTimerResumed: (pausedMillis: Long) -> Unit,
    onRoundComplete: (correct: Boolean, answerText: String?, remainingMs: Long) -> Unit,
    onNextRound: (GuessProgressionTicket) -> Unit,
) {
    val context = LocalContext.current
    val reduceMotion = rememberSystemReduceMotion()
    val durationMs = AccessibilityPolicy.millis(
        GuessScoring.durationMsFor(difficultyLabel),
        timerAssist,
    )
    val startFraction = GuessScoring.specFor(difficultyLabel).startEffectFraction

    val payload: GuessPayload? = (phase as? GuessPhase.Playing)?.payload
    val imageUrl: String? = (phase as? GuessPhase.Playing)?.imageUrl

    var submitted by remember { mutableStateOf<String?>(null) }
    var timedOut by remember { mutableStateOf(false) }
    var imageReady by remember { mutableStateOf(false) }
    var imageFetchFailed by remember { mutableStateOf(false) }
    // One software bitmap is the single source of truth for both reveal paths.
    var remainingMs by remember { mutableLongStateOf(durationMs) }
    val quitPauseState = rememberGameplayQuitPauseState()
    var mysteryBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val imageLoader = remember { ImageLoader(context) }

    // Reset synchronously on a round identity change so no previous-round image
    // or reveal state can leak into the first frame of the new round.
    var stateForPhase by remember { mutableStateOf<Any?>(null) }
    if (stateForPhase !== phase) {
        stateForPhase = phase
        submitted = null
        timedOut = false
        remainingMs = if (roundDeadlineMs > 0L) {
            (roundDeadlineMs - SystemClock.elapsedRealtime()).coerceIn(0L, durationMs)
        } else {
            durationMs
        }
        imageFetchFailed = false
        imageReady = false
        mysteryBitmap = null
    }

    var hintsLeft by remember { mutableStateOf(HintEngine.guessSupply(totalRounds)) }
    var hintLetters by remember(round) { mutableStateOf(0) }

    val revealed = submitted != null || timedOut || roundResult != null
    val timerFrac = remember(durationMs) {
        { if (durationMs > 0) (remainingMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f }
    }
    val displaySeconds by remember(durationMs) {
        derivedStateOf { ((remainingMs + 999) / 1000).toInt() }
    }

    // Decode ONCE, through Coil, into a software bitmap.
    //
    // This keeps the exact path that finally produced clean colour: Coil owns
    // the download and decode, and this app never re-encodes or rewrites the
    // pixels. The reveal effects below are applied OVER this bitmap at draw
    // time, never baked into it.
    //
    // allowHardware(false) is required: the reveal draws the image inside a
    // layer, and GPU-resident hardware bitmaps can render with wrong colour in
    // that situation. A software ARGB_8888 buffer is predictable.
    LaunchedEffect(phase) {
        if (imageUrl == null) {
            imageFetchFailed = true
            imageReady = true
            return@LaunchedEffect
        }
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                withTimeout(20_000L) {
                    // Reuse the bytes the URL search verified / the next-round
                    // prefetch downloaded (GuessImageFetcher's one-slot cache)
                    // so the image is downloaded once, not once here and once
                    // again by the prefetch. On a cache miss or download
                    // failure this falls back to the plain URL request —
                    // exactly the historical behaviour.
                    val prefetched = GuessImageFetcher.fetchImageBytes(imageUrl)
                    val request = ImageRequest.Builder(context)
                        // A ByteBuffer decodes through the same
                        // SourceResult -> BitmapFactoryDecoder path as a URL
                        // request (Coil 2.7), so pixels, colour and EXIF
                        // handling are identical to before.
                        .data(prefetched?.let { ByteBuffer.wrap(it) } ?: imageUrl)
                        .allowHardware(false)
                        .allowRgb565(false)
                        .crossfade(false)
                        .build()
                    val result = imageLoader.execute(request)
                    ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                }
            }.getOrNull()
        }
        // Optional reframe (Appearance → Guessing Game). This crops the decoded
        // bitmap in memory — it does NOT re-encode it, which is what the old
        // byte-level PortraitCrop round trip did. The pixels that survive the
        // crop are the exact pixels Coil decoded.
        mysteryBitmap = if (autoCrop && decoded != null) {
            withContext(Dispatchers.Default) { PortraitCrop.reframe(decoded) }
        } else {
            decoded
        }
        imageFetchFailed = mysteryBitmap == null
        imageReady = true
    }

    // Lifecycle-safe countdown, driven by the frame clock (monotonic, drift-free).
    // The loop stops as soon as the player answers or the timer reaches zero.
    LaunchedEffect(imageReady, payload) {
        if (!imageReady || payload == null) return@LaunchedEffect
        // If the image became ready behind an open confirmation, begin only
        // after the player chooses Stay; time before the round was visible must
        // not be charged to the reveal countdown.
        while (quitPauseState.timerPaused) delay(50)
        val deadline = roundDeadlineMs.takeIf { it > 0L }
            ?: (SystemClock.elapsedRealtime() + durationMs).also(onRoundTimerStarted)
        val pauseMillisAtStart = quitPauseState.accumulatedPauseMillis
        var lastTickSecond = -1
        var done = false
        while (!done) {
            if (submitted != null || timedOut) break
            if (quitPauseState.timerPaused) {
                delay(50)
                continue
            }
            withFrameNanos {
                val pausedSinceStart = (
                    quitPauseState.accumulatedPauseMillis - pauseMillisAtStart
                ).coerceAtLeast(0L)
                val remaining = (
                    deadline + pausedSinceStart - SystemClock.elapsedRealtime()
                ).coerceAtLeast(0L)
                remainingMs = remaining
                val sec = ((remaining + 999) / 1000).toInt()
                if (sec != lastTickSecond) {
                    lastTickSecond = sec
                    when (sec) {
                        5 -> Haptics.tick(context, 30)
                        4 -> Haptics.tick(context, 36)
                        3 -> Haptics.tick(context, 47)
                        2 -> Haptics.tick(context, 66)
                        1 -> Haptics.tick(context, 85)
                        else -> Unit
                    }
                }
                if (remaining <= 0L) {
                    Haptics.timeUp(context)
                    Sounds.wrong(context)
                    timedOut = true
                    onRoundComplete(false, null, 0L)
                    done = true
                }
            }
        }
    }

    fun submitAnswer(answer: String) {
        if (payload == null || revealed) return
        val correct = payload.isCorrect(answer)
        if (correct) {
            Haptics.light(context)
            Sounds.correct(context)
        } else {
            Haptics.doubleLight(context)
            Sounds.wrong(context)
        }
        submitted = answer
        onRoundComplete(correct, answer, remainingMs)
    }

    BackHandler(enabled = !quitPauseState.timerPaused) {
        quitPauseState.requestQuit()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Reading scrim: gameplay is a reading surface, so the app-wide
            // ambient particles are dimmed to a whisper behind it instead of
            // passing under the question/answer text.
            .background(NazoBackground.copy(alpha = 0.9f))
    ) {
        GameplayAtmosphere(
            kind = GameplayAtmosphereKind.Guessing,
            motionAllowed = !reduceMotion &&
                phase is GuessPhase.Playing &&
                !quitPauseState.timerPaused,
        )
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val closeInteraction = remember { MutableInteractionSource() }
                    val closeShape = rememberNazoPillCornerMorphShape(
                        interactionSource = closeInteraction,
                        pressedCornerPercent = 28f,
                    )
                    IconButton(
                        onClick = {
                            Haptics.light(context)
                            quitPauseState.requestQuit()
                        },
                        interactionSource = closeInteraction,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(closeShape)
                            .background(NazoSurface, closeShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = NazoTextSecondary)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            // Orientation first, same hierarchy as the quiz:
                            // which round am I on.
                            text = "Round $round of $totalRounds",
                            style = MaterialTheme.typography.titleMedium,
                            color = NazoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Guessing Game • $difficultyLabel",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NazoTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(NazoBadge)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$score pts",
                            color = NazoPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (payload != null && !revealed) {
                        Spacer(Modifier.width(12.dp))
                        TimerCircle(seconds = displaySeconds)
                    }
                }

                if (payload != null) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = timerFrac,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (displaySeconds <= 5) NazoError else NazoPrimary,
                        trackColor = NazoSurface
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = NazoPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "MYSTERY REVEAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = NazoPrimary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        AnimatedContent(
                            targetState = mysteryRevealStage(timerFrac(), revealed),
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                            label = "mysteryRevealStage",
                        ) { stage ->
                            Text(
                                text = stage.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = NazoTextSecondary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            when (phase) {
                // Preparing and Error share one animated container so the swap
                // is a deliberate cross-fade rather than an instant replacement
                // — the same treatment the quiz's generation card gets.
                //
                // Keyed on the phase CLASS: an Error whose message changes must
                // not restart the transition, and Preparing advancing a round
                // must not either.
                is GuessPhase.Preparing, is GuessPhase.Error -> Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = phase is GuessPhase.Error,
                        transitionSpec = {
                            (fadeIn(tween(220, delayMillis = 160)) +
                                scaleIn(tween(220, delayMillis = 160), initialScale = 0.96f)) togetherWith
                                fadeOut(tween(160)) using
                                SizeTransform(clip = false) { _, _ -> tween(280) }
                        },
                        label = "guessPrepareState",
                    ) { isError ->
                        if (isError) {
                            ErrorCard(
                                message = (phase as? GuessPhase.Error)?.message.orEmpty(),
                                onRetry = onRetryRound,
                                onOpenSettings = onOpenSettings,
                                onQuit = onQuit,
                            )
                        } else {
                            PreparingCard(
                                round = (phase as? GuessPhase.Preparing)?.round ?: round,
                                totalRounds = totalRounds,
                                topic = topic,
                                onCancel = onQuit,
                            )
                        }
                    }
                }

                is GuessPhase.Playing -> GuessPlayBody(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 20.dp)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp),
                    image = {
                        key(phase) {
                            MysteryImageCard(
                                imageUrl = phase.imageUrl,
                                imageReady = imageReady,
                                imageFetchFailed = imageFetchFailed,
                                query = phase.payload.imageQuery.ifBlank { topic },
                                progress = timerFrac,
                                revealed = revealed,
                                revealStyle = revealStyle,
                                startFraction = startFraction,
                                mysteryBitmap = mysteryBitmap,
                                motionAllowed = !reduceMotion,
                            )
                        }
                    },
                    answer = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimatedVisibility(
                                visible = hintLetters > 0,
                                enter = expandHorizontally(tween(280)) + fadeIn(tween(280)),
                                exit = shrinkHorizontally(tween(200)) + fadeOut(tween(160)),
                            ) {
                                HintRevealPill(
                                    text = HintEngine.maskedReveal(phase.payload.targetEntity, hintLetters),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            HintPill(
                                remaining = hintsLeft,
                                enabled = hintsLeft > 0 && !revealed,
                                onClick = {
                                    Haptics.light(context)
                                    hintsLeft--
                                    hintLetters += HintEngine.GUESS_LETTERS_PER_HINT
                                },
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        when (GuessScoring.specFor(difficultyLabel).inputMode) {
                            GuessInputMode.CHOICE -> ChoiceInput(
                                payload = phase.payload,
                                revealed = revealed,
                                submitted = submitted,
                                onSubmit = { answer -> submitAnswer(answer) },
                            )
                            GuessInputMode.AUTOCOMPLETE -> AutocompleteInput(
                                payload = phase.payload,
                                revealed = revealed,
                                onSubmit = { answer -> submitAnswer(answer) },
                            )
                        }
                        if (roundResult != null) {
                            Spacer(Modifier.height(16.dp))
                            RevealCard(
                                result = roundResult,
                                totalRounds = totalRounds,
                                onNext = { onNextRound(progressionTicket) },
                            )
                        }
                    },
                )

                GuessPhase.Idle -> Box(Modifier.weight(1f))
            }
        }

        NazoQuitDialog(
            visible = quitPauseState.dialogVisible,
            title = "Quit guessing game?",
            message = "Your score in this game will be lost.",
            onStay = { onTimerResumed(quitPauseState.stay()) },
            onHideForQuit = { quitPauseState.hideForQuit() },
            onQuit = onQuit,
        )
    }
}

@Composable
private fun TimerCircle(seconds: Int) {
    val timerColor by animateColorAsState(
        targetValue = if (seconds <= 5) NazoError else NazoPrimary,
        animationSpec = tween(400),
        label = "guessTimerColor"
    )
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            // Same urgency treatment as the quiz timer: the tinted disc is
            // what the eye finds in the badge row at a glance.
            .background(
                animateColorAsState(
                    targetValue = if (seconds <= 5) NazoErrorBg else NazoSurface,
                    animationSpec = tween(400),
                    label = "guessTimerBg",
                ).value
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = seconds,
            transitionSpec = {
                if (targetState < initialState) {
                    (slideInVertically { height -> height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> -height } + fadeOut())
                } else {
                    (slideInVertically { height -> -height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> height } + fadeOut())
                }.using(SizeTransform(clip = false))
            },
            label = "guessTimerAnimation"
        ) { sec ->
            Text(
                text = sec.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = timerColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun GuessPlayBody(
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit,
    answer: @Composable () -> Unit,
) {
    if (!isLandscape()) {
        Column(modifier = modifier.verticalScroll(rememberScrollState())) {
            image()
            Spacer(Modifier.height(20.dp))
            answer()
        }
        return
    }

    Row(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            image()
        }
        Spacer(Modifier.width(20.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            answer()
        }
    }
}

/**
 * Draws the one software bitmap decoded by the round-level Coil request.
 * Blur, pixelation, and the loading-to-image materialization are draw-only;
 * none of them download, decode, re-encode, recycle, or mutate source pixels.
 */
@Composable
private fun MysteryImageCard(
    imageUrl: String?,
    imageReady: Boolean,
    imageFetchFailed: Boolean,
    query: String,
    progress: () -> Float,
    revealed: Boolean,
    revealStyle: String,
    startFraction: Float,
    mysteryBitmap: Bitmap?,
    motionAllowed: Boolean,
) {
    val materializationProgress = remember(imageUrl) { Animatable(0f) }
    LaunchedEffect(imageUrl, imageReady, mysteryBitmap, motionAllowed, revealed) {
        when {
            !imageReady || mysteryBitmap == null -> materializationProgress.snapTo(0f)
            !motionAllowed || revealed -> materializationProgress.snapTo(1f)
            materializationProgress.value < 1f -> materializationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = guessImageMaterializationDurationMillis(motionAllowed = true),
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }
    val visibleMaterializationProgress = if (!motionAllowed || revealed) {
        1f
    } else {
        materializationProgress.value
    }

    val renderer = remember(revealStyle) {
        BlurRevealCompatibility.renderer(revealStyle, Build.VERSION.SDK_INT)
    }
    val usePixels = renderer == BlurRevealCompatibility.Renderer.PIXEL_STYLE && mysteryBitmap != null
    val useNativeBlur = renderer == BlurRevealCompatibility.Renderer.NATIVE_BLUR
    val useCompatibilityBlur = renderer == BlurRevealCompatibility.Renderer.COMPATIBILITY_BLUR

    // Blur reveal: full strength at the start of the timer, easing to sharp.
    // Skipped entirely in pixel mode and once the round is decided.
    val blurTarget by remember(usePixels, revealed, startFraction, progress) {
        derivedStateOf {
            if (usePixels || revealed) 0 else (progress() * MAX_BLUR * startFraction).toInt()
        }
    }
    val blurRadiusDp by animateIntAsState(
        targetValue = blurTarget,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "mysteryBlur",
    )

    // Pixel reveal. Deliberately NOT gated on usePixels: the card composes
    // during the fetch, before the bitmap exists, and animateFloatAsState
    // captures its initial value from that first composition. Gating it made
    // the initial value 0 (sharp), so the image appeared unobscured for a frame
    // and then eased INTO pixelation — leaking the answer. Ungated, the effect
    // is already at full strength when the pixels first render.
    val pixelSteps = (PIXEL_LEVELS.size - 1).toFloat()
    val pixelTarget by remember(revealed, startFraction, progress) {
        derivedStateOf {
            val raw = if (revealed) 0f else progress() * startFraction
            (raw * pixelSteps).roundToInt() / pixelSteps
        }
    }
    val pixelEffect by animateFloatAsState(
        targetValue = pixelTarget,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "mysteryPixel",
    )

    val blurRadius = blurRadiusDp.dp
    val revealScale = if (usePixels) {
        1f + 0.12f * (pixelEffect / startFraction)
    } else {
        1f + 0.12f * blurRadiusDp / MAX_BLUR
    }
    val levelIndex = (pixelEffect * (PIXEL_LEVELS.size - 1)).roundToInt()
    val compatibilityBlurCell = BlurRevealCompatibility.compatibilityCellSize(
        blurRadius = blurRadiusDp,
        maximumBlurRadius = MAX_BLUR.toInt(),
    )

    val cardHeight = if (isLandscape()) {
        (LocalConfiguration.current.screenHeightDp * 0.62f).dp.coerceAtMost(300.dp)
    } else {
        300.dp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .clip(RoundedCornerShape(28.dp))
            .background(NazoSurfaceVariant)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
    ) {
        if (!imageReady) {
            ImageFetchingIndicator()
        } else if (imageFetchFailed || mysteryBitmap == null) {
            GuessImagePlaceholder(query = query.ifBlank { "Mystery image" })
        } else {
            // The reveal is applied OVER the bitmap, never into it. Android 12+
            // uses the native blur draw effect; Android 8-11 smoothly upscale a
            // downsampled copy because RenderEffect blur is unavailable there.
            // Pixel mode keeps its hard nearest-neighbour blocks. The decoded
            // source pixels are read-only in every path.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(revealScale)
                    .then(
                        if (useNativeBlur) {
                            Modifier.blur(
                                radius = blurRadius,
                                edgeTreatment = BlurredEdgeTreatment(RoundedCornerShape(28.dp)),
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                PixelatedImage(
                    bitmap = mysteryBitmap,
                    cellSize = when {
                        usePixels -> PIXEL_LEVELS[levelIndex]
                        useCompatibilityBlur -> compatibilityBlurCell
                        else -> 1
                    },
                    smoothUpscale = useCompatibilityBlur,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Keep the proven download, software decode, crop and blur/pixel
            // draw path untouched. Materialization is only a temporary veil
            // painted above the already-obscured bitmap; it never reads,
            // rewrites, rescales, re-encodes or recycles source pixels.
            GuessImageMaterializationOverlay(
                progress = visibleMaterializationProgress,
            )
        }
        // The round badge used to sit here (top-start); the header line now
        // carries the round, and the card's whole area belongs to the mystery
        // image. The source badge (bottom-start) stays — it names the image
        // host, never the character.
        imageUrl?.let { u ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = runCatching {
                        val host = java.net.URL(u).host.removePrefix("www.")
                        val ext = u.substringBefore('?').substringAfterLast('.', "?")
                            .take(5)
                        "$host · .$ext"
                    }.getOrDefault("source?"),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun GuessImageMaterializationOverlay(progress: Float) {
    val state = guessImageMaterializationState(progress)
    if (state.progress >= 1f) return

    Canvas(Modifier.fillMaxSize()) {
        val bandHeight = size.height / GuessImageMaterializationBandCount
        repeat(GuessImageMaterializationBandCount) { index ->
            val bandAlpha = guessImageMaterializationBandAlpha(
                progress = state.progress,
                bandIndex = index,
            )
            if (bandAlpha > 0f) {
                drawRect(
                    color = NazoSurfaceVariant.copy(alpha = bandAlpha),
                    topLeft = Offset(0f, index * bandHeight),
                    size = Size(size.width, bandHeight + 1f),
                )
            }
        }

        if (state.sweepAlpha > 0f) {
            val sweepCenter = size.height * state.sweepPositionFraction
            val sweepHalfHeight = 26.dp.toPx()
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        NazoPrimary.copy(alpha = state.sweepAlpha),
                        Color.Transparent,
                    ),
                    startY = sweepCenter - sweepHalfHeight,
                    endY = sweepCenter + sweepHalfHeight,
                ),
                topLeft = Offset(0f, sweepCenter - sweepHalfHeight),
                size = Size(size.width, sweepHalfHeight * 2f),
            )
        }
    }
}

@Composable
private fun ImageFetchingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WavySpinner(color = NazoPrimary, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Fetching image…",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
        }
    }
}

@Composable
private fun GuessImagePlaceholder(query: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(listOf(NazoDarkCard, NazoDarkCardAccent))
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            Text(
                text = "謎",
                color = NazoOnDarkCard,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 64.sp),
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = query,
                color = NazoOnDarkCardMuted,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "MYSTERY IMAGE",
                color = NazoOnDarkCardMuted.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
        }
    }
}

@Composable
private fun ChoiceInput(
    payload: GuessPayload,
    revealed: Boolean,
    submitted: String?,
    onSubmit: (String) -> Unit,
) {
    val labels = listOf("A", "B", "C", "D")
    val options = remember(payload) { payload.choiceOptions.shuffled() }
    options.forEachIndexed { index, optionText ->
        val isThisSelected = submitted == optionText
        val isThisCorrect = payload.isCorrect(optionText)

        val bgColor by animateColorAsState(
            targetValue = when {
                !revealed -> NazoSurfaceVariant
                isThisCorrect -> NazoSuccessBg
                isThisSelected -> NazoErrorBg
                else -> NazoSurfaceVariant
            },
            animationSpec = tween(220),
            label = "choiceBg"
        )
        val borderColor by animateColorAsState(
            targetValue = when {
                !revealed -> Color.Transparent
                isThisCorrect -> NazoSuccess
                isThisSelected -> NazoError
                else -> Color.Transparent
            },
            animationSpec = tween(220),
            label = "choiceBorder"
        )
        val interactionSource = remember(optionText) { MutableInteractionSource() }
        val shape = rememberNazoPillCornerMorphShape(
            interactionSource = interactionSource,
            enabled = !revealed,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(shape)
                .background(bgColor, shape)
                .border(1.dp, borderColor, shape)
                .clickable(
                    enabled = !revealed,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                ) { onSubmit(optionText) }
                .padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val circleColor = animateColorAsState(
                targetValue = when {
                    !revealed -> NazoBackground
                    isThisCorrect -> NazoSuccess
                    isThisSelected -> NazoError
                    else -> NazoBackground
                },
                animationSpec = tween(220),
                label = "choiceCircle"
            ).value
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labels[index],
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (revealed && (isThisCorrect || isThisSelected)) Color.White else NazoTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyLarge,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AutocompleteInput(
    payload: GuessPayload,
    revealed: Boolean,
    onSubmit: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var typed by remember { mutableStateOf("") }
    val suggestions = remember(typed, payload) { FuzzyMatch.topMatches(typed, payload.suggestionPool, 6) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NazoSurface)
            .padding(18.dp)
    ) {
        SectionLabelGuess("TYPE THE NAME")
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(NazoSurfaceVariant)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = NazoTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (typed.isEmpty()) {
                    Text(
                        text = "Type a name from the topic…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = NazoTextPlaceholder,
                    )
                }
                BasicTextField(
                    value = typed,
                    onValueChange = { if (!revealed) typed = it },
                    enabled = !revealed,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (!revealed && typed.isNotBlank()) {
                                focusManager.clearFocus()
                                onSubmit(typed)
                            }
                        },
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (typed.isNotEmpty() && !revealed) {
                val clearInteraction = remember { MutableInteractionSource() }
                val clearShape = rememberNazoPillCornerMorphShape(
                    interactionSource = clearInteraction,
                    pressedCornerPercent = 28f,
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(clearShape)
                        .background(NazoTextSecondary.copy(alpha = 0.2f), clearShape)
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = LocalIndication.current,
                        ) { typed = "" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = NazoTextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        if (!revealed) {
            Spacer(Modifier.height(14.dp))
            suggestions.forEach { suggestion ->
                val suggestionInteraction = remember(suggestion) { MutableInteractionSource() }
                val suggestionShape = rememberNazoRoundedCornerMorphShape(
                    interactionSource = suggestionInteraction,
                    restingCorner = 10.dp,
                    pressedCorner = 4.dp,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(suggestionShape)
                        .clickable(
                            interactionSource = suggestionInteraction,
                            indication = LocalIndication.current,
                        ) {
                            focusManager.clearFocus()
                            onSubmit(suggestion)
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = NazoPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            val canSubmit = typed.isNotBlank()
            val submitInteraction = remember { MutableInteractionSource() }
            val submitShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = submitInteraction,
                restingCorner = 14.dp,
                pressedCorner = 7.dp,
                enabled = canSubmit,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(submitShape)
                    .background(
                        color = if (canSubmit) NazoPrimary else NazoPillUnselected,
                        shape = submitShape,
                    )
                    .then(
                        if (canSubmit) Modifier.clickable(
                            interactionSource = submitInteraction,
                            indication = LocalIndication.current,
                        ) {
                            focusManager.clearFocus()
                            onSubmit(typed)
                        } else Modifier
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Submit Answer",
                    color = if (canSubmit) NazoOnPrimary else NazoTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RevealCard(
    result: GuessRoundResult,
    totalRounds: Int,
    onNext: () -> Unit,
) {
    val context = LocalContext.current
    val isSuccess = result.correct
    AnimatedVisibility(
        visible = true,
        enter = expandVertically(tween(350)) + fadeIn(tween(350)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(NazoSurface)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isSuccess) NazoSuccess else NazoError),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSuccess) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isSuccess) "Correct!" else "Missed!",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isSuccess) NazoSuccess else NazoError,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isSuccess) {
                            "${(result.remainingFraction * 100).toInt()}% time left — +${result.points} pts"
                        } else {
                            result.answerText?.let { "You answered \"$it\"" } ?: "Time's up!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextSecondary
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "It was",
                style = MaterialTheme.typography.labelSmall,
                color = NazoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = result.target,
                style = MaterialTheme.typography.headlineSmall,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (result.aliases.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "also known as: ${result.aliases.joinToString(" • ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NazoTextSecondary
                )
            }
            Spacer(Modifier.height(20.dp))
            val nextInteraction = remember { MutableInteractionSource() }
            val nextShape = rememberNazoPillCornerMorphShape(nextInteraction)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(nextShape)
                    .background(NazoPrimary, nextShape)
                    .clickable(
                        interactionSource = nextInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.light(context)
                        onNext()
                    }
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (result.round < totalRounds) "Next Round" else "See Results",
                    color = NazoOnPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NazoOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PreparingCard(round: Int, totalRounds: Int, topic: String, onCancel: () -> Unit) {
    val landscape = isLandscape()
    val infiniteTransition = rememberInfiniteTransition(label = "guessPreparing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "guessPreparingScale"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(NazoSurface)
            .border(1.5.dp, NazoTextSecondary.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
            .padding(if (landscape) 20.dp else 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(if (landscape) 60.dp else 88.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .background(NazoPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "謎",
                    color = NazoOnPrimary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(if (landscape) 10.dp else 18.dp))
            Text(
                text = "Round $round of $totalRounds",
                color = NazoTextPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (topic.isBlank()) "Summoning your mystery image…" else "Summoning your mystery image from \"$topic\"…",
                color = NazoTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(if (landscape) 12.dp else 20.dp))
            WavySpinner(color = NazoPrimary, modifier = Modifier.size(if (landscape) 32.dp else 44.dp))
            Spacer(Modifier.height(if (landscape) 14.dp else 24.dp))
            CancelTextButton(label = "Cancel", onClick = onCancel)
        }
    }
}

@Composable
private fun CancelTextButton(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(Color.Transparent, shape)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.25f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ErrorCard(
    message: String,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuit: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(NazoSurface)
            .border(1.5.dp, NazoTextSecondary.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
            .padding(28.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(NazoError),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Guessing Game unavailable",
                color = NazoError,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = message,
                color = NazoTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            GuessPrimaryButton(label = "Try again", onClick = onRetry)
            Spacer(Modifier.height(10.dp))
            GuessOutlineButton(label = "Open settings", onClick = onOpenSettings)
            Spacer(Modifier.height(10.dp))
            GuessTextButton(label = "Quit to home", onClick = onQuit)
        }
    }
}

@Composable
private fun SectionLabelGuess(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NazoTextSecondary,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun GuessPrimaryButton(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(NazoPrimary, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = NazoOnPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun GuessOutlineButton(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .border(1.5.dp, NazoPrimary, shape)
            .background(Color.Transparent, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = NazoPrimary,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun GuessTextButton(label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoRoundedCornerMorphShape(
        interactionSource = interactionSource,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(Color.Transparent, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}
