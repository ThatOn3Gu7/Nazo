package quiz.thaton3app.nazo.ambient

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** One renderer-neutral snowflake made from disconnected line segments. */
internal data class SnowflakeGeometry(
    val name: String,
    val segments: FloatArray,
)

/**
 * Three related crystalline silhouettes shared by Compose, previews, and the
 * Android widget. Every group of four values is x1, y1, x2, y2.
 */
internal val SNOWFLAKE_GEOMETRIES: Array<SnowflakeGeometry> = arrayOf(
    radialSnowflake(
        name = "classic",
        arms = 6,
        innerBranchRadius = 0.48f,
        outerBranchRadius = 0.74f,
        innerBranchLength = 0.22f,
        outerBranchLength = 0.17f,
        branchAngleDegrees = 42f,
        ringRadius = 0f,
    ),
    radialSnowflake(
        name = "crystal",
        arms = 6,
        innerBranchRadius = 0.43f,
        outerBranchRadius = 0.70f,
        innerBranchLength = 0.24f,
        outerBranchLength = 0.19f,
        branchAngleDegrees = 56f,
        ringRadius = 0.30f,
    ),
    radialSnowflake(
        name = "needle",
        arms = 8,
        innerBranchRadius = 0.58f,
        outerBranchRadius = 0.78f,
        innerBranchLength = 0.16f,
        outerBranchLength = 0.12f,
        branchAngleDegrees = 38f,
        ringRadius = 0f,
    ),
)

private fun radialSnowflake(
    name: String,
    arms: Int,
    innerBranchRadius: Float,
    outerBranchRadius: Float,
    innerBranchLength: Float,
    outerBranchLength: Float,
    branchAngleDegrees: Float,
    ringRadius: Float,
): SnowflakeGeometry {
    val segments = ArrayList<Float>(arms * 20)
    val step = (2.0 * PI / arms).toFloat()
    val branchAngle = branchAngleDegrees * (PI.toFloat() / 180f)

    fun segment(x1: Float, y1: Float, x2: Float, y2: Float) {
        segments += x1
        segments += y1
        segments += x2
        segments += y2
    }

    repeat(arms) { arm ->
        val angle = -PI.toFloat() / 2f + arm * step
        val dx = cos(angle)
        val dy = sin(angle)
        segment(0f, 0f, dx, dy)

        fun branches(radius: Float, length: Float) {
            val trunkX = dx * radius
            val trunkY = dy * radius
            for (side in intArrayOf(-1, 1)) {
                val branchDirection = angle + side * branchAngle
                segment(
                    trunkX,
                    trunkY,
                    trunkX + cos(branchDirection) * length,
                    trunkY + sin(branchDirection) * length,
                )
            }
        }

        branches(innerBranchRadius, innerBranchLength)
        branches(outerBranchRadius, outerBranchLength)
    }

    if (ringRadius > 0f) {
        repeat(arms) { arm ->
            val firstAngle = -PI.toFloat() / 2f + arm * step
            val secondAngle = firstAngle + step
            segment(
                cos(firstAngle) * ringRadius,
                sin(firstAngle) * ringRadius,
                cos(secondAngle) * ringRadius,
                sin(secondAngle) * ringRadius,
            )
        }
    }

    return SnowflakeGeometry(name = name, segments = segments.toFloatArray())
}
