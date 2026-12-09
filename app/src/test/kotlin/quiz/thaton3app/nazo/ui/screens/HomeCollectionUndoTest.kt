package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeCollectionUndoTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun undoStateIsOwnedByHomeAndExpiresLocally() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("var pendingCollectionUndo by remember {"))
        assertFalse(source.contains("pendingCollectionUndo by rememberSaveable"))
        assertTrue(source.contains("LaunchedEffect(active, pendingCollectionUndo)"))
        assertTrue(source.contains("if (!active)"))
        assertTrue(source.contains("pendingCollectionUndo = null"))
        assertTrue(source.contains("delay(COLLECTION_UNDO_WINDOW_MILLIS)"))
        assertTrue(source.contains("pendingCollectionUndo = PendingCollectionUndo(collection, originalIndex)"))
        assertTrue(source.contains("onRestoreCollection(pending.collection, pending.originalIndex)"))
    }

    @Test
    fun appRestoresTheExactCollectionAtItsFormerIndexAndDeactivatesOutgoingHome() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/NazoApp.kt",
        ).readText()

        assertTrue(source.contains("quizCollectionStore.restore(collection, originalIndex)"))
        assertTrue(source.contains("active = currentScreen == Screen.Home"))
    }

    @Test
    fun homeAnchorsUndoAboveItsNavigationWithoutAddingAnotherDeleteSurface() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("CollectionUndoHost("))
        assertTrue(source.contains("bottomPadding = if (landscape) 16.dp else 96.dp"))
        assertTrue(source.contains("deleteCollection(collection)"))
    }
}
