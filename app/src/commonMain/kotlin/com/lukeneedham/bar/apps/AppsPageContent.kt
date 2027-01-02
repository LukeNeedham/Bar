package com.lukeneedham.bar.apps

import com.lukeneedham.common.uitag.testTag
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.apps_back
import com.lukeneedham.bar.generated.resources.apps_help
import com.lukeneedham.bar.generated.resources.apps_no_match
import com.lukeneedham.bar.generated.resources.apps_search
import com.lukeneedham.bar.generated.resources.apps_search_close
import com.lukeneedham.bar.generated.resources.apps_search_label
import com.lukeneedham.bar.generated.resources.apps_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI: every app, to open its settings. */
@Composable
internal fun AppsPageContent(
    state: AppsUiState,
    onOpenApp: (packageName: String) -> Unit,
    onShownChange: (packageName: String, isShown: Boolean) -> Unit,
    onBack: () -> Unit,
    startSearching: Boolean = false,
    startQuery: String = "",
    startFilter: AppVisibilityFilter = AppVisibilityFilter.All,
) {
    val theme = AppTheme.current
    var isSearching by remember { mutableStateOf(startSearching) }
    var query by remember { mutableStateOf(startQuery) }
    var filter by remember { mutableStateOf(startFilter) }
    // The filter only counts while searching
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // Opening the search puts the cursor in its field and brings up the keyboard
    LaunchedEffect(isSearching) {
        if (!isSearching) return@LaunchedEffect
        withFrameNanos { }
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }
    val shown = state.apps.filter { if (isSearching) AppSearchMatch.matches(it, query, filter) else true }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = stringResource(Res.string.apps_title),
                modifier = Modifier.weight(1f).testTag(AppsPageTags.title),
                style = TextStyle(
                    color = theme.colors.text,
                    fontFamily = theme.typefaces.body,
                    fontSize = 24.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            if (!isSearching) IconButtonSearch(description = stringResource(Res.string.apps_search), onClick = { isSearching = true }, modifier = Modifier.testTag(AppsPageTags.searchButton))
        }
        if (isSearching) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                AppTextField(
                    label = stringResource(Res.string.apps_search_label),
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    focusRequester = focusRequester,
                    inputModifier = Modifier.testTag(AppsPageTags.searchField),
                )
                IconButtonDelete(
                    description = stringResource(Res.string.apps_search_close),
                    onClick = {
                        query = ""
                        filter = AppVisibilityFilter.All
                        isSearching = false
                    },
                )
            }
            VisibilityFilterRow(selected = filter, onSelect = { filter = it })
        }
        BasicText(
            text = stringResource(Res.string.apps_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (shown.isEmpty() && state.apps.isNotEmpty()) {
                item {
                    BasicText(
                        text = stringResource(Res.string.apps_no_match),
                        style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                    )
                }
            }
            items(shown, key = { it.packageName }) { app ->
                AppRow(
                    app = app,
                    onClick = { onOpenApp(app.packageName) },
                    onShownChange = { onShownChange(app.packageName, it) },
                    modifier = Modifier.testTag(AppsPageTags.appRow(app.packageName, app.label)),
                )
            }
        }
        AppButton(text = stringResource(Res.string.apps_back), onClick = onBack, modifier = Modifier.testTag(AppsPageTags.backButton))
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

@Preview
@Composable
private fun PreviewSearching() {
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
            startSearching = true,
            startQuery = "nav",
        )
    }
}

@Preview
@Composable
private fun PreviewNoMatch() {
    AppTheme {
        AppsPageContent(
            state = AppsUiState(apps = listOf(AppItem("mail", "Mail", null, ""))),
            onOpenApp = {},
            onShownChange = { _, _ -> },
            onBack = {},
            startSearching = true,
            startQuery = "zzz",
        )
    }
}

@Preview
@Composable
private fun PreviewFilterHidden() {
    AppTheme {
        AppsPageContent(
            state = AppsUiState(
                apps = listOf(
                    AppItem("maps", "Maps", null, "nav, directions"),
                    AppItem("music", "Music", null, "tunes", isHidden = true),
                ),
            ),
            onOpenApp = {},
            onShownChange = { _, _ -> },
            onBack = {},
            startSearching = true,
            startFilter = AppVisibilityFilter.Hidden,
        )
    }
}
