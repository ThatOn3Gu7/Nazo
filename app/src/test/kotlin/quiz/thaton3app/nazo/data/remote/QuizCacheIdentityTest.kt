package quiz.thaton3app.nazo.data.remote

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import quiz.thaton3app.nazo.data.Question
import quiz.thaton3app.nazo.data.settings.FakeSharedPreferences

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

    @Test
    fun onlineCacheIsInstantOnlyWhileRecentAndMostlyUnseen() {
        val now = 2_000_000_000_000L
        val key = QuizCache.key("provider", "model", "Naruto", "Medium", 5)
        val questions = questions(5)
        QuizCache.put(key, questions, createdAtEpochMillis = now - 1_000L)

        val fresh = QuizCache.lookup(
            key = key,
            requestedCount = 5,
            offline = false,
            nowEpochMillis = now,
        )
        assertTrue(fresh is QuizCacheLookup.Hit)
        assertEquals(QuizCacheUse.Fresh, (fresh as QuizCacheLookup.Hit).use)

        val replay = QuizCache.lookup(
            key = key,
            requestedCount = 5,
            offline = false,
            nowEpochMillis = now,
            isSeen = { true },
        )
        assertEquals(
            QuizCacheMissReason.RecentlyPlayed,
            (replay as QuizCacheLookup.Miss).reason,
        )
    }

    @Test
    fun expiredOnlineDeckRemainsAnOfflineFallbackForThirtyDays() {
        val now = 2_000_000_000_000L
        val key = QuizCache.key("provider", "model", "Naruto", "Hard", 5)
        QuizCache.put(
            key,
            questions(5),
            createdAtEpochMillis = now - QuizCacheFreshnessPolicy.OnlineFreshMillis - 1L,
        )

        val online = QuizCache.lookup(key, 5, offline = false, nowEpochMillis = now)
        assertEquals(
            QuizCacheMissReason.Expired,
            (online as QuizCacheLookup.Miss).reason,
        )

        val offline = QuizCache.lookup(key, 5, offline = true, nowEpochMillis = now)
        assertTrue(offline is QuizCacheLookup.Hit)
        assertEquals(QuizCacheUse.OfflineFallback, (offline as QuizCacheLookup.Hit).use)
    }

    @Test
    fun offlineFallbackStillRejectsIncompleteAndVeryOldDecks() {
        val now = 2_000_000_000_000L
        val incompleteKey = QuizCache.key("provider", "model", "Naruto", "Easy", 5)
        QuizCache.put(incompleteKey, questions(4), createdAtEpochMillis = now)
        val incomplete = QuizCache.lookup(
            incompleteKey,
            requestedCount = 5,
            offline = true,
            nowEpochMillis = now,
        )
        assertEquals(
            QuizCacheMissReason.Incomplete,
            (incomplete as QuizCacheLookup.Miss).reason,
        )

        val oldKey = QuizCache.key("provider", "model", "Bleach", "Easy", 5)
        QuizCache.put(
            oldKey,
            questions(5),
            createdAtEpochMillis = now - QuizCacheFreshnessPolicy.OfflineFallbackMillis - 1L,
        )
        val old = QuizCache.lookup(oldKey, 5, offline = true, nowEpochMillis = now)
        assertEquals(QuizCacheMissReason.Expired, (old as QuizCacheLookup.Miss).reason)
    }

    @Test
    fun snapshotSurvivesAnInMemoryProcessRestart() {
        val now = 2_000_000_000_000L
        val preferences = FakeSharedPreferences()
        val key = QuizCache.key("provider", "model", "Naruto", "Medium", 5)
        QuizCache.initialize(preferences, now)
        QuizCache.put(key, questions(5), createdAtEpochMillis = now)

        QuizCache.unloadForTests()
        QuizCache.initialize(preferences, now + 1_000L)

        val restored = QuizCache.lookup(
            key = key,
            requestedCount = 5,
            offline = true,
            nowEpochMillis = now + 1_000L,
        )
        assertTrue(restored is QuizCacheLookup.Hit)
        assertEquals(questions(5).map(Question::identity), (restored as QuizCacheLookup.Hit)
            .questions.map(Question::identity))
    }

    @Test
    fun keyNormalizesTopicButKeepsModelAndModeChangesDistinct() {
        val first = QuizCache.key("OpenRouter", "model-a", "  My   Hero Academia ", "Hard", 10)
        val cosmeticTopic = QuizCache.key("openrouter", "model-a", "my hero academia", "hard", 10)
        val otherModel = QuizCache.key("openrouter", "model-b", "my hero academia", "hard", 10)
        val climb = QuizCache.key(
            "openrouter",
            "model-a",
            "my hero academia",
            "hard",
            10,
            categoryClimb = true,
        )

        assertEquals(first, cosmeticTopic)
        assertNotEquals(first, otherModel)
        assertNotEquals(first, climb)
    }

    @Test
    fun oneQuestionDeckMustBeUnseenForOnlineReuse() {
        val decision = QuizCacheFreshnessPolicy.decide(
            createdAtEpochMillis = 1_000L,
            nowEpochMillis = 2_000L,
            availableCount = 1,
            requestedCount = 1,
            unseenCount = 0,
            offline = false,
        )

        assertFalse(decision is QuizCacheLookup.Hit)
        assertEquals(
            QuizCacheMissReason.RecentlyPlayed,
            (decision as QuizCacheLookup.Miss).reason,
        )
    }

    private fun questions(count: Int): List<Question> = (1..count).map { index ->
        Question(
            id = index,
            anime = "Anime $index",
            text = "Which character is number $index?",
            options = listOf("Answer $index", "Choice B $index", "Choice C $index", "Choice D $index"),
            correctAnswer = "Answer $index",
            explanation = "Answer $index is correct for deterministic cache fixture $index.",
        )
    }
}
