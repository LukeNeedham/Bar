package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.settings_llm_rules_help
import com.lukeneedham.bar.generated.resources.settings_llm_rules_label
import com.lukeneedham.bar.generated.resources.settings_llm_rules_reset
import com.lukeneedham.bar.generated.resources.settings_llm_rules_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.llm.LlmPrompts
import org.jetbrains.compose.resources.stringResource

/** The rules the language model is given in every conversation, as text that can be edited ([rules] is what is in use), with a way back to the shipped ones. */
@Composable
internal fun LlmRulesSection(
    rules: String,
    onRulesChange: (String) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicText(
            text = stringResource(Res.string.settings_llm_rules_title),
            modifier = Modifier.padding(top = 8.dp),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
        )
        BasicText(
            text = stringResource(Res.string.settings_llm_rules_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppTextField(
            label = stringResource(Res.string.settings_llm_rules_label),
            value = rules,
            onValueChange = onRulesChange,
            minLines = 8,
        )
        AppButton(text = stringResource(Res.string.settings_llm_rules_reset), onClick = onReset)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        LlmRulesSection(rules = LlmPrompts.routing, onRulesChange = {}, onReset = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewEdited() {
    AppTheme {
        LlmRulesSection(
            rules = "You are the voice assistant of a cyclist. Answer in one sentence. Use kilometres and degrees Celsius.",
            onRulesChange = {},
            onReset = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewEmptied() {
    AppTheme {
        LlmRulesSection(rules = "", onRulesChange = {}, onReset = {}, modifier = Modifier.padding(16.dp))
    }
}
