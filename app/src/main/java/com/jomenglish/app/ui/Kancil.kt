package com.jomenglish.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jomenglish.app.data.Profile

enum class Mood { IDLE, HAPPY, KIND }

/** How the child's Sang Kancil looks now: 0 is the egg, 3 the king. */
data class KancilLook(val stage: Int, val hat: String) {
    constructor(p: Profile) : this(p.buddyStage, p.hat)
}

private val fur = Color(0xFFC07A3E)
private val darkFur = Color(0xFF8A5226)
private val cream = Color(0xFFFFEBD0)
private val pink = Color(0xFFF4A9A0)
private val dark = Color(0xFF3A2418)
private val shell = Color(0xFFFFF3DC)
private val spot = Color(0xFFE9C58F)

/**
 * Sang Kancil, drawn in code so it looks the same on every phone and hats sit
 * in the right place. It bobs gently, and jumps each time [jump] goes up.
 */
@Composable
fun Kancil(look: KancilLook, size: Dp, modifier: Modifier = Modifier, mood: Mood = Mood.IDLE, jump: Int = 0) {
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob",
    )
    val hop = remember { Animatable(0f) }
    LaunchedEffect(jump) {
        if (jump == 0) return@LaunchedEffect
        repeat(2) {
            hop.animateTo(1f, tween(160))
            hop.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 500f))
        }
    }
    val hat = look.hat.ifEmpty { if (look.stage == 3) "👑" else "" }
    Box(modifier.size(size).graphicsLayer {
        translationY = -this.size.height * (0.03f * bob + 0.2f * hop.value)
        rotationZ = (bob - 0.5f) * 4f
    }) {
        Canvas(Modifier.fillMaxSize()) {
            // Drawn on a 100 x 100 grid.
            scale(this.size.minDimension / 100f, pivot = Offset.Zero) {
                if (look.stage == 0) egg() else head()
                face(mood)
                if (look.stage >= 2) {
                    sparkle(Offset(10f, 78f), 8f)
                    sparkle(Offset(91f, 70f), 6f)
                }
            }
        }
        if (hat.isNotEmpty()) {
            val hatSize = with(LocalDensity.current) { (size * 0.34f).toSp() }
            Text(hat, fontSize = hatSize, lineHeight = hatSize,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = -size * 0.03f))
        }
    }
}

private fun DrawScope.oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))

private fun DrawScope.egg() {
    oval(spot, 50f, 60f, 35f, 39f)
    oval(shell, 50f, 60f, 32f, 36f)
    oval(spot, 33f, 42f, 5f, 4f)
    oval(spot, 67f, 38f, 4f, 3f)
    oval(spot, 56f, 88f, 6f, 3.5f)
}

private fun DrawScope.head() {
    for (side in listOf(-1f, 1f)) {
        val ear = Offset(50f + side * 33f, 40f)
        rotate(side * 50f, ear) {
            oval(darkFur, ear.x, ear.y, 10f, 19f)
            oval(pink, ear.x, ear.y + 2f, 5.5f, 13f)
        }
    }
    oval(fur, 50f, 58f, 32f, 34f)
    oval(darkFur, 50f, 34f, 9f, 9f)
    oval(cream, 50f, 76f, 21f, 16f)
}

private fun DrawScope.face(mood: Mood) {
    val line = Stroke(3.2f, cap = StrokeCap.Round)
    for (x in listOf(36f, 64f)) {
        if (mood == Mood.HAPPY) {
            drawArc(dark, 180f, 180f, false, Offset(x - 6f, 50f), Size(12f, 12f), style = line)
        } else {
            oval(dark, x, 55f, 6.5f, 7.5f)
            oval(Color.White, x + 2f, 52f, 2.4f, 2.6f)
        }
    }
    oval(pink.copy(alpha = 0.8f), 25f, 66f, 5f, 3.5f)
    oval(pink.copy(alpha = 0.8f), 75f, 66f, 5f, 3.5f)
    oval(dark, 50f, 68f, 5f, 3.6f)
    if (mood == Mood.HAPPY) {
        val mouth = Path().apply {
            arcTo(Rect(41f, 66f, 59f, 88f), 0f, 180f, true)
            close()
        }
        drawPath(mouth, Color(0xFFB23A3A))
    } else {
        drawArc(dark, 20f, 140f, false, Offset(43f, 70f), Size(14f, 10f), style = Stroke(2.4f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.sparkle(at: Offset, r: Float) {
    val star = Path().apply {
        moveTo(at.x, at.y - r)
        quadraticTo(at.x, at.y, at.x + r, at.y)
        quadraticTo(at.x, at.y, at.x, at.y + r)
        quadraticTo(at.x, at.y, at.x - r, at.y)
        quadraticTo(at.x, at.y, at.x, at.y - r)
    }
    drawPath(star, JomColors.Yellow)
}
