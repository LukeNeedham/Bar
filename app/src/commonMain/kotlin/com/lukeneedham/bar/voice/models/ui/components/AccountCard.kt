package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_built_in
import com.lukeneedham.bar.generated.resources.models_models_count
import com.lukeneedham.bar.generated.resources.models_status_address_missing
import com.lukeneedham.bar.generated.resources.models_status_key_missing
import com.lukeneedham.bar.generated.resources.models_status_ready
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.AccountItem
import com.lukeneedham.bar.voice.models.ui.AccountStatus
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One account in the list: its name, provider and whether it has what the provider needs. A built-in account cannot be opened. */
@Composable
internal fun AccountCard(item: AccountItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .then(if (item.isBuiltIn) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .sizeIn(minHeight = 48.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BasicText(
            text = item.name,
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        )
        BasicText(
            text = "${item.provider.displayName} · " + stringResource(Res.string.models_models_count, item.modelCount),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        val (text, color) = when {
            item.isBuiltIn -> stringResource(Res.string.models_built_in) to theme.colors.border
            item.status == AccountStatus.KeyMissing -> stringResource(Res.string.models_status_key_missing) to theme.colors.status.failed
            item.status == AccountStatus.AddressMissing -> stringResource(Res.string.models_status_address_missing) to theme.colors.status.failed
            else -> stringResource(Res.string.models_status_ready) to theme.colors.accent.background
        }
        BasicText(
            text = text,
            style = TextStyle(color = color, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            AccountCard(AccountItem("a", "OpenAI", ProviderKind.OpenAi, AccountStatus.Ready, 2, isBuiltIn = false), onClick = {})
            AccountCard(AccountItem("b", "Groq", ProviderKind.Groq, AccountStatus.KeyMissing, 1, isBuiltIn = false), onClick = {})
            AccountCard(AccountItem("c", "Phone", ProviderKind.PhoneRecognizer, AccountStatus.Ready, 1, isBuiltIn = true), onClick = {})
        }
    }
}
