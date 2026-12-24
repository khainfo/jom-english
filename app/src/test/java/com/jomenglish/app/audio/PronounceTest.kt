package com.jomenglish.app.audio

import com.jomenglish.app.data.Content
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PronounceTest {

    private fun words(s: String) = s.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

    @Test fun weakWordsAreNeverSpokenAlone() {
        for (w in listOf("the", "The", "a", "A", "an")) {
            val said = Pronounce.single(w)
            assertTrue("'$w' -> '$said'", words(said).size >= 2)
        }
    }

    @Test fun clipNamesAreForSingleWordsOnly() {
        assertEquals("w_red", Pronounce.clipName("red."))
        assertEquals("w_earth", Pronounce.clipName("Earth"))
        for (w in listOf("the", "A", "ice cream", "T-shirt", "Adam's", "", "?")) {
            assertEquals("'$w'", null, Pronounce.clipName(w))
        }
    }

    @Test fun trickyWordsThatAreWeakGetAPhrase() {
        val tricky = Content.lessons.flatMap { it.phonics.trickyWords }
        for (w in tricky) {
            val said = Pronounce.single(w)
            if (Pronounce.isWeakWord(w)) assertTrue("$w -> $said", words(said).size >= 2)
        }
        assertEquals("eye", Pronounce.single("I"))
    }

    @Test fun tappingAWeakWordInAStoryReadsItWithItsNeighbour() {
        for (lesson in Content.lessons) for (page in lesson.story.pages) {
            val tokens = page.text.split(" ")
            tokens.forEachIndexed { i, t ->
                val said = Pronounce.wordInContext(tokens, i)
                if (Pronounce.isWeakWord(t)) assertTrue("${page.text} [$t] -> $said", words(said).size == 2)
                else assertEquals(Pronounce.single(t.trim('.', ',', '!', '?', '"')), said)
            }
        }
        assertEquals("The bag", Pronounce.wordInContext("The bag is red.".split(" "), 0))
        assertEquals("has a", Pronounce.wordInContext("Aina has a".split(" "), 2))
    }

    @Test fun malayNamesAreRespelledAndHighlightingMapsBack() {
        val text = "Mei Ling is at the pasar malam with Mum."
        val s = Pronounce.forSpeech(text)
        assertEquals("May Ling is at the pahsar mahlahm with Mum.", s.text)
        assertEquals(s.text.length, s.toOriginal.size)
        // "is" in the spoken text maps back to "is" in the shown text.
        assertEquals(text.indexOf(" is ") + 1, s.originalIndex(s.text.indexOf(" is ") + 1))
        assertEquals(text.indexOf("with"), s.originalIndex(s.text.indexOf("with")))
        // Whole-word matches only.
        assertEquals("I want a wand.", Pronounce.forSpeech("I want a wand.").text)
        assertEquals("Ah-eena's bag", Pronounce.forSpeech("Aina's bag").text)
    }

    @Test fun plainEnglishIsUnchanged() {
        val s = Pronounce.forSpeech("The cat is small.")
        assertEquals("The cat is small.", s.text)
        assertFalse(s.toOriginal.withIndex().any { (i, v) -> i != v })
    }

    @Test fun highlightFollowsTheWordBeingHeard() {
        val iceCream = Highlight("ice cream")
        assertEquals(Highlight("ice cream", 0..2), Pronounce.highlightAt(iceCream, "ice cream", 0))
        assertEquals(Highlight("ice cream", 4..8), Pronounce.highlightAt(iceCream, "ice cream", 4))
        assertEquals(Highlight("cat"), Pronounce.highlightAt(Highlight("cat"), "cat", 0))
    }

    @Test fun weakWordIsNotLitWhileItsHelperWordIsRead() {
        assertEquals(Highlight("the"), Pronounce.highlightAt(Highlight("the"), "the bag", 0))
        assertEquals(null, Pronounce.highlightAt(Highlight("the"), "the bag", 4))
        assertEquals(Highlight("I"), Pronounce.highlightAt(Highlight("I"), "eye", 0))
    }

    @Test fun oneLetterStaysLitWhileItsExampleWordIsRead() {
        val secondD = Highlight("dad", 2..2)
        assertEquals(secondD, Pronounce.highlightAt(secondD, "duck. duck.", 6))
    }
}
