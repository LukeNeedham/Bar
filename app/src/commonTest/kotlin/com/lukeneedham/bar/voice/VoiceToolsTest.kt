package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.SpokenTime
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.llm.VoiceTools
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class VoiceToolsTest {

    @Test
    fun everyToolThatIsOfferedMapsToACommandWhenItsArgumentsAreGiven() {
        val arguments = """{"steps":2,"query":"daft punk","destination":"home","app":"maps","contact":"judith","text":"milk","seconds":60,"hour":7,"minute":30}"""
        for (tool in VoiceTools.definitions) {
            val name = tool.function?.name.orEmpty()
            assertNotNull(VoiceTools.toCommand(name, arguments), name)
        }
    }

    @Test
    fun theArgumentsAreReadFromTheJson() {
        assertEquals(VoiceCommand.PlaySong("daft punk"), VoiceTools.toCommand("play_song", """{"query":" daft punk "}"""))
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), VoiceTools.toCommand("play_song", """{"query":"daft punk","kind":"artist"}"""))
        assertEquals(VoiceCommand.PlaySong("discovery", MusicKind.Album), VoiceTools.toCommand("play_song", """{"query":"discovery","kind":"Album"}"""))
        assertEquals(VoiceCommand.PlaySong("daft punk"), VoiceTools.toCommand("play_song", """{"query":"daft punk","kind":"any"}"""))
        assertEquals(VoiceCommand.Navigate("home"), VoiceTools.toCommand("navigate", """{"destination":"home"}"""))
        assertEquals(VoiceCommand.SetTimer(600), VoiceTools.toCommand("set_timer", """{"seconds":600}"""))
        assertEquals(VoiceCommand.SetTimer(600), VoiceTools.toCommand("set_timer", """{"seconds":"600"}"""))
        assertEquals(VoiceCommand.SetAlarm(SpokenTime(7, 30, isAmbiguous = false)), VoiceTools.toCommand("set_alarm", """{"hour":7,"minute":30}"""))
        assertEquals(VoiceCommand.PauseMusic, VoiceTools.toCommand("pause_music", "{}"))
        assertEquals(VoiceCommand.CallContact("abdul"), VoiceTools.toCommand("call_contact", """{"contact":"abdul"}"""))
        assertEquals(VoiceCommand.MessageContact("abdul"), VoiceTools.toCommand("message_contact", """{"contact":"abdul"}"""))
        assertEquals(VoiceCommand.AddWishlistItem("Lyric Tutor", null), VoiceTools.toCommand("add_wishlist_item", """{"app":"Lyric Tutor"}"""))
        assertEquals(VoiceCommand.AddWishlistItem("Lyric Tutor", "pink"), VoiceTools.toCommand("add_wishlist_item", """{"app":"Lyric Tutor","text":"pink"}"""))
        assertNull(VoiceTools.toCommand("add_wishlist_item", """{"text":"pink"}"""))
    }

    @Test
    fun theVolumeStepsDefaultToOneAndStayInRange() {
        assertEquals(VoiceCommand.VolumeUp(1), VoiceTools.toCommand("volume_up", "{}"))
        assertEquals(VoiceCommand.VolumeDown(10), VoiceTools.toCommand("volume_down", """{"steps":99}"""))
    }

    @Test
    fun aMissingOrBadArgumentIsNoCommand() {
        assertNull(VoiceTools.toCommand("play_song", "{}"))
        assertNull(VoiceTools.toCommand("play_song", """{"query":"  "}"""))
        assertNull(VoiceTools.toCommand("set_timer", """{"seconds":0}"""))
        assertNull(VoiceTools.toCommand("set_alarm", """{"hour":25,"minute":0}"""))
        assertNull(VoiceTools.toCommand("set_alarm", """{"minute":10}"""))
        assertNull(VoiceTools.toCommand("navigate", "not json"))
        assertNull(VoiceTools.toCommand("navigate", "[]"))
    }

    @Test
    fun aToolThatIsNotKnownIsNoCommand() {
        assertNull(VoiceTools.toCommand("launch_rocket", "{}"))
    }
}
