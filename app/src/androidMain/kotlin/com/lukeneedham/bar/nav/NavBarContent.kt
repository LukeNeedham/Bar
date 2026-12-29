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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.R
import com.lukeneedham.bar.ui.theme.AppTheme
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
            .background(AppTheme.current.colors.navBar.background)
            .padding(start = 20.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            AppButtons(state, callbacks, Modifier.fillMaxSize())
            // What Bike Mode would say aloud: the bar never speaks, so the words cover the apps for a while. The apps stay composed under them.
            val caption = state.caption
            if (caption != null && !state.searching) {
                NavBarCaption(caption, callbacks.onCaptionTap, Modifier.fillMaxSize().background(AppTheme.current.colors.navBar.background))
            }
        }
        if (state.callOngoing) {
            NavBarButton(onClick = callbacks.onCall, description = stringResource(R.string.nav_call)) {
                Image(painterResource(R.drawable.ic_nav_call), null, colorFilter = ColorFilter.tint(AppTheme.current.colors.navBar.content), modifier = Modifier.padding(10.dp).fillMaxSize())
            }
        }
        if (state.mic && !state.searching) MicButton(state, callbacks)
        NavBarButton(
            onClick = callbacks.onCircleTap,
            onLongPress = { callbacks.onCircleLongPress() },
            description = stringResource(R.string.nav_search),
        ) {
            // The circle is white whatever the voice input does: the mic beside it shows that.
            Image(painterResource(R.drawable.ic_nav_search), null, colorFilter = ColorFilter.tint(AppTheme.current.colors.navBar.content), modifier = Modifier.padding(10.dp).fillMaxSize())
        }
    }
}

/**
 * The mic beside the circle: it dictates, and stops whichever voice input is going. White while idle, red while the phone listens or records
 * (Command and Dictate alike), and dimmed and spinning while the answer is worked out or the text goes in.
 */
@Composable
private fun MicButton(state: NavBarState, callbacks: NavBarCallbacks) {
    val listening = state.voice == VoiceSessionState.Listening || state.voice == VoiceSessionState.Recording
    val working = state.voice == VoiceSessionState.Working
    val spin = rememberInfiniteTransition(label = "mic")
    val angle by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(SpinMs, easing = LinearEasing)), label = "angle")
    NavBarButton(
        onClick = callbacks.onMic,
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
    // The matches changed (a key was typed): back to the first one, as a keyed list would otherwise keep the scroll on whichever app it was on.
    // Compared by package: a refresh of the apps behind the search makes new objects for the same matches, which must keep the scroll.
    val resultPackages = state.results?.map { it.packageName }
    LaunchedEffect(resultPackages) {
        if (searching && resultPackages != null) listState.scrollToItem(0)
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
            modifier = Modifier
                .fillMaxSize()
                .then(if (searching || leaving) Modifier.fadeOutAtEnd(FadeWidth) else Modifier)
                .then(if (leaving) Modifier.graphicsLayer { alpha = 1f - (closing?.value ?: 0f) } else Modifier),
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

/**
 * Fades the last [width] of the line to nothing, so the apps that scroll under the buttons beside the list fade out before them instead of being cut
 * off in a straight line. Drawn in its own layer, as the mask needs one; only used while the matches show, not for the recent apps, which never reach the buttons.
 */
private fun Modifier.fadeOutAtEnd(width: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val fade = width.toPx()
        drawRect(
            brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - fade, endX = size.width),
            blendMode = BlendMode.DstIn,
        )
    }

/** What the search showed last, kept for the end of it, when the matches are held on screen while they fade out. Not state: nothing draws from it. */
private class LastSearch(var results: List<NavBarApp> = emptyList(), var markFirst: Boolean = false)

private val FadeWidth = 32.dp
private const val AnimationMs = 250
private const val SpinMs = 1000

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun Preview() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewCaption() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps, mic = true, caption = "Note saved."), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewLongCaption() {
    AppTheme {
        NavBarContent(
            NavBarState(apps = NavBarMockData.apps, mic = true, callOngoing = true, caption = "I could not send it through Signal. The message is kept. Hold the button and say send it to try again."),
            NavBarCallbacks(),
        )
    }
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
        NavBarContent(NavBarState(apps = NavBarMockData.apps, mic = true, voice = VoiceSessionState.Listening, callOngoing = true), NavBarCallbacks())
    }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewMicIdle() {
    AppTheme { NavBarContent(NavBarState(apps = NavBarMockData.apps, mic = true), NavBarCallbacks()) }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewMicListening() {
    AppTheme {
        NavBarContent(
            NavBarState(apps = NavBarMockData.apps, mic = true, voice = VoiceSessionState.Listening),
            NavBarCallbacks(),
        )
    }
}

@Preview(widthDp = 360, heightDp = 48)
@Composable
private fun PreviewMicWorking() {
    AppTheme {
        NavBarContent(
            NavBarState(apps = NavBarMockData.apps, mic = true, voice = VoiceSessionState.Working),
            NavBarCallbacks(),
        )
    }
}
