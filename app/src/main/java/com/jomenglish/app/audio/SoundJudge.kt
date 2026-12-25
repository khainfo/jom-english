package com.jomenglish.app.audio

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import com.jomenglish.app.data.Phones
import com.jomenglish.app.data.Rating
import com.jomenglish.app.data.SayTarget
import com.jomenglish.app.data.SoundResult
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.Random
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.ln1p
import kotlin.math.max

/**
 * Judges how a word was said, on the phone. A small speech model (assets/speech,
 * see tools/pronunciation) says how well any row of sounds fits the recording.
 * The right word is compared with the same word with one sound swapped or left
 * out: if "tree" fits better than "three", the "th" was off.
 *
 * It judges sounds inside words only. The model never learned lone sounds such
 * as "sss", and tests showed it can't tell them apart.
 */
class SoundJudge(open: (String) -> ByteArray) : AutoCloseable {
    private val env = OrtEnvironment.getEnvironment()
    private val encoder = session(open("encoder.onnx"))
    private val decoder = session(open("decoder.onnx"))
    private val joiner = session(open("joiner.onnx"))
    private val tokens: Map<String, Int> = String(open("tokens.txt")).lines()
        .map { it.trim().split(" ") }.filter { it.size == 2 }.associate { it[0] to it[1].toInt() }
    private val names = tokens.entries.associate { (k, v) -> v to k.trimEnd('0', '1', '2') }
    private val stateNames = encoder.inputNames.filter { it != "x" }

    /** Token ids of a sound; a vowel has one for each stress. */
    private fun ids(phone: String): IntArray = phone.split("|").flatMap { p ->
        if (p in Phones.vowels) listOf("0", "1", "2").map { tokens.getValue(p + it) } else listOf(tokens.getValue(p))
    }.toIntArray()

    private val allSounds = (Phones.vowelSwaps + Phones.consonants).flatMap { ids(it).toList() }

    private fun session(bytes: ByteArray): OrtSession = OrtSession.SessionOptions().use {
        it.setIntraOpNumThreads(2)
        env.createSession(bytes, it)
    }

    /** Rates [samples] (16 kHz) against [target]. Slow: call it off the main thread. */
    @Synchronized
    fun rate(samples: ShortArray, target: SayTarget): Rating {
        val right = target.phones
        // For each judged sound, the word with that sound swapped, then with it left out.
        val others: List<List<Pair<String, List<String>>>> = target.focus.map { i ->
            val own = right[i].split("|")
            val pool = if (own[0] in Phones.vowels) Phones.vowelSwaps else Phones.consonants
            val swaps = (pool - own.toSet()).map { p -> p to right.toMutableList().also { it[i] = p } }
            if (right.size > 1) swaps + ("" to right.filterIndexed { j, _ -> j != i }) else swaps
        }
        var fit = Double.NEGATIVE_INFINITY
        var best = Double.NEGATIVE_INFINITY
        val fits = others.map { DoubleArray(it.size) { Double.NEGATIVE_INFINITY } }
        val x = prepare(samples)
        // Children's voices are higher than those the model learned from, so a
        // lowered copy is tried too, and each reading keeps its better fit.
        for (lower in listOf(1.0, 0.85)) {
            Listened(if (lower == 1.0) x else stretch(x, lower)).use { h ->
                fit = max(fit, h.fit(right))
                best = max(best, h.fit(h.guess()))
                others.forEachIndexed { k, list ->
                    list.forEachIndexed { j, (_, phones) -> fits[k][j] = max(fits[k][j], h.fit(phones)) }
                }
            }
        }
        val sounds = target.focus.mapIndexed { k, i ->
            val j = fits[k].indices.maxBy { fits[k][it] }
            SoundResult(i, right[i], fit - fits[k][j], others[k][j].first)
        }
        return Rating.of(target, sounds, best - fit)
    }

    /**
     * How much better the model's own best guess fits [samples] than what the
     * child should have said, as the closest of [ways] to say it. About 0 when
     * it was said well. Slow: call it off the main thread.
     */
    @Synchronized
    fun distance(samples: ShortArray, ways: List<List<String>>): Double {
        var fit = Double.NEGATIVE_INFINITY
        var best = Double.NEGATIVE_INFINITY
        val x = prepare(samples)
        for (lower in listOf(1.0, 0.85)) {
            Listened(if (lower == 1.0) x else stretch(x, lower)).use { h ->
                best = max(best, h.fit(h.guess()))
                for (w in ways) fit = max(fit, h.fit(w))
            }
        }
        return best - fit
    }

    /** Even loudness, with a little quiet before and after, as the model expects. */
    private fun prepare(s: ShortArray): FloatArray {
        val peak = max(1, s.maxOfOrNull { abs(it.toInt()) } ?: 1)
        val gain = 0.7f / peak
        val hiss = Random(0)
        return FloatArray(s.size + LEAD + TAIL) { i ->
            val v = s.getOrElse(i - LEAD) { 0 } * gain
            v + hiss.nextGaussian().toFloat() * 3e-4f
        }
    }

    private fun stretch(x: FloatArray, by: Double) = FloatArray((x.size / by).toInt()) { i ->
        val at = i * by
        val a = at.toInt()
        val f = (at - a).toFloat()
        x[minOf(a, x.lastIndex)] * (1 - f) + x[minOf(a + 1, x.lastIndex)] * f
    }

    private fun floats(n: Int): FloatBuffer =
        ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()

    /** One recording, after the model has listened to it. */
    private inner class Listened(x: FloatArray) : AutoCloseable {
        private var frames = 0
        private val encoded: OnnxTensor = encode(Fbank.compute(x))
        private val cache = HashMap<Long, Array<FloatArray>>()

        private fun encode(feats: Array<FloatArray>): OnnxTensor {
            val out = ArrayList<FloatArray>()
            val first = stateNames.associateWith { zeros(it) }
            var state: Map<String, OnnxTensor> = first
            var last: OrtSession.Result? = null
            try {
                var at = 0
                while (at + CHUNK <= feats.size) {
                    val buf = floats(CHUNK * Fbank.BINS)
                    for (i in at until at + CHUNK) buf.put(feats[i])
                    buf.rewind()
                    val result = OnnxTensor.createTensor(env, buf, longArrayOf(1, CHUNK.toLong(), Fbank.BINS.toLong()))
                        .use { encoder.run(state + ("x" to it)) }
                    last?.close()
                    last = result
                    val e = result.get(0) as OnnxTensor
                    val rows = e.info.shape[1].toInt()
                    out += FloatArray(rows * DIM).also { e.floatBuffer.get(it) }
                    frames += rows
                    state = stateNames.withIndex().associate { (i, n) -> n to result.get(i + 1) as OnnxTensor }
                    at += CHUNK_STEP
                }
            } finally {
                last?.close()
                first.values.forEach { it.close() }
            }
            val all = floats(frames * DIM)
            out.forEach { all.put(it) }
            all.rewind()
            return OnnxTensor.createTensor(env, all, longArrayOf(frames.toLong(), DIM.toLong()))
        }

        private fun zeros(name: String): OnnxTensor {
            val info = encoder.inputInfo.getValue(name).info as TensorInfo
            val shape = info.shape.map { max(1L, it) }.toLongArray()
            val n = shape.fold(1L) { a, b -> a * b }.toInt()
            return if (info.type.name == "INT64") OnnxTensor.createTensor(env, LongBuffer.allocate(n), shape)
            else OnnxTensor.createTensor(env, floats(n), shape)
        }

        /** Log-probability of every token at every frame, after the sounds [a] and [b]. */
        private fun logProbs(a: Int, b: Int): Array<FloatArray> = cache.getOrPut(a * 1000L + b) {
            val d = OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(a.toLong(), b.toLong())), longArrayOf(1, 2))
                .use { y -> decoder.run(mapOf("y" to y)).use { r -> FloatArray(DIM).also { (r.get(0) as OnnxTensor).floatBuffer.get(it) } } }
            val rows = floats(frames * DIM)
            repeat(frames) { rows.put(d) }
            rows.rewind()
            OnnxTensor.createTensor(env, rows, longArrayOf(frames.toLong(), DIM.toLong())).use { dec ->
                joiner.run(mapOf("encoder_out" to encoded, "decoder_out" to dec)).use { r ->
                    val t = r.get(0) as OnnxTensor
                    val width = t.info.shape[1].toInt()
                    val buf = t.floatBuffer
                    Array(frames) {
                        val row = FloatArray(width).also { buf.get(it) }
                        val top = row.max()
                        var sum = 0.0
                        for (v in row) sum += exp((v - top).toDouble())
                        val norm = top + ln(sum).toFloat()
                        for (i in row.indices) row[i] -= norm
                        row
                    }
                }
            }
        }

        /** How well [phones] fit the whole recording: the log-likelihood over all timings. */
        fun fit(phones: List<String>): Double {
            var a = BLANK
            var b = BLANK
            var probs = logProbs(a, b)
            var now = DoubleArray(frames + 1)
            for (t in 0 until frames) now[t + 1] = now[t] + probs[t][BLANK]
            for (phone in phones) {
                val ids = ids(phone)
                val said = DoubleArray(frames) { t -> ids.fold(Double.NEGATIVE_INFINITY) { s, i -> addLogs(s, probs[t][i].toDouble()) } }
                a = b
                b = if (ids.size > 1) ids[1] else ids[0]
                probs = logProbs(a, b)
                val next = DoubleArray(frames + 1) { Double.NEGATIVE_INFINITY }
                for (t in 0 until frames) next[t + 1] = addLogs(next[t] + probs[t][BLANK], now[t] + said[t])
                now = next
            }
            return now[frames]
        }

        /** The sounds the model hears when it is not told the word. */
        fun guess(): List<String> {
            val out = ArrayList<String>()
            var a = BLANK
            var b = BLANK
            for (t in 0 until frames) {
                val row = logProbs(a, b)[t]
                val top = allSounds.maxBy { row[it] }
                if (row[top] > row[BLANK]) {
                    out += names.getValue(top)
                    a = b
                    b = top
                }
            }
            return out
        }

        override fun close() = encoded.close()
    }

    override fun close() {
        encoder.close(); decoder.close(); joiner.close()
    }

    private companion object {
        const val BLANK = 0
        const val DIM = 320
        const val CHUNK = 45
        const val CHUNK_STEP = 32
        const val LEAD = 4800     // 0.3 s
        const val TAIL = 12800    // 0.8 s

        fun addLogs(a: Double, b: Double): Double {
            val hi = max(a, b)
            if (hi == Double.NEGATIVE_INFINITY) return hi
            return hi + ln1p(exp(minOf(a, b) - hi))
        }
    }
}
