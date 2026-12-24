package com.jomenglish.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jomenglish.app.AppUpdater
import com.jomenglish.app.BuildConfig
import com.jomenglish.app.ContentUpdater
import com.jomenglish.app.data.AppRelease
import com.jomenglish.app.data.Content

/**
 * Behind the parent PIN. Downloads the newest APK straight away, then opens Android's install
 * prompt by itself. The buttons are for a second try, or after pressing Cancel in the prompt.
 */
@Composable
fun UpdateScreen(updater: ContentUpdater, appUpdater: AppUpdater, onClose: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val release = (updater.pending ?: Content.pack).app?.takeIf { it.versionCode > BuildConfig.VERSION_CODE }
    val state = appUpdater.state

    LaunchedEffect(release, state) {
        if (release != null && appUpdater.shouldStart(release)) appUpdater.start(release)
        else when (state) {
            is AppUpdater.State.Ready -> appUpdater.install(context, state.file)
            // The old APK's link stops working when a newer one comes out, so look for that.
            is AppUpdater.State.Failed -> updater.checkIfDue(force = true)
            else -> Unit
        }
    }
    // A phone that goes to sleep may stop the download.
    val busy = state is AppUpdater.State.Downloading
    DisposableEffect(busy) {
        view.keepScreenOn = busy
        onDispose { view.keepScreenOn = false }
    }

    Page {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Kemas kini app", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            if (release == null) {
                Info("✓ APK terkini (Latest)")
                return@Column
            }
            Info("Versi ${BuildConfig.VERSION_NAME} → ${release.versionName}")
            if (release.notesMs.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(release.notesMs, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
            when (state) {
                AppUpdater.State.Idle, is AppUpdater.State.Downloading -> {
                    val percent = (state as? AppUpdater.State.Downloading)?.percent
                    if (percent == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = JomColors.Green)
                    else LinearProgressIndicator({ percent / 100f }, Modifier.fillMaxWidth(), color = JomColors.Green)
                    Spacer(Modifier.height(8.dp))
                    Info(if (percent == null) "Memuat turun… (Downloading)" else "Memuat turun… $percent%")
                }
                is AppUpdater.State.Ready -> {
                    Info("Muat turun selesai. Tekan Pasang (Install) apabila telefon bertanya.")
                    if (!appUpdater.allowedToInstall) {
                        Spacer(Modifier.height(8.dp))
                        Info("Kali pertama sahaja: telefon akan minta kebenaran. Tekan Tetapan (Settings), hidupkan kebenaran untuk Jom English, kemudian kembali ke sini.")
                    }
                    Spacer(Modifier.height(16.dp))
                    BigButton("Pasang sekarang (Install)") { appUpdater.install(context, state.file) }
                }
                is AppUpdater.State.Failed -> {
                    Info("Kemas kini tidak berjaya. Semak internet dan cuba lagi.")
                    Text(state.reason, style = MaterialTheme.typography.bodyMedium, color = Color.Gray,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    BigButton("Cuba lagi (Try again)") { appUpdater.start(release) }
                    TextButton(onClick = { openApkDownload(context, release) }) {
                        Text("Muat turun dengan pelayar web (Browser)", color = JomColors.Blue, textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Kemajuan anak kekal.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
        TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Kembali") }
    }
}

@Composable
private fun Info(text: String) =
    Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)

/** The way out when updating inside the app fails: the phone's browser downloads the APK. */
private fun openApkDownload(context: Context, release: AppRelease) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.apkUrl))) }
}
