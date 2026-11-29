package quiz.thaton3app.nazo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionIdentityTest {

    @Test
    fun cosmeticUnicodeCasePunctuationAndWhitespaceShareOneId() {
        val ordinary = Question(
            anime = "Naruto Shippuden",
            text = "What's Naruto's dream?",
        )
        val cosmeticVariant = Question(
            anime = "  ＮＡＲＵＴＯ   ＳＨＩＰＰＵＤＥＮ ",
            text = " WHAT’S   NARUTO’S DREAM!!! ",
        )

        assertEquals(ordinary.identity, cosmeticVariant.identity)
        assertTrue(QuestionIdentity.isSupportedKey(ordinary.identity))
    }

    @Test
    fun franchiseRemainsPartOfGenericQuestionIdentity() {
        val frieren = Question(anime = "Frieren", text = "Who is the priest?")
        val trigun = Question(anime = "Trigun", text = "Who is the priest?")

        assertNotEquals(frieren.identity, trigun.identity)
    }

    @Test
    fun presentationAndScoringFieldsDoNotChangeContentIdentity() {
        val base = Question(
            id = 1,
            anime = "Naruto",
            theme = "Characters",
            difficulty = "Easy",
            text = "Who leads Team Seven?",
            options = listOf("Kakashi", "Iruka", "Asuma", "Guy"),
            correctAnswer = "Kakashi",
            explanation = "Kakashi is Team Seven's first leader.",
        )
        val presentationVariant = Question(
            id = 99,
            anime = "naruto",
            theme = "Story",
            difficulty = "Hard",
            text = "who leads team seven",
            options = base.options.reversed(),
            correctAnswer = base.correctAnswer,
            explanation = "Different display copy.",
        )

        assertEquals(base.identity, presentationVariant.identity)
        assertEquals(base.identity, base.withShuffledOptions().identity)
    }

    @Test
    fun transformedCopiesRetainTheirSourceIdentity() {
        val source = Question(anime = "Naruto", text = "Who invented the Rasengan?")
        val transformed = source.copy(
            text = "“Minato” is the answer. Which question does it match?",
        ).withStableIdentity(source.identity)

        assertEquals(source.identity, transformed.identity)
        assertNotEquals(
            QuestionIdentity.create(transformed.anime, transformed.text),
            transformed.identity,
        )
    }
}
