package com.jomenglish.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.jomenglish.app.R
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Width over height of the pictures made by tools/doll/make_doll.py. */
private const val DOLL_SHAPE = 204f / 230f

/**
 * The doll who cheers the child on: she waves for a right answer and puts a
 * hand on her heart for a kind word. She sways gently, blinks while she
 * watches, and hops each time [jump] goes up.
 */
@Composable
fun Doll(height: Dp, modifier: Modifier = Modifier, mood: Mood = Mood.IDLE, jump: Int = 0) {
    val sway by rememberInfiniteTransition(label = "sway").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sway",
    )
    val hop = remember { Animatable(0f) }
    LaunchedEffect(jump) {
        if (jump == 0) return@LaunchedEffect
        repeat(2) {
            hop.animateTo(1f, tween(160))
            hop.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 500f))
        }
    }
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        blink = false
        while (mood == Mood.IDLE) {
            delay(Random.nextLong(2200, 4800))
            blink = true
            delay(140)
            blink = false
        }
    }
    val picture = when {
        mood == Mood.HAPPY -> R.drawable.doll_happy
        mood == Mood.KIND -> R.drawable.doll_kind
        blink -> R.drawable.doll_blink
        else -> R.drawable.doll_idle
    }
    Image(
        painterResource(picture), contentDescription = null,
        modifier = modifier.height(height).aspectRatio(DOLL_SHAPE).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            rotationZ = sway * 1.5f
            translationY = -this.size.height * 0.1f * hop.value
        },
    )
}
