package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayLibraryScreenTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun libraryOpensCuratedForNewPlayersAndSavedSetupsForReturningPlayers() {
        assertEquals(PlayLibrarySection.Curated, playLibraryInitialSection(collectionCount = 0))
        assertEquals(PlayLibrarySection.Collections, playLibraryInitialSection(collectionCount = 1))
        assertEquals(PlayLibrarySection.Collections, playLibraryInitialSection(collectionCount = 8))
    }

    @Test
    fun collectionUndoWindowStaysAvailableForTenSeconds() {
        assertEquals(10_000L, COLLECTION_UNDO_WINDOW_MILLIS)
    }

    @Test
    fun undoStateIsOwnedByTheLibraryAndSupportsSeveralPendingRemovals() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/PlayLibraryScreen.kt",
        ).readText()

        assertTrue(source.contains("rememberCollectionUndoState(collections)"))
        assertFalse(source.contains("rememberSaveableCollectionUndoState"))
        assertTrue(source.contains("collectionUndoState.delete(collection, collections"))
        assertTrue(source.contains("collectionUndoState.restore(pending, collections"))
        assertTrue(source.contains("if (!active) collectionUndoState.clear()"))
        assertTrue(source.contains("pending = collectionUndoState.pending.takeIf { active }.orEmpty()"))
    }

    @Test
    fun landscapeMovesLibraryNavigationFromTopTabsToTheLeftRail() {
        assertEquals(
            PlayLibraryNavigationPlacement.TopTabs,
            playLibraryNavigationPlacement(landscape = false),
        )
        assertEquals(
            PlayLibraryNavigationPlacement.LeftRail,
            playLibraryNavigationPlacement(landscape = true),
        )
    }
}
