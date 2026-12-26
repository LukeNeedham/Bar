package com.lukeneedham.bar.voice.tts

import com.lukeneedham.bar.voice.BikeModeTestRig
import com.lukeneedham.bar.voice.settle
import com.lukeneedham.bar.voice.whisper.NetworkStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

class CloudSpeakerTest {
    private val voice = VoiceSelection(VoiceProvider.OpenAi, "", "key", "", "")
    private val first = "The first sentence is long enough to be a piece."
    private val second = "And the second one is as well, so it is another."

    private class FakeSynth : SpeechSynthesizer {
        val asked = mutableListOf<String>()
        var failOn: String? = null
        var gate: CompletableDeferred<Unit>? = null
        override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult {
            asked += text
            gate?.await()
            return if (text == failOn) SynthesisResult.Failed("boom") else SynthesisResult.Audio(text.encodeToByteArray(), SpeechAudioFormat.Mp3)
        }
    }

    private class FakePlayer : AudioClipPlayer {
        val played = mutableListOf<String>()
        var succeeds = true
        var playing: CompletableDeferred<Unit>? = null
        var stops = 0
        override suspend fun play(audio: SynthesisResult.Audio): Boolean {
            played += audio.bytes.decodeToString()
            playing?.await()
            return succeeds
        }

        override fun stop() {
            stops++
        }
    }

    private class Online(var online: Boolean = true) : NetworkStatus {
        override fun isOnline() = online
    }

    private class Chosen(var selection: VoiceSelection?) : ActiveVoice {
        override suspend fun current() = selection
    }

    private val synth = FakeSynth()
    private val player = FakePlayer()
    private val phone = BikeModeTestRig.FakeSpeaker()
    private val network = Online()
    private val chosen = Chosen(voice)
    private val speaker = CloudSpeaker(synth, chosen, network, player, phone)

    @Test
    fun cloudVoicePlaysEverySentenceInOrder() = runTest {
        speaker.speakText("$first $second")
        assertEquals(listOf(first, second), player.played)
        assertTrue(phone.texts.isEmpty())
    }

    @Test
    fun phoneVoiceWhenNoCloudVoiceIsChosen() = runTest {
        chosen.selection = null
        speaker.speakText("Hello there")
        assertEquals(listOf("Hello there"), phone.texts)
        assertTrue(synth.asked.isEmpty())
    }

    @Test
    fun phoneVoiceWithNoKeyOrNoNetwork() = runTest {
        chosen.selection = voice.copy(apiKey = "")
        speaker.speakText("One")
        chosen.selection = voice
        network.online = false
        speaker.speakText("Two")
        assertEquals(listOf("One", "Two"), phone.texts)
        assertTrue(synth.asked.isEmpty())
    }

    @Test
    fun aFailedRequestIsSpokenByThePhoneFromThatSentenceOn() = runTest {
        synth.failOn = second
        speaker.speakText("$first $second")
        assertEquals(listOf(first), player.played)
        assertEquals(listOf(second), phone.texts)
    }

    @Test
    fun aFailedFirstRequestIsSpokenByThePhoneWhole() = runTest {
        synth.failOn = first
        speaker.speakText("$first $second")
        assertTrue(player.played.isEmpty())
        assertEquals(listOf("$first $second"), phone.texts)
    }

    @Test
    fun aClipThatCannotBePlayedFallsBackToo() = runTest {
        player.succeeds = false
        speaker.speakText("$first $second")
        assertEquals(listOf("$first $second"), phone.texts)
    }

    @Test
    fun theNextSentenceIsFetchedWhileTheFirstPlays() = runTest {
        player.playing = CompletableDeferred()
        val job = launch { speaker.speakText("$first $second") }
        settle()
        assertEquals(listOf(first, second), synth.asked)
        assertEquals(listOf(first), player.played)
        player.playing?.complete(Unit)
        settle()
        job.join()
        assertEquals(listOf(first, second), player.played)
    }

    @Test
    fun stopCutsOffThePlaybackAndTheCallerGoesOn() = runTest {
        player.playing = CompletableDeferred()
        var finished = false
        val job = launch {
            speaker.speakText("$first $second")
            finished = true
        }
        settle()
        speaker.stop()
        settle()
        job.join()
        assertTrue(finished)
        assertEquals(listOf(first), player.played)
        assertEquals(1, player.stops)
        assertEquals(1, phone.stopCount)
    }
}
