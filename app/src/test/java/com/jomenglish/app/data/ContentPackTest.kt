package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPackTest {

    @Test fun bundledContentPassesTheCheck() {
        assertEquals(emptyList<String>(), ContentCheck.problems(Content.bundled))
        assertTrue(Content.bundled.schema <= Content.SCHEMA)
    }

    @Test fun jsonRoundTripKeepsEverything() {
        val text = Content.json.encodeToString(ContentPack.serializer(), Content.bundled)
        assertEquals(Content.bundled, Content.parse(text))
    }

    @Test fun unknownFieldsAreIgnoredSoOldAppsReadNewerFiles() {
        val text = Content.bundledText.replaceFirst("{", "{\n  \"somethingNew\": [1, 2],")
        assertEquals(Content.bundled, Content.parse(text))
    }

    @Test fun brokenFilesAreRejected() {
        val b = Content.bundled
        val l = b.places[0].lessons[0]
        val badAnswer = l.copy(story = l.story.copy(questions = listOf(PictureQuestion("q", "q", listOf("x"), 3))))
        val badBlend = l.copy(phonics = l.phonics.copy(blendWords = listOf("zip")))
        fun with(lesson: Lesson) = b.copy(places = listOf(b.places[0].copy(lessons = listOf(lesson))), pokok = emptyList())
        assertTrue(ContentCheck.problems(with(badAnswer)).isNotEmpty())
        assertTrue(ContentCheck.problems(with(badBlend)).isNotEmpty())
        assertTrue(ContentCheck.problems(b.copy(schema = Content.SCHEMA + 1)).isNotEmpty())
        assertTrue(ContentCheck.problems(b.copy(places = emptyList(), pokok = emptyList())).isNotEmpty())
    }

    @Test fun switchingContentChangesWhatTheAppAndVoiceUse() {
        val b = Content.bundled
        try {
            val fixed = b.copy(version = b.version + 1,
                pronounce = b.pronounce.copy(respellings = b.pronounce.respellings + ("Adam" to "Ah-dahm")))
            Content.use(fixed)
            assertEquals(b.version + 1, Content.pack.version)
            assertEquals("Ah-dahm has a ball.", com.jomenglish.app.audio.Pronounce.forSpeech("Adam has a ball.").text)
        } finally {
            Content.use(b)
        }
    }
}
