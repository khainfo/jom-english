package com.jomenglish.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.json.Json

/**
 * The lessons in use. They come from content.json: the copy bundled in the
 * app (src/main/resources/jom/content.json), or a newer copy downloaded by
 * [com.jomenglish.app.ContentUpdater]. Edit lessons in that JSON file, not here.
 *
 * Phonics order follows the doc: s a t p i n first, then m d, g o, c k,
 * e u, r h, b f l. Blend words only use sounds already taught ([ContentCheck]).
 */
object Content {

    /** Highest [ContentPack.schema] this app can read. */
    const val SCHEMA = 1

    val json = Json { ignoreUnknownKeys = true; prettyPrint = true; prettyPrintIndent = "  " }

    fun parse(text: String): ContentPack = json.decodeFromString(ContentPack.serializer(), text)

    /** The copy that ships inside the app. */
    val bundledText: String by lazy {
        Content::class.java.getResourceAsStream("/jom/content.json")!!.use { it.readBytes().decodeToString() }
    }
    val bundled: ContentPack by lazy { parse(bundledText) }

    private class Derived(val pack: ContentPack) {
        val lessons = pack.allPlaces.flatMap { it.lessons }
        val wordsById = lessons.flatMap { l -> l.words + l.pairs.flatMap { listOf(it.a, it.b) } }.associateBy { it.id }
        val soundsByKey = lessons.flatMap { it.phonics.sounds }.associateBy { it.key }
    }

    // Compose state, so screens redraw when a downloaded update is switched in.
    private var derived by mutableStateOf<Derived?>(null)
    private val d: Derived get() = derived ?: Derived(bundled).also { derived = it }

    val pack: ContentPack get() = d.pack

    /** Switch to another set of lessons (call on the main thread, outside a session). */
    fun use(pack: ContentPack) {
        derived = Derived(pack)
    }

    val places: List<Place> get() = d.pack.allPlaces

    val lessons: List<Lesson> get() = d.lessons

    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }

    /** The places on the map, with the child's own level first for Pokok. */
    fun placesFor(band: Band): List<Place> =
        if (band == Band.POKOK) places.sortedBy { it.band != Band.POKOK } else places

    /** The first Pokok lesson: open from the start for a child set to Pokok. */
    val firstPokokLesson: Lesson? get() = d.pack.pokok.firstOrNull()?.lessons?.firstOrNull()

    fun placeOf(lessonId: String): Place? = places.firstOrNull { p -> p.lessons.any { it.id == lessonId } }

    /** Every word that can come back in the review queue, by id. */
    val wordsById: Map<String, Word> get() = d.wordsById

    /** Letters taught up to and including [lesson]. */
    fun soundsTaughtThrough(lesson: Lesson): Set<String> = soundsTaughtThrough(lessons, lesson)

    fun soundsTaughtThrough(all: List<Lesson>, lesson: Lesson): Set<String> =
        all.takeWhile { it.id != lesson.id }.flatMap { it.phonics.sounds.map { s -> s.letter } }.toSet() +
            lesson.phonics.sounds.map { it.letter }

    /** Keys of the sounds taught up to and including [lesson], for [PhonicsStep.soundWords]. */
    fun soundKeysTaughtThrough(all: List<Lesson>, lesson: Lesson): Set<String> =
        (all.takeWhile { it.id != lesson.id } + lesson).flatMap { it.phonics.sounds.map { s -> s.key } }.toSet()

    /** Every sound in the lessons, by [LetterSound.key]. */
    val soundsByKey: Map<String, LetterSound> get() = d.soundsByKey

    /** Malay tips for parents; one per week, rotating. */
    val weeklyTips: List<String> get() = d.pack.weeklyTips.ifEmpty { listOf("Bacakan cerita 5 minit bersama anak setiap hari.") }
}

/**
 * Checks a content file before it is used. A downloaded file with any
 * problem is ignored, so a typo can never break the app on the phone.
 */
object ContentCheck {
    fun problems(pack: ContentPack): List<String> {
        val out = mutableListOf<String>()
        if (pack.schema > Content.SCHEMA) out += "schema ${pack.schema} needs a newer app (this app reads ${Content.SCHEMA})"
        if (pack.places.any { it.band == Band.POKOK }) out += "Pokok places belong in 'pokok', not 'places'"
        if (pack.pokok.any { it.band != Band.POKOK }) out += "'pokok' may only hold Pokok places"
        val lessons = pack.allPlaces.flatMap { it.lessons }
        if (lessons.isEmpty()) out += "no lessons"
        val ids = lessons.map { it.id }
        ids.groupBy { it }.filter { it.value.size > 1 }.keys.forEach { out += "lesson id '$it' is used twice" }
        val words = lessons.flatMap { l -> l.words + l.pairs.flatMap { listOf(it.a, it.b) } }
        words.groupBy { it.id }.forEach { (id, ws) ->
            if (ws.distinct().size > 1) out += "word id '$id' is used for different words"
        }
        for (l in lessons) {
            if (l.words.isEmpty()) out += "${l.id}: no words"
            if (l.story.pages.isEmpty()) out += "${l.id}: story has no pages"
            l.story.questions.forEach { q ->
                if (q.answerIndex !in q.options.indices) out += "${l.id}: answer out of range in '${q.question}'"
            }
            l.patterns.forEach { if (it.correct == it.wrong) out += "${l.id}: pattern '${it.correct}' has the same right and wrong answer" }
            val taught = Content.soundsTaughtThrough(lessons, l)
            for (w in l.phonics.blendWords) {
                val missing = w.map { it.toString() }.filter { it !in taught }
                if (missing.isNotEmpty()) out += "${l.id}: blend word '$w' uses sounds not taught yet $missing"
            }
            val keys = Content.soundKeysTaughtThrough(lessons, l)
            for (w in l.phonics.soundWords) {
                val missing = w.split("-").filter { it !in keys }
                if (missing.isNotEmpty()) out += "${l.id}: sound word '$w' uses sounds not taught yet $missing"
            }
        }
        pack.app?.let { if (!it.apkUrl.startsWith("https://")) out += "app.apkUrl must start with https://" }
        return out
    }
}
