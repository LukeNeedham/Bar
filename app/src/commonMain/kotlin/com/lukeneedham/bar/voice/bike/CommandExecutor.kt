package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.llm.LlmClient
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.llm.VoiceTools
import com.lukeneedham.bar.voice.notes.NoteRepository
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Carries out a [VoiceCommand] other than the Signal voice message. The caller holds audio focus while it runs. */
class CommandExecutor(
    private val music: MusicController,
    private val navigation: NavigationLauncher,
    private val apps: AppLauncher,
    private val foreground: BikeModeForeground,
    private val llm: LlmClient,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val contacts: ContactResolver,
    private val time: CurrentTime,
    private val notes: NoteRepository,
    private val clock: ClockLauncher,
    private val songs: SongChoiceFlow,
) {

    /**
     * The command to carry out for [command]: itself, except for one that fits no phrase of the book ([VoiceCommand.Unmatched]), which
     * the language model turns into a tool call (a command), or into words to say. The caller asks it before it looks at what the command is.
     */
    suspend fun resolve(command: VoiceCommand): VoiceCommand = when (command) {
        is VoiceCommand.Unmatched -> route(command.transcript, notConfigured = Phrase.NotUnderstood)
        // Said with the trigger word: the same, but with no model set up the rider is told so
        is VoiceCommand.AskLlm -> route(command.question, notConfigured = Phrase.LlmNotConfigured)
        else -> command
    }

    private suspend fun route(text: String, notConfigured: Phrase): VoiceCommand {
        return when (val route = llm.route(text)) {
            is LlmRoute.ToolCall -> {
                Logger.d("The language model called ${route.name}", tag = "BikeMode")
                VoiceTools.toCommand(route.name, route.argumentsJson) ?: VoiceCommand.Say(Phrase.NotUnderstood)
            }
            is LlmRoute.Reply -> VoiceCommand.Speak(route.text)
            LlmRoute.NotConfigured -> VoiceCommand.Say(notConfigured)
            LlmRoute.Failed -> VoiceCommand.Say(Phrase.LlmFailed)
        }
    }

    /** The next request to the language model starts a new topic: the rider said so, or Bike Mode ended. */
    fun endConversation() = llm.newConversation()

    suspend fun execute(command: VoiceCommand) {
        when (command) {
            VoiceCommand.PauseMusic -> {
                // Pause while the focus is still ours, so that the player does not start again when we let go of it
                music.pause()
                delay(focusSettleMs)
                focus.abandon()
            }

            VoiceCommand.ResumeMusic -> {
                focus.abandon()
                delay(focusSettleMs)
                music.resume()
            }

            VoiceCommand.NextTrack -> afterFocus { music.skipToNext() }
            VoiceCommand.PreviousTrack -> afterFocus { music.skipToPrevious() }
            VoiceCommand.RestartTrack -> afterFocus { music.restartTrack() }
            is VoiceCommand.VolumeUp -> afterFocus { music.volumeUp(command.steps) }
            is VoiceCommand.VolumeDown -> afterFocus { music.volumeDown(command.steps) }

            is VoiceCommand.PlaySong -> {
                focus.abandon()
                delay(focusSettleMs)
                when (songs.play(command.query)) {
                    PlayResult.Playing, PlayResult.Asked -> Unit
                    PlayResult.NotConnected -> {
                        focus.requestTransient()
                        speaker.say(Phrase.SpotifyNotConnected)
                    }
                    PlayResult.Failed -> {
                        focus.requestTransient()
                        speaker.say(Phrase.PlayFailed)
                    }
                }
            }

            VoiceCommand.CurrentTime -> {
                focus.requestTransient()
                speaker.say(Phrase.CurrentTime, time.now().time.spoken())
            }

            VoiceCommand.CurrentDate -> {
                focus.requestTransient()
                speaker.say(Phrase.CurrentDate, time.now().date.spoken())
            }

            VoiceCommand.CurrentWeekday -> {
                focus.requestTransient()
                speaker.say(Phrase.CurrentWeekday, time.now().date.dayOfWeek.spoken())
            }

            is VoiceCommand.MakeNote -> makeNote(command.text)

            is VoiceCommand.SetTimer -> {
                focus.requestTransient()
                if (clock.setTimer(command.seconds)) {
                    speaker.say(Phrase.TimerSet, command.seconds.spokenDuration())
                } else {
                    speaker.say(Phrase.ClockFailed)
                }
            }

            is VoiceCommand.SetAlarm -> {
                focus.requestTransient()
                val at = command.time.resolve(time.now().time)
                if (clock.setAlarm(at.hour, at.minute)) {
                    speaker.say(Phrase.AlarmSet, at.spokenWithPeriod())
                } else {
                    speaker.say(Phrase.ClockFailed)
                }
            }

            VoiceCommand.CancelTimer -> {
                focus.requestTransient()
                speaker.say(if (clock.cancelTimer()) Phrase.TimerCancelled else Phrase.ClockFailed)
            }

            VoiceCommand.ListAlarms -> {
                focus.requestTransient()
                val next = clock.nextAlarm()
                if (next == null) {
                    speaker.say(Phrase.NoAlarms)
                } else {
                    speaker.say(Phrase.NextAlarm, next.spokenFrom(time.now()))
                }
            }

            VoiceCommand.ShowAlarms -> {
                focus.abandon()
                if (clock.showAlarms()) {
                    speaker.say(Phrase.ShowingAlarms)
                } else {
                    focus.requestTransient()
                    speaker.say(Phrase.ClockFailed)
                }
            }

            VoiceCommand.CancelAlarm -> {
                focus.requestTransient()
                speaker.say(if (clock.cancelAlarm()) Phrase.AlarmCancelled else Phrase.ClockFailed)
            }

            is VoiceCommand.Navigate -> navigate(command.destination)
            is VoiceCommand.OpenApp -> openApp(command.appName)
            is VoiceCommand.AskLlm -> execute(resolve(command))
            VoiceCommand.NewConversation -> {
                endConversation()
                focus.requestTransient()
                speaker.say(Phrase.NewConversation)
            }
            is VoiceCommand.Unmatched -> execute(resolve(command))
            is VoiceCommand.Speak -> speaker.speakText(command.text)
            is VoiceCommand.Say -> speaker.say(command.phrase)
            is VoiceCommand.SendSignalVoice -> Unit // The controller records the message itself
            is VoiceCommand.AddWishlistItem -> Unit // The controller or the session starts the wishlist flow itself, which listens on
        }
    }

    /** Lets the music come back first (it resumes when the focus is given back), then acts on it. */
    private suspend fun afterFocus(action: suspend () -> Unit) {
        focus.abandon()
        delay(focusSettleMs)
        action()
    }

    private suspend fun navigate(spoken: String) {
        val destination = contacts.destination(spoken)
        speaker.say(Phrase.Navigating, spoken)
        focus.abandon()
        if (navigation.navigate(destination)) {
            // Maps keeps guiding by voice from the background: the black screen comes back in front of it
            delay(mapsStartMs)
            foreground.bringToFront()
        } else {
            focus.requestTransient()
            speaker.say(Phrase.NavigationFailed)
        }
    }

    private suspend fun openApp(spoken: String) {
        focus.abandon()
        val name = apps.open(spoken)
        if (name != null) {
            speaker.say(Phrase.OpeningApp, name)
        } else {
            focus.requestTransient()
            speaker.say(Phrase.AppNotFound, spoken)
        }
    }

    private suspend fun makeNote(text: String) {
        try {
            notes.add(text)
            speaker.say(Phrase.NoteSaved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Could not save the note", e, tag = "BikeMode")
            speaker.say(Phrase.NoteFailed)
        }
    }

    private companion object {
        const val focusSettleMs = 300L
        const val mapsStartMs = 4000L
    }
}
