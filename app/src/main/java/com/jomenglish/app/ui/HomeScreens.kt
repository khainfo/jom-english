package com.jomenglish.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jomenglish.app.AppState
import com.jomenglish.app.BuildConfig
import com.jomenglish.app.ContentUpdater
import com.jomenglish.app.Screen
import com.jomenglish.app.audio.Fx
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.AppRelease
import com.jomenglish.app.data.AppStatus
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Buddy
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.Praise
import com.jomenglish.app.data.PraiseLine
import com.jomenglish.app.data.Review

private val avatars = listOf("🐱", "🐯", "🐘", "🐢", "🦜", "🐒")

@Composable
fun ProfilesScreen(app: AppState, updater: ContentUpdater) {
    Page {
        // Only this part scrolls, so the versions and the download link stay in view on small phones.
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Doll(DollLook(1), 120.dp, mood = Mood.HAPPY)
            }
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
                    Doll(DollLook(p), 56.dp)
                }
            }
        }
        if (app.profiles.size < 3) {
            BigButton("+ Tambah anak (Add child)") {
                app.screen = if (app.profiles.isEmpty()) Screen.NewProfile else Screen.ParentGate(Screen.NewProfile)
            }
        }
        val pack = updater.pending ?: Content.pack
        VersionLine(updater.appStatus, pack.version, pack.app)
    }
}

/**
 * The two versions a parent may need: the app's lessons, which update by
 * themselves, and the installed APK, which the parent has to replace by hand.
 * When the APK is outdated it links straight to the newest one.
 */
@Composable
fun VersionLine(status: AppStatus, contentVersion: Int, newest: AppRelease?) {
    val context = LocalContext.current
    val (text, color) = when (status) {
        AppStatus.LATEST -> "✓ APK terkini (Latest)" to JomColors.Green
        AppStatus.NEWER_AVAILABLE -> "APK ini sudah lama (Outdated)" to JomColors.Red
        AppStatus.CHECKING -> "Menyemak versi… (Checking)" to Color.Gray
        AppStatus.UNKNOWN -> "Belum disemak (Not checked)" to Color.Gray
    }
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Versi app (pelajaran): $contentVersion", style = MaterialTheme.typography.bodyMedium)
        Text("Versi APK: ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color, textAlign = TextAlign.Center)
        if (status == AppStatus.NEWER_AVAILABLE && newest != null) {
            TextButton(onClick = { openApkDownload(context, newest) }) {
                Text("Muat turun APK ${newest.versionName} (Download)", color = JomColors.Blue,
                    textDecoration = TextDecoration.Underline, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Opens the newest APK's link in the phone's browser, which downloads it. */
fun openApkDownload(context: Context, release: AppRelease) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.apkUrl))) }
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
                        // All six share the row, so the last one is not cut off on a narrow phone.
                        .weight(1f, fill = false)
                        .widthIn(max = 52.dp)
                        .aspectRatio(1f)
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
    var greeting by remember { mutableStateOf<PraiseLine?>(null) }
    var jump by remember { mutableIntStateOf(0) }
    val places = Content.placesFor(p.band)
    // Open at the place with the next lesson, not always at the top. With all lessons
    // open the child may be anywhere, so come back to the lesson just played.
    val startAt = app.lastLessonId?.takeIf { p.allUnlocked } ?: p.nextLesson?.id
    val list = rememberLazyListState(places.indexOfFirst { pl -> pl.lessons.any { it.id == startAt } }.coerceAtLeast(0))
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
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(JomColors.Soft)
                .clickable {
                    val hello = app.praise.next(Praise.greetings)
                    greeting = hello
                    jump++
                    speaker.say("Hello ${p.name}! ${hello.en}")
                }
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Doll(DollLook(p), 76.dp, mood = if (greeting == null) Mood.IDLE else Mood.HAPPY, jump = jump)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    val hello = greeting
                    Text(hello?.en ?: Buddy.namesMs[p.buddyStage], style = MaterialTheme.typography.titleLarge)
                    Text(hello?.ms ?: "${p.wordsLearned} perkataan dipelajari", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Games use words from finished lessons, so they open after the first one.
                if (p.completedLessons.isNotEmpty()) {
                    MapButton("🎈 Permainan", Modifier.weight(1f)) { speaker.stop(); app.screen = Screen.Games }
                }
                MapButton("👒 Hias", Modifier.weight(1f)) { speaker.stop(); app.screen = Screen.DressUp }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (due.isNotEmpty()) {
            BigButton("🔁 Ulang kaji (Review) · ${due.size}", color = JomColors.Blue) {
                app.screen = Screen.Session(null)
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn(Modifier.weight(1f), list, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(places) { place ->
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
                                .clickable(enabled = unlocked) { app.openLesson(lesson.id) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (unlocked) lesson.sticker else "🔒", fontSize = 28.sp, fontFamily = pictureFont(lesson.sticker))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(lesson.title, style = MaterialTheme.typography.titleLarge,
                                    color = if (unlocked) JomColors.Ink else Color.Gray)
                                Text(lesson.titleMs, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                            }
                            if (stars != null) Text("⭐".repeat(stars), fontSize = 16.sp)
                            else if (isNext) Text("▶", fontSize = 26.sp, modifier = Modifier.pulse())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun StickersScreen(app: AppState, speaker: Speaker) {
    val p = app.current ?: return
    val lessons = Content.lessons
    Page {
        Text("Buku pelekat saya", style = MaterialTheme.typography.headlineMedium)
        Text("My sticker book · ${p.stickers.size}/${lessons.size}", style = MaterialTheme.typography.bodyLarge)
        Text("Sentuh pelekat untuk dengar!", style = MaterialTheme.typography.bodyMedium, color = JomColors.Blue)
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(lessons) { lesson ->
                val got = lesson.id in p.completedLessons
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    if (got) Emoji(lesson.sticker, 48, Modifier.bouncyClick { speaker.cheer(Fx.POP, lesson.title) })
                    else Emoji("❔", 48)
                }
            }
        }
        BigButton("Kembali ke peta (Map)") { speaker.stop(); app.screen = Screen.Map }
    }
}

@Composable
fun TimeUpScreen(app: AppState, speaker: Speaker) {
    LaunchedEffect(Unit) { speaker.say("Well done today! See you tomorrow!") }
    val look = app.current?.let { DollLook(it) } ?: DollLook(1)
    Page {
        Spacer(Modifier.weight(1f))
        Emoji("🌙", 48, Modifier.fillMaxWidth())
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Doll(look, 150.dp, mood = Mood.HAPPY) }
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
    val cheer = remember { Cheer(speaker, app.praise, DollLook(p), p.malayHelper) }
    // The new sticker waits inside a gift box until the child taps it.
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cheer.finished(p.name) }
    val center = Modifier.fillMaxWidth()
    WithConfetti(cheer, pieces = 70) {
        Page {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center) {
                Text(cheer.line?.en ?: "", style = MaterialTheme.typography.headlineMedium,
                    modifier = center, textAlign = TextAlign.Center)
                Text(cheer.line?.ms ?: "", style = MaterialTheme.typography.bodyLarge, color = JomColors.Blue,
                    modifier = center, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Box(center, contentAlignment = Alignment.Center) { StarRow(reward.stars, size = 52) }
                if (reward.newSticker != null) {
                    Spacer(Modifier.height(12.dp))
                    Box(center, contentAlignment = Alignment.Center) {
                        if (opened) {
                            Emoji(reward.newSticker, 92, Modifier.popIn(true))
                        } else {
                            Emoji("🎁", 92, Modifier.pulse().bouncyClick {
                                opened = true
                                cheer.surprise(Fx.GIFT, "A new sticker!")
                            })
                        }
                    }
                    Text(if (opened) "Pelekat baharu!" else "Sentuh hadiah! (Tap the gift)",
                        style = MaterialTheme.typography.titleLarge, modifier = center, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(16.dp))
                Box(center, contentAlignment = Alignment.Center) {
                    Doll(DollLook(p), 112.dp, mood = Mood.HAPPY, jump = cheer.jump)
                }
                Text("${Buddy.namesMs[p.buddyStage]} · ${p.wordsLearned} perkataan",
                    style = MaterialTheme.typography.bodyLarge, modifier = center, textAlign = TextAlign.Center)
                if (reward.newAccessories.isNotEmpty()) {
                    Row(center.popIn(true), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
                        reward.newAccessories.forEach { AccessoryIcon(it, 56.dp) }
                    }
                }
                val news = listOfNotNull(
                    if (reward.buddyGrew) "🎉 Anak patung dapat baju baharu!" else null,
                    if (reward.newAccessories.isNotEmpty()) "Hiasan baharu untuk anak patung!" else null,
                )
                news.forEach {
                    Text(it, style = MaterialTheme.typography.titleLarge, color = JomColors.Green,
                        modifier = center.popIn(it), textAlign = TextAlign.Center)
                }
            }
            BigButton("Ke peta (Map)") {
                speaker.stop()
                app.screen = if (app.overDailyCap()) Screen.TimeUp else Screen.Map
            }
        }
    }
}
