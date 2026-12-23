package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressTest {

    @Test fun reviewIntervalsAre1_3_7_14() {
        var card = Review.introduce(today = 100)
        assertEquals(101, card.dueDay)
        val dues = mutableListOf<Long>()
        var day = 101L
        repeat(3) {
            card = Review.answer(card, correct = true, today = day)
            dues += card.dueDay - day
            day = card.dueDay
        }
        // 1 day after first meeting the word, then 3, 7 and 14 days
        assertEquals(listOf(3L, 7L, 14L), dues)
        card = Review.answer(card, correct = true, today = day)
        assertEquals(Review.MASTERED_BOX, card.box)
    }

    @Test fun missSendsWordBackToTomorrow() {
        val card = Review.answer(ReviewCard(box = 3, dueDay = 50), correct = false, today = 50)
        assertEquals(ReviewCard(0, 51), card)
    }

    @Test fun dueListSkipsFutureAndMastered() {
        val cards = mapOf(
            "a" to ReviewCard(0, 10), "b" to ReviewCard(2, 12),
            "c" to ReviewCard(4, 5), "d" to ReviewCard(1, 9),
        )
        assertEquals(listOf("d", "a"), Review.due(cards, today = 10))
    }

    @Test fun sayItScoreIsGentle() {
        assertEquals(3, SayItScore.stars("sheep", listOf("sheep")))
        assertEquals(3, SayItScore.stars("bag", listOf("my bag")))
        assertEquals(2, SayItScore.stars("teacher", listOf("teacha")))
        assertEquals(1, SayItScore.stars("banana", listOf("hello")))
        assertEquals(1, SayItScore.stars("banana", emptyList()))
    }

    @Test fun numbersHeardAsDigitsOrSoundAlikesCount() {
        assertEquals(3, SayItScore.stars("two", listOf("2")))
        assertEquals(3, SayItScore.stars("two", listOf("to")))
        assertEquals(3, SayItScore.stars("four", listOf("for")))
        assertEquals(3, SayItScore.stars("ten", listOf("10")))
        assertEquals(1, SayItScore.stars("seven", listOf("4")))
        assertEquals(3, SayItScore.stars("T-shirt", listOf("t shirt")))
        assertEquals(3, SayItScore.stars("T-shirt", listOf("T-shirt")))
    }

    @Test fun lessonsUnlockInOrder() {
        val p = Profile("1", "Aina", "🐱", Band.TUNAS)
        assertTrue(p.isUnlocked("school1"))
        assertFalse(p.isUnlocked("school2"))
        val done = p.copy(completedLessons = mapOf("school1" to 3))
        assertTrue(done.isUnlocked("school2"))
        assertEquals("school2", done.nextLesson?.id)
        assertEquals(listOf("s", "a", "t"), done.soundsMastered)
    }

    @Test fun aParentCanUnlockEveryLesson() {
        for (band in Band.entries) {
            val open = Profile("1", "Aina", "🐱", band, allUnlocked = true)
            Content.lessons.forEach { assertTrue(it.id, open.isUnlocked(it.id)) }
            assertFalse(open.isUnlocked("no-such-lesson"))
            assertEquals("the suggested lesson stays the same",
                open.copy(allUnlocked = false).nextLesson?.id, open.nextLesson?.id)
        }
    }

    @Test fun lockingAgainKeepsFinishedLessonsOpen() {
        val far = Content.lessons[30].id
        val p = Profile("1", "Aina", "🐱", Band.TUNAS, completedLessons = mapOf(far to 3))
        assertTrue(p.isUnlocked(far))
        assertFalse(p.isUnlocked(Content.lessons[29].id))
    }

    @Test fun starsFromAccuracy() {
        assertEquals(3, lessonStars(10, 11))
        assertEquals(2, lessonStars(7, 11))
        assertEquals(1, lessonStars(2, 11))
    }
}
