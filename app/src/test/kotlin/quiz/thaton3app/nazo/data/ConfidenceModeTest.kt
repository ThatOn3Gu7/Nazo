package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfidenceModeTest {

    @Test
    fun answerLocksIntoRatingStageAndCannotRevealWithoutARating() {
        assertEquals(
            ConfidenceQuestionStage.ANSWERING,
            confidenceQuestionStage(confidenceMode = true, lockedAnswer = null, graded = false),
        )
        assertEquals(
            ConfidenceQuestionStage.RATING,
            confidenceQuestionStage(confidenceMode = true, lockedAnswer = "A", graded = false),
        )
        assertEquals(
            ConfidenceQuestionStage.REVEALED,
            confidenceQuestionStage(confidenceMode = true, lockedAnswer = null, graded = true),
        )
        assertTrue(!confidenceCanReveal(confidenceMode = true, rating = null))
        assertTrue(confidenceCanReveal(confidenceMode = true, rating = ConfidenceRating.GUESSING))
        assertTrue(confidenceCanReveal(confidenceMode = false, rating = null))
    }

    @Test
    fun summarySeparatesKnowledgeLuckAcknowledgedGapsAndMisconceptions() {
        val questions = List(6) { index -> question(index) }
        val answers = listOf("A", "A", "A", "B", "B", null)
        val responses = listOf(
            ConfidenceResponse(ConfidenceRating.CERTAIN),
            ConfidenceResponse(ConfidenceRating.PRETTY_SURE),
            ConfidenceResponse(ConfidenceRating.GUESSING),
            ConfidenceResponse(ConfidenceRating.GUESSING),
            ConfidenceResponse(ConfidenceRating.CERTAIN),
            ConfidenceResponse(rating = null),
        )

        val summary = ConfidenceRunSummary.from(questions, answers, responses)

        assertEquals(5, summary.ratedAnswers)
        assertEquals(2, summary.knownAnswers)
        assertEquals(1, summary.uncertainCorrect)
        assertEquals(1, summary.acknowledgedGaps)
        assertEquals(1, summary.misconceptions)
        assertEquals(0, summary.assistedAnswers)
        assertEquals(ConfidenceCalibration.WELL_CALIBRATED, summary.calibration)
    }

    @Test
    fun assistedCorrectAnswerIsUncertainEvidenceRatherThanMastery() {
        val summary = ConfidenceRunSummary.from(
            questions = listOf(question(1)),
            userAnswers = listOf("A"),
            responses = listOf(
                ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = true)
            ),
        )

        assertEquals(0, summary.knownAnswers)
        assertEquals(1, summary.uncertainCorrect)
        assertEquals(1, summary.assistedAnswers)
        assertEquals(
            'k',
            confidenceEvidenceCode(
                correct = true,
                response = ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = true),
            ),
        )
        assertTrue(confidenceEvidenceMasteryPercent("k") < confidenceEvidenceMasteryPercent("K"))
    }

    @Test
    fun calibrationCallsOutRepeatedUnderAndOverConfidence() {
        val questions = List(3) { question(it) }

        val underConfident = ConfidenceRunSummary.from(
            questions,
            listOf("A", "A", "A"),
            List(3) { ConfidenceResponse(ConfidenceRating.GUESSING) },
        )
        val overConfident = ConfidenceRunSummary.from(
            questions,
            listOf("B", "B", "A"),
            List(3) { ConfidenceResponse(ConfidenceRating.CERTAIN) },
        )

        assertEquals(ConfidenceCalibration.KNOWLEDGE_RAN_AHEAD, underConfident.calibration)
        assertEquals(ConfidenceCalibration.CONFIDENCE_RAN_HIGH, overConfident.calibration)
    }

    @Test
    fun recordingConfidenceAddsBoundedEvidenceWithoutChangingOrdinaryScoring() {
        val questions = List(10) { question(it) }
        val answers = List(10) { index -> if (index == 9) "B" else "A" }
        val responses = List(10) { index ->
            when (index) {
                0 -> ConfidenceResponse(ConfidenceRating.GUESSING)
                9 -> ConfidenceResponse(ConfidenceRating.CERTAIN, assisted = true)
                else -> ConfidenceResponse(ConfidenceRating.CERTAIN)
            }
        }

        val stats = QuizStats().record(
            difficulty = "Hard",
            questions = questions,
            userAnswers = answers,
            confidenceResponses = responses,
        )

        assertEquals(1, stats.totalQuizzes)
        assertEquals(10, stats.totalQuestionsAnswered)
        assertEquals(9, stats.totalCorrect)
        assertEquals("KKKKKKKm", stats.animeConfidenceEvidence.getValue("Test Anime"))
        assertEquals(QuizStats.RECENT_CONFIDENCE_EVIDENCE_LIMIT, stats.animeConfidenceEvidence.getValue("Test Anime").length)
    }

    @Test
    fun compactEvidenceCountsEveryLearningSignal() {
        val evidence = "KRLWGMrwm"

        assertEquals(2, confidenceEvidenceUncertainCorrect(evidence))
        assertEquals(3, confidenceEvidenceAcknowledgedGaps(evidence))
        assertEquals(2, confidenceEvidenceMisconceptions(evidence))
    }

    private fun question(index: Int) = Question(
        anime = "Test Anime",
        text = "Question $index",
        options = listOf("A", "B", "C", "D"),
        correctAnswer = "A",
        explanation = "Because A is correct.",
    )
}
