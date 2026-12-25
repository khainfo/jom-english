package com.jomenglish.app.audio

import com.jomenglish.app.data.Phones
import com.jomenglish.app.data.SayItScore
import com.jomenglish.app.data.SayPhones
import com.jomenglish.app.data.SayTarget
import com.jomenglish.app.data.sayItTexts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Runs the real speech model on real voices (Speech Commands, see tools/pronunciation). */
class SoundJudgeTest {
    private val judge = SoundJudge { File("src/main/assets/speech/$it").readBytes() }

    private fun clip(name: String): ShortArray {
        val b = File("src/test/resources/speech/$name.wav").readBytes()
        val s = ByteBuffer.wrap(b, 44, b.size - 44).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        return ShortArray(s.remaining()).also { s.get(it) }
    }

    private fun rate(clip: String, phones: String) =
        judge.rate(clip(clip), phones.split(" ").let { SayTarget(clip, it, it.indices.toList()) })

    @Test fun rightWordsGetFiveStars() {
        for ((word, phones) in listOf("three" to "TH R IY", "tree" to "T R IY", "bed" to "B EH D", "six" to "S IH K S")) {
            val r = rate(word, phones)
            assertEquals("$word: $r", 5, r.stars)
        }
    }

    @Test fun aSwappedSoundIsFoundAndNamed() {
        val r = rate("tree", "TH R IY")
        assertEquals("$r", 3, r.stars)
        assertEquals("TH", r.missed.single().phone)
        assertEquals("T", r.missed.single().other)
        assertEquals("AE", rate("bed", "B AE D").missed.single().phone)
    }

    @Test fun anotherWordGetsOneStar() {
        assertEquals(1, rate("six", "B EH D").stars)
        assertEquals(1, rate("bed", "S IH K S").stars)
    }

    @Test fun sayItStarsFollowTheWord() {
        fun stars(clip: String, text: String) =
            SayPhones.of(text)!!.let { SayItScore.stars(judge.distance(clip(clip), it), it[0].size) }
        for (word in listOf("six", "three", "tree")) assertEquals(word, 3, stars(word, word))
        assertEquals(1, stars("six", "banana"))
        assertEquals(1, stars("bed", "six"))
        assertEquals(1, stars("three", "We often play chess."))
    }

    @Test fun everySayItSoundIsKnownToTheModel() {
        val known = Phones.vowels + Phones.consonants
        for (text in sayItTexts()) for (p in SayPhones.of(text)!!.flatten().flatMap { it.split("|") }) assertTrue("$p in $text", p in known)
    }

    @Test fun oddRecordingsDoNotCrash() {
        val t = SayTarget("bee", listOf("B", "IY"), listOf(0, 1))
        assertEquals(1, judge.rate(ShortArray(0), t).stars)
        assertTrue(judge.rate(ShortArray(16000) { (it * 7919 % 2000 - 1000).toShort() }, t).stars in 1..5)
    }

    @Test fun everySoundTheAppUsesIsKnownToTheModel() {
        val tokens = File("src/main/assets/speech/tokens.txt").readLines().map { it.substringBefore(" ") }.toSet()
        for (p in Phones.vowels) for (s in 0..2) assertTrue(p, "$p$s" in tokens)
        for (p in Phones.consonants) assertTrue(p, p in tokens)
    }
}
