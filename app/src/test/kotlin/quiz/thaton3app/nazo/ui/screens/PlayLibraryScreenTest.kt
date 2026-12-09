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
        assertEquals(10_000L, PLAY_LIBRARY_UNDO_WINDOW_MILLIS)
    }

    @Test
    fun undoStateIsOwnedByTheLibraryScreenAndExpiresLocally() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/PlayLibraryScreen.kt",
        ).readText()

        assertTrue(source.contains("var pendingCollectionUndo by remember {"))
        assertFalse(source.contains("pendingCollectionUndo by rememberSaveable"))
        assertTrue(source.contains("LaunchedEffect(pendingCollectionUndo)"))
        assertTrue(source.contains("delay(PLAY_LIBRARY_UNDO_WINDOW_MILLIS)"))
        assertTrue(source.contains("label = \"playLibraryCollectionUndo\""))
        assertTrue(source.contains("onRestoreCollection(pending.collection, pending.originalIndex)"))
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
