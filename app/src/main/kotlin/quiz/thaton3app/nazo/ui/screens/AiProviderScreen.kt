package quiz.thaton3app.nazo.ui.screens

import quiz.thaton3app.nazo.R
import quiz.thaton3app.nazo.ui.components.rememberHapticBack

import androidx.annotation.DrawableRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import quiz.thaton3app.nazo.ui.components.ContextualEmptyState
import quiz.thaton3app.nazo.ui.components.ContextualEmptyStateCard
import quiz.thaton3app.nazo.ui.components.NazoBottomNav
import quiz.thaton3app.nazo.ui.components.NazoMessageAxis
import quiz.thaton3app.nazo.ui.components.NazoPrimaryButton
import quiz.thaton3app.nazo.ui.components.NazoTab
import quiz.thaton3app.nazo.ui.components.NazoTransientMessage
import quiz.thaton3app.nazo.ui.components.rememberNazoPillCornerMorphShape
import quiz.thaton3app.nazo.ui.components.rememberNazoRoundedCornerMorphShape
import quiz.thaton3app.nazo.ui.components.SettingsSpotlightRequest
import quiz.thaton3app.nazo.ui.components.settingsSearchSpotlight
import quiz.thaton3app.nazo.data.settings.ApiKeyStore
import quiz.thaton3app.nazo.data.remote.ApiClient
import quiz.thaton3app.nazo.data.remote.ModelInfo
import quiz.thaton3app.nazo.data.remote.preferredDefaultModel
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoErrorBg
import quiz.thaton3app.nazo.ui.theme.NazoOnPrimary
import quiz.thaton3app.nazo.ui.theme.NazoPillUnselected
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSuccess
import quiz.thaton3app.nazo.ui.theme.NazoSuccessBg
import quiz.thaton3app.nazo.ui.theme.NazoSurface
import quiz.thaton3app.nazo.ui.theme.NazoSurfaceVariant
import quiz.thaton3app.nazo.ui.theme.NazoTextPlaceholder
import quiz.thaton3app.nazo.ui.theme.NazoTextPrimary
import quiz.thaton3app.nazo.ui.theme.NazoTextSecondary

private enum class KeyStatus(val label: String) {
    VALID("Configured"),
    NOT_CONFIGURED("Not Configured"),
    ERROR("Key Error"),
}

internal const val AI_PROVIDER_SAVE_BUTTON_HEIGHT_DP = 46

private data class ProviderUiState(
    val id: String,
    val name: String,
    @DrawableRes val logoRes: Int,
    val logoTint: Color? = null,
    val status: KeyStatus,
    val apiKey: String = "",
    val model: String = "",
    val models: List<ModelInfo> = emptyList(),
)

// Brand colors published with the corresponding marks. OpenCode stays
// theme-adaptive because its official mark is monochrome black/white.
private val GeminiBrand = Color(0xFF8E75B2)
private val OpenRouterBrand = Color(0xFF94A3B8)

// Clean initial empty state for all providers
private fun defaultProviders() = listOf(
    ProviderUiState(
        id = "gemini",
        name = "Google Gemini",
        logoRes = R.drawable.ic_provider_gemini,
        logoTint = GeminiBrand,
        status = KeyStatus.NOT_CONFIGURED,
    ),
    ProviderUiState(
        id = "openrouter",
        name = "OpenRouter",
        logoRes = R.drawable.ic_provider_openrouter,
        logoTint = OpenRouterBrand,
        status = KeyStatus.NOT_CONFIGURED,
    ),
    ProviderUiState(
        id = "opencode",
        name = "OpenCode Zen",
        logoRes = R.drawable.ic_provider_opencode,
        status = KeyStatus.NOT_CONFIGURED,
    ),
)

// Load the persisted key/model/list for each provider so the UI reflects what's stored on device.
// The fetched model list is cached in prefs (see ApiKeyStore.getModels), so a previously fetched
// list survives an app restart and the user doesn't have to re-fetch.
private fun initialProviders(store: ApiKeyStore): List<ProviderUiState> =
    defaultProviders().map { p ->
        val storedKey = store.getKey(p.id).orEmpty()
        val storedModels = store.getModels(p.id)
        val models = if (storedModels.isNotEmpty()) storedModels else p.models
        val storedModel = store.getModel(p.id) ?: preferredDefaultModel(p.id, models)?.id.orEmpty()
        val status = if (storedKey.isNotBlank()) KeyStatus.VALID else KeyStatus.NOT_CONFIGURED
        p.copy(apiKey = storedKey, model = storedModel, models = models, status = status)
    }

@Composable
fun AiProviderScreen(
    apiKeyStore: ApiKeyStore,
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSaved: () -> Unit = {},
    spotlightRequest: SettingsSpotlightRequest? = null,
) {
    var providers by remember { mutableStateOf(initialProviders(apiKeyStore)) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var fetchingId by remember { mutableStateOf<String?>(null) }
    var fetchError by remember { mutableStateOf<String?>(null) }
    var fetchErrorId by remember { mutableStateOf<String?>(null) }
    var providerSpotlightReadyToken by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(spotlightRequest) {
        providerSpotlightReadyToken = null
        val providerId = spotlightRequest?.targetId
            ?.takeIf { it.startsWith("provider.") }
            ?.removePrefix("provider.")
        if (providerId != null && providers.any { it.id == providerId }) {
            expandedId = providerId
            // Let the card's animateContentSize expansion settle before the
            // spotlight measures it and asks the parent list to reveal it.
            delay(320L)
            providerSpotlightReadyToken = spotlightRequest?.token
        }
    }

    fun fetchModelsFor(index: Int, provider: ProviderUiState) {
        val key = provider.apiKey
        if (key.isBlank()) {
            fetchErrorId = provider.id
            fetchError = "Enter an API key first."
            return
        }
        fetchingId = provider.id
        fetchError = null
        fetchErrorId = null
        scope.launch {
            ApiClient.fetchModels(provider.id, key)
                .onSuccess { models ->
                    fetchingId = null
                    providers = providers.toMutableList().also { list ->
                        // Keep the user's current selection if it's still in the new list;
                        // otherwise fall back to the app-wide preferred default
                        // (gemini-3.1-flash-lite first — owner-tested as the one that works).
                        val next = if (models.any { it.id == provider.model }) provider.model
                        else preferredDefaultModel(provider.id, models)?.id ?: provider.model
                        list[index] = list[index].copy(models = models, model = next)
                    }
                    apiKeyStore.saveModels(provider.id, models)
                }
                .onFailure { e ->
                    fetchingId = null
                    fetchErrorId = provider.id
                    fetchError = e.message ?: "Couldn't fetch models."
                    // A rejected key is a key problem, not a network hiccup —
                    // mark the badge so configured / unconfigured / error are
                    // three distinguishable states. Editing the key resets the
                    // badge (onApiKeyChange). Network or 5xx failures keep the
                    // plain badge and just show the error chip.
                    val msg = e.message.orEmpty()
                    if (listOf("HTTP 400", "HTTP 401", "HTTP 403").any { msg.contains(it) }) {
                        providers = providers.toMutableList().also { list ->
                            list[index] = list[index].copy(status = KeyStatus.ERROR)
                        }
                    }
                }
        }
    }

    fun saveChanges() {
        providers.forEach { provider ->
            apiKeyStore.saveKey(provider.id, provider.apiKey)
            apiKeyStore.saveModel(provider.id, provider.model)
            apiKeyStore.saveModels(provider.id, provider.models)
        }
        onSaved()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = "AI & Model Configuration",
            onBackClick = onBackClick,
            onSaveClick = ::saveChanges,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 20.dp, end = 20.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            if (providers.none { it.apiKey.isNotBlank() && it.model.isNotBlank() }) {
                ContextualEmptyStateCard(
                    state = ContextualEmptyState.ProviderMissing,
                )
                Spacer(Modifier.height(16.dp))
            }
            providers.forEachIndexed { index, provider ->
                ProviderCard(
                    provider = provider,
                    expanded = expandedId == provider.id,
                    modifier = Modifier.settingsSearchSpotlight(
                        targetId = "provider.${provider.id}",
                        request = spotlightRequest?.takeIf {
                            providerSpotlightReadyToken == it.token
                        },
                        cornerRadius = 20.dp,
                    ),
                    onToggleExpand = {
                        expandedId = if (expandedId == provider.id) null else provider.id
                    },
                    onApiKeyChange = { newKey ->
                        providers = providers.toMutableList().also { 
                            val updatedStatus = if (newKey.isNotBlank()) KeyStatus.VALID else KeyStatus.NOT_CONFIGURED
                            it[index] = it[index].copy(apiKey = newKey, status = updatedStatus) 
                        }
                    },
                        onModelChange = { newModel ->
                            providers = providers.toMutableList().also { it[index] = it[index].copy(model = newModel) }
                        },
                        onFetchModels = { fetchModelsFor(index, provider) },
                        isFetching = fetchingId == provider.id,
                        fetchError = if (fetchErrorId == provider.id) fetchError else null,
                )
                Spacer(Modifier.height(14.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberNazoPillCornerMorphShape(
        interactionSource = interactionSource,
        pressedCornerPercent = 28f,
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = rememberHapticBack(onBackClick),
            interactionSource = interactionSource,
            modifier = Modifier
                .size(40.dp)
                .clip(shape)
                .background(NazoSurface, shape),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NazoTextSecondary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = NazoTextPrimary,
            maxLines = 2,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        SaveButton(onClick = onSaveClick)
    }
}

@Composable
private fun ProviderCard(
    provider: ProviderUiState,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    onToggleExpand: () -> Unit,
    onApiKeyChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onFetchModels: () -> Unit = {},
    isFetching: Boolean = false,
    fetchError: String? = null,
) {
    var showHelp by remember { mutableStateOf(false) }
    val alphaAnim = remember { Animatable(0f) }
    var popupMounted by remember { mutableStateOf(false) }
    
    LaunchedEffect(showHelp) {
        if (showHelp) {
            popupMounted = true
            alphaAnim.animateTo(1f, tween(160))
        } else {
            alphaAnim.animateTo(0f, tween(160))
            popupMounted = false
        }
    }
    
    val density = LocalDensity.current
    val headerInteraction = remember { MutableInteractionSource() }
    val cardShape = rememberNazoRoundedCornerMorphShape(
        interactionSource = headerInteraction,
        restingCorner = 20.dp,
        pressedCorner = 10.dp,
    )
    
    Box(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(NazoSurface, cardShape)
            .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), cardShape),
        ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                // Moved clickable here so the ripple fills the whole header and is clipped by the parent's current shape.
                .clickable(
                    interactionSource = headerInteraction,
                    indication = LocalIndication.current,
                    onClick = onToggleExpand,
                )
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                val logoTint = provider.logoTint ?: NazoTextPrimary
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(logoTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(provider.logoRes),
                        contentDescription = null,
                        tint = logoTint,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = provider.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = NazoTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    StatusBadge(provider.status)
                }
            }
            val helpInteraction = remember { MutableInteractionSource() }
            val helpShape = rememberNazoPillCornerMorphShape(
                interactionSource = helpInteraction,
                pressedCornerPercent = 28f,
            )
            IconButton(
                onClick = { showHelp = !showHelp },
                interactionSource = helpInteraction,
                modifier = Modifier.size(36.dp).clip(helpShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "How to set up this provider",
                    tint = NazoTextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            val arrowRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "arrowRotation")
            val expandInteraction = remember { MutableInteractionSource() }
            val expandShape = rememberNazoPillCornerMorphShape(
                interactionSource = expandInteraction,
                pressedCornerPercent = 28f,
            )
            IconButton(
                onClick = onToggleExpand,
                interactionSource = expandInteraction,
                modifier = Modifier.size(36.dp).clip(expandShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = NazoTextSecondary,
                    modifier = Modifier.size(20.dp).rotate(arrowRotation),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            // Combined vertical expansion with a subtle fade for a smoother feeling
            enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(220)),
            exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(animationSpec = tween(220)),
        ) {
            Column {
                HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.12f), thickness = 1.dp)
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Model", style = MaterialTheme.typography.bodyMedium, color = NazoTextSecondary)
                    Spacer(Modifier.height(8.dp))
                    ModelDropdown(models = provider.models, selected = provider.model, onSelect = onModelChange)
                    Spacer(Modifier.height(16.dp))
                    Text("API Key", style = MaterialTheme.typography.bodyMedium, color = NazoTextSecondary)
                    Spacer(Modifier.height(8.dp))
                    ApiKeyField(value = provider.apiKey, onValueChange = onApiKeyChange)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = NazoTextSecondary, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Stored Securely on device", style = MaterialTheme.typography.bodyMedium, color = NazoTextSecondary)
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Shared button vocabulary (same shape/radius as every
                        // other primary action) instead of a bespoke box.
                        NazoPrimaryButton(
                            onClick = onFetchModels,
                            enabled = !isFetching,
                            modifier = Modifier.height(40.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            AnimatedContent(
                                targetState = isFetching,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(160)) togetherWith
                                        fadeOut(animationSpec = tween(160))
                                },
                                label = "fetchLabel",
                            ) { fetching ->
                                if (fetching) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = NazoOnPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Fetching…",
                                            color = NazoOnPrimary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Fetch models",
                                        color = NazoOnPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                        NazoTransientMessage(
                            value = fetchError,
                            axis = NazoMessageAxis.Horizontal,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(start = 12.dp),
                            label = "providerFetchError",
                        ) { visibleError ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NazoErrorBg)
                                    .border(1.dp, NazoError, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = visibleError,
                                    color = NazoError,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        if (popupMounted) {
            val popupInteraction = remember { MutableInteractionSource() }
            val popupShape = rememberNazoRoundedCornerMorphShape(
                interactionSource = popupInteraction,
                restingCorner = 12.dp,
                pressedCorner = 6.dp,
            )
            Popup(
                popupPositionProvider = remember(density) {
                    object : PopupPositionProvider {
                        override fun calculatePosition(
                            anchorBounds: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize,
                        ): IntOffset {
                            val margin = with(density) { 12.dp.roundToPx() }
                            val drop = with(density) { 52.dp.roundToPx() }
                            val x = (anchorBounds.right - popupContentSize.width - margin)
                                .coerceAtLeast(0)
                            val y = anchorBounds.top + drop
                            return IntOffset(x, y)
                        }
                    }
                },
                onDismissRequest = { showHelp = false },
            ) {
                Box(
                    modifier = Modifier
                        .alpha(alphaAnim.value)
                        .width(250.dp)
                        .clip(popupShape)
                        .background(NazoSurface, popupShape)
                        .border(1.dp, NazoPrimary.copy(alpha = 0.4f), popupShape)
                        .clickable(
                            interactionSource = popupInteraction,
                            indication = LocalIndication.current,
                        ) { showHelp = false }
                        .padding(14.dp),
                ) {
                    Column {
                        Text(
                            text = "Don't know where to get your API key?",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = NazoTextPrimary,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = providerSetupHelp(provider.id),
                            style = MaterialTheme.typography.bodySmall,
                            color = NazoTextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: KeyStatus) {
    val targetBg = when (status) {
        KeyStatus.VALID -> NazoSuccessBg
        KeyStatus.NOT_CONFIGURED -> NazoPillUnselected
        KeyStatus.ERROR -> NazoErrorBg
    }
    val targetFg = when (status) {
        KeyStatus.VALID -> NazoSuccess
        KeyStatus.NOT_CONFIGURED -> NazoTextPrimary
        KeyStatus.ERROR -> NazoError
    }
    
    // Animate color transitions smoothly when API key is entered
    val bg by animateColorAsState(targetValue = targetBg, label = "statusBg")
    val fg by animateColorAsState(targetValue = targetFg, label = "statusFg")
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(6.dp))
        Text(text = status.label, style = MaterialTheme.typography.bodyMedium, color = fg)
    }
}

private fun providerSetupHelp(id: String): String = when (id) {
    "gemini" -> "1) Open Google AI Studio (aistudio.google.com) and create a free API key.\n" +
        "2) Paste it into the API Key field below.\n" +
        "3) Tap \"Fetch models\" to load the Gemini models you can use, pick one, then Save."
    "openrouter" -> "1) Sign up at openrouter.ai and create an API key on the Keys page.\n" +
        "2) Paste it below and tap \"Fetch models\".\n" +
        "3) Tap the search icon and type \"free\" to list the \$0 models, pick one, then Save."
    "opencode" -> "1) Sign in at opencode.ai/auth and create an API key (OpenCode Zen).\n" +
        "2) Paste it below and tap \"Fetch models\".\n" +
        "3) Tap the search icon and type \"free\" to list the \$0 models (tagged \"-free\"), pick one, then Save."
    else -> "Enter your API key for this provider, tap Fetch models, choose a model, then Save."
}

@Composable
private fun ModelDropdown(models: List<ModelInfo>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    
    val focusRequester = remember { FocusRequester() }
    val triggerInteraction = remember { MutableInteractionSource() }
    val triggerShape = rememberNazoRoundedCornerMorphShape(
        interactionSource = triggerInteraction,
        restingCorner = 14.dp,
        pressedCorner = 7.dp,
    )

    // Auto-focus the search field when search mode opens
    LaunchedEffect(searching) {
        if (searching) {
            focusRequester.requestFocus()
        }
    }

    val filtered = remember(models, query) {
        if (query.isBlank()) {
            models
        } else if (query.trim().lowercase() == "free") {
            models.filter { it.isFree }
        } else {
            val q = query.lowercase()
            models.filter {
                it.id.lowercase().contains(q) ||
                    it.name.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }
        }
    }

    val selectedInfo = models.firstOrNull { it.id == selected }
    val triggerText = if (selected.isNotBlank()) {
        selectedInfo?.name?.ifBlank { selected } ?: selected
    } else {
        // Nothing chosen yet — never echo the first model's id as if it were
        // selected.
        "Select a model"
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Trigger "pill" — tapping expands the list inline (no system/menu overlay).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(triggerShape)
                    .background(NazoSurfaceVariant, triggerShape)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.08f), triggerShape)
                    .clickable(
                        interactionSource = triggerInteraction,
                        indication = LocalIndication.current,
                    ) { if (!searching) expanded = !expanded }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                if (searching) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = NazoTextPrimary),
                        cursorBrush = SolidColor(NazoPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            Box {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Search models…",
                                        color = NazoTextPlaceholder,
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                                innerTextField()
                            }
                        },
                    )
                } else {
                    Text(
                        text = triggerText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected.isEmpty()) NazoTextPlaceholder else NazoTextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "dropdownArrowRotation")
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = NazoTextSecondary,
                        modifier = Modifier.size(20.dp).rotate(rotation),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            // Filter icon on the RIGHT — toggles an inline keyword search (e.g. "free" -> free models).
            val searchInteraction = remember { MutableInteractionSource() }
            val searchShape = rememberNazoPillCornerMorphShape(
                interactionSource = searchInteraction,
                pressedCornerPercent = 28f,
            )
            IconButton(
                onClick = {
                    searching = !searching
                    if (searching) {
                        expanded = true
                    } else {
                        query = ""
                        expanded = false
                    }
                },
                interactionSource = searchInteraction,
                modifier = Modifier.size(36.dp).clip(searchShape),
            ) {
                Icon(
                    if (searching) Icons.Filled.Close else Icons.Filled.Search,
                    contentDescription = if (searching) "Close search" else "Search models",
                    tint = if (searching) NazoPrimary else NazoTextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(200)) + fadeIn(animationSpec = tween(200)),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200)),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NazoSurface)
                    .border(1.dp, NazoTextSecondary.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = "No models match.",
                            color = NazoTextSecondary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                        )
                    }
                } else {
                    itemsIndexed(filtered, key = { _, m -> m.id }) { i, m ->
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
                                ) {
                                    onSelect(m.id)
                                    expanded = false
                                    searching = false
                                    query = ""
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = m.name.ifBlank { m.id },
                                        color = if (isSel) NazoPrimary else NazoTextPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                    if (m.isFree) {
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(NazoSuccessBg)
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = "Free",
                                                color = NazoSuccess,
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }
                                if (m.description.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = m.description,
                                        color = NazoTextSecondary,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                    )
                                }
                            }
                            if (isSel) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = NazoPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (i != filtered.lastIndex) {
                            HorizontalDivider(color = NazoTextSecondary.copy(alpha = 0.12f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiKeyField(value: String, onValueChange: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val visibilityInteraction = remember { MutableInteractionSource() }
    val visibilityShape = rememberNazoPillCornerMorphShape(
        interactionSource = visibilityInteraction,
        pressedCornerPercent = 28f,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NazoSurfaceVariant)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Icon(Icons.Filled.Lock, contentDescription = null, tint = NazoTextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = NazoTextPrimary),
            cursorBrush = SolidColor(NazoPrimary),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = { visible = !visible },
            interactionSource = visibilityInteraction,
            modifier = Modifier.size(28.dp).clip(visibilityShape),
        ) {
            Icon(
                imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (visible) "Hide API key" else "Show API key",
                tint = NazoTextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    NazoPrimaryButton(
        onClick = onClick,
        modifier = Modifier.height(AI_PROVIDER_SAVE_BUTTON_HEIGHT_DP.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
    ) {
        Text(
            text = "SAVE",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

