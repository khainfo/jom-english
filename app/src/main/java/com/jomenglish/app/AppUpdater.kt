package com.jomenglish.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.jomenglish.app.data.AppRelease
import com.jomenglish.app.data.UpdateFiles
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads a newer APK inside the app and hands it to Android's own installer.
 *
 * Android always asks the parent before it installs, and refuses an APK that is not signed with
 * the same key as this one, so a wrong file can't replace the app. The child's progress stays.
 */
class AppUpdater private constructor(context: Context) {
    sealed interface State {
        data object Idle : State
        /** [percent] is null while the size is not known. */
        data class Downloading(val percent: Int?) : State
        data class Ready(val file: File) : State
        data class Failed(val reason: String) : State
    }

    private val context = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val files = UpdateFiles(File(context.cacheDir, "updates"))

    /** Read and set on the main thread only. */
    var state by mutableStateOf<State>(State.Idle)
        private set
    /** The versionCode [state] is about. */
    private var about = 0

    /** Downloads [release], unless it is already here or on its way. */
    fun start(release: AppRelease) {
        if (state is State.Downloading) return
        val have = files.fileFor(release)
        if (have.exists() && isRightApk(have, release)) {
            about = release.versionCode
            state = State.Ready(have)
            return
        }
        about = release.versionCode
        state = State.Downloading(null)
        Thread {
            val result = runCatching { download(release) }
            main.post {
                state = result.fold({ State.Ready(it) }, { State.Failed(it.message ?: it.javaClass.simpleName) })
            }
        }.start()
    }

    /** True when [state] says nothing yet about [release], e.g. a still newer one just came out. */
    fun shouldStart(release: AppRelease) =
        state !is State.Downloading && (state == State.Idle || about != release.versionCode)

    private fun download(release: AppRelease): File {
        val conn = URL(release.apkUrl).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.useCaches = false
            // Without this Android asks for gzip and then can't tell the size.
            conn.setRequestProperty("Accept-Encoding", "identity")
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) error("HTTP $code")
            val size = conn.getHeaderField("Content-Length")?.toLongOrNull() ?: -1L
            return conn.inputStream.use { input ->
                files.save(release, input, size,
                    onPercent = { p -> main.post { if (state is State.Downloading) state = State.Downloading(p) } },
                    check = { isRightApk(it, release) })
            }
        } finally {
            conn.disconnect()
        }
    }

    @Suppress("DEPRECATION") // versionCode: longVersionCode needs Android 9.
    private fun isRightApk(file: File, release: AppRelease): Boolean {
        val info = context.packageManager.getPackageArchiveInfo(file.path, 0) ?: return false
        return info.packageName == context.packageName && info.versionCode == release.versionCode
    }

    /** False when the parent must first let this app install apps; Android asks for that itself. */
    val allowedToInstall: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    /** Opens Android's install prompt. */
    fun install(activity: Context, file: File) {
        // Android may clear the cache at any time; Idle makes the page download it again.
        if (!file.exists()) { state = State.Idle; return }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { activity.startActivity(intent) }
            .onFailure { state = State.Failed(it.message ?: it.javaClass.simpleName) }
    }

    companion object {
        private var instance: AppUpdater? = null

        /**
         * One for the whole app, so closing and reopening it during a download never starts a second one.
         * Call on the main thread, after the lessons are loaded: [newest] says which download to keep.
         */
        fun get(context: Context, newest: AppRelease?): AppUpdater = instance ?: AppUpdater(context).also {
            // A download is no longer needed once that version is installed.
            it.files.clear(keep = newest?.takeIf { r -> r.versionCode > BuildConfig.VERSION_CODE })
            instance = it
        }
    }
}
