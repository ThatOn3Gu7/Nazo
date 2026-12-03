package quiz.thaton3app.nazo.ui.theme

import androidx.compose.ui.graphics.Color

/** Accent id reserved for the player-authored palette. */
const val CUSTOM_ACCENT_ID = "custom"

/** The small, understandable set of paint roles exposed by the editor. */
enum class CustomPaletteRole(
    val label: String,
    val description: String,
) {
    Accent("Accent", "Buttons, toggles and selected states"),
    Background("Canvas", "The app's main background"),
    Surface("Cards", "Cards, sheets and raised areas"),
    Text("Ink", "Headings, labels and body copy"),
    Success("Success", "Correct answers and positive status"),
    Error("Error", "Mistakes and destructive status"),
}

/** Raw editor values. Keeping strings preserves an invalid field until it is fixed. */
data class CustomPaletteSpec(
    val accent: String,
    val background: String,
    val surface: String,
    val text: String,
    val success: String,
    val error: String,
) {
    operator fun get(role: CustomPaletteRole): String = when (role) {
        CustomPaletteRole.Accent -> accent
        CustomPaletteRole.Background -> background
        CustomPaletteRole.Surface -> surface
        CustomPaletteRole.Text -> text
        CustomPaletteRole.Success -> success
        CustomPaletteRole.Error -> error
    }

    fun withColor(role: CustomPaletteRole, value: String): CustomPaletteSpec = when (role) {
        CustomPaletteRole.Accent -> copy(accent = value)
        CustomPaletteRole.Background -> copy(background = value)
        CustomPaletteRole.Surface -> copy(surface = value)
        CustomPaletteRole.Text -> copy(text = value)
        CustomPaletteRole.Success -> copy(success = value)
        CustomPaletteRole.Error -> copy(error = value)
    }

    fun normalizedOrNull(): CustomPaletteSpec? {
        val normalized = CustomPaletteRole.entries.associateWith { normalizeCustomHex(this[it]) }
        if (normalized.values.any { it == null }) return null
        return copy(
            accent = normalized.getValue(CustomPaletteRole.Accent)!!,
            background = normalized.getValue(CustomPaletteRole.Background)!!,
            surface = normalized.getValue(CustomPaletteRole.Surface)!!,
            text = normalized.getValue(CustomPaletteRole.Text)!!,
            success = normalized.getValue(CustomPaletteRole.Success)!!,
            error = normalized.getValue(CustomPaletteRole.Error)!!,
        )
    }
}

data class CustomPaletteSet(
    val light: CustomPaletteSpec,
    val dark: CustomPaletteSpec,
)

/** A polished starting point that remains editable and distinct from built-in accents. */
val DefaultCustomPaletteSet = CustomPaletteSet(
    light = CustomPaletteSpec(
        accent = "#6748C8",
        background = "#F8F5FF",
        surface = "#ECE5FA",
        text = "#281D3D",
        success = "#247A52",
        error = "#B9364A",
    ),
    dark = CustomPaletteSpec(
        accent = "#B69BFF",
        background = "#171222",
        surface = "#261D38",
        text = "#F4EEFF",
        success = "#64D49A",
        error = "#FF8D9B",
    ),
)

private val Hex3 = Regex("^[0-9A-Fa-f]{3}$")
private val Hex6 = Regex("^[0-9A-Fa-f]{6}$")

/** Accepts RGB or RRGGBB, with an optional #, and returns canonical #RRGGBB. */
fun normalizeCustomHex(raw: String): String? {
    val digits = raw.trim().removePrefix("#")
    val expanded = when {
        Hex3.matches(digits) -> digits.flatMap { listOf(it, it) }.joinToString("")
        Hex6.matches(digits) -> digits
        else -> return null
    }
    return "#${expanded.uppercase()}"
}

fun customHexInputError(raw: String): String? = when {
    raw.isBlank() -> "Enter a color."
    normalizeCustomHex(raw) == null -> "Use 3 or 6 hex digits, such as #7C3AED."
    else -> null
}

fun CustomPaletteSet.invalidColorCount(): Int =
    listOf(light, dark).sumOf { spec ->
        CustomPaletteRole.entries.count { normalizeCustomHex(spec[it]) == null }
    }

fun CustomPaletteSpec.normalizedWithFallback(fallback: CustomPaletteSpec): CustomPaletteSpec =
    CustomPaletteRole.entries.fold(this) { result, role ->
        result.withColor(role, normalizeCustomHex(this[role]) ?: fallback[role])
    }

/**
 * One global ink/status system must read on both canvas and cards. Opposite
 * luminance extremes cannot share any accessible foreground, so reject that
 * recipe instead of silently shipping unreadable text.
 */
fun customPaletteSurfaceCompatibilityError(spec: CustomPaletteSpec): String? {
    val background = customHexColorOrNull(spec.background) ?: return null
    val surface = customHexColorOrNull(spec.surface) ?: return null
    val darkInkWorks = listOf(background, surface).all {
        contrastRatio(ContrastNearBlack, it) >= 4.5f
    }
    val lightInkWorks = listOf(background, surface).all {
        contrastRatio(ContrastNearWhite, it) >= 4.5f
    }
    return if (darkInkWorks || lightInkWorks) {
        null
    } else {
        "Canvas and Cards need a shared light or dark direction so Ink stays readable."
    }
}

/** Compact SharedPreferences representation. Invalid/corrupt values fall back safely. */
fun encodeCustomPalette(spec: CustomPaletteSpec): String {
    val normalized = spec.normalizedOrNull() ?: return ""
    if (customPaletteSurfaceCompatibilityError(normalized) != null) return ""
    return CustomPaletteRole.entries.joinToString("|") { normalized[it] }
}

fun decodeCustomPalette(raw: String?, fallback: CustomPaletteSpec): CustomPaletteSpec {
    val parts = raw.orEmpty().split('|')
    if (parts.size != CustomPaletteRole.entries.size) return fallback
    val decoded = CustomPaletteSpec(
        accent = parts[0],
        background = parts[1],
        surface = parts[2],
        text = parts[3],
        success = parts[4],
        error = parts[5],
    ).normalizedOrNull() ?: return fallback
    return if (customPaletteSurfaceCompatibilityError(decoded) == null) decoded else fallback
}

fun decodeCustomPaletteSet(light: String?, dark: String?): CustomPaletteSet =
    CustomPaletteSet(
        light = decodeCustomPalette(light, DefaultCustomPaletteSet.light),
        dark = decodeCustomPalette(dark, DefaultCustomPaletteSet.dark),
    )

fun customHexColorOrNull(value: String): Color? {
    val normalized = normalizeCustomHex(value) ?: return null
    val rgb = normalized.removePrefix("#").toLong(16)
    return Color(0xFF000000L or rgb)
}

private fun parseCustomColor(value: String): Color =
    requireNotNull(customHexColorOrNull(value))

private fun mix(from: Color, to: Color, amount: Float): Color {
    val t = amount.coerceIn(0f, 1f)
    return Color(
        red = from.red + (to.red - from.red) * t,
        green = from.green + (to.green - from.green) * t,
        blue = from.blue + (to.blue - from.blue) * t,
        alpha = 1f,
    )
}

/**
 * Expands six approachable paint choices into Nazo's complete semantic palette.
 * Semantic contrast correction runs last, so adventurous inputs remain usable.
 */
internal fun customNazoColors(spec: CustomPaletteSpec, dark: Boolean): NazoColors {
    val fallback = if (dark) DefaultCustomPaletteSet.dark else DefaultCustomPaletteSet.light
    val normalized = spec.normalizedOrNull()
    val safe = if (
        normalized != null && customPaletteSurfaceCompatibilityError(normalized) == null
    ) {
        normalized
    } else {
        fallback
    }
    val accent = parseCustomColor(safe.accent)
    val background = parseCustomColor(safe.background)
    val surface = parseCustomColor(safe.surface)
    val text = parseCustomColor(safe.text)
    val success = parseCustomColor(safe.success)
    val error = parseCustomColor(safe.error)
    val surfaceVariant = mix(surface, accent, if (dark) 0.13f else 0.08f)
    val badge = mix(surface, accent, if (dark) 0.18f else 0.12f)
    val pill = mix(surface, accent, if (dark) 0.23f else 0.17f)
    val navBar = mix(background, surface, if (dark) 0.30f else 0.45f)
    val statsCard = mix(surface, accent, if (dark) 0.15f else 0.10f)
    val darkCard = if (dark) {
        mix(background, accent, 0.10f)
    } else {
        mix(Color(0xFF111018), accent, 0.24f)
    }
    val darkCardAccent = mix(darkCard, accent, if (dark) 0.20f else 0.18f)
    val onDarkCard = readableTextOn(darkCard, minContrast = 4.5f, preferred = text)

    return NazoColors(
        background = background,
        surface = surface,
        surfaceVariant = surfaceVariant,
        badge = badge,
        pillUnselected = pill,
        primary = accent,
        navBar = navBar,
        onPrimary = readableTextOn(accent, minContrast = 4.5f, preferred = text),
        textPrimary = text,
        textSecondary = mix(text, background, if (dark) 0.30f else 0.34f),
        textPlaceholder = mix(text, background, if (dark) 0.48f else 0.50f),
        successBg = mix(surface, success, if (dark) 0.16f else 0.14f),
        success = success,
        errorBg = mix(surface, error, if (dark) 0.17f else 0.13f),
        error = error,
        statsCardBg = statsCard,
        darkCard = darkCard,
        darkCardAccent = darkCardAccent,
        darkCardTrack = mix(darkCard, accent, 0.28f),
        onDarkCard = onDarkCard,
        onDarkCardMuted = mix(onDarkCard, darkCard, 0.34f),
    ).enforceContrast()
}

fun customPaletteDisplayName(accentId: String): String =
    if (accentId == CUSTOM_ACCENT_ID) {
        "Custom palette"
    } else {
        Accents.firstOrNull { it.id == accentId }?.label ?: Accents.first().label
    }
