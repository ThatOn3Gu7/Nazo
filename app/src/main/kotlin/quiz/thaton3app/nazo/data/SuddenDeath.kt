package quiz.thaton3app.nazo.data

/** Rules shared by Sudden Death orchestration, rewards, persistence, and copy. */
object SuddenDeath {
    const val MODE = "sudden-death"
    const val DONE_MODE = "sudden-death-done"
    const val LABEL = "Sudden Death"
    const val EXTRA_XP_PER_CORRECT = 10
    const val INITIAL_BATCH_SIZE = 5

    /** Normal correct-answer XP is 10, so this durable bonus makes each clear worth 2× XP. */
    fun bonusXp(correctStreak: Int): Int =
        correctStreak.coerceAtLeast(0) * EXTRA_XP_PER_CORRECT

    fun runEnds(correct: Boolean): Boolean = !correct

    fun livesLeft(wrongs: Int): Int = (1 - wrongs).coerceIn(0, 1)
}
