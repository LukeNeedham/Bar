package com.lukeneedham.bar.nav

/** Fake states for the previews of the search panel and its parts. Not used by the app itself. */
internal object SearchPanelMockData {

    /** Nothing typed: the hint, and nothing to open. */
    val empty = SearchPanelState()

    /** "ma" typed, and an app to open. */
    val typed = SearchPanelState(query = "ma", firstMatch = NavBarMockData.maps)

    /** A query too long for its box. */
    val long = SearchPanelState(query = "a very long name of an app that does not fit", firstMatch = NavBarMockData.mail)
}
