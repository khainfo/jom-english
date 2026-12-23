package com.jomenglish.app.data

/** One tile on the Blend page: [letters] on screen, at [range] of the word, and its [sound]. */
data class BlendPart(val letters: String, val range: IntRange, val sound: LetterSound?)

/** A word to sound out, one tile per sound ("sh" "i" "p"). */
data class BlendWord(val text: String, val parts: List<BlendPart>) {
    companion object {
        /** The words for the Blend pages of a step. */
        fun of(step: PhonicsStep, sounds: Map<String, LetterSound>): List<BlendWord> =
            if (step.soundWords.isNotEmpty()) step.soundWords.map { build(it.split("-"), sounds) }
            else step.blendWords.map { w -> build(w.map { it.toString() }, sounds) }

        private fun build(keys: List<String>, sounds: Map<String, LetterSound>): BlendWord {
            var at = 0
            val parts = keys.map { key ->
                val sound = sounds[key]
                val letters = sound?.letter ?: key
                BlendPart(letters, at until at + letters.length, sound).also { at += letters.length }
            }
            return BlendWord(parts.joinToString("") { it.letters }, parts)
        }
    }
}
