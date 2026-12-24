package com.jomenglish.app.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jomenglish.app.data.BlendWord
import com.jomenglish.app.data.LetterSound
import java.io.File
import java.util.Locale

/**
 * How fast the app speaks, chosen in the parent area. [word] and [sentence]
 * are text-to-speech rates (1 = the phone's normal voice). [clip] slows the
 * recorded words, keeping their pitch; much slower than this sounds unnatural.
 * [letterMs] is the least time each letter sound gets on screen; many clips
 * last only 0.25 s.
 */
enum class SpeechSpeed(
    val labelMs: String, val word: Float, val sentence: Float, val clip: Float, val letterMs: Long,
) {
    VERY_SLOW("Sangat perlahan", 0.35f, 0.45f, 0.65f, 1500),
    SLOW("Perlahan", 0.5f, 0.6f, 0.8f, 1100),
    NORMAL("Biasa", 0.7f, 0.85f, 1f, 700),
}

/** The part of an on-screen word that is being heard: characters [range] of [text]. */
data class Highlight(val text: String, val range: IntRange) {
    constructor(text: String) : this(text, text.indices)
}

/**
 * Plays audio. Recorded clips in res/raw win: letter sounds and single words
 * from Phonicademy (see tools/letter-sounds). Everything else, such as
 * sentences, praise and words with no clip, is read by the phone's offline
 * text-to-speech engine.
 */
class Speaker(private val context: Context) : TextToSpeech.OnInitListener {
    private val main = Handler(Looper.getMainLooper())
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var player: MediaPlayer? = null
    private var onDone: (() -> Unit)? = null
    private var spoken: Pronounce.Spoken? = null
    private var pendingHighlight: Highlight? = null

    /** Set when one word of a sentence was tapped: its place in the sentence. */
    private var tappedRange: IntRange? = null

    /** Goes up on every [stop], so late callbacks from older audio are ignored. */
    private var turn = 0

    var speed = SpeechSpeed.SLOW

    /** Game sounds. They mix with the voice and are not cut by [stop]. */
    val sfx = Sfx(context)

    /** True when a Malay voice is installed for the Malay helper. */
    var malayAvailable by mutableStateOf(false)
        private set

    /** Character range of the word being read, for story highlighting. */
    var spokenRange by mutableStateOf<IntRange?>(null)
        private set

    /** The letter or word to light up while it is heard, or null. */
    var highlight by mutableStateOf<Highlight?>(null)
        private set

    var speaking by mutableStateOf(false)
        private set

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        ready = true
        val en = listOf(Locale("en", "GB"), Locale.US, Locale.ENGLISH)
            .firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
        en?.let { tts.setLanguage(it) }
        malayAvailable = tts.isLanguageAvailable(Locale("ms", "MY")) >= TextToSpeech.LANG_AVAILABLE
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onTurn(utteranceId) {
                    speaking = true
                    highlight = pendingHighlight
                    spokenRange = tappedRange
                }
            }

            override fun onDone(utteranceId: String?) {
                onTurn(utteranceId) { finish() }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onTurn(utteranceId) { finish() }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                val sp = spoken ?: return
                val from = sp.originalIndex(start)
                val to = maxOf(from, sp.originalIndex(end - 1))
                onTurn(utteranceId) {
                    spokenRange = tappedRange ?: from..to
                    pendingHighlight?.let { highlight = Pronounce.highlightAt(it, sp.original, from) }
                }
            }
        })
    }

    /** Runs [action] on the main thread if [utteranceId] is still the current speech. */
    private fun onTurn(utteranceId: String?, action: () -> Unit) {
        main.post { if (utteranceId == turn.toString()) action() }
    }

    private fun finish() {
        speaking = false
        spokenRange = null
        highlight = null
        val cb = onDone
        onDone = null
        cb?.invoke()
    }

    /** Speak English. [slow] is for single words and letter sounds. */
    fun say(text: String, slow: Boolean = false, then: (() -> Unit)? = null) =
        speak(text, english = true, rate = if (slow) speed.word else speed.sentence, then = then)

    /**
     * A game sound, then [text]. The voice waits for the start of the sound, so
     * the first word stays clear. [word], the answer, follows in its recorded
     * clip if it has one and [recorded] is true.
     */
    fun cheer(fx: Fx, text: String, pitch: Float = 1f, word: String = "", recorded: Boolean = true) {
        fun talk() {
            if (!recorded || !hasWordClip(word)) return say("$text $word".trim())
            // With no text-to-speech on the phone, the answer is still heard.
            if (ready) say(text) { sayWord(word) } else sayWord(word)
        }
        stop()
        sfx.play(fx, pitch)
        if (!sfx.enabled) return talk()
        val myTurn = turn
        speaking = true
        main.postDelayed({
            if (turn == myTurn) {
                speaking = false
                talk()
            }
        }, if (fx == Fx.FANFARE || fx == Fx.GIFT) 900L else 350L)
    }

    /**
     * Speak one word shown on its own: its recorded clip if there is one, else
     * the phone's voice. Weak words like "the" and "a" are read inside a short
     * phrase so the child hears the natural sound. Set [recorded] to false to
     * keep to the phone's voice.
     */
    fun sayWord(word: String, recorded: Boolean = true, then: (() -> Unit)? = null) {
        val mark = Highlight(word)
        if (recorded && playClip(wordClipId(word), mark, speed.clip, minMs = 0, then = then)) return
        speak(Pronounce.single(word), english = true, rate = speed.word, then = then, mark = mark)
    }

    /** Speak a sentence shown on its own, lighting each word as it is read. */
    fun saySentence(text: String) =
        speak(text, english = true, rate = speed.sentence, then = null, mark = Highlight(text))

    /** Speak the word the child tapped in a sentence, with context for weak words. */
    fun sayWordIn(tokens: List<String>, index: Int) {
        val start = tokens.take(index).sumOf { it.length + 1 }
        val range = start until start + tokens[index].length
        if (playClip(wordClipId(tokens[index]), mark = null, rate = speed.clip, minMs = 0, then = null)) {
            spokenRange = range
            return
        }
        speak(Pronounce.wordInContext(tokens, index), english = true, rate = speed.word, then = null, tapped = range)
    }

    /** Speak a Malay helper line, if a Malay voice exists. */
    fun sayMalay(text: String) {
        if (malayAvailable) speak(text, english = false, rate = 0.9f, then = null)
    }

    private val clipIds = HashMap<String, Int>()

    /** True if [word] has a recorded clip in the app. */
    fun hasWordClip(word: String): Boolean = wordClipId(word) != 0

    private fun wordClipId(word: String): Int = Pronounce.clipName(word)?.let { clipId(it) } ?: 0

    // Clips are looked up by name because sounds can arrive in a lesson update.
    // res/raw/keep.xml stops the release build from stripping them.
    @Suppress("DiscouragedApi")
    private fun clipId(rawName: String): Int = clipIds.getOrPut(rawName) {
        context.resources.getIdentifier(rawName, "raw", context.packageName)
    }

    /**
     * Play a letter sound: its clip if bundled, else TTS of the example word.
     * [mark] is lit on screen while it is heard.
     */
    fun playSound(sound: LetterSound, mark: Highlight = Highlight(sound.letter), then: (() -> Unit)? = null) {
        if (playClip(clipId(sound.audio), mark, rate = 1f, minMs = speed.letterMs, then = then)) return
        speak(sound.fallbackSpeech, english = true, rate = speed.word, then = then, mark = mark)
    }

    /**
     * Play the clip [id] at [rate], lighting [mark] for at least [minMs].
     * False if there is no such clip, or it can't be played.
     */
    private fun playClip(id: Int, mark: Highlight?, rate: Float, minMs: Long, then: (() -> Unit)?): Boolean {
        if (id == 0) return false
        stop()
        val myTurn = turn
        val mp = MediaPlayer.create(context, id) ?: return false
        player = mp
        val length = mp.duration
        speaking = true
        highlight = mark
        onDone = then
        mp.setOnCompletionListener {
            it.release()
            if (turn == myTurn) {
                player = null
                // Keep it lit, with a pause before anything follows.
                main.postDelayed({ if (turn == myTurn) finish() }, maxOf(300L, minMs - length))
            }
        }
        mp.start()
        // Some phones can't slow a clip down; it then plays at its own speed.
        if (rate != 1f) runCatching { mp.playbackParams = mp.playbackParams.setSpeed(rate) }
        return true
    }

    /** Play one of the child's own recordings. False if the file is gone or can't be played. */
    fun playFile(file: File, then: () -> Unit): Boolean {
        stop()
        val myTurn = turn
        val mp = MediaPlayer()
        val started = runCatching {
            mp.setDataSource(file.path)
            mp.prepare()
            mp.setOnCompletionListener {
                it.release()
                if (turn == myTurn) {
                    player = null
                    finish()
                }
            }
            mp.start()
        }.isSuccess
        if (!started) {
            mp.release()
            return false
        }
        player = mp
        speaking = true
        onDone = then
        return true
    }

    /**
     * Sound out [word] one sound at a time, lighting its letters as it plays
     * ("sh" together), then say the whole word with every letter lit. A part
     * with no known sound is skipped.
     */
    fun soundOut(word: BlendWord) = soundOutFrom(word, 0)

    private fun soundOutFrom(word: BlendWord, from: Int) {
        val index = (from..word.parts.lastIndex).firstOrNull { word.parts[it].sound != null }
        if (index == null) {
            sayWord(word.text)
            return
        }
        val part = word.parts[index]
        playSound(part.sound!!, Highlight(word.text, part.range)) { soundOutFrom(word, index + 1) }
    }

    private fun speak(
        text: String,
        english: Boolean,
        rate: Float,
        then: (() -> Unit)?,
        mark: Highlight? = null,
        tapped: IntRange? = null,
    ) {
        if (!ready) return
        stop()
        val locale = if (english) {
            Locale("en", "GB").takeIf { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE } ?: Locale.US
        } else {
            Locale("ms", "MY")
        }
        tts.setLanguage(locale)
        tts.setSpeechRate(rate)
        onDone = then
        pendingHighlight = mark
        tappedRange = tapped
        val fixed = if (english) Pronounce.forSpeech(text) else null
        spoken = fixed
        tts.speak(fixed?.text ?: text, TextToSpeech.QUEUE_FLUSH, null, turn.toString())
    }

    fun stop() {
        turn++
        pendingHighlight = null
        tappedRange = null
        highlight = null
        onDone = null
        player?.release()
        player = null
        if (ready) tts.stop()
        speaking = false
        spokenRange = null
    }

    fun shutdown() {
        stop()
        sfx.release()
        tts.shutdown()
    }
}
