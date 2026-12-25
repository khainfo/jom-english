package com.jomenglish.app.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/** How one try with the phone's own speech recogniser ended. */
sealed class Heard {
    /** What it understood. Empty if somebody spoke but no words were understood. */
    data class Words(val list: List<String>) : Heard()

    /** Nobody spoke. */
    data object Nothing : Heard()

    /** The recogniser itself failed, so the try says nothing about the child. */
    data object Failed : Heard()

    companion object {
        /** No child can have been heard out this soon after the microphone opened. */
        const val TOO_SOON_MS = 1500L

        /**
         * What an [error] from the recogniser means. [openMs] is how long the
         * microphone was open, or null if it never opened.
         */
        fun ofError(error: Int, openMs: Long?, spoke: Boolean): Heard = when {
            openMs == null || openMs < TOO_SOON_MS -> Failed
            error == SpeechRecognizer.ERROR_NO_MATCH -> if (spoke) Words(emptyList()) else Nothing
            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> Nothing
            else -> Failed
        }
    }
}

/**
 * The phone's own speech recogniser, for "Say it". EXTRA_PREFER_OFFLINE keeps
 * audio on the phone where the device supports it; no recording is saved.
 *
 * On some phones it is missing or gives up at once: no English speech pack, no
 * microphone permission for the Google app, a child's account. Then [works]
 * turns false until the app is started again, and the page uses [SayCoach].
 */
class Listener(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null
    private val main = Handler(Looper.getMainLooper())

    /** Tries in a row in which no words came back. */
    private var misses = 0

    var works = SpeechRecognizer.isRecognitionAvailable(context)
        private set

    fun listen(onResult: (Heard) -> Unit) {
        cancel()
        val r = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = r
        var openedAt: Long? = null
        var spoke = false

        fun finish(heard: Heard) {
            // Some phones report twice, or after the page has moved on.
            if (recognizer !== r) return
            cancel()
            misses = if (heard is Heard.Words && heard.list.isNotEmpty()) 0 else misses + 1
            // A microphone that is silent for the recogniser looks like a child who says nothing.
            if (heard == Heard.Failed || misses >= MAX_MISSES) works = false
            onResult(heard)
        }

        r.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty().filter { it.isNotBlank() }
                finish(if (words.isEmpty()) failure(SpeechRecognizer.ERROR_NO_MATCH) else Heard.Words(words))
            }

            override fun onError(error: Int) = finish(failure(error))

            private fun failure(error: Int): Heard {
                val openMs = openedAt?.let { SystemClock.elapsedRealtime() - it }
                Log.w("Listener", "Speech recogniser error $error, microphone open for $openMs ms")
                return Heard.ofError(error, openMs, spoke)
            }

            override fun onReadyForSpeech(params: Bundle?) {
                if (openedAt == null) openedAt = SystemClock.elapsedRealtime()
            }

            override fun onBeginningOfSpeech() { spoke = true }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-GB")
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        main.postDelayed({ if (openedAt == null) finish(Heard.Failed) }, OPEN_LIMIT_MS)
        try {
            r.startListening(intent)
        } catch (e: RuntimeException) {
            // Some phones have a recogniser that other apps may not use.
            Log.w("Listener", "Speech recogniser refused to start", e)
            finish(Heard.Failed)
        }
    }

    fun cancel() {
        main.removeCallbacksAndMessages(null)
        val old = recognizer
        recognizer = null
        old?.destroy()
    }

    private companion object {
        const val OPEN_LIMIT_MS = 5000L
        const val MAX_MISSES = 2
    }
}
