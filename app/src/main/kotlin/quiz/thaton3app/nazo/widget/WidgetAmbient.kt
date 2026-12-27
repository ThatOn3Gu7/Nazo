package quiz.thaton3app.nazo.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.TypedValue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.ui.graphics.toArgb
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_CLOUDS
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BOLT
import quiz.thaton3app.nazo.ambient.DISTANT_STORM_RIGHT_BRANCHES
import quiz.thaton3app.nazo.ambient.SAKURA_PETAL_SILHOUETTES
import quiz.thaton3app.nazo.ambient.SAKURA_VEIN_COORDINATES
import quiz.thaton3app.nazo.ambient.SNOWFLAKE_GEOMETRIES
import quiz.thaton3app.nazo.ambient.distantStormCloudX
import quiz.thaton3app.nazo.ambient.nearbySakuraGlow
import quiz.thaton3app.nazo.ui.theme.CustomPaletteSet
import quiz.thaton3app.nazo.ui.theme.DefaultCustomPaletteSet
import quiz.thaton3app.nazo.ui.theme.resolveAccent

/**
 * Draws a STATIC version of the app's ambient background, sized for one
 * particular widget.
 *
 * ## Why a bitmap and not a drawable or an animation
 *
 * RemoteViews can host neither Compose nor a custom View, so
 * [quiz.thaton3app.nazo.ui.components.AmbientBackground]'s live canvas cannot be
 * reused. The previous attempt cross-faded three hand-written layer-list
 * drawables in a ViewFlipper. That had two problems:
 *
 *  - it read as a low-frame-rate slideshow rather than as motion, and
 *  - a layer-list positions every element at a fixed dp offset, so resizing the
 *    widget just stretched the same artwork.
 *
 * This renders the particles ourselves at the widget's real pixel size, once
 * per update, and hands the result over as a plain ImageView bitmap. There is
 * no timer, no service and no alarm: the widget is completely idle between the
 * updates it was already doing.
 *
 * ## Determinism
 *
 * Every layout is generated from a [Random] seeded with the widget id, the
 * style and the cell size. The same widget at the same size therefore produces
 * a pixel-identical background on every refresh — it never jumps around when
 * the streak text changes. Resizing intentionally reseeds, because the point of
 * the resize is to lay the particles out again: counts, sizes and spacing are
 * all derived from the new area rather than scaled from the old one.
 */
internal object WidgetAmbient {

    /**
     * Widget bitmaps travel to the launcher through a Binder transaction whose
     * total budget is about 1 MB. Cap the longest edge so a very large widget
     * on a high-density screen cannot blow it; ImageView scales the result up,
     * and since the art is soft gradients and small dots the difference is not
     * visible.
     */
    private const val MAX_EDGE_PX = 1000

    /** Corner radius of the widget card, matching res/drawable/widget_bg.xml. */
    private const val CORNER_DP = 24f

    private val sakuraPetalPaths = Array(SAKURA_PETAL_SILHOUETTES.size) { index ->
        widgetSakuraPath(SAKURA_PETAL_SILHOUETTES[index].coordinates, shouldClose = true)
    }
    private val sakuraVeinPath = widgetSakuraPath(SAKURA_VEIN_COORDINATES, shouldClose = false)
    private val snowflakePaths = Array(SNOWFLAKE_GEOMETRIES.size) { geometryIndex ->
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

    private fun widgetSakuraPath(coordinates: FloatArray, shouldClose: Boolean): Path = Path().apply {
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

    /**
     * Build the background for one widget.
     *
     * [widthDp]/[heightDp] come from the host's own option bundle, so the art
     * matches what the launcher actually allotted. Returns null if the size is
     * not sensible yet (some hosts report zero before the first layout), in
     * which case the caller should fall back to the plain card background.
     */
    fun render(
        context: Context,
        widgetId: Int,
        style: String,
        accentId: String,
        dark: Boolean,
        customPalette: CustomPaletteSet = DefaultCustomPaletteSet,
        widthDp: Int,
        heightDp: Int,
    ): Bitmap? {
        if (widthDp <= 0 || heightDp <= 0) return null

        val density = context.resources.displayMetrics.density
        val fullW = (widthDp * density).roundToInt()
        val fullH = (heightDp * density).roundToInt()
        if (fullW <= 0 || fullH <= 0) return null
        // Downscale factor if the widget is larger than the Binder budget allows.
        val scale = min(1f, MAX_EDGE_PX.toFloat() / max(fullW, fullH))
        val w = max(1, (fullW * scale).roundToInt())
        val h = max(1, (fullH * scale).roundToInt())

        val accent = runCatching {
            resolveAccent(
                id = accentId,
                dark = dark,
                customPalette = customPalette,
            ).primary.toArgb()
        }
            .getOrDefault(Color.parseColor("#2E8560"))

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Card fill + border first; the particles are then clipped to it so
        // nothing bleeds past the rounded corners.
        // Radius in bitmap pixels: the same 24dp card corner, shrunk by the
        // same factor as the bitmap so it still lines up once ImageView scales
        // the result back up to the widget's real size.
        val radius = CORNER_DP * density * scale
        drawCard(canvas, w.toFloat(), h.toFloat(), radius, dark)

        val clip = Path().apply {
            addRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clip)

        // Seeded on id + style + size: stable across refreshes, relaid out on resize.
        val pxPerDp = density * scale
        val rng = Random(("$widgetId|$style|$w|$h").hashCode())
        when (style) {
            "constellation" -> drawConstellation(canvas, w.toFloat(), h.toFloat(), pxPerDp, accent, rng)
            "rain" -> drawSakura(canvas, w.toFloat(), h.toFloat(), pxPerDp, rng)
            "snow" -> drawSnow(canvas, w.toFloat(), h.toFloat(), pxPerDp, rng)
            "storm" -> drawDistantStorm(canvas, w.toFloat(), h.toFloat())
            "orbs" -> drawOrbs(canvas, w.toFloat(), h.toFloat(), pxPerDp, accent, rng)
            else -> drawShapes(canvas, w.toFloat(), h.toFloat(), pxPerDp, accent, rng)
        }

        canvas.restore()
        return bitmap
    }

    private fun drawCard(canvas: Canvas, w: Float, h: Float, radius: Float, dark: Boolean) {
        val rect = RectF(0f, 0f, w, h)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                if (dark) Color.parseColor("#1A2620") else Color.parseColor("#16211C"),
                if (dark) Color.parseColor("#101A15") else Color.parseColor("#0E1712"),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(rect, radius, radius, fill)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = max(1f, radius * 0.045f)
            color = Color.parseColor("#2E4237")
        }
        val inset = border.strokeWidth / 2f
        canvas.drawRoundRect(
            RectF(inset, inset, w - inset, h - inset),
            radius - inset, radius - inset, border,
        )
    }

    /**
     * Particle count scales with AREA, not with a fixed number, so a wide 4x2
     * widget is not sparser than a small 3x1 one. [per10kDp2] is how many
     * particles a 100dp x 100dp patch should hold.
     */
    private fun countFor(w: Float, h: Float, pxPerDp: Float, per10kDp2: Float, lo: Int, hi: Int): Int {
        val patch = 100f * pxPerDp
        val cells = (w * h) / (patch * patch)
        return (cells * per10kDp2).roundToInt().coerceIn(lo, hi)
    }

    private fun alpha(color: Int, a: Float): Int =
        Color.argb((a * 255).roundToInt().coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    // -- shapes ------------------------------------------------------------

    /** Small outlined polygons, echoing the app's "particles" style. */
    private fun drawShapes(canvas: Canvas, w: Float, h: Float, pxPerDp: Float, accent: Int, rng: Random) {
        val unit = min(w, h)
        val n = countFor(w, h, pxPerDp, 2.2f, 4, 26)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

        repeat(n) {
            val cx = rng.nextFloat() * w
            val cy = rng.nextFloat() * h
            // Size follows the widget's short edge so shapes stay proportionate.
            val r = unit * (0.045f + rng.nextFloat() * 0.055f)
            val opacity = 0.16f + rng.nextFloat() * 0.16f
            paint.strokeWidth = max(1.2f, r * 0.14f)
            paint.color = alpha(accent, opacity)
            glowPaint.strokeWidth = paint.strokeWidth * 2.6f
            glowPaint.color = alpha(accent, opacity * 0.30f)
            val sides = 3 + rng.nextInt(4)
            val rotation = rng.nextFloat() * 2f * PI.toFloat()
            if (sides == 6) {
                canvas.drawCircle(cx, cy, r * 0.85f, glowPaint)
                canvas.drawCircle(cx, cy, r * 0.85f, paint)
            } else {
                val path = polygon(cx, cy, r, sides, rotation)
                canvas.drawPath(path, glowPaint)
                canvas.drawPath(path, paint)
            }
        }
    }

    private fun polygon(cx: Float, cy: Float, r: Float, sides: Int, rotation: Float): Path =
        Path().apply {
            for (i in 0 until sides) {
                val a = rotation + i * 2f * PI.toFloat() / sides
                val px = cx + r * cos(a)
                val py = cy + r * sin(a)
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }

    // -- constellation -----------------------------------------------------

    /** Dots plus links between near neighbours; the link radius scales with size. */
    private fun drawConstellation(canvas: Canvas, w: Float, h: Float, pxPerDp: Float, accent: Int, rng: Random) {
        val unit = min(w, h)
        val n = countFor(w, h, pxPerDp, 5.5f, 6, 48)
        val xs = FloatArray(n) { rng.nextFloat() * w }
        val ys = FloatArray(n) { rng.nextFloat() * h }
        val rs = FloatArray(n) { unit * (0.012f + rng.nextFloat() * 0.014f) }

        // Link distance is a fraction of the diagonal, so the web keeps the same
        // visual density whatever the widget's aspect ratio.
        val linkDist = hypot(w, h) * 0.22f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(1f, unit * 0.006f)
        }
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val d = hypot(xs[i] - xs[j], ys[i] - ys[j])
                if (d > linkDist) continue
                line.color = alpha(accent, 0.20f * (1f - d / linkDist))
                canvas.drawLine(xs[i], ys[i], xs[j], ys[j], line)
            }
        }
        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until n) {
            dot.color = alpha(accent, 0.30f + rng.nextFloat() * 0.30f)
            canvas.drawCircle(xs[i], ys[i], rs[i], dot)
        }
    }

    // -- sakura ------------------------------------------------------------

    /**
     * Paused frame of the live Sakura Rain: layered notched petals with varied
     * depth, heading and edge-on tumble. The widget remains completely idle.
     */
    private fun drawSakura(canvas: Canvas, w: Float, h: Float, pxPerDp: Float, rng: Random) {
        val unit = min(w, h)
        val n = countFor(w, h, pxPerDp, 5.2f, 7, 40)
        val fronts = intArrayOf(
            Color.parseColor("#FFFF8EAD"),
            Color.parseColor("#FFFFA9BF"),
            Color.parseColor("#FFF27FA3"),
            Color.parseColor("#FFFFD1DE"),
            Color.parseColor("#FFE96F99"),
        )
        val backs = intArrayOf(
            Color.parseColor("#FFC83F6D"),
            Color.parseColor("#FFD6557B"),
            Color.parseColor("#FFB93463"),
            Color.parseColor("#FFD56887"),
            Color.parseColor("#FFB82F62"),
        )
        val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = 0.22f
        }
        val veinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 0.045f
        }

        repeat(n) { index ->
            val depth = 0.18f + rng.nextFloat() * 0.82f
            val radius = unit * (0.022f + depth * 0.032f)
            val settled = index < (n / 5).coerceAtLeast(2)
            val x = (-0.04f + rng.nextFloat() * 1.08f) * w
            val y = if (settled) {
                h * (0.97f - (index % 3) * 0.010f)
            } else {
                rng.nextFloat() * h
            }
            val edgeScale = if (settled) 0.72f else 0.20f + rng.nextFloat() * 0.80f
            val palette = rng.nextInt(fronts.size)
            val silhouette = sakuraPetalPaths[rng.nextInt(sakuraPetalPaths.size)]
            val widthScale = 0.88f + rng.nextFloat() * 0.24f
            val lengthScale = 0.92f + rng.nextFloat() * 0.18f
            val opacity = if (settled) 0.18f + depth * 0.18f else 0.28f + depth * 0.34f

            edgePaint.shader = null
            edgePaint.color = alpha(backs[palette], opacity * 0.72f)
            petalPaint.shader = LinearGradient(
                0f, -1f, 0f, 1f,
                alpha(fronts[palette], opacity),
                alpha(backs[palette], opacity * 0.92f),
                Shader.TileMode.CLAMP,
            )
            veinPaint.color = alpha(backs[palette], opacity * 0.88f)
            val proximity = if (settled) 0f else nearbySakuraGlow(depth)
            glowPaint.color = alpha(fronts[palette], opacity * proximity * 0.12f)

            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(if (settled) 62f + rng.nextFloat() * 56f else rng.nextFloat() * 360f)
            canvas.scale(
                radius * edgeScale * widthScale,
                radius * lengthScale * (if (settled) 0.78f else 1f),
            )
            if (proximity > 0f) canvas.drawPath(silhouette, glowPaint)
            canvas.drawPath(silhouette, edgePaint)
            canvas.scale(0.92f, 0.92f)
            canvas.drawPath(silhouette, petalPaint)
            if (edgeScale > 0.38f) canvas.drawPath(sakuraVeinPath, veinPaint)
            canvas.restore()
        }
    }

    // -- snow --------------------------------------------------------------

    /** Static snowfall with a shallow, fading-looking cluster along the floor. */
    private fun drawSnow(canvas: Canvas, w: Float, h: Float, pxPerDp: Float, rng: Random) {
        val unit = min(w, h)
        val n = countFor(w, h, pxPerDp, 5.8f, 9, 46)
        val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 0.32f
        }
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 0.19f
        }
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = 0.075f
        }
        val settledCount = (n / 5).coerceAtLeast(2)

        repeat(n) { index ->
            val depth = 0.18f + rng.nextFloat() * 0.82f
            val settled = index < settledCount
            val radius = unit * (0.010f + depth * 0.012f) * (0.84f + rng.nextFloat() * 0.30f)
            val x = (0.03f + rng.nextFloat() * 0.94f) * w
            val y = if (settled) {
                h * (0.975f - (index % 4) * 0.008f)
            } else {
                (-0.02f + rng.nextFloat() * 0.94f) * h
            }
            val opacity = if (settled) 0.26f + depth * 0.20f else 0.34f + depth * 0.34f
            outerGlowPaint.color = alpha(Color.parseColor("#FFB7DDFF"), opacity * 0.09f)
            glowPaint.color = alpha(Color.parseColor("#FFB7DDFF"), opacity * 0.26f)
            corePaint.color = alpha(Color.parseColor("#FFF4FAFF"), opacity)

            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(rng.nextFloat() * 360f)
            canvas.scale(radius, radius)
            val path = snowflakePaths[rng.nextInt(snowflakePaths.size)]
            canvas.drawPath(path, outerGlowPaint)
            canvas.drawPath(path, glowPaint)
            canvas.drawPath(path, corePaint)
            canvas.restore()
        }
    }

    // -- distant storm -----------------------------------------------------

    /** A still cloud bank and full-height branching bolt; widgets never animate weather. */
    private fun drawDistantStorm(canvas: Canvas, w: Float, h: Float) {
        val unit = min(w, h)
        val haze = Color.parseColor("#FF46647D")
        val cloudColor = Color.parseColor("#FF718BA2")
        val cloudEdge = Color.parseColor("#FF9CB1C2")
        val lightning = Color.parseColor("#FFD5EDFF")
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        DISTANT_STORM_CLOUDS.forEachIndexed { index, cloud ->
            val radius = unit * cloud.radiusFraction
            val x = distantStormCloudX(cloud, 0f) * w
            val y = cloud.yFraction * h
            paint.color = alpha(haze, cloud.alpha * 0.25f)
            canvas.drawCircle(x, y, radius * 1.34f, paint)
            paint.color = alpha(cloudColor, cloud.alpha)
            canvas.drawCircle(x, y, radius, paint)
            if (index % 2 == 0) {
                paint.color = alpha(cloudEdge, cloud.alpha * 0.24f)
                canvas.drawCircle(x - radius * 0.12f, y - radius * 0.13f, radius * 0.64f, paint)
            }
        }

        repeat(3) { index ->
            val progress = index / 2f
            paint.color = alpha(lightning, 0.008f - progress * 0.002f)
            canvas.drawCircle(
                w * (0.78f - progress * 0.19f),
                h * (0.18f + progress * 0.64f),
                unit * (0.38f - progress * 0.07f),
                paint,
            )
        }
        val bolt = Path().apply {
            var index = 0
            while (index < DISTANT_STORM_RIGHT_BOLT.size) {
                val x = DISTANT_STORM_RIGHT_BOLT[index] * w
                val y = DISTANT_STORM_RIGHT_BOLT[index + 1] * h
                if (index == 0) moveTo(x, y) else lineTo(x, y)
                index += 2
            }
        }
        val branches = Path().apply {
            DISTANT_STORM_RIGHT_BRANCHES.forEach { points ->
                var index = 0
                while (index < points.size) {
                    val x = points[index] * w
                    val y = points[index + 1] * h
                    if (index == 0) moveTo(x, y) else lineTo(x, y)
                    index += 2
                }
            }
        }
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = max(3f, unit * 0.030f)
            color = alpha(lightning, 0.030f)
        }
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = max(1f, unit * 0.0055f)
            color = alpha(lightning, 0.13f)
        }
        canvas.drawPath(bolt, halo)
        halo.color = alpha(lightning, 0.018f)
        canvas.drawPath(branches, halo)
        canvas.drawPath(bolt, core)
        core.color = alpha(lightning, 0.08f)
        canvas.drawPath(branches, core)
    }

    // -- orbs --------------------------------------------------------------

    /** A few big soft radial glows; radius is a fraction of the short edge. */
    private fun drawOrbs(canvas: Canvas, w: Float, h: Float, pxPerDp: Float, accent: Int, rng: Random) {
        val unit = min(w, h)
        val n = countFor(w, h, pxPerDp, 1.1f, 2, 9)
        repeat(n) {
            val cx = rng.nextFloat() * w
            val cy = rng.nextFloat() * h
            val r = unit * (0.28f + rng.nextFloat() * 0.34f)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, r,
                    alpha(accent, 0.24f),
                    alpha(accent, 0f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawCircle(cx, cy, r, paint)
        }
    }

    @Suppress("unused")
    private fun dp(context: Context, value: Float): Float = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics,
    )
}
