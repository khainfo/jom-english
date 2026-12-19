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
import java.util.Locale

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

    /** True when a Malay voice is installed for the Malay helper. */
    var malayAvailable by mutableStateOf(false)
        private set

    /** Character range of the word being read, for story highlighting. */
    var spokenRange by mutableStateOf<IntRange?>(null)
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
                main.post { speaking = true }
            }

            override fun onDone(utteranceId: String?) {
                main.post { finish() }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                main.post { finish() }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                val sp = spoken ?: return
                val from = sp.originalIndex(start)
                val to = maxOf(from, sp.originalIndex(end - 1))
                main.post { spokenRange = from..to }
            }
        })
    }

    private fun finish() {
        speaking = false
        spokenRange = null
        val cb = onDone
        onDone = null
        cb?.invoke()
    }

    /** Speak English. [slow] is for single words and letter sounds. */
    fun say(text: String, slow: Boolean = false, then: (() -> Unit)? = null) =
        speak(text, english = true, rate = if (slow) 0.7f else 0.85f, then = then)

    /**
     * Speak one word shown on its own. Weak words like "the" and "a" are read
     * inside a short phrase so the child hears the natural sound.
     */
    fun sayWord(word: String, then: (() -> Unit)? = null) = say(Pronounce.single(word), slow = true, then = then)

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

    /** Play res/raw/[rawName] if bundled, else fall back to TTS of [fallback]. */
    fun playClip(rawName: String, fallback: String) {
        val id = clipId(rawName)
        if (id == 0) {
            sayWord(fallback)
            return
        }
        stop()
        val mp = MediaPlayer.create(context, id)
        if (mp == null) {
            sayWord(fallback)
            return
        }
        player = mp
        speaking = true
        mp.setOnCompletionListener {
            it.release()
            if (player === it) {
                player = null
                speaking = false
            }
        }
        mp.start()
    }

    private fun speak(text: String, english: Boolean, rate: Float, then: (() -> Unit)?) {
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
        val fixed = if (english) Pronounce.forSpeech(text) else null
        spoken = fixed
        tts.speak(fixed?.text ?: text, TextToSpeech.QUEUE_FLUSH, null, "u${System.nanoTime()}")
    }

    fun stop() {
        onDone = null
        player?.release()
        player = null
        if (ready) tts.stop()
        speaking = false
        spokenRange = null
    }

    fun shutdown() {
        stop()
        tts.shutdown()
    }
}
