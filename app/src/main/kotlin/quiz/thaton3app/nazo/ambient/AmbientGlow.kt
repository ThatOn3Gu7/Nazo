package quiz.thaton3app.nazo.ambient

/**
 * Restricts Sakura bloom to the nearest depth layer. Distant petals stay crisp
 * and quiet; only petals approaching the viewer gain the soft halo.
 */
internal fun nearbySakuraGlow(depth: Float): Float =
    ((depth - 0.58f) / 0.42f).coerceIn(0f, 1f)
