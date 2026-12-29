package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.speak_after_preview
import com.lukeneedham.bar.generated.resources.speak_alarm_cancelled
import com.lukeneedham.bar.generated.resources.speak_alarm_set
import com.lukeneedham.bar.generated.resources.speak_clock_failed
import com.lukeneedham.bar.generated.resources.speak_next_alarm
import com.lukeneedham.bar.generated.resources.speak_no_alarms
import com.lukeneedham.bar.generated.resources.speak_showing_alarms
import com.lukeneedham.bar.generated.resources.speak_timer_cancelled
import com.lukeneedham.bar.generated.resources.speak_timer_set
import com.lukeneedham.bar.generated.resources.speak_cancelled
import com.lukeneedham.bar.generated.resources.speak_confirm_help
import com.lukeneedham.bar.generated.resources.speak_current_date
import com.lukeneedham.bar.generated.resources.speak_current_time
import com.lukeneedham.bar.generated.resources.speak_current_weekday
import com.lukeneedham.bar.generated.resources.speak_llm_failed
import com.lukeneedham.bar.generated.resources.speak_llm_not_configured
import com.lukeneedham.bar.generated.resources.speak_message_recorded
import com.lukeneedham.bar.generated.resources.speak_message_too_short
import com.lukeneedham.bar.generated.resources.speak_app_not_found
import com.lukeneedham.bar.generated.resources.speak_call_failed
import com.lukeneedham.bar.generated.resources.speak_calling_contact
import com.lukeneedham.bar.generated.resources.speak_chat_failed
import com.lukeneedham.bar.generated.resources.speak_no_chat
import com.lukeneedham.bar.generated.resources.speak_opening_chat
import com.lukeneedham.bar.generated.resources.speak_navigating
import com.lukeneedham.bar.generated.resources.speak_opening_app
import com.lukeneedham.bar.generated.resources.speak_navigation_failed
import com.lukeneedham.bar.generated.resources.speak_note_failed
import com.lukeneedham.bar.generated.resources.speak_note_saved
import com.lukeneedham.bar.generated.resources.speak_not_understood
import com.lukeneedham.bar.generated.resources.speak_play_failed
import com.lukeneedham.bar.generated.resources.speak_new_conversation
import com.lukeneedham.bar.generated.resources.speak_record_failed
import com.lukeneedham.bar.generated.resources.speak_recording_for
import com.lukeneedham.bar.generated.resources.speak_send_failed
import com.lukeneedham.bar.generated.resources.speak_sending
import com.lukeneedham.bar.generated.resources.speak_sent
import com.lukeneedham.bar.generated.resources.speak_song_choice
import com.lukeneedham.bar.generated.resources.speak_song_choice_help
import com.lukeneedham.bar.generated.resources.speak_spotify_not_connected
import com.lukeneedham.bar.generated.resources.speak_wishlist_apps_failed
import com.lukeneedham.bar.generated.resources.speak_wishlist_app_unknown
import com.lukeneedham.bar.generated.resources.speak_wishlist_app_unclear
import com.lukeneedham.bar.generated.resources.speak_wishlist_dictate
import com.lukeneedham.bar.generated.resources.speak_wishlist_added
import com.lukeneedham.bar.generated.resources.speak_wishlist_queued
import com.lukeneedham.bar.generated.resources.speak_wishlist_failed
import com.lukeneedham.bar.generated.resources.speak_wishlist_failed_no_reason
import com.lukeneedham.bar.generated.resources.speak_wishlist_starting
import com.lukeneedham.bar.generated.resources.speak_wishlist_start_failed
import com.lukeneedham.bar.generated.resources.speak_wishlist_left
import com.lukeneedham.bar.generated.resources.speak_wishlist_answer_help
import org.jetbrains.compose.resources.StringResource

/** Everything Bike Mode says by itself. The text is in the string resources. */
enum class Phrase(val resource: StringResource) {
    NotUnderstood(Res.string.speak_not_understood),
    NewConversation(Res.string.speak_new_conversation),
    RecordFailed(Res.string.speak_record_failed),
    RecordingFor(Res.string.speak_recording_for),
    MessageTooShort(Res.string.speak_message_too_short),
    MessageRecorded(Res.string.speak_message_recorded),
    AfterPreview(Res.string.speak_after_preview),
    ConfirmHelp(Res.string.speak_confirm_help),
    Sending(Res.string.speak_sending),
    Sent(Res.string.speak_sent),
    SendFailed(Res.string.speak_send_failed),
    Cancelled(Res.string.speak_cancelled),
    Navigating(Res.string.speak_navigating),
    NavigationFailed(Res.string.speak_navigation_failed),
    OpeningApp(Res.string.speak_opening_app),
    AppNotFound(Res.string.speak_app_not_found),
    OpeningChat(Res.string.speak_opening_chat),
    CallingContact(Res.string.speak_calling_contact),
    CallFailed(Res.string.speak_call_failed),
    NoChat(Res.string.speak_no_chat),
    ChatFailed(Res.string.speak_chat_failed),
    SpotifyNotConnected(Res.string.speak_spotify_not_connected),
    PlayFailed(Res.string.speak_play_failed),
    SongChoice(Res.string.speak_song_choice),
    SongChoiceHelp(Res.string.speak_song_choice_help),
    CurrentTime(Res.string.speak_current_time),
    CurrentDate(Res.string.speak_current_date),
    CurrentWeekday(Res.string.speak_current_weekday),
    LlmNotConfigured(Res.string.speak_llm_not_configured),
    NoteSaved(Res.string.speak_note_saved),
    NoteFailed(Res.string.speak_note_failed),
    TimerSet(Res.string.speak_timer_set),
    AlarmSet(Res.string.speak_alarm_set),
    TimerCancelled(Res.string.speak_timer_cancelled),
    AlarmCancelled(Res.string.speak_alarm_cancelled),
    NextAlarm(Res.string.speak_next_alarm),
    ShowingAlarms(Res.string.speak_showing_alarms),
    NoAlarms(Res.string.speak_no_alarms),
    ClockFailed(Res.string.speak_clock_failed),
    LlmFailed(Res.string.speak_llm_failed),
    WishlistAppsFailed(Res.string.speak_wishlist_apps_failed),
    WishlistAppUnknown(Res.string.speak_wishlist_app_unknown),
    WishlistAppUnclear(Res.string.speak_wishlist_app_unclear),
    WishlistDictate(Res.string.speak_wishlist_dictate),
    WishlistAdded(Res.string.speak_wishlist_added),
    WishlistQueued(Res.string.speak_wishlist_queued),
    WishlistFailed(Res.string.speak_wishlist_failed),
    WishlistFailedNoReason(Res.string.speak_wishlist_failed_no_reason),
    WishlistStarting(Res.string.speak_wishlist_starting),
    WishlistStartFailed(Res.string.speak_wishlist_start_failed),
    WishlistLeft(Res.string.speak_wishlist_left),
    WishlistAnswerHelp(Res.string.speak_wishlist_answer_help),
}
