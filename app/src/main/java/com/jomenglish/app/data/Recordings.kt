package com.jomenglish.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** One kept recording. [stars] is 0 when the phone could not rate it. */
@Serializable
data class Recording(
    val id: Long,           // when it was made, in milliseconds; also the file name
    val word: String,
    val stars: Int,
    /** The most stars it could get: recordings from before five stars had 3. */
    val outOf: Int = 3,
    /** The sounds that were off, each with the sound heard in its place (empty if none was heard). */
    val missed: List<Missed> = emptyList(),
) {
    @Serializable
    data class Missed(val sound: String, val heard: String)
}

/**
 * The child's Sound it out recordings, for the parent to play later. They stay
 * in the app's private folder on this phone, outside Android's backup. The
 * newest [MAX_EACH] of each child are kept, for [DAYS] days.
 */
class Recordings(private val root: File, private val now: () -> Long = System::currentTimeMillis) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun folder(child: String) = File(root, child)
    private fun index(child: String) = File(folder(child), "index.json")
    fun file(child: String, r: Recording) = File(folder(child), "${r.id}.wav")

    private fun read(child: String): List<Recording> =
        runCatching { json.decodeFromString<List<Recording>>(index(child).readText()) }.getOrDefault(emptyList())

    private fun write(child: String, list: List<Recording>) {
        val temp = File(folder(child), "index.tmp")
        temp.writeText(json.encodeToString(list))
        temp.renameTo(index(child))
    }

    /** Newest first. Old ones are deleted here too, so they go even if the child stops playing. */
    @Synchronized
    fun list(child: String): List<Recording> {
        val all = read(child)
        val keep = all.filter { it.id > now() - DAYS * 86_400_000L }.take(MAX_EACH)
        if (keep.size < all.size) {
            write(child, keep)
            (all - keep.toSet()).forEach { file(child, it).delete() }
        }
        return keep.filter { file(child, it).isFile }
    }

    /** Keeps [samples] (16 kHz) as a WAV file. A full phone just means nothing is kept. */
    @Synchronized
    fun add(child: String, word: String, samples: ShortArray, rating: Rating?) {
        runCatching {
            folder(child).mkdirs()
            val before = list(child)
            val id = maxOf(now(), (before.firstOrNull()?.id ?: 0) + 1)
            val r = Recording(id, word, rating?.stars ?: 0, Rating.MAX, rating?.missed.orEmpty().map {
                Recording.Missed(Phones.spell(it.phone), if (it.other.isEmpty()) "" else Phones.spell(it.other))
            })
            file(child, r).writeBytes(wav(samples))
            write(child, listOf(r) + before)
            list(child)
        }
    }

    @Synchronized
    fun delete(child: String, r: Recording) {
        write(child, read(child) - r)
        file(child, r).delete()
    }

    @Synchronized
    fun deleteAll(child: String) {
        folder(child).deleteRecursively()
    }

    companion object {
        const val MAX_EACH = 100
        const val DAYS = 30

        fun wav(samples: ShortArray, rate: Int = 16000): ByteArray {
            val size = samples.size * 2
            val b = ByteBuffer.allocate(44 + size).order(ByteOrder.LITTLE_ENDIAN)
            b.put("RIFF".toByteArray()).putInt(36 + size).put("WAVEfmt ".toByteArray())
            b.putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2).putShort(2).putShort(16)
            b.put("data".toByteArray()).putInt(size)
            samples.forEach { b.putShort(it) }
            return b.array()
        }
    }
}
