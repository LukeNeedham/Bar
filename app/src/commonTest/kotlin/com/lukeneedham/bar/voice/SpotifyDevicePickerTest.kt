package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.spotify.SpotifyDeviceDto
import com.lukeneedham.bar.voice.spotify.SpotifyDevicePicker
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SpotifyDevicePickerTest {
    private val phone = SpotifyDeviceDto(id = "phone", isActive = false, type = "Smartphone")
    private val laptop = SpotifyDeviceDto(id = "laptop", isActive = true, type = "Computer")
    private val speaker = SpotifyDeviceDto(id = "speaker", isActive = false, type = "Speaker")

    @Test
    fun thePhoneIsPickedEvenWhenAnotherDeviceIsTheActiveOne() {
        assertEquals("phone", SpotifyDevicePicker.pick(listOf(laptop, phone, speaker)))
    }

    @Test
    fun theActivePhoneWinsOverAnotherPhone() {
        val other = SpotifyDeviceDto(id = "other", isActive = true, type = "smartphone")
        assertEquals("other", SpotifyDevicePicker.pick(listOf(phone, other)))
    }

    @Test
    fun withNoPhoneTheActiveDeviceThenTheFirstOneIsPicked() {
        assertEquals("laptop", SpotifyDevicePicker.pick(listOf(speaker, laptop)))
        assertEquals("speaker", SpotifyDevicePicker.pick(listOf(speaker, SpotifyDeviceDto(id = "tv", isActive = false, type = "TV"))))
    }

    @Test
    fun aDeviceWithoutAnIdIsNeverPicked() {
        assertNull(SpotifyDevicePicker.pick(listOf(SpotifyDeviceDto(id = null, isActive = true, type = "Smartphone"), SpotifyDeviceDto(id = "", type = "Computer"))))
        assertNull(SpotifyDevicePicker.pick(emptyList()))
    }
}
