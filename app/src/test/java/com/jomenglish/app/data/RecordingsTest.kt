package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RecordingsTest {
    @get:Rule val temp = TemporaryFolder()
    private var time = 100L * 86_400_000
    private val voice = ShortArray(800) { it.toShort() }

    @Test fun keepsNewestFirstWithTheMissedSounds() {
        val r = Recordings(temp.root) { time }
        r.add("1", "ship", voice, Rating(2, listOf(SoundResult(0, "SH", -4.0, "S"), SoundResult(1, "IH", 2.0, "EH"))))
        r.add("1", "shop", voice, null)
        assertEquals(listOf("shop", "ship"), r.list("1").map { it.word })
        assertEquals(0, r.list("1")[0].stars)
        assertEquals(listOf(Recording.Missed("sh", "s")), r.list("1")[1].missed)
        assertEquals(44L + 1600, r.file("1", r.list("1")[0]).length())
        assertEquals(5, r.list("1")[0].outOf)
        assertTrue(r.list("2").isEmpty())
    }

    @Test fun oldAndExtraRecordingsAreDeleted() {
        val r = Recordings(temp.root) { time }
        repeat(Recordings.MAX_EACH + 5) { r.add("1", "w$it", voice, null) }
        assertEquals(Recordings.MAX_EACH, r.list("1").size)
        assertEquals(Recordings.MAX_EACH + 1, temp.root.resolve("1").list()!!.size)
        time += 31L * 86_400_000
        assertTrue(r.list("1").isEmpty())
        assertEquals(1, temp.root.resolve("1").list()!!.size)
    }

    @Test fun recordingsFromBeforeFiveStarsKeepTheirThree() {
        val r = Recordings(temp.root) { time }
        r.add("1", "a", voice, null)
        val f = temp.root.resolve("1/index.json")
        f.writeText("""[{"id":$time,"word":"a","stars":3}]""")
        assertEquals(3, r.list("1").single().outOf)
    }

    @Test fun parentsCanDelete() {
        val r = Recordings(temp.root) { time }
        r.add("1", "a", voice, null); r.add("1", "b", voice, null)
        val b = r.list("1")[0]
        r.delete("1", b)
        assertFalse(r.file("1", b).exists())
        assertEquals(listOf("a"), r.list("1").map { it.word })
        r.deleteAll("1")
        assertFalse(temp.root.resolve("1").exists())
    }
}
