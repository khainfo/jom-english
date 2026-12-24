package com.jomenglish.app.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

/**
 * Log-mel features exactly as the speech model was trained on (Kaldi's fbank:
 * 80 bins, 25 ms window, 10 ms step, 16 kHz, no dither, snip_edges = false).
 */
object Fbank {
    const val BINS = 80
    private const val WINDOW = 400
    private const val STEP = 160
    private const val FFT = 512
    private const val RATE = 16000.0

    private val window = DoubleArray(WINDOW) { (0.5 - 0.5 * cos(2 * PI * it / (WINDOW - 1))).pow(0.85) }

    private fun mel(hz: Double) = 1127.0 * ln(1 + hz / 700.0)

    /** For each mel bin, its weight for every FFT bin. */
    private val filters: Array<DoubleArray> = run {
        val low = mel(20.0)
        val step = (mel(RATE / 2 - 400) - low) / (BINS + 1)
        Array(BINS) { b ->
            val left = low + b * step
            DoubleArray(FFT / 2) { i ->
                val m = mel(i * RATE / FFT)
                val up = (m - left) / step
                val down = (left + 2 * step - m) / step
                max(0.0, minOf(up, down))
            }
        }
    }

    /** One row of [BINS] values for every 10 ms of [x] (samples from -1 to 1). */
    fun compute(x: FloatArray): Array<FloatArray> {
        val n = x.size
        val re = DoubleArray(FFT)
        val im = DoubleArray(FFT)
        return Array((n + STEP / 2) / STEP) { f ->
            val start = STEP * f + STEP / 2 - WINDOW / 2
            var mean = 0.0
            for (i in 0 until WINDOW) {
                var at = start + i
                while (at < 0 || at >= n) at = if (at < 0) -at - 1 else 2 * n - 1 - at
                re[i] = x[at].toDouble()
                mean += re[i]
            }
            mean /= WINDOW
            for (i in 0 until WINDOW) re[i] -= mean
            for (i in WINDOW - 1 downTo 1) re[i] -= 0.97 * re[i - 1]
            re[0] -= 0.97 * re[0]
            for (i in 0 until WINDOW) re[i] *= window[i]
            re.fill(0.0, WINDOW, FFT)
            im.fill(0.0)
            fft(re, im)
            FloatArray(BINS) { b ->
                val w = filters[b]
                var e = 0.0
                for (i in w.indices) if (w[i] != 0.0) e += w[i] * (re[i] * re[i] + im[i] * im[i])
                ln(max(e, 1.1920929e-7)).toFloat()
            }
        }
    }

    private fun fft(re: DoubleArray, im: DoubleArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) {
                re[i] = re[j].also { re[j] = re[i] }
                im[i] = im[j].also { im[j] = im[i] }
            }
        }
        var len = 2
        while (len <= n) {
            val half = len / 2
            for (k in 0 until half) {
                val c = cos(-2 * PI * k / len)
                val s = sin(-2 * PI * k / len)
                var i = k
                while (i < n) {
                    val o = i + half
                    val tr = re[o] * c - im[o] * s
                    val ti = re[o] * s + im[o] * c
                    re[o] = re[i] - tr; im[o] = im[i] - ti
                    re[i] += tr; im[i] += ti
                    i += len
                }
            }
            len *= 2
        }
    }
}
