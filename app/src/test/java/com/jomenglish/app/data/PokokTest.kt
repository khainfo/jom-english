package com.jomenglish.app.data

import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lessons for ages 9 to 10, and keeping apps older than 0.8.0 working. */
class PokokTest {
    private val pokok = Content.bundled.pokok.flatMap { it.lessons }
    private val younger = Content.bundled.places.flatMap { it.lessons }

    @Test fun oneLessonForEachUnitOfYear3AndYear4() {
        assertEquals(List(10) { "Year 3" } + List(10) { "Year 4" }, pokok.map { it.kssrYear })
        assertTrue(Content.bundled.pokok.all { it.band == Band.POKOK })
    }

    /** Older apps read only "places", and stop at a band or trouble spot they don't know. */
    @Test fun appsBefore080CanStillReadPlaces() {
        val bands = setOf("TUNAS", "PUCUK")
        val spots = setOf("VOWEL_LENGTH", "FINAL_SOUND", "PLURAL_S", "VERB_BE", "ARTICLES", "TH_SOUND")
        val places = Content.json.parseToJsonElement(Content.bundledText).jsonObject["places"]!!.jsonArray
        for (p in places) {
            assertTrue(p.jsonObject["band"]!!.jsonPrimitive.content in bands)
            for (l in p.jsonObject["lessons"]!!.jsonArray) for (key in listOf("pairs", "patterns")) {
                l.jsonObject[key]!!.jsonArray.forEach {
                    assertTrue(it.jsonObject["spot"]!!.jsonPrimitive.content in spots)
                }
            }
        }
        assertEquals(emptyList<String>(), ContentCheck.problems(Content.bundled.copy(pokok = emptyList())))
    }

    @Test fun pokokPlacesInTheWrongListAreRejected() {
        val b = Content.bundled
        assertTrue(ContentCheck.problems(b.copy(places = b.places + b.pokok, pokok = emptyList())).isNotEmpty())
        assertTrue(ContentCheck.problems(b.copy(places = b.places.drop(1), pokok = b.pokok + b.places[0])).isNotEmpty())
    }

    @Test fun eachWordIsSaidInItsOwnSentence() {
        for (l in pokok) {
            assertEquals(l.id, l.words.size, l.sentences.size)
            l.words.zip(l.sentences).forEach { (w, s) ->
                assertTrue("${l.id}: '${w.en}' is not in '${s.text}'", s.text.contains(w.en, ignoreCase = true))
            }
        }
    }

    @Test fun pokokLessonsAreCompleteAndFitTheScreen() {
        for (l in pokok) {
            assertEquals(l.id, 5, l.words.map { it.pic }.toSet().size)
            assertEquals(l.id, 4, l.patterns.size)
            assertEquals(l.id, 6, l.story.pages.size)
            assertEquals(l.id, 3, l.story.questions.size)
            l.story.pages.forEach { assertTrue("${l.id}: '${it.text}' is long", it.text.split(" ").size <= 14) }
            l.story.questions.forEach { assertEquals(l.id, 3, it.options.toSet().size) }
        }
        val stickers = Content.bundled.allPlaces.flatMap { it.lessons }.map { it.sticker }
        assertEquals("each sticker belongs to one lesson", stickers.size, stickers.toSet().size)
    }

    @Test fun aPokokChildStartsAtTheFirstPokokLesson() {
        val child = Profile("1", "Nina", "🐱", Band.POKOK)
        assertEquals(pokok[0].id, child.nextLesson?.id)
        assertTrue(child.isUnlocked(pokok[0].id))
        assertFalse(child.isUnlocked(pokok[1].id))
        assertTrue("younger lessons stay open", child.isUnlocked(younger[0].id))
        assertEquals(Band.POKOK, Content.placesFor(Band.POKOK).first().band)

        val one = child.copy(completedLessons = mapOf(pokok[0].id to 3))
        assertTrue(one.isUnlocked(pokok[1].id))
        assertEquals(pokok[1].id, one.nextLesson?.id)

        val all = child.copy(completedLessons = pokok.associate { it.id to 3 })
        assertEquals("then the younger lessons", younger[0].id, all.nextLesson?.id)
    }

    @Test fun youngerChildrenReachPokokOnlyAfterTheirOwnLessons() {
        val child = Profile("1", "Adam", "🐯", Band.PUCUK)
        assertFalse(child.isUnlocked(pokok[0].id))
        val done = child.copy(completedLessons = younger.associate { it.id to 3 })
        assertTrue(done.isUnlocked(pokok[0].id))
        assertNotNull(done.nextLesson)
        assertEquals(pokok[0].id, done.nextLesson?.id)
    }

    @Test fun sentencesAreScoredByTheWordsHeard() {
        val s = "He goes to karate twice a week."
        assertEquals(3, SayItScore.stars(s, listOf("he goes to karate twice a week")))
        assertEquals(3, SayItScore.stars(s, listOf("he go to karate twice a week")))
        assertEquals(2, SayItScore.stars(s, listOf("he goes to karate")))
        assertEquals(1, SayItScore.stars(s, listOf("good morning")))
        assertEquals(1, SayItScore.stars(s, emptyList()))
    }
}
