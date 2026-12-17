package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.ConfirmationAnswer
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.SpokenTime
import com.lukeneedham.bar.voice.bike.VoiceCommand
import kotlin.test.Test
import kotlin.test.assertEquals

class IntentParserTest {

    private val parser = IntentParser()

    @Test
    fun makeNote() {
        assertEquals(VoiceCommand.MakeNote("buy milk"), parser.parse("Make a note buy milk"))
        assertEquals(VoiceCommand.MakeNote("buy milk"), parser.parse("make a note to buy milk."))
        assertEquals(VoiceCommand.MakeNote("the lights are broken"), parser.parse("take a note that the lights are broken"))
        assertEquals(VoiceCommand.MakeNote("call judith"), parser.parse("please make me a note saying call judith"))
    }

    @Test
    fun setTimer() {
        for (phrase in listOf("set a timer for 5 minutes", "Set a timer for five minutes.", "start a timer for 5 minutes", "set me a 5 minute timer", "set a five-minute timer", "timer for 5 minutes", "5 minutes timer", "please set a timer of 5 minutes")) {
            assertEquals(VoiceCommand.SetTimer(300), parser.parse(phrase), phrase)
        }
        assertEquals(VoiceCommand.SetTimer(5400), parser.parse("set a timer for an hour and a half"))
        assertEquals(VoiceCommand.LlmFallback("set a timer for banana"), parser.parse("set a timer for banana"))
    }

    @Test
    fun setAlarm() {
        val sevenThirty = VoiceCommand.SetAlarm(SpokenTime(7, 30, isAmbiguous = true))
        for (phrase in listOf("set an alarm for 7:30", "Set an alarm for seven thirty.", "set an alarm at half past seven", "set me a 7:30 alarm", "wake me up at 7:30", "alarm for 7:30")) {
            assertEquals(sevenThirty, parser.parse(phrase), phrase)
        }
        assertEquals(VoiceCommand.SetAlarm(SpokenTime(18, 0, false)), parser.parse("set an alarm for 6 pm"))
        assertEquals(VoiceCommand.LlmFallback("set an alarm for banana"), parser.parse("set an alarm for banana"))
    }

    @Test
    fun cancelTimerAndAlarm() {
        for (phrase in listOf("cancel the timer", "stop the timer", "delete my timer", "dismiss timer")) {
            assertEquals(VoiceCommand.CancelTimer, parser.parse(phrase), phrase)
        }
        for (phrase in listOf("cancel the alarm", "turn off the alarm", "delete the next alarm", "stop alarm")) {
            assertEquals(VoiceCommand.CancelAlarm, parser.parse(phrase), phrase)
        }
    }

    @Test
    fun listAlarms() {
        for (phrase in listOf("list my alarms", "what alarms do I have", "do I have any alarms", "what's my next alarm", "when is my next alarm", "what time is my alarm", "tell me my active alarms")) {
            assertEquals(VoiceCommand.ListAlarms, parser.parse(phrase), phrase)
        }
    }

    @Test
    fun showAlarms() {
        for (phrase in listOf("show my alarms", "Show me the alarms", "open my alarms", "go to the alarms page", "take me to the alarms")) {
            assertEquals(VoiceCommand.ShowAlarms, parser.parse(phrase), phrase)
        }
    }

    @Test
    fun pauseAndResume() {
        assertEquals(VoiceCommand.PauseMusic, parser.parse("Pause the music"))
        assertEquals(VoiceCommand.PauseMusic, parser.parse("stop music."))
        assertEquals(VoiceCommand.ResumeMusic, parser.parse("Resume music"))
        assertEquals(VoiceCommand.ResumeMusic, parser.parse("play"))
    }

    @Test
    fun skipAndPrevious() {
        for (phrase in listOf("Skip song", "skip", "Next song", "skip this song", "play the next song", "next track")) {
            assertEquals(VoiceCommand.NextTrack, parser.parse(phrase), phrase)
        }
        for (phrase in listOf("Previous song", "previous track", "go back", "play the last song", "previous")) {
            assertEquals(VoiceCommand.PreviousTrack, parser.parse(phrase), phrase)
        }
    }

    @Test
    fun currentTime() {
        for (phrase in listOf("What's the current time?", "what is the time", "what time is it", "what time is it right now", "tell me the time", "whats the time", "time")) {
            assertEquals(VoiceCommand.CurrentTime, parser.parse(phrase), phrase)
        }
        assertEquals(VoiceCommand.LlmFallback("what time is the game"), parser.parse("what time is the game"))
    }

    @Test
    fun currentDateAndWeekday() {
        for (phrase in listOf("what is the date", "What's the date today?", "what's today's date", "what date is it", "tell me the current date", "date")) {
            assertEquals(VoiceCommand.CurrentDate, parser.parse(phrase), phrase)
        }
        for (phrase in listOf("what day is it", "What day is it today?", "what day of the week is it", "which day is it", "what's the day today", "what is today", "weekday")) {
            assertEquals(VoiceCommand.CurrentWeekday, parser.parse(phrase), phrase)
        }
        assertEquals(VoiceCommand.LlmFallback("what day is the next bank holiday"), parser.parse("what day is the next bank holiday"))
    }

    @Test
    fun restart() {
        for (phrase in listOf("restart song", "restart the current song", "restart this track", "start the song over", "play it again", "start over")) {
            assertEquals(VoiceCommand.RestartTrack, parser.parse(phrase), phrase)
        }
        assertEquals(VoiceCommand.PreviousTrack, parser.parse("previous song"))
    }

    @Test
    fun volume() {
        for (phrase in listOf("Volume up", "turn the volume up", "turn it up", "louder", "a bit louder")) {
            assertEquals(VoiceCommand.VolumeUp(1), parser.parse(phrase), phrase)
        }
        for (phrase in listOf("Volume down", "turn the volume down", "turn it down", "quieter", "a little quieter")) {
            assertEquals(VoiceCommand.VolumeDown(1), parser.parse(phrase), phrase)
        }
    }

    @Test
    fun bigVolumeSteps() {
        for (phrase in listOf("much louder", "a lot louder", "way louder", "turn it up a lot", "volume way up")) {
            assertEquals(VoiceCommand.VolumeUp(5), parser.parse(phrase), phrase)
        }
        for (phrase in listOf("Much quieter", "a lot quieter", "much softer", "turn the volume down a lot")) {
            assertEquals(VoiceCommand.VolumeDown(5), parser.parse(phrase), phrase)
        }
    }

    @Test
    fun playASong() {
        assertEquals(VoiceCommand.PlaySong("daft punk"), parser.parse("Play Daft Punk on Spotify"))
        assertEquals(VoiceCommand.PlaySong("one more time"), parser.parse("play one more time"))
    }

    @Test
    fun navigate() {
        assertEquals(VoiceCommand.Navigate("judith's house"), parser.parse("Navigate to Judith's house"))
        assertEquals(VoiceCommand.Navigate("the station"), parser.parse("take me to the station"))
    }

    @Test
    fun openAnApp() {
        assertEquals(VoiceCommand.OpenApp("spotify"), parser.parse("Open Spotify"))
        assertEquals(VoiceCommand.OpenApp("google maps"), parser.parse("please launch the app Google Maps"))
    }

    @Test
    fun aSignalVoiceMessage() {
        assertEquals(VoiceCommand.SendSignalVoice("judith"), parser.parse("Send a voice message to Judith"))
        assertEquals(VoiceCommand.SendSignalVoice("judith"), parser.parse("send voice note to judith"))
    }

    @Test
    fun everythingElseGoesToTheLanguageModel() {
        assertEquals(VoiceCommand.LlmFallback("What is the capital of France?"), parser.parse("What is the capital of France?"))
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
        assertEquals(VoiceCommand.PauseMusic, parser.parse("Please pause the music"))
        assertEquals(VoiceCommand.PauseMusic, parser.parse("pause the music, please"))
        assertEquals(VoiceCommand.NextTrack, parser.parse("please skip please"))
        assertEquals(VoiceCommand.Navigate("home"), parser.parse("take me to home please"))
        assertEquals(VoiceCommand.LlmFallback("please"), parser.parse("please"))
    }
}
