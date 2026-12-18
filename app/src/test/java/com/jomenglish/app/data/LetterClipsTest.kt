package com.jomenglish.app.data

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

    @Test fun allTwentySixLettersHaveClips() {
        val missing = ('a'..'z').filter { !File("src/main/res/raw/snd_$it.ogg").isFile }
        assertTrue("no clip for $missing", missing.isEmpty())
    }
}
