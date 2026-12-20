package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandSheetItem
import com.lukeneedham.bar.voice.bike.PhrasePart
import com.lukeneedham.bar.voice.bike.PhrasePartKind
import com.lukeneedham.bar.voice.bike.StepVariant
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.commands_variant
import com.lukeneedham.bar.voice.ui.descriptionResource
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.titleResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One command of the cheat sheet: its name, what it does and every phrase that triggers it. */
@Composable
internal fun CommandCard(item: CommandSheetItem, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            text = stringResource(item.action.titleResource()),
            style = TextStyle(
                color = theme.colors.card.text,
                fontFamily = theme.typefaces.body,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        BasicText(
            text = stringResource(item.action.descriptionResource()),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        item.phrases.forEach { parts ->
            BasicText(
                text = phraseText(parts, optionalColor = theme.colors.border, slotColor = theme.colors.accent.background),
                style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
            )
        }
        item.variants.forEach { variant ->
            BasicText(
                text = stringResource(
                    Res.string.commands_variant,
                    variant.words.joinToString(separator = " / "),
                    variant.steps,
                    item.steps,
                ),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
        }
    }
}

/** The words that have to be said stay as they are, the optional ones are greyed and the free part is coloured. */
private fun phraseText(
    parts: List<PhrasePart>,
    optionalColor: Color,
    slotColor: Color,
): AnnotatedString = buildAnnotatedString {
    parts.forEachIndexed { index, part ->
        if (index > 0) append(" ")
        val style = when (part.kind) {
            PhrasePartKind.Required -> SpanStyle()
            PhrasePartKind.Optional -> SpanStyle(color = optionalColor)
            PhrasePartKind.Slot -> SpanStyle(color = slotColor, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Medium)
        }
        withStyle(style) { append(part.text) }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        CommandCard(
            item = CommandSheetItem(
                action = CommandAction.volumeUp,
                phrases = listOf(
                    listOf(
                        PhrasePart("turn", PhrasePartKind.Required),
                        PhrasePart("up / down", PhrasePartKind.Required),
                        PhrasePart("<thing>", PhrasePartKind.Slot),
                    ),
                ),
                steps = 1,
                variants = listOf(StepVariant(words = listOf("much", "a lot"), steps = 5)),
            ),
        )
    }
}
