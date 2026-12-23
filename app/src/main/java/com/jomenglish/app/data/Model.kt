package com.jomenglish.app.data

import kotlinx.serialization.Serializable

/**
 * Age bands from the design doc. Apps before 0.8.0 know only Tunas and Pucuk and
 * reject a file that uses any other value in [ContentPack.places], so Pokok
 * lessons go in [ContentPack.pokok].
 */
@Serializable
enum class Band(val label: String, val ages: String, val cefr: String) {
    TUNAS("Tunas", "6–7", "Pre-A1"),
    PUCUK("Pucuk", "7–8", "Pre-A1 to A1"),
    POKOK("Pokok", "9–10", "A1 to A2"),
}

/**
 * Malay-to-English trouble spots that items can target (see the doc's table).
 * Those after [TH_SOUND] came with 0.8.0: use them only in [ContentPack.pokok].
 */
@Serializable
enum class TroubleSpot(val labelMs: String) {
    VOWEL_LENGTH("Bunyi vokal (ship/sheep)"),
    FINAL_SOUND("Bunyi hujung (cap/cab)"),
    PLURAL_S("Jamak -s (book/books)"),
    VERB_BE("is / are"),
    ARTICLES("a / the"),
    TH_SOUND("Bunyi th"),
    FIRST_SOUND("Bunyi awal (pear/bear)"),
    CLUSTER("Gabungan bunyi (rain/train)"),
    VERB_FORM("Bentuk kata kerja"),
    QUESTION("Bentuk soalan"),
    PREPOSITION("in / on / by"),
    PRONOUN("Kata ganti (him/her)"),
    QUANTITY("some / any / many / much"),
    COMPARING("Perbandingan (-er/-est)"),
    MODAL("can / should"),
}

@Serializable
/** A word. [pic] is an emoji so the app needs no image downloads. */
data class Word(
    val id: String,
    val en: String,
    val ms: String,
    val pic: String,
    val cognate: Boolean = false,
)

/**
 * One sound and how it is written: a letter, or letters that make one sound
 * together ("sh"). [audio] is the name of a raw resource (res/raw/<audio>.ogg).
 * Clips for all 26 letters and sh, ch, th, dh and ee ship with the app (from
 * Phonicademy, see tools/letter-sounds). A
 * sound added later over the air that has no clip yet (such as "ng") falls back to text-to-speech, which cannot make a pure letter sound
 * (it reads "sss" as "ess ess ess"), so the app says the example word twice
 * and the child hears the sound at its start.
 */
@Serializable
data class LetterSound(
    val letter: String,
    val exampleWord: String,
    val examplePic: String,
    /**
     * Set only when the same letters have a second sound: "dh" is the buzzing
     * th of "this" (written "th"), next to the soft th of "thin".
     */
    val sound: String = "",
) {
    /** Names this sound in [PhonicsStep.soundWords] and among the clips. */
    val key: String get() = sound.ifEmpty { letter }
    val audio: String get() = "snd_$key"
    val fallbackSpeech: String get() = "$exampleWord. $exampleWord."
}

@Serializable
data class PhonicsStep(
    val number: Int,
    val sounds: List<LetterSound>,
    /** Decodable words that only use sounds taught so far. */
    val blendWords: List<String>,
    /**
     * Decodable words split into sounds by hand, for words where letters share
     * a sound: "sh-i-p", "dh-i-s" (this). Each part is a [LetterSound.key].
     * When present, the Blend pages use these instead of [blendWords]. Apps
     * before 0.6.0 don't know this field, so [blendWords] must still be filled
     * with words of one letter per sound.
     */
    val soundWords: List<String> = emptyList(),
    /** Words to learn by sight, flagged as exceptions to the sound rules. */
    val trickyWords: List<String>,
)

/** Sound twins: the child hears one word and picks the right picture. */
@Serializable
data class MinimalPair(val a: Word, val b: Word, val spot: TroubleSpot)

/** Pick the right sentence for a picture (plural -s, is/are, a/the). */
@Serializable
data class PatternQuestion(
    val pic: String,
    val correct: String,
    val wrong: String,
    val spot: TroubleSpot,
    val hintMs: String,
)

/** A full sentence to say aloud in the Say it step. */
@Serializable
data class SaySentence(val pic: String, val text: String)

@Serializable
data class StoryPage(val pic: String, val text: String)

@Serializable
data class PictureQuestion(
    val question: String,
    val questionMs: String,
    val options: List<String>,
    val answerIndex: Int,
)

@Serializable
data class Story(
    val title: String,
    val pages: List<StoryPage>,
    val questions: List<PictureQuestion>,
)

@Serializable
data class Lesson(
    val id: String,
    val title: String,
    val titleMs: String,
    val words: List<Word>,
    val phonics: PhonicsStep,
    val pairs: List<MinimalPair>,
    val patterns: List<PatternQuestion>,
    val story: Story,
    /** Malay prompt for the parent's read-together step. */
    val parentPrompt: String,
    val cefr: String,
    val kssrYear: String,
    val sticker: String,
    /** Said in the Say it step instead of the single words, when present. */
    val sentences: List<SaySentence> = emptyList(),
)

@Serializable
data class Place(
    val id: String,
    val name: String,
    val nameMs: String,
    val pic: String,
    val band: Band,
    val lessons: List<Lesson>,
)
