package quiz.thaton3app.nazo.daily

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.LocalQuestionBank
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.QuizStats
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

/**
 * JVM contracts for date-seeded challenge reproducibility.
 *
 * A matching versioned code must identify the same questions, order, options,
 * answers, and explanations regardless of repeated calls, source collection
 * order, or another period being generated in between. Weekly tooling follows
 * the same contract on a Monday-to-Sunday boundary without adding a new mode.
 */
class DailyChallengeTest {

    private val days = listOf(20_000L, 20_001L, 20_123L, 25_000L)

    private fun signature(qs: List<Question>) =
        qs.map { listOf(it.identity, it.options.joinToString("|"), it.correctAnswer) }

    private fun fixtureQuestion(id: Int, difficulty: String) = Question(
        id = id,
        anime = "Fixture Anime $id",
        theme = "LORE",
        difficulty = difficulty,
        text = "Fixture question $id?",
        options = listOf("A$id", "B$id", "C$id", "D$id"),
        correctAnswer = "A$id",
        explanation = "Fixture explanation $id",
    )

    // ---------------------------------------------------------- determinism

    @Test
    fun sameEpochDayIsIdenticalEveryTime() {
        for (day in days) {
            val first = DailyChallenge.questionsFor(day)
            repeat(3) {
                assertEquals(signature(first), signature(DailyChallenge.questionsFor(day)))
            }
        }
    }

    @Test
    fun interleavedCallsForOtherDaysDoNotChangeTheRun() {
        // The regression that motivated this suite: computing other days in
        // between must not perturb one day's questions or option order.
        val day = 20_000L
        val first = signature(DailyChallenge.questionsFor(day))
        DailyChallenge.questionsFor(day + 1)
        DailyChallenge.questionsFor(day + 345)
        DailyChallenge.questionsFor(25_000L)
        assertEquals(first, signature(DailyChallenge.questionsFor(day)))
    }

    @Test
    fun differentDaysProduceDifferentRuns() {
        assertNotEquals(
            signature(DailyChallenge.questionsFor(20_000L)),
            signature(DailyChallenge.questionsFor(20_001L)),
        )
        assertNotEquals(
            signature(DailyChallenge.questionsFor(25_000L)),
            signature(DailyChallenge.questionsFor(25_001L)),
        )
    }

    @Test
    fun challengeCodeIdentifiesTheExactVersionedDailyDeck() {
        val day = 20_000L
        val first = DailyChallenge.challengeCodeFor(day)

        assertTrue(first.startsWith("D${SeededChallengeSets.ALGORITHM_VERSION}-"))
        assertEquals(first, DailyChallenge.challengeCodeFor(day))
        assertNotEquals(first, DailyChallenge.challengeCodeFor(day + 1L))
    }

    @Test
    fun algorithmVersionOneKeepsItsGoldenDeckAndCode() {
        val pool = listOf(
            fixtureQuestion(1, "Easy"),
            fixtureQuestion(2, "Easy"),
            fixtureQuestion(3, "Medium"),
            fixtureQuestion(4, "Medium"),
            fixtureQuestion(5, "Hard"),
        )
        val set = SeededChallengeSets.generate(
            period = SeededChallengePeriod.day(20_000L),
            stageMultiplier = 1,
            pool = pool,
        )

        assertEquals(SeededChallengeSets.ALGORITHM_VERSION, set.algorithmVersion)
        assertEquals("D1-FFK-35E42BFF3F", set.code)
        assertEquals(
            listOf(
                listOf("A2", "C2", "D2", "B2"),
                listOf("B1", "C1", "D1", "A1"),
                listOf("B4", "D4", "A4", "C4"),
                listOf("D3", "A3", "B3", "C3"),
                listOf("B5", "C5", "A5", "D5"),
            ),
            set.questions.map(Question::options),
        )
    }

    @Test
    fun exactDeckCodeMatchesGenerationAndTracksPersistedOptionOrder() {
        val day = 20_000L
        val set = SeededChallengeSets.daily(day)
        val exact = SeededChallengeSets.exactDailyCode(
            epochDay = day,
            questions = set.questions,
            algorithmVersion = set.algorithmVersion,
        )
        val changedOptions = set.questions.toMutableList().also { questions ->
            val original = questions[0]
            questions[0] = original.copy(options = original.options.reversed())
                .withStableIdentity(original.identity)
        }

        assertEquals(set.code, exact)
        assertTrue(SeededChallengeSets.isExactDailyCode(exact, day, set.questions))
        assertNotEquals(
            exact,
            SeededChallengeSets.exactDailyCode(
                epochDay = day,
                questions = changedOptions,
                algorithmVersion = set.algorithmVersion,
            ),
        )
    }

    @Test
    fun authoredPoolOrderCannotChangeASeededSet() {
        val period = SeededChallengePeriod.day(20_000L)
        val pool = LocalQuestionBank.stablePool()
        val first = SeededChallengeSets.generate(period, stageMultiplier = 1, pool = pool)
        val reversed = SeededChallengeSets.generate(
            period,
            stageMultiplier = 1,
            pool = pool.reversed(),
        )

        assertEquals(signature(first.questions), signature(reversed.questions))
        assertEquals(first.code, reversed.code)
    }

    @Test
    fun challengeFingerprintChangesWhenSelectedContentChanges() {
        val period = SeededChallengePeriod.day(20_000L)
        val pool = LocalQuestionBank.stablePool()
        val original = SeededChallengeSets.generate(period, stageMultiplier = 1, pool = pool)
        val changedIdentity = original.questions.first().identity
        val changedPool = pool.map { question ->
            if (question.identity == changedIdentity) {
                question.copy(explanation = question.explanation + " Updated.")
            } else {
                question
            }
        }
        val changed = SeededChallengeSets.generate(
            period,
            stageMultiplier = 1,
            pool = changedPool,
        )

        assertEquals(
            original.questions.map(Question::identity),
            changed.questions.map(Question::identity),
        )
        assertNotEquals(original.code, changed.code)
    }

    @Test
    fun weeklyPeriodsStayMondayToSundayAcrossSundayAndNewYearBoundaries() {
        val sunday = SeededChallengePeriod.weekContaining(20_086L) // 2024-12-29
        val monday = SeededChallengePeriod.weekContaining(20_087L) // 2024-12-30
        val newYearsDay = SeededChallengePeriod.weekContaining(20_089L) // 2025-01-01
        val followingSunday = SeededChallengePeriod.weekContaining(20_093L) // 2025-01-05
        val nextMonday = SeededChallengePeriod.weekContaining(20_094L) // 2025-01-06

        assertEquals(20_080L, sunday.startEpochDay)
        assertEquals(20_086L, sunday.endEpochDay)
        assertEquals(20_087L, monday.startEpochDay)
        assertEquals(20_093L, monday.endEpochDay)
        assertEquals(monday, newYearsDay)
        assertEquals(monday, followingSunday)
        assertEquals(20_094L, nextMonday.startEpochDay)
        assertEquals(20_100L, nextMonday.endEpochDay)
        assertNotEquals(monday, nextMonday)
    }

    @Test
    fun weeklySeedUsesOneMondayToSundaySetThenRollsOver() {
        val monday = 20_003L // 2024-10-07, a Monday.
        val codes = (monday..monday + 6L).map { SeededChallengeSets.weekly(it).code }
        val code = codes.distinct().single()
        val weekly = SeededChallengeSets.weekly(monday)

        assertEquals(monday, weekly.period.startEpochDay)
        assertEquals(monday + 6L, weekly.period.endEpochDay)
        assertTrue(code.startsWith("W${SeededChallengeSets.ALGORITHM_VERSION}-"))
        assertNotEquals(code, SeededChallengeSets.weekly(monday + 7L).code)
        assertEquals(SeededChallengeSets.WEEKLY_QUESTION_COUNT, weekly.questions.size)
        assertEquals(
            listOf(4, 4, 2),
            DailyLadder.stages.map { stage ->
                weekly.questions.count { stage.acceptsDifficulty(it.difficulty) }
            },
        )
    }

    // ------------------------------------------------------------- shape

    @Test
    fun everyDayHasExactlyFiveQuestions() {
        for (day in days) {
            assertEquals(DailyChallenge.QUESTION_COUNT, DailyChallenge.questionsFor(day).size)
            assertEquals(5, DailyChallenge.questionsFor(day).size)
        }
    }

    @Test
    fun everyQuestionHasFourDistinctOptionsAndItsAnswerAmongThem() {
        for (day in days) {
            for (q in DailyChallenge.questionsFor(day)) {
                assertEquals(4, q.options.size)
                assertTrue(q.options.all { it.isNotBlank() })
                assertEquals(4, q.options.toSet().size)
                assertTrue(
                    "scored answer must be one of the options: ${q.correctAnswer}",
                    q.correctAnswer in q.options,
                )
            }
        }
    }

    @Test
    fun difficultyRampIsTwoEasyTwoMediumOneHardOrOtaku() {
        for (day in days) {
            val qs = DailyChallenge.questionsFor(day)
            val counts = qs.groupingBy { it.difficulty.lowercase() }.eachCount()
            assertEquals(2, counts["easy"])
            assertEquals(2, counts["medium"])
            assertEquals(
                1,
                (counts["hard"] ?: 0) + (counts["otaku master"] ?: 0),
            )
        }
    }

    // ------------------------------------------------------------- ladder

    @Test
    fun ladderDefinesOneFiveQuestionWarmUpClimbAndSummit() {
        assertEquals(
            listOf("Warm-up", "Climb", "Summit"),
            DailyLadder.stages.map { it.title },
        )
        assertEquals(listOf(2, 2, 1), DailyLadder.stages.map { it.questionCount })
        assertEquals(
            DailyChallenge.QUESTION_COUNT,
            DailyLadder.stages.sumOf { it.questionCount },
        )
    }

    @Test
    fun everyQuestionPositionMapsToItsVisibleStageAndDifficulty() {
        val expectedStages = listOf(
            DailyLadderStage.WARM_UP,
            DailyLadderStage.WARM_UP,
            DailyLadderStage.CLIMB,
            DailyLadderStage.CLIMB,
            DailyLadderStage.SUMMIT,
        )
        expectedStages.forEachIndexed { index, expected ->
            val progress = DailyLadder.progressForQuestion(index)!!
            assertEquals(expected, progress.stage)
            assertEquals(index, progress.questionIndex)
            assertEquals(expected.ordinal + 1, progress.stageNumber)
            assertEquals(3, progress.totalStages)
        }
        assertEquals(1, DailyLadder.progressForQuestion(0)!!.questionInStage)
        assertEquals(2, DailyLadder.progressForQuestion(1)!!.questionInStage)
        assertEquals(1, DailyLadder.progressForQuestion(2)!!.questionInStage)
        assertEquals(2, DailyLadder.progressForQuestion(3)!!.questionInStage)
        assertEquals(1, DailyLadder.progressForQuestion(4)!!.questionInStage)
        assertNull(DailyLadder.progressForQuestion(-1))
        assertNull(DailyLadder.progressForQuestion(5))
    }

    @Test
    fun generatedRunFollowsTheDifficultyPromisedByEachLadderStage() {
        for (day in days) {
            DailyChallenge.questionsFor(day).forEachIndexed { index, question ->
                val stage = DailyLadder.stageForQuestion(index)!!
                assertTrue(
                    "${stage.title} cannot contain ${question.difficulty}",
                    stage.acceptsDifficulty(question.difficulty),
                )
            }
        }
    }

    // ---------------------------------------------------------- day boundary

    @Test
    fun dayBoundaryStaysOnQuizStatsLocalEpochDay() {
        assertEquals(QuizStats.localEpochDay(), DailyChallenge.todayEpochDay())
    }

    @Test
    fun replayedOrRegeneratedDailyCompletionCannotAwardTheSameDayTwice() {
        val prefs = FakeSharedPreferences()
        val store = DailyStore(prefs)
        val day = 22_000L

        assertEquals(70, store.recordCompletionForDay(day, 5, 5, "completion:daily-a"))
        assertEquals(0, DailyStore(prefs).recordCompletionForDay(day, 5, 5, "completion:daily-a"))
        assertEquals(0, DailyStore(prefs).recordCompletionForDay(day, 5, 5, "completion:daily-b"))
        assertEquals(1, store.completedCount())
        assertEquals(70, store.totalBonusXp())
        assertEquals(DailyChallenge.challengeCodeFor(day), store.lastChallengeCode())
    }

    @Test
    fun outOfOrderLedgerReplayAwardsDistinctDailyDatesOnce() {
        val prefs = FakeSharedPreferences()
        val store = DailyStore(prefs)

        assertEquals(60, store.recordCompletionForDay(22_001L, 4, 5, "completion:newer"))
        assertEquals(50, store.recordCompletionForDay(22_000L, 3, 5, "completion:older"))
        assertEquals(0, store.recordCompletionForDay(22_000L, 3, 5, "completion:older"))
        assertEquals(2, store.completedCount())
        assertEquals(110, store.totalBonusXp())
        assertEquals(22_001L, prefs.getLong("last_day", -1L))
        assertEquals(DailyChallenge.challengeCodeFor(22_001L), store.lastChallengeCode())
    }
}
