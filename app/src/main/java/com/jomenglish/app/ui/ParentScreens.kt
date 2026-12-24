package com.jomenglish.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.net.Uri
import android.text.format.DateUtils
import com.jomenglish.app.AppState
import com.jomenglish.app.BuildConfig
import com.jomenglish.app.ContentUpdater
import com.jomenglish.app.Screen
import com.jomenglish.app.audio.Fx
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.audio.SpeechSpeed
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.Profile
import com.jomenglish.app.data.Recording
import com.jomenglish.app.data.Recordings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PHONICADEMY_URL = "https://phonicademy.com"

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(16.dp),
    ) { content() }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

/** The child's Sound it out recordings: play, see which sounds were off, delete. */
@Composable
private fun RecordingsCard(app: AppState, speaker: Speaker, p: Profile) {
    var list by remember(p.id) { mutableStateOf(emptyList<Recording>()) }
    var shown by remember(p.id) { mutableIntStateOf(FEW) }
    var playing by remember { mutableStateOf<Long?>(null) }
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(p.id) { list = withContext(Dispatchers.IO) { app.recordings.list(p.id) } }
    DisposableEffect(Unit) { onDispose { speaker.stop() } }
    Card {
        Text("Rakaman suara ${p.name}", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
        Text("Dari langkah Bunyikan (Sound it out). Bintang ialah anggaran telefon, jadi dengar sendiri juga.",
            style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        if (list.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(if (app.keepRecordings) "Belum ada rakaman. Anak tekan 🎤 dalam Bunyikan untuk mula." else "Tiada rakaman.",
                style = MaterialTheme.typography.bodyLarge)
        }
        list.take(shown).forEach { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                val on = playing == r.id && speaker.speaking
                RoundIconButton(if (on) "⏹" else "▶️") {
                    if (on) speaker.stop()
                    else if (speaker.playFile(app.recordings.file(p.id, r)) { playing = null }) playing = r.id
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(r.word, style = MaterialTheme.typography.titleLarge)
                    // On its own line: five stars beside "umbrella" would split the word.
                    if (r.stars > 0) StarRow(r.stars, max = r.outOf, size = 16)
                    Text(DateUtils.formatDateTime(LocalContext.current, r.id,
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_ALL),
                        style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    r.missed.forEach { m ->
                        Text(if (m.heard.isEmpty()) "Bunyi “${m.sound}” kurang jelas"
                            else "Bunyi “${m.sound}” terdengar seperti “${m.heard}”",
                            style = MaterialTheme.typography.bodyMedium, color = JomColors.Blue)
                    }
                }
                TextButton(onClick = {
                    speaker.stop()
                    app.recordings.delete(p.id, r)
                    list = list - r
                }) { Text("Padam", color = JomColors.Red) }
            }
        }
        if (list.size > shown) {
            TextButton(onClick = { shown += 20 }) { Text("Tunjuk lagi (${list.size - shown})") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Simpan rakaman", style = MaterialTheme.typography.bodyLarge)
                Text("Dalam telefon ini sahaja. ${Recordings.MAX_EACH} rakaman terbaharu, selama ${Recordings.DAYS} hari.",
                    style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Switch(checked = app.keepRecordings, onCheckedChange = { app.chooseKeepRecordings(it) })
        }
        if (list.isNotEmpty()) {
            if (!confirm) {
                TextButton(onClick = { confirm = true }) { Text("Padam semua rakaman", color = JomColors.Red) }
            } else {
                Text("Padam semua ${list.size} rakaman ${p.name}?", color = JomColors.Red)
                Row {
                    TextButton(onClick = {
                        speaker.stop()
                        app.recordings.deleteAll(p.id)
                        list = emptyList()
                        confirm = false
                    }) { Text("Ya, padam", color = JomColors.Red) }
                    TextButton(onClick = { confirm = false }) { Text("Batal") }
                }
            }
        }
    }
}

private const val FEW = 5

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentScreen(app: AppState, updater: ContentUpdater, speaker: Speaker) {
    val p = app.current ?: run { app.screen = Screen.Profiles; return }
    val context = LocalContext.current
    val today = app.today()
    val tip = Content.weeklyTips[((today / 7) % Content.weeklyTips.size).toInt()]
    val next = p.nextLesson
    val place = next?.let { Content.placeOf(it.id) }
    var confirmDelete by remember { mutableStateOf(false) }

    Page {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ruang ibu bapa · ${p.avatar} ${p.name}", style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f))
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Card {
                Text("Kemajuan (Progress)", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                Stat("Perkataan dipelajari", "${p.wordsLearned} / ${Content.lessons.sumOf { it.words.size }}")
                Stat("Bunyi huruf dikuasai", p.soundsMastered.joinToString(" ").ifEmpty { "—" })
                Stat("Minit minggu ini", "${p.minutesThisWeek(today)}")
                Stat("Hari aktif minggu ini", "${p.daysActiveThisWeek(today)} / ${app.weeklyTargetDays}")
                Stat("Pelajaran selesai", "${p.completedLessons.size} / ${Content.lessons.size}")
                Spacer(Modifier.height(6.dp))
                // Year 1 moves to KP2027 in January 2027; Year 2 stays on KSSR until 2028.
                Text(
                    if (next == null) "Semua pelajaran selesai! 🎉"
                    else "Seterusnya: ${place?.nameMs} – ${next.titleMs} (${next.kssrYear} ${if (next.kssrYear == "Year 1") "KP2027" else "KSSR"}, ${next.cefr})",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            RecordingsCard(app, speaker, p)
            Card {
                Text("Tip minggu ini", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                Spacer(Modifier.height(6.dp))
                Text(tip, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Tip Jom English minggu ini: $tip")
                    }
                    context.startActivity(Intent.createChooser(send, "Kongsi tip"))
                }) { Text("Kongsi (WhatsApp, dll.)") }
            }
            Card {
                Text("Tetapan", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                Spacer(Modifier.height(6.dp))
                Text("Had masa sehari", style = MaterialTheme.typography.bodyLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 15, 20, 30, 0).forEach { m ->
                        FilterChip(selected = app.dailyCapMinutes == m, onClick = { app.setDailyCap(m) },
                            label = { Text(if (m == 0) "Tiada" else "$m min") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Sasaran hari seminggu", style = MaterialTheme.typography.bodyLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(3, 4, 5, 7).forEach { d ->
                        FilterChip(selected = app.weeklyTargetDays == d, onClick = { app.setWeeklyTarget(d) },
                            label = { Text("$d hari") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Bantuan Bahasa Melayu", style = MaterialTheme.typography.bodyLarge)
                        Text("Tunjuk arahan BM sepanjang masa. Matikan bila anak sudah biasa.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                    Switch(checked = p.malayHelper, onCheckedChange = { on -> app.update { it.copy(malayHelper = on) } })
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Buka semua pelajaran", style = MaterialTheme.typography.bodyLarge)
                        Text("Semua pelajaran boleh dimain tanpa ikut urutan. Untuk ${p.name} sahaja.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                    Switch(checked = p.allUnlocked, onCheckedChange = { on -> app.update { it.copy(allUnlocked = on) } })
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Butang langkau", style = MaterialTheme.typography.bodyLarge)
                        Text("Untuk menyemak pelajaran: Skip melangkau soalan, ⏭ melangkau bahagian, dan ikon di atas terus ke bahagian itu. Pelajaran yang dilangkau tidak diberi bintang. Untuk ${p.name} sahaja.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                    Switch(checked = p.skipButtons, onCheckedChange = { on -> app.update { it.copy(skipButtons = on) } })
                }
                Spacer(Modifier.height(6.dp))
                Text("Kelajuan suara", style = MaterialTheme.typography.bodyLarge)
                Text("Tekan untuk pilih dan dengar contoh.",
                    style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpeechSpeed.entries.forEach { s ->
                        FilterChip(selected = app.speechSpeed == s, onClick = {
                            app.chooseSpeechSpeed(s)
                            speaker.speed = s
                            speaker.say("The cat is small.")
                        }, label = { Text(s.labelMs) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Bunyi permainan", style = MaterialTheme.typography.bodyLarge)
                        Text("Bunyi ceria apabila anak menjawab. Suara tidak terjejas.",
                            style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                    Switch(checked = app.soundEffects, onCheckedChange = { on ->
                        app.chooseSoundEffects(on)
                        speaker.sfx.enabled = on
                        speaker.sfx.play(Fx.CORRECT)
                    })
                }
                Spacer(Modifier.height(6.dp))
                Text("Peringkat", style = MaterialTheme.typography.bodyLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Band.entries.forEach { b ->
                        FilterChip(selected = p.band == b, onClick = { app.update { it.copy(band = b) } },
                            label = { Text("${b.label} (${b.ages})") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { app.screen = Screen.ParentGate(Screen.Parent, changePin = true) }) {
                    Text("Tukar PIN ibu bapa")
                }
            }
            Card {
                Text("Kemas kini", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                Stat("Versi app (pelajaran)", "${Content.pack.version}")
                Stat("Versi APK", BuildConfig.VERSION_NAME)
                val checked = updater.lastCheck
                Text(
                    when {
                        checked == 0L -> "Belum disemak lagi."
                        updater.lastError != null -> "Semakan terakhir gagal: ${updater.lastError}"
                        else -> "Disemak: " + android.text.format.DateUtils.getRelativeTimeSpanString(checked)
                    },
                    style = MaterialTheme.typography.bodyMedium, color = Color.Gray,
                )
                if (updater.pending != null) {
                    Text("Pelajaran baharu sedia. Kembali ke peta untuk mula guna.", style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = { updater.checkIfDue(force = true) }) { Text("Semak pelajaran baharu") }
                val release = (updater.pending ?: Content.pack).app
                if (release != null && release.versionCode > BuildConfig.VERSION_CODE) {
                    Spacer(Modifier.height(6.dp))
                    Text("APK versi ${release.versionName} tersedia", style = MaterialTheme.typography.bodyLarge)
                    if (release.notesMs.isNotBlank()) Text(release.notesMs, style = MaterialTheme.typography.bodyMedium)
                    BigButton("Kemas kini app") { app.screen = Screen.Update(back = Screen.Parent) }
                    Text("Tekan Pasang (Install) apabila telefon bertanya. Kemajuan anak kekal.",
                        style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
            Card {
                Text("Penghargaan", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                // Credit for the letter-sound and word clips, as Phonicademy asks
                // (phonicademy.com/audio-license); used with their approval.
                Text("Bunyi huruf (phonics) dan rakaman banyak perkataan dalam aplikasi ini daripada Phonicademy.",
                    style = MaterialTheme.typography.bodyMedium)
                Text("Phonics sounds: Phonicademy (phonicademy.com)", style = MaterialTheme.typography.bodyMedium)
                Text("Sebahagian gambar: Noto Color Emoji, Copyright 2022 Google Inc. (SIL Open Font License 1.1, scripts.sil.org/OFL)",
                    style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PHONICADEMY_URL))) }
                }) { Text("Lawati phonicademy.com", color = JomColors.Blue) }
            }
            Card {
                Text("Privasi", style = MaterialTheme.typography.titleLarge, color = JomColors.Green)
                Text("Kemajuan anak disimpan dalam telefon ini (dan dalam sandaran Google telefon, jika dihidupkan). Tiada iklan, tiada penjejakan, dan suara anak tidak dihantar ke mana-mana. Rakaman “Bunyikan” disimpan dalam telefon ini sahaja (tidak masuk sandaran), dan boleh dimatikan atau dipadam di atas. Aplikasi hanya memuat turun pelajaran baharu; tiada maklumat anak dihantar.",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                if (!confirmDelete) {
                    TextButton(onClick = { confirmDelete = true }) { Text("Padam profil ${p.name}", color = JomColors.Red) }
                } else {
                    Text("Padam semua kemajuan ${p.name}?", color = JomColors.Red)
                    Row {
                        TextButton(onClick = { app.deleteCurrent() }) { Text("Ya, padam", color = JomColors.Red) }
                        TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
                    }
                }
            }
        }
        BigButton("Kembali ke peta") { app.screen = Screen.Map }
        TextButton(onClick = { app.screen = Screen.Profiles }, modifier = Modifier.fillMaxWidth()) { Text("Tukar anak") }
    }
}
