package com.jomenglish.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jomenglish.app.data.AppStatus
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.ContentCheck
import com.jomenglish.app.data.ContentPack
import com.jomenglish.app.data.appStatus
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads lesson updates (content.json) so lessons can change without a
 * new APK.
 *
 * - The app always starts with the newest good copy it has: the last
 *   download, or the copy bundled in the APK, whichever has the higher
 *   version. With no internet it simply keeps using that.
 * - It checks [BuildConfig.CONTENT_URL] when the app opens or comes back to
 *   the front, at most every [MIN_GAP_MS] (sooner if the last check failed). It sends nothing about the child:
 *   it is a plain download of one public file.
 * - A downloaded file that fails [ContentCheck] is ignored.
 * - A new file is switched in only on the profile or map screen, never in
 *   the middle of a lesson.
 */
class ContentUpdater(context: Context) {
    private val main = Handler(Looper.getMainLooper())
    private val cacheFile = File(context.filesDir, "content.json")
    private val prefs = context.getSharedPreferences("content_update", Context.MODE_PRIVATE)

    /** True while a check is running. Read and set on the main thread only. */
    var checking by mutableStateOf(false)
        private set

    /** A good download waiting to be switched in. */
    var pending by mutableStateOf<ContentPack?>(null)
        private set

    /** Shown in the parent area. */
    var lastCheck by mutableStateOf(prefs.getLong("last_check", 0L))
        private set
    var lastError by mutableStateOf(prefs.getString("last_error", null))
        private set

    /** Is the installed app the newest one? Shown on the home screen. */
    val appStatus: AppStatus
        get() = appStatus(BuildConfig.VERSION_CODE, (pending ?: Content.pack).app, checking,
            checkedOk = lastCheck != 0L && lastError == null)

    /** Call once at start-up, before the first screen. */
    fun loadCached() {
        val pack = runCatching { Content.parse(cacheFile.readText()) }.getOrNull() ?: return
        if (isUsable(pack)) Content.use(pack)
    }

    private fun isUsable(pack: ContentPack) =
        pack.version >= Content.bundled.version && ContentCheck.problems(pack).isEmpty()

    /** Switch to a waiting download. Call only when no lesson is open. */
    fun applyPending() {
        pending?.let { Content.use(it); pending = null }
    }

    fun checkIfDue(force: Boolean = false) {
        val url = BuildConfig.CONTENT_URL
        if (url.isBlank() || checking) return
        if (!force && lastError == null && System.currentTimeMillis() - lastCheck < MIN_GAP_MS) return
        checking = true
        Thread {
            val error = runCatching { download(url) }.exceptionOrNull()?.let { it.message ?: it.javaClass.simpleName }
            val now = System.currentTimeMillis()
            prefs.edit().putLong("last_check", now).putString("last_error", error).apply()
            main.post { lastCheck = now; lastError = error; checking = false }
        }.start()
    }

    private fun download(url: String) {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            conn.useCaches = false
            val etag = prefs.getString("etag", null)
            if (etag != null && cacheFile.exists()) conn.setRequestProperty("If-None-Match", etag)
            when (val code = conn.responseCode) {
                HttpURLConnection.HTTP_NOT_MODIFIED -> return
                HttpURLConnection.HTTP_OK -> Unit
                else -> error("HTTP $code")
            }
            val text = conn.inputStream.use { it.readBytes().decodeToString() }
            val pack = Content.parse(text)
            val problems = ContentCheck.problems(pack)
            if (problems.isNotEmpty()) error(problems.take(3).joinToString("; "))
            if (pack.version < Content.bundled.version) {
                error("online version ${pack.version} is older than the app's own (${Content.bundled.version})")
            }
            val tmp = File(cacheFile.path + ".tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(cacheFile)) error("could not save")
            prefs.edit().putString("etag", conn.getHeaderField("ETag")).apply()
            if (pack != Content.pack) main.post { pending = pack }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        const val MIN_GAP_MS = 30 * 60 * 1000L
    }
}
