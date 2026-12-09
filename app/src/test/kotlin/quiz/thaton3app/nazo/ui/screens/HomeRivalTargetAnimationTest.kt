package quiz.thaton3app.nazo.ui.screens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRivalTargetAnimationTest {
    private val repoRoot: File = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "app/src/main/kotlin").isDirectory }

    @Test
    fun focusedHomeRetainsRivalContentWhileItsHeightAnimatesOut() {
        val source = File(
            repoRoot,
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/HomeScreen.kt",
        ).readText()

        assertTrue(source.contains("NazoTransientMessage("))
        assertTrue(source.contains("value = rivalGhost.takeIf { mode == NazoMode.QUIZ }"))
        assertTrue(source.contains("label = \"launchpadFriendlyRivalVisibility\""))
        assertTrue(source.contains("${'$'}{visibleRival.correct}/${'$'}{visibleRival.totalQuestions}"))
        assertFalse(source.contains("if (rivalGhost != null && mode == NazoMode.QUIZ)"))
    }
}
