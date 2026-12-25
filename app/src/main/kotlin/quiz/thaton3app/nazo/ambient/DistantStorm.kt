package quiz.thaton3app.nazo.ambient

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/** One deterministic cloud lobe in the distant upper storm bank. */
internal data class DistantStormCloud(
    val xFraction: Float,
    val yFraction: Float,
    val radiusFraction: Float,
    val driftAmplitude: Float,
    val driftRate: Float,
    val phase: Float,
    val alpha: Float,
)

/**
 * A dense but shallow bank: every lobe stays near the top, leaving quiz content
 * in the centre and lower screen quiet. Renderers reuse this exact geometry.
 */
internal val DISTANT_STORM_CLOUDS = listOf(
    DistantStormCloud(-0.03f, 0.08f, 0.16f, 0.018f, 0.090f, 0.2f, 0.18f),
    DistantStormCloud(0.05f, 0.17f, 0.14f, 0.014f, 0.075f, 1.1f, 0.15f),
    DistantStormCloud(0.12f, 0.07f, 0.18f, 0.020f, 0.062f, 2.3f, 0.21f),
    DistantStormCloud(0.19f, 0.22f, 0.13f, 0.012f, 0.082f, 4.0f, 0.13f),
    DistantStormCloud(0.26f, 0.12f, 0.17f, 0.017f, 0.070f, 5.4f, 0.19f),
    DistantStormCloud(0.33f, 0.25f, 0.14f, 0.013f, 0.088f, 0.8f, 0.14f),
    DistantStormCloud(0.40f, 0.09f, 0.19f, 0.021f, 0.058f, 2.0f, 0.22f),
    DistantStormCloud(0.47f, 0.20f, 0.15f, 0.014f, 0.078f, 3.2f, 0.16f),
    DistantStormCloud(0.54f, 0.07f, 0.18f, 0.019f, 0.064f, 4.5f, 0.21f),
    DistantStormCloud(0.61f, 0.24f, 0.14f, 0.013f, 0.085f, 5.8f, 0.14f),
    DistantStormCloud(0.68f, 0.13f, 0.17f, 0.018f, 0.069f, 1.6f, 0.19f),
    DistantStormCloud(0.75f, 0.26f, 0.13f, 0.012f, 0.092f, 2.8f, 0.13f),
    DistantStormCloud(0.82f, 0.08f, 0.19f, 0.020f, 0.060f, 4.1f, 0.22f),
    DistantStormCloud(0.89f, 0.20f, 0.15f, 0.014f, 0.080f, 5.1f, 0.16f),
    DistantStormCloud(0.96f, 0.10f, 0.17f, 0.018f, 0.067f, 0.5f, 0.20f),
    DistantStormCloud(1.04f, 0.22f, 0.14f, 0.013f, 0.086f, 2.1f, 0.14f),
)

/** Normalized lightning paths; each pair is one point along the bolt. */
internal val DISTANT_STORM_RIGHT_BOLT = floatArrayOf(
    0.82f, 0.10f,
    0.76f, 0.17f,
    0.80f, 0.17f,
    0.72f, 0.29f,
    0.75f, 0.21f,
    0.71f, 0.21f,
    0.76f, 0.12f,
)

internal val DISTANT_STORM_LEFT_BOLT = floatArrayOf(
    0.24f, 0.09f,
    0.19f, 0.15f,
    0.23f, 0.15f,
    0.16f, 0.25f,
    0.19f, 0.18f,
    0.16f, 0.18f,
    0.20f, 0.11f,
)

private const val STORM_FIRST_FLASH_SECONDS = 4.0f
private const val STORM_FLASH_PERIOD_SECONDS = 12.5f
private const val STORM_FLASH_RISE_SECONDS = 0.22f
private const val STORM_FLASH_FADE_SECONDS = 0.68f

private fun smoothStep(value: Float): Float {
    val p = value.coerceIn(0f, 1f)
    return p * p * (3f - 2f * p)
}

/**
 * One broad, low-intensity pulse every 12.5 seconds. There is no double flash
 * or full-screen white frame, keeping the distant lightning calm and readable.
 */
internal fun distantStormFlashStrength(seconds: Float): Float {
    val shifted = seconds - STORM_FIRST_FLASH_SECONDS
    if (shifted < 0f) return 0f
    val phase = shifted - floor(shifted / STORM_FLASH_PERIOD_SECONDS) * STORM_FLASH_PERIOD_SECONDS
    val envelope = when {
        phase < STORM_FLASH_RISE_SECONDS -> smoothStep(phase / STORM_FLASH_RISE_SECONDS)
        phase < STORM_FLASH_RISE_SECONDS + STORM_FLASH_FADE_SECONDS -> {
            1f - smoothStep((phase - STORM_FLASH_RISE_SECONDS) / STORM_FLASH_FADE_SECONDS)
        }
        else -> 0f
    }
    return envelope * 0.62f
}

/** Alternate sides on each distant pulse without allocating an event object. */
internal fun distantStormUsesRightBolt(seconds: Float): Boolean {
    val shifted = (seconds - STORM_FIRST_FLASH_SECONDS).coerceAtLeast(0f)
    val cycle = floor(shifted / STORM_FLASH_PERIOD_SECONDS).toInt()
    return cycle % 2 == 0
}

internal fun distantStormCloudX(cloud: DistantStormCloud, seconds: Float): Float =
    cloud.xFraction +
        sin(seconds * cloud.driftRate * (2f * PI.toFloat()) + cloud.phase) * cloud.driftAmplitude
