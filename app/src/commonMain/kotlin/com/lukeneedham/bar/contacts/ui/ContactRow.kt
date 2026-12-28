package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import org.jetbrains.compose.resources.stringResource

/**
 * One contact: the photo on the left; to its right the name with the bin that removes them at the end of that line, the number below, and a line with
 * the button that switches the app and the icon buttons that open the chat and start a call in that app.
 */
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
    var pickerOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ContactPhoto(name = contact.name, photo = contact.photo)
        Box(modifier = Modifier.weight(1f)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText(
                    text = contact.name,
                    modifier = Modifier.padding(end = 40.dp),
                    style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
                )
                BasicText(
                    text = contact.number,
                    style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    AppPicker(
                        current = contact.app,
                        takenApps = contact.takenApps,
                        expanded = pickerOpen,
                        onExpandedChange = { pickerOpen = it },
                        onSelect = onAppChange,
                    )
                    ContactIconButton(Res.drawable.ic_chat, stringResource(Res.string.contacts_chat), onChat)
                    ContactIconButton(Res.drawable.ic_call, stringResource(Res.string.contacts_call), onCall)
                }
            }
            // Laid over the top right corner, level with the first line of the name, so it never adds height to the name.
            ContactIconButton(
                Res.drawable.ic_delete,
                stringResource(Res.string.contacts_remove),
                onRemove,
                modifier = Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-13).dp),
            )
        }
    }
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

@Preview
@Composable
private fun PreviewAppTakenByAnotherContact() {
    AppTheme {
        ContactRow(
            ContactItem("+447700900123", "Abdul Karim", ChatApp.Signal, null, takenApps = setOf(ChatApp.WhatsApp)),
            onAppChange = {}, onChat = {}, onCall = {}, onRemove = {},
        )
    }
}
