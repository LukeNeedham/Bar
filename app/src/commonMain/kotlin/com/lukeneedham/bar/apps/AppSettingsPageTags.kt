package com.lukeneedham.bar.apps

import com.lukeneedham.common.uitag.TagGroup

/** The test tags of one app's settings page. */
object AppSettingsPageTags : TagGroup() {
    val addNicknameButton by tag("Add nickname button")
    val nicknameField by tag("Nickname field")
    val saveButton by tag("Save button")
    val nickname by tag { name -> "$name nickname" }
}
