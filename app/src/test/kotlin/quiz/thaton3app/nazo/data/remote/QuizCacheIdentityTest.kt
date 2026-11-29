package quiz.thaton3app.nazo.data.remote

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import quiz.thaton3app.nazo.data.Question

class QuizCacheIdentityTest {

    @Before
    fun setUp() = QuizCache.clearForTests()

    @After
    fun tearDown() = QuizCache.clearForTests()

    @Test
    fun cacheDeduplicatesWithTheSharedQuestionIdentity() {
        val key = QuizCache.key("provider", "model", "anime", "Medium", 3)
        val original = Question(anime = "Frieren", text = "Who is the priest?")
        val cosmeticDuplicate = Question(anime = " frieren ", text = "WHO IS THE PRIEST!!!")
        val otherFranchise = Question(anime = "Trigun", text = "Who is the priest?")

        QuizCache.put(key, listOf(original, cosmeticDuplicate, otherFranchise))

        assertEquals(
            listOf(original.identity, otherFranchise.identity),
            QuizCache.get(key).orEmpty().map(Question::identity),
        )
    }
}
