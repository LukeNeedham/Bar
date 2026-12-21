package com.lukeneedham.bar.nav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.VoiceMode
import com.lukeneedham.bar.voice.VoiceSessionState

/**
 * The bar drawn over the system's navigation bar: the most recent apps other than the one on screen, from the left edge, and the
 * search button (the circle) on the right. While searching, the whole bar is one scrolling line of the matching apps instead.
 * Stateless: [state] in, [callbacks] out. It is black and white whatever the app theme, since it stands in for the system's bar.
 */
@Composable
fun NavBarContent(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.current.colors.navBar.background),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppButtons(state, callbacks, Modifier.weight(1f).fillMaxHeight())
        if (state.callOngoing) {
            NavBarButton(onClick = callbacks.onCall, description = stringResource(R.string.nav_call)) {
                Image(painterResource(R.drawable.ic_nav_call), null, colorFilter = ColorFilter.tint(AppTheme.current.colors.navBar.call), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
        if (state.dictationMic && !state.searching) DictationMic(state, callbacks)
        val circleTint = if (state.voice == VoiceSessionState.Listening || state.voice == VoiceSessionState.Recording) AppTheme.current.colors.navBar.listening else AppTheme.current.colors.navBar.content
        NavBarButton(
            onClick = callbacks.onCircleTap,
            onLongPress = { callbacks.onCircleLongPress() },
            description = stringResource(R.string.nav_search),
            modifier = Modifier.alpha(if (state.voice == VoiceSessionState.Working) 0.5f else 1f),
        ) {
            Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(circleTint), modifier = Modifier.padding(10.dp).fillMaxSize())
        }
    }
}

/**
 * The dictation mic beside the circle: grey scale while idle, red while listening, and dimmed and spinning while the text comes back
 * (a tap then cancels). The circle shows the same state as for Command.
 */
@Composable
private fun DictationMic(state: NavBarState, callbacks: NavBarCallbacks) {
    val dictating = state.mode == VoiceMode.Dictation
    val listening = dictating && state.voice == VoiceSessionState.Listening
    val working = dictating && state.voice == VoiceSessionState.Working
    val spin = rememberInfiniteTransition(label = "dictation mic")
    val angle by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(SpinMs, easing = LinearEasing)), label = "angle")
    NavBarButton(
        onClick = callbacks.onDictationMic,
        description = stringResource(R.string.nav_dictate),
        modifier = Modifier.alpha(if (working) 0.5f else 1f),
    ) {
        Image(
            painterResource(R.drawable.ic_nav_mic),
            null,
            colorFilter = ColorFilter.tint(if (listening) AppTheme.current.colors.navBar.listening else AppTheme.current.colors.navBar.content),
            modifier = Modifier.padding(10.dp).fillMaxSize().graphicsLayer { rotationZ = if (working) angle else 0f },
        )
    }
}

/**
 * The apps along the bar: the recent apps in grey scale, or the matches while searching, which scroll and keep their colours. It is one keyed
 * list for both, so opening the search keeps the icons that are showing where they are: they gain their colours, and the other matches fade in.
 * Closing is the same the other way round, as a cross-fade: the matches are held on screen and fade out over the grey recent apps, which are
 * under them at once. Where a match is over the same app (no typing, no scrolling: the first three), the fade is only the colour going; the
 * rest fade away, and a recent app that is somewhere else fades in. These are the only animations, each one [Animatable] shared by all
 * icons: nothing animates while the list changes (every key typed changes it, and an animation per key costs more than it gives).
 */
@Composable
private fun AppButtons(state: NavBarState, callbacks: NavBarCallbacks, modifier: Modifier) {
    val searching = state.searching
    val listState = rememberLazyListState()
    val last = remember { LastSearch() }
    if (searching) SideEffect { last.results = state.results.orEmpty(); last.markFirst = state.markFirst }

    // Both made in the pass that shows the search or the end of it, so the row never shows the new state whole for a frame first.
    val opening = remember(searching) { Animatable(if (searching) 0f else 1f) }
    val showing = remember(searching) { if (searching) state.apps.map { it.packageName }.toSet() else emptySet() }
    LaunchedEffect(opening) { opening.animateTo(1f, tween(AnimationMs)) }
    val closing = remember(searching) { if (!searching && last.results.isNotEmpty()) Animatable(0f) else null }
    var closed by remember(closing) { mutableStateOf(false) }
    val leaving = closing != null && !closed
    LaunchedEffect(closing) {
        if (closing == null) return@LaunchedEffect
        closing.animateTo(1f, tween(AnimationMs))
        // The matches are invisible now: put the list back at its start, where the recent apps are, and let them go.
        listState.scrollToItem(0)
        last.results = emptyList()
        closed = true
    }
    val atStart = remember(closing) { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0 }

    val resultsShown = if (searching) state.results.orEmpty() else if (leaving) last.results else null
    Box(modifier = modifier) {
        if (leaving) {
            // The recent apps, under the matches that are going.
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                state.apps.distinctBy { it.packageName }.forEachIndexed { index, app ->
                    // Over the same app, where the matches are not scrolled, it is there already: only the colour goes. Else it fades in.
                    val inPlace = atStart && last.results.getOrNull(index)?.packageName == app.packageName
                    NavBarAppButton(
                        app = app,
                        saturation = 0f,
                        marked = false,
                        onClick = { callbacks.onApp(app) },
                        onLongPress = { left -> callbacks.onAppLongPress(app, left) },
                        modifier = if (inPlace) Modifier else Modifier.graphicsLayer { alpha = closing?.value ?: 1f },
                    )
                }
            }
        }
        val shown = (resultsShown ?: state.apps).distinctBy { it.packageName }
        LazyRow(
            state = listState,
            // A layer only while the matches fade out: a layer round a list that scrolls is drawn again whole each frame
            modifier = if (leaving) Modifier.fillMaxSize().graphicsLayer { alpha = 1f - (closing?.value ?: 0f) } else Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            userScrollEnabled = searching,
        ) {
            itemsIndexed(shown, key = { _, app -> app.packageName }) { index, app ->
                val wasShowing = app.packageName in showing
                NavBarAppButton(
                    app = app,
                    // The icons that were showing gain their colours as the search opens, which reads the animation here: three icons at most
                    saturation = if (resultsShown == null) 0f else if (searching && wasShowing) opening.value else 1f,
                    marked = resultsShown != null && (if (searching) state.markFirst else last.markFirst) && index == 0,
                    onClick = { if (resultsShown != null) callbacks.onResult(app) else callbacks.onApp(app) },
                    onLongPress = { left ->
                        if (resultsShown != null) callbacks.onResultLongPress(app, left) else callbacks.onAppLongPress(app, left)
                    },
                    // The others fade in, which only the drawing reads, so it costs no recomposition
                    modifier = if (searching && !wasShowing) Modifier.graphicsLayer { alpha = opening.value } else Modifier,
                )
            }
        }
    }
}

/** What the search showed last, kept for the end of it, when the matches are held on screen while they fade out. Not state: nothing draws from it. */
private class LastSearch(var results: List<NavBarApp> = emptyList(), var markFirst: Boolean = false)

private const val AnimationMs = 250
private const val SpinMs = 1000

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewSearching() {
    AppTheme { NavBarContent(NavBarState(results = NavBarMockData.apps.reversed(), markFirst = true), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewVoice() {
    AppTheme {
        NavBarContent(NavBarState(apps = NavBarMockData.apps, voice = VoiceSessionState.Listening, callOngoing = true), NavBarCallbacks())
    }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewDictationIdle() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps, dictationMic = true), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewDictationListening() {
    AppTheme {
        NavBarContent(
            NavBarState(apps = NavBarMockData.apps, dictationMic = true, mode = VoiceMode.Dictation, voice = VoiceSessionState.Listening),
            NavBarCallbacks(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewDictationWorking() {
    AppTheme {
        NavBarContent(
            NavBarState(apps = NavBarMockData.apps, dictationMic = true, mode = VoiceMode.Dictation, voice = VoiceSessionState.Working),
            NavBarCallbacks(),
        )
    }
}
