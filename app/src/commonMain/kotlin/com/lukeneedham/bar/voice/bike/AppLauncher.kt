package com.lukeneedham.bar.voice.bike

interface AppLauncher {
    /** Opens the installed app whose name best matches [name] (as spoken: lower case). Returns its real name, or null when there is none. */
    fun open(name: String): String?
}
