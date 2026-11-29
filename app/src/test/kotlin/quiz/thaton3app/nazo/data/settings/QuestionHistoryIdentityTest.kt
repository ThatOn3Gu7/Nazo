package quiz.thaton3app.nazo.data.settings

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.Question

class QuestionHistoryIdentityTest {

    @Test
    fun persistedHistoryUsesTheSameFranchiseAwareIdentityAsQuestion() {
        val prefs = FakeSharedPreferences()
        val history = QuestionHistoryStore(prefs)
        val frieren = Question(anime = "Frieren", text = "Who is the priest?")
        val cosmeticRepeat = Question(anime = "frieren", text = "WHO IS THE PRIEST!!!")
        val trigun = Question(anime = "Trigun", text = "Who is the priest?")

        history.record(frieren)

        assertTrue(history.isSeen(cosmeticRepeat))
        assertFalse(history.isSeen(trigun))
        assertEquals(listOf(frieren.text), history.recentForPrompt())
        assertTrue(prefs.getString("texts", null).orEmpty().contains(frieren.identity))

        val restored = QuestionHistoryStore(prefs)
        assertTrue(restored.isSeen(cosmeticRepeat))
        assertFalse(restored.isSeen(trigun))
    }

    @Test
    fun legacyTextArraysLoadAndRemainConservative() {
        val prefs = FakeSharedPreferences()
        prefs.edit().putString(
            "texts",
            JSONArray().put("What is the first arc?").toString(),
        ).commit()
        val history = QuestionHistoryStore(prefs)

        assertTrue(
            history.isSeen(
                Question(anime = "Attack on Titan", text = "WHAT IS THE FIRST ARC!!!"),
            ),
        )
        assertTrue(
            history.isSeen(
                Question(anime = "Demon Slayer", text = "What is the first arc?"),
            ),
        )
    }

    @Test
    fun malformedPersistedIdentityFallsBackToSafeLegacyMatching() {
        val prefs = FakeSharedPreferences()
        prefs.edit().putString(
            "texts",
            """[{"identity":"not-a-question-id","text":"Who is the priest?"}]""",
        ).commit()
        val history = QuestionHistoryStore(prefs)

        assertTrue(history.isSeen(Question(anime = "Frieren", text = "Who is the priest?")))
        assertTrue(history.isSeen(Question(anime = "Trigun", text = "Who is the priest?")))
    }
}
