package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_accounts_help
import com.lukeneedham.bar.generated.resources.models_accounts_title
import com.lukeneedham.bar.generated.resources.models_add_account
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.AccountItem
import com.lukeneedham.bar.voice.models.ui.AccountStatus
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.HintText
import com.lukeneedham.bar.voice.ui.components.SectionHeading
import org.jetbrains.compose.resources.stringResource

/** The accounts (a provider and a key each), a card for every one and the button that adds one. */
@Composable
internal fun AccountsSection(
    accounts: List<AccountItem>,
    onAddAccount: () -> Unit,
    onEditAccount: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(stringResource(Res.string.models_accounts_title))
        HintText(stringResource(Res.string.models_accounts_help))
        accounts.forEach { account ->
            AccountCard(item = account, onClick = { onEditAccount(account.id) })
        }
        AppButton(text = stringResource(Res.string.models_add_account), onClick = onAddAccount)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        AccountsSection(
            accounts = listOf(
                AccountItem("a", "OpenAI", ProviderKind.OpenAi, AccountStatus.Ready, 2, isBuiltIn = false),
                AccountItem("b", "Groq", ProviderKind.Groq, AccountStatus.KeyMissing, 1, isBuiltIn = false),
            ),
            onAddAccount = {},
            onEditAccount = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { AccountsSection(accounts = emptyList(), onAddAccount = {}, onEditAccount = {}) }
}

@Preview
@Composable
private fun PreviewLongName() {
    AppTheme {
        AccountsSection(
            accounts = listOf(
                AccountItem("a", "My own server at home with a very long name that has to wrap", ProviderKind.Custom, AccountStatus.AddressMissing, 0, isBuiltIn = false),
            ),
            onAddAccount = {},
            onEditAccount = {},
        )
    }
}
