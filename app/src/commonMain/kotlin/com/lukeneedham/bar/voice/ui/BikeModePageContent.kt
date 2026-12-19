package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.voice.bike.BikeModeState
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.app_icon
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.delay
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Black, to keep an OLED screen dark in a pocket, with the app icon very faint in the middle: only to show that the screen is not off and that
 * Bike Mode is running. Everything else is the headset button and the voice.
 */
@Composable
internal fun BikeModePageContent(state: BikeModeUiState) {
    // Against burn-in: the icon jumps to the next spot every few minutes, with no animation, so the screen is still in between
    var spot by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(jumpEvery)
            spot = (spot + 1) % spots.size
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        // The ring moves with the icon, so it stays around it
        Box(modifier = Modifier.offset(x = spots[spot].first, y = spots[spot].second), contentAlignment = Alignment.Center) {
            if (state.exitProgress > 0f) ExitRing(state.exitProgress)
            Image(
                painter = painterResource(Res.drawable.app_icon),
                contentDescription = null,
                modifier = Modifier.size(iconSize).alpha(iconAlpha),
            )
        }
    }
}

/** Fills clockwise from the top as the two-finger hold that leaves Bike Mode goes on: the whole ring is the whole hold. */
@Composable
private fun ExitRing(progress: Float) {
    Canvas(modifier = Modifier.size(ringSize)) {
        val stroke = ringStroke.toPx()
        val inset = stroke / 2
        drawArc(
            color = Color.White.copy(alpha = ringAlpha),
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

private val jumpEvery = 3.minutes

/** Where the icon sits, as offsets from the centre. Small enough that the ring around it stays on a phone screen. */
private val spots = listOf(
    0.dp to 0.dp,
    (-50).dp to (-100).dp,
    50.dp to (-60).dp,
    (-40).dp to 80.dp,
    50.dp to 100.dp,
)

private val iconSize = 160.dp
private val ringSize = 240.dp
private val ringStroke = 6.dp
private const val ringAlpha = 0.6f
private const val iconAlpha = 0.1f

@Preview
@Composable
private fun Preview() {
    AppTheme { BikeModePageContent(state = BikeModeUiState(mode = BikeModeState.IdleMusic, exitProgress = 0.6f)) }
}
