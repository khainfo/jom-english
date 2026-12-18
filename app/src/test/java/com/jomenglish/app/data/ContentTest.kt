package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ContentTest {

    @Test fun blendWordsOnlyUseTaughtSounds() {
        for (lesson in Content.lessons) {
            val taught = Content.soundsTaughtThrough(lesson)
            for (word in lesson.phonics.blendWords) {
                val missing = word.map { it.toString() }.filter { it !in taught }
                assertTrue("${lesson.id}: '$word' uses untaught $missing", missing.isEmpty())
            }
        }
    }

    @Test fun phonicsStepsAreInOrder() {
        assertEquals((1..Content.lessons.size).toList(), Content.lessons.map { it.phonics.number })
        assertEquals(listOf("s", "a", "t", "p", "i", "n"),
            Content.lessons.take(2).flatMap { l -> l.phonics.sounds.map { it.letter } })
    }

    @Test fun wordIdsAreConsistent() {
        val all = Content.lessons.flatMap { l -> l.words + l.pairs.flatMap { listOf(it.a, it.b) } }
        all.groupBy { it.id }.forEach { (id, ws) ->
            assertEquals("word id $id is used for different words", 1, ws.distinct().size)
        }
    }

    @Test fun lessonsAreWellFormed() {
        val ids = Content.lessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (l in Content.lessons) {
            assertEquals(l.id, 5, l.words.size)
            assertTrue(l.id, l.pairs.size >= 2 && l.patterns.size >= 2)
            assertTrue(l.id, l.story.pages.isNotEmpty())
            l.story.questions.forEach { assertTrue(l.id, it.answerIndex in it.options.indices) }
            l.patterns.forEach { assertTrue(l.id, it.correct != it.wrong) }
        }
    }

    @Test fun playRoundHasEveryActivityAndValidOptions() {
        val lesson = Content.lessons[2]
        val items = PlayBuilder.forLesson(lesson, dueReview = listOf("bag", "pencil"), random = Random(1))
        assertEquals(5 + 2 + 2 + 2, items.size)
        items.filterIsInstance<PlayItem.ListenPoint>().forEach {
            assertEquals(3, it.options.size)
            assertEquals(1, it.options.count { o -> o.pic == it.target.pic })
        }
        assertEquals(2, items.filterIsInstance<PlayItem.ListenPoint>().count { it.isReview })
    }
}
