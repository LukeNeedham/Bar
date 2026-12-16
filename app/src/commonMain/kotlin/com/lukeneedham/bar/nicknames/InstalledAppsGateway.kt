package com.lukeneedham.bar.nicknames

/** The apps installed on the device. */
interface InstalledAppsGateway {
    /** Every app that has a launcher icon, by name. Runs off the main thread. */
    suspend fun load(): List<InstalledApp>
}
