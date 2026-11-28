package quiz.thaton3app.nazo.modes.guessing_game

import kotlin.math.absoluteValue

internal const val GuessImageMaterializationDurationMs = 520
internal const val GuessImageMaterializationBandCount = 8

internal data class GuessImageMaterializationState(
    val progress: Float,
    val sweepPositionFraction: Float,
    val sweepAlpha: Float,
)

/**
 * Pure visual policy for the short veil that clears after a mystery bitmap is
 * ready. This never receives or transforms image bytes or pixels: the existing
 * Coil software-bitmap pipeline remains the only source of displayed artwork.
 */
internal fun guessImageMaterializationState(progress: Float): GuessImageMaterializationState {
    val settled = progress.coerceIn(0f, 1f)
    return GuessImageMaterializationState(
        progress = settled,
        sweepPositionFraction = -0.08f + 1.16f * settled,
        sweepAlpha = (1f - (settled * 2f - 1f).absoluteValue).coerceIn(0f, 1f) * 0.28f,
    )
}

/**
 * Top bands clear first and lower bands follow shortly afterwards. Every band
 * starts fully opaque and ends fully transparent, so the already-obscured
 * source image can never flash sharp while the card changes from loading.
 */
internal fun guessImageMaterializationBandAlpha(
    progress: Float,
    bandIndex: Int,
    bandCount: Int = GuessImageMaterializationBandCount,
): Float {
    if (bandCount <= 0) return 0f
    val safeIndex = bandIndex.coerceIn(0, bandCount - 1)
    val stagger = if (bandCount == 1) {
        0f
    } else {
        safeIndex.toFloat() / (bandCount - 1) * 0.32f
    }
    val localProgress = ((progress.coerceIn(0f, 1f) - stagger) / (1f - stagger))
        .coerceIn(0f, 1f)
    val remaining = 1f - localProgress
    return remaining * remaining
}

internal fun guessImageMaterializationDurationMillis(motionAllowed: Boolean): Int =
    if (motionAllowed) GuessImageMaterializationDurationMs else 0
