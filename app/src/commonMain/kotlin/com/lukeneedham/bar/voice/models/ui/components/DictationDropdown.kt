package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_dictation_help
import com.lukeneedham.bar.generated.resources.models_dictation_label
import com.lukeneedham.bar.generated.resources.models_dictation_same
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.ChoiceItem
import com.lukeneedham.bar.voice.ui.components.AppDropdown
import com.lukeneedham.bar.voice.ui.components.AppDropdownOption
import com.lukeneedham.bar.voice.ui.components.HintText
import org.jetbrains.compose.resources.stringResource

/** The choice of the speech model that only Dictate uses ([selectedId] null: the one in use), with its help. */
@Composable
internal fun DictationDropdown(
    speechModels: List<ChoiceItem>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        val same = AppDropdownOption("", stringResource(Res.string.models_dictation_same))
        AppDropdown(
            label = stringResource(Res.string.models_dictation_label),
            options = listOf(same) + speechModels.map { AppDropdownOption(it.id, it.name) },
            selectedId = selectedId ?: "",
            onSelect = onSelect,
        )
        HintText(stringResource(Res.string.models_dictation_help))
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DictationDropdown(speechModels = listOf(ChoiceItem("m1", "OpenAI")), selectedId = null, onSelect = {}) }
}

@Preview
@Composable
private fun PreviewPicked() {
    AppTheme {
        DictationDropdown(
            speechModels = listOf(ChoiceItem("m1", "OpenAI"), ChoiceItem("m2", "Groq whisper-large-v3-turbo")),
            selectedId = "m2",
            onSelect = {},
        )
    }
}

@Preview
@Composable
private fun PreviewNoModels() {
    AppTheme { DictationDropdown(speechModels = emptyList(), selectedId = null, onSelect = {}) }
}
