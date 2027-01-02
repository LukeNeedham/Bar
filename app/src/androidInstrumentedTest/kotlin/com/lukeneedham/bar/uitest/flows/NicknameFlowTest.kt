package com.lukeneedham.bar.uitest.flows

import com.lukeneedham.bar.MainActivity
import com.lukeneedham.bar.apps.AppSettingsPageTags
import com.lukeneedham.bar.apps.AppsPageTags
import com.lukeneedham.bar.ui.SettingsPageTags
import com.lukeneedham.bar.uitest.items.AppSettingsPageItems
import com.lukeneedham.bar.uitest.items.AppsPageItems
import com.lukeneedham.common.uitest.UiTestRule
import org.junit.Rule
import org.junit.Test

/** Giving an app a nickname that Bar knows it by. */
class NicknameFlowTest {
    @get:Rule
    val ui = UiTestRule(MainActivity::class)

    @Test
    fun givesAnAppANickname() = ui.scenario {
        demo("Give an app a nickname") {
            tap(SettingsPageTags.appsButton)
            tap(AppsPageTags.searchButton)
            typeText(AppsPageTags.searchField, "Settings")
            tap(AppsPageItems.settingsRow)
            tap(AppSettingsPageTags.addNicknameButton)
            typeText(AppSettingsPageTags.nicknameField, "Cog")
            tap(AppSettingsPageTags.saveButton)
            see(AppSettingsPageItems.cogNickname)
        }
    }
}
