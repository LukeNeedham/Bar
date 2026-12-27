package com.lukeneedham.bar.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.apps_filter_all
import com.lukeneedham.bar.generated.resources.apps_filter_hidden
import com.lukeneedham.bar.generated.resources.apps_filter_shown
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** One chip for each [AppVisibilityFilter] (all, shown, hidden), the [selected] one filled. */
@Composable
internal fun VisibilityFilterRow(selected: AppVisibilityFilter, onSelect: (AppVisibilityFilter) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppVisibilityFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) theme.colors.accent.background else theme.colors.card.background)
                    .clickable(role = Role.RadioButton) { onSelect(filter) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = stringResource(
                        when (filter) {
                            AppVisibilityFilter.All -> Res.string.apps_filter_all
                            AppVisibilityFilter.Shown -> Res.string.apps_filter_shown
                            AppVisibilityFilter.Hidden -> Res.string.apps_filter_hidden
                        },
                    ),
                    style = TextStyle(
                        color = if (isSelected) theme.colors.accent.text else theme.colors.card.text,
                        fontFamily = theme.typefaces.body,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { VisibilityFilterRow(selected = AppVisibilityFilter.All, onSelect = {}) }
}

@Preview
@Composable
private fun PreviewHidden() {
    AppTheme { VisibilityFilterRow(selected = AppVisibilityFilter.Hidden, onSelect = {}) }
}
