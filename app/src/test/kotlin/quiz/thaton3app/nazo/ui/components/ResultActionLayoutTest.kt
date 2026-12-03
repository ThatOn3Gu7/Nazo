package quiz.thaton3app.nazo.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultActionLayoutTest {
    private fun source(vararg candidates: String): String = candidates.asSequence()
        .map(::File)
        .first(File::isFile)
        .readText()

    @Test
    fun supportActionsUseCompactBalancedRows() {
        assertEquals(emptyList<Int>(), resultSupportActionRowSizes(0))
        assertEquals(listOf(1), resultSupportActionRowSizes(1))
        assertEquals(listOf(2), resultSupportActionRowSizes(2))
        assertEquals(listOf(3), resultSupportActionRowSizes(3))
        assertEquals(listOf(2, 2), resultSupportActionRowSizes(4))
        // Future additions should avoid a lone final tile as well.
        assertEquals(listOf(3, 2), resultSupportActionRowSizes(5))
    }

    @Test
    fun sharedLayoutKeepsUtilitiesAboveOneFullWidthPrimaryAction() {
        val layout = source(
            "src/main/kotlin/quiz/thaton3app/nazo/ui/components/ResultActions.kt",
            "app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/ResultActions.kt",
        )

        assertTrue(layout.indexOf("ResultSupportActions(") < layout.indexOf("primaryAction()"))
        assertTrue(layout.contains("compact = true"))
        assertTrue(layout.contains("showPrivacyNote = false"))
    }

    @Test
    fun everyGameResultUsesTheSameActionHierarchy() {
        val resultSources = listOf(
            source(
                "src/main/kotlin/quiz/thaton3app/nazo/ui/screens/QuizCompleteScreen.kt",
                "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/QuizCompleteScreen.kt",
            ),
            source(
                "src/main/kotlin/quiz/thaton3app/nazo/modes/guessing_game/GuessingResultsScreen.kt",
                "app/src/main/kotlin/quiz/thaton3app/nazo/modes/guessing_game/GuessingResultsScreen.kt",
            ),
            source(
                "src/main/kotlin/quiz/thaton3app/nazo/ui/screens/VersusScreens.kt",
                "app/src/main/kotlin/quiz/thaton3app/nazo/ui/screens/VersusScreens.kt",
            ),
        )

        resultSources.forEach { resultSource ->
            assertTrue(resultSource.contains("ResultActionLayout("))
            assertFalse(resultSource.contains("ResultUtilityActions("))
            assertFalse(resultSource.contains("ShareResultButton("))
        }
    }
}
