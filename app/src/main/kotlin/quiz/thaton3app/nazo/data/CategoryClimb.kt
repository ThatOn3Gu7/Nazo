package quiz.thaton3app.nazo.data

import kotlin.math.abs

/**
 * Finite progression from broadly recognizable facts to specialist knowledge.
 *
 * The tier for a question depends only on its position and deck size, so it is
 * stable across option shuffles, process restoration, and local/AI sources.
 */
object CategoryClimb {
    const val MODE = "category-climb"
    const val LABEL = "Category Climb"
    const val TIER_COUNT = 4

    enum class Tier(
        val title: String,
        val focus: String,
        val difficulty: AdaptiveTier,
    ) {
        BROAD_KNOWLEDGE(
            title = "Broad Knowledge",
            focus = "Popular characters, worlds, and headline facts",
            difficulty = AdaptiveTier.EASY,
        ),
        CORE_THEME(
            title = "Core Theme",
            focus = "Central cast, setting, powers, and major arcs",
            difficulty = AdaptiveTier.MEDIUM,
        ),
        DEEP_CUTS(
            title = "Deep Cuts",
            focus = "Supporting details and specific story moments",
            difficulty = AdaptiveTier.HARD,
        ),
        SPECIALIST(
            title = "Specialist",
            focus = "Obscure lore, chronology, and production knowledge",
            difficulty = AdaptiveTier.OTAKU_MASTER,
        ),
    }

    data class Progress(
        val tier: Tier,
        val tierNumber: Int,
        val totalTiers: Int,
        val questionInTier: Int,
        val questionsInTier: Int,
    )

    fun tierForQuestion(questionIndex: Int, questionCount: Int): Tier {
        if (questionCount <= 0) return Tier.BROAD_KNOWLEDGE
        val safeIndex = questionIndex.coerceIn(0, questionCount - 1)
        val tierIndex = (safeIndex * TIER_COUNT / questionCount)
            .coerceIn(0, Tier.entries.lastIndex)
        return Tier.entries[tierIndex]
    }

    fun progressForQuestion(questionIndex: Int, questionCount: Int): Progress {
        val tier = tierForQuestion(questionIndex, questionCount)
        val assignments = (0 until questionCount.coerceAtLeast(0)).map {
            tierForQuestion(it, questionCount)
        }
        val first = assignments.indexOf(tier).coerceAtLeast(0)
        return Progress(
            tier = tier,
            tierNumber = tier.ordinal + 1,
            totalTiers = TIER_COUNT,
            questionInTier = (questionIndex - first + 1).coerceAtLeast(1),
            questionsInTier = assignments.count { it == tier }.coerceAtLeast(1),
        )
    }

    /** Picks one coherent local theme when the player leaves the topic blank. */
    fun singleThemeCandidates(candidates: List<Question>): List<Question> {
        if (candidates.isEmpty()) return emptyList()
        val groups = candidates.groupBy { it.anime.trim().lowercase() }
        return groups.values.maxWithOrNull(
            compareBy<List<Question>> { group ->
                group.mapNotNull { AdaptiveTier.fromLabel(it.difficulty) }.distinct().size
            }.thenBy { it.size },
        ).orEmpty()
    }

    /**
     * Builds one deterministic climb while preserving source order as the
     * tie-breaker. Exact-tier candidates are preferred; sparse local topics
     * gracefully borrow the nearest tier rather than shortening the run.
     */
    fun arrangeDeck(candidates: List<Question>, count: Int): List<Question> {
        if (count <= 0 || candidates.isEmpty()) return emptyList()
        val remaining = candidates.distinctBy(Question::identity).toMutableList()
        val selected = mutableListOf<Question>()
        repeat(minOf(count, remaining.size)) { questionIndex ->
            val target = tierForQuestion(questionIndex, count).difficulty
            val bestIndex = remaining.indices.minWithOrNull(
                compareBy<Int> { index ->
                    val candidateTier = AdaptiveTier.fromLabel(remaining[index].difficulty)
                        ?: AdaptiveTier.MEDIUM
                    abs(candidateTier.ordinal - target.ordinal)
                }.thenBy { it },
            ) ?: return@repeat
            selected += remaining.removeAt(bestIndex)
        }
        return selected
    }
}
