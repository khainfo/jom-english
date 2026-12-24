package com.jomenglish.app.ui.story

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Width over height of every scene. */
const val STORY_PICTURE_RATIO = STAGE_W / STAGE_H

/** About 30 pictures a second: smooth enough, and easy on an old phone. */
private const val FRAME_NANOS = 30_000_000L

/** A page left open stops moving after this long, to save the battery. */
private const val REST_AFTER = 40f

/**
 * Plays a page's [scene] from the start when it opens, when it is tapped, and
 * whenever [replay] changes. If animations are switched off on the phone, it
 * shows how the scene ends instead.
 */
@Composable
fun StoryPicture(scene: Scene, replay: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val still = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    var taps by remember(scene) { mutableIntStateOf(0) }
    var time by remember(scene) { mutableFloatStateOf(if (still) scene.secs else 0f) }
    if (!still) LaunchedEffect(scene, replay, taps) {
        time = 0f
        var start = 0L
        var last = 0L
        while (time < REST_AFTER) withFrameNanos { now ->
            if (start == 0L) start = now
            if (now - last >= FRAME_NANOS) {
                last = now
                time = (now - start) / 1e9f
            }
        }
    }
    Box(modifier.clip(RoundedCornerShape(20.dp)).clickable(
        interactionSource = remember { MutableInteractionSource() }, indication = null,
        onClickLabel = "Play the picture again",
    ) { taps++ }) {
        // The background is drawn once and kept; only the part that moves is drawn again.
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            stage(0f, scene.back)
        }
        Canvas(Modifier.fillMaxSize()) { stage(time, scene.play) }
    }
}

private fun DrawScope.stage(t: Float, draw: Stage.() -> Unit) = withTransform({
    scale(size.width / STAGE_W, size.height / STAGE_H, Offset.Zero)
}) { Stage(this, t).draw() }
