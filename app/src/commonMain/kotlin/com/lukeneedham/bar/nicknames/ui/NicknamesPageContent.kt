package com.lukeneedham.bar.nicknames.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.nicknames_back
import com.lukeneedham.bar.generated.resources.nicknames_help
import com.lukeneedham.bar.generated.resources.nicknames_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI: every app with a field for its nicknames, which the search finds the app by as well as by its name. */
@Composable
internal fun NicknamesPageContent(
    state: NicknamesUiState,
    focusPackage: String? = null,
    onBack: () -> Unit,
    onNicknamesChange: (packageName: String, text: String) -> Unit,
) {
    val theme = AppTheme.current
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // Once the apps are loaded: scrolls to the app that was asked for, puts the cursor in its field and brings up the keyboard.
    val focusIndex = state.apps.indexOfFirst { it.packageName == focusPackage }
    LaunchedEffect(focusPackage, focusIndex >= 0) {
        if (focusIndex < 0) return@LaunchedEffect
        listState.scrollToItem(focusIndex)
        withFrameNanos { }
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.nicknames_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(Res.string.nicknames_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.apps, key = { it.packageName }) { app ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (app.icon != null) {
                        Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(40.dp))
                    } else {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(theme.colors.card.background))
                    }
                    AppTextField(
                        label = app.label,
                        value = app.nicknames,
                        onValueChange = { onNicknamesChange(app.packageName, it) },
                        modifier = Modifier.weight(1f),
                        focusRequester = if (app.packageName == focusPackage) focusRequester else null,
                    )
                }
            }
        }
        AppButton(text = stringResource(Res.string.nicknames_back), onClick = onBack)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        NicknamesPageContent(
            state = NicknamesUiState(
                apps = listOf(
                    NicknameItem("maps", "Maps", null, "nav, directions"),
                    NicknameItem("mail", "Mail", null, ""),
                    NicknameItem("music", "Music", null, "tunes"),
                ),
            ),
            onBack = {},
            onNicknamesChange = { _, _ -> },
        )
    }
}
