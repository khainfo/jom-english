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
import java.util.Locale

/**
 * How fast the app speaks, chosen in the parent area. [word] and [sentence]
 * are text-to-speech rates (1 = the phone's normal voice). [letterMs] is the
 * least time each letter sound gets on screen; many clips last only 0.25 s.
 */
enum class SpeechSpeed(val labelMs: String, val word: Float, val sentence: Float, val letterMs: Long) {
    VERY_SLOW("Sangat perlahan", 0.35f, 0.45f, 1500),
    SLOW("Perlahan", 0.5f, 0.6f, 1100),
    NORMAL("Biasa", 0.7f, 0.85f, 700),
}

/** The part of an on-screen word that is being heard: characters [range] of [text]. */
data class Highlight(val text: String, val range: IntRange) {
    constructor(text: String) : this(text, text.indices)
}

/**
 * Plays audio. Recorded clips in res/raw win (letter sounds from
 * Phonicademy, see tools/letter-sounds); everything else is read by the phone's offline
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
                onTurn(utteranceId) { speaking = true; highlight = pendingHighlight }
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
                    spokenRange = from..to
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
     * the first word stays clear.
     */
    fun cheer(fx: Fx, text: String, pitch: Float = 1f) {
        stop()
        sfx.play(fx, pitch)
        if (!sfx.enabled) return say(text)
        val myTurn = turn
        speaking = true
        main.postDelayed({
            if (turn == myTurn) {
                speaking = false
                say(text)
            }
        }, if (fx == Fx.FANFARE || fx == Fx.GIFT) 900L else 350L)
    }

    /**
     * Speak one word shown on its own. Weak words like "the" and "a" are read
     * inside a short phrase so the child hears the natural sound.
     */
    fun sayWord(word: String, then: (() -> Unit)? = null) =
        speak(Pronounce.single(word), english = true, rate = speed.word, then = then, mark = Highlight(word))

    /** Speak a sentence shown on its own, lighting each word as it is read. */
    fun saySentence(text: String) =
        speak(text, english = true, rate = speed.sentence, then = null, mark = Highlight(text))

    /** Speak the word the child tapped in a sentence, with context for weak words. */
    fun sayWordIn(tokens: List<String>, index: Int) = say(Pronounce.wordInContext(tokens, index), slow = true)

    /** Speak a Malay helper line, if a Malay voice exists. */
    fun sayMalay(text: String) {
        if (malayAvailable) speak(text, english = false, rate = 0.9f, then = null)
    }

    private val clipIds = HashMap<String, Int>()

    /** True if res/raw/[rawName] is bundled with the app. */
    fun hasClip(rawName: String): Boolean = clipId(rawName) != 0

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
        val id = clipId(sound.audio)
        if (id == 0) {
            speak(sound.fallbackSpeech, english = true, rate = speed.word, then = then, mark = mark)
            return
        }
        stop()
        val myTurn = turn
        val mp = MediaPlayer.create(context, id)
        if (mp == null) {
            speak(sound.fallbackSpeech, english = true, rate = speed.word, then = then, mark = mark)
            return
        }
        player = mp
        val length = mp.duration
        speaking = true
        highlight = mark
        onDone = then
        mp.setOnCompletionListener {
            it.release()
            if (turn == myTurn) {
                player = null
                // Keep the letter lit, with a pause before anything follows.
                main.postDelayed({ if (turn == myTurn) finish() }, maxOf(300L, speed.letterMs - length))
            }
        }
        mp.start()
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
        val fixed = if (english) Pronounce.forSpeech(text) else null
        spoken = fixed
        tts.speak(fixed?.text ?: text, TextToSpeech.QUEUE_FLUSH, null, turn.toString())
    }

    fun stop() {
        turn++
        pendingHighlight = null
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
