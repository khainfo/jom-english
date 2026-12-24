package com.jomenglish.app.data

import java.io.File
import java.io.IOException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateFilesTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dir by lazy { File(tmp.root, "updates") }
    private val files by lazy { UpdateFiles(dir) }
    private val release = AppRelease(versionCode = 30, versionName = "1.0", apkUrl = "https://example.com/a.apk")
    private val data = ByteArray(300_000) { it.toByte() }

    private fun save(size: Long = data.size.toLong(), percents: MutableList<Int> = mutableListOf(), ok: Boolean = true) =
        files.save(release, data.inputStream(), size, { percents += it }, { ok })

    @Test fun savesAWholeDownloadAndReportsProgress() {
        val percents = mutableListOf<Int>()
        val file = save(percents = percents)
        assertEquals(files.fileFor(release), file)
        assertArrayEquals(data, file.readBytes())
        assertEquals(100, percents.last())
        assertEquals(percents.distinct().sorted(), percents)
    }

    @Test fun anUnknownSizeIsFine() {
        val percents = mutableListOf<Int>()
        assertTrue(save(size = -1, percents = percents).exists())
        assertTrue(percents.isEmpty())
    }

    @Test fun aCutOffOrWrongDownloadLeavesNothingBehind() {
        assertThrows(IOException::class.java) { save(size = data.size + 1L) }
        assertThrows(IOException::class.java) { save(ok = false) }
        assertEquals(0, dir.listFiles()!!.size)
    }

    @Test fun clearKeepsOnlyTheWantedVersion() {
        val file = save()
        File(dir, "jom-english-29.apk").writeText("old")
        files.clear(keep = release)
        assertEquals(listOf(file), dir.listFiles()!!.toList())
        files.clear()
        assertEquals(0, dir.listFiles()!!.size)
    }
}
