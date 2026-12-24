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
import androidx.compose.runtime.key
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
import com.lukeneedham.bar.generated.resources.engine_phone
import com.lukeneedham.bar.generated.resources.engine_whisper
import com.lukeneedham.bar.generated.resources.settings_command_engine
import com.lukeneedham.bar.generated.resources.settings_commands
import com.lukeneedham.bar.generated.resources.settings_test_voice
import com.lukeneedham.bar.generated.resources.settings_dictate_engine
import com.lukeneedham.bar.generated.resources.mic_plain
import com.lukeneedham.bar.generated.resources.mic_voice_recognition
import com.lukeneedham.bar.generated.resources.provider_groq
import com.lukeneedham.bar.generated.resources.provider_openai
import com.lukeneedham.bar.generated.resources.settings_mic_source
import com.lukeneedham.bar.generated.resources.settings_whisper_api_key
import com.lukeneedham.bar.generated.resources.settings_whisper_provider
import com.lukeneedham.bar.generated.resources.settings_whisper_base_url
import com.lukeneedham.bar.generated.resources.settings_whisper_help
import com.lukeneedham.bar.generated.resources.settings_whisper_language
import com.lukeneedham.bar.generated.resources.settings_whisper_model
import com.lukeneedham.bar.generated.resources.settings_whisper_title
import com.lukeneedham.bar.generated.resources.settings_headset_missing
import com.lukeneedham.bar.generated.resources.settings_llm_api_key
import com.lukeneedham.bar.generated.resources.settings_llm_endpoint
import com.lukeneedham.bar.generated.resources.settings_llm_model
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
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.whisper.MicSource
import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.SpeechUsageCard
import com.lukeneedham.bar.voice.ui.components.AppTextField
import com.lukeneedham.bar.voice.ui.components.PermissionRow
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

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

        SectionTitle(stringResource(Res.string.settings_whisper_title))
        BasicText(
            text = stringResource(Res.string.settings_whisper_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(
            text = stringResource(Res.string.settings_command_engine, engineName(settings.commandEngine)),
            onClick = { onSettingsChange(settings.copy(commandEngine = settings.commandEngine.other())) },
        )
        AppButton(
            text = stringResource(Res.string.settings_dictate_engine, engineName(settings.dictateEngine)),
            onClick = { onSettingsChange(settings.copy(dictateEngine = settings.dictateEngine.other())) },
        )
        AppButton(
            text = stringResource(Res.string.settings_whisper_provider, providerName(settings.whisperProvider)),
            onClick = { onSettingsChange(settings.copy(whisperProvider = settings.whisperProvider.other())) },
        )
        // The fields of the other service keep what was typed there: only the one in use is shown.
        key(settings.whisperProvider) {
            val profile = settings.activeProfile
            AppTextField(
                label = stringResource(Res.string.settings_whisper_base_url, settings.whisperProvider.defaultBaseUrl),
                value = profile.baseUrl,
                onValueChange = { onSettingsChange(settings.withActiveProfile(profile.copy(baseUrl = it))) },
            )
            AppTextField(
                label = stringResource(Res.string.settings_whisper_model, settings.whisperProvider.defaultModel),
                value = profile.model,
                onValueChange = { onSettingsChange(settings.withActiveProfile(profile.copy(model = it))) },
            )
            AppTextField(
                label = stringResource(Res.string.settings_whisper_api_key),
                value = profile.apiKey,
                onValueChange = { onSettingsChange(settings.withActiveProfile(profile.copy(apiKey = it))) },
            )
        }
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

        AppTextField(
            label = stringResource(Res.string.settings_llm_endpoint),
            value = settings.llmEndpoint,
            onValueChange = { onSettingsChange(settings.copy(llmEndpoint = it)) },
        )
        AppTextField(
            label = stringResource(Res.string.settings_llm_model),
            value = settings.llmModel,
            onValueChange = { onSettingsChange(settings.copy(llmModel = it)) },
        )
        AppTextField(
            label = stringResource(Res.string.settings_llm_api_key),
            value = settings.llmApiKey,
            onValueChange = { onSettingsChange(settings.copy(llmApiKey = it)) },
        )
    }
}

@Composable
private fun engineName(engine: SpeechEngine): String = when (engine) {
    SpeechEngine.Whisper -> stringResource(Res.string.engine_whisper)
    SpeechEngine.Phone -> stringResource(Res.string.engine_phone)
}

@Composable
private fun providerName(provider: WhisperProvider): String = when (provider) {
    WhisperProvider.Groq -> stringResource(Res.string.provider_groq)
    WhisperProvider.OpenAi -> stringResource(Res.string.provider_openai)
}

private fun WhisperProvider.other() = if (this == WhisperProvider.Groq) WhisperProvider.OpenAi else WhisperProvider.Groq

@Composable
private fun micSourceName(source: MicSource): String = when (source) {
    MicSource.VoiceRecognition -> stringResource(Res.string.mic_voice_recognition)
    MicSource.Plain -> stringResource(Res.string.mic_plain)
}

private fun MicSource.other() = if (this == MicSource.VoiceRecognition) MicSource.Plain else MicSource.VoiceRecognition

private fun SpeechEngine.other() = if (this == SpeechEngine.Whisper) SpeechEngine.Phone else SpeechEngine.Whisper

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
            onSettingsChange = {},
            onResetUsage = {},
        )
    }
}
