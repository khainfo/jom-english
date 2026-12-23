package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlendWordTest {
    private val sounds = Content.soundsByKey

    private fun step(blend: List<String> = emptyList(), split: List<String> = emptyList()) =
        PhonicsStep(1, emptyList(), blendWords = blend, soundWords = split, trickyWords = emptyList())

    @Test fun plainWordsGetOneTilePerLetter() {
        val dad = BlendWord.of(step(blend = listOf("dad")), sounds).single()
        assertEquals("dad", dad.text)
        assertEquals(listOf(0..0, 1..1, 2..2), dad.parts.map { it.range })
        assertEquals(listOf("snd_d", "snd_a", "snd_d"), dad.parts.map { it.sound?.audio })
    }

    @Test fun lettersThatShareASoundGetOneTile() {
        val (sheep, teeth) = BlendWord.of(step(blend = listOf("sit"), split = listOf("sh-ee-p", "t-ee-th")), sounds)
        assertEquals("sheep", sheep.text)
        assertEquals(listOf("sh", "ee", "p"), sheep.parts.map { it.letters })
        assertEquals(listOf(0..1, 2..3, 4..4), sheep.parts.map { it.range })
        assertEquals(listOf("snd_t", "snd_ee", "snd_th"), teeth.parts.map { it.sound?.audio })
    }

    @Test fun thisIsWrittenWithThButBuzzes() {
        val word = BlendWord.of(step(split = listOf("dh-i-s")), sounds).single()
        assertEquals("this", word.text)
        assertEquals("snd_dh", word.parts.first().sound?.audio)
        // The soft th keeps its own clip.
        assertEquals("snd_th", sounds.getValue("th").audio)
    }

    @Test fun soundWordsMayOnlyUseTaughtSounds() {
        val b = Content.bundled
        val l = b.places[0].lessons[0]
        fun check(word: String) = ContentCheck.problems(b.copy(pokok = emptyList(), places = listOf(b.places[0].copy(
            lessons = listOf(l.copy(phonics = l.phonics.copy(soundWords = listOf(word))))))))
        assertEquals(emptyList<String>(), check("s-a-t"))
        assertTrue(check("sh-a-t").isNotEmpty())
    }

    /** Phones with an app before 0.6.0 split words by letter, so they must get plain words. */
    @Test fun lessonsWithSharedSoundsKeepPlainWordsForOlderApps() {
        val shared = Content.soundsByKey.keys.filter { it.length > 1 }
        for (l in Content.lessons.filter { it.phonics.soundWords.isNotEmpty() }) {
            assertTrue(l.id, l.phonics.blendWords.size >= 4)
            for (w in l.phonics.blendWords) assertTrue("${l.id}: $w", w.length <= 3 && shared.none { it in w })
            // Every new sound of the lesson is practised on the first four pages, the ones shown.
            val used = l.phonics.soundWords.take(4).flatMap { it.split("-") }
            l.phonics.sounds.forEach { assertTrue("${l.id}: ${it.key} is not practised", it.key in used) }
        }
    }
}
