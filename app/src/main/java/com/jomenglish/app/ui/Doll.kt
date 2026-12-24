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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.jomenglish.app.R
import com.jomenglish.app.data.Profile
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Mood { IDLE, HAPPY, KIND }

/** How the child's doll looks now: [stage] is her outfit (3 is the princess), [hat] what she wears on her head. */
data class DollLook(val stage: Int, val hat: String) {
    constructor(p: Profile) : this(p.buddyStage, p.hat)
}

private class Pictures(val idle: Int, val blink: Int, val happy: Int, val kind: Int)

private val outfits = listOf(
    Pictures(R.drawable.doll_0_idle, R.drawable.doll_0_blink, R.drawable.doll_0_happy, R.drawable.doll_0_kind),
    Pictures(R.drawable.doll_1_idle, R.drawable.doll_1_blink, R.drawable.doll_1_happy, R.drawable.doll_1_kind),
    Pictures(R.drawable.doll_2_idle, R.drawable.doll_2_blink, R.drawable.doll_2_happy, R.drawable.doll_2_kind),
    Pictures(R.drawable.doll_3_idle, R.drawable.doll_3_blink, R.drawable.doll_3_happy, R.drawable.doll_3_kind),
)

/** Small things go in her hair, in place of the flower. The rest sit on top of her head. */
private val hairPieces = setOf("🎀", "🌺", "🦋", "🌟")

/** Width over height of the pictures made by tools/doll/make_doll.py. */
const val DOLL_SHAPE = 204f / 230f

/**
 * The doll who cheers the child on: she waves for a right answer and puts a
 * hand on her heart for a kind word. She sways gently, blinks while she
 * watches, wears what the child has earned, and hops each time [jump] goes up.
 */
@Composable
fun Doll(look: DollLook, height: Dp, modifier: Modifier = Modifier, mood: Mood = Mood.IDLE, jump: Int = 0) {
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
    val outfit = outfits[look.stage.coerceIn(outfits.indices)]
    val picture = when {
        mood == Mood.HAPPY -> outfit.happy
        mood == Mood.KIND -> outfit.kind
        blink -> outfit.blink
        else -> outfit.idle
    }
    val inHair = look.hat in hairPieces
    val onTop = look.hat.isNotEmpty() && !inHair
    // A hat on top needs room above her head, so she is drawn a little smaller.
    val tall = if (onTop) height * 0.84f else height
    Box(
        modifier.height(height).aspectRatio(DOLL_SHAPE).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            rotationZ = sway * 1.5f
            translationY = -this.size.height * 0.1f * hop.value
        },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(Modifier.height(tall).aspectRatio(DOLL_SHAPE)) {
            Image(painterResource(picture), contentDescription = null, modifier = Modifier.fillMaxSize())
            if (!inHair) Image(painterResource(R.drawable.doll_flower), contentDescription = null, modifier = Modifier.fillMaxSize())
        }
        if (look.hat.isNotEmpty()) {
            val hatSize = tall * if (inHair) 0.25f else 0.36f
            val fontSize = with(LocalDensity.current) { hatSize.toSp() }
            Text(look.hat, fontSize = fontSize, lineHeight = fontSize, modifier =
                if (inHair) Modifier.align(Alignment.TopStart).offset(tall * 0.1f, tall * 0.06f)
                else Modifier.align(Alignment.TopCenter))
        }
    }
}
