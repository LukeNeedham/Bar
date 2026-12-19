package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandSheetItem
import com.lukeneedham.bar.voice.bike.PhrasePart
import com.lukeneedham.bar.voice.bike.PhrasePartKind
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.commands_back
import com.lukeneedham.bar.generated.resources.commands_intro
import com.lukeneedham.bar.generated.resources.commands_llm_fallback
import com.lukeneedham.bar.generated.resources.commands_polite
import com.lukeneedham.bar.generated.resources.commands_title
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.CommandCard
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun CommandsPageContent(state: CommandsUiState, onBack: () -> Unit) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.commands_title),
            style = TextStyle(
                color = theme.colors.textPrimary,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(Res.string.commands_intro),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        if (state.politeWords.isNotEmpty()) {
            BasicText(
                text = stringResource(Res.string.commands_polite, state.politeWords.joinToString(separator = " / ")),
                style = TextStyle(color = theme.colors.textPrimary, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
            )
        }
        state.items.forEach { item -> CommandCard(item = item) }
        BasicText(
            text = stringResource(Res.string.commands_llm_fallback),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(text = stringResource(Res.string.commands_back), onClick = onBack)
    }
}

/** For Android Studio while building the page. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        CommandsPageContent(
            state = CommandsUiState(
                politeWords = listOf("please"),
                items = listOf(
                    CommandSheetItem(
                        action = CommandAction.pause,
                        phrases = listOf(
                            listOf(
                                PhrasePart("pause / stop", PhrasePartKind.Required),
                                PhrasePart("the", PhrasePartKind.Optional),
                                PhrasePart("music / song / playback", PhrasePartKind.Optional),
                            ),
                        ),
                        steps = 1,
                        variants = emptyList(),
                    ),
                    CommandSheetItem(
                        action = CommandAction.playSong,
                        phrases = listOf(listOf(PhrasePart("play", PhrasePartKind.Required), PhrasePart("<query>", PhrasePartKind.Slot))),
                        steps = 1,
                        variants = emptyList(),
                    ),
                ),
            ),
            onBack = {},
        )
    }
}
