package com.jomenglish.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.jomenglish.app.AppState
import com.jomenglish.app.audio.SayCoach
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.Phones
import com.jomenglish.app.data.Rating
import com.jomenglish.app.data.SayTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MicState { IDLE, LISTENING, RATING }

/** What the microphone on a Sound it out page is doing, and the last rating. */
@Stable
class SayItState {
    var mic by mutableStateOf(MicState.IDLE)
    var rating by mutableStateOf<Rating?>(null)
    var note by mutableStateOf<String?>(null)

    /** What Sang Kancil shows while there is no praise to give. */
    val waiting: String? get() = when (mic) {
        MicState.LISTENING -> "Sebut sekarang… (Say it now)"
        MicState.RATING -> "Sekejap… (Let me think)"
        MicState.IDLE -> note
    }
}

/**
 * The "Say" button of a Sound it out page, with the stars under it. The child
 * says [target]; the phone rates it, and the recording is kept for the parent.
 * On a [compact] (short) screen the stars go on the button, as there is no room below.
 */
@Composable
fun SayItButton(
    app: AppState, coach: SayCoach, speaker: Speaker, cheer: Cheer, target: SayTarget, state: SayItState, compact: Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }

    fun cancel() {
        coach.cancel()
        job?.cancel()
        state.mic = MicState.IDLE
    }

    fun start() {
        speaker.stop()
        cheer.clear()
        state.rating = null
        state.note = null
        state.mic = MicState.LISTENING
        val child = app.currentId
        job = scope.launch {
            delay(200)   // lets the app's own voice fade, so it is not rated
            val samples = coach.record()
            if (samples == null) {
                state.mic = MicState.IDLE
                state.note = "Tak dengar. Tekan 🎤 dan sebut kuat sikit!"
                return@launch
            }
            state.mic = MicState.RATING
            val said = coach.rate(samples, target)
            state.mic = MicState.IDLE
            state.rating = said.rating
            cheer.rated(said.rating, target)
            if (child != null && app.keepRecordings) {
                withContext(Dispatchers.IO) { app.recordings.add(child, target.text, samples, said.rating) }
            }
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) start() else state.note = "Minta ibu bapa benarkan mikrofon untuk aplikasi ini."
    }

    LaunchedEffect(Unit) { coach.warmUp() }
    // If the child taps a letter while the microphone is on, the app would hear itself.
    LaunchedEffect(speaker.speaking) { if (speaker.speaking && state.mic == MicState.LISTENING) cancel() }
    DisposableEffect(target) { onDispose { cancel() } }

    BigButton(
        when (state.mic) {
            MicState.IDLE -> state.rating?.takeIf { compact }?.let { "🎤 " + "⭐".repeat(it.stars) + "☆".repeat(Rating.MAX - it.stars) }
                ?: "🎤 Say: ${target.text}"
            MicState.LISTENING -> "👂 ${target.text}…"
            MicState.RATING -> "⏳"
        },
        color = if (state.mic == MicState.LISTENING) JomColors.Red else JomColors.Green,
        enabled = state.mic != MicState.RATING,
        modifier = Modifier.padding(horizontal = 32.dp)
            .then(if (LocalConfiguration.current.screenHeightDp < 600) Modifier.height(50.dp) else Modifier),
    ) {
        when {
            state.mic == MicState.LISTENING -> cancel()
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED -> start()
            else -> permission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    if (compact) return
    Spacer(Modifier.height(6.dp))
    // Keeps its height when empty, so the page does not jump when the stars come.
    Box(Modifier.fillMaxWidth().heightIn(min = 40.dp), contentAlignment = Alignment.Center) {
        state.rating?.let { Box(Modifier.popIn(it)) { StarRow(it.stars, max = Rating.MAX, size = 28) } }
    }
}

/**
 * Praise for a rated try: 5 stars gets confetti, 4 plain praise. If one sound
 * was off, a Malay tip names it, and the word is said again.
 */
private fun Cheer.rated(rating: Rating?, target: SayTarget) {
    if (rating == null) return spoke(2)
    val sound = rating.missed.singleOrNull()?.let { Phones.spell(it.phone) }
    // Cheer has three moods: well said, close, and try again.
    val mood = when (rating.stars) {
        Rating.MAX -> return spoke(3)
        in 3 until Rating.MAX -> 2
        else -> 1
    }
    spoke(mood, answer = target.text, tipMs = when {
        sound != null -> "Dengar bunyi “$sound”, kemudian cuba lagi."
        rating.stars == 3 -> "Dengar perkataan ini, kemudian cuba lagi."
        else -> null
    })
}
