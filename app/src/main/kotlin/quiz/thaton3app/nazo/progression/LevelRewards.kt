package quiz.thaton3app.nazo.progression

/** A durable milestone choice. More reward kinds can join this catalog later. */
data class LevelReward(
    val id: String,
    val level: Int,
    val title: String,
    val description: String,
)

/**
 * Level rewards are derived from the existing XP level—there is no claim
 * currency, second progression track, or way to lose an earned title.
 */
object LevelRewardCatalog {
    val rewards: List<LevelReward> = listOf(
        LevelReward("curious_mind", 2, "Curious Mind", "You started turning questions into a learning habit."),
        LevelReward("trivia_rookie", 3, "Trivia Rookie", "Early evidence, honest mistakes, and plenty left to discover."),
        LevelReward("focused_fan", 4, "Focused Fan", "You keep returning with purpose instead of chasing empty points."),
        LevelReward("quiz_pathfinder", 5, "Quiz Pathfinder", "You found your own route through topics and difficulty."),
        LevelReward("insight_hunter", 6, "Insight Hunter", "Patterns, gaps, and useful next steps are becoming visible."),
        LevelReward("lore_keeper", 7, "Lore Keeper", "A growing library of details now stays within reach."),
        LevelReward("sharp_recall", 8, "Sharp Recall", "Practice is turning recognition into dependable memory."),
        LevelReward("mastery_builder", 9, "Mastery Builder", "Strong topics and weak topics both have a place in the plan."),
        LevelReward("nazo_scholar", 10, "Nazo Scholar", "Ten levels of steady learning earned a distinct identity."),
        LevelReward("mastermind", 15, "Mastermind", "Deep knowledge now spans more than one comfortable category."),
        LevelReward("nazo_sage", 20, "Nazo Sage", "Long-term practice and reflection have become second nature."),
        LevelReward("living_archive", 30, "Living Archive", "An exceptional milestone for a truly durable body of knowledge."),
    )

    fun unlocked(level: Int): List<LevelReward> = rewards.filter { it.level <= level }

    fun next(level: Int): LevelReward? = rewards.firstOrNull { it.level > level }

    fun newlyUnlocked(previousLevel: Int, currentLevel: Int): List<LevelReward> =
        rewards.filter { it.level in (previousLevel + 1)..currentLevel }

    fun find(id: String?): LevelReward? = rewards.firstOrNull { it.id == id }

    fun equipped(id: String?, level: Int): LevelReward? =
        find(id).takeIf { it != null && it.level <= level }
}
