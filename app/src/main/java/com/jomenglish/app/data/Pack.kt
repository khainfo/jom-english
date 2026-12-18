package com.jomenglish.app.data

import kotlinx.serialization.Serializable

/**
 * Everything the lessons need, as one JSON file (content.json).
 *
 * A copy ships inside the app. A newer copy can be downloaded from
 * [com.jomenglish.app.BuildConfig.CONTENT_URL], so words, stories,
 * respellings and new lessons can change without reinstalling the app.
 */
@Serializable
data class ContentPack(
    /** File format. Bump only when the app's code must change to read the file. */
    val schema: Int,
    /** Content version. Bump for every published change. */
    val version: Int,
    val places: List<Place>,
    val weeklyTips: List<String>,
    val pronounce: PronounceData = PronounceData(),
    /** Optional: tells parents a newer APK exists. */
    val app: AppRelease? = null,
)

@Serializable
data class PronounceData(
    /** Words never spoken alone, with the phrase to say instead ("the" -> "the bag"). */
    val weakWordPhrases: Map<String, String> = emptyMap(),
    /** Single words the voice reads as something else ("I" -> "eye"). */
    val singleWordFixes: Map<String, String> = emptyMap(),
    /** Malay names and words respelled for the English voice ("Aina" -> "Ah-eena"). */
    val respellings: Map<String, String> = emptyMap(),
)

@Serializable
data class AppRelease(
    /** The newest APK's versionCode. Parents see an update button when it is higher than theirs. */
    val versionCode: Int,
    val versionName: String = "",
    /** Direct link to the APK (e.g. a GitHub release asset). */
    val apkUrl: String,
    /** What's new, in Malay. */
    val notesMs: String = "",
)
