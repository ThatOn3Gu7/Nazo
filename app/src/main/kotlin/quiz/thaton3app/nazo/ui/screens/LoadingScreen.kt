package quiz.thaton3app.nazo.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import quiz.thaton3app.nazo.data.remote.ModelInfo
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoSecondaryButton
import quiz.thaton3app.nazo.ui.components.WavySpinner
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberSystemReduceMotion
import quiz.thaton3app.nazo.ui.launch.DeckLaunchState
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoErrorBg
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

/**
 * Drives the deck-launch screen from the same explicit state machine that owns
 * local, cache, generation, retry, fallback, and cancellation decisions.
 */

/** Which face of the generation card is showing. See the AnimatedContent below. */
private enum class GenerationPhase { LOADING, ERROR }

@Composable
fun LoadingScreen(
    state: DeckLaunchState,
    onRetry: () -> Unit,
    onUseLocal: () -> Unit,
    onCancel: () -> Unit,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    availableModels: List<ModelInfo> = emptyList(),
    currentModel: String = "",
    onChangeModel: (String) -> Unit = {},
) {
    BackHandler(onBack = onCancel)
    // No background of our own here: the app root always paints NazoBackground
    // plus the floating particles behind every screen, and screens render
    // transparent on top — an opaque fill would hide the particles.
    Box(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                val backShape = rememberNazoPillCornerMorphShape(
                    interactionSource = backInteraction,
                    pressedCornerPercent = 28f,
                )
                IconButton(
                    onClick = onCancel,
                    interactionSource = backInteraction,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(backShape)
                        .background(NazoSurface, backShape),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NazoTextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                val settingsInteraction = remember { MutableInteractionSource() }
                val settingsShape = rememberNazoPillCornerMorphShape(
                    interactionSource = settingsInteraction,
                    pressedCornerPercent = 28f,
                )
                IconButton(
                    onClick = onSettingsClick,
                    interactionSource = settingsInteraction,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(settingsShape)
                        .background(NazoSurface, settingsShape),
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = NazoTextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Same landscape clipping the guessing game's Preparing card had:
            // the dialog is taller than the window once rotated, so its Cancel
            // button was cut off with no way to reach it. Scrolling keeps the
            // card centred when it fits and reachable when it does not.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center,
            ) {
                // Smooth scale-in entrance animation for the central dialog card
                androidx.compose.animation.AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(250)) + scaleIn(tween(250, easing = LinearOutSlowInEasing), initialScale = 0.92f),
                    exit = fadeOut(tween(200)) + scaleOut(tween(200, easing = FastOutLinearInEasing), targetScale = 0.92f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .clip(RoundedCornerShape(28.dp))
                            .background(NazoSurface)
                            .border(1.5.dp, NazoTextSecondary.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                            .padding(28.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Loading -> Error used to swap instantly, so the
                            // card's height jumped and the buttons appeared
                            // under the finger that was still on Cancel.
                            //
                            // Keyed on the state CLASS, not the instance: an
                            // Error whose message changes (fallback-model retry)
                            // must not re-run the transition, and Loading whose
                            // providerModel updates must not either.
                            //
                            // The outgoing content fades fully before the
                            // incoming starts (delayMillis == the exit duration),
                            // so the two are never both legible — and never both
                            // tappable, since the exiting child stops taking
                            // input once AnimatedContent begins the swap.
                            AnimatedContent(
                                targetState = when (state) {
                                    is DeckLaunchState.Failed -> GenerationPhase.ERROR
                                    else -> GenerationPhase.LOADING
                                },
                                transitionSpec = {
                                    (fadeIn(tween(220, delayMillis = 160)) +
                                        scaleIn(
                                            tween(220, delayMillis = 160),
                                            initialScale = 0.96f,
                                        )) togetherWith
                                        fadeOut(tween(160)) using
                                        SizeTransform(clip = false) { _, _ ->
                                            tween(280, easing = LinearOutSlowInEasing)
                                        }
                                },
                                label = "generationState",
                            ) { phase ->
                                // MUST stay a Column. LoadingContent and
                                // ErrorContent emit a flat run of siblings
                                // (emblem, Spacers, texts, spinner, buttons)
                                // that only lay out correctly inside a vertical
                                // Column. AnimatedContent's content scope is a
                                // BOX, so without this every element was drawn
                                // stacked on top of the others and the Spacers
                                // separated nothing — that was the "cramped and
                                // overlapping" loading card.
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    when (phase) {
                                        GenerationPhase.ERROR -> {
                                            val error = state as? DeckLaunchState.Failed
                                            ErrorContent(
                                                message = error?.message.orEmpty(),
                                                isModelError = error?.isModelError == true,
                                                availableModels = availableModels,
                                                currentModel = currentModel,
                                                onRetry = onRetry,
                                                onUseLocal = onUseLocal,
                                                onCancel = onCancel,
                                                onChangeModel = onChangeModel,
                                            )
                                        }
                                        GenerationPhase.LOADING -> LoadingContent(
                                            providerModel = state.loadingLabel(),
                                            onCancel = onCancel,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal const val LOADING_PROVIDER_STATUS_MAX_LINES = 1
private val LoadingProviderStatusWhitespace = Regex("\\s+")

internal fun loadingProviderStatusLabel(providerModel: String): String =
    "Using ${providerModel.trim().replace(LoadingProviderStatusWhitespace, " ")}"

private fun DeckLaunchState.loadingLabel(): String = when (this) {
    is DeckLaunchState.CheckingCache -> "Checking saved questions • $provider • $model"
    is DeckLaunchState.Generating -> "$provider • $model"
    is DeckLaunchState.Retrying -> "Retrying • $provider • $model"
    is DeckLaunchState.FallingBack ->
        "Trying alternate model • $provider • $alternateModel"
    is DeckLaunchState.PreparingLocal -> "Preparing local questions"
    is DeckLaunchState.Resolving -> "Choosing the best available source"
    DeckLaunchState.Idle,
    is DeckLaunchState.Ready,
    is DeckLaunchState.Failed,
    is DeckLaunchState.Cancelled -> ""
}

@Composable
private fun LoadingContent(providerModel: String, onCancel: () -> Unit) {
    // Gentle pulsing animation for the emblem
    val reduceMotion = rememberSystemReduceMotion()
    val scale = if (reduceMotion) {
        1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "emblemPulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        ).value
    }

    // App emblem at the top of the card with pulse effect
    Box(
        modifier = Modifier
            .size(88.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(NazoPrimary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "謎",
            color = NazoOnPrimary,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
    }
    Spacer(Modifier.height(18.dp))
    Text(
        text = "Generating your quiz…",
        color = NazoTextPrimary,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(10.dp))
    if (providerModel.isNotBlank()) {
        Text(
            text = loadingProviderStatusLabel(providerModel),
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            maxLines = LOADING_PROVIDER_STATUS_MAX_LINES,
            softWrap = false,
            overflow = if (reduceMotion) TextOverflow.Ellipsis else TextOverflow.Clip,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (reduceMotion) {
                        Modifier
                    } else {
                        Modifier.basicMarquee(repeatDelayMillis = 1_200)
                    }
                ),
        )
    }
    Spacer(Modifier.height(22.dp))
    // Wavy spinner
    WavySpinner(color = NazoPrimary, modifier = Modifier.size(44.dp))
    Spacer(Modifier.height(24.dp))
    NazoSecondaryButton(
        onClick = onCancel,
        modifier = Modifier.fillMaxWidth(),
        muted = true,
    ) {
        Text("Cancel")
    }
}

@Composable
private fun ErrorContent(
    message: String,
    isModelError: Boolean,
    availableModels: List<ModelInfo>,
    currentModel: String,
    onRetry: () -> Unit,
    onUseLocal: () -> Unit,
    onCancel: () -> Unit,
    onChangeModel: (String) -> Unit,
) {
    val selected = remember { mutableStateOf(currentModel) }
    val reduceMotion = rememberSystemReduceMotion()

    // Gentle pulsing animation for the error emblem
    val scale = if (reduceMotion) {
        1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "errorPulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "errorPulseScale"
        ).value
    }

    // Big "!" emblem with pulse effect
    Box(
        modifier = Modifier
            .size(88.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(NazoError),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "!",
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
    }
    Spacer(Modifier.height(18.dp))
    Text(
        text = "Couldn't generate quiz",
        color = NazoError,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
    )
    Spacer(Modifier.height(10.dp))
    // The app's error-chip pattern (same as the AI setup and URL flows):
    // readable, and sat directly above the actions it explains.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NazoErrorBg)
            .border(1.dp, NazoError, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = message,
            color = NazoError,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    Spacer(Modifier.height(20.dp))
    if (isModelError && availableModels.isNotEmpty()) {
        Text(
            text = "Pick a different model",
            color = NazoTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(8.dp))
        ModelPicker(
            models = availableModels,
            selected = selected.value,
            onSelect = { selected.value = it },
        )
        Spacer(Modifier.height(16.dp))
        // Shared button vocabulary (NazoButtons): one obvious primary action,
        // the alternative outlined, the dismiss muted.
        NazoPrimaryButton(
            onClick = { onChangeModel(selected.value) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Change model & retry")
        }
        Spacer(Modifier.height(12.dp))
        NazoSecondaryButton(
            onClick = onUseLocal,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Use local quiz")
        }
        Spacer(Modifier.height(12.dp))
        NazoSecondaryButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            muted = true,
        ) {
            Text("Cancel")
        }
    } else {
        NazoPrimaryButton(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Retry")
        }
        Spacer(Modifier.height(12.dp))
        NazoSecondaryButton(
            onClick = onUseLocal,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Use local quiz")
        }
        Spacer(Modifier.height(12.dp))
        NazoSecondaryButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            muted = true,
        ) {
            Text("Cancel")
        }
    }
}

@Composable
private fun ModelPicker(models: List<ModelInfo>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val triggerInteraction = remember { MutableInteractionSource() }
    val triggerShape = rememberNazoRoundedCornerMorphShape(
        interactionSource = triggerInteraction,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )
    Column {
        // Trigger "pill" — tapping it expands the list inline (no system/menu overlay).
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(triggerShape)
                .background(NazoSurfaceVariant, triggerShape)
                .clickable(
                    interactionSource = triggerInteraction,
                    indication = LocalIndication.current,
                ) { expanded = !expanded }
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                // Show the model's display name, not its raw id (and never
                // pretend a blank selection is a model).
                text = if (selected.isNotBlank())
                    models.firstOrNull { it.id == selected }?.name?.ifBlank { selected } ?: selected
                else "Select a model",
                color = if (selected.isNotBlank()) NazoTextPrimary else NazoTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = NazoTextSecondary,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(200)),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
            ) {
                models.forEachIndexed { i, m ->
                    val isSel = m.id == selected
                    val itemInteraction = remember(m.id) { MutableInteractionSource() }
                    val itemShape = rememberNazoRoundedCornerMorphShape(
                        interactionSource = itemInteraction,
                        restingCorner = 0.dp,
                        pressedCorner = 8.dp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .clickable(
                                interactionSource = itemInteraction,
                                indication = LocalIndication.current,
                            ) { onSelect(m.id); expanded = false }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                    ) {
                        Text(
                            text = m.name.ifBlank { m.id },
                            color = if (isSel) NazoPrimary else NazoTextPrimary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSel) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = NazoPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (i != models.lastIndex) {
                        HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.12f))
                    }
                }
            }
        }
    }
}

// (The bespoke Primary/Outline/Text button helpers that used to live here were
// replaced by the shared NazoButtons vocabulary — see ErrorContent.)

