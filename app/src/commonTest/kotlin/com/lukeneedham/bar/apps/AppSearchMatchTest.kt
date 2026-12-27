package com.lukeneedham.bar.apps

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppSearchMatchTest {

    private val maps = AppItem("maps", "Maps", null, "nav, directions")

    @Test
    fun blankQueryMatchesEveryApp() {
        assertTrue(AppSearchMatch.matches(maps, ""))
        assertTrue(AppSearchMatch.matches(maps, "  "))
    }

    @Test
    fun matchesByNameIgnoringCase() {
        assertTrue(AppSearchMatch.matches(maps, "MAP"))
    }

    @Test
    fun matchesByNickname() {
        assertTrue(AppSearchMatch.matches(maps, "direc"))
    }

    @Test
    fun doesNotMatchOtherText() {
        assertFalse(AppSearchMatch.matches(maps, "mail"))
    }

    @Test
    fun filterKeepsOnlyShownOrOnlyHiddenApps() {
        val hidden = AppItem("music", "Music", null, "", isHidden = true)
        assertTrue(AppSearchMatch.matches(maps, "", AppVisibilityFilter.Shown))
        assertFalse(AppSearchMatch.matches(hidden, "", AppVisibilityFilter.Shown))
        assertTrue(AppSearchMatch.matches(hidden, "", AppVisibilityFilter.Hidden))
        assertFalse(AppSearchMatch.matches(maps, "", AppVisibilityFilter.Hidden))
        assertTrue(AppSearchMatch.matches(hidden, "mus", AppVisibilityFilter.Hidden))
        assertFalse(AppSearchMatch.matches(hidden, "maps", AppVisibilityFilter.Hidden))
    }
}
