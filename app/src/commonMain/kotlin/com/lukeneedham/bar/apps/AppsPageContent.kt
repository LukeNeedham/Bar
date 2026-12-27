package com.lukeneedham.bar.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.apps_back
import com.lukeneedham.bar.generated.resources.apps_help
import com.lukeneedham.bar.generated.resources.apps_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI: every app, to open its settings. */
@Composable
internal fun AppsPageContent(
    state: AppsUiState,
    onOpenApp: (packageName: String) -> Unit,
    onShownChange: (packageName: String, isShown: Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.apps_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(Res.string.apps_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.apps, key = { it.packageName }) { app ->
                AppRow(app = app, onClick = { onOpenApp(app.packageName) }, onShownChange = { onShownChange(app.packageName, it) })
            }
        }
        AppButton(text = stringResource(Res.string.apps_back), onClick = onBack)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        AppsPageContent(
            state = AppsUiState(
                apps = listOf(
                    AppItem("maps", "Maps", null, "nav, directions"),
                    AppItem("mail", "Mail", null, ""),
                    AppItem("music", "Music", null, "tunes", isHidden = true),
                ),
            ),
            onOpenApp = {},
            onShownChange = { _, _ -> },
            onBack = {},
        )
    }
}
