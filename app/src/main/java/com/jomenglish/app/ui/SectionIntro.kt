package com.jomenglish.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jomenglish.app.audio.Fx
import com.jomenglish.app.audio.Speaker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The sections of a lesson, in order. Each has its own colour: [color] for its
 * overlay, title and progress (dark enough for white text), and the pale
 * [page] behind its pages. Neighbours are far apart on the colour wheel.
 */
internal enum class Step(val en: String, val ms: String, val icon: String, val color: Color, val page: Color) {
    LISTEN("Listen", "Dengar", "👂", Color(0xFF1F5FBF), Color(0xFFDDEBFF)),
    SOUND("Sound it out", "Bunyikan", "🔤", Color(0xFFB85000), Color(0xFFFFE6CC)),
    SAY("Say it", "Sebut", "🎤", Color(0xFFC2306F), Color(0xFFFFE0EC)),
    PLAY("Play", "Main", "🎮", Color(0xFF23804A), Color(0xFFDDF5E3)),
    GAME("Bonus game", "Permainan bonus", "🎈", Color(0xFF7B3FC4), Color(0xFFEDE2FC)),
    READ("Read together", "Baca bersama", "📖", Color(0xFF08757A), Color(0xFFD3F2F1)),
}

/** How long the overlay rests after the walk, so even a phone with no voice shows it. */
private const val REST_MS = 1300L
/** The longest it waits for a slow voice after that. */
private const val MAX_VOICE_MS = 3500L

/**
 * A full-screen "next section" moment. The new section's colour grows over the
 * page, the doll hops along the trail of [steps] to number [to], and the
 * section's name is said. It goes on by itself, or at a tap.
 *
 * [onCovered] is called once the old page is hidden, [onOpen] when the new page
 * should appear underneath, and [onGone] when the overlay has left.
 */
@Composable
internal fun SectionIntro(
    steps: List<Step>,
    to: Int,
    look: DollLook,
    speaker: Speaker,
    onCovered: () -> Unit,
    onOpen: () -> Unit,
    onGone: () -> Unit,
) {
    val step = steps[to]
    val covered by rememberUpdatedState(onCovered)
    val open by rememberUpdatedState(onOpen)
    val gone by rememberUpdatedState(onGone)
    // The first section has no page to cover, so the overlay is there at once.
    val grow = remember(to) { Animatable(if (to == 0) 1f else 0f) }
    val walk = remember(to) { Animatable(0f) }
    val leave = remember(to) { Animatable(0f) }
    var tapped by remember(to) { mutableStateOf(false) }
    var arrived by remember(to) { mutableStateOf(false) }

    LaunchedEffect(to) {
        speaker.cheer(Fx.NEXT, "${step.en}!")
        grow.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
        covered()
        walk.animateTo(1f, tween(1000, easing = LinearEasing))
        arrived = true
        withTimeoutOrNull(REST_MS) { snapshotFlow { tapped }.first { it } }
        withTimeoutOrNull(MAX_VOICE_MS) { snapshotFlow { tapped || !speaker.speaking }.first { it } }
        speaker.stop()
        open()
        leave.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        gone()
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = -size.height * leave.value }
            .drawWithContent {
                // The colour grows from the Next button.
                val from = Offset(size.width * 0.65f, size.height * 0.95f)
                val r = hypot(size.width, size.height) * grow.value
                clipPath(Path().apply { addOval(Rect(from, r)) }) {
                    drawRect(step.color)
                    val bubble = Color.White.copy(alpha = 0.09f)
                    drawCircle(bubble, size.width * 0.45f, Offset(size.width * 0.05f, size.height * 0.08f))
                    drawCircle(bubble, size.width * 0.3f, Offset(size.width * 0.98f, size.height * 0.3f))
                    drawCircle(bubble, size.width * 0.5f, Offset(size.width * 0.8f, size.height))
                    this@drawWithContent.drawContent()
                }
            }
            // Also keeps taps from reaching the page below.
            .clickable(interactionSource = null, indication = null) { tapped = true }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
    ) {
        val slot = maxWidth / steps.size
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(150.dp).popIn(arrived).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center) { Emoji(step.icon, 80) }
            Spacer(Modifier.height(16.dp))
            FittedLitText("${step.en}!", null, MaterialTheme.typography.displayLarge.copy(color = Color.White, fontSize = 46.sp))
            Text(step.ms, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))

            // The trail: the doll hops from the last section to this one.
            Box(Modifier.fillMaxWidth().height(slot * 1.6f)) {
                Doll(look, slot / DOLL_SHAPE, mood = if (arrived) Mood.HAPPY else Mood.IDLE, jump = if (arrived) 1 else 0,
                    modifier = Modifier.align(Alignment.BottomStart).graphicsLayer {
                        val hops = abs(sin(walk.value * 2 * PI)).toFloat()
                        translationX = slot.toPx() * (to - 1 + walk.value)
                        translationY = -slot.toPx() * 0.5f * hops
                    })
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                steps.forEachIndexed { i, s ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(slot * 0.8f).clip(CircleShape).background(when {
                                i < to || (i == to && arrived) -> Color.White
                                else -> Color.White.copy(alpha = 0.35f)
                            }).border(4.dp, if (i == to && arrived) JomColors.Yellow else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text(s.icon, fontSize = 20.sp) }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            // Always takes its room, so nothing moves when it appears.
            Box(Modifier.size(64.dp).graphicsLayer { alpha = if (arrived) 1f else 0f }.pulse()
                .clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Text("▶", fontSize = 28.sp, color = step.color)
            }
        }
    }
}
