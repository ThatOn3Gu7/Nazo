package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import quiz.thaton3app.nazo.data.settings.QuizCollection

class CollectionUndoStateTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    private fun collection(id: String) = QuizCollection(
        id = id,
        topic = "Topic $id",
        mode = "QUIZ",
        difficulty = "Medium",
        amount = 5,
    )

    @Test
    fun consecutiveDeletesKeepIndependentDeadlines() {
        var now = 1_000L
        var collections = listOf(collection("A"), collection("B"), collection("C"))
        val state = CollectionUndoState(collections) { now }

        assertTrue(state.delete(collections[1], collections) { removed ->
            collections = collections.filterNot { it.id == removed.id }
            true
        })
        now += 3_000L
        assertTrue(state.delete(collections[1], collections) { removed ->
            collections = collections.filterNot { it.id == removed.id }
            true
        })

        assertEquals(listOf("B", "C"), state.pending.map { it.collection.id })
        assertEquals(listOf(11_000L, 14_000L), state.pending.map { it.expiresAtElapsedMillis })
        assertEquals(7_000L, state.remainingMillis(state.pending.first()))
        assertEquals(10_000L, state.remainingMillis(state.pending.last()))
    }

    @Test
    fun severalCollectionsRestoreInTheirExactOrderWhenOldestIsUndoneFirst() {
        var now = 0L
        val original = listOf("A", "B", "C", "D").map(::collection)
        var collections = original
        val state = CollectionUndoState(collections) { now }

        listOf("B", "C").forEach { id ->
            val removed = collections.first { it.id == id }
            assertTrue(state.delete(removed, collections) {
                collections = collections.filterNot { item -> item.id == it.id }
                true
            })
            now += 1_000L
        }

        state.pending.toList().forEach { pending ->
            assertTrue(state.restore(pending, collections) { restored, index ->
                collections = collections.toMutableList().apply { add(index, restored) }
                true
            })
        }

        assertEquals(original, collections)
        assertTrue(state.pending.isEmpty())
    }

    @Test
    fun severalCollectionsRestoreInTheirExactOrderWhenNewestIsUndoneFirst() {
        var now = 0L
        val original = listOf("A", "B", "C", "D").map(::collection)
        var collections = original
        val state = CollectionUndoState(collections) { now }

        listOf("B", "C").forEach { id ->
            val removed = collections.first { it.id == id }
            assertTrue(state.delete(removed, collections) {
                collections = collections.filterNot { item -> item.id == it.id }
                true
            })
            now += 1_000L
        }

        state.pending.reversed().forEach { pending ->
            assertTrue(state.restore(pending, collections) { restored, index ->
                collections = collections.toMutableList().apply { add(index, restored) }
                true
            })
        }

        assertEquals(original, collections)
        assertTrue(state.pending.isEmpty())
    }

    @Test
    fun expiringOneRemovalLeavesTheOtherUndoAvailable() {
        var now = 0L
        var collections = listOf(collection("A"), collection("B"), collection("C"))
        val state = CollectionUndoState(collections) { now }

        repeat(2) {
            val removed = collections.last()
            assertTrue(state.delete(removed, collections) {
                collections = collections.dropLast(1)
                true
            })
            now += 2_000L
        }
        val first = state.pending.first()
        val second = state.pending.last()

        state.expire(first)

        assertFalse(first in state.pending)
        assertEquals(listOf(second), state.pending)
        assertTrue(state.restore(second, collections) { restored, index ->
            collections = collections.toMutableList().apply { add(index, restored) }
            true
        })
        assertEquals(listOf("A", "B"), collections.map { it.id })
    }

    @Test
    fun failedPersistenceDoesNotDiscardTheUndoCard() {
        var collections = listOf(collection("A"), collection("B"))
        val state = CollectionUndoState(collections) { 0L }
        assertTrue(state.delete(collections.last(), collections) { removed ->
            collections = collections.filterNot { it.id == removed.id }
            true
        })
        val pending = state.pending.single()

        assertFalse(state.restore(pending, collections) { _, _ -> false })

        assertEquals(listOf(pending), state.pending)
    }

    @Test
    fun progressDrainsFromFullToEmptyAcrossTheWindow() {
        assertEquals(1f, collectionUndoProgress(10_000L, 0L), 0f)
        assertEquals(0.7f, collectionUndoProgress(10_000L, 3_000L), 0.0001f)
        assertEquals(0f, collectionUndoProgress(10_000L, 10_000L), 0f)
        assertEquals(0f, collectionUndoProgress(10_000L, 12_000L), 0f)
    }

    @Test
    fun undoCardsStackAndEachButtonDrawsItsOwnRightToLeftTimer() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/CollectionUndo.kt",
        ).readText()

        assertTrue(source.contains("pending.forEach { item ->"))
        assertTrue(source.contains("launch {"))
        assertTrue(source.contains("retained.forEachIndexed"))
        assertTrue(source.contains("Arrangement.spacedBy((-8).dp)"))
        assertTrue(source.contains("Size(size.width * fraction, size.height)"))
        assertTrue(source.contains("Size(size.width * fraction, trackHeight)"))
        assertTrue(source.contains("easing = LinearEasing"))
        assertFalse(source.contains(".shadow("))
    }

    @Test
    fun newActiveCollectionsAreMergedWithoutDroppingPendingPositions() {
        assertEquals(
            listOf("NEW", "A", "B", "C"),
            reconcileCollectionUndoOrder(
                retainedOrder = listOf("A", "B", "C"),
                activeOrder = listOf("NEW", "A", "C"),
                pendingIds = listOf("B"),
            ),
        )
    }
}
