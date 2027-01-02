package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.command_add_wishlist_item_description
import com.lukeneedham.bar.generated.resources.command_add_wishlist_item_title
import com.lukeneedham.bar.generated.resources.command_list_alarms_description
import com.lukeneedham.bar.generated.resources.command_list_alarms_title
import com.lukeneedham.bar.generated.resources.command_show_alarms_description
import com.lukeneedham.bar.generated.resources.command_show_alarms_title
import com.lukeneedham.bar.generated.resources.command_ask_llm_description
import com.lukeneedham.bar.generated.resources.command_ask_llm_title
import com.lukeneedham.bar.generated.resources.command_new_conversation_description
import com.lukeneedham.bar.generated.resources.command_new_conversation_title
import com.lukeneedham.bar.generated.resources.command_cancel_alarm_description
import com.lukeneedham.bar.generated.resources.command_cancel_alarm_title
import com.lukeneedham.bar.generated.resources.command_cancel_timer_description
import com.lukeneedham.bar.generated.resources.command_cancel_timer_title
import com.lukeneedham.bar.generated.resources.command_set_alarm_description
import com.lukeneedham.bar.generated.resources.command_set_alarm_title
import com.lukeneedham.bar.generated.resources.command_set_timer_description
import com.lukeneedham.bar.generated.resources.command_set_timer_title
import com.lukeneedham.bar.generated.resources.command_current_date_description
import com.lukeneedham.bar.generated.resources.command_current_date_title
import com.lukeneedham.bar.generated.resources.command_current_time_description
import com.lukeneedham.bar.generated.resources.command_current_time_title
import com.lukeneedham.bar.generated.resources.command_current_weekday_description
import com.lukeneedham.bar.generated.resources.command_current_weekday_title
import com.lukeneedham.bar.generated.resources.command_make_note_description
import com.lukeneedham.bar.generated.resources.command_call_contact_description
import com.lukeneedham.bar.generated.resources.command_call_contact_title
import com.lukeneedham.bar.generated.resources.command_message_contact_description
import com.lukeneedham.bar.generated.resources.command_message_contact_title
import com.lukeneedham.bar.generated.resources.command_make_note_title
import com.lukeneedham.bar.generated.resources.command_navigate_description
import com.lukeneedham.bar.generated.resources.command_navigate_title
import com.lukeneedham.bar.generated.resources.command_next_description
import com.lukeneedham.bar.generated.resources.command_next_title
import com.lukeneedham.bar.generated.resources.command_open_app_description
import com.lukeneedham.bar.generated.resources.command_open_app_title
import com.lukeneedham.bar.generated.resources.command_pause_description
import com.lukeneedham.bar.generated.resources.command_pause_title
import com.lukeneedham.bar.generated.resources.command_play_song_description
import com.lukeneedham.bar.generated.resources.command_play_album_description
import com.lukeneedham.bar.generated.resources.command_play_album_title
import com.lukeneedham.bar.generated.resources.command_play_anything_description
import com.lukeneedham.bar.generated.resources.command_play_anything_title
import com.lukeneedham.bar.generated.resources.command_play_artist_description
import com.lukeneedham.bar.generated.resources.command_play_artist_title
import com.lukeneedham.bar.generated.resources.command_play_only_song_description
import com.lukeneedham.bar.generated.resources.command_play_only_song_title
import com.lukeneedham.bar.generated.resources.command_play_song_title
import com.lukeneedham.bar.generated.resources.command_previous_description
import com.lukeneedham.bar.generated.resources.command_previous_title
import com.lukeneedham.bar.generated.resources.command_restart_description
import com.lukeneedham.bar.generated.resources.command_restart_title
import com.lukeneedham.bar.generated.resources.command_resume_description
import com.lukeneedham.bar.generated.resources.command_resume_title
import com.lukeneedham.bar.generated.resources.command_send_signal_voice_description
import com.lukeneedham.bar.generated.resources.command_send_signal_voice_title
import com.lukeneedham.bar.generated.resources.command_volume_down_description
import com.lukeneedham.bar.generated.resources.command_volume_down_title
import com.lukeneedham.bar.generated.resources.command_volume_up_description
import com.lukeneedham.bar.generated.resources.command_volume_up_title
import org.jetbrains.compose.resources.StringResource

/** The name of the command on the cheat sheet. The phrases come from the command book, the words around them from the string resources. */
internal fun CommandAction.titleResource(): StringResource = when (this) {
    CommandAction.currentTime -> Res.string.command_current_time_title
    CommandAction.currentDate -> Res.string.command_current_date_title
    CommandAction.currentWeekday -> Res.string.command_current_weekday_title
    CommandAction.pause -> Res.string.command_pause_title
    CommandAction.resume -> Res.string.command_resume_title
    CommandAction.next -> Res.string.command_next_title
    CommandAction.previous -> Res.string.command_previous_title
    CommandAction.restart -> Res.string.command_restart_title
    CommandAction.volumeUp -> Res.string.command_volume_up_title
    CommandAction.volumeDown -> Res.string.command_volume_down_title
    CommandAction.playSong -> Res.string.command_play_song_title
    CommandAction.playOnlySong -> Res.string.command_play_only_song_title
    CommandAction.playArtist -> Res.string.command_play_artist_title
    CommandAction.playAnything -> Res.string.command_play_anything_title
    CommandAction.playAlbum -> Res.string.command_play_album_title
    CommandAction.navigate -> Res.string.command_navigate_title
    CommandAction.openApp -> Res.string.command_open_app_title
    CommandAction.sendSignalVoice -> Res.string.command_send_signal_voice_title
    CommandAction.callContact -> Res.string.command_call_contact_title
    CommandAction.messageContact -> Res.string.command_message_contact_title
    CommandAction.makeNote -> Res.string.command_make_note_title
    CommandAction.addWishlistItem -> Res.string.command_add_wishlist_item_title
    CommandAction.setTimer -> Res.string.command_set_timer_title
    CommandAction.setAlarm -> Res.string.command_set_alarm_title
    CommandAction.cancelTimer -> Res.string.command_cancel_timer_title
    CommandAction.cancelAlarm -> Res.string.command_cancel_alarm_title
    CommandAction.listAlarms -> Res.string.command_list_alarms_title
    CommandAction.showAlarms -> Res.string.command_show_alarms_title
    CommandAction.askLlm -> Res.string.command_ask_llm_title
    CommandAction.newConversation -> Res.string.command_new_conversation_title
}

/** What the command does, in one line. */
internal fun CommandAction.descriptionResource(): StringResource = when (this) {
    CommandAction.currentTime -> Res.string.command_current_time_description
    CommandAction.currentDate -> Res.string.command_current_date_description
    CommandAction.currentWeekday -> Res.string.command_current_weekday_description
    CommandAction.pause -> Res.string.command_pause_description
    CommandAction.resume -> Res.string.command_resume_description
    CommandAction.next -> Res.string.command_next_description
    CommandAction.previous -> Res.string.command_previous_description
    CommandAction.restart -> Res.string.command_restart_description
    CommandAction.volumeUp -> Res.string.command_volume_up_description
    CommandAction.volumeDown -> Res.string.command_volume_down_description
    CommandAction.playSong -> Res.string.command_play_song_description
    CommandAction.playOnlySong -> Res.string.command_play_only_song_description
    CommandAction.playArtist -> Res.string.command_play_artist_description
    CommandAction.playAnything -> Res.string.command_play_anything_description
    CommandAction.playAlbum -> Res.string.command_play_album_description
    CommandAction.navigate -> Res.string.command_navigate_description
    CommandAction.openApp -> Res.string.command_open_app_description
    CommandAction.sendSignalVoice -> Res.string.command_send_signal_voice_description
    CommandAction.callContact -> Res.string.command_call_contact_description
    CommandAction.messageContact -> Res.string.command_message_contact_description
    CommandAction.makeNote -> Res.string.command_make_note_description
    CommandAction.addWishlistItem -> Res.string.command_add_wishlist_item_description
    CommandAction.setTimer -> Res.string.command_set_timer_description
    CommandAction.setAlarm -> Res.string.command_set_alarm_description
    CommandAction.cancelTimer -> Res.string.command_cancel_timer_description
    CommandAction.cancelAlarm -> Res.string.command_cancel_alarm_description
    CommandAction.listAlarms -> Res.string.command_list_alarms_description
    CommandAction.showAlarms -> Res.string.command_show_alarms_description
    CommandAction.askLlm -> Res.string.command_ask_llm_description
    CommandAction.newConversation -> Res.string.command_new_conversation_description
}
