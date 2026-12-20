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
    fun oneIndicatorUsesMeasuredDockedAndStableFloatingTargets() {
        assertTrue(source.contains("NazoNavigationSelectionIndicator("))
        assertTrue(source.contains("homeBounds = it.boundsInParent()"))
        assertTrue(source.contains("settingsBounds = it.boundsInParent()"))
        assertTrue(source.contains("val indicatorHomeBounds = if (isFloating)"))
        assertTrue(source.contains("val indicatorSettingsBounds = if (isFloating)"))
        assertTrue(source.contains("rememberTextMeasurer()"))
        assertTrue(source.contains("modifier = if (isFloating) Modifier else Modifier.onGloballyPositioned"))
        assertTrue(source.contains("rememberSlidingIndicatorEdges("))
        assertTrue(source.contains("reduceMotionOverride = reduceMotion"))
        assertFalse(source.contains("animatedBg"))
    }

    @Test
    fun floatingBarTargetsTheFullyRevealedLabelFromTheFirstFrame() {
        val bounds = nazoFloatingBarSelectionBounds(
            collapsedItemWidthPx = 54f,
            homeLabelWidthPx = 42f,
            settingsLabelWidthPx = 70f,
            homeExpandedHeightPx = 38f,
            settingsExpandedHeightPx = 38f,
            itemSpacingPx = 2f,
        )

        assertEquals(0f, bounds.home.left, 0f)
        assertEquals(96f, bounds.home.right, 0f)
        assertEquals(56f, bounds.settings.left, 0f)
        assertEquals(180f, bounds.settings.right, 0f)
        assertEquals(38f, bounds.settings.bottom, 0f)
    }

    @Test
    fun floatingRailAlsoTargetsItsFullyRevealedStack() {
        val bounds = nazoFloatingRailSelectionBounds(
            collapsedItemHeightPx = 42f,
            homeLabelHeightPx = 56f,
            settingsLabelHeightPx = 104f,
            homeExpandedWidthPx = 40f,
            settingsExpandedWidthPx = 44f,
            itemSpacingPx = 6f,
        )

        assertEquals(98f, bounds.home.bottom, 0f)
        assertEquals(48f, bounds.settings.top, 0f)
        assertEquals(194f, bounds.settings.bottom, 0f)
        assertEquals(44f, bounds.settings.right, 0f)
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
