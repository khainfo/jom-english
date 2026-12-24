package com.jomenglish.app.audio

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Finds where the child starts and stops talking, from 20 ms blocks of sound. */
class Endpointer {
    private var block = 0
    private var loudRun = 0
    private var quietest = Double.MAX_VALUE

    /** First and last block with speech, or -1 before anything is said. */
    var first = -1
        private set
    var last = -1
        private set

    /** Adds one block. True when it is time to stop recording. */
    fun add(samples: ShortArray, n: Int = samples.size): Boolean {
        var sum = 0.0
        for (i in 0 until n) sum += samples[i].toDouble() * samples[i]
        val level = sqrt(sum / max(1, n))
        // A block of pure zeros is the microphone warming up, not a quiet room.
        if (level > 1) quietest = min(quietest, level)
        // The limits keep a silent room from making every rustle count, and a
        // child who talks at once from being taken for the room's own noise.
        val loud = level > (quietest * 3).coerceIn(MIN_LEVEL, MAX_LEVEL)
        loudRun = if (loud) loudRun + 1 else 0
        if (loudRun >= SPEECH_BLOCKS) {
            if (first < 0) first = block - SPEECH_BLOCKS + 1
            last = block
        }
        block++
        return when {
            first < 0 -> block >= WAIT_BLOCKS
            else -> block - last > QUIET_BLOCKS || block >= MAX_BLOCKS
        }
    }

    companion object {
        const val BLOCK = 320                 // samples: 20 ms at 16 kHz
        private const val SPEECH_BLOCKS = 4   // 80 ms, so a tap or a click is not speech
        private const val QUIET_BLOCKS = 45   // 0.9 s of quiet ends the recording
        private const val WAIT_BLOCKS = 250   // 5 s to start talking
        private const val MAX_BLOCKS = 400    // 8 s in all
        private const val MIN_LEVEL = 200.0
        private const val MAX_LEVEL = 1200.0
    }
}
