package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Everything the app asks for in Say it. */
fun sayItTexts(): List<String> = Content.lessons.flatMap { l -> l.sentences.map { it.text }.ifEmpty { l.words.map { it.en } } }

class PhonesTest {
    /** If this fails, run tools/pronunciation/make_say_phones.py. */
    @Test fun everySayItWordHasItsSounds() = sayItTexts().forEach { assertNotNull(it, SayPhones.of(it)) }

    @Test fun theRInCarMayBeLeftOut() {
        assertEquals(listOf("K AA|AO R", "K AA|AO"), SayPhones.of("Car")!!.map { it.joinToString(" ") })
        assertEquals(1, SayPhones.of("red")!!.size)
        assertNull(SayPhones.of("a zzyzx"))
    }

    private fun blends() = Content.lessons.flatMap { BlendWord.of(it.phonics, Content.soundsByKey) }

    @Test fun everyLessonSoundAndBlendWordCanBeRated() {
        Content.lessons.flatMap { it.phonics.sounds }.forEach { assertNotNull("${it.key} in ${it.exampleWord}", Phones.forLetter(it)) }
        blends().forEach { w ->
            val t = Phones.forBlend(w)
            assertNotNull(w.text, t)
            assertEquals(w.text, t!!.phones.size, Phones.tilesOf(w).size)
        }
    }

    @Test fun theLettersOwnSoundIsJudged() {
        val x = Phones.forLetter(LetterSound("x", "box", ""))!!
        assertEquals(listOf("K", "S"), x.focus.map { x.phones[it] })
        assertNull(Phones.forLetter(LetterSound("s", "a new word", "")))
    }

    private fun rating(vararg margins: Double, distance: Double = 0.0, focus: Boolean = true): Rating {
        val phones = List(margins.size) { "S" }
        val t = SayTarget("", if (focus) phones else phones + "T", phones.indices.toList())
        return Rating.of(t, margins.mapIndexed { i, m -> SoundResult(i, "S", m, "T") }, distance)
    }

    @Test fun starsAreGentleAndNeverZero() {
        assertEquals(5, rating(1.0, 2.0, -0.5).stars)
        assertEquals(4, rating(1.0, 2.0, -2.0).stars)
        assertEquals(3, rating(1.0, 2.0, -4.0).stars)
        assertEquals(2, rating(-5.0, 2.0, -4.0).stars)
        assertEquals(1, rating(-5.0, -3.0, -4.0).stars)
        assertEquals(1, rating(1.0, 1.0, distance = 30.0).stars)
        // Letter pages: one judged sound, and the rest of the word.
        assertEquals(5, rating(1.0, distance = 3.0, focus = false).stars)
        assertEquals(3, rating(1.0, distance = 9.0, focus = false).stars)
        assertEquals(3, rating(-4.0, distance = 5.0, focus = false).stars)
        assertEquals(2, rating(-4.0, distance = 9.0, focus = false).stars)
    }

    @Test fun soundsAreSpeltForParents() {
        assertEquals("o", Phones.spell("AA|AO"))
        assertEquals("p", Phones.spell("P"))
        assertTrue(Phones.spell("TH") != Phones.spell("DH"))
    }
}
