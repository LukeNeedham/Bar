package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_none
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.ChoiceItem
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One use case: its [title] and a button for each model that can do it. The one in use ([activeId]) is filled; a tap on another makes it the one in use. */
@Composable
internal fun JobChoiceGroup(
    title: String,
    options: List<ChoiceItem>,
    activeId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(
            text = title,
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        )
        if (options.isEmpty() || activeId == null) {
            BasicText(
                text = stringResource(Res.string.models_none),
                style = TextStyle(color = theme.colors.status.warning, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
            )
        }
        options.forEach { option ->
            val selected = option.id == activeId
            val shape = RoundedCornerShape(12.dp)
            BasicText(
                text = option.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .clip(shape)
                    .background(if (selected) theme.colors.accent.background else Color.Transparent)
                    .border(1.dp, if (selected) theme.colors.accent.background else theme.colors.border, shape)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(option.id) })
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                style = TextStyle(
                    color = if (selected) theme.colors.accent.text else theme.colors.card.text,
                    fontFamily = theme.typefaces.body,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            JobChoiceGroup(
                title = "Voice",
                options = listOf(ChoiceItem("a", "On-device voice"), ChoiceItem("b", "Natural voice"), ChoiceItem("c", "ElevenLabs Rachel")),
                activeId = "b",
                onSelect = {},
            )
            JobChoiceGroup(title = "Language model", options = emptyList(), activeId = null, onSelect = {})
        }
    }
}
