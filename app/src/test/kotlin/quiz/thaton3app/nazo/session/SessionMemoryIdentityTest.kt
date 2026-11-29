package quiz.thaton3app.nazo.session

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import quiz.thaton3app.nazo.data.Question

class SessionMemoryIdentityTest {

    @Before
    fun setUp() = SessionMemory.resetForTests()

    @After
    fun tearDown() = SessionMemory.resetForTests()

    @Test
    fun antiRepeatUsesTheSharedFranchiseAwareIdentity() {
        val played = Question(anime = "Frieren", text = "Who is the priest?")
        val cosmeticRepeat = Question(anime = " frieren ", text = "WHO IS THE PRIEST!!!")
        val otherFranchise = Question(anime = "Trigun", text = "Who is the priest?")

        SessionMemory.recordQuestion(played)

        assertTrue(SessionMemory.isQuestionSeen(cosmeticRepeat))
        assertFalse(SessionMemory.isQuestionSeen(otherFranchise))
        assertEquals(listOf("Who is the priest?"), SessionMemory.questionAvoidList())
    }

    @Test
    fun textOnlyCompatibilityCallsRemainConservative() {
        SessionMemory.recordQuestion("What is the first arc?")

        assertTrue(SessionMemory.isQuestionSeen("WHAT IS THE FIRST ARC!!!"))
        assertTrue(
            SessionMemory.isQuestionSeen(
                Question(anime = "Naruto", text = "What is the first arc?"),
            ),
        )
    }
}
