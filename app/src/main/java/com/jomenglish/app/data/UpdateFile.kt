package com.jomenglish.app.data

import java.io.File
import java.io.IOException
import java.io.InputStream

/** The downloaded APK of a newer version, in its own folder so old ones are easy to clear. */
class UpdateFiles(private val dir: File) {
    fun fileFor(release: AppRelease) = File(dir, "jom-english-${release.versionCode}.apk")

    /** Deletes every download except the one for [keep]; with null, all of them. */
    fun clear(keep: AppRelease? = null) {
        val kept = keep?.let { fileFor(it) }
        dir.listFiles()?.forEach { if (it != kept) it.delete() }
    }

    /**
     * Saves [input] as the APK for [release]. The file gets its final name only when it is whole
     * and [check] accepts it, so a cut-off download is never offered for installing.
     *
     * @param expectedBytes the size the server gave, or -1 if it gave none
     * @param onPercent called with 0 to 100, once for each new number
     */
    fun save(
        release: AppRelease,
        input: InputStream,
        expectedBytes: Long,
        onPercent: (Int) -> Unit,
        check: (File) -> Boolean,
    ): File {
        dir.mkdirs()
        clear()
        val part = File(dir, "download.part")
        try {
            var done = 0L
            var shown = -1
            part.outputStream().use { out ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    out.write(buffer, 0, n)
                    done += n
                    if (expectedBytes > 0) {
                        val percent = (done * 100 / expectedBytes).toInt().coerceAtMost(100)
                        if (percent != shown) { shown = percent; onPercent(percent) }
                    }
                }
            }
            if (expectedBytes > 0 && done != expectedBytes) throw IOException("cut off at $done of $expectedBytes bytes")
            if (!check(part)) throw IOException("not the expected APK")
            val file = fileFor(release)
            if (!part.renameTo(file)) throw IOException("could not save")
            return file
        } finally {
            part.delete()
        }
    }
}
