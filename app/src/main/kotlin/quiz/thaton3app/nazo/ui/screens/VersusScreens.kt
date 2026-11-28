package quiz.thaton3app.nazo.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.settings.ThemePreferences
import quiz.thaton3app.nazo.sound.Sounds
import quiz.thaton3app.nazo.ui.components.CelebrationOverlay
import quiz.thaton3app.nazo.ui.components.Haptics
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.ShareResultButton
import quiz.thaton3app.nazo.ui.components.ShareResultCardContent
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

// ---------------------------------------------------------------------------
// Versus (pass & play): two players answer the SAME questions on one phone.
// Player 1 plays the whole quiz, the handoff screen asks for the phone to be
// passed, Player 2 plays the same set (options re-shuffled), and the results
// screen shows the head-to-head. Party mode: nothing is written to stats or
// records, so guest answers never pollute the owner's numbers.
// ---------------------------------------------------------------------------

internal const val VersusHandoffWipeDurationMs = 760

internal data class VersusHandoffVisualState(
    val playerOneEmphasis: Float,
    val playerTwoEmphasis: Float,
    val wipeBoundaryFraction: Float,
    val arrowOffsetFraction: Float,
)

internal fun versusHandoffVisualState(progress: Float): VersusHandoffVisualState {
    val settled = progress.coerceIn(0f, 1f)
    return VersusHandoffVisualState(
        playerOneEmphasis = 1f - 0.72f * settled,
        playerTwoEmphasis = 0.28f + 0.72f * settled,
        wipeBoundaryFraction = 1.10f - 1.20f * settled,
        arrowOffsetFraction = settled * 2f - 1f,
    )
}

internal fun versusHandoffWipeDurationMillis(motionAllowed: Boolean): Int =
    if (motionAllowed) VersusHandoffWipeDurationMs else 0

/** Interstitial between the two turns: "pass the phone to Player 2". */
@Composable
fun VersusHandoffScreen(
    p1Score: Int,
    totalQuestions: Int,
    onPlayer2Ready: () -> Unit,
) {
    val context = LocalContext.current
    val reduceMotion = rememberSystemReduceMotion()
    var wipeCompleted by rememberSaveable { mutableStateOf(reduceMotion) }
    val wipeProgress = remember {
        Animatable(if (reduceMotion || wipeCompleted) 1f else 0f)
    }
    LaunchedEffect(reduceMotion, wipeCompleted) {
        if (reduceMotion || wipeCompleted) {
            wipeProgress.snapTo(1f)
            wipeCompleted = true
        } else {
            wipeProgress.snapTo(0f)
            wipeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = versusHandoffWipeDurationMillis(motionAllowed = true),
                    easing = FastOutSlowInEasing,
                ),
            )
            wipeCompleted = true
        }
    }
    val handoffState = versusHandoffVisualState(wipeProgress.value)
    val playerOneColor = NazoTextSecondary
    val playerTwoColor = NazoPrimary

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Reading scrim, same as the quiz screen: the pass-the-phone
            // instructions are a reading surface over the ambient layer.
            .background(NazoBackground.copy(alpha = 0.9f)),
    ) {
        VersusHandoffWipe(
            state = handoffState,
            playerOneColor = playerOneColor,
            playerTwoColor = playerTwoColor,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "HEAD-TO-HEAD • TURN 2",
                    style = MaterialTheme.typography.labelSmall,
                    color = playerTwoColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(12.dp))
                VersusHandoffRail(
                    state = handoffState,
                    playerOneColor = playerOneColor,
                    playerTwoColor = playerTwoColor,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Player 1 is done!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    // P1's score stays SECRET until the end — no pressure hints.
                    text = "Pass the phone to Player 2.\nSame $totalQuestions questions, shuffled answers.\nPlayer 1's score stays secret until the end!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = NazoTextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(36.dp))
                val readyInteraction = remember { MutableInteractionSource() }
                val readyShape = rememberNazoPillCornerMorphShape(readyInteraction)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(readyShape)
                        .background(playerTwoColor, readyShape)
                        .clickable(
                            interactionSource = readyInteraction,
                            indication = LocalIndication.current,
                        ) {
                            Haptics.light(context)
                            onPlayer2Ready()
                        },
                ) {
                    Icon(
                        Icons.Filled.Groups,
                        contentDescription = null,
                        tint = NazoOnPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "I'm Player 2 — Let's go!",
                        color = NazoOnPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun VersusHandoffWipe(
    state: VersusHandoffVisualState,
    playerOneColor: Color,
    playerTwoColor: Color,
) {
    Canvas(Modifier.fillMaxSize()) {
        val p1Alpha = 0.015f + state.playerOneEmphasis * 0.035f
        drawRect(playerOneColor.copy(alpha = p1Alpha))

        val boundaryTop = size.width * state.wipeBoundaryFraction
        val diagonal = size.width * 0.12f
        val playerTwoField = Path().apply {
            moveTo(boundaryTop, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(boundaryTop - diagonal, size.height)
            close()
        }
        drawPath(
            path = playerTwoField,
            color = playerTwoColor.copy(alpha = 0.025f + state.playerTwoEmphasis * 0.045f),
        )

        val bandWidth = 18.dp.toPx()
        val directionBand = Path().apply {
            moveTo(boundaryTop - bandWidth, 0f)
            lineTo(boundaryTop + bandWidth, 0f)
            lineTo(boundaryTop - diagonal + bandWidth, size.height)
            lineTo(boundaryTop - diagonal - bandWidth, size.height)
            close()
        }
        drawPath(
            path = directionBand,
            color = lerp(playerOneColor, playerTwoColor, state.playerTwoEmphasis)
                .copy(alpha = 0.08f * state.playerTwoEmphasis),
        )
    }
}

@Composable
private fun VersusHandoffRail(
    state: VersusHandoffVisualState,
    playerOneColor: Color,
    playerTwoColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(NazoSurface)
            .border(1.dp, NazoPrimary.copy(alpha = 0.24f), RoundedCornerShape(24.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HandoffPlayerCard(
            label = "P1",
            status = "LOCKED IN",
            accent = playerOneColor,
            emphasis = state.playerOneEmphasis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(playerTwoColor.copy(alpha = 0.08f + 0.10f * state.playerTwoEmphasis)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Pass from Player 1 to Player 2",
                tint = lerp(playerOneColor, playerTwoColor, state.playerTwoEmphasis),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        translationX = state.arrowOffsetFraction * 5.dp.toPx()
                    },
            )
        }
        HandoffPlayerCard(
            label = "P2",
            status = "UP NEXT",
            accent = playerTwoColor,
            emphasis = state.playerTwoEmphasis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HandoffPlayerCard(
    label: String,
    status: String,
    accent: Color,
    emphasis: Float,
    modifier: Modifier = Modifier,
) {
    val strength = emphasis.coerceIn(0f, 1f)
    val cardFill = accent
        .copy(alpha = 0.04f + 0.10f * strength)
        .compositeOver(NazoSurface)
    Column(
        modifier = modifier
            .graphicsLayer {
                val cardScale = 0.97f + 0.03f * strength
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(cardFill)
            .border(
                1.dp,
                accent.copy(alpha = 0.12f + 0.40f * strength),
                RoundedCornerShape(16.dp),
            )
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = lerp(NazoTextSecondary, accent, strength),
            fontWeight = FontWeight.Black,
        )
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = lerp(NazoTextSecondary, accent, strength),
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
    }
}

/** Head-to-head results: winner banner + both scores side by side. */
@Composable
fun VersusResultsScreen(
    p1Score: Int,
    p2Score: Int,
    totalQuestions: Int,
    topic: String,
    difficulty: String,
    onPlayAgain: () -> Unit,
    onReviewAnswers: () -> Unit,
    onHomeClick: () -> Unit,
) {
    val context = LocalContext.current
    val celebrationStyle = remember { ThemePreferences(context).celebrationStyle }
    val tie = p1Score == p2Score
    val winner = if (p1Score >= p2Score) 1 else 2

    var showContent by remember { mutableStateOf(false) }
    var triggerConfetti by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Sounds.complete(context)
        showContent = true
        if (!tie) {
            triggerConfetti = true
            Sounds.celebration(context, celebrationStyle)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Celebration overlay — drawn FIRST so it renders behind the content
        // layer: confetti can never cross the winner banner, the score cards,
        // or the action buttons. (Only fires when the match has a winner.)
        if (triggerConfetti) {
            CelebrationOverlay(
                style = celebrationStyle,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "HEAD-TO-HEAD • FINAL",
                style = MaterialTheme.typography.labelSmall,
                color = NazoPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.height(12.dp))
            // Screen identity: a trophy emblem crowning the match result.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        if (tie) NazoTextSecondary.copy(alpha = 0.12f)
                        else NazoSuccess.copy(alpha = 0.14f)
                    ),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = if (tie) NazoTextSecondary else NazoSuccess,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = if (tie) "It's a tie!" else "Player $winner wins!",
                style = MaterialTheme.typography.headlineMedium,
                color = if (tie) NazoTextPrimary else NazoSuccess,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Topic: ${topic.ifBlank { "Any popular anime" }} • $difficulty",
                style = MaterialTheme.typography.bodyMedium,
                color = NazoTextSecondary,
            )
            Spacer(Modifier.height(28.dp))

            // Head-to-head: two equal cards with a "VS" coin between them.
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerScoreCard(
                    label = "Player 1",
                    score = p1Score,
                    total = totalQuestions,
                    isWinner = !tie && winner == 1,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NazoPrimary),
                ) {
                    Text(
                        text = "VS",
                        color = NazoOnPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                PlayerScoreCard(
                    label = "Player 2",
                    score = p2Score,
                    total = totalQuestions,
                    isWinner = !tie && winner == 2,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(36.dp))

            NazoPrimaryButton(
                onClick = {
                    Haptics.light(context)
                    onPlayAgain()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, tint = NazoOnPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Rematch", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            NazoSecondaryButton(
                onClick = {
                    Haptics.light(context)
                    onReviewAnswers()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                // Solid bed: a control is an island the celebration can never
                // show through. It belongs to the animated button surface so
                // the fill and edge morph together.
                containerColor = NazoBackground,
                muted = true,
            ) {
                Icon(Icons.Filled.FactCheck, contentDescription = null, tint = NazoTextPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Review Answers", color = NazoTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            ShareResultButton(
                content = ShareResultCardContent.versus(
                    playerOneScore = p1Score,
                    playerTwoScore = p2Score,
                    totalQuestions = totalQuestions,
                    difficulty = difficulty,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            NazoSecondaryButton(
                onClick = {
                    Haptics.light(context)
                    onHomeClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                containerColor = NazoBackground,
                muted = true,
            ) {
                Icon(Icons.Filled.Home, contentDescription = null, tint = NazoTextPrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Home", color = NazoTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

    }
}

@Composable
private fun PlayerScoreCard(
    label: String,
    score: Int,
    total: Int,
    isWinner: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(NazoSurface)
            .border(
                width = if (isWinner) 2.dp else 1.dp,
                color = if (isWinner) NazoSuccess else NazoTextSecondary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = NazoTextSecondary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "$score",
            style = MaterialTheme.typography.headlineLarge,
            color = if (isWinner) NazoSuccess else NazoTextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "of $total",
            style = MaterialTheme.typography.bodySmall,
            color = NazoTextSecondary,
        )
        // Always reserve the badge line so both cards measure the same height
        // whether or not this player won.
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isWinner) "WINNER" else "",
            style = MaterialTheme.typography.labelSmall,
            color = NazoSuccess,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * Head-to-head answer review: one swipeable card per player. The pager keeps
 * a slice of the neighbouring card peeking in from the edge (contentPadding),
 * so the other player's card never fully disappears — swipe left/right to
 * flip between Player 1 and Player 2.
 */
@Composable
fun VersusReviewScreen(
    questions: List<Question>,
    p1Answers: List<String?>,
    p2Answers: List<String?>,
    p1Score: Int,
    p2Score: Int,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            val backInteraction = remember { MutableInteractionSource() }
            val backShape = rememberNazoPillCornerMorphShape(
                interactionSource = backInteraction,
                pressedCornerPercent = 28f,
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(backShape)
                    .background(NazoSurface, backShape)
                    .clickable(
                        interactionSource = backInteraction,
                        indication = LocalIndication.current,
                    ) {
                        Haptics.light(context)
                        onBackClick()
                    },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = NazoTextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = "Head-to-Head Review",
                    style = MaterialTheme.typography.titleMedium,
                    color = NazoTextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Swipe to compare players",
                    style = MaterialTheme.typography.bodySmall,
                    color = NazoTextSecondary,
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            // fill=false → the pager (and its cards) only takes as much
            // height as the question list needs; short reviews get short
            // cards instead of a full-screen slab.
            modifier = Modifier.weight(1f, fill = false),
            // The peek: the inactive card stays visible at the screen edge.
            contentPadding = PaddingValues(horizontal = 36.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val pageOffset =
                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val focus = 1f - pageOffset.absoluteValue.coerceIn(0f, 1f)
            PlayerReviewCard(
                label = if (page == 0) "Player 1" else "Player 2",
                score = if (page == 0) p1Score else p2Score,
                questions = questions,
                answers = if (page == 0) p1Answers else p2Answers,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val scale = 0.94f + 0.06f * focus
                        scaleX = scale
                        scaleY = scale
                        alpha = 0.55f + 0.45f * focus
                    },
            )
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun PlayerReviewCard(
    label: String,
    score: Int,
    questions: List<Question>,
    answers: List<String?>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(NazoSurface)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.10f), RoundedCornerShape(26.dp)),
    ) {
        // Card header: who + score chip.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = NazoTextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NazoPrimary.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "$score / ${questions.size}",
                    color = NazoPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.08f))

        Column(
            modifier = Modifier
                // Wrap the question list's natural height, but never grow past
                // the card's available space — long lists scroll instead.
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            questions.forEachIndexed { i, q ->
                val picked = answers.getOrNull(i)
                val correct = picked == q.correctAnswer
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Text(
                        text = "Q${i + 1} · ${q.text}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (correct) Icons.Filled.Check else Icons.Filled.Close,
                            contentDescription = null,
                            tint = if (correct) NazoSuccess else NazoError,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = picked ?: "No answer",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (correct) NazoSuccess else NazoError,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (!correct) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "Correct answer: ${q.correctAnswer}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoSuccess,
                        )
                    }
                    // Same review facts as the quiz's review screen: which
                    // answer was correct (above), what the player picked (above),
                    // and why — capped so a long explanation can't drown the
                    // head-to-head comparison.
                    if (q.explanation.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoTextSecondary,
                            maxLines = 3,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
                if (i < questions.lastIndex) {
                    HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.06f))
                }
            }
        }
    }
}
