package com.jomenglish.app.data

/**
 * How one sound came out. [margin] is how much better the right sound fits the
 * recording than the best other sound (natural log; below 0, another fits
 * better). [other] is that other sound, or empty if the sound seems left out.
 */
data class SoundResult(val index: Int, val phone: String, val margin: Double, val other: String) {
    val ok: Boolean get() = margin > OK_MARGIN

    companion object {
        /** Lets a doubtful sound pass: a wrong "try again" hurts a child more than a missed slip. */
        const val OK_MARGIN = -2.5
    }
}

/** The rating of one try. Never 0 stars. */
data class Rating(val stars: Int, val sounds: List<SoundResult>) {
    val missed: List<SoundResult> get() = sounds.filter { !it.ok }

    companion object {
        /** Beyond this, something else fits so much better that another word was probably said. */
        const val OTHER_WORD = 12.0

        /** The same for a word where only one sound is judged, so the rest must fit well too. */
        const val LOOSE_WORD = 8.0

        /**
         * [distance] is how much better the model's own best guess fits than
         * the right word. It carries the sounds that are not judged one by one.
         */
        fun of(target: SayTarget, sounds: List<SoundResult>, distance: Double): Rating {
            val off = sounds.count { !it.ok }
            val wholeWord = target.focus.size == target.phones.size
            val stars = when {
                distance > OTHER_WORD -> 1
                off == 0 && (wholeWord || distance < LOOSE_WORD) -> 3
                off <= 1 -> 2
                else -> 1
            }
            return Rating(stars, sounds)
        }
    }
}
