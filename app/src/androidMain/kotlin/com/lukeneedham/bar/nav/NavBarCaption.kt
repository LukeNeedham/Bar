package com.lukeneedham.bar.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * What Bike Mode would say aloud, written in the middle of the bar: Command never speaks. Up to two lines, centred, and a tap
 * takes it away. Stateless: the host decides when it is there.
 */
@Composable
internal fun NavBarCaption(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = AppTheme.current.colors.navBar.content,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontFamily = AppTheme.current.typefaces.body,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Preview(widthDp = 240, heightDp = 48)
@Composable
private fun PreviewShort() {
    AppTheme { NavBarCaption("Note saved.", onClick = {}, modifier = Modifier.fillMaxSize().background(AppTheme.current.colors.navBar.background)) }
}

@Preview(widthDp = 240, heightDp = 48)
@Composable
private fun PreviewTwoLines() {
    AppTheme {
        NavBarCaption(
            "I could not send it through Signal. The message is kept.",
            onClick = {},
            modifier = Modifier.fillMaxSize().background(AppTheme.current.colors.navBar.background),
        )
    }
}

@Preview(widthDp = 240, heightDp = 48)
@Composable
private fun PreviewTooLong() {
    AppTheme {
        NavBarCaption(
            "I could not send it through Signal. The message is kept. Hold the button and say send it to try again.",
            onClick = {},
            modifier = Modifier.fillMaxSize().background(AppTheme.current.colors.navBar.background),
        )
    }
}

@Preview(widthDp = 240, heightDp = 48)
@Composable
private fun PreviewOneWord() {
    AppTheme { NavBarCaption("Sent.", onClick = {}, modifier = Modifier.fillMaxSize().background(AppTheme.current.colors.navBar.background)) }
}
