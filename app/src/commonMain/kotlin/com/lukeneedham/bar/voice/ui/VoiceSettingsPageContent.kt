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
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.settings_aliases
import com.lukeneedham.bar.generated.resources.settings_aliases_help
import com.lukeneedham.bar.generated.resources.settings_app_info
import com.lukeneedham.bar.generated.resources.settings_commands
import com.lukeneedham.bar.generated.resources.dictation_mode_informal
import com.lukeneedham.bar.generated.resources.dictation_mode_unchanged
import com.lukeneedham.bar.generated.resources.dictation_rules_informal
import com.lukeneedham.bar.generated.resources.dictation_rules_unchanged
import com.lukeneedham.bar.generated.resources.settings_dictation_help
import com.lukeneedham.bar.generated.resources.settings_dictation_mode
import com.lukeneedham.bar.generated.resources.settings_dictation_prompt
import com.lukeneedham.bar.generated.resources.settings_dictation_prompt_reset
import com.lukeneedham.bar.generated.resources.settings_dictation_rules_title
import com.lukeneedham.bar.generated.resources.settings_dictation_title
import com.lukeneedham.bar.generated.resources.settings_test_voice
import com.lukeneedham.bar.generated.resources.mic_plain
import com.lukeneedham.bar.generated.resources.mic_voice_recognition
import com.lukeneedham.bar.generated.resources.settings_mic_source
import com.lukeneedham.bar.generated.resources.settings_whisper_help
import com.lukeneedham.bar.generated.resources.settings_whisper_language
import com.lukeneedham.bar.generated.resources.settings_whisper_title
import com.lukeneedham.bar.generated.resources.settings_headset_missing
import com.lukeneedham.bar.generated.resources.settings_conversations
import com.lukeneedham.bar.generated.resources.settings_notes
import com.lukeneedham.bar.generated.resources.settings_permissions_title
import com.lukeneedham.bar.generated.resources.settings_restricted_help
import com.lukeneedham.bar.generated.resources.settings_spotify_client_id
import com.lukeneedham.bar.generated.resources.settings_spotify_connect
import com.lukeneedham.bar.generated.resources.settings_spotify_connected
import com.lukeneedham.bar.generated.resources.settings_spotify_help
import com.lukeneedham.bar.generated.resources.settings_spotify_title
import com.lukeneedham.bar.generated.resources.settings_start
import com.lukeneedham.bar.generated.resources.voice_settings_title
import com.lukeneedham.bar.voice.dictation.DictationMode
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.whisper.MicSource
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.SpeechUsageCard
import com.lukeneedham.bar.voice.ui.components.AppTextField
import com.lukeneedham.bar.voice.ui.components.PermissionRow
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.llm.LlmPrompts
import com.lukeneedham.bar.voice.ui.components.LlmRulesSection
import com.lukeneedham.bar.voice.ui.components.SpotifyAllowSection
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun VoiceSettingsPageContent(
    state: VoiceSettingsUiState,
    onOpenCommands: () -> Unit,
    onOpenVoiceTest: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenConversations: () -> Unit,
    onStartBikeMode: () -> Unit,
    onGrant: (Permission) -> Unit,
    onOpenAppInfo: () -> Unit,
    onConnectSpotify: () -> Unit,
    onAllowSpotifyNow: () -> Unit,
    onAllowSpotifyLater: () -> Unit,
    onSettingsChange: (BikeSettings) -> Unit,
    onResetUsage: () -> Unit,
) {
    val theme = AppTheme.current
    val settings = state.settings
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
            text = stringResource(Res.string.voice_settings_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        AppButton(text = stringResource(Res.string.settings_start), onClick = onStartBikeMode)
        AppButton(text = stringResource(Res.string.settings_commands), onClick = onOpenCommands)
        AppButton(text = stringResource(Res.string.settings_test_voice), onClick = onOpenVoiceTest)
        AppButton(text = stringResource(Res.string.settings_notes), onClick = onOpenNotes)
        AppButton(text = stringResource(Res.string.settings_conversations), onClick = onOpenConversations)
        if (state.isHeadsetMissing) {
            BasicText(
                text = stringResource(Res.string.settings_headset_missing),
                style = TextStyle(color = theme.colors.status.failed, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
            )
        }

        SectionTitle(stringResource(Res.string.settings_permissions_title))
        BasicText(
            text = stringResource(Res.string.settings_restricted_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(text = stringResource(Res.string.settings_app_info), onClick = onOpenAppInfo)
        state.permissions.forEach { item ->
            PermissionRow(permission = item.permission, isGranted = item.isGranted, onGrant = { onGrant(item.permission) })
        }

        SectionTitle(stringResource(Res.string.settings_spotify_title))
        BasicText(
            text = stringResource(Res.string.settings_spotify_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppTextField(
            label = stringResource(Res.string.settings_spotify_client_id),
            value = settings.spotifyClientId,
            onValueChange = { onSettingsChange(settings.copy(spotifyClientId = it)) },
        )
        if (state.isSpotifyConnected) {
            BasicText(
                text = stringResource(Res.string.settings_spotify_connected),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
            )
        }
        AppButton(text = stringResource(Res.string.settings_spotify_connect), onClick = onConnectSpotify)
        SpotifyAllowSection(state = state.spotifyRemote, onAllowNow = onAllowSpotifyNow, onAllowLater = onAllowSpotifyLater)

        SectionTitle(stringResource(Res.string.settings_whisper_title))
        BasicText(
            text = stringResource(Res.string.settings_whisper_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(
            text = stringResource(Res.string.settings_mic_source, micSourceName(settings.micSource)),
            onClick = { onSettingsChange(settings.copy(micSource = settings.micSource.other())) },
        )
        AppTextField(
            label = stringResource(Res.string.settings_whisper_language),
            value = settings.whisperLanguage,
            onValueChange = { onSettingsChange(settings.copy(whisperLanguage = it)) },
        )

        SpeechUsageCard(totals = state.usage, onReset = onResetUsage)

        SectionTitle(stringResource(Res.string.settings_dictation_title))
        BasicText(
            text = stringResource(Res.string.settings_dictation_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(
            text = stringResource(Res.string.settings_dictation_mode, dictationModeName(settings.dictationMode)),
            onClick = { onSettingsChange(settings.copy(dictationMode = settings.dictationMode.next())) },
        )
        BasicText(
            text = stringResource(Res.string.settings_dictation_rules_title),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        )
        BasicText(
            text = dictationRulesSummary(settings.dictationMode),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        if (settings.dictationMode.usesLanguageModel) {
            val mode = settings.dictationMode
            AppTextField(
                label = stringResource(Res.string.settings_dictation_prompt),
                value = settings.dictationStylePrompts[mode] ?: mode.defaultPrompt,
                onValueChange = { text ->
                    // A text equal to the built-in one is not kept as an override, so that a better built-in one in a later build is used.
                    val prompts = if (text == mode.defaultPrompt) settings.dictationStylePrompts - mode else settings.dictationStylePrompts + (mode to text)
                    onSettingsChange(settings.copy(dictationStylePrompts = prompts))
                },
                minLines = 8,
            )
            AppButton(
                text = stringResource(Res.string.settings_dictation_prompt_reset),
                onClick = { onSettingsChange(settings.copy(dictationStylePrompts = settings.dictationStylePrompts - mode)) },
            )
        }

        LlmRulesSection(
            rules = LlmPrompts.effective(settings.llmPrompt),
            // A text equal to the shipped one is not kept as an override, so that better shipped rules in a later build are used.
            onRulesChange = { text -> onSettingsChange(settings.copy(llmPrompt = if (text == LlmPrompts.routing) "" else text)) },
            onReset = { onSettingsChange(settings.copy(llmPrompt = "")) },
        )

        SectionTitle(stringResource(Res.string.settings_aliases))
        BasicText(
            text = stringResource(Res.string.settings_aliases_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppTextField(
            label = stringResource(Res.string.settings_aliases),
            value = settings.aliasesText,
            onValueChange = { onSettingsChange(settings.copy(aliasesText = it)) },
            minLines = 4,
        )

    }
}

@Composable
private fun micSourceName(source: MicSource): String = when (source) {
    MicSource.VoiceRecognition -> stringResource(Res.string.mic_voice_recognition)
    MicSource.Plain -> stringResource(Res.string.mic_plain)
}

@Composable
private fun dictationModeName(mode: DictationMode): String = when (mode) {
    DictationMode.Informal -> stringResource(Res.string.dictation_mode_informal)
    DictationMode.Unchanged -> stringResource(Res.string.dictation_mode_unchanged)
}

@Composable
private fun dictationRulesSummary(mode: DictationMode): String = when (mode) {
    DictationMode.Informal -> stringResource(Res.string.dictation_rules_informal)
    DictationMode.Unchanged -> stringResource(Res.string.dictation_rules_unchanged)
}

private fun DictationMode.next() = DictationMode.entries[(ordinal + 1) % DictationMode.entries.size]

private fun MicSource.other() = if (this == MicSource.VoiceRecognition) MicSource.Plain else MicSource.VoiceRecognition

@Composable
private fun SectionTitle(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(
            color = theme.colors.text,
            fontFamily = theme.typefaces.body,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}

/** For Android Studio while building the page. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        VoiceSettingsPageContent(
            state = VoiceSettingsUiState(
                permissions = Permission.entries.map { PermissionItem(it, isGranted = it == Permission.Microphone) },
                settings = BikeSettings(aliasesText = "judith = Judith | 1 Example Road"),
            ),
            onOpenCommands = {},
            onOpenVoiceTest = {},
            onOpenNotes = {},
            onOpenConversations = {},
            onStartBikeMode = {},
            onGrant = {},
            onOpenAppInfo = {},
            onConnectSpotify = {},
            onAllowSpotifyNow = {},
            onAllowSpotifyLater = {},
            onSettingsChange = {},
            onResetUsage = {},
        )
    }
}
