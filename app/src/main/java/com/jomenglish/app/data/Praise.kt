package com.jomenglish.app.data

import kotlin.random.Random

/** One thing Sang Kancil says, with its Malay meaning for the speech bubble. */
data class PraiseLine(val en: String, val ms: String, val forListening: Boolean = false)

/** What Sang Kancil says after an answer. Short and simple, so the words are English practice too. */
object Praise {
    /** After a right answer. [PraiseLine.forListening] lines only fit when the child had to listen. */
    val correct = listOf(
        PraiseLine("Great job!", "Syabas!"),
        PraiseLine("Well done!", "Bagus!"),
        PraiseLine("Excellent!", "Cemerlang!"),
        PraiseLine("Fantastic!", "Hebat!"),
        PraiseLine("Amazing!", "Menakjubkan!"),
        PraiseLine("Awesome!", "Memang hebat!"),
        PraiseLine("Super!", "Terbaik!"),
        PraiseLine("Brilliant!", "Sungguh bijak!"),
        PraiseLine("Wonderful!", "Sangat bagus!"),
        PraiseLine("Perfect!", "Tepat sekali!"),
        PraiseLine("You got it!", "Kamu dapat!"),
        PraiseLine("That's right!", "Betul!"),
        PraiseLine("Nice work!", "Kerja yang bagus!"),
        PraiseLine("Good thinking!", "Kamu berfikir dengan baik!"),
        PraiseLine("You did it!", "Kamu berjaya!"),
        PraiseLine("Hooray!", "Hore!"),
        PraiseLine("Bravo!", "Bravo!"),
        PraiseLine("Keep it up!", "Teruskan usaha!"),
        PraiseLine("Way to go!", "Bagus, teruskan!"),
        PraiseLine("You are a star!", "Kamu bintang!"),
        PraiseLine("Super work!", "Usaha yang hebat!"),
        PraiseLine("Good listening!", "Kamu dengar dengan baik!", forListening = true),
        PraiseLine("Great listening!", "Kamu pandai mendengar!", forListening = true),
    )

    /** After a miss. Kind, and followed by the right answer. */
    val nearly = listOf(
        PraiseLine("Nearly!", "Hampir!"),
        PraiseLine("Good try!", "Cubaan yang baik!"),
        PraiseLine("Almost!", "Sikit lagi!"),
        PraiseLine("Let's learn it!", "Jom belajar!"),
        PraiseLine("Not quite!", "Belum tepat!"),
    )

    /** Sound it out, two stars with a tip on the sound to try again, so "Good job!" would not fit. */
    val almost = listOf(
        PraiseLine("Nearly!", "Hampir!"),
        PraiseLine("So close!", "Dekat sangat!"),
        PraiseLine("Almost there!", "Sikit lagi!"),
    )

    /** Say it, two stars: close, or said aloud on a phone that cannot check it. */
    val speaking = listOf(
        PraiseLine("Good speaking!", "Bagus sebutan kamu!"),
        PraiseLine("Good job!", "Bagus!"),
        PraiseLine("You said it!", "Kamu sudah sebut!"),
        PraiseLine("Good effort!", "Usaha yang baik!"),
        PraiseLine("Good work!", "Kerja yang baik!"),
    )

    /** Say it, one star. */
    val tryAgain = listOf(
        PraiseLine("Good try!", "Cubaan yang baik! Dengar dan cuba lagi."),
        PraiseLine("Let's try again!", "Jom cuba sekali lagi!"),
        PraiseLine("Listen and try again!", "Dengar dan cuba lagi!"),
        PraiseLine("Keep trying!", "Teruskan mencuba!"),
    )

    /** At the end of a lesson. */
    val finished = listOf(
        PraiseLine("You finished! Well done!", "Kamu sudah selesai! Bagus!"),
        PraiseLine("Hooray! You did it!", "Hore! Kamu berjaya!"),
        PraiseLine("What a great day of learning!", "Hebatnya kamu belajar hari ini!"),
        PraiseLine("Fantastic work!", "Kerja yang hebat!"),
        PraiseLine("I am proud of you!", "Saya bangga dengan kamu!"),
    )

    /** When the child taps Sang Kancil on the map. */
    val greetings = listOf(
        PraiseLine("Let's learn English!", "Jom belajar Bahasa Inggeris!"),
        PraiseLine("I am happy to see you!", "Saya gembira jumpa kamu!"),
        PraiseLine("Are you ready to play?", "Sudah sedia untuk main?"),
        PraiseLine("Let's have fun!", "Jom berseronok!"),
        PraiseLine("What will we learn today?", "Apa kita belajar hari ini?"),
    )

    private val counts = mapOf(3 to "Three", 5 to "Five", 7 to "Seven", 10 to "Ten")

    /** Extra cheer for 3, 5, 7 and 10 right answers in a row, or null. */
    fun streak(inARow: Int): PraiseLine? =
        counts[inARow]?.let { PraiseLine("$it in a row!", "$inARow betul berturut-turut!") }
}

/**
 * Picks lines at random, but goes through a whole list before any line comes
 * back, and never says the same line twice running.
 */
class PraisePicker(private val random: Random = Random.Default) {
    private val bags = HashMap<List<PraiseLine>, MutableList<PraiseLine>>()
    private var last: PraiseLine? = null

    fun next(lines: List<PraiseLine>, listening: Boolean = true): PraiseLine {
        val bag = bags.getOrPut(lines) { mutableListOf() }
        fun pick() = bag.firstOrNull { (listening || !it.forListening) && it.en != last?.en }
        val line = pick() ?: run {
            bag.clear()
            bag += lines.shuffled(random)
            pick() ?: lines.first()
        }
        bag -= line
        last = line
        return line
    }
}
