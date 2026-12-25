package com.jomenglish.app.data

/**
 * Spaced review: a word starts in box 0. Each correct recall moves it up a box,
 * and the box sets when it comes back (1, 3, 7, 14 days, per the doc).
 * A miss sends it back to box 0, due tomorrow.
 */
data class ReviewCard(val box: Int, val dueDay: Long)

object Review {
    val intervalsDays = listOf(1, 3, 7, 14)
    const val MASTERED_BOX = 4

    fun introduce(today: Long) = ReviewCard(box = 0, dueDay = today + intervalsDays[0])

    fun answer(card: ReviewCard?, correct: Boolean, today: Long): ReviewCard {
        if (!correct) return ReviewCard(box = 0, dueDay = today + intervalsDays[0])
        val box = ((card?.box ?: -1) + 1).coerceAtMost(MASTERED_BOX)
        val interval = intervalsDays[box.coerceAtMost(intervalsDays.lastIndex)]
        return ReviewCard(box = box, dueDay = today + interval)
    }

    fun due(cards: Map<String, ReviewCard>, today: Long, limit: Int = 6): List<String> =
        cards.filter { it.value.dueDay <= today && it.value.box < MASTERED_BOX }
            .entries.sortedWith(compareBy({ it.value.dueDay }, { it.value.box }))
            .take(limit).map { it.key }
}

data class Profile(
    val id: String,
    val name: String,
    val avatar: String,
    val band: Band,
    val completedLessons: Map<String, Int> = emptyMap(),   // lessonId -> stars (1..3)
    val cards: Map<String, ReviewCard> = emptyMap(),
    val activeDays: Set<Long> = emptySet(),                 // epoch days with a finished session
    val secondsByDay: Map<Long, Int> = emptyMap(),
    val malayHelper: Boolean = true,
    /** The ids of the [Accessories] the doll wears, at most one for each [Spot]. */
    val worn: Set<String> = emptySet(),
    /** Set by a parent: every lesson can be played, in any order. */
    val allUnlocked: Boolean = false,
    /** Set by a parent: lessons show buttons that skip a question or a whole section. */
    val skipButtons: Boolean = false,
) {
    val stars: Int get() = completedLessons.values.sum()

    val stickers: List<String>
        get() = Content.lessons.filter { it.id in completedLessons }.map { it.sticker }

    /** A word counts as learned once the child has recalled it correctly at least once. */
    val wordsLearned: Int get() = cards.count { it.value.box >= 1 }

    val soundsMastered: List<String>
        get() = Content.lessons.filter { it.id in completedLessons }
            .flatMap { l -> l.phonics.sounds.map { it.letter } }.distinct()

    fun isUnlocked(lessonId: String): Boolean {
        val idx = Content.lessons.indexOfFirst { it.id == lessonId }
        if (idx <= 0) return idx == 0
        // A finished lesson stays open, also when a parent turns allUnlocked off again.
        if (allUnlocked || lessonId in completedLessons) return true
        // A child who starts at 9 or 10 need not finish the younger lessons first.
        if (band == Band.POKOK && lessonId == Content.firstPokokLesson?.id) return true
        return Content.lessons[idx - 1].id in completedLessons
    }

    /** The next lesson to play, or null when all are done. */
    val nextLesson: Lesson?
        get() = Content.placesFor(band).flatMap { it.lessons }.firstOrNull { it.id !in completedLessons }

    fun canWear(item: Accessory): Boolean = if (item == Accessories.crown) buddyStage == 3 else stars >= item.stars

    /** Puts [item] on, in place of anything on the same spot. */
    fun wear(item: Accessory): Profile =
        copy(worn = worn.filterTo(mutableSetOf()) { Accessories.find(it)?.spot != item.spot } + item.id)

    fun takeOff(item: Accessory): Profile = copy(worn = worn - item.id)

    /** The doll gets a new outfit with learning, not tapping. */
    val buddyStage: Int get() = when {
        wordsLearned >= Buddy.CROWN_WORDS -> 3
        wordsLearned >= 15 -> 2
        wordsLearned >= 5 -> 1
        else -> 0
    }

    fun secondsToday(today: Long) = secondsByDay[today] ?: 0

    fun minutesThisWeek(today: Long): Int =
        secondsByDay.filterKeys { it > today - 7 }.values.sum() / 60

    /** Forgiving streak: days active in the last 7, against a weekly target. */
    fun daysActiveThisWeek(today: Long): Int = activeDays.count { it > today - 7 }
}

object Buddy {
    val namesMs = listOf("Anak patung baharu", "Anak patung ceria", "Anak patung pintar", "Puteri anak patung")

    const val CROWN_WORDS = 30
}

/** Gentle pronunciation scoring: rewards being understood, never shames. */
object SayItScore {
    /** Phones often write a number they heard as a digit, or as a word that sounds the same. */
    private val soundsLike = mapOf(
        "1" to "one", "2" to "two", "3" to "three", "4" to "four", "5" to "five",
        "6" to "six", "7" to "seven", "8" to "eight", "9" to "nine", "10" to "ten",
        "won" to "one", "to" to "two", "too" to "two", "for" to "four", "ate" to "eight",
    )

    private fun norm(s: String) = s.lowercase().replace("-", "").replace(Regex("[^a-z0-9 ]"), "").trim()
        .split(Regex(" +")).joinToString(" ") { soundsLike[it] ?: it }

    fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val tmp = dp[j]
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
                prev = tmp
            }
        }
        return dp[b.length]
    }

    /** 3 = understood clearly, 2 = close, 1 = good try. Never 0. */
    fun stars(target: String, heard: List<String>): Int {
        val t = norm(target)
        if (t.count { it == ' ' } >= 2) return heard.maxOfOrNull { sentenceStars(t, norm(it)) } ?: 1
        var best = 1
        for (h in heard.map(::norm)) {
            if (h == t || h.split(" ").contains(t) || h.replace(" ", "") == t.replace(" ", "")) return 3
            val words = h.split(" ") + h
            if (words.any { levenshtein(it, t) <= maxOf(1, (t.length + 2) / 3) }) best = 2
        }
        return best
    }

    /**
     * The same three stars from the app's own speech model, for something with
     * [sounds] sounds. [distance] is from SoundJudge. The limits were measured
     * with computer voices, see tools/pronunciation/README.md.
     */
    fun stars(distance: Double, sounds: Int): Int = when {
        distance <= maxOf(5.0, 1.0 * sounds) -> 3
        distance <= maxOf(13.0, 3.0 * sounds) -> 2
        else -> 1
    }

    /** A sentence counts by how many of its words were heard, in any order. */
    private fun sentenceStars(target: String, heard: String): Int {
        val left = heard.split(" ").toMutableList()
        val words = target.split(" ")
        val hits = words.count { left.remove(it) }
        return when {
            hits * 10 >= words.size * 8 -> 3
            hits * 2 >= words.size -> 2
            else -> 1
        }
    }
}

/** Stars for a lesson from the Play step's accuracy. */
fun lessonStars(correct: Int, total: Int): Int = when {
    total == 0 -> 3
    correct * 10 >= total * 9 -> 3
    correct * 10 >= total * 6 -> 2
    else -> 1
}
