package com.jomenglish.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EndpointerTest {
    /** Feeds one level per 20 ms block; returns how many blocks it took to stop. */
    private fun run(e: Endpointer, levels: Sequence<Int>): Int {
        levels.forEachIndexed { i, v -> if (e.add(ShortArray(320) { (if (it % 2 == 0) v else -v).toShort() })) return i + 1 }
        return -1
    }

    @Test fun stopsSoonAfterTheChildStops() {
        val e = Endpointer()
        val n = run(e, sequence { repeat(50) { yield(40) }; repeat(30) { yield(3000) }; while (true) yield(40) })
        assertEquals(50, e.first)
        assertEquals(79, e.last)
        assertTrue("$n", n in 120..130)
    }

    @Test fun hearsAChildWhoStartsAtOnce() {
        val e = Endpointer()
        run(e, sequence { repeat(30) { yield(3000) }; while (true) yield(40) })
        assertEquals(0, e.first)
    }

    @Test fun silenceClicksAndNoiseEnd() {
        val quiet = Endpointer()
        assertEquals(250, run(quiet, sequence { while (true) yield(30) }))
        assertEquals(-1, quiet.first)
        val click = Endpointer()
        run(click, sequence { repeat(20) { yield(30) }; repeat(2) { yield(9000) }; while (true) yield(30) })
        assertEquals(-1, click.first)
        assertEquals(400, run(Endpointer(), sequence { while (true) yield(5000) }))
    }
}
