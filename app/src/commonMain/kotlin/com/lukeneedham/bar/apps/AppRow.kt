package com.lukeneedham.bar.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.apps_hidden
import com.lukeneedham.bar.generated.resources.apps_show_toggle
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** One app of the list: its icon and name, with its nicknames (or that Bar hides it) below. A tap on the checkbox toggles whether Bar shows the app; a tap anywhere else opens its settings. */
@Composable
internal fun AppRow(app: AppItem, onClick: () -> Unit, onShownChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (app.icon != null) {
            Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(40.dp))
        } else {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(theme.colors.card.background))
        }
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = app.label,
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val summary = listOfNotNull(app.nicknames.takeIf { it.isNotBlank() }, if (app.isHidden) stringResource(Res.string.apps_hidden) else null)
                .joinToString(" · ")
            // Always drawn, even with no text, so the name stays where it is whether or not there is a subtitle
            BasicText(
                text = summary.ifEmpty { " " },
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val toggleLabel = stringResource(Res.string.apps_show_toggle, app.label)
        Box(
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = toggleLabel }
                .toggleable(value = !app.isHidden, role = Role.Checkbox, onValueChange = onShownChange),
            contentAlignment = Alignment.Center,
        ) {
            CheckboxMark(isChecked = !app.isHidden)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { AppRow(app = AppItem("maps", "Maps", null, "nav, directions"), onClick = {}, onShownChange = {}) }
}

@Preview
@Composable
private fun PreviewPlain() {
    AppTheme { AppRow(app = AppItem("mail", "Mail", null, ""), onClick = {}, onShownChange = {}) }
}

@Preview
@Composable
private fun PreviewHidden() {
    AppTheme { AppRow(app = AppItem("music", "Music", null, "tunes", isHidden = true), onClick = {}, onShownChange = {}) }
}
