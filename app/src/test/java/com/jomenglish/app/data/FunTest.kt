package com.jomenglish.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FunTest {

    @Test fun praiseUsesEveryLineBeforeAnyComesBack() {
        val picker = PraisePicker(Random(1))
        val first = List(Praise.correct.size) { picker.next(Praise.correct) }
        assertEquals(Praise.correct.size, first.toSet().size)
    }

    @Test fun praiseNeverRepeatsTwiceRunning() {
        repeat(50) { seed ->
            val picker = PraisePicker(Random(seed))
            var last = ""
            repeat(200) { n ->
                val lists = listOf(Praise.correct, Praise.nearly, Praise.tryAgain)
                val line = picker.next(lists[(n * 7 + seed) % 3], listening = n % 2 == 0).en
                assertNotEquals(last, line)
                last = line
            }
        }
    }

    @Test fun listeningPraiseOnlyAfterListening() {
        val picker = PraisePicker(Random(2))
        repeat(200) { assertTrue(!picker.next(Praise.correct, listening = false).forListening) }
    }

    @Test fun streakCheersAtMilestonesOnly() {
        assertEquals("Three in a row!", Praise.streak(3)?.en)
        assertNull(Praise.streak(1))
        assertNull(Praise.streak(4))
    }

    @Test fun everyLessonHasAFairGame() {
        for (lesson in Content.lessons) {
            val rounds = GameBuilder.balloons(lesson.words, Random(3))
            assertEquals(lesson.words.toSet(), rounds.map { it.target }.toSet())
            for (r in rounds) {
                assertEquals(lesson.id, GameBuilder.BALLOONS, r.options.map { it.pic }.toSet().size)
                assertEquals(1, r.options.count { it == r.target })
            }
            for (pairs in 3..4) {
                val cards = GameBuilder.memory(lesson.words, pairs, Random(3))
                assertEquals(lesson.id, pairs * 2, cards.size)
                assertTrue(cards.groupBy { it.word.id }.values.all { c -> c.size == 2 && c.count { it.isPicture } == 1 })
            }
        }
        assertEquals(MiniGame.entries.toSet(), Content.lessons.take(2).map { GameBuilder.gameFor(it) }.toSet())
    }

    @Test fun freeGamesUseOnlyFinishedLessons() {
        val lesson = Content.lessons.first()
        val p = Profile("1", "Nina", "🐱", Band.TUNAS, completedLessons = mapOf(lesson.id to 1))
        assertEquals(lesson.words.toSet(), GameBuilder.learnedWords(p, Random(4)).toSet())
    }

    @Test fun crownComesOnlyWithThePrincess() {
        fun child(words: Int) = Profile("1", "Nina", "🐱", Band.TUNAS,
            completedLessons = Content.lessons.associate { it.id to 3 },
            cards = (1..words).associate { "w$it" to ReviewCard(1, 0) })
        assertTrue(!child(Buddy.CROWN_WORDS - 1).canWear(Accessories.crown))
        assertTrue(child(Buddy.CROWN_WORDS).canWear(Accessories.crown))
    }

    @Test fun everyAccessoryCanBeReached() {
        assertEquals(Accessories.all.size, Accessories.all.map { it.id }.toSet().size)
        // Without the ages 9-10 lessons, so a younger child can earn them all.
        val most = Content.pack.places.flatMap { it.lessons }.size * 3
        assertTrue(Accessories.all.all { it.stars <= most })
    }

    @Test fun accessoriesForDifferentSpotsGoOnTogether() {
        val nina = Profile("1", "Nina", "🐱", Band.TUNAS)
        val firstTwo = Accessories.all.take(2).fold(nina) { p, item -> p.wear(item) }
        assertEquals(setOf("bow", "pearls"), firstTwo.worn)
        // A second necklace takes the place of the first, and the bow stays.
        val changed = firstTwo.wear(Accessories.find("heart_necklace")!!)
        assertEquals(setOf("bow", "heart_necklace"), changed.worn)
        assertEquals(setOf("bow"), changed.takeOff(Accessories.find("heart_necklace")!!).worn)
    }

    @Test fun oldHatsAreKept() {
        listOf("🎀", "👒", "🎩", "🌺", "🎓", "🦋", "🌟", "👑").forEach {
            assertTrue(it, Accessories.find(Accessories.fromOldHat(it).single()) != null)
        }
        assertEquals(emptySet<String>(), Accessories.fromOldHat(""))
    }
}
