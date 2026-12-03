package quiz.thaton3app.nazo.ui.components

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NazoBottomNavTest {
    private val source: String by lazy {
        sequenceOf(
            File("src/main/kotlin/quiz/thaton3app/nazo/ui/components/NazoBottomNav.kt"),
            File("app/src/main/kotlin/quiz/thaton3app/nazo/ui/components/NazoBottomNav.kt"),
        ).first(File::isFile).readText()
    }

    @Test
    fun threeButtonNavigationKeepsTheWholeAppBarOutsideSystemButtons() {
        val layers = nazoNavigationInsetLayers(
            navigationBarPx = 144,
            tappableElementPx = 144,
        )

        assertEquals(144, layers.outsideSurfacePx)
        assertEquals(0, layers.insideSurfacePx)
    }

    @Test
    fun gestureNavigationKeepsOnlyControlPaddingInsideTheSurface() {
        val layers = nazoNavigationInsetLayers(
            navigationBarPx = 72,
            tappableElementPx = 0,
        )

        assertEquals(0, layers.outsideSurfacePx)
        assertEquals(72, layers.insideSurfacePx)
    }

    @Test
    fun visibilityMotionLeavesThroughTheEdgeWhereNavigationIsAttached() {
        assertEquals(NazoNavigationExitEdge.Bottom, nazoNavigationExitEdge(landscape = false))
        assertEquals(NazoNavigationExitEdge.End, nazoNavigationExitEdge(landscape = true))
    }

    @Test
    fun selectionHighlightTravelsAlongTheBarsPhysicalAxis() {
        assertEquals(
            NazoNavigationSelectionAxis.Horizontal,
            nazoNavigationSelectionAxis(landscape = false),
        )
        assertEquals(
            NazoNavigationSelectionAxis.Vertical,
            nazoNavigationSelectionAxis(landscape = true),
        )
    }

    @Test
    fun oneMeasuredIndicatorReplacesPerItemBackgroundFades() {
        assertTrue(source.contains("NazoNavigationSelectionIndicator("))
        assertTrue(source.contains("homeBounds = it.boundsInParent()"))
        assertTrue(source.contains("settingsBounds = it.boundsInParent()"))
        assertTrue(source.contains("rememberSlidingIndicatorEdges("))
        assertTrue(source.contains("reduceMotionOverride = reduceMotion"))
        assertFalse(source.contains("animatedBg"))
    }

    @Test
    fun floatingLandscapeInsetsStayOutsideTheCapsuleForSymmetricEdgeGaps() {
        assertEquals(
            NazoRailInsetPolicy(
                outsideInsets = NazoRailOutsideInsets.NavigationBars,
                keepGestureInsetInsideSurface = false,
            ),
            nazoRailInsetPolicy(floating = true),
        )
        assertEquals(
            NazoRailInsetPolicy(
                outsideInsets = NazoRailOutsideInsets.TappableElements,
                keepGestureInsetInsideSurface = true,
            ),
            nazoRailInsetPolicy(floating = false),
        )
    }

    @Test
    fun mixedAndInvalidOemInsetsRemainBoundedToTheNavigationBar() {
        assertEquals(
            NazoNavigationInsetLayers(outsideSurfacePx = 48, insideSurfacePx = 24),
            nazoNavigationInsetLayers(navigationBarPx = 72, tappableElementPx = 48),
        )
        assertEquals(
            NazoNavigationInsetLayers(outsideSurfacePx = 72, insideSurfacePx = 0),
            nazoNavigationInsetLayers(navigationBarPx = 72, tappableElementPx = 200),
        )
        assertEquals(
            NazoNavigationInsetLayers(outsideSurfacePx = 0, insideSurfacePx = 0),
            nazoNavigationInsetLayers(navigationBarPx = -1, tappableElementPx = -1),
        )
    }
}
