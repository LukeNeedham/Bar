package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** The round photo of a contact, or their first letter on a plain circle when there is none. */
@Composable
internal fun ContactPhoto(name: String, photo: ImageBitmap?, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    if (photo != null) {
        Image(
            bitmap = photo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(48.dp).clip(CircleShape),
        )
    } else {
        Box(modifier = modifier.size(48.dp).clip(CircleShape).background(theme.colors.card.background), contentAlignment = Alignment.Center) {
            BasicText(
                text = name.trim().take(1).uppercase(),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { ContactPhoto(name = "Abdul Karim", photo = null) }
}

@Preview
@Composable
private fun PreviewNoName() {
    AppTheme { ContactPhoto(name = "", photo = null) }
}
