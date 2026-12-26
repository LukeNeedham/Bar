package com.lukeneedham.bar.voice.spotify

/** Chooses the device that a song is played on. */
object SpotifyDevicePicker {
    /**
     * The id of the phone when the account lists one (the one that is playing now first), so that the song comes out of the earphones that the rider
     * has on; else the device that is active, else the first. Null when no device has an id.
     */
    fun pick(devices: List<SpotifyDeviceDto>): String? {
        val usable = devices.filter { !it.id.isNullOrEmpty() }
        val phones = usable.filter { it.type.equals("Smartphone", ignoreCase = true) }
        val device = phones.firstOrNull { it.isActive == true }
            ?: phones.firstOrNull()
            ?: usable.firstOrNull { it.isActive == true }
            ?: usable.firstOrNull()
        return device?.id
    }
}
