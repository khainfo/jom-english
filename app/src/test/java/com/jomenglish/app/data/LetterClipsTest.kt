package com.jomenglish.app.data

import com.jomenglish.app.audio.Pronounce
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every letter sound in the bundled lessons has a recorded clip in res/raw. */
class LetterClipsTest {

    @Test fun everyBundledLetterSoundHasAClip() {
        val raw = File("src/main/res/raw")
        val missing = Content.lessons
            .flatMap { it.phonics.sounds }
            .map { it.audio }
            .distinct()
            .filter { !File(raw, "$it.ogg").isFile }
        assertTrue("no clip for $missing (see tools/letter-sounds)", missing.isEmpty())
    }

    /** Every word clip can be found from a lesson word, so none is dead weight. */
    @Test fun everyWordClipIsSpokenSomewhere() {
        val spoken = Content.lessons.flatMap { l ->
            l.words.map { it.en } + l.phonics.sounds.map { it.exampleWord } + l.phonics.trickyWords +
                BlendWord.of(l.phonics, Content.soundsByKey).map { it.text } +
                l.pairs.flatMap { listOf(it.a.en, it.b.en) } +
                l.story.pages.flatMap { it.text.split(" ") }
        }.mapNotNull { Pronounce.clipName(it) }.toSet()
        val clips = File("src/main/res/raw").list().orEmpty().filter { it.startsWith("w_") }.map { it.removeSuffix(".ogg") }
        assertTrue("only ${clips.size} word clips", clips.size > 400)
        assertTrue("never spoken: ${clips - spoken}", spoken.containsAll(clips))
    }

    @Test fun allTwentySixLettersHaveClips() {
        val missing = ('a'..'z').filter { !File("src/main/res/raw/snd_$it.ogg").isFile }
        assertTrue("no clip for $missing", missing.isEmpty())
    }
}
