package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** A labelled drop-down: the picked option shows in a field, and tapping it lists the [options] below it. */
@Composable
internal fun AppDropdown(
    label: String,
    options: List<AppDropdownOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    var isOpen by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId }
    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = label,
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(theme.colors.card.background)
                .clickable(role = Role.DropdownList) { isOpen = !isOpen }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicText(
                text = selected?.text.orEmpty(),
                modifier = Modifier.weight(1f),
                style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
            )
            val chevron = theme.colors.border
            Canvas(modifier = Modifier.size(12.dp)) {
                val stroke = 2.dp.toPx()
                val bottom = Offset(size.width * 0.5f, size.height * (if (isOpen) 0.25f else 0.75f))
                val left = Offset(0f, size.height * (if (isOpen) 0.75f else 0.25f))
                val right = Offset(size.width, left.y)
                drawLine(chevron, left, bottom, stroke, StrokeCap.Round)
                drawLine(chevron, bottom, right, stroke, StrokeCap.Round)
            }
        }
        if (isOpen) {
            Column(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(theme.colors.card.background),
            ) {
                options.forEach { option ->
                    val isSelected = option.id == selectedId
                    BasicText(
                        text = option.text,
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp)
                            .clickable(role = Role.RadioButton) {
                                isOpen = false
                                onSelect(option.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 13.dp),
                        style = TextStyle(
                            color = if (isSelected) theme.colors.accent.background else theme.colors.card.text,
                            fontFamily = theme.typefaces.body,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        AppDropdown(
            label = "Provider",
            options = listOf(AppDropdownOption("openai", "OpenAI"), AppDropdownOption("groq", "Groq")),
            selectedId = "openai",
            onSelect = {},
        )
    }
}
