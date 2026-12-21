package com.lukeneedham.bar.nav

/**
 * What a touch on the search panel does. The panel is pure UI and only reports touches: haptic feedback and the query itself are the
 * host's job ([SearchPanelView]).
 */
class SearchPanelCallbacks(
    /** A letter key, or the spacebar (a space), was tapped. */
    val onType: (String) -> Unit = {},
    val onBackspace: () -> Unit = {},
    val onClose: () -> Unit = {},
    /** The app key was tapped: the host opens the first match, if there is one. */
    val onOpen: () -> Unit = {},
)
