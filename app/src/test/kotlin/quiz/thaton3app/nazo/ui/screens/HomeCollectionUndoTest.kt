package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCollectionUndoTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun undoStateIsOwnedByHomeAndClearsBeforeOutgoingHomeIsDisposed() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("rememberCollectionUndoState(quizCollections)"))
        assertFalse(source.contains("pendingCollectionUndo by rememberSaveable"))
        assertTrue(source.contains("LaunchedEffect(active)"))
        assertTrue(source.contains("if (!active) collectionUndoState.clear()"))
        assertTrue(source.contains("pending = collectionUndoState.pending.takeIf { active }.orEmpty()"))
    }

    @Test
    fun savedSetupButtonTogglesDeleteAndCanRestoreItsPendingRemoval() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("val toggleCurrentCollection: () -> Unit"))
        assertTrue(source.contains("savedCollection != null"))
        assertTrue(source.contains("deleteCollection(savedCollection)"))
        assertTrue(source.contains("pendingCollection != null -> undoCollection(pendingCollection)"))
        assertTrue(source.contains("enabled = !limitReached && !loading"))
        assertTrue(source.contains("saved -> \"UNSAVE\""))
        assertTrue(source.contains("saved -> \"Remove saved setup from collections\""))
    }

    @Test
    fun appUsesStoreResultsAndRefreshesCollectionsAfterDeleteOrRestore() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/NazoApp.kt",
        ).readText()

        assertTrue(source.contains("val deleted = quizCollectionStore.delete(collection.id)"))
        assertTrue(source.contains("val restored = quizCollectionStore.restore(collection, originalIndex)"))
        assertTrue(source.contains("active = currentScreen == Screen.Home"))
    }

    @Test
    fun homeAnchorsTheUndoStackAboveItsNavigation() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("CollectionUndoHost("))
        assertTrue(source.contains("bottomPadding = if (landscape) 16.dp else 96.dp"))
        assertTrue(source.contains("deleteCollection(collection)"))
    }
}
