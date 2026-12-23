package com.jomenglish.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jomenglish.app.AppState
import com.jomenglish.app.BuildConfig
import com.jomenglish.app.ContentUpdater
import com.jomenglish.app.Screen
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.AppStatus
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Buddy
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.Review

private val avatars = listOf("🐱", "🐯", "🐘", "🐢", "🦜", "🐒")

@Composable
fun ProfilesScreen(app: AppState, updater: ContentUpdater) {
    Page {
        Spacer(Modifier.height(24.dp))
        Emoji("🦌", 72, Modifier.fillMaxWidth())
        Text("Jom English!", style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("Siapa yang main hari ini?", style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        app.profiles.forEach { p ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .clickable { app.selectProfile(p.id) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Emoji(p.avatar, 44)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.headlineMedium)
                    Text("${p.band.label} · ⭐ ${p.stars}", style = MaterialTheme.typography.bodyMedium)
                }
                Emoji(Buddy.stages[p.buddyStage], 32)
            }
        }
        Spacer(Modifier.weight(1f))
        if (app.profiles.size < 3) {
            BigButton("+ Tambah anak (Add child)") {
                app.screen = if (app.profiles.isEmpty()) Screen.NewProfile else Screen.ParentGate(Screen.NewProfile)
            }
        }
        VersionLine(updater.appStatus, (updater.pending ?: Content.pack).app?.versionName.orEmpty())
    }
}

/** The installed version, and whether it is the newest one. */
@Composable
fun VersionLine(status: AppStatus, newestName: String) {
    val (text, color) = when (status) {
        AppStatus.LATEST -> "✓ Versi terkini (Latest)" to JomColors.Green
        AppStatus.NEWER_AVAILABLE -> "Versi baharu $newestName tersedia (Update available)" to JomColors.Red
        AppStatus.CHECKING -> "Menyemak versi… (Checking)" to Color.Gray
        AppStatus.UNKNOWN -> "Belum disemak (Not checked)" to Color.Gray
    }
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Versi ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color, textAlign = TextAlign.Center)
        if (status == AppStatus.NEWER_AVAILABLE) {
            Text("Ibu bapa: pilih anak, tekan 🔒, kemudian lihat \"Kemas kini\".",
                style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun NewProfileScreen(app: AppState) {
    var name by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf(avatars.first()) }
    var band by remember { mutableStateOf(Band.TUNAS) }
    Page {
        Text("Profil baharu", style = MaterialTheme.typography.headlineMedium)
        Text("Untuk ibu bapa: isi nama dan pilih peringkat anak.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name, onValueChange = { name = it.take(16) },
            label = { Text("Nama anak") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Text("Pilih gambar", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            avatars.forEach { a ->
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (a == avatar) JomColors.Yellow else Color.White)
                        .clickable { avatar = a },
                    contentAlignment = Alignment.Center,
                ) { Emoji(a, 30) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Peringkat", style = MaterialTheme.typography.titleLarge)
        Band.entries.forEach { b ->
            FilterChip(
                selected = band == b, onClick = { band = b },
                label = { Text("${b.label} · umur ${b.ages} · ${b.cefr}") },
            )
        }
        Spacer(Modifier.weight(1f))
        BigButton("Mula! (Start)", enabled = name.isNotBlank()) { app.addProfile(name, avatar, band) }
    }
}

@Composable
fun MapScreen(app: AppState, speaker: Speaker) {
    val p = app.current ?: return
    val today = app.today()
    val due = Review.due(p.cards, today)
    Page {
        // Header: child, stars, buddy, parent corner
        Row(verticalAlignment = Alignment.CenterVertically) {
            Emoji(p.avatar, 36, Modifier.clickable { app.screen = Screen.Profiles })
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name, style = MaterialTheme.typography.titleLarge)
                Text("⭐ ${p.stars}   📅 ${p.daysActiveThisWeek(today)}/${app.weeklyTargetDays} hari minggu ini",
                    style = MaterialTheme.typography.bodyMedium)
            }
            RoundIconButton("📒") { app.screen = Screen.Stickers }
            Spacer(Modifier.width(8.dp))
            RoundIconButton("🔒", color = JomColors.Soft) { app.screen = Screen.ParentGate(Screen.Parent) }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(JomColors.Soft)
                .clickable { speaker.say("Hello ${p.name}! Let's learn English!") }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Emoji(Buddy.stages[p.buddyStage], 40)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(Buddy.namesMs[p.buddyStage], style = MaterialTheme.typography.titleLarge)
                Text("${p.wordsLearned} perkataan dipelajari", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (due.isNotEmpty()) {
            BigButton("🔁 Ulang kaji (Review) · ${due.size}", color = JomColors.Blue) {
                app.screen = Screen.Session(null)
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(Content.placesFor(p.band)) { place ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Emoji(place.pic, 40)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(place.nameMs, style = MaterialTheme.typography.headlineMedium)
                            Text("${place.name} · ${place.band.label}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    place.lessons.forEach { lesson ->
                        val unlocked = p.isUnlocked(lesson.id)
                        val stars = p.completedLessons[lesson.id]
                        val isNext = p.nextLesson?.id == lesson.id
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isNext) JomColors.Yellow else JomColors.Soft)
                                .border(if (isNext) 3.dp else 0.dp, JomColors.Green, RoundedCornerShape(16.dp))
                                .clickable(enabled = unlocked) { app.screen = Screen.Session(lesson.id) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (unlocked) lesson.sticker else "🔒", fontSize = 28.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(lesson.title, style = MaterialTheme.typography.titleLarge,
                                    color = if (unlocked) JomColors.Ink else Color.Gray)
                                Text(lesson.titleMs, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                            if (stars != null) Text("⭐".repeat(stars), fontSize = 16.sp)
                            else if (isNext) Text("▶", fontSize = 26.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickersScreen(app: AppState) {
    val p = app.current ?: return
    val all = Content.lessons.map { it.sticker }
    Page {
        Text("Buku pelekat saya", style = MaterialTheme.typography.headlineMedium)
        Text("My sticker book · ${p.stickers.size}/${all.size}", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(all) { s ->
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { Emoji(if (s in p.stickers) s else "❔", 48) }
            }
        }
        BigButton("Kembali ke peta (Map)") { app.screen = Screen.Map }
    }
}

@Composable
fun TimeUpScreen(app: AppState, speaker: Speaker) {
    LaunchedEffect(Unit) { speaker.say("Well done today! See you tomorrow!") }
    Page {
        Spacer(Modifier.weight(1f))
        Emoji("🌙🦌", 80, Modifier.fillMaxWidth())
        Text("Jumpa esok!", style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("See you tomorrow! Masa bermain hari ini sudah habis. Bagus, kamu sudah belajar!",
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        BigButton("Tukar pemain", color = JomColors.Blue) { app.screen = Screen.Profiles }
    }
}

@Composable
fun RewardScreen(app: AppState, reward: Screen.Reward, speaker: Speaker) {
    val p = app.current ?: return
    LaunchedEffect(Unit) { speaker.say(if (reward.stars >= 2) "Fantastic! Well done!" else "Good try! Well done!") }
    Page {
        Spacer(Modifier.weight(1f))
        Text(if (reward.lessonId == null) "Ulang kaji selesai!" else "Hebat!",
            style = MaterialTheme.typography.headlineLarge, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { StarRow(reward.stars, size = 56) }
        if (reward.newSticker != null) {
            Spacer(Modifier.height(16.dp))
            Text("Pelekat baharu!", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Emoji(reward.newSticker, 96, Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(16.dp))
        Emoji(Buddy.stages[p.buddyStage], 56, Modifier.fillMaxWidth())
        Text("${Buddy.namesMs[p.buddyStage]} · ${p.wordsLearned} perkataan",
            style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        BigButton("Ke peta (Map)") {
            app.screen = if (app.overDailyCap()) Screen.TimeUp else Screen.Map
        }
    }
}
