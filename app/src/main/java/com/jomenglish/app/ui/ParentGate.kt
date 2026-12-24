package com.jomenglish.app.ui

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jomenglish.app.AppState
import com.jomenglish.app.Screen
import com.jomenglish.app.data.ParentPin
import kotlinx.coroutines.delay

private enum class GateStep { WELCOME, ENTER, CREATE, REPEAT }

/**
 * Parent gate: a 4-digit PIN the parent chooses the first time. A forgotten PIN is replaced after
 * the phone's own screen lock is passed, so nobody is shut out and no account is needed.
 * [Screen.ParentGate.changePin] goes straight to choosing a new PIN, for a parent who is already inside.
 */
@Composable
fun ParentGateScreen(app: AppState, gate: Screen.ParentGate) {
    val (then, changePin) = gate
    val context = LocalContext.current
    var step by remember {
        mutableStateOf(when {
            changePin -> GateStep.CREATE
            app.hasParentPin -> GateStep.ENTER
            else -> GateStep.WELCOME
        })
    }
    var typed by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var needsPhoneLock by remember { mutableStateOf(false) }
    var waitMs by remember { mutableLongStateOf(app.pinTries.waitMs(SystemClock.elapsedRealtime())) }

    fun go(next: GateStep, note: String = "") {
        step = next; typed = ""; message = note
    }

    val phoneLock = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) go(GateStep.CREATE)
    }

    LaunchedEffect(waitMs > 0) {
        while (waitMs > 0) {
            delay(500)
            waitMs = app.pinTries.waitMs(SystemClock.elapsedRealtime())
        }
    }

    fun complete(pin: String) {
        when (step) {
            GateStep.WELCOME -> Unit
            GateStep.ENTER ->
                if (app.checkParentPin(pin)) app.screen = then
                else {
                    go(GateStep.ENTER, "PIN salah. Cuba lagi.")
                    waitMs = app.pinTries.waitMs(SystemClock.elapsedRealtime())
                }
            GateStep.CREATE -> { chosen = pin; go(GateStep.REPEAT) }
            GateStep.REPEAT ->
                if (pin == chosen) { app.setParentPin(pin); app.screen = then }
                else go(GateStep.CREATE, "PIN tidak sama. Pilih semula.")
        }
    }

    Page {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Untuk ibu bapa sahaja", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            Text(
                when (step) {
                    GateStep.WELCOME -> "Cipta PIN 4 angka untuk membuka ruang ibu bapa. Jangan beritahu anak PIN ini."
                    GateStep.ENTER -> "Masukkan PIN ibu bapa"
                    GateStep.CREATE -> "Pilih PIN baharu (4 angka)"
                    GateStep.REPEAT -> "Masukkan PIN itu sekali lagi"
                },
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            if (step == GateStep.WELCOME) {
                BigButton("Cipta PIN") {
                    // If the phone has a screen lock, a child can't be the one who chooses the PIN.
                    val confirm = phoneLockIntent(context)
                    if (confirm != null) phoneLock.launch(confirm) else go(GateStep.CREATE)
                }
            } else {
                PinDots(typed.length)
                Text(
                    if (waitMs > 0) "Terlalu banyak cubaan. Tunggu ${(waitMs + 999) / 1000} saat." else message,
                    style = MaterialTheme.typography.bodyMedium, color = JomColors.Red,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp),
                )
                Keypad(
                    enabled = waitMs <= 0,
                    onDigit = { d ->
                        message = ""
                        typed += d
                        if (typed.length == ParentPin.LENGTH) complete(typed)
                    },
                    onDelete = { typed = typed.dropLast(1) },
                )
            }
            if (step == GateStep.ENTER) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    val confirm = phoneLockIntent(context)
                    if (confirm != null) phoneLock.launch(confirm) else needsPhoneLock = true
                }) { Text("Lupa PIN?") }
                if (needsPhoneLock) {
                    Text("Telefon ini belum ada kunci skrin. Tetapkan kunci skrin telefon dahulu, kemudian tekan \"Lupa PIN?\" sekali lagi untuk memilih PIN baharu.",
                        style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }
                    }) { Text("Buka tetapan telefon", color = JomColors.Blue) }
                }
            }
        }
        TextButton(
            onClick = { app.screen = gateExit(gate, app) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Batal") }
    }
}

/** Where a parent goes who leaves the gate without passing it. */
fun gateExit(gate: Screen.ParentGate, app: AppState): Screen = when {
    gate.changePin -> gate.then
    gate.then is Screen.Update -> gate.then.back
    app.current != null -> Screen.Map
    else -> Screen.Profiles
}

/** Android's own "confirm your screen lock" page, or null when the phone has no screen lock. */
@Suppress("DEPRECATION") // Its replacement needs an extra library and still falls back to this on older phones.
private fun phoneLockIntent(context: Context): Intent? =
    (context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager)
        .createConfirmDeviceCredentialIntent("Untuk ibu bapa sahaja", "Sahkan kunci telefon untuk memilih PIN baharu.")

@Composable
private fun PinDots(filled: Int) {
    Row(
        Modifier.semantics { contentDescription = "$filled daripada ${ParentPin.LENGTH} angka" },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(ParentPin.LENGTH) { i ->
            Box(
                Modifier
                    .size(20.dp)
                    .background(if (i < filled) JomColors.Green else Color.White, CircleShape)
                    .border(2.dp, JomColors.Green, CircleShape),
            )
        }
    }
}

@Composable
private fun Keypad(enabled: Boolean, onDigit: (String) -> Unit, onDelete: () -> Unit) {
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "Padam"))
    Column(Modifier.widthIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    if (key.isEmpty()) Spacer(Modifier.weight(1f))
                    else Surface(
                        onClick = { if (key == "Padam") onDelete() else onDigit(key) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f).height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (enabled) Color.White else JomColors.Soft,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                key,
                                style = if (key == "Padam") MaterialTheme.typography.bodyMedium
                                else MaterialTheme.typography.headlineMedium,
                                color = if (enabled) JomColors.Ink else Color.Gray,
                            )
                        }
                    }
                }
            }
        }
    }
}
