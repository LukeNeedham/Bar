package com.lukeneedham.bar.nav

/** Everything the search panel shows: the [query] typed so far (empty shows the hint), and the best match, whose icon the app key shows. */
data class SearchPanelState(
    val query: String = "",
    /** The app the key beside the query opens: the best match, or null while there is nothing to open. */
    val firstMatch: NavBarApp? = null,
)
