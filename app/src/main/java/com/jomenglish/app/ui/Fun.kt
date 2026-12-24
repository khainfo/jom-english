package com.jomenglish.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.jomenglish.app.audio.Fx
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.Praise
import com.jomenglish.app.data.PraiseLine
import com.jomenglish.app.data.PraisePicker
import kotlin.random.Random

/**
 * Everything that happens when a child answers: a sound, a spoken line of
 * praise (a different one each time), confetti, and the helper's reaction (the
 * doll in lessons, Sang Kancil at the end of a lesson or game).
 */
class Cheer(
    private val speaker: Speaker,
    private val picker: PraisePicker,
    val look: KancilLook,
    val showMalay: Boolean,
) {
    /** What the helper says now, or null when it is only watching. */
    var line by mutableStateOf<PraiseLine?>(null)
        private set
    var mood by mutableStateOf(Mood.IDLE)
        private set
    /** Goes up to make the helper jump. */
    var jump by mutableIntStateOf(0)
        private set
    /** Goes up to throw confetti. */
    var burst by mutableIntStateOf(0)
        private set
    /** Right answers in a row. A miss starts it again, with no fuss. */
    var streak by mutableIntStateOf(0)
        private set

    /**
     * A right answer. [answer] is said after the praise, in its recorded clip
     * if it has one and [recorded] is true.
     */
    fun correct(answer: String = "", listening: Boolean = false, fx: Fx = Fx.CORRECT, recorded: Boolean = true) {
        streak++
        show(Praise.streak(streak) ?: picker.next(Praise.correct, listening), Mood.HAPPY)
        burst++
        // Each right answer in a row sounds a little higher.
        speaker.cheer(fx, line!!.en, if (fx == Fx.CORRECT) 1f + 0.06f * minOf(streak - 1, 5) else 1f,
            word = answer, recorded = recorded)
    }

    /** A miss. [answer] is the right answer; [tipMs] a short reason to show in Malay. */
    fun missed(answer: String, tipMs: String? = null, recorded: Boolean = true) {
        streak = 0
        val said = picker.next(Praise.nearly)
        show(if (tipMs == null) said else said.copy(ms = "💡 $tipMs"), Mood.KIND)
        speaker.cheer(Fx.WRONG, said.en, word = answer, recorded = recorded)
    }

    /**
     * The child spoke: 3 stars is understood, 2 is close, 1 is a good try.
     * After 1 or 2, [answer] is said again as a model, and [tipMs] says in
     * Malay what to listen for.
     */
    fun spoke(stars: Int, answer: String = "", tipMs: String? = null) {
        if (stars == 3) return correct()
        val said = picker.next(if (stars < 2) Praise.tryAgain else if (tipMs != null) Praise.almost else Praise.speaking)
        show(if (tipMs == null) said else said.copy(ms = "💡 $tipMs"), if (stars == 2) Mood.HAPPY else Mood.KIND)
        when {
            stars == 2 -> speaker.cheer(Fx.CORRECT, said.en, word = answer)
            answer.isEmpty() -> speaker.say(said.en)
            else -> speaker.say(said.en) { speaker.sayWord(answer) }
        }
    }

    /** The end of a lesson or game. */
    fun finished(name: String = "") {
        val said = picker.next(Praise.finished)
        show(said, Mood.HAPPY)
        burst++
        speaker.cheer(Fx.FANFARE, if (name.isEmpty()) said.en else "$name! ${said.en}")
    }

    /** Confetti and a jump only, with the sound [fx] and [text] to say. */
    fun surprise(fx: Fx, text: String) {
        mood = Mood.HAPPY
        jump++
        burst++
        speaker.cheer(fx, text)
    }

    /** Back to watching, for a new question. */
    fun clear() {
        line = null
        mood = Mood.IDLE
    }

    private fun show(said: PraiseLine, newMood: Mood) {
        line = said
        mood = newMood
        if (newMood == Mood.HAPPY) jump++
    }
}

/** The doll at the bottom of a page, with a speech bubble once the child has answered. */
@Composable
fun CheerBar(cheer: Cheer, modifier: Modifier = Modifier, waiting: String? = null) {
    val line = cheer.line
    Row(modifier.fillMaxWidth().heightIn(min = 76.dp).padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        // Small phones have no height to spare on these pages.
        Doll(if (LocalConfiguration.current.screenHeightDp < 680) 68.dp else 96.dp, mood = cheer.mood, jump = cheer.jump)
        Spacer(Modifier.width(10.dp))
        if (line != null || waiting != null) {
            val shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
            Column(
                Modifier
                    .weight(1f)
                    .popIn(line ?: waiting!!)
                    .clip(shape)
                    .background(when {
                        line == null -> Color.White
                        cheer.mood == Mood.HAPPY -> JomColors.Yellow
                        else -> JomColors.Soft
                    })
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                if (line == null) {
                    Text(waiting!!, style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text(line.en, style = MaterialTheme.typography.titleLarge)
                    if (cheer.showMalay || line.ms.startsWith("💡")) {
                        Text(line.ms, style = MaterialTheme.typography.bodyMedium, color = JomColors.DeepBlue)
                    }
                }
            }
        }
        if (cheer.streak >= 2) {
            Spacer(Modifier.width(8.dp))
            Text("🔥${cheer.streak}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.popIn(cheer.streak))
        }
    }
}

private class Bit(random: Random) {
    val x = random.nextFloat()
    val drift = random.nextFloat() - 0.5f
    val delay = random.nextFloat() * 0.25f
    val speed = 0.8f + random.nextFloat() * 0.6f
    val spin = random.nextFloat() * 720f - 360f
    val size = 7f + random.nextFloat() * 7f
    val round = random.nextInt(3) == 0
    val color = confettiColors[random.nextInt(confettiColors.size)]
}

private val confettiColors = listOf(
    JomColors.Yellow, JomColors.Red, JomColors.Blue, JomColors.Green, Color(0xFFFF8AC4), Color(0xFF9B6BDF),
)

/** Confetti over the whole page each time [burst] goes up. Touches go through it. */
@Composable
fun Confetti(burst: Int, pieces: Int = 36) {
    if (burst == 0) return
    val bits = remember(burst) { List(pieces) { Bit(Random) } }
    val time = remember(burst) { Animatable(0f) }
    LaunchedEffect(burst) { time.animateTo(1f, tween(1700, easing = LinearEasing)) }
    Canvas(Modifier.fillMaxSize()) {
        val now = time.value
        if (now >= 1f) return@Canvas
        bits.forEach { b ->
            val t = (now - b.delay) / (1f - b.delay) * b.speed
            if (t <= 0f) return@forEach
            val at = Offset((b.x + b.drift * 0.3f * t) * size.width, (t * 1.05f - 0.05f) * size.height)
            val side = b.size * density
            val color = b.color.copy(alpha = ((1f - now) * 4f).coerceIn(0f, 1f))
            if (b.round) drawCircle(color, side / 2, at)
            else rotate(b.spin * t, at) {
                drawRect(color, at - Offset(side / 2, side / 4), Size(side, side / 2))
            }
        }
    }
}

/** Grows from small with a little bounce, each time [key] changes. */
fun Modifier.popIn(key: Any): Modifier = composed {
    val scale = remember(key) { Animatable(0.6f) }
    LaunchedEffect(key) { scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 400f)) }
    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}

/** A picture that squashes and springs back when tapped. */
fun Modifier.bouncyClick(onClick: () -> Unit): Modifier = composed {
    var taps by remember { mutableIntStateOf(0) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        scale.snapTo(0.8f)
        scale.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = 400f))
    }
    graphicsLayer { scaleX = scale.value; scaleY = scale.value }
        .clickable(interactionSource = null, indication = null) { taps++; onClick() }
}

/** The right answer bounces; a wrong one shakes its head. Null does nothing. */
fun Modifier.answerMotion(right: Boolean?): Modifier = composed {
    val move = remember { Animatable(0f) }
    LaunchedEffect(right) {
        if (right == null) return@LaunchedEffect move.snapTo(0f)
        move.snapTo(1f)
        move.animateTo(0f, spring(dampingRatio = 0.2f, stiffness = 350f))
    }
    graphicsLayer {
        if (right == true) {
            scaleX = 1f + 0.14f * move.value
            scaleY = scaleX
        } else {
            translationX = 10.dp.toPx() * move.value
        }
    }
}

/** Slowly grows and shrinks, to say "tap me". */
fun Modifier.pulse(on: Boolean = true): Modifier = if (!on) this else composed {
    val scale by rememberInfiniteTransition(label = "pulse").animateFloat(
        0.94f, 1.08f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "pulse",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/** [content] with confetti above it. */
@Composable
fun WithConfetti(cheer: Cheer, pieces: Int = 36, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        content()
        Confetti(cheer.burst, pieces)
    }
}
