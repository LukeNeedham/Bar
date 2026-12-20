package com.lukeneedham.bar.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * The three rows of letters and, under them, the spacebar and backspace. Every key is [SearchKeySize] tall. The widest row sets the width of
 * a cell (the row's width over its number of keys); every letter is that wide and the shorter rows are centred, so each letter is under its
 * column. The spacebar and backspace are squares on the same two edges as the close key and the app key above them, and the room left either
 * side of the letters on that row is empty. The keys touch, so no tap lands on a dead spot between two keys.
 */
@Composable
internal fun SearchKeyboard(callbacks: SearchPanelCallbacks, modifier: Modifier = Modifier) {
    val onNavBar = AppTheme.current.colors.navBar.content
    val fontFamily = AppTheme.current.typefaces.body
    val letterStyle = TextStyle(color = onNavBar, fontSize = 18.sp, fontFamily = fontFamily)
    Column(modifier = modifier.fillMaxWidth()) {
        Rows.forEachIndexed { index, letters ->
            Box(modifier = Modifier.fillMaxWidth().height(SearchKeySize)) {
                Row(modifier = Modifier.fillMaxWidth(letters.length / MostKeys.toFloat()).fillMaxHeight().align(Alignment.Center)) {
                    letters.forEach { letter ->
                        val text = letter.toString()
                        SearchKey(onClick = { callbacks.onType(text) }, modifier = Modifier.weight(1f).fillMaxHeight()) {
                            BasicText(text, style = letterStyle)
                        }
                    }
                }
                if (index == Rows.lastIndex) {
                    SearchKey(
                        onClick = { callbacks.onType(" ") },
                        modifier = Modifier.size(SearchKeySize).align(Alignment.CenterStart),
                        description = stringResource(R.string.search_space),
                        plate = true,
                    ) {
                        Image(painterResource(R.drawable.ic_nav_space), null, colorFilter = ColorFilter.tint(onNavBar), modifier = Modifier.size(24.dp))
                    }
                    SearchKey(
                        onClick = callbacks.onBackspace,
                        modifier = Modifier.size(SearchKeySize).align(Alignment.CenterEnd),
                        description = stringResource(R.string.search_backspace),
                        plate = true,
                    ) {
                        Image(painterResource(R.drawable.ic_nav_backspace), null, colorFilter = ColorFilter.tint(onNavBar), modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

private val Rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
private val MostKeys = Rows.maxOf { it.length }

@Preview(widthDp = 360)
@Composable
private fun Preview() {
    AppTheme {
        Box(Modifier.background(AppTheme.current.colors.navBar.background)) { SearchKeyboard(SearchPanelCallbacks()) }
    }
}
