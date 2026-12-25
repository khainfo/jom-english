package com.jomenglish.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.jomenglish.app.AppState
import com.jomenglish.app.Screen
import com.jomenglish.app.audio.Heard
import com.jomenglish.app.audio.Highlight
import com.jomenglish.app.audio.Listener
import com.jomenglish.app.audio.SayCoach
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.BlendWord
import com.jomenglish.app.data.GameBuilder
import com.jomenglish.app.data.Lesson
import com.jomenglish.app.data.LetterSound
import com.jomenglish.app.data.MiniGame
import com.jomenglish.app.data.Phones
import com.jomenglish.app.data.PlayBuilder
import com.jomenglish.app.data.PlayItem
import com.jomenglish.app.data.Review
import com.jomenglish.app.data.SayItScore
import com.jomenglish.app.data.lessonStars
import com.jomenglish.app.ui.story.STORY_PICTURE_RATIO
import com.jomenglish.app.ui.story.Scenes
import com.jomenglish.app.ui.story.StoryPicture
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The colour of the section on screen, for its progress bar. */
private val LocalStepColor = compositionLocalOf { JomColors.Green }

/** Shared helper state for the Malay instruction toggle. */
private class Helper(val always: Boolean, val speaker: Speaker, val cheer: Cheer, val canSkip: Boolean) {
    var shown by mutableStateOf(false)

    /** Something was skipped, so this lesson is only a look around and is not recorded. */
    var skipped = false
}

@Composable
fun SessionScreen(app: AppState, lessonId: String?, speaker: Speaker, listener: Listener, coach: SayCoach) {
    val profile = app.current ?: return
    val lesson = remember(lessonId) { lessonId?.let { com.jomenglish.app.data.Content.lesson(it) } }
    val steps = if (lesson == null) listOf(Step.PLAY) else Step.entries
    var stepIndex by remember { mutableIntStateOf(0) }
    // True when the child came back from the next step, so it opens on its last page.
    var cameBack by remember { mutableStateOf(false) }
    // The section being introduced by the overlay, or null. A review has only one, so no overlay.
    var intro by remember { mutableStateOf(if (steps.size > 1) 0 else null) }
    // False while the overlay hides the page, so its first word waits until it can be seen.
    var pageOpen by remember { mutableStateOf(intro == null) }
    val helper = remember {
        Helper(profile.malayHelper, speaker, Cheer(speaker, app.praise, DollLook(profile), profile.malayHelper),
            canSkip = profile.skipButtons)
    }
    val playItems = remember(lessonId) {
        val due = Review.due(profile.cards, app.today())
        if (lesson != null) PlayBuilder.forLesson(lesson, due) else PlayBuilder.review(due)
    }
    val results = remember { mutableStateMapOf<String, Boolean>() }
    var correct by remember { mutableIntStateOf(0) }
    // Play answers by item index. Kept here so going Back never scores an item twice.
    val playAnswers = remember(lessonId) { mutableStateMapOf<Int, Int>() }
    val context = LocalContext.current
    // The furthest section reached. Going back to it is not skipping.
    var furthest by remember { mutableIntStateOf(0) }

    fun next() {
        speaker.stop()
        helper.cheer.clear()
        cameBack = false
        if (stepIndex < steps.lastIndex) {
            intro = stepIndex + 1
            furthest = maxOf(furthest, stepIndex + 1)
        } else if (helper.skipped) {
            Toast.makeText(context, "Ada bahagian yang dilangkau, jadi pelajaran ini tidak dikira.", Toast.LENGTH_LONG).show()
            app.screen = Screen.Map
        } else app.finishSession(lessonId, lessonStars(correct, playItems.size), results.toMap())
    }

    fun back() {
        speaker.stop()
        helper.cheer.clear()
        cameBack = true
        stepIndex--
    }
    val onBack: (() -> Unit)? = if (stepIndex > 0) ::back else null

    /** Straight to section [to], with no overlay. Only with the parent's skip buttons. */
    fun jump(to: Int) {
        if (to == stepIndex) return
        speaker.stop()
        listener.cancel()
        helper.cheer.clear()
        cameBack = false
        // Any child may leave the bonus game early, so that alone is not skipping.
        val leavesGame = steps[stepIndex] == Step.GAME && to == stepIndex + 1
        if (to > furthest && !leavesGame) helper.skipped = true
        furthest = maxOf(furthest, to)
        stepIndex = to
    }

    val step = steps[stepIndex]
    val pageColor by animateColorAsState(step.page, tween(400), label = "page")

    WithConfetti(helper.cheer) { Page(color = pageColor) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✕", fontSize = 28.sp, modifier = Modifier
                .clip(CircleShape)
                .clickable { speaker.stop(); app.screen = Screen.Map }
                .padding(8.dp))
            Spacer(Modifier.width(8.dp))
            steps.forEachIndexed { i, s ->
                Column(Modifier.weight(1f)
                    .then(if (helper.canSkip) Modifier.clip(RoundedCornerShape(8.dp)).clickable { jump(i) } else Modifier),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.icon, fontSize = 22.sp)
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .fillMaxWidth(0.8f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (i <= stepIndex) s.color else Color.White),
                    )
                }
            }
            if (helper.canSkip && steps.size > 1) {
                val last = stepIndex == steps.lastIndex
                Spacer(Modifier.width(8.dp))
                Text("⏭", fontSize = 28.sp, modifier = Modifier
                    .graphicsLayer { alpha = if (last) 0.3f else 1f }
                    .clip(CircleShape)
                    .clickable(enabled = !last) { jump(stepIndex + 1) }
                    .padding(8.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("${step.en} · ${step.ms}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
            color = Color.White, modifier = Modifier
                .popIn(step)
                .clip(RoundedCornerShape(12.dp))
                .background(step.color)
                .padding(horizontal = 12.dp, vertical = 2.dp))
        Spacer(Modifier.height(4.dp))
        if (pageOpen) CompositionLocalProvider(LocalStepColor provides step.color) { Column(Modifier.weight(1f)) {
            when (step) {
                Step.LISTEN -> ListenStep(lesson!!, profile.band, helper, cameBack, onBack, ::next)
                Step.SOUND -> SoundStep(lesson!!, app, coach, helper, cameBack, onBack, ::next)
                Step.SAY -> SayStep(lesson!!, helper, listener, coach, cameBack, onBack, ::next)
                Step.PLAY -> PlayStep(playItems, profile.band, helper, playAnswers, cameBack, onBack, onAnswer = { id, ok ->
                    if (ok) correct++
                    if (id != null) results[id] = (results[id] ?: true) && ok
                }, onDone = ::next)
                Step.GAME -> GameStep(lesson!!, profile.band, helper, onBack, ::next)
                Step.READ -> ReadStep(lesson!!, helper, onBack, ::next)
            }
        } }
    } }
    intro?.let { to ->
        SectionIntro(steps, to, helper.cheer.look, speaker,
            onCovered = { pageOpen = false; stepIndex = to },
            onOpen = { pageOpen = true },
            onGone = { intro = null })
    }
}

@Composable
private fun HelperInstruction(helper: Helper, en: String, ms: String) {
    Instruction(en, ms, helper.always, helper.shown) {
        helper.shown = !helper.shown
        if (helper.shown) helper.speaker.sayMalay(ms)
    }
    Spacer(Modifier.height(12.dp))
}

/**
 * Back and Next for page [index] of a step. Back on the first page goes to the
 * step before ([onStepBack]). Both stop the audio, so no sound carries over.
 * Next waits for an answer unless [nextEnabled], but a parent can turn on skipping.
 */
@Composable
private fun StepNav(
    helper: Helper,
    index: Int,
    total: Int,
    onStepBack: (() -> Unit)?,
    onDone: () -> Unit,
    nextEnabled: Boolean = true,
    label: String = if (index < total - 1) "Next ▶" else "Done ✔",
    goTo: (Int) -> Unit,
) {
    val back: (() -> Unit)? = if (index > 0) ({ goTo(index - 1) }) else onStepBack
    val skips = helper.canSkip && !nextEnabled
    NavButtons(
        next = if (skips) "Skip ▶" else label,
        onBack = back?.let { { helper.speaker.stop(); it() } },
        nextEnabled = nextEnabled || skips,
    ) {
        if (skips) helper.skipped = true
        helper.speaker.stop()
        if (index < total - 1) goTo(index + 1) else onDone()
    }
}

/** A lesson word that lights up while it is heard. */
@Composable
private fun SpokenWord(word: String, speaker: Speaker, style: TextStyle, modifier: Modifier = Modifier) =
    FittedLitText(word, speaker.highlight?.takeIf { it.text == word }?.range, style, modifier)

@Composable
private fun Counter(index: Int, total: Int) {
    LinearProgressIndicator(
        progress = { (index + 1f) / total },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
        color = LocalStepColor.current,
        trackColor = Color.White,
        drawStopIndicator = {},
    )
    Spacer(Modifier.height(12.dp))
}

// ---------- 1. Listen ----------

@Composable
private fun ColumnScope.ListenStep(
    lesson: Lesson, band: Band, helper: Helper, fromEnd: Boolean, onBack: (() -> Unit)?, onDone: () -> Unit,
) {
    var i by remember { mutableIntStateOf(if (fromEnd) lesson.words.lastIndex else 0) }
    val word = lesson.words[i]
    LaunchedEffect(i) { helper.speaker.sayWord(word.en) }
    HelperInstruction(helper, "Listen and look.", "Dengar dan lihat gambar.")
    Counter(i, lesson.words.size)
    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        // Small phones need the room for the sound button.
        RowEmoji(word.pic, if (LocalConfiguration.current.screenHeightDp < 680) 92 else 120, Modifier.popIn(i).bouncyClick { helper.speaker.sayWord(word.en) })
        SpokenWord(word.en, helper.speaker, MaterialTheme.typography.displayLarge)
        if (helper.always || helper.shown || band == Band.TUNAS) {
            Text(word.ms, style = MaterialTheme.typography.titleLarge, color = JomColors.Blue)
        }
        if (word.cognate) {
            Text("Hampir sama dengan Bahasa Melayu! 🎉", style = MaterialTheme.typography.bodyMedium, color = JomColors.Green)
        }
        Spacer(Modifier.height(16.dp))
        RoundIconButton("🔊") { helper.speaker.sayWord(word.en) }
    }
    StepNav(helper, i, lesson.words.size, onBack, onDone) { i = it }
}

// ---------- 2. Sound it out (phonics) ----------

private sealed class SoundPage {
    data class Letter(val sound: LetterSound) : SoundPage()
    data class Blend(val word: BlendWord) : SoundPage()
    data class Tricky(val words: List<String>) : SoundPage()
}

@Composable
private fun ColumnScope.SoundStep(
    lesson: Lesson, app: AppState, coach: SayCoach, helper: Helper, fromEnd: Boolean, onBack: (() -> Unit)?, onDone: () -> Unit,
) {
    val pages = remember(lesson.id) {
        lesson.phonics.sounds.map { SoundPage.Letter(it) } +
            BlendWord.of(lesson.phonics, com.jomenglish.app.data.Content.soundsByKey).take(4).map { SoundPage.Blend(it) } +
            SoundPage.Tricky(lesson.phonics.trickyWords)
    }
    var i by remember { mutableIntStateOf(if (fromEnd) pages.lastIndex else 0) }
    val sp = helper.speaker
    val say = remember(i) { SayItState() }
    val compact = LocalConfiguration.current.screenHeightDp < 680
    // Under 600 dp high (older phones), the page is packed closer so the 🎤 button still fits.
    val tight = LocalConfiguration.current.screenHeightDp < 600
    LaunchedEffect(i) { helper.cheer.clear() }

    when (val page = pages[i]) {
        is SoundPage.Letter -> {
            val letter = page.sound.letter
            val example = page.sound.exampleWord
            val target = remember(page) { Phones.forLetter(page.sound) }
            val soundLit = sp.highlight?.text == letter
            LaunchedEffect(i) { sp.playSound(page.sound) }
            if (letter.length == 1) {
                HelperInstruction(helper, "This letter makes a sound. Tap it!",
                    "Huruf ini ada bunyi. Belajar bunyinya, bukan namanya. Sentuh huruf!")
            } else {
                HelperInstruction(helper, "These letters make one sound together. Tap them!",
                    "Huruf-huruf ini bergabung menjadi satu bunyi. Sentuh untuk dengar!")
            }
            Counter(i, pages.size)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                val letterTile = @Composable {
                    LetterTile(letter, soundLit, if (tight) 88.dp else if (compact) 124.dp else 180.dp,
                        (if (letter.length == 1) 120 else 96).let { if (tight) it / 2 else if (compact) it * 2 / 3 else it }.sp, if (tight) 22.dp else 36.dp,
                        said = say.rating?.missed?.isEmpty()) { sp.playSound(page.sound) }
                }
                val exampleWord = @Composable {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { sp.sayWord(example) }) {
                        Emoji(page.sound.examplePic, 48)
                        Spacer(Modifier.width(8.dp))
                        // The letter is coloured inside its example word ("sun", "box"),
                        // and lights up with the tile; the whole word lights when it is read.
                        val at = example.indexOf(letter)
                        val wordLit = sp.highlight?.text == example
                        Text(buildAnnotatedString {
                            append(example)
                            if (wordLit) addStyle(SpanStyle(background = JomColors.Yellow), 0, example.length)
                            if (at >= 0) {
                                addStyle(SpanStyle(
                                    color = JomColors.Red,
                                    background = if (soundLit || wordLit) JomColors.Yellow else Color.Unspecified,
                                ), at, at + letter.length)
                            }
                        }, style = MaterialTheme.typography.headlineLarge)
                    }
                }
                if (tight) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        letterTile()
                        Spacer(Modifier.width(12.dp))
                        exampleWord()
                    }
                } else {
                    letterTile()
                    Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                    exampleWord()
                }
                if (target != null) {
                    Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                    SayItButton(app, coach, sp, helper.cheer, target, say, compact)
                }
            }
        }
        is SoundPage.Blend -> {
            val word = page.word
            val target = remember(page) { Phones.forBlend(word) }
            // Tiles with a sound that was off. A tile can have two sounds ("x").
            val offTiles = say.rating?.let { r -> Phones.tilesOf(word).let { t -> r.missed.map { t[it.index] } } }
            LaunchedEffect(i) { sp.say("Let's blend!") }
            HelperInstruction(helper, "Tap each sound, blend, then say it!",
                "Sentuh setiap bunyi, gabungkan, kemudian sebut!")
            Counter(i, pages.size)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    // One tile per sound. Four or more shrink to fit a narrow phone.
                    val gap = 10.dp
                    val n = word.parts.size
                    val tile = minOf(if (tight) 64.dp else 84.dp, (maxWidth - gap * (n - 1)) / n)
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        // Matched by position, so only one "d" of "dad" lights at a time.
                        val lit = sp.highlight?.takeIf { it.text == word.text }?.range
                        word.parts.forEachIndexed { n, part ->
                            val size = tile.value * if (part.letters.length == 1) 0.66f else 0.52f
                            LetterTile(part.letters, lit != null && part.range.first in lit, tile, size.sp, 20.dp,
                                said = offTiles?.let { n !in it }) {
                                part.sound?.let { sp.playSound(it, Highlight(word.text, part.range)) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (tight) 8.dp else 24.dp))
                BigButton("🔗 Blend: ${word.text}", color = JomColors.Blue, modifier = Modifier.padding(horizontal = 32.dp)
                    .then(if (tight) Modifier.height(50.dp) else Modifier)) {
                    sp.soundOut(word)
                }
                if (target != null) {
                    Spacer(Modifier.height(if (tight) 6.dp else 12.dp))
                    SayItButton(app, coach, sp, helper.cheer, target, say, compact)
                }
            }
        }
        is SoundPage.Tricky -> {
            HelperInstruction(helper, "Tricky words! Learn them by looking.",
                "Perkataan istimewa! Ia tidak ikut bunyi biasa. Ingat dengan mata.")
            Counter(i, pages.size)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                page.words.forEach { w ->
                    val lit = sp.highlight?.text == w
                    Box(
                        Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (lit) JomColors.Yellow else JomColors.Red.copy(alpha = 0.12f))
                            .clickable { sp.sayWord(w) }
                            .padding(horizontal = 32.dp, vertical = 12.dp),
                    ) { Text("⚡ $w", fontSize = 48.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    if (pages[i] !is SoundPage.Tricky) CheerBar(helper.cheer, waiting = say.waiting)
    StepNav(helper, i, pages.size, onBack, onDone) { i = it }
}

// ---------- 3. Say it ----------

@Composable
private fun ColumnScope.SayStep(
    lesson: Lesson, helper: Helper, listener: Listener, coach: SayCoach, fromEnd: Boolean, onBack: (() -> Unit)?, onDone: () -> Unit,
) {
    val context = LocalContext.current
    // Older children say whole sentences; younger ones say the words.
    val sentences = lesson.sentences
    val total = if (sentences.isEmpty()) lesson.words.size else sentences.size
    var i by remember { mutableIntStateOf(if (fromEnd) total - 1 else 0) }
    var mic by remember { mutableStateOf(MicState.IDLE) }
    var note by remember { mutableStateOf<String?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    var stars by remember { mutableStateOf<Int?>(null) }
    val target = if (sentences.isEmpty()) lesson.words[i].en else sentences[i].text
    val pic = if (sentences.isEmpty()) lesson.words[i].pic else sentences[i].pic
    fun sayTarget() = if (sentences.isEmpty()) helper.speaker.sayWord(target) else helper.speaker.saySentence(target)

    fun stopListening() {
        listener.cancel()
        coach.cancel()
        job?.cancel()
        mic = MicState.IDLE
    }

    fun scored(s: Int) {
        mic = MicState.IDLE
        stars = s
        helper.cheer.spoke(s)
    }

    fun heardNothing() {
        mic = MicState.IDLE
        note = "Tak dengar. Tekan 🎤 dan sebut kuat sikit!"
    }

    /** The app listens and scores by itself. After the phone's recogniser failed, its beep must end first. */
    fun listenOurselves(afterFailure: Boolean) {
        mic = if (afterFailure) MicState.RATING else MicState.LISTENING
        job = scope.launch {
            delay(if (afterFailure) 700 else 200)
            mic = MicState.LISTENING
            val samples = coach.record()
            if (samples == null) return@launch heardNothing()
            mic = MicState.RATING
            scored(coach.stars(samples, target))
        }
    }

    fun startListening() {
        helper.speaker.stop()
        helper.cheer.clear()
        stars = null
        note = null
        if (!listener.works) return listenOurselves(afterFailure = false)
        mic = MicState.LISTENING
        listener.listen { heard ->
            when (heard) {
                is Heard.Words -> scored(SayItScore.stars(target, heard.list))
                Heard.Nothing -> heardNothing()
                Heard.Failed -> listenOurselves(afterFailure = true)
            }
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) startListening() else note = "Minta ibu bapa benarkan mikrofon untuk aplikasi ini."
    }

    LaunchedEffect(Unit) { coach.warmUp() }
    // If the child taps the word while the microphone is on, the app would hear itself.
    LaunchedEffect(helper.speaker.speaking) { if (helper.speaker.speaking && mic == MicState.LISTENING) stopListening() }
    DisposableEffect(Unit) { onDispose { stopListening() } }
    LaunchedEffect(i) { stars = null; note = null; helper.cheer.clear(); sayTarget() }
    HelperInstruction(helper, "Listen, then say it!", "Dengar, kemudian sebut kuat-kuat!")
    Counter(i, total)
    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        // Small phones need the room for a long sentence and the stars.
        val compact = LocalConfiguration.current.screenHeightDp < 680
        RowEmoji(pic, if (compact) 56 else 80, Modifier.popIn(i).bouncyClick { sayTarget() })
        SpokenWord(target, helper.speaker,
            when {
                sentences.isEmpty() && compact -> MaterialTheme.typography.displayLarge.copy(fontSize = 50.sp)
                sentences.isEmpty() -> MaterialTheme.typography.displayLarge
                compact || target.length > 24 -> MaterialTheme.typography.headlineMedium
                else -> MaterialTheme.typography.headlineLarge
            })
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            RoundIconButton("🔊") { sayTarget() }
            RoundIconButton(
                when (mic) { MicState.IDLE -> "🎤"; MicState.LISTENING -> "👂"; MicState.RATING -> "⏳" },
                color = if (mic == MicState.LISTENING) JomColors.Red else JomColors.Green,
            ) {
                when {
                    mic == MicState.LISTENING -> stopListening()
                    mic == MicState.RATING -> Unit
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED -> startListening()
                    else -> permission.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        stars?.let { Box(Modifier.popIn(helper.cheer.line ?: Unit)) { StarRow(it, size = 30) } }
    }
    CheerBar(helper.cheer, waiting = when (mic) {
        MicState.LISTENING -> "Sebut sekarang… (Say it now)"
        MicState.RATING -> "Sekejap… (Let me think)"
        MicState.IDLE -> note
    })
    StepNav(helper, i, total, onBack?.let { { stopListening(); it() } },
        onDone = { stopListening(); onDone() }) { stopListening(); i = it }
}

// ---------- 4. Play (listen and point, sound twins, patterns, review) ----------

@Composable
private fun ColumnScope.PlayStep(
    items: List<PlayItem>,
    band: Band,
    helper: Helper,
    answers: MutableMap<Int, Int>,
    fromEnd: Boolean,
    onBack: (() -> Unit)?,
    onAnswer: (wordId: String?, correct: Boolean) -> Unit,
    onDone: () -> Unit,
) {
    if (items.isEmpty()) {
        LaunchedEffect(Unit) { onDone() }
        return
    }
    var i by remember { mutableIntStateOf(if (fromEnd) items.lastIndex else 0) }
    val chosen = answers[i]
    val item = items[i]
    val sp = helper.speaker

    // Sound twins are compared by ear, so both must come from the same voice.
    val recorded = item !is PlayItem.SoundTwin || item.options.all { sp.hasWordClip(it.en) }

    fun prompt() = when (item) {
        is PlayItem.ListenPoint -> sp.sayWord(item.target.en)
        is PlayItem.SoundTwin -> sp.sayWord(item.target.en, recorded)
        is PlayItem.Pattern -> Unit
    }
    LaunchedEffect(i) { helper.cheer.clear(); prompt() }

    fun choose(index: Int, ok: Boolean, sayAfter: String, tipMs: String? = null) {
        if (i in answers) return
        answers[i] = index
        onAnswer(item.wordId, ok)
        if (ok) helper.cheer.correct(sayAfter, listening = item !is PlayItem.Pattern, recorded = recorded)
        else helper.cheer.missed(sayAfter, tipMs, recorded)
    }

    when (item) {
        is PlayItem.ListenPoint -> HelperInstruction(helper,
            if (item.isReview) "Remember this? Tap the picture." else "Listen and tap the picture.",
            if (item.isReview) "Ingat lagi? Sentuh gambar yang betul." else "Dengar dan sentuh gambar yang betul.")
        is PlayItem.SoundTwin -> HelperInstruction(helper, "Sound twins! Which one do you hear?",
            "Kembar bunyi! Dengar baik-baik. Yang mana kamu dengar?")
        is PlayItem.Pattern -> HelperInstruction(helper, "Which one is right?", "Yang mana betul?")
    }
    Counter(i, items.size)
    // Scrolls only if two long sentences and a long tip don't fit on a small phone.
    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        when (item) {
            is PlayItem.ListenPoint -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.options.forEachIndexed { idx, w ->
                        val ok = w.pic == item.target.pic
                        PicTile(w.pic, if (band != Band.TUNAS || chosen != null) w.en else null,
                            state = if (chosen == null) null else if (ok) true else if (chosen == idx) false else null,
                            size = 86.dp) { choose(idx, ok, "${item.target.en}.") }
                    }
                }
            }
            is PlayItem.SoundTwin -> {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item.options.forEachIndexed { idx, w ->
                        val ok = w.id == item.target.id
                        PicTile(w.pic, w.en,
                            state = if (chosen == null) null else if (ok) true else if (chosen == idx) false else null,
                            size = 120.dp) { choose(idx, ok, item.target.en) }
                    }
                }
                if (chosen != null) {
                    Spacer(Modifier.height(12.dp))
                    Text("${item.pair.a.en} · ${item.pair.b.en}  (${item.pair.spot.labelMs})",
                        style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
            is PlayItem.Pattern -> {
                RowEmoji(item.q.pic, 72, Modifier.popIn(i))
                Spacer(Modifier.height(8.dp))
                // One size for both answers, so the letters never give the right one away.
                val answerSize = if (item.options.any { it.length > 24 }) 22.sp else 26.sp
                item.options.forEachIndexed { idx, sentence ->
                    val ok = sentence == item.q.correct
                    val bg = when {
                        chosen == null -> Color.White
                        ok -> JomColors.Green.copy(alpha = 0.25f)
                        chosen == idx -> JomColors.Red.copy(alpha = 0.2f)
                        else -> Color.White
                    }
                    Box(
                        Modifier
                            .answerMotion(if (chosen == null) null else if (ok) true else if (chosen == idx) false else null)
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(bg)
                            .clickable { choose(idx, ok, item.q.correct, item.q.hintMs) }
                            .padding(18.dp),
                    ) { Text(sentence, style = MaterialTheme.typography.headlineMedium,
                        fontSize = answerSize) }
                }
            }
        }
        if (chosen == null && item !is PlayItem.Pattern) {
            Spacer(Modifier.height(16.dp))
            RoundIconButton("🔊") { prompt() }
        }
    }
    CheerBar(helper.cheer)
    StepNav(helper, i, items.size, onBack, onDone, nextEnabled = chosen != null) { i = it }
}

// ---------- 5. Bonus game ----------

/** A balloon or memory game with the lesson's words. Next is always on, so no child gets stuck. */
@Composable
private fun ColumnScope.GameStep(
    lesson: Lesson, band: Band, helper: Helper, onBack: (() -> Unit)?, onDone: () -> Unit,
) {
    var finished by remember { mutableStateOf(false) }
    val cheer = helper.cheer
    val game = remember(lesson.id) { GameBuilder.gameFor(lesson) }
    if (game == MiniGame.BALLOONS) {
        HelperInstruction(helper, "Listen and pop the balloon!", "Dengar dan letupkan belon yang betul!")
    } else {
        HelperInstruction(helper, "Find the pairs!", "Cari gambar dan perkataan yang sama!")
    }
    val finish = { finished = true; cheer.finished() }
    if (finished) {
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Doll(cheer.look, 160.dp, mood = Mood.HAPPY, jump = cheer.jump)
            Text(cheer.line?.en.orEmpty(), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            if (cheer.showMalay) {
                Text(cheer.line?.ms.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = JomColors.Blue,
                    textAlign = TextAlign.Center)
            }
        }
    } else if (game == MiniGame.BALLOONS) {
        BalloonGame(lesson.words, helper.speaker, cheer, finish)
    } else {
        MemoryGame(lesson.words, memoryPairs(band), helper.speaker, cheer, finish)
    }
    StepNav(helper, 0, 1, onBack, onDone, label = if (finished) "Next ▶" else "Skip ▶") {}
}

// ---------- 6. Read together (story, questions, parent prompt) ----------

/** The smallest a story picture gets before the page starts to scroll. */
private val MIN_PICTURE = 132.dp

/**
 * A picture with the words under it. A picture with a [ratio] grows into the
 * part of [room] that the words leave free, so both fit on any phone.
 */
@Composable
private fun PictureOverWords(
    room: Dp, ratio: Float?, picture: @Composable () -> Unit, words: @Composable ColumnScope.() -> Unit,
) = Layout(contents = listOf(picture, {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, content = words)
})) { (pictures, texts), limits ->
    val loose = limits.copy(minWidth = 0, minHeight = 0)
    val text = texts.map { it.measure(loose) }
    val textHeight = text.sumOf { it.height }
    val full = limits.maxWidth
    val drawn = pictures.map {
        if (ratio == null) it.measure(loose) else {
            val height = (room.roundToPx() - textHeight).coerceAtLeast(MIN_PICTURE.roundToPx())
                .coerceAtMost((full / ratio).toInt())
            it.measure(Constraints.fixed((height * ratio).toInt().coerceAtMost(full), height))
        }
    }
    val pictureHeight = drawn.sumOf { it.height }
    layout(full, pictureHeight + textHeight) {
        drawn.forEach { it.place((full - it.width) / 2, 0) }
        text.forEach { it.place((full - it.width) / 2, pictureHeight) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.ReadStep(lesson: Lesson, helper: Helper, onBack: (() -> Unit)?, onDone: () -> Unit) {
    val story = lesson.story
    val total = story.pages.size + story.questions.size + 1
    var i by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, Int>() }
    val chosen = answers[i]
    val sp = helper.speaker

    when {
        i < story.pages.size -> {
            val page = story.pages[i]
            LaunchedEffect(i) { sp.say(page.text) }
            HelperInstruction(helper, if (i == 0) story.title else "Read along.",
                "Dengar dan baca bersama. Sentuh perkataan untuk dengar.")
            Counter(i, total)
            // Null for a page whose words were changed after this app was built: it shows its emoji.
            val scene = remember(lesson.id, page.text) { Scenes.find(lesson.id, page.text) }
            var replay by remember(i) { mutableIntStateOf(0) }
            val compact = LocalConfiguration.current.screenHeightDp < 680
            // It scrolls if a page is still too long, so words are never lost.
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val room = maxHeight
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    PictureOverWords(room, if (scene != null) STORY_PICTURE_RATIO else null, picture = {
                        if (scene != null) {
                            StoryPicture(scene, replay, Modifier.popIn(i))
                        } else {
                            // A smaller picture leaves room for a longer page of text on a small phone.
                            val size = when {
                                compact -> if (page.text.length > 28) 56 else 80
                                else -> if (page.text.length > 48) 76 else 110
                            }
                            RowEmoji(page.pic, size, Modifier.popIn(i))
                        }
                    }) {
                        Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                        // Words light up as they are read (word highlighting).
                        val range = sp.spokenRange
                        FlowRow(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            var start = 0
                            val tokens = page.text.split(" ")
                            tokens.forEachIndexed { ti, token ->
                                val tokenRange = start until start + token.length
                                start += token.length + 1
                                val lit = range != null && range.first in tokenRange
                                Text(
                                    token,
                                    fontSize = if (compact && page.text.length > 50) 25.sp else 30.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (lit) JomColors.Yellow else Color.Transparent)
                                        .clickable { sp.sayWordIn(tokens, ti) }
                                        .padding(horizontal = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(if (compact) 8.dp else 16.dp))
                        RoundIconButton("🔊") { sp.say(page.text); replay++ }
                    }
                }
            }
            StepNav(helper, i, total, onBack, onDone) { i = it }
        }
        i < story.pages.size + story.questions.size -> {
            val q = story.questions[i - story.pages.size]
            LaunchedEffect(i) { helper.cheer.clear(); sp.say(q.question) }
            HelperInstruction(helper, q.question, q.questionMs)
            Counter(i, total)
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.forEachIndexed { idx, pic ->
                        val ok = idx == q.answerIndex
                        PicTile(pic, null, size = 86.dp,
                            state = if (chosen == null) null else if (ok) true else if (chosen == idx) false else null) {
                            if (chosen == null) {
                                answers[i] = idx
                                if (ok) helper.cheer.correct() else helper.cheer.missed("Look at the green one.")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                RoundIconButton("🔊") { sp.say(q.question) }
            }
            CheerBar(helper.cheer)
            StepNav(helper, i, total, onBack, onDone, nextEnabled = chosen != null) { i = it }
        }
        else -> {
            HelperInstruction(helper, "Read with Mum or Dad!", "Baca bersama ibu atau ayah!")
            Counter(i, total)
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Emoji("👨‍👩‍👧", 72)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(16.dp),
                ) {
                    Text("Untuk ibu bapa (2–3 minit)", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                    Spacer(Modifier.height(8.dp))
                    Text("1. Minta anak baca atau ceritakan semula cerita \"${story.title}\". Tekan 🔊 jika perlu.",
                        style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Text("2. ${lesson.parentPrompt}", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Text("3. Puji usaha anak, bukan sebutan yang sempurna.", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                BigButton("🔊 Dengar cerita semula", color = JomColors.Blue) {
                    sp.say(story.pages.joinToString(" ") { it.text })
                }
            }
            StepNav(helper, i, total, onBack, onDone, label = "Kami sudah baca bersama ✔") { i = it }
        }
    }
}
