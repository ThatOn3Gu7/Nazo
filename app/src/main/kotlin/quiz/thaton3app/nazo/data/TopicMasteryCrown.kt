package quiz.thaton3app.nazo.data

enum class TopicCrownTier(val label: String) {
    None("No crown yet"),
    Bronze("Bronze crown"),
    Silver("Silver crown"),
    Gold("Gold crown"),
}

data class TopicCrownProgress(
    val tier: TopicCrownTier,
    val nextTier: TopicCrownTier?,
    val requirementText: String,
    val maintenanceText: String?,
)

private data class CrownRequirement(
    val tier: TopicCrownTier,
    val answers: Int,
    val accuracy: Int,
    val recentAccuracy: Int,
    val confidence: Int,
)

private val CrownRequirements = listOf(
    CrownRequirement(TopicCrownTier.Bronze, 10, 70, 65, 60),
    CrownRequirement(TopicCrownTier.Silver, 25, 80, 75, 75),
    CrownRequirement(TopicCrownTier.Gold, 50, 90, 85, 85),
)

/**
 * Crowns remain evidence-based rather than permanently banked. A tier is held
 * only while aggregate accuracy, recent recall, confidence, and misconception
 * rules still pass; the visible maintenance copy makes that decay explicit.
 */
fun topicCrownProgress(topic: TopicMastery): TopicCrownProgress {
    fun meets(requirement: CrownRequirement): Boolean =
        topic.answered >= requirement.answers &&
            topic.accuracyPercent >= requirement.accuracy &&
            topic.recentAccuracyPercent >= requirement.recentAccuracy &&
            topic.confidencePercent >= requirement.confidence &&
            topic.misconceptions == 0

    val earned = CrownRequirements.lastOrNull(::meets)
    val next = CrownRequirements.firstOrNull { earned == null || it.tier.ordinal > earned.tier.ordinal }
    val requirement = next ?: CrownRequirements.last()
    val requirementText = if (next == null) {
        "Gold complete: ${requirement.answers}+ answers · ${requirement.accuracy}% overall · " +
            "${requirement.recentAccuracy}% recent · ${requirement.confidence}% confidence"
    } else {
        "${next.tier.label}: ${next.answers} answers · ${next.accuracy}% overall · " +
            "${next.recentAccuracy}% recent · ${next.confidence}% confidence · no misconceptions"
    }
    val maintenance = earned?.let {
        val held = CrownRequirements.first { requirement -> requirement.tier == it.tier }
        "Held while recent accuracy stays at ${held.recentAccuracy}%+ and no confident misconception appears."
    }
    return TopicCrownProgress(
        tier = earned?.tier ?: TopicCrownTier.None,
        nextTier = next?.tier,
        requirementText = requirementText,
        maintenanceText = maintenance,
    )
}
