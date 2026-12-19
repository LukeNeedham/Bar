package com.lukeneedham.bar.nav

/** Fake data for the previews of the two menus and their parts. Not used by the app itself. */
internal object MenuMockData {

    val circleCallbacks = CircleMenuCallbacks()

    val appCallbacks = AppMenuCallbacks()

    val appMenu = AppMenuState(title = "Maps")

    /** A name too long for the card. */
    val longAppMenu = AppMenuState(title = "A very long name of an app that does not fit in the card")
}
