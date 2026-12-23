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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.usage_cost
import com.lukeneedham.bar.generated.resources.usage_cost_unknown
import com.lukeneedham.bar.generated.resources.usage_empty
import com.lukeneedham.bar.generated.resources.usage_model
import com.lukeneedham.bar.generated.resources.usage_note
import com.lukeneedham.bar.generated.resources.usage_requests
import com.lukeneedham.bar.generated.resources.usage_reset
import com.lukeneedham.bar.generated.resources.usage_title
import com.lukeneedham.bar.generated.resources.usage_tokens
import com.lukeneedham.bar.generated.resources.usage_total
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.usage.SpeechUsageFormatter
import com.lukeneedham.bar.voice.usage.SpeechUsageTotal
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** What each speech model has been used for: requests, minutes of audio, tokens where the service reports them, and an estimated cost. */
@Composable
internal fun SpeechUsageCard(totals: List<SpeechUsageTotal>, onReset: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.usage_title),
            style = TextStyle(
                color = theme.colors.card.text,
                fontFamily = theme.typefaces.body,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        if (totals.isEmpty()) {
            Line(stringResource(Res.string.usage_empty), isMuted = false)
        }
        totals.forEach { total ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Line(stringResource(Res.string.usage_model, total.provider.name, total.model), isMuted = false)
                Line(
                    stringResource(Res.string.usage_requests, total.requests, SpeechUsageFormatter.minutes(total.audioSeconds)),
                    isMuted = true,
                )
                if (total.inputTokens > 0 || total.outputTokens > 0) {
                    Line(
                        stringResource(
                            Res.string.usage_tokens,
                            SpeechUsageFormatter.count(total.inputTokens),
                            SpeechUsageFormatter.count(total.outputTokens),
                        ),
                        isMuted = true,
                    )
                }
                Line(
                    if (total.costUsd > 0.0 || !total.hasUnpricedCalls) {
                        stringResource(Res.string.usage_cost, SpeechUsageFormatter.dollars(total.costUsd))
                    } else {
                        stringResource(Res.string.usage_cost_unknown)
                    },
                    isMuted = true,
                )
            }
        }
        if (totals.size > 1) {
            Line(stringResource(Res.string.usage_total, SpeechUsageFormatter.dollars(totals.sumOf { it.costUsd })), isMuted = false)
        }
        Line(stringResource(Res.string.usage_note), isMuted = true)
        if (totals.isNotEmpty()) AppButton(text = stringResource(Res.string.usage_reset), onClick = onReset)
    }
}

@Composable
private fun Line(text: String, isMuted: Boolean) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(
            color = if (isMuted) theme.colors.border else theme.colors.card.text,
            fontFamily = theme.typefaces.body,
            fontSize = if (isMuted) 13.sp else 15.sp,
            lineHeight = if (isMuted) 18.sp else 20.sp,
        ),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        SpeechUsageCard(
            totals = listOf(
                SpeechUsageTotal(WhisperProvider.OpenAi, "gpt-4o-transcribe", 12, 192.0, 4300, 180, 0.0316),
                SpeechUsageTotal(WhisperProvider.Groq, "whisper-large-v3-turbo", 30, 310.0, costUsd = 0.0034),
            ),
            onReset = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme {
        SpeechUsageCard(totals = emptyList(), onReset = {})
    }
}
