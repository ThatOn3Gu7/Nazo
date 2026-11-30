package quiz.thaton3app.nazo.data.settings

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.ReverseQuiz

class MissedQuestionsIdentityTest {

    private fun question(
        anime: String,
        text: String,
        answer: String = "A",
    ) = Question(
        anime = anime,
        theme = "Story",
        difficulty = "Medium",
        text = text,
        options = listOf(answer, "Wrong B $answer", "Wrong C $answer", "Wrong D $answer"),
        correctAnswer = answer,
        explanation = "Explanation",
    )

    @Test
    fun missesKeepGenericPromptsFromDifferentFranchisesIndependent() {
        val store = MissedQuestionsStore(FakeSharedPreferences())
        val frieren = question("Frieren", "Who is the priest?")
        val trigun = question("Trigun", "Who is the priest?")

        store.recordMiss(frieren)
        store.recordMiss(trigun)
        assertEquals(2, store.count())

        store.recordCorrect(frieren.copy(text = "WHO IS THE PRIEST!!!"))
        assertEquals(listOf("Trigun"), store.practiceSet().map(Question::anime))
    }

    @Test
    fun reverseQuizIdentitySurvivesPersistenceAndRemovesWithItsSourceQuestion() {
        val source = listOf(
            question("Naruto", "Question one?", "Answer one"),
            question("Naruto", "Question two?", "Answer two"),
            question("Naruto", "Question three?", "Answer three"),
            question("Naruto", "Question four?", "Answer four"),
        )
        val reversed = ReverseQuiz.transformDeck(source).first()
        val prefs = FakeSharedPreferences()
        MissedQuestionsStore(prefs).recordMiss(reversed)
        val persisted = prefs.getString("questions", null).orEmpty()
        assertTrue(persisted.contains(reversed.identity))

        // Simulate a pre-identity backup: Reverse Quiz source identity can be
        // recovered from the transformed question's correct option.
        val legacy = JSONArray(persisted).also { array ->
            array.getJSONObject(0).remove("identity")
        }
        prefs.edit().putString("questions", legacy.toString()).commit()
        val restored = MissedQuestionsStore(prefs)
        assertEquals(reversed.identity, restored.practiceSet().single().identity)

        restored.recordCorrect(source.first())
        assertEquals(0, restored.count())
    }
}
