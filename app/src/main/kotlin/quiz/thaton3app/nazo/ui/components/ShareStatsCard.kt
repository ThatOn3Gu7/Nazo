package quiz.thaton3app.nazo.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import quiz.thaton3app.nazo.R

/** Complete aggregate used by the redesigned, privacy-safe progression card. */
data class ShareStatsCardContent(
    val level: Int,
    val levelTitle: String,
    val totalXp: Int,
    val currentLevelXp: Int,
    val xpForNextLevel: Int,
    val totalGames: Int,
    val accuracyPercent: Int,
    val streakDays: Int,
    val badgesUnlocked: Int,
    val badgeCount: Int,
    val badgeHighlights: List<String>,
    val titlesUnlocked: Int,
    val titleCount: Int,
    val bronzeCrowns: Int,
    val silverCrowns: Int,
    val goldCrowns: Int,
    val personalBestCount: Int,
    val latestPersonalBest: String?,
    val bestTopic: String?,
    val bestTopicConfidence: Int,
    val weeklyActiveDays: Int,
    val weeklyGames: Int,
    val weeklyAccuracyPercent: Int,
) {
    val crownCount: Int
        get() = bronzeCrowns.coerceAtLeast(0) +
            silverCrowns.coerceAtLeast(0) +
            goldCrowns.coerceAtLeast(0)
}

internal fun statsShareBadgeHighlights(
    unlockedTitles: List<String>,
    limit: Int = 3,
): List<String> = unlockedTitles.asSequence()
    .map(String::trim)
    .filter(String::isNotEmpty)
    .distinct()
    .toList()
    .takeLast(limit.coerceAtLeast(0))

internal fun statsShareCrownSummary(
    bronze: Int,
    silver: Int,
    gold: Int,
): String {
    val parts = buildList {
        if (gold > 0) add("${gold.coerceAtLeast(0)} Gold")
        if (silver > 0) add("${silver.coerceAtLeast(0)} Silver")
        if (bronze > 0) add("${bronze.coerceAtLeast(0)} Bronze")
    }
    return parts.joinToString(" • ").ifBlank { "No crowns yet" }
}

internal fun statsShareLevelProgress(currentXp: Int, xpForNextLevel: Int): Float =
    if (xpForNextLevel <= 0) 0f
    else (currentXp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)

/**
 * Exports the current progression shelf as a theme-aware 4:5 PNG. A static
 * image is intentionally the primary format: it renders quickly, stays small,
 * and works in every Android share target without video/GIF compatibility or
 * lifecycle surprises.
 */
object ShareStatsCard {
    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val FILE_PREFIX = "nazo-stats-"
    private const val MAX_CACHED_CARDS = 3

    suspend fun share(
        context: Context,
        content: ShareStatsCardContent,
        palette: ShareResultCardPalette,
    ): Boolean {
        val file = withContext(Dispatchers.IO) {
            runCatching { renderToCache(context, content, palette) }.getOrNull()
        } ?: return false

        return withContext(Dispatchers.Main) {
            runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".fileprovider",
                    file,
                )
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Level ${content.level} • ${content.badgesUnlocked} badges • " +
                            "${content.crownCount} crowns • ${content.personalBestCount} personal bests in Nazo",
                    )
                    clipData = ClipData.newUri(context.contentResolver, "Nazo progression", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(send, "Share your Nazo progression")
                if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            }.isSuccess
        }
    }

    private fun renderToCache(
        context: Context,
        content: ShareStatsCardContent,
        palette: ShareResultCardPalette,
    ): File {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            render(context, Canvas(bitmap), content, palette)
            val directory = File(context.cacheDir, "share").apply { mkdirs() }
            require(directory.isDirectory) { "Could not create statistics-card cache" }
            pruneOldCards(directory)
            val file = File(directory, "$FILE_PREFIX${System.currentTimeMillis()}.png")
            file.outputStream().buffered().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    "Could not encode statistics card"
                }
            }
            return file
        } finally {
            bitmap.recycle()
        }
    }

    private fun render(
        context: Context,
        canvas: Canvas,
        content: ShareStatsCardContent,
        palette: ShareResultCardPalette,
    ) {
        val regular = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_regular)
            ?: Typeface.DEFAULT
        val medium = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
            ?: Typeface.DEFAULT_BOLD
        val bold = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold)
            ?: Typeface.DEFAULT_BOLD
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)

        paint.shader = LinearGradient(
            0f,
            0f,
            WIDTH.toFloat(),
            HEIGHT.toFloat(),
            palette.background.toArgb(),
            palette.surface.toArgb(),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 58f
        paint.color = palette.primary.copy(alpha = 0.10f).toArgb()
        canvas.drawCircle(1015f, 38f, 250f, paint)
        canvas.drawCircle(35f, 1318f, 285f, paint)
        paint.style = Paint.Style.FILL

        val card = RectF(54f, 44f, WIDTH - 54f, HEIGHT - 44f)
        paint.color = palette.textPrimary.copy(alpha = 0.10f).toArgb()
        canvas.drawRoundRect(card.left + 8f, card.top + 16f, card.right + 8f, card.bottom + 16f, 64f, 64f, paint)
        paint.color = palette.surface.toArgb()
        canvas.drawRoundRect(card, 64f, 64f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = palette.primary.copy(alpha = 0.18f).toArgb()
        canvas.drawRoundRect(card, 64f, 64f, paint)
        paint.style = Paint.Style.FILL

        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(card, 64f, 64f, Path.Direction.CW) })
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 38f
        paint.color = palette.primary.copy(alpha = 0.07f).toArgb()
        canvas.drawCircle(card.right + 8f, card.top - 5f, 155f, paint)
        canvas.drawCircle(card.left - 20f, card.bottom + 20f, 180f, paint)
        paint.style = Paint.Style.FILL
        canvas.restore()

        // Brand lockup and card identity.
        paint.color = palette.primary.toArgb()
        canvas.drawRoundRect(98f, 88f, 206f, 196f, 32f, 32f, paint)
        BitmapFactory.decodeResource(context.resources, R.drawable.ic_mark_nazo_brand)?.let { mark ->
            canvas.drawBitmap(mark, null, RectF(120f, 110f, 184f, 174f), paint)
            mark.recycle()
        }
        paint.typeface = bold
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 48f
        paint.color = palette.textPrimary.toArgb()
        canvas.drawText("NAZO", 236f, 136f, paint)
        paint.typeface = medium
        paint.textSize = 23f
        paint.letterSpacing = 0.12f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText("PROGRESSION • COLLECTION CARD", 236f, 176f, paint)
        paint.letterSpacing = 0f

        // Rank hero: level title, XP and a readable current-level progress bar.
        val hero = RectF(98f, 226f, WIDTH - 98f, 500f)
        paint.color = palette.primary.toArgb()
        canvas.drawRoundRect(hero, 48f, 48f, paint)
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(hero, 48f, 48f, Path.Direction.CW) })
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 30f
        paint.color = palette.onPrimary.copy(alpha = 0.10f).toArgb()
        canvas.drawCircle(hero.right - 10f, hero.top + 8f, 145f, paint)
        canvas.drawCircle(hero.left + 20f, hero.bottom + 30f, 118f, paint)
        paint.style = Paint.Style.FILL
        canvas.restore()

        paint.typeface = medium
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 23f
        paint.letterSpacing = 0.12f
        paint.color = palette.onPrimary.copy(alpha = 0.78f).toArgb()
        canvas.drawText("CURRENT RANK", 142f, 282f, paint)
        paint.letterSpacing = 0f
        paint.typeface = bold
        paint.color = palette.onPrimary.toArgb()
        drawFittedText(
            canvas, paint, "Level ${content.level}", 142f, 360f,
            505f, 68f, 48f, Paint.Align.LEFT,
        )
        paint.typeface = medium
        drawFittedText(
            canvas, paint, content.levelTitle.ifBlank { "Otaku in training" }, 142f, 405f,
            520f, 31f, 23f, Paint.Align.LEFT,
        )
        paint.typeface = regular
        paint.textSize = 24f
        paint.color = palette.onPrimary.copy(alpha = 0.78f).toArgb()
        canvas.drawText("${content.totalXp.coerceAtLeast(0)} lifetime XP", 142f, 445f, paint)

        val medalCx = 850f
        val medalCy = 335f
        paint.color = palette.onPrimary.copy(alpha = 0.15f).toArgb()
        canvas.drawCircle(medalCx, medalCy, 103f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.color = palette.onPrimary.copy(alpha = 0.42f).toArgb()
        canvas.drawCircle(medalCx, medalCy, 103f, paint)
        paint.style = Paint.Style.FILL
        paint.typeface = bold
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 78f
        paint.color = palette.onPrimary.toArgb()
        drawCenteredText(canvas, content.level.coerceAtLeast(1).toString(), medalCx, medalCy - 5f, paint)
        paint.typeface = medium
        paint.textSize = 20f
        paint.letterSpacing = 0.15f
        drawCenteredText(canvas, "LEVEL", medalCx, medalCy + 55f, paint)
        paint.letterSpacing = 0f

        val progressLeft = 142f
        val progressRight = hero.right - 44f
        val progressTop = 466f
        paint.color = palette.onPrimary.copy(alpha = 0.17f).toArgb()
        canvas.drawRoundRect(progressLeft, progressTop, progressRight, progressTop + 12f, 6f, 6f, paint)
        val progress = statsShareLevelProgress(content.currentLevelXp, content.xpForNextLevel)
        if (progress > 0f) {
            paint.color = palette.onPrimary.toArgb()
            canvas.drawRoundRect(
                progressLeft,
                progressTop,
                progressLeft + (progressRight - progressLeft) * progress,
                progressTop + 12f,
                6f,
                6f,
                paint,
            )
        }

        // Three durable headline signals.
        val metricTop = 532f
        val metricBottom = 676f
        val metricGap = 16f
        val metricWidth = (WIDTH - 196f - metricGap * 2f) / 3f
        val metrics = listOf(
            content.totalGames.coerceAtLeast(0).toString() to "GAMES",
            "${content.accuracyPercent.coerceIn(0, 100)}%" to "ACCURACY",
            content.streakDays.coerceAtLeast(0).toString() to "DAY STREAK",
        )
        metrics.forEachIndexed { index, metric ->
            val left = 98f + index * (metricWidth + metricGap)
            val box = RectF(left, metricTop, left + metricWidth, metricBottom)
            paint.color = palette.background.copy(alpha = 0.72f).toArgb()
            canvas.drawRoundRect(box, 30f, 30f, paint)
            paint.typeface = bold
            paint.textSize = 43f
            paint.textAlign = Paint.Align.CENTER
            paint.color = palette.textPrimary.toArgb()
            drawCenteredText(canvas, metric.first, box.centerX(), metricTop + 55f, paint)
            paint.typeface = medium
            paint.textSize = 18f
            paint.letterSpacing = 0.12f
            paint.color = palette.textSecondary.toArgb()
            drawCenteredText(canvas, metric.second, box.centerX(), metricTop + 105f, paint)
            paint.letterSpacing = 0f
        }

        // Collection shelf: badges, level titles, crowns and personal bests.
        val collection = RectF(98f, 710f, WIDTH - 98f, 1008f)
        paint.color = palette.background.copy(alpha = 0.72f).toArgb()
        canvas.drawRoundRect(collection, 38f, 38f, paint)
        paint.typeface = bold
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 24f
        paint.letterSpacing = 0.12f
        paint.color = palette.primary.toArgb()
        canvas.drawText("COLLECTION SHELF", collection.left + 34f, collection.top + 45f, paint)
        paint.letterSpacing = 0f

        val collectionMetrics = listOf(
            "${content.badgesUnlocked.coerceAtLeast(0)}/${content.badgeCount.coerceAtLeast(0)}" to "BADGES",
            "${content.titlesUnlocked.coerceAtLeast(0)}/${content.titleCount.coerceAtLeast(0)}" to "TITLES",
            content.crownCount.coerceAtLeast(0).toString() to "CROWNS",
        )
        collectionMetrics.forEachIndexed { index, metric ->
            val cx = collection.left + 142f + index * 300f
            paint.typeface = bold
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 38f
            paint.color = palette.textPrimary.toArgb()
            drawCenteredText(canvas, metric.first, cx, collection.top + 91f, paint)
            paint.typeface = medium
            paint.textSize = 17f
            paint.letterSpacing = 0.12f
            paint.color = palette.textSecondary.toArgb()
            drawCenteredText(canvas, metric.second, cx, collection.top + 124f, paint)
            paint.letterSpacing = 0f
        }

        paint.typeface = medium
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 18f
        paint.letterSpacing = 0.1f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText("BADGE SHOWCASE", collection.left + 34f, collection.top + 164f, paint)
        paint.letterSpacing = 0f
        val highlights = content.badgeHighlights.take(3)
        if (highlights.isEmpty()) {
            paint.typeface = regular
            paint.textSize = 25f
            paint.color = palette.textSecondary.toArgb()
            canvas.drawText("Your first badge is waiting", collection.left + 34f, collection.top + 213f, paint)
        } else {
            val chipGap = 12f
            val chipWidth = (collection.width() - 68f - chipGap * (highlights.size - 1)) / highlights.size
            highlights.forEachIndexed { index, title ->
                val left = collection.left + 34f + index * (chipWidth + chipGap)
                val chip = RectF(left, collection.top + 178f, left + chipWidth, collection.top + 232f)
                paint.color = palette.primary.copy(alpha = 0.13f).toArgb()
                canvas.drawRoundRect(chip, 22f, 22f, paint)
                paint.typeface = bold
                paint.color = palette.textPrimary.toArgb()
                drawFittedText(
                    canvas, paint, title, chip.centerX(), chip.top + 36f,
                    chip.width() - 24f, 22f, 15f, Paint.Align.CENTER,
                )
            }
        }

        paint.color = palette.textSecondary.copy(alpha = 0.16f).toArgb()
        canvas.drawRect(collection.left + 34f, collection.top + 250f, collection.right - 34f, collection.top + 252f, paint)
        paint.typeface = medium
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 20f
        paint.color = palette.textSecondary.toArgb()
        val bestPrefix = "${content.personalBestCount.coerceAtLeast(0)} PERSONAL BESTS"
        canvas.drawText(bestPrefix, collection.left + 34f, collection.top + 281f, paint)
        content.latestPersonalBest?.takeIf(String::isNotBlank)?.let { latest ->
            paint.typeface = bold
            paint.color = palette.textPrimary.toArgb()
            drawFittedText(
                canvas, paint, latest, collection.right - 34f, collection.top + 281f,
                500f, 23f, 17f, Paint.Align.RIGHT,
            )
        }

        // Mastery and the current seven-day story fill the final paired row.
        val lowerTop = 1040f
        val lowerBottom = 1217f
        val lowerGap = 16f
        val lowerWidth = (WIDTH - 196f - lowerGap) / 2f
        val mastery = RectF(98f, lowerTop, 98f + lowerWidth, lowerBottom)
        val week = RectF(mastery.right + lowerGap, lowerTop, WIDTH - 98f, lowerBottom)
        listOf(mastery, week).forEach { rect ->
            paint.color = palette.background.copy(alpha = 0.72f).toArgb()
            canvas.drawRoundRect(rect, 34f, 34f, paint)
        }

        paint.typeface = medium
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 18f
        paint.letterSpacing = 0.10f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText("TOP MASTERY", mastery.left + 28f, mastery.top + 38f, paint)
        paint.letterSpacing = 0f
        paint.typeface = bold
        paint.color = palette.textPrimary.toArgb()
        drawFittedText(
            canvas, paint, content.bestTopic ?: "No signal yet", mastery.left + 28f, mastery.top + 85f,
            mastery.width() - 56f, 30f, 21f, Paint.Align.LEFT,
        )
        paint.typeface = medium
        paint.textSize = 21f
        paint.color = palette.primary.toArgb()
        canvas.drawText(
            "${content.bestTopicConfidence.coerceIn(0, 100)}% confidence",
            mastery.left + 28f,
            mastery.top + 122f,
            paint,
        )
        paint.typeface = regular
        paint.textSize = 18f
        paint.color = palette.textSecondary.toArgb()
        drawFittedText(
            canvas,
            paint,
            statsShareCrownSummary(content.bronzeCrowns, content.silverCrowns, content.goldCrowns),
            mastery.left + 28f,
            mastery.top + 151f,
            mastery.width() - 56f,
            18f,
            14f,
            Paint.Align.LEFT,
        )

        paint.typeface = medium
        paint.textSize = 18f
        paint.letterSpacing = 0.10f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText("THIS WEEK", week.left + 28f, week.top + 38f, paint)
        paint.letterSpacing = 0f
        paint.typeface = bold
        paint.textSize = 38f
        paint.color = palette.textPrimary.toArgb()
        canvas.drawText("${content.weeklyActiveDays.coerceIn(0, 7)}/7 active", week.left + 28f, week.top + 87f, paint)
        paint.typeface = medium
        paint.textSize = 21f
        paint.color = palette.primary.toArgb()
        canvas.drawText("${content.weeklyGames.coerceAtLeast(0)} games", week.left + 28f, week.top + 124f, paint)
        paint.typeface = regular
        paint.textSize = 18f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText(
            "${content.weeklyAccuracyPercent.coerceIn(0, 100)}% accuracy",
            week.left + 28f,
            week.top + 153f,
            paint,
        )

        paint.typeface = bold
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 27f
        paint.color = palette.textPrimary.toArgb()
        canvas.drawText("PLAY • LEARN • COLLECT", WIDTH / 2f, 1267f, paint)
        paint.typeface = regular
        paint.textSize = 20f
        paint.color = palette.textSecondary.toArgb()
        canvas.drawText("Aggregate progress only • No profile, questions, or answers", WIDTH / 2f, 1303f, paint)
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        centerX: Float,
        centerY: Float,
        paint: Paint,
    ) {
        paint.textAlign = Paint.Align.CENTER
        val metrics = paint.fontMetrics
        val baseline = centerY - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(text, centerX, baseline, paint)
    }

    private fun drawFittedText(
        canvas: Canvas,
        paint: Paint,
        text: String,
        x: Float,
        baseline: Float,
        maxWidth: Float,
        startSize: Float,
        minSize: Float,
        align: Paint.Align,
    ) {
        paint.textAlign = align
        val safeText = text.replace('\n', ' ').trim().take(120).ifBlank { "—" }
        var size = startSize
        paint.textSize = size
        while (paint.measureText(safeText) > maxWidth && size > minSize) {
            size -= 1f
            paint.textSize = size
        }
        var display = safeText
        if (paint.measureText(display) > maxWidth) {
            while (display.length > 1 && paint.measureText("$display…") > maxWidth) {
                display = display.dropLast(1)
            }
            display = display.trimEnd() + "…"
        }
        canvas.drawText(display, x, baseline, paint)
    }

    private fun pruneOldCards(directory: File) {
        directory.listFiles()
            .orEmpty()
            .filter { it.isFile && it.name.startsWith(FILE_PREFIX) && it.extension == "png" }
            .sortedByDescending(File::lastModified)
            .drop(MAX_CACHED_CARDS - 1)
            .forEach(File::delete)
    }
}
