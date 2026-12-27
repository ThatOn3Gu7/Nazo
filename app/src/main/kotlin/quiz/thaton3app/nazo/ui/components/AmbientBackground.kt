package quiz.thaton3app.nazo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_CLOUDS
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_LEFT_BRANCHES
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BRANCHES
import quiz.thaton3app.nazo.ambient.SAKURA_HIGHLIGHT_COORDINATES
import quiz.thaton3app.nazo.ambient.SAKURA_PETAL_SILHOUETTES
import quiz.thaton3app.nazo.ambient.SAKURA_VEIN_COORDINATES
import quiz.thaton3app.nazo.ambient.SNOWFLAKE_GEOMETRIES
import quiz.thaton3app.nazo.ambient.distantStormCloudX
import quiz.thaton3app.nazo.ambient.distantStormFlashStrength
import quiz.thaton3app.nazo.ambient.distantStormUsesRightBolt
import quiz.thaton3app.nazo.ambient.nearbySakuraGlow
import quiz.thaton3app.nazo.ui.theme.NazoBackground
import quiz.thaton3app.nazo.ui.theme.NazoError
import quiz.thaton3app.nazo.ui.theme.NazoPrimary
import quiz.thaton3app.nazo.ui.theme.NazoSuccess

private enum class ParticleShape { CIRCLE, SQUARE, TRIANGLE, PENTAGON, STAR, HEXAGON, DIAMOND }

private data class ShapeParticle(
    val baseX: Float,
    val baseY: Float,
    val size: Float,
    val shape: ParticleShape,
    val driftFreqX: Float,
    val driftFreqY: Float,
    val phaseX: Float,
    val phaseY: Float,
    val ampX: Float,
    val ampY: Float,
    val rotSpeed: Float,
    val baseAlpha: Float,
)

private data class ConstellationStar(
    val fracX: Float,
    val fracY: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val pulseFreq: Float,
    val pulsePhase: Float,
)

/**
 * One deterministic blossom petal. Positions are solved analytically from the
 * style's age rather than mutating particle state every frame; this keeps the
 * animation stable after a skipped frame and avoids per-frame allocations.
 */
internal data class SakuraPetal(
    val seed: Int,
    val spawnX: Float,
    val depth: Float,
    val initialVelocity: Float,
    val terminalVelocity: Float,
    val dragTime: Float,
    val entryDelay: Float,
    val lifetime: Float,
    val meanderAmplitude: Float,
    val meanderRate: Float,
    val meanderPhase: Float,
    val flutterRate: Float,
    val flutterPhase: Float,
    val initialHeading: Float,
    val angularVelocity: Float,
    val paletteIndex: Int,
    val shapeIndex: Int,
    val widthScale: Float,
    val lengthScale: Float,
    val staticProgress: Float,
    val impactAge: Float,
    val settleDuration: Float,
    val settleLayer: Int,
    val restingHeading: Float,
)

/** Deterministic analytical snowflake; no mutable per-frame particle state. */
internal data class Snowflake(
    val seed: Int,
    val spawnX: Float,
    val depth: Float,
    val fallSpeed: Float,
    val entryDelay: Float,
    val lifetime: Float,
    val swayAmplitude: Float,
    val swayRate: Float,
    val swayPhase: Float,
    val spinRate: Float,
    val initialHeading: Float,
    val shapeIndex: Int,
    val sizeScale: Float,
    val staticProgress: Float,
    val settleDuration: Float,
    val settleLayer: Int,
)

private data class GlowingOrb(
    val baseX: Float,
    val baseY: Float,
    val radius: Float,
    val driftFreq: Float,
    val phase: Float,
    val amp: Float,
    val color: Color,
)

private class ParticleDrawCache {
    var builtForMinDimension = -1f
        private set

    val paths = arrayOfNulls<Path>(ParticleShape.values().size)
    var stroke: Stroke = Stroke()
    var glowStroke: Stroke = Stroke()
    var circleRadius = 0f

    fun ensure(minDimension: Float, particleSize: Float) {
        if (minDimension == builtForMinDimension) return
        builtForMinDimension = minDimension

        val r = particleSize * minDimension
        val coreWidth = (r * 0.08f).coerceAtLeast(3f)
        val roundedCorners = PathEffect.cornerPathEffect(r * 0.35f)
        stroke = Stroke(width = coreWidth, pathEffect = roundedCorners)
        glowStroke = Stroke(width = coreWidth * 2.6f, pathEffect = roundedCorners)
        circleRadius = r * 0.9f

        paths[ParticleShape.SQUARE.ordinal] = Path().apply {
            val sr = r * 0.8f
            moveTo(-sr, -sr); lineTo(sr, -sr); lineTo(sr, sr); lineTo(-sr, sr); close()
        }
        paths[ParticleShape.TRIANGLE.ordinal] = Path().apply {
            val tr = r * 1.15f
            val hDist = tr * 0.866f
            val vDist = tr * 0.5f
            moveTo(0f, -tr); lineTo(hDist, vDist); lineTo(-hDist, vDist); close()
        }
        paths[ParticleShape.PENTAGON.ordinal] = regularPolygon(r * 1.05f, 5)
        paths[ParticleShape.STAR.ordinal] = Path().apply {
            val str = r * 1.3f
            val points = 5
            for (i in 0 until (points * 2)) {
                val angle = (i * PI / points).toFloat() - (PI / 2).toFloat()
                val currentR = if (i % 2 == 0) str else str * 0.45f
                val px = currentR * cos(angle)
                val py = currentR * sin(angle)
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        paths[ParticleShape.HEXAGON.ordinal] = regularPolygon(r * 1.0f, 6)
        paths[ParticleShape.DIAMOND.ordinal] = Path().apply {
            val dr = r * 1.15f
            moveTo(0f, -dr); lineTo(dr, 0f); lineTo(0f, dr); lineTo(-dr, 0f); close()
        }
    }

    private fun regularPolygon(radius: Float, sides: Int): Path = Path().apply {
        for (i in 0 until sides) {
            val angle = (i * 2 * PI / sides).toFloat() - (PI / 2).toFloat()
            val px = radius * cos(angle)
            val py = radius * sin(angle)
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
}

/**
 * Platform Paths are built once from renderer-neutral coordinates. Their
 * obovate bodies, shallow off-centre clefts, and rounded attachment edges keep
 * the field recognisably petal-like rather than stamping heart icons.
 */
private class SakuraDrawCache {
    val petals = Array(SAKURA_PETAL_SILHOUETTES.size) { index ->
        sakuraPath(SAKURA_PETAL_SILHOUETTES[index].coordinates, shouldClose = true)
    }
    val highlight = sakuraPath(SAKURA_HIGHLIGHT_COORDINATES, shouldClose = false)
    val vein = sakuraPath(SAKURA_VEIN_COORDINATES, shouldClose = false)
    val outerGlowStroke = Stroke(width = 0.30f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val innerGlowStroke = Stroke(width = 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val highlightStroke = Stroke(width = 0.075f, cap = StrokeCap.Round)
    val veinStroke = Stroke(width = 0.045f, cap = StrokeCap.Round)
}

private fun sakuraPath(coordinates: FloatArray, shouldClose: Boolean): Path = Path().apply {
    require(coordinates.size >= 8 && (coordinates.size - 2) % 6 == 0)
    moveTo(coordinates[0], coordinates[1])
    var index = 2
    while (index < coordinates.size) {
        cubicTo(
            coordinates[index],
            coordinates[index + 1],
            coordinates[index + 2],
            coordinates[index + 3],
            coordinates[index + 4],
            coordinates[index + 5],
        )
        index += 6
    }
    if (shouldClose) close()
}

private class SnowDrawCache {
    val flakes = Array(SNOWFLAKE_GEOMETRIES.size) { geometryIndex ->
        Path().apply {
            val segments = SNOWFLAKE_GEOMETRIES[geometryIndex].segments
            var index = 0
            while (index < segments.size) {
                moveTo(segments[index], segments[index + 1])
                lineTo(segments[index + 2], segments[index + 3])
                index += 4
            }
        }
    }
    val outerGlowStroke = Stroke(width = 0.32f, cap = StrokeCap.Round)
    val glowStroke = Stroke(width = 0.19f, cap = StrokeCap.Round)
    val coreStroke = Stroke(width = 0.075f, cap = StrokeCap.Round)
}

/** Canvas-sized lightning paths and strokes, rebuilt only after a size change. */
private class DistantStormDrawCache {
    var builtForWidth = -1f
        private set
    var builtForHeight = -1f
        private set

    val leftBolt = Path()
    val rightBolt = Path()
    val leftBranches = Path()
    val rightBranches = Path()
    var haloStroke = Stroke()
    var glowStroke = Stroke()
    var coreStroke = Stroke()

    fun ensure(width: Float, height: Float) {
        if (width == builtForWidth && height == builtForHeight) return
        builtForWidth = width
        builtForHeight = height
        val unit = minOf(width, height)

        fun rebuild(path: Path, points: FloatArray) {
            path.reset()
            var index = 0
            while (index < points.size) {
                val x = points[index] * width
                val y = points[index + 1] * height
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                index += 2
            }
        }
        fun rebuildBranches(path: Path, branches: Array<FloatArray>) {
            path.reset()
            branches.forEach { points ->
                var index = 0
                while (index < points.size) {
                    val x = points[index] * width
                    val y = points[index + 1] * height
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    index += 2
                }
            }
        }
        rebuild(leftBolt, DISTANT_STORM_LEFT_BOLT)
        rebuild(rightBolt, DISTANT_STORM_RIGHT_BOLT)
        rebuildBranches(leftBranches, DISTANT_STORM_LEFT_BRANCHES)
        rebuildBranches(rightBranches, DISTANT_STORM_RIGHT_BRANCHES)
        haloStroke = Stroke(
            width = (unit * 0.036f).coerceAtLeast(5f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        glowStroke = Stroke(
            width = (unit * 0.014f).coerceAtLeast(2.6f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        coreStroke = Stroke(
            width = (unit * 0.0055f).coerceAtLeast(1.7f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
    }
}

/** Snow stays frosty on dark surfaces and switches to icy ink on light ones. */
internal data class SnowPalette(
    val bloom: Color,
    val core: Color,
    val baseAlpha: Float,
    val depthAlpha: Float,
    val bloomAlphaScale: Float,
    val usesDarkInk: Boolean,
)

internal fun snowPaletteFor(surface: Color): SnowPalette =
    if (surface.luminance() >= 0.45f) {
        SnowPalette(
            bloom = Color(0xFF76B4D7),
            core = Color(0xFF2F6F95),
            baseAlpha = 0.42f,
            depthAlpha = 0.38f,
            bloomAlphaScale = 0.42f,
            usesDarkInk = true,
        )
    } else {
        SnowPalette(
            bloom = Color(0xFFB7DDFF),
            core = Color(0xFFF4FAFF),
            baseAlpha = 0.20f,
            depthAlpha = 0.32f,
            bloomAlphaScale = 0.24f,
            usesDarkInk = false,
        )
    }

/** Storm clouds and lightning switch ink direction with the active surface. */
internal data class DistantStormPalette(
    val haze: Color,
    val cloud: Color,
    val cloudEdge: Color,
    val lightning: Color,
    val usesDarkInk: Boolean,
)

internal fun distantStormPaletteFor(surface: Color): DistantStormPalette =
    if (surface.luminance() >= 0.45f) {
        DistantStormPalette(
            haze = Color(0xFF6F8496),
            cloud = Color(0xFF3E566A),
            cloudEdge = Color(0xFF263F54),
            lightning = Color(0xFF315F82),
            usesDarkInk = true,
        )
    } else {
        DistantStormPalette(
            haze = Color(0xFF46647D),
            cloud = Color(0xFF718BA2),
            cloudEdge = Color(0xFF9CB1C2),
            lightning = Color(0xFFD5EDFF),
            usesDarkInk = false,
        )
    }

// Slightly deeper than the first implementation: still soft behind content,
// but saturated enough to remain recognisably pink in both light and dark UI.
private val SAKURA_FRONT_COLORS = arrayOf(
    Color(0xFFFF8EAD),
    Color(0xFFFFA9BF),
    Color(0xFFF27FA3),
    Color(0xFFFFD1DE),
    Color(0xFFE96F99),
)

private val SAKURA_VEIN_COLORS = arrayOf(
    Color(0xFFC83F6D),
    Color(0xFFD6557B),
    Color(0xFFB93463),
    Color(0xFFD56887),
    Color(0xFFB82F62),
)

// ---------------------------------------------------------------------------
// Entrance ("bloom") / exit transition support
// ---------------------------------------------------------------------------
// When the style changes, the incoming variant doesn't just appear: it blooms
// in with choreography that suits its character (constellation web grows out
// of a small centre web, orbs pop in small then spring up to size, shapes
// scale in with a twist, sakura petals begin their flight above the screen),
// while the outgoing variant fades away briefly instead of hard-cutting. All progress
// values are derived in the DRAW phase from the same unbounded frame clock
// that animates the styles — no extra animations, no recomposition.

/** Per-style bloom durations, in clock cycles (1 cycle = 30 s). */
private const val BLOOM_SHAPES_CYCLES = 1.8f / 30f
private const val BLOOM_CONSTELLATION_CYCLES = 2.4f / 30f
private const val BLOOM_SAKURA_CYCLES = 2.8f / 30f
private const val BLOOM_SNOW_CYCLES = 2.6f / 30f
private const val BLOOM_STORM_CYCLES = 2.4f / 30f
private const val BLOOM_ORBS_CYCLES = 2.0f / 30f

/** How long the outgoing style takes to fade away, in cycles. */
private const val FADE_OUT_CYCLES = 0.45f / 30f

private fun bloomCyclesFor(style: String): Float = when (style) {
    "constellation" -> BLOOM_CONSTELLATION_CYCLES
    "rain" -> BLOOM_SAKURA_CYCLES // Keep the persisted id; only the artwork changed.
    "snow" -> BLOOM_SNOW_CYCLES
    "storm" -> BLOOM_STORM_CYCLES
    "orbs" -> BLOOM_ORBS_CYCLES
    else -> BLOOM_SHAPES_CYCLES
}

private fun easeOutCubic(p: Float): Float {
    val q = 1f - p
    return 1f - q * q * q
}

/** Ease-out with a slight overshoot past 1 — the springy "pop" feel. */
private fun easeOutBack(p: Float): Float {
    val s = 1.70158f
    val q = p - 1f
    return 1f + (s + 1f) * q * q * q + s * q * q
}

/**
 * Staggered sub-progress: element [index] waits its (shuffled) turn inside the
 * shared 0..1 [appear] timeline. [window] is the fraction of the timeline used
 * for staggering starts; every element still finishes by appear == 1.
 */
private fun stagger(appear: Float, index: Int, count: Int, window: Float): Float {
    val order = ((index * 13) % count).toFloat() / count
    return ((appear - order * window) / (1f - window)).coerceIn(0f, 1f)
}

/**
 * Plain (non-snapshot) bookkeeping for the style transition. Composition
 * writes to it on style changes and the frame loop updates [clock]; nothing
 * here is observable state, so touching it never schedules recomposition.
 * UI-thread only.
 */
private class BackgroundTransition {
    /** Style currently blooming in / steady ("none" if the user opted out). */
    var shown: String = "none"

    /** Previous style still fading out, or null once it has finished. */
    var retiring: String? = null

    /** Clock timestamps (in cycles) for the bloom and the fade-out. */
    var bloomStart = 0f
    var retireStart = 0f

    /**
     * Original style-start times. Sakura uses its own age so a new selection
     * genuinely releases petals from above; a retiring field keeps moving from
     * the exact same trajectory while it fades.
     */
    var shownStyleStart = 0f
    var retiringStyleStart = 0f

    /** Latest clock value, mirrored from the frame loop as a plain var. */
    var clock = 0f
}

/**
 * Enhanced ambient background supporting multiple distinct visual variants
 * (Floating Shapes, Constellation Web, Sakura Rain, Snowfall, Distant Storm,
 * Glowing Orbs) plus an
 * optional interactive touch ripple / sparkle burst system.
 * `style = "none"` disables the effect entirely.
 *
 * Style switches are choreographed: the new variant blooms in (in a manner
 * suited to its style) while the old one fades away. After a switch to
 * "none" completes its fade-out, the frame loop shuts itself down and the
 * composable composes nothing — zero per-frame work, exactly as before.
 */
@Composable
fun AmbientBackground(
    modifier: Modifier = Modifier,
    style: String = "shapes", // "none" | "shapes" | "constellation" | "rain" | "snow" | "storm" | "orbs"
) {
    val trans = remember { BackgroundTransition() }
    // Whether the canvas + frame clock should exist at all. Starts true for a
    // real style, false for "none". The frame loop flips it back to false
    // once a fade-to-none has finished, which tears everything down.
    var engineActive by remember { mutableStateOf(style != "none") }

    if (trans.shown != style) {
        trans.retiring = trans.shown.takeIf { it != "none" }
        trans.retireStart = trans.clock
        trans.retiringStyleStart = trans.shownStyleStart
        trans.shown = style
        trans.bloomStart = trans.clock
        trans.shownStyleStart = trans.clock
        if (style != "none" || trans.retiring != null) engineActive = true
    }

    // "None" with nothing left to fade out: compose nothing (no canvas, no
    // frame clock, zero per-frame work).
    if (!engineActive) return

    val shapeParticles = remember { buildShapeParticles() }
    val constellationStars = remember { buildConstellationStars() }
    val sakuraPetals = remember { buildSakuraPetals() }
    val snowflakes = remember { buildSnowflakes() }
    val glowingOrbs = remember { buildGlowingOrbs() }
    val shapeCache = remember { ParticleDrawCache() }
    val sakuraCache = remember { SakuraDrawCache() }
    val snowCache = remember { SnowDrawCache() }
    val stormCache = remember { DistantStormDrawCache() }
    val ambientSurface = NazoBackground
    val snowPalette = remember(ambientSurface) { snowPaletteFor(ambientSurface) }
    val stormPalette = remember(ambientSurface) { distantStormPaletteFor(ambientSurface) }

    // Unbounded, monotonic animation clock (in "cycles": 1.0 = the old 30s
    // sweep, so every existing speed constant below keeps its exact pace).
    // A clock that only ever counts UP has no wrap point: the sin/cos and
    // modulo-based formulas are all continuous in t, making every background
    // a true endless loop. Keyed on engineActive so that if the engine is
    // ever restarted within the same composition, the loop relaunches;
    // trans.clock carries the time domain across relaunches so bloom/fade
    // timestamps stay valid.
    var timeCycles by remember { mutableFloatStateOf(0f) }
    // System "Remove animations": the ambient decoration is pure motion, so it
    // renders as a still image and the frame clock never starts (zero per-frame
    // work). Functional UI is unaffected — see ReducedMotion.kt.
    val reduceMotion = rememberSystemReduceMotion()
    LaunchedEffect(engineActive, reduceMotion) {
        if (!engineActive || reduceMotion) return@LaunchedEffect
        val baseCycles = trans.clock
        val startNanos = withFrameNanos { it }
        while (true) {
            val shutDown = withFrameNanos { now ->
                val t = baseCycles + (now - startNanos) / 30_000_000_000f
                trans.clock = t
                timeCycles = t
                // Once a switch to "none" has fully faded out, stop burning
                // frames (the composable then composes nothing at all).
                trans.shown == "none" && (t - trans.retireStart) > FADE_OUT_CYCLES * 1.5f
            }
            if (shutDown) {
                engineActive = false
                break
            }
        }
    }

    Canvas(modifier = modifier) {
        // Reduced motion: one static frame at the particles' base positions —
        // the decoration stays visible as a still image, nothing drifts, and no
        // bloom/fade choreography plays.
        if (reduceMotion) {
            trans.retiring = null
            if (trans.shown != "none") {
                drawAmbientStyle(
                    style = trans.shown,
                    t = 0f,
                    styleAgeSeconds = 0f,
                    appear = 1f,
                    master = 1f,
                    staticFrame = true,
                    shapeParticles = shapeParticles,
                    constellationStars = constellationStars,
                    sakuraPetals = sakuraPetals,
                    snowflakes = snowflakes,
                    glowingOrbs = glowingOrbs,
                    shapeCache = shapeCache,
                    sakuraCache = sakuraCache,
                    snowCache = snowCache,
                    stormCache = stormCache,
                    snowPalette = snowPalette,
                    stormPalette = stormPalette,
                )
            }
            return@Canvas
        }
        val t = timeCycles

        // Outgoing style: brief graceful fade instead of a hard cut.
        val retiring = trans.retiring
        if (retiring != null) {
            val fadeP = (t - trans.retireStart) / FADE_OUT_CYCLES
            if (fadeP >= 1f) {
                trans.retiring = null
            } else {
                val master = 1f - easeOutCubic(fadeP.coerceIn(0f, 1f))
                drawAmbientStyle(
                    style = retiring,
                    t = t,
                    styleAgeSeconds = (t - trans.retiringStyleStart) * 30f,
                    appear = 1f,
                    master = master,
                    staticFrame = false,
                    shapeParticles = shapeParticles,
                    constellationStars = constellationStars,
                    sakuraPetals = sakuraPetals,
                    snowflakes = snowflakes,
                    glowingOrbs = glowingOrbs,
                    shapeCache = shapeCache,
                    sakuraCache = sakuraCache,
                    snowCache = snowCache,
                    stormCache = stormCache,
                    snowPalette = snowPalette,
                    stormPalette = stormPalette,
                )
            }
        }

        // Incoming / steady style, blooming from 0 to 1 after every switch
        // (including the very first appearance).
        if (trans.shown != "none") {
            val appear = ((t - trans.bloomStart) / bloomCyclesFor(trans.shown)).coerceIn(0f, 1f)
            drawAmbientStyle(
                style = trans.shown,
                t = t,
                styleAgeSeconds = (t - trans.shownStyleStart) * 30f,
                appear = appear,
                master = 1f,
                staticFrame = false,
                shapeParticles = shapeParticles,
                constellationStars = constellationStars,
                sakuraPetals = sakuraPetals,
                snowflakes = snowflakes,
                glowingOrbs = glowingOrbs,
                shapeCache = shapeCache,
                sakuraCache = sakuraCache,
                snowCache = snowCache,
                stormCache = stormCache,
                snowPalette = snowPalette,
                stormPalette = stormPalette,
            )
        }
    }
}

/**
 * Draws one ambient style. [appear] is the bloom progress (0 = just switched
 * to, 1 = fully formed; every formula reduces to the classic steady-state
 * rendering at 1). [master] is a global alpha multiplier used to fade the
 * outgoing style during a switch.
 */
private fun DrawScope.drawAmbientStyle(
    style: String,
    t: Float,
    styleAgeSeconds: Float,
    appear: Float,
    master: Float,
    staticFrame: Boolean,
    shapeParticles: List<ShapeParticle>,
    constellationStars: List<ConstellationStar>,
    sakuraPetals: List<SakuraPetal>,
    snowflakes: List<Snowflake>,
    glowingOrbs: List<GlowingOrb>,
    shapeCache: ParticleDrawCache,
    sakuraCache: SakuraDrawCache,
    snowCache: SnowDrawCache,
    stormCache: DistantStormDrawCache,
    snowPalette: SnowPalette,
    stormPalette: DistantStormPalette,
) {
    when (style) {
        "constellation" -> drawConstellationWeb(constellationStars, t, appear, master)
        "rain" -> drawSakuraRain(
            petals = sakuraPetals,
            cache = sakuraCache,
            styleAgeSeconds = styleAgeSeconds,
            appear = appear,
            master = master,
            staticFrame = staticFrame,
        )
        "snow" -> drawSnowfall(
            snowflakes = snowflakes,
            cache = snowCache,
            palette = snowPalette,
            styleAgeSeconds = styleAgeSeconds,
            appear = appear,
            master = master,
            staticFrame = staticFrame,
        )
        "storm" -> drawDistantStorm(
            cache = stormCache,
            palette = stormPalette,
            seconds = styleAgeSeconds,
            appear = appear,
            master = master,
            staticFrame = staticFrame,
        )
        "orbs" -> drawGlowingOrbsStyle(glowingOrbs, t, appear, master)
        else -> drawFloatingShapes(shapeParticles, shapeCache, t, appear, master)
    }
}

private fun DrawScope.drawConstellationWeb(
    stars: List<ConstellationStar>,
    t: Float,
    appear: Float,
    master: Float,
) {
    // --- CONSTELLATION WEB STYLE ---
    // Bloom: the web starts as a SMALL web near the centre of the screen
    // (~22% spread) and grows outward to full size, stars popping in one
    // after another and the links strengthening as it expands.
    val w = size.width
    val h = size.height
    val minDimension = if (w < h) w else h
    val maxDist = minDimension * 0.45f

    val growth = easeOutCubic(appear)
    val spread = 0.22f + 0.78f * growth
    val lineStrength = 0.5f + 0.5f * growth
    val cx0 = w * 0.5f
    val cy0 = h * 0.5f

    // Per-star staggered entrance progress (eased) and screen positions.
    // At appear == 1 spread == 1 and every entry == 1, i.e. classic rendering.
    val entrance = FloatArray(stars.size)
    val starPositions = ArrayList<Offset>(stars.size)
    for (i in stars.indices) {
        val s = stars[i]
        entrance[i] = easeOutCubic(stagger(appear, i, stars.size, 0.55f))
        val xFull = (s.fracX * w + t * s.vx * w * 1.5f).let { ((it % w) + w) % w }
        val yFull = (s.fracY * h + t * s.vy * h * 1.5f).let { ((it % h) + h) % h }
        starPositions.add(Offset(cx0 + (xFull - cx0) * spread, cy0 + (yFull - cy0) * spread))
    }

    // Draw connecting lines first
    for (i in starPositions.indices) {
        if (entrance[i] <= 0f) continue
        for (j in i + 1 until starPositions.size) {
            if (entrance[j] <= 0f) continue
            val p1 = starPositions[i]
            val p2 = starPositions[j]
            val dist = hypot(p2.x - p1.x, p2.y - p1.y)
            if (dist < maxDist) {
                val pair = if (entrance[i] < entrance[j]) entrance[i] else entrance[j]
                val alpha = (1f - (dist / maxDist)) * 0.4f * pair * lineStrength * master
                drawLine(
                    color = NazoPrimary.copy(alpha = alpha),
                    start = p1,
                    end = p2,
                    strokeWidth = 2f,
                )
            }
        }
    }

    // Draw stars
    for (i in stars.indices) {
        val e = entrance[i]
        if (e <= 0f) continue
        val s = stars[i]
        val pos = starPositions[i]
        val scale = 0.3f + 0.7f * e
        val pulse = (sin(t * s.pulseFreq * 35f + s.pulsePhase) * 0.4f + 0.6f).coerceIn(0.2f, 1f)
        drawCircle(
            color = NazoPrimary.copy(alpha = 0.35f * pulse * e * master),
            radius = s.radius * 2.5f * scale,
            center = pos,
        )
        drawCircle(
            color = NazoPrimary.copy(alpha = 0.9f * pulse * e * master),
            radius = s.radius * 1.2f * scale,
            center = pos,
        )
    }
}

/**
 * Distance travelled in screen heights by a light petal under linear drag.
 * It begins at [initialVelocity] and asymptotically approaches
 * [terminalVelocity], avoiding both rain-like constant motion and unbounded
 * gravity acceleration.
 */
internal fun sakuraFallDistance(
    seconds: Float,
    initialVelocity: Float,
    terminalVelocity: Float,
    dragTime: Float,
): Float {
    if (seconds <= 0f) return 0f
    return terminalVelocity * seconds -
        (terminalVelocity - initialVelocity) * dragTime * (1f - exp(-seconds / dragTime))
}

/**
 * Integrated shared wind field, in screen widths. Differencing this function
 * between two moments produces a coherent breeze with slow gusts: petals turn
 * together without moving as one rigid sheet.
 */
internal fun sakuraWindDisplacement(seconds: Float): Float =
    seconds * 0.010f +
        sin(seconds * 0.33f) * 0.035f +
        sin(seconds * 0.79f + 1.4f) * 0.014f

private fun sakuraCycleJitter(seed: Int, cycle: Int): Float {
    var bits = seed * 1_103_515_245 + cycle * 12_345
    bits = bits xor (bits ushr 16)
    return (bits and 0xFFFF) / 65_535f
}

internal fun sakuraImpactAge(
    initialVelocity: Float,
    terminalVelocity: Float,
    dragTime: Float,
    targetDistance: Float,
    upperBound: Float,
): Float {
    var low = 0f
    var high = upperBound.coerceAtLeast(0f)
    repeat(24) {
        val middle = (low + high) * 0.5f
        if (sakuraFallDistance(middle, initialVelocity, terminalVelocity, dragTime) < targetDistance) {
            low = middle
        } else {
            high = middle
        }
    }
    return (low + high) * 0.5f
}

private fun sakuraXFraction(
    petal: SakuraPetal,
    age: Float,
    cycleStart: Float,
    cycle: Int,
): Float {
    val flutterAngle = age * petal.flutterRate * (2f * PI.toFloat()) + petal.flutterPhase
    val wind = (sakuraWindDisplacement(cycleStart + age) - sakuraWindDisplacement(cycleStart)) *
        (0.70f + petal.depth * 0.55f)
    val meander = petal.meanderAmplitude * (
        sin(age * petal.meanderRate + petal.meanderPhase) - sin(petal.meanderPhase)
    )
    val flutterDrift = 0.008f * (
        sin(flutterAngle * 0.52f + petal.meanderPhase) -
            sin(petal.flutterPhase * 0.52f + petal.meanderPhase)
    )
    val spawnJitter = (sakuraCycleJitter(petal.seed, cycle) - 0.5f) * 0.16f
    return petal.spawnX + spawnJitter + wind + meander + flutterDrift
}

private fun DrawScope.drawSakuraArtwork(
    petal: SakuraPetal,
    cache: SakuraDrawCache,
    x: Float,
    y: Float,
    heading: Float,
    edgeScale: Float,
    scale: Float,
    alpha: Float,
    face: Float,
    unit: Float,
    lengthCompression: Float = 1f,
    glowStrength: Float = 1f,
) {
    if (alpha <= 0.001f) return
    val canvas = drawContext.canvas
    val petalSize = unit * (0.014f + petal.depth * 0.020f)
    val palette = petal.paletteIndex % SAKURA_FRONT_COLORS.size
    val silhouette = cache.petals[petal.shapeIndex % cache.petals.size]

    canvas.save()
    canvas.translate(x, y)
    canvas.rotate(heading)
    canvas.scale(
        petalSize * edgeScale * scale * petal.widthScale,
        petalSize * scale * petal.lengthScale * lengthCompression,
    )
    val proximity = nearbySakuraGlow(petal.depth) * glowStrength
    if (proximity > 0.001f) {
        drawPath(
            path = silhouette,
            color = SAKURA_FRONT_COLORS[palette].copy(alpha = alpha * proximity * 0.07f),
            style = cache.outerGlowStroke,
        )
        drawPath(
            path = silhouette,
            color = SAKURA_FRONT_COLORS[palette].copy(alpha = alpha * proximity * 0.11f),
            style = cache.innerGlowStroke,
        )
    }
    drawPath(
        path = silhouette,
        color = SAKURA_VEIN_COLORS[palette].copy(alpha = alpha * 0.62f),
    )
    canvas.scale(0.93f, 0.93f)
    drawPath(
        path = silhouette,
        color = SAKURA_FRONT_COLORS[palette].copy(alpha = alpha),
    )
    if (face > 0.30f) {
        drawPath(
            path = cache.highlight,
            color = Color.White.copy(alpha = alpha * 0.46f * face),
            style = cache.highlightStroke,
        )
        drawPath(
            path = cache.vein,
            color = SAKURA_VEIN_COLORS[palette].copy(alpha = alpha * 0.82f),
            style = cache.veinStroke,
        )
    }
    canvas.restore()
}

private fun DrawScope.drawSettledSakura(
    petal: SakuraPetal,
    cache: SakuraDrawCache,
    cycle: Int,
    cycleStart: Float,
    settleAge: Float,
    globalEntrance: Float,
    master: Float,
    unit: Float,
) {
    if (settleAge < 0f || settleAge >= petal.settleDuration) return
    val landingX = sakuraXFraction(petal, petal.impactAge, cycleStart, cycle)
    if (landingX < -0.04f || landingX > 1.04f) return

    val progress = (settleAge / petal.settleDuration).coerceIn(0f, 1f)
    val remaining = 1f - progress
    val bounce = abs(sin(settleAge * 4.8f)) * exp(-settleAge * 2.2f) * 0.012f
    val slideDirection = if ((petal.seed and 1) == 0) -1f else 1f
    val slide = slideDirection * (1f - exp(-settleAge * 1.6f)) * 0.010f
    val restingY = 0.988f - petal.settleLayer * 0.006f - bounce
    val baseAlpha = 0.14f + petal.depth * 0.20f
    drawSakuraArtwork(
        petal = petal,
        cache = cache,
        x = (landingX + slide) * size.width,
        y = restingY * size.height,
        heading = petal.restingHeading + sin(settleAge * 3f) * exp(-settleAge * 2f) * 8f,
        edgeScale = 0.72f,
        scale = 0.90f,
        alpha = baseAlpha * remaining * remaining * globalEntrance * master,
        face = 0.82f,
        unit = unit,
        lengthCompression = 0.78f,
        glowStrength = 0f,
    )
}

private fun DrawScope.drawSakuraRain(
    petals: List<SakuraPetal>,
    cache: SakuraDrawCache,
    styleAgeSeconds: Float,
    appear: Float,
    master: Float,
    staticFrame: Boolean,
) {
    // Existing flight physics remain analytical and unchanged. At the lower
    // edge, a bounded second rendering settles briefly, slides, and fades while
    // the next flight can begin on schedule; no pile state is mutated per frame.
    val w = size.width
    val h = size.height
    val unit = if (w < h) w else h
    val globalEntrance = if (staticFrame) 1f else easeOutCubic((appear * 1.45f).coerceIn(0f, 1f))

    for (petal in petals) {
        val elapsed = if (staticFrame) {
            petal.staticProgress * petal.lifetime
        } else {
            styleAgeSeconds - petal.entryDelay
        }
        if (elapsed < 0f) continue

        val cycle = if (staticFrame) 0 else floor(elapsed / petal.lifetime).toInt()
        val age = if (staticFrame) elapsed else elapsed - cycle * petal.lifetime
        val cycleStart = if (staticFrame) 0f else styleAgeSeconds - age

        if (staticFrame && (petal.seed and 3) == 0) {
            drawSettledSakura(
                petal = petal,
                cache = cache,
                cycle = 0,
                cycleStart = 0f,
                settleAge = petal.settleDuration * (0.18f + petal.staticProgress * 0.44f),
                globalEntrance = 1f,
                master = master,
                unit = unit,
            )
            continue
        }

        if (!staticFrame) {
            drawSettledSakura(
                petal = petal,
                cache = cache,
                cycle = cycle,
                cycleStart = cycleStart,
                settleAge = age - petal.impactAge,
                globalEntrance = globalEntrance,
                master = master,
                unit = unit,
            )
            if (cycle > 0) {
                drawSettledSakura(
                    petal = petal,
                    cache = cache,
                    cycle = cycle - 1,
                    cycleStart = cycleStart - petal.lifetime,
                    settleAge = age + petal.lifetime - petal.impactAge,
                    globalEntrance = globalEntrance,
                    master = master,
                    unit = unit,
                )
            }
        }

        if (age >= petal.impactAge) continue
        val birth = easeOutCubic((age / 0.72f).coerceIn(0f, 1f))
        val flutterAngle = age * petal.flutterRate * (2f * PI.toFloat()) + petal.flutterPhase
        val lift = (sin(flutterAngle) - sin(petal.flutterPhase)) *
            (0.008f + (1f - petal.depth) * 0.007f)
        val yFraction = -0.075f + sakuraFallDistance(
            seconds = age,
            initialVelocity = petal.initialVelocity,
            terminalVelocity = petal.terminalVelocity,
            dragTime = petal.dragTime,
        ) + lift
        val xFraction = sakuraXFraction(petal, age, cycleStart, cycle)

        // Nothing wraps across a side; off-screen paths remain out until the
        // next natural release above the canvas.
        if (xFraction < -0.14f || xFraction > 1.14f) continue

        val face = abs(cos(flutterAngle))
        val edgeScale = 0.16f + face * 0.84f
        val birthScale = 0.48f + birth * 0.52f
        val exitScale = 0.78f + master * 0.22f
        val alpha = (0.16f + petal.depth * 0.23f) *
            (0.74f + face * 0.26f) * birth * globalEntrance * master
        val heading = petal.initialHeading + petal.angularVelocity * age +
            sin(age * petal.meanderRate + petal.meanderPhase) * 24f +
            sin(flutterAngle) * 7f
        drawSakuraArtwork(
            petal = petal,
            cache = cache,
            x = xFraction * w,
            y = yFraction * h,
            heading = heading,
            edgeScale = edgeScale,
            scale = birthScale * exitScale,
            alpha = alpha,
            face = face,
            unit = unit,
        )
    }
}

internal fun snowWindDisplacement(seconds: Float): Float =
    seconds * 0.0035f +
        sin(seconds * 0.24f + 0.8f) * 0.028f +
        sin(seconds * 0.67f) * 0.010f

private fun snowXFraction(
    flake: Snowflake,
    age: Float,
    cycleStart: Float,
    cycle: Int,
): Float {
    val wind = (snowWindDisplacement(cycleStart + age) - snowWindDisplacement(cycleStart)) *
        (0.55f + flake.depth * 0.55f)
    val sway = flake.swayAmplitude * (
        sin(age * flake.swayRate + flake.swayPhase) - sin(flake.swayPhase)
    )
    val jitter = (sakuraCycleJitter(flake.seed, cycle) - 0.5f) * 0.12f
    return flake.spawnX + jitter + wind + sway
}

private fun DrawScope.drawSnowflakeArtwork(
    flake: Snowflake,
    cache: SnowDrawCache,
    palette: SnowPalette,
    x: Float,
    y: Float,
    heading: Float,
    scale: Float,
    alpha: Float,
    unit: Float,
) {
    if (alpha <= 0.001f) return
    val path = cache.flakes[flake.shapeIndex % cache.flakes.size]
    val radius = unit * (0.0065f + flake.depth * 0.0065f) * flake.sizeScale * scale
    val canvas = drawContext.canvas
    canvas.save()
    canvas.translate(x, y)
    canvas.rotate(heading)
    canvas.scale(radius, radius)
    drawPath(
        path = path,
        color = palette.bloom.copy(alpha = alpha * palette.bloomAlphaScale * 0.34f),
        style = cache.outerGlowStroke,
    )
    drawPath(
        path = path,
        color = palette.bloom.copy(alpha = alpha * palette.bloomAlphaScale),
        style = cache.glowStroke,
    )
    drawPath(
        path = path,
        color = palette.core.copy(alpha = alpha),
        style = cache.coreStroke,
    )
    canvas.restore()
}

private fun DrawScope.drawSnowfall(
    snowflakes: List<Snowflake>,
    cache: SnowDrawCache,
    palette: SnowPalette,
    styleAgeSeconds: Float,
    appear: Float,
    master: Float,
    staticFrame: Boolean,
) {
    val w = size.width
    val h = size.height
    val unit = minOf(w, h)
    val entrance = if (staticFrame) 1f else easeOutCubic((appear * 1.35f).coerceIn(0f, 1f))

    for (index in snowflakes.indices) {
        val flake = snowflakes[index]
        val elapsed = if (staticFrame) {
            flake.staticProgress * flake.lifetime
        } else {
            styleAgeSeconds - flake.entryDelay
        }
        if (elapsed < 0f) continue

        val cycle = if (staticFrame) 0 else floor(elapsed / flake.lifetime).toInt()
        val age = if (staticFrame) elapsed else elapsed - cycle * flake.lifetime
        val cycleStart = if (staticFrame) 0f else styleAgeSeconds - age
        val alpha = (palette.baseAlpha + flake.depth * palette.depthAlpha) * entrance * master

        val shouldShowStaticRest = staticFrame && index % 5 == 0
        val settleAge = when {
            shouldShowStaticRest -> flake.settleDuration * (0.16f + flake.staticProgress * 0.52f)
            !staticFrame && cycle > 0 -> age
            else -> -1f
        }
        if (settleAge >= 0f && settleAge < flake.settleDuration) {
            val landingCycle = if (staticFrame) 0 else cycle - 1
            val landingStart = if (staticFrame) 0f else cycleStart - flake.lifetime
            val landingX = snowXFraction(flake, flake.lifetime, landingStart, landingCycle)
            if (landingX >= -0.03f && landingX <= 1.03f) {
                val progress = settleAge / flake.settleDuration
                val remaining = 1f - progress
                val bounce = abs(sin(settleAge * 5.4f)) * exp(-settleAge * 2.5f) * 0.008f
                val slideDirection = if ((flake.seed and 1) == 0) -1f else 1f
                val slide = slideDirection * (1f - exp(-settleAge * 1.8f)) * 0.006f
                val landingHeading = flake.initialHeading + flake.spinRate * flake.lifetime
                drawSnowflakeArtwork(
                    flake = flake,
                    cache = cache,
                    palette = palette,
                    x = (landingX + slide) * w,
                    y = (0.990f - flake.settleLayer * 0.005f - bounce) * h,
                    heading = landingHeading +
                        sin(settleAge * 3.4f) * exp(-settleAge * 2.2f) * 7f,
                    scale = 0.88f,
                    alpha = alpha * remaining * remaining,
                    unit = unit,
                )
            }
        }

        if (shouldShowStaticRest) continue
        val birth = easeOutCubic((age / 0.65f).coerceIn(0f, 1f))
        val yFraction = -0.07f + age * flake.fallSpeed +
            sin(age * flake.swayRate * 0.63f + flake.swayPhase) * 0.006f
        val xFraction = snowXFraction(flake, age, cycleStart, cycle)
        if (xFraction < -0.08f || xFraction > 1.08f || yFraction > 1.02f) continue
        drawSnowflakeArtwork(
            flake = flake,
            cache = cache,
            palette = palette,
            x = xFraction * w,
            y = yFraction * h,
            heading = flake.initialHeading + flake.spinRate * age,
            scale = 0.55f + birth * 0.45f,
            alpha = alpha * birth,
            unit = unit,
        )
    }
}

/**
 * A shallow cloud bank with rare full-height lightning. The bolt and its
 * branches cross the canvas dramatically, but the glow stays localized to the
 * strike instead of flashing a full-screen white layer.
 */
private fun DrawScope.drawDistantStorm(
    cache: DistantStormDrawCache,
    palette: DistantStormPalette,
    seconds: Float,
    appear: Float,
    master: Float,
    staticFrame: Boolean,
) {
    val w = size.width
    val h = size.height
    val unit = minOf(w, h)
    cache.ensure(w, h)
    val entrance = if (staticFrame) 1f else easeOutCubic(appear)
    val alpha = entrance * master
    if (alpha <= 0.001f) return
    val cloudSeconds = if (staticFrame) 0f else seconds

    DISTANT_STORM_CLOUDS.forEachIndexed { index, cloud ->
        val radius = unit * cloud.radiusFraction
        val x = distantStormCloudX(cloud, cloudSeconds) * w
        val y = cloud.yFraction * h
        val cloudAlpha = cloud.alpha * alpha
        drawCircle(
            color = palette.haze.copy(alpha = cloudAlpha * 0.24f),
            radius = radius * 1.34f,
            center = Offset(x, y),
        )
        drawCircle(
            color = palette.cloud.copy(alpha = cloudAlpha),
            radius = radius,
            center = Offset(x, y),
        )
        if (index % 2 == 0) {
            drawCircle(
                color = palette.cloudEdge.copy(alpha = cloudAlpha * 0.24f),
                radius = radius * 0.64f,
                center = Offset(x - radius * 0.12f, y - radius * 0.13f),
            )
        }
    }

    val flash = if (staticFrame) 0.09f else distantStormFlashStrength(seconds)
    if (flash <= 0.001f) return
    val useRightBolt = if (staticFrame) true else distantStormUsesRightBolt(seconds)
    val bolt = if (useRightBolt) cache.rightBolt else cache.leftBolt
    val branches = if (useRightBolt) cache.rightBranches else cache.leftBranches

    // Three localized pools carry the pulse down the screen with the strike.
    repeat(3) { index ->
        val progress = index / 2f
        val xFraction = if (useRightBolt) {
            0.78f - progress * 0.19f
        } else {
            0.22f + progress * 0.19f
        }
        val center = Offset(xFraction * w, (0.18f + progress * 0.64f) * h)
        drawCircle(
            color = palette.lightning.copy(alpha = 0.075f * flash * alpha),
            radius = unit * (0.38f - progress * 0.07f),
            center = center,
        )
        drawCircle(
            color = palette.lightning.copy(alpha = 0.11f * flash * alpha),
            radius = unit * (0.20f - progress * 0.035f),
            center = center,
        )
    }

    drawPath(
        path = bolt,
        color = palette.lightning.copy(alpha = 0.22f * flash * alpha),
        style = cache.haloStroke,
    )
    drawPath(
        path = branches,
        color = palette.lightning.copy(alpha = 0.14f * flash * alpha),
        style = cache.haloStroke,
    )
    drawPath(
        path = bolt,
        color = palette.lightning.copy(alpha = 0.42f * flash * alpha),
        style = cache.glowStroke,
    )
    drawPath(
        path = branches,
        color = palette.lightning.copy(alpha = 0.30f * flash * alpha),
        style = cache.glowStroke,
    )
    drawPath(
        path = bolt,
        color = palette.lightning.copy(alpha = 0.98f * flash * alpha),
        style = cache.coreStroke,
    )
    drawPath(
        path = branches,
        color = palette.lightning.copy(alpha = 0.76f * flash * alpha),
        style = cache.coreStroke,
    )
}

private fun DrawScope.drawGlowingOrbsStyle(
    orbs: List<GlowingOrb>,
    t: Float,
    appear: Float,
    master: Float,
) {
    // --- GLOWING ORBS STYLE ---
    // Bloom: each orb pops in as a small ball (quick), then springs up to
    // full size with a slight overshoot — staggered so they arrive in turn.
    val w = size.width
    val h = size.height
    for (i in orbs.indices) {
        val orb = orbs[i]
        val p = stagger(appear, i, orbs.size, 0.45f)
        if (p <= 0f) continue
        val popP = (p / 0.22f).coerceAtMost(1f)
        val growP = ((p - 0.22f) / 0.78f).coerceIn(0f, 1f)
        val scale = 0.28f * easeOutCubic(popP) + 0.72f * easeOutBack(growP)
        val fadeIn = easeOutCubic(popP)

        val driftX = sin(t * orb.driftFreq * PI.toFloat() * 2f + orb.phase) * orb.amp
        val driftY = cos(t * orb.driftFreq * PI.toFloat() * 2f + orb.phase * 1.3f) * orb.amp
        val cx = (orb.baseX + driftX).coerceIn(0.1f, 0.9f) * w
        val cy = (orb.baseY + driftY).coerceIn(0.1f, 0.9f) * h
        drawCircle(
            color = orb.color.copy(alpha = 0.035f * fadeIn * master),
            radius = orb.radius * 2.70f * scale,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = orb.color.copy(alpha = 0.080f * fadeIn * master),
            radius = orb.radius * 1.75f * scale,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = orb.color.copy(alpha = 0.20f * fadeIn * master),
            radius = orb.radius * scale,
            center = Offset(cx, cy),
        )
    }
}

private fun DrawScope.drawFloatingShapes(
    shapeParticles: List<ShapeParticle>,
    cache: ParticleDrawCache,
    t: Float,
    appear: Float,
    master: Float,
) {
    // --- CLASSIC FLOATING SHAPES (default "shapes") ---
    // Bloom: each shape scales up from nothing with a springy overshoot and
    // a small entrance twist, one after another.
    val w = size.width
    val h = size.height
    val minDimension = if (w < h) w else h
    val canvas = drawContext.canvas
    cache.ensure(minDimension, shapeParticles[0].size)

    for (i in shapeParticles.indices) {
        val p = shapeParticles[i]
        val entry = stagger(appear, i, shapeParticles.size, 0.5f)
        if (entry <= 0f) continue
        val scale = easeOutBack(entry)
        val twist = (1f - easeOutCubic(entry)) * 120f
        val fadeIn = (entry * 2f).coerceAtMost(1f)

        val driftX = sin(t * p.driftFreqX * PI.toFloat() * 2f + p.phaseX) * p.ampX
        val driftY = cos(t * p.driftFreqY * PI.toFloat() * 2f + p.phaseY) * p.ampY

        val cx = (p.baseX + driftX).coerceIn(0.05f, 0.95f) * w
        val cy = (p.baseY + driftY).coerceIn(0.05f, 0.95f) * h

        val color = when (p.shape) {
            ParticleShape.CIRCLE -> NazoPrimary
            ParticleShape.SQUARE -> NazoSuccess
            ParticleShape.TRIANGLE -> NazoError
            ParticleShape.PENTAGON -> Color(0xFF4FA4FF)
            ParticleShape.STAR -> Color(0xFFFFA726)
            ParticleShape.HEXAGON -> Color(0xFF9C6ADE)
            ParticleShape.DIAMOND -> Color(0xFF26A69A)
        }.copy(alpha = p.baseAlpha * fadeIn * master)
        val glowColor = color.copy(alpha = color.alpha * 0.30f)

        if (p.shape == ParticleShape.CIRCLE) {
            drawCircle(
                color = glowColor,
                radius = cache.circleRadius * scale,
                center = Offset(cx, cy),
                style = cache.glowStroke,
            )
            drawCircle(
                color = color,
                radius = cache.circleRadius * scale,
                center = Offset(cx, cy),
                style = cache.stroke,
            )
        } else {
            val path = cache.paths[p.shape.ordinal] ?: continue
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(t * p.rotSpeed * 360f + twist)
            if (scale != 1f) canvas.scale(scale, scale)
            drawPath(path = path, color = glowColor, style = cache.glowStroke)
            drawPath(path = path, color = color, style = cache.stroke)
            canvas.restore()
        }
    }
}

private fun buildShapeParticles(): List<ShapeParticle> {
    val random = Random(2027)
    val shapes = ParticleShape.values()
    return List(7) { i ->
        val col = i % 3
        val row = i / 3
        val baseX = (col + 0.5f) / 3f + (random.nextFloat() * 0.2f - 0.1f)
        val baseY = (row + 0.5f) / 3f + (random.nextFloat() * 0.2f - 0.1f)
        ShapeParticle(
            baseX = baseX,
            baseY = baseY,
            size = 0.10f,
            shape = shapes[i],
            driftFreqX = 1f + random.nextFloat() * 2f,
            driftFreqY = 1f + random.nextFloat() * 2f,
            phaseX = random.nextFloat() * (2f * PI.toFloat()),
            phaseY = random.nextFloat() * (2f * PI.toFloat()),
            ampX = 0.08f + random.nextFloat() * 0.07f,
            ampY = 0.08f + random.nextFloat() * 0.07f,
            rotSpeed = (random.nextFloat() * 2.0f + 0.5f) * (if (random.nextBoolean()) 1f else -1f),
            baseAlpha = 0.08f + random.nextFloat() * 0.10f
        )
    }
}

private fun buildConstellationStars(): List<ConstellationStar> {
    val random = Random(3033)
    return List(32) {
        ConstellationStar(
            fracX = random.nextFloat(),
            fracY = random.nextFloat(),
            vx = (random.nextFloat() - 0.5f) * 0.4f,
            vy = (random.nextFloat() - 0.5f) * 0.4f,
            radius = 3f + random.nextFloat() * 3.5f,
            pulseFreq = 1.2f + random.nextFloat() * 2f,
            pulsePhase = random.nextFloat() * (2f * PI.toFloat()),
        )
    }
}

private const val SAKURA_STREAM_OVERLAP_SECONDS = 0.55f

internal fun buildSakuraPetals(): List<SakuraPetal> {
    val random = Random(4044)
    val unscheduled = List(28) { index ->
        val depth = 0.16f + random.nextFloat() * 0.84f
        val terminalVelocity = 0.040f + depth * 0.047f
        val initialVelocity = terminalVelocity * (0.22f + random.nextFloat() * 0.18f)
        val dragTime = 0.75f + random.nextFloat() * 0.90f
        // The exponential term is effectively settled by the lower edge. This
        // duration places the reset below the canvas, never in view.
        val lifetime = (1.205f + (terminalVelocity - initialVelocity) * dragTime) /
            terminalVelocity
        // Retain the original deterministic random sequence and use the former
        // short-burst delay as a tiny organic offset in the new stream schedule.
        val entryJitterSource = if (index < 2) {
            index * 0.16f
        } else {
            0.18f + index / 27f * 3.45f + random.nextFloat() * 0.20f
        }
        val seed = random.nextInt()
        val impactAge = sakuraImpactAge(
            initialVelocity = initialVelocity,
            terminalVelocity = terminalVelocity,
            dragTime = dragTime,
            targetDistance = 1.055f,
            upperBound = lifetime,
        )
        SakuraPetal(
            seed = seed,
            spawnX = -0.10f + random.nextFloat() * 1.12f,
            depth = depth,
            initialVelocity = initialVelocity,
            terminalVelocity = terminalVelocity,
            dragTime = dragTime,
            entryDelay = entryJitterSource,
            lifetime = lifetime,
            meanderAmplitude = 0.025f + random.nextFloat() * 0.050f,
            meanderRate = 0.38f + random.nextFloat() * 0.58f,
            meanderPhase = random.nextFloat() * (2f * PI.toFloat()),
            flutterRate = 0.42f + random.nextFloat() * 0.72f,
            flutterPhase = random.nextFloat() * (2f * PI.toFloat()),
            initialHeading = random.nextFloat() * 360f,
            angularVelocity = (12f + random.nextFloat() * 22f) *
                (if (random.nextBoolean()) 1f else -1f),
            paletteIndex = random.nextInt(SAKURA_FRONT_COLORS.size),
            shapeIndex = random.nextInt(4),
            widthScale = 0.88f + random.nextFloat() * 0.24f,
            lengthScale = 0.92f + random.nextFloat() * 0.18f,
            staticProgress = 0.08f + random.nextFloat() * 0.84f,
            impactAge = impactAge,
            settleDuration = 4.8f + ((seed ushr 8) and 0xFF) / 255f * 2.8f,
            settleLayer = (seed ushr 18).and(0x3),
            restingHeading = 62f + ((seed ushr 22) and 0xFF) / 255f * 56f,
        )
    }

    // The old entrance emitted all 28 petals in under four seconds, then had
    // nothing left to spawn until the first one completed a 14–27 second fall.
    // Schedule first flights across the quickest petal's full journey instead.
    // That quickest petal respawns half a second after the final first-flight
    // event, so the opening cascade joins the endless stream without a gap.
    val emissionOrder = unscheduled.sortedBy { it.lifetime }
    val streamWindow = (emissionOrder.first().lifetime - SAKURA_STREAM_OVERLAP_SECONDS)
        .coerceAtLeast(1f)
    val lastIndex = emissionOrder.lastIndex
    val scheduled = emissionOrder.mapIndexed { position, petal ->
        val evenDelay = position.toFloat() / lastIndex * streamWindow
        val jitter = (((petal.entryDelay * 5.37f) % 1f) - 0.5f) * 0.18f
        val scheduledDelay = when (position) {
            0 -> 0f
            lastIndex -> streamWindow
            else -> (evenDelay + jitter).coerceIn(0f, streamWindow)
        }
        petal.copy(entryDelay = scheduledDelay)
    }

    return scheduled.sortedBy { it.depth } // Painter's order: distant petals behind near ones.
}

private const val SNOW_STREAM_OVERLAP_SECONDS = 0.45f

internal fun buildSnowflakes(): List<Snowflake> {
    val random = Random(6066)
    val unscheduled = List(34) { index ->
        val depth = 0.14f + random.nextFloat() * 0.86f
        val fallSpeed = 0.043f + depth * 0.041f
        val lifetime = 1.07f / fallSpeed
        val seed = random.nextInt()
        Snowflake(
            seed = seed,
            spawnX = -0.06f + random.nextFloat() * 1.12f,
            depth = depth,
            fallSpeed = fallSpeed,
            entryDelay = index / 33f,
            lifetime = lifetime,
            swayAmplitude = 0.014f + depth * 0.022f + random.nextFloat() * 0.020f,
            swayRate = 0.38f + depth * 0.28f + random.nextFloat() * 0.42f,
            swayPhase = random.nextFloat() * (2f * PI.toFloat()),
            spinRate = (7f + depth * 15f + random.nextFloat() * 14f) *
                (if (random.nextBoolean()) 1f else -1f),
            initialHeading = random.nextFloat() * 360f,
            shapeIndex = random.nextInt(SNOWFLAKE_GEOMETRIES.size),
            sizeScale = 0.82f + random.nextFloat() * 0.38f,
            staticProgress = 0.06f + random.nextFloat() * 0.88f,
            settleDuration = 5.2f + ((seed ushr 7) and 0xFF) / 255f * 3.2f,
            settleLayer = (seed ushr 17).and(0x3),
        )
    }

    val emissionOrder = unscheduled.sortedBy { it.lifetime }
    val streamWindow = (emissionOrder.first().lifetime - SNOW_STREAM_OVERLAP_SECONDS)
        .coerceAtLeast(1f)
    val lastIndex = emissionOrder.lastIndex
    val scheduled = emissionOrder.mapIndexed { position, flake ->
        val delay = when (position) {
            0 -> 0f
            lastIndex -> streamWindow
            else -> position.toFloat() / lastIndex * streamWindow
        }
        flake.copy(entryDelay = delay)
    }
    return scheduled.sortedBy { it.depth }
}

private fun buildGlowingOrbs(): List<GlowingOrb> {
    val random = Random(5055)
    val colors = listOf(NazoPrimary, NazoSuccess, Color(0xFF9C6ADE), Color(0xFFFFA726))
    return List(4) { i ->
        GlowingOrb(
            baseX = 0.2f + (i * 0.2f),
            baseY = 0.25f + ((i % 2) * 0.5f),
            radius = 70f + random.nextFloat() * 40f,
            driftFreq = 0.6f + random.nextFloat() * 0.6f,
            phase = random.nextFloat() * (2f * PI.toFloat()),
            amp = 0.12f + random.nextFloat() * 0.08f,
            color = colors[i % colors.size],
        )
    }
}
