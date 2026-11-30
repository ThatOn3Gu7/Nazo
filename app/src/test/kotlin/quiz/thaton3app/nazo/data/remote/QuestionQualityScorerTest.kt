package quiz.thaton3app.nazo.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.Question

class QuestionQualityScorerTest {
    private fun question(
        text: String = "Who served as the Fifth Hokage of the Hidden Leaf Village?",
        options: List<String> = listOf("Tsunade", "Jiraiya", "Orochimaru", "Danzo"),
        correct: String = "Tsunade",
        explanation: String = "Tsunade took office as the village's Fifth Hokage after Hiruzen's death.",
    ) = Question(
        anime = "Naruto",
        theme = "CHARACTERS",
        difficulty = "Medium",
        text = text,
        options = options,
        correctAnswer = correct,
        explanation = explanation,
    )

    @Test
    fun clearQuestionReceivesAPlayableScore() {
        val assessment = QuestionQualityScorer.assess(question())

        assertTrue(assessment.accepted)
        assertEquals(100, assessment.score)
        assertTrue(assessment.issues.isEmpty())
    }

    @Test
    fun answerLeakAndSubjectiveWordingAreRejected() {
        val leaked = QuestionQualityScorer.assess(
            question(text = "Which option is Tsunade?"),
        )
        assertFalse(leaked.accepted)
        assertTrue(QuestionQualityIssue.AnswerLeakedByQuestion in leaked.issues)

        val subjective = QuestionQualityScorer.assess(
            question(
                text = "Who is the strongest character in Naruto?",
                options = listOf("Kaguya", "Naruto", "Sasuke", "Madara"),
                correct = "Kaguya",
            ),
        )
        assertFalse(subjective.accepted)
        assertTrue(QuestionQualityIssue.SubjectiveOrAmbiguous in subjective.issues)
    }

    @Test
    fun placeholderAndMissingExplanationAreRejectedAsMalformed() {
        val assessment = QuestionQualityScorer.assess(
            question(text = "Question 2", explanation = ""),
        )

        assertFalse(assessment.accepted)
        assertTrue(QuestionQualityIssue.PlaceholderText in assessment.issues)
        assertTrue(QuestionQualityIssue.MissingExplanation in assessment.issues)
    }

    @Test
    fun metaAndOverlappingOptionsAreRejected() {
        val meta = QuestionQualityScorer.assess(
            question(options = listOf("Tsunade", "Jiraiya", "Orochimaru", "All of the above")),
        )
        assertFalse(meta.accepted)
        assertTrue(QuestionQualityIssue.MetaOption in meta.issues)

        val overlap = QuestionQualityScorer.assess(
            question(
                text = "Who became the jinchuriki of the Nine-Tails?",
                options = listOf("Naruto", "Naruto Uzumaki", "Kushina", "Minato"),
                correct = "Naruto Uzumaki",
            ),
        )
        assertFalse(overlap.accepted)
        assertTrue(QuestionQualityIssue.OverlappingOptions in overlap.issues)
    }

    @Test
    fun distinctiveCorrectAnswerShapeIsRejectedAsAGiveaway() {
        val assessment = QuestionQualityScorer.assess(
            question(
                text = "How many tailed beasts are traditionally counted?",
                options = listOf("1", "2", "3", "Nine"),
                correct = "Nine",
            ),
        )

        assertFalse(assessment.accepted)
        assertTrue(QuestionQualityIssue.CorrectAnswerKindOutlier in assessment.issues)
    }

    @Test
    fun nearDuplicateBatchKeepsOnlyTheHigherQualityVersion() {
        val first = question(
            text = "Who served as the Fifth Hokage of Konoha?",
            explanation = "Tsunade was Fifth Hokage.",
        )
        val stronger = question(
            text = "Which ninja became Konoha's Fifth Hokage?",
            explanation = "Tsunade returned to Konoha and formally served as its Fifth Hokage.",
        )

        val batch = QuestionQualityScorer.filterBatch(listOf(first, stronger))

        assertEquals(1, batch.accepted.size)
        assertEquals(stronger.text, batch.accepted.single().text)
        assertEquals(1, batch.duplicateCount)
    }

    @Test
    fun rewordingAnAvoidedQuestionDoesNotReachPlay() {
        val candidate = question(text = "Which ninja became Konoha's Fifth Hokage?")
        val batch = QuestionQualityScorer.filterBatch(
            questions = listOf(candidate),
            avoidQuestions = listOf("Who served as the Fifth Hokage of Konoha?"),
        )

        assertTrue(batch.accepted.isEmpty())
        assertEquals(1, batch.duplicateCount)
    }
}
