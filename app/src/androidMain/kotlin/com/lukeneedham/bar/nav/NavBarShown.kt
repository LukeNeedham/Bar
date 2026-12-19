package com.lukeneedham.bar.nav

/**
 * The apps for the bar, made ready: the apps of Android, the same apps as [NavBarApp]s (icons drawn), and a way back from one to the other.
 * Made by [NavBarView.prepare] on any thread, so a long list of matches costs the main thread nothing but showing it.
 */
class NavBarShown(val apps: List<RecentApps.App>, val shown: List<NavBarApp>) {
    private val byPackage = apps.associateBy { it.packageName }

    operator fun get(packageName: String): RecentApps.App? = byPackage[packageName]
}
