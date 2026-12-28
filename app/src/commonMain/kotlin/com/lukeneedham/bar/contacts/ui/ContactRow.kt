package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.contacts_call
import com.lukeneedham.bar.generated.resources.contacts_chat
import com.lukeneedham.bar.generated.resources.contacts_remove
import com.lukeneedham.bar.generated.resources.ic_call
import com.lukeneedham.bar.generated.resources.ic_chat
import com.lukeneedham.bar.generated.resources.ic_delete
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource

/** One contact: their photo, name and number, a button that switches the app, icon buttons that open the chat and start a call in that app, and a bin that removes them. */
@Composable
internal fun ContactRow(
    contact: ContactItem,
    onAppChange: (ChatApp) -> Unit,
    onChat: () -> Unit,
    onCall: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ContactPhoto(name = contact.name, photo = contact.photo)
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = contact.name,
                    style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
                )
                BasicText(
                    text = contact.number,
                    style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AppButton(text = contact.app.label(), onClick = { onAppChange(contact.app.other()) })
            Spacer(modifier = Modifier.weight(1f))
            ContactIconButton(Res.drawable.ic_chat, stringResource(Res.string.contacts_chat), onChat)
            ContactIconButton(Res.drawable.ic_call, stringResource(Res.string.contacts_call), onCall)
            ContactIconButton(Res.drawable.ic_delete, stringResource(Res.string.contacts_remove), onRemove)
        }
    }
}

private fun ChatApp.label(): String = when (this) {
    ChatApp.Signal -> "Signal"
    ChatApp.WhatsApp -> "WhatsApp"
}

private fun ChatApp.other(): ChatApp = when (this) {
    ChatApp.Signal -> ChatApp.WhatsApp
    ChatApp.WhatsApp -> ChatApp.Signal
}

@Preview
@Composable
private fun Preview() {
    AppTheme { ContactRow(ContactItem("+447700900123", "Abdul Karim", ChatApp.Signal, null), onAppChange = {}, onChat = {}, onCall = {}, onRemove = {}) }
}

@Preview
@Composable
private fun PreviewWhatsApp() {
    AppTheme { ContactRow(ContactItem("+15551234567", "Sam", ChatApp.WhatsApp, null), onAppChange = {}, onChat = {}, onCall = {}, onRemove = {}) }
}

@Preview
@Composable
private fun PreviewLongName() {
    AppTheme {
        ContactRow(ContactItem("+447700900123", "Abdulrahman Mohammed Al-Karim Bin Rashid", ChatApp.Signal, null), onAppChange = {}, onChat = {}, onCall = {}, onRemove = {})
    }
}
