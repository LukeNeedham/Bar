package com.lukeneedham.bar.apps

import com.lukeneedham.common.uitag.TagGroup

/** The test tags of the page of every app. */
object AppsPageTags : TagGroup() {
    val title by tag("Apps title")
    val searchButton by tag("Search button")
    val searchField by tag("Search field")
    val backButton by tag("Back button")
    val appRow by tag { name -> "$name row" }
}
