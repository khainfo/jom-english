package com.jomenglish.app.audio

import com.jomenglish.app.data.Content

/**
 * Fixes for words the phone's text-to-speech voice gets wrong.
 *
 * Two kinds of problem:
 * 1. Small words such as "the" and "a" have a weak form in real speech
 *    ("thuh cat", "uh cat"). Read alone, the voice uses the stressed form
 *    ("thee", "ay"), which is wrong to teach. So they are never spoken alone:
 *    [single] and [wordInContext] read them as part of a short phrase.
 * 2. Malay names and words in the stories are read with English spelling
 *    rules (such as "Ayah" and "Ravi"). [forSpeech] swaps in a respelling that the
 *    English voice reads closer to the Malay. The screen still shows the
 *    real spelling. [Speaker] applies this to all English it reads.
 *
 * Recorded clips (res/raw) are the real fix; this makes TTS good enough
 * for words without one. Every entry here must be checked by ear on a phone.
 */
object Pronounce {

    // The word lists live in content.json ("pronounce"), so fixes arrive with
    // a lesson update and need no new APK.
    private val data get() = Content.pack.pronounce

    /**
     * Words whose stressed form is wrong to teach, with the phrase to say
     * when the child taps the word by itself.
     */
    val weakWordPhrases: Map<String, String> get() = data.weakWordPhrases

    /** Single words the voice may read as something else (e.g. "I" as Roman numeral one). */
    private val singleWordFixes: Map<String, String> get() = data.singleWordFixes

    /**
     * Respellings for the English voice, matched case-insensitively on whole
     * words. Longer keys are tried first so phrases win over single words.
     */
    val respellings: Map<String, String> get() = data.respellings

    private class Matcher(val source: Map<String, String>) {
        val orderedKeys = source.keys.sortedByDescending { it.length }
        val pattern: Regex? = if (orderedKeys.isEmpty()) null else Regex(
            orderedKeys.joinToString("|", prefix = "(?<![\\p{L}'])(", postfix = ")(?!\\p{L})") { Regex.escape(it) },
            RegexOption.IGNORE_CASE,
        )
    }

    @Volatile private var matcher: Matcher? = null
    private fun matcher(): Matcher {
        val r = respellings
        matcher?.let { if (it.source === r) return it }
        return Matcher(r).also { matcher = it }
    }

    private fun bare(word: String) = word.trim().trim('.', ',', '!', '?', '"', ':', ';').lowercase()

    /** True if the word must not be spoken on its own. */
    fun isWeakWord(word: String) = bare(word) in weakWordPhrases

    /**
     * The recorded clip for [word] (res/raw), if one could exist: "Red," is
     * "w_red". Null for phrases, names like "T-shirt", and weak words, which are
     * always read in a phrase. Most clips are British English, and not every
     * word has one.
     */
    fun clipName(word: String): String? {
        val b = bare(word)
        return if (b.isNotEmpty() && b.all { it in 'a'..'z' } && b !in weakWordPhrases) "w_$b" else null
    }

    /** What to say when one word is shown by itself (tricky words, blend words). */
    fun single(word: String): String {
        val b = bare(word)
        weakWordPhrases[b]?.let { return it }
        singleWordFixes[b]?.let { return it }
        return word.trim()
    }

    /**
     * What to say when the child taps [tokens][[index]] in a sentence. A weak
     * word is read together with the next word ("the bag"), or with the word
     * before it if it ends the sentence.
     */
    fun wordInContext(tokens: List<String>, index: Int): String {
        val word = tokens[index].trim('.', ',', '!', '?', '"')
        if (!isWeakWord(word)) return single(word)
        val next = tokens.getOrNull(index + 1)?.trim('.', ',', '!', '?', '"')
        if (!next.isNullOrBlank()) return "$word $next"
        val prev = tokens.getOrNull(index - 1)?.trim('.', ',', '!', '?', '"')
        if (!prev.isNullOrBlank()) return "$prev $word"
        return single(word)
    }

    /**
     * Text to send to the voice, plus a map from each character of it back to
     * a character of [text], so word highlighting still lines up.
     */
    data class Spoken(val text: String, val toOriginal: IntArray, val original: String = text) {
        fun originalIndex(i: Int): Int =
            if (toOriginal.isEmpty()) 0 else toOriginal[i.coerceIn(0, toOriginal.lastIndex)]
    }

    /**
     * What to light on screen while the voice reads [said] and has reached
     * character [at]. [shown] is the lit text on screen:
     * - "ice cream" read as itself lights "ice", then "cream".
     * - "the" read as "the bag" is lit for "the" only (null for "bag").
     * - "I" read as "eye", or a letter whose example word is read, stays lit.
     */
    fun highlightAt(shown: Highlight, said: String, at: Int): Highlight? {
        val word = shown.text
        if (shown.range != word.indices) return shown
        if (said == word) {
            if (at !in word.indices) return shown
            val start = word.lastIndexOf(' ', at) + 1
            val end = word.indexOf(' ', at).let { if (it < 0) word.length else it }
            return Highlight(word, start until end)
        }
        if (isWeakWord(word) && said.startsWith("$word ", ignoreCase = true) && at > word.length) return null
        return shown
    }

    fun forSpeech(text: String): Spoken {
        val m0 = matcher()
        val pattern = m0.pattern ?: return Spoken(text, IntArray(text.length) { it })
        val orderedKeys = m0.orderedKeys
        val out = StringBuilder()
        val map = ArrayList<Int>(text.length + 16)
        var last = 0
        for (m in pattern.findAll(text)) {
            for (k in last until m.range.first) { out.append(text[k]); map.add(k) }
            val key = orderedKeys.first { it.equals(m.value, ignoreCase = true) }
            val replacement = m0.source.getValue(key)
            replacement.forEach { c -> out.append(c); map.add(m.range.first) }
            last = m.range.last + 1
        }
        for (k in last until text.length) { out.append(text[k]); map.add(k) }
        return Spoken(out.toString(), map.toIntArray(), text)
    }
}
