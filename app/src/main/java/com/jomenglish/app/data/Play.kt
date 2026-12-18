package com.jomenglish.app.data

import kotlin.random.Random

/** One question in the Play step. */
sealed class PlayItem {
    /** Word id that goes into the review queue, if any. */
    abstract val wordId: String?

    /** Hear a word, tap the right picture (no reading needed). */
    data class ListenPoint(val target: Word, val options: List<Word>, val isReview: Boolean) : PlayItem() {
        override val wordId get() = target.id
    }

    /** Hear one of two near-identical words, tap the right picture. */
    data class SoundTwin(val pair: MinimalPair, val target: Word) : PlayItem() {
        override val wordId get() = target.id
        val options get() = listOf(pair.a, pair.b)
    }

    /** Pick the sentence that matches the picture. */
    data class Pattern(val q: PatternQuestion, val options: List<String>) : PlayItem() {
        override val wordId: String? get() = null
    }
}

object PlayBuilder {

    fun forLesson(lesson: Lesson, dueReview: List<String>, random: Random = Random.Default): List<PlayItem> {
        val pool = Content.wordsById.values.toList()
        val items = mutableListOf<PlayItem>()
        lesson.words.forEach { items += listenPoint(it, lesson.words + pool, random, isReview = false) }
        lesson.pairs.forEach { p -> items += PlayItem.SoundTwin(p, if (random.nextBoolean()) p.a else p.b) }
        lesson.patterns.forEach { q -> items += PlayItem.Pattern(q, listOf(q.correct, q.wrong).shuffled(random)) }
        val lessonWordIds = lesson.words.map { it.id }.toSet()
        dueReview.filter { it !in lessonWordIds }.take(3).mapNotNull { Content.wordsById[it] }
            .forEach { items += listenPoint(it, pool, random, isReview = true) }
        return items.shuffled(random)
    }

    /** A review-only round from the queue (the "Ulang kaji" card on the map). */
    fun review(dueReview: List<String>, random: Random = Random.Default): List<PlayItem> {
        val pool = Content.wordsById.values.toList()
        return dueReview.mapNotNull { Content.wordsById[it] }
            .map { listenPoint(it, pool, random, isReview = true) }
    }

    private fun listenPoint(target: Word, pool: List<Word>, random: Random, isReview: Boolean): PlayItem.ListenPoint {
        val distractors = pool.filter { it.pic != target.pic && it.en != target.en }
            .distinctBy { it.pic }.shuffled(random).take(2)
        return PlayItem.ListenPoint(target, (distractors + target).shuffled(random), isReview)
    }
}
