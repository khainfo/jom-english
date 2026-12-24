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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.jomenglish.app.R
import com.jomenglish.app.data.Accessories
import com.jomenglish.app.data.Accessory
import com.jomenglish.app.data.Profile
import com.jomenglish.app.data.Spot
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Mood { IDLE, HAPPY, KIND }

/** How the child's doll looks now: [stage] is her outfit (3 is the princess), [worn] the ids of her accessories. */
data class DollLook(val stage: Int, val worn: Set<String> = emptySet()) {
    constructor(p: Profile) : this(p.buddyStage, p.worn)
}

private class Pictures(val idle: Int, val blink: Int, val happy: Int, val kind: Int)

private val outfits = listOf(
    Pictures(R.drawable.doll_0_idle, R.drawable.doll_0_blink, R.drawable.doll_0_happy, R.drawable.doll_0_kind),
    Pictures(R.drawable.doll_1_idle, R.drawable.doll_1_blink, R.drawable.doll_1_happy, R.drawable.doll_1_kind),
    Pictures(R.drawable.doll_2_idle, R.drawable.doll_2_blink, R.drawable.doll_2_happy, R.drawable.doll_2_kind),
    Pictures(R.drawable.doll_3_idle, R.drawable.doll_3_blink, R.drawable.doll_3_happy, R.drawable.doll_3_kind),
)

/** The picture on the doll, and the one on its button in Hias. */
private val accessoryPictures = mapOf(
    "bow" to (R.drawable.acc_bow to R.drawable.icon_bow),
    "pearls" to (R.drawable.acc_pearls to R.drawable.icon_pearls),
    "sun_hat" to (R.drawable.acc_sun_hat to R.drawable.icon_sun_hat),
    "heart_earrings" to (R.drawable.acc_heart_earrings to R.drawable.icon_heart_earrings),
    "heart_glasses" to (R.drawable.acc_heart_glasses to R.drawable.icon_heart_glasses),
    "top_hat" to (R.drawable.acc_top_hat to R.drawable.icon_top_hat),
    "lace_collar" to (R.drawable.acc_lace_collar to R.drawable.icon_lace_collar),
    "fairy_wings" to (R.drawable.acc_fairy_wings to R.drawable.icon_fairy_wings),
    "magic_stars" to (R.drawable.acc_magic_stars to R.drawable.icon_magic_stars),
    "orchid" to (R.drawable.acc_orchid to R.drawable.icon_orchid),
    "heart_necklace" to (R.drawable.acc_heart_necklace to R.drawable.icon_heart_necklace),
    "star_earrings" to (R.drawable.acc_star_earrings to R.drawable.icon_star_earrings),
    "flower_crown" to (R.drawable.acc_flower_crown to R.drawable.icon_flower_crown),
    "grad_cap" to (R.drawable.acc_grad_cap to R.drawable.icon_grad_cap),
    "star_glasses" to (R.drawable.acc_star_glasses to R.drawable.icon_star_glasses),
    "gold_collar" to (R.drawable.acc_gold_collar to R.drawable.icon_gold_collar),
    "butterfly_wings" to (R.drawable.acc_butterfly_wings to R.drawable.icon_butterfly_wings),
    "ruby_necklace" to (R.drawable.acc_ruby_necklace to R.drawable.icon_ruby_necklace),
    "butterfly" to (R.drawable.acc_butterfly to R.drawable.icon_butterfly),
    "diamond_earrings" to (R.drawable.acc_diamond_earrings to R.drawable.icon_diamond_earrings),
    "tiara" to (R.drawable.acc_tiara to R.drawable.icon_tiara),
    "rainbow" to (R.drawable.acc_rainbow to R.drawable.icon_rainbow),
    "star_clip" to (R.drawable.acc_star_clip to R.drawable.icon_star_clip),
    "crown" to (R.drawable.acc_crown to R.drawable.icon_crown),
)

@Composable
fun AccessoryIcon(id: String, size: Dp, modifier: Modifier = Modifier) {
    val picture = accessoryPictures[id]?.second ?: return
    Image(painterResource(picture), contentDescription = Accessories.find(id)?.en, modifier = modifier.size(size))
}

/** Width over height of the pictures made by tools/doll/make_doll.py. */
const val DOLL_SHAPE = 204f / 230f

// The frames in make_doll.py: the doll is 204 x 230, an accessory 256 x 272 with the same bottom edge.
private const val DOLL_UNITS = 230f
private const val WIDE_UNITS = 272f
private const val WIDE_WIDTH = 256f
private const val WIDE_SHIFT = -4f   // the middle of the wide frame (120) from the middle of hers (124)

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
    val worn = look.worn.mapNotNull { Accessories.find(it) }.sortedBy { it.spot }
    // Hats and rainbows need room above her head, so she is drawn a little smaller.
    val tall = if (worn.any { it.spot == Spot.HEAD || it.spot == Spot.GLOW }) height * (DOLL_UNITS / WIDE_UNITS) else height
    Box(
        modifier.height(height).aspectRatio(DOLL_SHAPE).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 1f)
            rotationZ = sway * 1.5f
            translationY = -this.size.height * 0.1f * hop.value
        },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(Modifier.height(tall).aspectRatio(DOLL_SHAPE), contentAlignment = Alignment.BottomCenter) {
            worn.filter { it.spot <= Spot.BACK }.forEach { Worn(it, tall) }
            Image(painterResource(picture), contentDescription = null, modifier = Modifier.fillMaxSize())
            // The flower she starts with makes way for anything else in her hair.
            if (worn.none { it.spot == Spot.HAIR }) {
                Image(painterResource(R.drawable.doll_flower), contentDescription = null, modifier = Modifier.fillMaxSize())
            }
            worn.filter { it.spot > Spot.BACK }.forEach { Worn(it, tall) }
        }
    }
}

/** An accessory on a doll [tall] high. Its picture is wider and taller than hers, so it sticks out on purpose. */
@Composable
private fun BoxScope.Worn(item: Accessory, tall: Dp) {
    val picture = accessoryPictures[item.id]?.first ?: return
    val unit = tall / DOLL_UNITS
    Image(painterResource(picture), contentDescription = null, modifier = Modifier
        .align(Alignment.BottomCenter)
        .wrapContentSize(Alignment.BottomCenter, unbounded = true)
        .requiredSize(unit * WIDE_WIDTH, unit * WIDE_UNITS)
        .offset(x = unit * WIDE_SHIFT))
}
