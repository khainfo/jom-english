package com.jomenglish.app.data

/**
 * What the child should say, as speech sounds in the ARPABET names the speech
 * model uses. "AA|AO" means either is right. [focus] lists the sounds to judge
 * one by one; the rest only count towards the whole word.
 */
data class SayTarget(val text: String, val phones: List<String>, val focus: List<Int>)

/** Turns lesson words into [SayTarget]s. A word it doesn't know gets null, and no rating. */
object Phones {
    val vowels = listOf("AA", "AE", "AH", "AO", "EH", "IH", "IY", "UH", "UW", "ER", "EY", "OW", "AY", "AW", "OY")

    /** Sounds a child could say by mistake, tried in place of the right one. */
    val vowelSwaps = vowels - listOf("AW", "OY")
    val consonants = listOf("B", "CH", "D", "DH", "F", "G", "HH", "JH", "K", "L", "M", "N", "NG", "P", "R",
        "S", "SH", "T", "TH", "V", "W", "Y", "Z")

    /** By sound key (see [LetterSound.key]). "o" is AO in British English and AA in American. */
    private val ofSound = mapOf(
        "a" to "AE", "b" to "B", "c" to "K", "d" to "D", "e" to "EH", "f" to "F", "g" to "G", "h" to "HH",
        "i" to "IH", "j" to "JH", "k" to "K", "l" to "L", "m" to "M", "n" to "N", "o" to "AA|AO", "p" to "P",
        "q" to "K W", "r" to "R", "s" to "S", "t" to "T", "u" to "AH", "v" to "V", "w" to "W", "x" to "K S",
        "y" to "Y", "z" to "Z", "sh" to "SH", "ch" to "CH", "th" to "TH", "dh" to "DH", "ee" to "IY",
    ).mapValues { it.value.split(" ") }

    /** The example words on the letter pages. They are not spelled the way they sound. */
    private val examples = mapOf(
        "sun" to "S AH N", "ant" to "AE N T", "tap" to "T AE P", "penguin" to "P EH NG|N G W IH N",
        "insect" to "IH N S EH K T", "nose" to "N OW Z", "moon" to "M UW N", "duck" to "D AH K",
        "goat" to "G OW T", "octopus" to "AA|AO K T AH|IH|UH P AH|UH S", "cat" to "K AE T", "kite" to "K AY T",
        "egg" to "EH G", "umbrella" to "AH M B R EH L AH|OW", "rabbit" to "R AE B IH|AH T", "hat" to "HH AE T",
        "ball" to "B AO|AA L", "frog" to "F R AA|AO G", "lion" to "L AY AH N", "jet" to "JH EH T",
        "van" to "V AE N", "web" to "W EH B", "box" to "B AA|AO K S", "yo-yo" to "Y OW Y OW",
        "zebra" to "Z EH|IY B R AH", "queen" to "K W IY N", "ship" to "SH IH P",
        "chicken" to "CH IH K IH|AH N", "thumb" to "TH AH M", "this" to "DH IH S", "bee" to "B IY",
    ).mapValues { it.value.split(" ") }

    /** A Blend word: every sound is judged. */
    fun forBlend(word: BlendWord): SayTarget? {
        val phones = word.parts.flatMap { ofSound[it.sound?.key] ?: return null }
        return SayTarget(word.text, phones, phones.indices.toList())
    }

    /** Which tile of [word] each phone of its target belongs to ("x" has two). */
    fun tilesOf(word: BlendWord): List<Int> =
        word.parts.flatMapIndexed { i, p -> List(ofSound[p.sound?.key]?.size ?: 0) { i } }

    /** A letter page: the child says the example word, and the letter's own sound is judged. */
    fun forLetter(sound: LetterSound): SayTarget? {
        val phones = examples[sound.exampleWord] ?: return null
        val own = ofSound[sound.key] ?: return null
        val at = (0..phones.size - own.size).firstOrNull { phones.subList(it, it + own.size) == own } ?: return null
        return SayTarget(sound.exampleWord, phones, own.indices.map { at + it })
    }

    private val spelling = mapOf(
        "AA" to "o", "AO" to "o", "AE" to "a", "AH" to "u", "EH" to "e", "IH" to "i", "IY" to "ee", "UH" to "oo",
        "UW" to "oo", "ER" to "er", "EY" to "ay", "OW" to "oh", "AY" to "eye", "AW" to "ow", "OY" to "oy",
        "HH" to "h", "JH" to "j", "DH" to "th (this)", "TH" to "th (thin)",
    )

    /** How to show a sound to a parent. */
    fun spell(phone: String): String = phone.substringBefore("|").let { spelling[it] ?: it.lowercase() }
}

/** How the words and sentences of "Say it" sound, from say_phones.txt (made by tools/pronunciation). */
object SayPhones {
    private val sounds: Map<String, List<String>> by lazy {
        SayPhones::class.java.getResourceAsStream("/jom/say_phones.txt")!!.use { it.readBytes().decodeToString() }
            .lines().filter { it.isNotBlank() && !it.startsWith("#") }
            .associate { it.substringBefore("\t") to it.substringAfter("\t").split(" ") }
    }

    /** The ways to say [text]: with and without the r in words like "car". Null if a word is not in the list. */
    fun of(text: String): List<List<String>>? {
        val words = Regex("[a-z']+").findAll(text.lowercase()).toList()
        if (words.isEmpty()) return null
        val all = words.flatMap { sounds[it.value] ?: return null }
        fun vowel(i: Int) = all.getOrNull(i)?.substringBefore("|") in Phones.vowels
        val noR = all.filterIndexed { i, p -> p != "R" || !vowel(i - 1) || vowel(i + 1) }
        return listOf(all, noR).distinct()
    }
}
