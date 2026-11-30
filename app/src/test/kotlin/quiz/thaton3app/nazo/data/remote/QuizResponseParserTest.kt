package quiz.thaton3app.nazo.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM unit tests for [ApiClient.parseQuestions] — the AI reply validator.
 *
 * These run without any network access: the malformed payloads that a live
 * model will never reliably produce on demand (wrong answer keys, duplicate
 * options, short batches) are fed in as fixtures instead. The rule under test
 * is absolute: invalid data must be REJECTED, never silently promoted into a
 * scored quiz (the old parser answered `options.first()` whenever the declared
 * correctAnswer did not match).
 */
class QuizResponseParserTest {

    private val topic = "Naruto"

    /** JSON-encodes a plain Kotlin string as a JSON string literal. */
    private fun enc(s: String): String =
        "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    /** Builds a JSON options array from plain option texts. */
    private fun opts(vararg o: String): String = o.joinToString(",", "[", "]") { enc(it) }

    /**
     * One question object with sane defaults; every field overridable.
     * Pass `correct = null` to omit the correctAnswer key entirely.
     */
    private fun q(
        question: String = "Who is the Fifth Hokage?",
        options: String = opts("Tsunade", "Jiraiya", "Orochimaru", "Danzo"),
        correct: String? = "Tsunade",
        difficulty: String? = null,
        explanation: String = "Tsunade served as the Fifth Hokage of the Hidden Leaf Village.",
    ): String {
        val correctJson = if (correct == null) "" else ",\"correctAnswer\":${enc(correct)}"
        val difficultyJson = difficulty?.let { ",\"difficulty\":${enc(it)}" }.orEmpty()
        return "{\"question\":${enc(question)},\"options\":$options," +
            "\"theme\":\"CHARACTERS\",\"explanation\":${enc(explanation)}" +
            "$difficultyJson$correctJson}"
    }

    private fun parse(
        json: String,
        expectedCount: Int = 0,
        requestedDifficulty: String = "Medium",
        finaleDifficulty: String? = null,
    ) = ApiClient.parseQuestions(
        raw = json,
        topic = topic,
        expectedCount = expectedCount,
        requestedDifficulty = requestedDifficulty,
        finaleDifficulty = finaleDifficulty,
    )

    // ---------------------------------------------------------------- valid

    @Test
    fun validBareArrayParses() {
        val qs = parse("[" + q() + "]", expectedCount = 1)
        assertEquals(1, qs.size)
        val item = qs[0]
        assertEquals("Who is the Fifth Hokage?", item.text)
        assertEquals(listOf("Tsunade", "Jiraiya", "Orochimaru", "Danzo"), item.options)
        assertEquals("Tsunade", item.correctAnswer)
        // Invariant that makes scoring safe: the scored answer is one of the options.
        assertTrue(item.correctAnswer in item.options)
    }

    @Test
    fun wrappedObjectAndFencedAndReasoningPayloadsParse() {
        assertEquals(1, parse("{\"questions\":[" + q() + "]}", 1).size)
        assertEquals(1, parse("Sure!\n```json\n[" + q() + "]\n```\nHope that helps.", 1).size)
        assertEquals(1, parse("<think>hmm, tsunade probably...</think>[" + q() + "]", 1).size)
    }

    @Test
    fun fixedDifficultyTagsGeneratedQuestionsWithTheRequestedTier() {
        val qs = parse("[" + q(difficulty = "Easy") + "]", 1, requestedDifficulty = "Hard")
        assertEquals("Hard", qs.single().difficulty)
    }

    @Test
    fun finaleDeckUsesADistinctCacheIdentity() {
        val ordinary = QuizCache.key("provider", "model", topic, "Medium", 10)
        val finale = QuizCache.key(
            "provider",
            "model",
            topic,
            "Medium",
            10,
            finaleDifficulty = "Hard",
        )

        assertNotEquals(ordinary, finale)
    }

    @Test
    fun categoryClimbUsesADistinctCacheIdentity() {
        val ordinary = QuizCache.key("provider", "model", topic, "Adaptive", 10)
        val climb = QuizCache.key(
            "provider",
            "model",
            topic,
            "Adaptive",
            10,
            categoryClimb = true,
        )

        assertNotEquals(ordinary, climb)
    }

    @Test
    fun reverseQuizUsesADistinctCacheIdentity() {
        val ordinary = QuizCache.key("provider", "model", topic, "Medium", 10)
        val reversed = QuizCache.key(
            "provider",
            "model",
            topic,
            "Medium",
            10,
            reverseQuiz = true,
        )

        assertNotEquals(ordinary, reversed)
    }

    @Test
    fun finaleDifficultyOnlyElevatesTheLastGeneratedQuestion() {
        val raw = "[" +
            q(question = "Regular one?", difficulty = "Medium") + "," +
            q(question = "Final one?", difficulty = "Medium") +
            "]"
        val qs = parse(
            raw,
            expectedCount = 2,
            requestedDifficulty = "Medium",
            finaleDifficulty = "Hard",
        )

        assertEquals(listOf("Medium", "Hard"), qs.map { it.difficulty })
    }

    @Test
    fun adaptiveGenerationPreservesEachDeclaredTier() {
        val raw = "[" +
            q(question = "Easy one?", difficulty = "Easy") + "," +
            q(question = "Hard one?", difficulty = "Hard") +
            "]"
        val qs = parse(raw, 2, requestedDifficulty = "Adaptive")
        assertEquals(listOf("Easy", "Hard"), qs.map { it.difficulty })
    }

    @Test
    fun adaptiveGenerationRejectsMissingOrUnknownTierLabels() {
        assertThrows(Exception::class.java) {
            parse("[" + q(difficulty = null) + "]", 1, requestedDifficulty = "Adaptive")
        }
        assertThrows(Exception::class.java) {
            parse("[" + q(difficulty = "Impossible") + "]", 1, requestedDifficulty = "Adaptive")
        }
    }

    @Test
    fun answersMatchIgnoringCaseAndWhitespace() {
        // The model's declared answer may differ cosmetically from the option
        // text. That is a MATCH, and the option's own text becomes the answer.
        for (declared in listOf("tsunade", "  Tsunade  ", "TsuNade")) {
            val qs = parse("[" + q(correct = declared) + "]", 1)
            assertEquals("Tsunade", qs[0].correctAnswer)
        }
    }

    @Test
    fun numberOptionsCoerceToStringsConsistently() {
        // "How many tailed beasts?"-style options arrive as JSON numbers.
        val raw = "[{\"question\":\"How many tailed beasts exist?\",\"options\":[1,\"2\",3,4]," +
            "\"correctAnswer\":\"3\",\"theme\":\"T\"," +
            "\"explanation\":\"The fixture uses a complete explanatory sentence.\"}]"
        val qs = parse(raw, 1)
        assertEquals(listOf("1", "2", "3", "4"), qs[0].options)
        assertEquals("3", qs[0].correctAnswer)
    }

    // ------------------------------------------------------------- malformed

    @Test
    fun malformedJsonThrows() {
        assertThrows(Exception::class.java) { parse("I am not JSON at all.") }
    }

    @Test
    fun missingAnswerRejectsQuestion() {
        // No correctAnswer key: the old parser silently scored options.first().
        assertThrows(Exception::class.java) { parse("[" + q(correct = null) + "]", 1) }
    }

    @Test
    fun answerMatchingNoOptionRejectsQuestion() {
        assertThrows(Exception::class.java) { parse("[" + q(correct = "Kakashi") + "]", 1) }
        // A letter/index answer is NOT a licence to guess either.
        assertThrows(Exception::class.java) { parse("[" + q(correct = "A") + "]", 1) }
    }

    @Test
    fun blankAnswerRejectsQuestion() {
        assertThrows(Exception::class.java) { parse("[" + q(correct = "   ") + "]", 1) }
    }

    @Test
    fun badQuestionIsRejectedNotRescuedByOptionsFirst() {
        // 2 requested, one question has a wrong-answer key: the payload must
        // FAIL the count check (1 of 2), proving the bad question was dropped
        // instead of being scored as options.first() ("Tsunade").
        val err = assertThrows(Exception::class.java) {
            parse("[" + q(correct = "Kakashi") + "," + q() + "]", 2)
        }
        assertTrue(err.message!!.contains("1 of 2"))
    }

    @Test
    fun duplicateOptionsReject() {
        assertThrows(Exception::class.java) {
            parse("[" + q(options = opts("Tsunade", "Tsunade", "Jiraiya", "Danzo")) + "]", 1)
        }
        // Case-insensitive duplicates count too.
        assertThrows(Exception::class.java) {
            parse("[" + q(options = opts("Tsunade", "tsunade", "Jiraiya", "Danzo")) + "]", 1)
        }
    }

    @Test
    fun incorrectOptionCountsReject() {
        assertThrows(Exception::class.java) {
            parse("[" + q(options = opts("A", "B", "C"), correct = "A") + "]", 1)
        }
        assertThrows(Exception::class.java) {
            parse("[" + q(options = opts("A", "B", "C", "D", "E"), correct = "A") + "]", 1)
        }
    }

    @Test
    fun blankOptionRejectsQuestion() {
        // A blank entry is not silently dropped to shrink the set to three.
        assertThrows(Exception::class.java) {
            parse("[" + q(options = opts("Tsunade", "", "Jiraiya", "Danzo")) + "]", 1)
        }
    }

    @Test
    fun missingOptionsRejectsQuestion() {
        assertThrows(Exception::class.java) {
            parse("[{\"question\":\"Q?\",\"correctAnswer\":\"A\",\"theme\":\"T\"}]", 1)
        }
    }

    @Test
    fun blankQuestionRejectsQuestion() {
        assertThrows(Exception::class.java) { parse("[" + q(question = "   ") + "]", 1) }
    }

    @Test
    fun nonObjectElementDoesNotPoisonTheBatch() {
        // One garbage array element is one malformed question — the two good
        // ones still come through.
        val qs = parse("[" + q() + ",\"garbage\"," + q(question = "Who is the Sixth Hokage?") + "]", 2)
        assertEquals(2, qs.size)
    }

    // ------------------------------------------------------- batch completeness

    @Test
    fun incompleteQuestionSetThrows() {
        val err = assertThrows(Exception::class.java) {
            parse("[" + q() + "]", expectedCount = 10)
        }
        assertTrue(err.message!!.contains("1 of 10"))
    }

    @Test
    fun cosmeticDuplicateQuestionsDoNotSatisfyTheRequestedCount() {
        val duplicate = q(question = " WHO IS THE FIFTH HOKAGE!!! ")
        val err = assertThrows(Exception::class.java) {
            parse("[" + q() + "," + duplicate + "]", expectedCount = 2)
        }

        assertTrue(err.message!!.contains("1 of 2 unique valid questions"))
    }

    @Test
    fun allInvalidPayloadThrows() {
        val err = assertThrows(Exception::class.java) {
            parse(
                "[" + q(correct = "Kakashi") + "," + q(options = opts("A", "A", "B", "C")) + "]",
                5,
            )
        }
        assertTrue(err.message!!.contains("0 of 5"))
    }

    @Test
    fun extrasAreTruncatedToTheRequestedCount() {
        val three = "[" + q() + "," +
            q(question = "Who trained Naruto during the time skip?") + "," +
            q(question = "Which village does Gaara lead?") + "]"
        assertEquals(2, parse(three, 2).size)
        assertEquals(3, parse(three, 3).size)
    }

    @Test
    fun qualityGateUsesSurplusCandidatesAfterRejectingAGiveaway() {
        val raw = "[" +
            q(question = "Which option is Tsunade?") + "," +
            q() + "," +
            q(
                question = "Who trained Naruto during the time skip?",
                correct = "Jiraiya",
                explanation = "Jiraiya trained Naruto away from the village during that period.",
            ) + "]"

        val questions = parse(raw, expectedCount = 2)

        assertEquals(2, questions.size)
        assertTrue(questions.none { it.text == "Which option is Tsunade?" })
    }

    @Test
    fun qualityGateExplainsAnIncompleteApprovedBatch() {
        val error = assertThrows(Exception::class.java) {
            parse(
                "[" + q(question = "Which option is Tsunade?") + "," + q() + "]",
                expectedCount = 2,
            )
        }

        assertTrue(error.message!!.contains("after quality scoring"))
        assertTrue(error.message!!.contains("qualityRejected=1"))
    }

    @Test
    fun everyAcceptedQuestionAlwaysHasItsAnswerAmongOptions() {
        val qs = parse(
            "[" + q() + "," +
                q(
                    question = "Who trained Naruto during the time skip?",
                    correct = "  jiraiya ",
                    explanation = "Jiraiya trained Naruto away from the village during that period.",
                ) + "]",
            2,
        )
        qs.forEach { assertTrue(it.correctAnswer in it.options) }
        assertEquals("Jiraiya", qs[1].correctAnswer)
    }
}
