package com.jomenglish.app.data

import kotlin.random.Random

/** The bonus games. Nobody can lose, and they don't change stars or the review queue. */
enum class MiniGame { BALLOONS, MEMORY }

/** Balloon pop: hear [target], pop the balloon that shows it. */
data class BalloonRound(val target: Word, val options: List<Word>)

/** One card in the memory game: the picture or the written word. */
data class MemoryCard(val word: Word, val isPicture: Boolean)

object GameBuilder {
    const val BALLOONS = 4

    /** Lessons take turns, so the child meets both games. */
    fun gameFor(lesson: Lesson): MiniGame =
        if (Content.lessons.indexOfFirst { it.id == lesson.id } % 2 == 0) MiniGame.BALLOONS else MiniGame.MEMORY

    /** Words for a free game: a mix from the lessons the child has finished. */
    fun learnedWords(profile: Profile, random: Random = Random.Default, count: Int = 5): List<Word> =
        Content.lessons.filter { it.id in profile.completedLessons }.flatMap { it.words }
            .distinctBy { it.id }.shuffled(random)
            .distinctBy { it.pic }.distinctBy { it.en }.take(count)

    fun balloons(words: List<Word>, random: Random = Random.Default): List<BalloonRound> =
        words.shuffled(random).map { target ->
            val others = (words.shuffled(random) + Content.wordsById.values.shuffled(random))
                .filter { it.pic != target.pic && it.en != target.en }
                .distinctBy { it.pic }.take(BALLOONS - 1)
            BalloonRound(target, (others + target).shuffled(random))
        }

    /** [pairs] picture and word pairs, face down. Short words first: long ones are hard to read on a small card. */
    fun memory(words: List<Word>, pairs: Int, random: Random = Random.Default): List<MemoryCard> =
        words.distinctBy { it.pic }.distinctBy { it.en }.shuffled(random)
            .sortedBy { w -> w.en.split(" ").maxOf { it.length } > 8 }
            .take(pairs)
            .flatMap { listOf(MemoryCard(it, true), MemoryCard(it, false)) }
            .shuffled(random)
}
