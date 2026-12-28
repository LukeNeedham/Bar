package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.bike.ConfirmationAnswer
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.SpokenTime
import com.lukeneedham.bar.voice.bike.VoiceCommand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class IntentParserTest {

    private val parser = IntentParser()

    private fun command(text: String): VoiceCommand? = (parser.parse(text) as? IntentResult.Matched)?.command

    @Test
    fun makeNote() {
        assertEquals(VoiceCommand.MakeNote("buy milk"), command("Make a note buy milk"))
        assertEquals(VoiceCommand.MakeNote("buy milk"), command("make a note to buy milk."))
        assertEquals(VoiceCommand.MakeNote("the lights are broken"), command("take a note that the lights are broken"))
        assertEquals(VoiceCommand.MakeNote("call judith"), command("please make me a note saying call judith"))
    }

    @Test
    fun addWishlistItem() {
        assertEquals(VoiceCommand.AddWishlistItem("lyric tutor"), command("New wishlist item for Lyric Tutor"))
        assertEquals(VoiceCommand.AddWishlistItem("lyric tutor"), command("add a new wishlist item to Lyric Tutor."))
        assertEquals(
            VoiceCommand.AddWishlistItem("lyric tutor i want it to show the back button in pink"),
            command("New wishlist item for Lyric Tutor, I want it to show the back button in pink"),
        )
        assertEquals(VoiceCommand.AddWishlistItem("lt companion"), command("add it to the LT Companion wishlist"))
    }

    @Test
    fun setTimer() {
        for (phrase in listOf("set a timer for 5 minutes", "Set a timer for five minutes.", "start a timer for 5 minutes", "set me a 5 minute timer", "set a five-minute timer", "timer for 5 minutes", "5 minutes timer", "please set a timer of 5 minutes")) {
            assertEquals(VoiceCommand.SetTimer(300), command(phrase), phrase)
        }
        assertEquals(VoiceCommand.SetTimer(5400), command("set a timer for an hour and a half"))
        assertEquals(IntentResult.NoMatch("set a timer for banana"), parser.parse("set a timer for banana"))
    }

    @Test
    fun setAlarm() {
        val sevenThirty = VoiceCommand.SetAlarm(SpokenTime(7, 30, isAmbiguous = true))
        for (phrase in listOf("set an alarm for 7:30", "Set an alarm for seven thirty.", "set an alarm at half past seven", "set me a 7:30 alarm", "wake me up at 7:30", "alarm for 7:30")) {
            assertEquals(sevenThirty, command(phrase), phrase)
        }
        assertEquals(VoiceCommand.SetAlarm(SpokenTime(18, 0, false)), command("set an alarm for 6 pm"))
        assertEquals(IntentResult.NoMatch("set an alarm for banana"), parser.parse("set an alarm for banana"))
    }

    @Test
    fun cancelTimerAndAlarm() {
        for (phrase in listOf("cancel the timer", "stop the timer", "delete my timer", "dismiss timer")) {
            assertEquals(VoiceCommand.CancelTimer, command(phrase), phrase)
        }
        for (phrase in listOf("cancel the alarm", "turn off the alarm", "delete the next alarm", "stop alarm")) {
            assertEquals(VoiceCommand.CancelAlarm, command(phrase), phrase)
        }
    }

    @Test
    fun listAlarms() {
        for (phrase in listOf("list my alarms", "what alarms do I have", "do I have any alarms", "what's my next alarm", "when is my next alarm", "what time is my alarm", "tell me my active alarms")) {
            assertEquals(VoiceCommand.ListAlarms, command(phrase), phrase)
        }
    }

    @Test
    fun showAlarms() {
        for (phrase in listOf("show my alarms", "Show me the alarms", "open my alarms", "go to the alarms page", "take me to the alarms")) {
            assertEquals(VoiceCommand.ShowAlarms, command(phrase), phrase)
        }
    }

    @Test
    fun pauseAndResume() {
        assertEquals(VoiceCommand.PauseMusic, command("Pause the music"))
        assertEquals(VoiceCommand.PauseMusic, command("stop music."))
        assertEquals(VoiceCommand.ResumeMusic, command("Resume music"))
        assertEquals(VoiceCommand.ResumeMusic, command("play"))
    }

    @Test
    fun skipAndPrevious() {
        for (phrase in listOf("Skip song", "skip", "Next song", "skip this song", "play the next song", "next track")) {
            assertEquals(VoiceCommand.NextTrack, command(phrase), phrase)
        }
        for (phrase in listOf("Previous song", "previous track", "go back", "play the last song", "previous")) {
            assertEquals(VoiceCommand.PreviousTrack, command(phrase), phrase)
        }
    }

    @Test
    fun currentTime() {
        for (phrase in listOf("What's the current time?", "what is the time", "what time is it", "what time is it right now", "tell me the time", "whats the time", "time")) {
            assertEquals(VoiceCommand.CurrentTime, command(phrase), phrase)
        }
        assertEquals(IntentResult.NoMatch("what time is the game"), parser.parse("what time is the game"))
    }

    @Test
    fun currentDateAndWeekday() {
        for (phrase in listOf("what is the date", "What's the date today?", "what's today's date", "what date is it", "tell me the current date", "date")) {
            assertEquals(VoiceCommand.CurrentDate, command(phrase), phrase)
        }
        for (phrase in listOf("what day is it", "What day is it today?", "what day of the week is it", "which day is it", "what's the day today", "what is today", "weekday")) {
            assertEquals(VoiceCommand.CurrentWeekday, command(phrase), phrase)
        }
        assertEquals(IntentResult.NoMatch("what day is the next bank holiday"), parser.parse("what day is the next bank holiday"))
    }

    @Test
    fun restart() {
        for (phrase in listOf("restart song", "restart the current song", "restart this track", "start the song over", "play it again", "start over")) {
            assertEquals(VoiceCommand.RestartTrack, command(phrase), phrase)
        }
        assertEquals(VoiceCommand.PreviousTrack, command("previous song"))
    }

    @Test
    fun volume() {
        for (phrase in listOf("Volume up", "turn the volume up", "turn it up", "louder", "a bit louder")) {
            assertEquals(VoiceCommand.VolumeUp(1), command(phrase), phrase)
        }
        for (phrase in listOf("Volume down", "turn the volume down", "turn it down", "quieter", "a little quieter")) {
            assertEquals(VoiceCommand.VolumeDown(1), command(phrase), phrase)
        }
    }

    @Test
    fun bigVolumeSteps() {
        for (phrase in listOf("much louder", "a lot louder", "way louder", "turn it up a lot", "volume way up")) {
            assertEquals(VoiceCommand.VolumeUp(5), command(phrase), phrase)
        }
        for (phrase in listOf("Much quieter", "a lot quieter", "much softer", "turn the volume down a lot")) {
            assertEquals(VoiceCommand.VolumeDown(5), command(phrase), phrase)
        }
    }

    @Test
    fun playASong() {
        assertEquals(VoiceCommand.PlaySong("daft punk"), command("Play Daft Punk on Spotify"))
        assertEquals(VoiceCommand.PlaySong("one more time"), command("play one more time"))
    }

    @Test
    fun navigate() {
        assertEquals(VoiceCommand.Navigate("judith's house"), command("Navigate to Judith's house"))
        assertEquals(VoiceCommand.Navigate("the station"), command("take me to the station"))
    }

    @Test
    fun openAnApp() {
        assertEquals(VoiceCommand.OpenApp("spotify"), command("Open Spotify"))
        assertEquals(VoiceCommand.OpenApp("google maps"), command("please launch the app Google Maps"))
    }

    @Test
    fun aCallToAPerson() {
        assertEquals(VoiceCommand.CallContact("abdul"), command("Call Abdul"))
        assertEquals(VoiceCommand.CallContact("abdul"), command("please phone Abdul"))
        assertEquals(VoiceCommand.CallContact("abdul"), command("ring Abdul"))
    }

    @Test
    fun aMessageToAPerson() {
        assertEquals(VoiceCommand.MessageContact("abdul"), command("Message Abdul"))
        assertEquals(VoiceCommand.MessageContact("abdul"), command("please open the chat with Abdul"))
        assertEquals(VoiceCommand.SendSignalVoice("judith"), command("send a voice message to Judith"))
    }

    @Test
    fun aSignalVoiceMessage() {
        assertEquals(VoiceCommand.SendSignalVoice("judith"), command("Send a voice message to Judith"))
        assertEquals(VoiceCommand.SendSignalVoice("judith"), command("send voice note to judith"))
    }

    @Test
    fun theLanguageModelHasTriggerWords() {
        for (word in listOf("Genie", "genie", "GENIE")) {
            assertEquals(VoiceCommand.AskLlm("what is the capital of france"), command("$word, what is the capital of France?"), word)
        }
    }

    @Test
    fun theOldTriggerWordsAreNoLongerTriggers() {
        for (word in listOf("LLM", "Gemi", "Gemini", "Agent", "Clanker", "Computer", "jemmy")) {
            assertIs<IntentResult.NoMatch>(parser.parse("$word, what is the capital of France?"), word)
        }
    }

    @Test
    fun aTriggerWordWithPoliteWords() {
        assertEquals(VoiceCommand.AskLlm("how far is the moon"), command("Please Genie how far is the moon"))
        assertEquals(VoiceCommand.AskLlm("how far is the moon"), command("genie how far is the moon please"))
    }

    @Test
    fun aNewTopicStartsANewConversation() {
        for (text in listOf("new session", "New topic", "a new conversation", "let's start a new topic", "start a new conversation please", "let's switch to something different", "lets talk about something else", "change the topic", "forget everything")) {
            assertEquals(VoiceCommand.NewConversation, command(text), text)
        }
    }

    @Test
    fun aTriggerWordInTheMiddleOfASentenceIsNoCommand() {
        for (text in listOf("tell genie about the weather", "my genie is broken", "what does genie mean")) {
            assertEquals(IntentResult.NoMatch(text), parser.parse(text), text)
        }
    }

    @Test
    fun onlyHeyMayComeBeforeTheTriggerWord() {
        assertEquals(VoiceCommand.AskLlm("how far is the moon"), command("hey genie how far is the moon"))
        assertEquals(VoiceCommand.AskLlm("how far is the moon"), command("Hey, Genie, how far is the moon?"))
        for (greeting in listOf("Hi", "hi there", "Hello", "good morning", "good evening")) {
            assertIs<IntentResult.NoMatch>(parser.parse("$greeting genie how far is the moon"), greeting)
        }
    }

    @Test
    fun askAndImWonderingAreNoLongerTriggers() {
        for (text in listOf("ask what is the capital of france", "ask the agent a joke", "im wondering how far the moon is", "I'm wondering if it will rain")) {
            assertIs<IntentResult.NoMatch>(parser.parse(text), text)
        }
    }

    @Test
    fun aTriggerWordAloneIsNoCommand() {
        for (text in listOf("Genie", "genie.", "genie please", "please genie", "hey genie", "hi there genie", "good morning", "hello")) {
            assertIs<IntentResult.NoMatch>(parser.parse(text), text)
        }
    }

    @Test
    fun aTransciptThatFitsNoCommandIsAFailure() {
        assertEquals(IntentResult.NoMatch("What is the capital of France?"), parser.parse("What is the capital of France?"))
        assertEquals(IntentResult.NoMatch("banana"), parser.parse("banana"))
    }

    @Test
    fun theAnswerToAVoiceMessage() {
        val confirmation = ConfirmationParser()
        assertEquals(ConfirmationAnswer.Hear, confirmation.parse("hear it"))
        assertEquals(ConfirmationAnswer.Send, confirmation.parse("send it"))
        assertEquals(ConfirmationAnswer.Rerecord, confirmation.parse("record it again"))
        assertEquals(ConfirmationAnswer.Cancel, confirmation.parse("cancel"))
        assertEquals(ConfirmationAnswer.Cancel, confirmation.parse("don't send it"))
        assertEquals(ConfirmationAnswer.Unknown, confirmation.parse("banana"))
    }

    @Test
    fun pleaseCanComeBeforeOrAfterAnyCommand() {
        assertEquals(VoiceCommand.PauseMusic, command("Please pause the music"))
        assertEquals(VoiceCommand.PauseMusic, command("pause the music, please"))
        assertEquals(VoiceCommand.NextTrack, command("please skip please"))
        assertEquals(VoiceCommand.Navigate("home"), command("take me to home please"))
        assertEquals(IntentResult.NoMatch("please"), parser.parse("please"))
    }

    @Test
    fun anArtistAnAlbumOrASongOnlyCanBeAskedFor() {
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("play artist daft punk"))
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("Play the artist Daft Punk"))
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("play songs by daft punk"))
        assertEquals(VoiceCommand.PlaySong("discovery", MusicKind.Album), command("play album Discovery"))
        assertEquals(VoiceCommand.PlaySong("discovery", MusicKind.Album), command("play the album discovery"))
        assertEquals(VoiceCommand.PlaySong("one more time", MusicKind.Song), command("play song one more time"))
        assertEquals(VoiceCommand.PlaySong("one more time", MusicKind.Song), command("play the track one more time"))
    }

    @Test
    fun playAnythingByAnArtistIsPlayArtist() {
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("play anything by daft punk"))
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("Play something by Daft Punk"))
        assertEquals(VoiceCommand.PlaySong("daft punk", MusicKind.Artist), command("play any song by daft punk"))
    }

    @Test
    fun playAnythingOnItsOwnPicksFromTheListening() {
        assertEquals(VoiceCommand.PlayAnything, command("play anything"))
        assertEquals(VoiceCommand.PlayAnything, command("Play something."))
        assertEquals(VoiceCommand.PlayAnything, command("play some music"))
    }
}
