package com.lukeneedham.bar.uitest.flows

import com.lukeneedham.bar.MainActivity
import com.lukeneedham.bar.apps.AppsPageTags
import com.lukeneedham.bar.ui.SettingsPageTags
import com.lukeneedham.common.uitest.UiTestRule
import org.junit.Rule
import org.junit.Test

/** Moving between Settings and the page of every app. */
class AppsNavigationFlowTest {
    @get:Rule
    val ui = UiTestRule(MainActivity::class)

    @Test
    fun opensTheAppsAndComesBack() = ui.scenario {
        demo("Open the apps and come back") {
            tap(SettingsPageTags.appsButton)
            see(AppsPageTags.title)
            tap(AppsPageTags.backButton)
            see(SettingsPageTags.appsButton)
        }
    }
}
