package com.jomenglish.app.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import com.jomenglish.app.data.Rating
import com.jomenglish.app.data.SayItScore
import com.jomenglish.app.data.SayPhones
import com.jomenglish.app.data.SayTarget
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One try at a word: the child's voice, and its rating, or null if this phone can't rate. */
class SayTry(val samples: ShortArray, val rating: Rating?)

/**
 * Records the child in "Sound it out" and rates how the word was said. Also
 * listens in "Say it" on phones whose own speech recogniser fails. All of
 * it happens on the phone: nothing is sent, and it works with no internet.
 */
class SayCoach(private val context: Context) {
    /** Goes up to end the recording in progress, if there is one. */
    private val turn = AtomicInteger()
    private var judge: SoundJudge? = null
    private var judgeFailed = false

    /** Loads the speech model early, so the first rating is not slow. */
    suspend fun warmUp() {
        withContext(Dispatchers.Default) { judge() }
    }

    @Synchronized
    private fun judge(): SoundJudge? {
        if (judge == null && !judgeFailed) {
            // Also catches errors: a phone may be unable to load the native library.
            try {
                judge = SoundJudge { name -> context.assets.open("speech/$name").use { it.readBytes() } }
            } catch (e: Throwable) {
                judgeFailed = true
                Log.w("SayCoach", "No pronunciation rating on this phone", e)
            }
        }
        return judge
    }

    /**
     * Listens until the child stops talking. Null if nothing was said, or the
     * microphone is not free.
     */
    suspend fun record(): ShortArray? = withContext(Dispatchers.IO) {
        val mine = turn.incrementAndGet()
        capture { turn.get() == mine }
    }

    /** Rates [samples], or returns null in place of the rating if this phone can't. */
    suspend fun rate(samples: ShortArray, target: SayTarget): SayTry = withContext(Dispatchers.Default) {
        val rating = try {
            judge()?.rate(samples, target)
        } catch (e: Exception) {
            Log.w("SayCoach", "Rating failed", e)
            null
        }
        SayTry(samples, rating)
    }

    /**
     * 1 to 3 stars for a word or sentence in "Say it". 2 if this phone can't
     * rate it, or the app doesn't know how it sounds: the child did speak up.
     */
    suspend fun stars(samples: ShortArray, text: String): Int = withContext(Dispatchers.Default) {
        val ways = SayPhones.of(text) ?: return@withContext 2
        try {
            judge()?.let { SayItScore.stars(it.distance(samples, ways), ways[0].size) }
        } catch (e: Exception) {
            Log.w("SayCoach", "Rating failed", e)
            null
        } ?: 2
    }

    // The page asks for the microphone permission before it records.
    @SuppressLint("MissingPermission")
    private fun capture(wanted: () -> Boolean): ShortArray? {
        val least = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (least <= 0) return null
        val mic = runCatching {
            AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, maxOf(least, RATE))
        }.getOrNull() ?: return null
        try {
            if (mic.state != AudioRecord.STATE_INITIALIZED) return null
            mic.startRecording()
            val ends = Endpointer()
            val blocks = ArrayList<ShortArray>()
            while (wanted()) {
                val b = ShortArray(Endpointer.BLOCK)
                var n = 0
                while (n < b.size) {
                    val got = mic.read(b, n, b.size - n)
                    if (got <= 0) return null
                    n += got
                }
                blocks += b
                if (ends.add(b)) break
            }
            if (ends.first < 0 || !wanted()) return null
            // Keep 0.2 s on each side: soft sounds such as "h" and "f" are quieter than the limit.
            val from = maxOf(0, ends.first - 10)
            val to = minOf(blocks.lastIndex, ends.last + 10)
            return ShortArray((to - from + 1) * Endpointer.BLOCK) { blocks[from + it / Endpointer.BLOCK][it % Endpointer.BLOCK] }
        } catch (e: IllegalStateException) {
            return null
        } finally {
            runCatching { mic.stop() }
            mic.release()
        }
    }

    /** Stops listening and drops what was heard. */
    fun cancel() {
        turn.incrementAndGet()
    }

    fun close() {
        cancel()
        // The judge may still be rating; wait for it off the main thread.
        val old = judge
        judge = null
        judgeFailed = true
        if (old != null) Thread { synchronized(old) { old.close() } }.start()
    }

    companion object {
        const val RATE = 16000
    }
}
