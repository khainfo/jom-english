package com.jomenglish.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jomenglish.app.AppState
import com.jomenglish.app.Screen
import com.jomenglish.app.audio.Fx
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Accessories
import com.jomenglish.app.data.Buddy
import com.jomenglish.app.data.GameBuilder
import com.jomenglish.app.data.MiniGame
import com.jomenglish.app.data.Profile
import com.jomenglish.app.data.Word
import kotlinx.coroutines.delay

/** Pairs in the memory game: fewer for the youngest. */
fun memoryPairs(band: Band) = if (band == Band.TUNAS) 3 else 4

/** Waits until the voice has finished, so a new word never cuts off the praise. */
private suspend fun waitForVoice(speaker: Speaker) {
    delay(1300)
    var waited = 0
    while (speaker.speaking && waited < 6000) {
        delay(100)
        waited += 100
    }
}

// ---------- Balloon pop ----------

private val balloonColors = listOf(JomColors.Red, JomColors.Blue, JomColors.Green, Color(0xFF9B6BDF))

/** Hear a word, pop the balloon with its picture. No timer, and a wrong tap just says that word. */
@Composable
fun ColumnScope.BalloonGame(words: List<Word>, speaker: Speaker, cheer: Cheer, onFinished: () -> Unit) {
    val rounds = remember(words) { GameBuilder.balloons(words) }
    var round by remember(words) { mutableIntStateOf(0) }
    var popped by remember(words) { mutableStateOf(false) }
    val current = rounds[round]

    LaunchedEffect(round, words) {
        cheer.clear()
        speaker.sayWord(current.target.en)
    }
    LaunchedEffect(popped, words) {
        if (!popped) return@LaunchedEffect
        waitForVoice(speaker)
        if (round < rounds.lastIndex) {
            round++
            popped = false
        } else {
            onFinished()
        }
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        rounds.indices.forEach { i -> Text(if (i < round || (i == round && popped)) "🎈" else "⚪", fontSize = 18.sp) }
    }
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
        val lane = maxWidth / GameBuilder.BALLOONS
        val travel = (maxHeight - BALLOON_HEIGHT).coerceAtLeast(0.dp)
        current.options.forEachIndexed { i, word ->
            key(round, i) {
                Balloon(word, balloonColors[(i + round) % balloonColors.size], lane, travel, i,
                    popped = popped && word == current.target) {
                    if (popped) return@Balloon
                    if (word == current.target) {
                        popped = true
                        cheer.correct("${word.en}.", listening = true, fx = Fx.POP)
                    } else {
                        cheer.missed("That is ${word.en}. Find ${current.target.en}.")
                    }
                }
            }
        }
        if (popped) {
            Column(Modifier.align(Alignment.Center).popIn(round).clip(RoundedCornerShape(24.dp))
                .background(Color.White).padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Emoji(current.target.pic, 64)
                Text(current.target.en, style = MaterialTheme.typography.headlineLarge)
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        CheerBar(cheer, Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        RoundIconButton("🔊") { if (!popped) speaker.sayWord(current.target.en) }
    }
}

private val BALLOON_HEIGHT = 132.dp

/** A balloon that floats up and down its own lane, always on screen. */
@Composable
private fun Balloon(word: Word, color: Color, lane: Dp, travel: Dp, index: Int, popped: Boolean, onTap: () -> Unit) {
    val time = 4200 + index * 650
    val y by rememberInfiniteTransition(label = "float").animateFloat(
        1f, 0f,
        infiniteRepeatable(tween(time, easing = LinearEasing), RepeatMode.Reverse,
            StartOffset(time * index / 3, StartOffsetType.FastForward)),
        label = "float",
    )
    if (popped) return
    Box(
        Modifier
            .offset { IntOffset((lane * index).roundToPx(), (travel * y).roundToPx()) }
            .size(lane, BALLOON_HEIGHT)
            .clickable(interactionSource = null, indication = null, onClick = onTap),
        contentAlignment = Alignment.TopCenter,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width * 0.94f
            val h = 96.dp.toPx()
            val left = (size.width - w) / 2
            val mid = size.width / 2
            drawLine(Color.Gray, Offset(mid, h), Offset(mid + 4.dp.toPx(), size.height), 2.dp.toPx())
            drawPath(Path().apply {
                moveTo(mid, h - 4.dp.toPx())
                lineTo(mid - 7.dp.toPx(), h + 6.dp.toPx())
                lineTo(mid + 7.dp.toPx(), h + 6.dp.toPx())
                close()
            }, color)
            drawOval(color, Offset(left, 0f), Size(w, h))
            drawOval(Color.White.copy(alpha = 0.45f), Offset(left + w * 0.16f, h * 0.1f), Size(w * 0.18f, h * 0.16f))
        }
        Box(Modifier.padding(top = 20.dp).size(lane * 0.7f).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center) { FittedPic(word.pic, lane * 0.7f) }
    }
}

// ---------- Memory cards ----------

/** Match each picture with its word. Every card says its word when it is turned over. */
@Composable
fun ColumnScope.MemoryGame(words: List<Word>, pairs: Int, speaker: Speaker, cheer: Cheer, onFinished: () -> Unit) {
    val cards = remember(words) { GameBuilder.memory(words, pairs) }
    var open by remember(words) { mutableStateOf(listOf<Int>()) }
    var matched by remember(words) { mutableStateOf(setOf<String>()) }
    val found = matched.size * 2 == cards.size

    LaunchedEffect(words) { cheer.clear() }
    // Two different cards turn back by themselves.
    LaunchedEffect(open) {
        if (open.size == 2) {
            delay(1800)
            open = emptyList()
        }
    }
    LaunchedEffect(found) {
        if (found) {
            waitForVoice(speaker)
            onFinished()
        }
    }

    fun tap(i: Int) {
        val card = cards[i]
        if (i in open || card.word.id in matched) return
        val first = open.singleOrNull()
        if (first != null && cards[first].word.id == card.word.id) {
            open = emptyList()
            matched = matched + card.word.id
            cheer.correct("${card.word.en}.")
        } else {
            open = if (first == null) listOf(i) else listOf(first, i)
            cheer.clear()
            speaker.sfx.play(Fx.FLIP)
            speaker.sayWord(card.word.en)
        }
    }

    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        val columns = if (cards.size <= 6) 3 else 4
        val rows = (cards.size + columns - 1) / columns
        val gap = 10.dp
        val width = (maxWidth - gap * (columns - 1)) / columns
        val height = minOf((maxHeight - gap * (rows - 1)) / rows, width * 1.35f)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            cards.indices.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { i ->
                        val card = cards[i]
                        FlipCard(up = i in open || card.word.id in matched, done = card.word.id in matched,
                            width = width, height = height, onTap = { tap(i) }) {
                            if (card.isPicture) {
                                FittedPic(card.word.pic, width * 0.95f)
                            } else {
                                FittedLitText(card.word.en, null, MaterialTheme.typography.headlineMedium,
                                    Modifier.width(width - 14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
    CheerBar(cheer)
}

@Composable
private fun FlipCard(up: Boolean, done: Boolean, width: Dp, height: Dp, onTap: () -> Unit, face: @Composable () -> Unit) {
    val turn by animateFloatAsState(if (up) 180f else 0f, tween(300), label = "flip")
    val shape = RoundedCornerShape(18.dp)
    val showFace = turn > 90f
    Box(
        Modifier
            .answerMotion(if (done) true else null)
            .size(width, height)
            .graphicsLayer { rotationY = turn; cameraDistance = 12f * density }
            .clip(shape)
            .background(if (!showFace) JomColors.Blue else if (done) JomColors.Soft else Color.White)
            .border(4.dp, if (done) JomColors.Green else if (showFace) JomColors.Yellow else Color.White, shape)
            .clickable(onClick = onTap),
        contentAlignment = Alignment.Center,
    ) {
        // The face is mirrored back, because the card has turned around.
        if (showFace) Box(Modifier.graphicsLayer { rotationY = 180f }) { face() }
        else Text("?", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// ---------- Games from the map ----------

@Composable
fun GamesScreen(app: AppState, speaker: Speaker) {
    val p = app.current ?: return
    val cheer = remember { Cheer(speaker, app.praise, DollLook(p), p.malayHelper) }
    var game by remember { mutableStateOf<MiniGame?>(null) }
    var words by remember { mutableStateOf(emptyList<Word>()) }
    var finished by remember { mutableStateOf(false) }

    fun start(which: MiniGame) {
        words = GameBuilder.learnedWords(p)
        finished = false
        game = which
    }

    fun leave() {
        speaker.stop()
        app.screen = if (app.overDailyCap()) Screen.TimeUp else Screen.Map
    }

    WithConfetti(cheer) {
        Page {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✕", fontSize = 28.sp, modifier = Modifier.clip(CircleShape).clickable { leave() }.padding(8.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(when (game) {
                        null -> "Games"
                        MiniGame.BALLOONS -> "Listen and pop!"
                        MiniGame.MEMORY -> "Find the pairs!"
                    }, style = MaterialTheme.typography.titleLarge)
                    Text(when (game) {
                        null -> "Permainan dengan perkataan yang kamu sudah belajar"
                        MiniGame.BALLOONS -> "Dengar dan letupkan belon yang betul!"
                        MiniGame.MEMORY -> "Cari gambar dan perkataan yang sama!"
                    }, style = MaterialTheme.typography.bodyMedium, color = JomColors.Blue)
                }
            }
            Spacer(Modifier.height(12.dp))
            when {
                game == null -> {
                    GameTile("🎈", "Balloon pop", "Letupkan belon") { start(MiniGame.BALLOONS) }
                    Spacer(Modifier.height(14.dp))
                    GameTile("🃏", "Memory cards", "Kad ingatan") { start(MiniGame.MEMORY) }
                    Spacer(Modifier.weight(1f))
                    CheerBar(cheer, waiting = "Pilih satu permainan!")
                }
                finished -> {
                    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Doll(cheer.look, 160.dp, mood = Mood.HAPPY, jump = cheer.jump)
                        Text(cheer.line?.en.orEmpty(), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        Text(cheer.line?.ms.orEmpty(), style = MaterialTheme.typography.bodyLarge,
                            color = JomColors.Blue, textAlign = TextAlign.Center)
                    }
                    if (!app.overDailyCap()) {
                        BigButton("Main lagi (Play again)") { start(game!!) }
                        Spacer(Modifier.height(10.dp))
                    }
                    BigButton("Ke peta (Map)", color = JomColors.Blue) { leave() }
                }
                game == MiniGame.BALLOONS -> BalloonGame(words, speaker, cheer) { finished = true; cheer.finished(p.name) }
                else -> MemoryGame(words, memoryPairs(p.band), speaker, cheer) { finished = true; cheer.finished(p.name) }
            }
        }
    }
}

@Composable
private fun GameTile(pic: String, en: String, ms: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).clickable(onClick = onClick).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Emoji(pic, 56, Modifier.pulse())
        Spacer(Modifier.width(16.dp))
        Column {
            Text(en, style = MaterialTheme.typography.headlineMedium)
            Text(ms, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
        }
    }
}

// ---------- Dressing up the doll ----------

@Composable
fun DressUpScreen(app: AppState, speaker: Speaker) {
    val p: Profile = app.current ?: return
    var jump by remember { mutableIntStateOf(0) }
    val compact = LocalConfiguration.current.screenHeightDp < 680
    val have = Accessories.all.count { p.canWear(it) }
    Page {
        Text("Hias anak patung", style = MaterialTheme.typography.headlineMedium)
        Text("Dress up! Pakai banyak sekali gus. Kumpul ⭐ untuk hiasan baharu.", style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("⭐ ${p.stars}   🎁 $have/${Accessories.all.size}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (p.worn.isNotEmpty()) {
                Text("Tanggal semua", style = MaterialTheme.typography.bodyMedium, color = JomColors.Blue, modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { app.update { it.copy(worn = emptySet()) }; speaker.sfx.play(Fx.POP) }
                    .padding(12.dp))
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp), contentAlignment = Alignment.Center) {
            Doll(DollLook(p), if (compact) 150.dp else 230.dp, mood = if (jump > 0) Mood.HAPPY else Mood.IDLE, jump = jump)
        }
        LazyVerticalGrid(GridCells.Fixed(4), Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // What the child has comes first, then the next ones to earn.
            items(Accessories.all.sortedBy { !p.canWear(it) }, key = { it.id }) { item ->
                val open = p.canWear(item)
                val on = item.id in p.worn
                val shape = RoundedCornerShape(18.dp)
                Column(
                    Modifier
                        .height(80.dp)
                        .clip(shape)
                        .background(if (open) Color.White else JomColors.Soft)
                        .border(4.dp, if (on) JomColors.Green else Color.Transparent, shape)
                        .clickable(enabled = open) {
                            app.update { if (on) it.takeOff(item) else it.wear(item) }
                            speaker.sfx.play(Fx.POP)
                            if (!on) {
                                jump++
                                speaker.say("${item.en}!")
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (open) {
                        AccessoryIcon(item.id, 58.dp)
                    } else {
                        AccessoryIcon(item.id, 42.dp, Modifier.graphicsLayer { alpha = 0.4f })
                        Text(if (item == Accessories.crown) "🔒 Puteri" else "🔒 ⭐ ${item.stars}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        if (p.canWear(Accessories.crown)) {
            Spacer(Modifier.height(8.dp))
        } else {
            Text("👑 Belajar ${Buddy.CROWN_WORDS} perkataan untuk jadi puteri.", style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 6.dp))
        }
        BigButton("Kembali ke peta (Map)") { speaker.stop(); app.screen = Screen.Map }
    }
}
