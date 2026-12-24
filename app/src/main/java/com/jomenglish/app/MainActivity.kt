package com.jomenglish.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import com.jomenglish.app.audio.Listener
import com.jomenglish.app.audio.SayCoach
import com.jomenglish.app.audio.Speaker
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.Recordings
import com.jomenglish.app.ui.DressUpScreen
import com.jomenglish.app.ui.GamesScreen
import com.jomenglish.app.ui.JomTheme
import com.jomenglish.app.ui.MapScreen
import com.jomenglish.app.ui.NewProfileScreen
import com.jomenglish.app.ui.ParentGateScreen
import com.jomenglish.app.ui.ParentScreen
import com.jomenglish.app.ui.ProfilesScreen
import com.jomenglish.app.ui.RewardScreen
import com.jomenglish.app.ui.SessionScreen
import com.jomenglish.app.ui.StickersScreen
import com.jomenglish.app.ui.TimeUpScreen
import com.jomenglish.app.ui.UpdateScreen
import com.jomenglish.app.ui.gateExit
import java.io.File
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private lateinit var app: AppState
    private lateinit var speaker: Speaker
    private lateinit var listener: Listener
    private lateinit var coach: SayCoach
    private lateinit var updater: ContentUpdater
    private lateinit var appUpdater: AppUpdater

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updater = ContentUpdater(this)
        updater.loadCached()
        appUpdater = AppUpdater.get(this, Content.pack.app)
        app = AppState(Store(this), Recordings(File(noBackupFilesDir, "recordings")))
        speaker = Speaker(this)
        speaker.speed = app.speechSpeed
        speaker.sfx.enabled = app.soundEffects
        listener = Listener(this)
        coach = SayCoach(this)
        setContent {
            JomTheme {
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(15_000)
                        app.tick(15)
                    }
                }
                val s = app.screen
                // New lessons are switched in between lessons, never during one.
                val idle = s == Screen.Profiles || s == Screen.Map || s == Screen.Parent
                LaunchedEffect(idle, updater.pending) { if (idle) updater.applyPending() }
                BackHandler(enabled = s != Screen.Profiles) {
                    speaker.stop()
                    app.screen = when (s) {
                        is Screen.Map, Screen.NewProfile, Screen.TimeUp -> Screen.Profiles
                        is Screen.Update -> s.back
                        is Screen.ParentGate -> gateExit(s, app)
                        else -> if (app.current != null) Screen.Map else Screen.Profiles
                    }
                }
                when (s) {
                    Screen.Profiles -> ProfilesScreen(app, updater)
                    Screen.NewProfile -> NewProfileScreen(app)
                    Screen.Map -> MapScreen(app, speaker)
                    is Screen.Session -> SessionScreen(app, s.lessonId, speaker, listener, coach)
                    is Screen.Reward -> RewardScreen(app, s, speaker)
                    Screen.Stickers -> StickersScreen(app, speaker)
                    Screen.Games -> GamesScreen(app, speaker)
                    Screen.DressUp -> DressUpScreen(app, speaker)
                    Screen.TimeUp -> TimeUpScreen(app, speaker)
                    is Screen.ParentGate -> ParentGateScreen(app, s)
                    Screen.Parent -> ParentScreen(app, updater, speaker)
                    is Screen.Update -> UpdateScreen(updater, appUpdater) { app.screen = s.back }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.resumed = true
        updater.checkIfDue()
    }

    override fun onPause() {
        app.resumed = false
        speaker.stop()
        listener.cancel()
        coach.cancel()
        super.onPause()
    }

    override fun onDestroy() {
        speaker.shutdown()
        listener.cancel()
        coach.close()
        super.onDestroy()
    }
}
