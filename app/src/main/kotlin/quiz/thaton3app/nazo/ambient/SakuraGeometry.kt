package quiz.thaton3app.nazo.ambient

/**
 * Renderer-neutral cubic Bézier geometry for one cached Sakura petal path.
 *
 * The first two values are the move-to point; each remaining group of six is
 * one cubic segment. Compose, the Appearance preview, and the Android widget
 * all consume these exact coordinates, preventing their silhouettes from
 * drifting apart while still caching their platform-specific Path objects.
 */
internal data class SakuraPetalSilhouette(
    val name: String,
    val coordinates: FloatArray,
    val attachmentHalfWidth: Float,
    val notchY: Float,
    val leftTipY: Float,
    val rightTipY: Float,
)

/**
 * Four related, petal-focused silhouettes: classic, slender, rounded, and
 * windswept. Their obovate bodies are widest above the middle, the apical
 * clefts stay shallow and slightly off-centre, and the attachment ends are
 * short rounded edges rather than points.
 */
internal val SAKURA_PETAL_SILHOUETTES: Array<SakuraPetalSilhouette> = arrayOf(
    sakuraPetalSilhouette(
        name = "classic",
        leftWidth = 0.90f,
        rightWidth = 0.98f,
        baseX = -0.025f,
        baseY = 0.96f,
        attachmentHalfWidth = 0.14f,
        roundedEndDepth = 0.045f,
        leftCrown = -0.91f,
        rightCrown = -1.00f,
        leftTip = -0.76f,
        rightTip = -0.84f,
        notchX = 0.035f,
        notchY = -0.69f,
    ),
    sakuraPetalSilhouette(
        name = "slender",
        leftWidth = 0.72f,
        rightWidth = 0.79f,
        baseX = 0.018f,
        baseY = 1.03f,
        attachmentHalfWidth = 0.11f,
        roundedEndDepth = 0.045f,
        leftCrown = -1.02f,
        rightCrown = -0.95f,
        leftTip = -0.84f,
        rightTip = -0.79f,
        notchX = -0.020f,
        notchY = -0.72f,
    ),
    sakuraPetalSilhouette(
        name = "rounded",
        leftWidth = 1.02f,
        rightWidth = 0.94f,
        baseX = -0.020f,
        baseY = 0.86f,
        attachmentHalfWidth = 0.16f,
        roundedEndDepth = 0.050f,
        leftCrown = -0.86f,
        rightCrown = -0.94f,
        leftTip = -0.72f,
        rightTip = -0.80f,
        notchX = 0.032f,
        notchY = -0.66f,
    ),
    sakuraPetalSilhouette(
        name = "windswept",
        leftWidth = 0.76f,
        rightWidth = 1.05f,
        baseX = -0.055f,
        baseY = 0.98f,
        attachmentHalfWidth = 0.12f,
        roundedEndDepth = 0.045f,
        leftCrown = -0.86f,
        rightCrown = -1.05f,
        leftTip = -0.76f,
        rightTip = -0.86f,
        notchX = -0.045f,
        notchY = -0.68f,
    ),
)

/** Inset painted fold used by the live renderer. */
internal val SAKURA_HIGHLIGHT_COORDINATES = floatArrayOf(
    -0.01f, 0.74f,
    -0.10f, 0.42f, -0.40f, 0.15f, -0.43f, -0.18f,
    -0.45f, -0.38f, -0.28f, -0.60f, -0.13f, -0.62f,
)

/** Long centre vein shared by live, preview, and widget petals. */
internal val SAKURA_VEIN_COORDINATES = floatArrayOf(
    0f, 0.84f,
    -0.02f, 0.44f, 0.02f, -0.06f, 0.01f, -0.61f,
)

private fun sakuraPetalSilhouette(
    name: String,
    leftWidth: Float,
    rightWidth: Float,
    baseX: Float,
    baseY: Float,
    attachmentHalfWidth: Float,
    roundedEndDepth: Float,
    leftCrown: Float,
    rightCrown: Float,
    leftTip: Float,
    rightTip: Float,
    notchX: Float,
    notchY: Float,
): SakuraPetalSilhouette {
    val leftAttachment = baseX - attachmentHalfWidth
    val rightAttachment = baseX + attachmentHalfWidth
    return SakuraPetalSilhouette(
        name = name,
        attachmentHalfWidth = attachmentHalfWidth,
        notchY = notchY,
        leftTipY = leftTip,
        rightTipY = rightTip,
        coordinates = floatArrayOf(
            leftAttachment, baseY,
            leftAttachment, baseY * 0.78f, -0.68f * leftWidth, 0.55f, -0.90f * leftWidth, 0.06f,
            -0.98f * leftWidth, -0.50f, -0.56f * leftWidth, leftCrown, -0.18f * leftWidth, leftTip,
            -0.10f * leftWidth, leftTip + 0.01f, notchX - 0.06f, notchY - 0.04f, notchX, notchY,
            notchX + 0.06f, notchY - 0.04f, 0.10f * rightWidth, rightTip + 0.01f, 0.18f * rightWidth, rightTip,
            0.56f * rightWidth, rightCrown, 0.98f * rightWidth, -0.50f, 0.90f * rightWidth, 0.06f,
            0.68f * rightWidth, 0.55f, rightAttachment, baseY * 0.78f, rightAttachment, baseY,
            rightAttachment, baseY + roundedEndDepth,
            leftAttachment, baseY + roundedEndDepth,
            leftAttachment, baseY,
        ),
    )
}
