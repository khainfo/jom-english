package com.jomenglish.app

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jomenglish.app.audio.SpeechSpeed
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Accessories
import com.jomenglish.app.data.Content
import com.jomenglish.app.data.ParentPin
import com.jomenglish.app.data.PinTries
import com.jomenglish.app.data.PraisePicker
import com.jomenglish.app.data.Profile
import com.jomenglish.app.data.Recordings
import com.jomenglish.app.data.Review
import java.util.TimeZone

sealed interface Screen {
    data object Profiles : Screen
    data object NewProfile : Screen
    data object Map : Screen
    /** A daily adventure. lessonId == null means a review-only round. */
    data class Session(val lessonId: String?) : Screen
    data class Reward(
        val lessonId: String?,
        val stars: Int,
        val newSticker: String?,
        val newAccessories: List<String> = emptyList(),
        val buddyGrew: Boolean = false,
    ) : Screen
    /** Free bonus games with words from finished lessons. */
    data object Games : Screen
    data object DressUp : Screen
    data object Stickers : Screen
    data object TimeUp : Screen
    data class ParentGate(val then: Screen, val changePin: Boolean = false) : Screen
    data object Parent : Screen
    /** Updates the app itself; [back] is where the parent came from. */
    data class Update(val back: Screen) : Screen
}

class AppState(private val store: Store, val recordings: Recordings) {
    var profiles by mutableStateOf(store.loadProfiles())
        private set
    var currentId by mutableStateOf<String?>(null)
        private set
    var screen by mutableStateOf<Screen>(Screen.Profiles)
    var dailyCapMinutes by mutableIntStateOf(store.dailyCapMinutes)
        private set
    var weeklyTargetDays by mutableIntStateOf(store.weeklyTargetDays)
        private set

    var speechSpeed by mutableStateOf(store.speechSpeed)
        private set

    var soundEffects by mutableStateOf(store.soundEffects)
        private set

    var keepRecordings by mutableStateOf(store.keepRecordings)
        private set

    /** Turning it off stops new recordings; the parent deletes the old ones separately. */
    fun chooseKeepRecordings(on: Boolean) {
        keepRecordings = on; store.keepRecordings = on
    }

    /** Kept for the whole time the app is open, so praise does not start over each lesson. */
    val praise = PraisePicker()

    /** The lesson last opened from the map, so the map can come back to the same place. */
    var lastLessonId: String? = null
        private set

    fun openLesson(id: String) {
        lastLessonId = id
        screen = Screen.Session(id)
    }

    /** Set by the activity so time only counts while the app is on screen. */
    var resumed = false

    val current: Profile? get() = profiles.firstOrNull { it.id == currentId }

    fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    fun overDailyCap(): Boolean {
        val p = current ?: return false
        return dailyCapMinutes > 0 && p.secondsToday(today()) >= dailyCapMinutes * 60
    }

    fun selectProfile(id: String) {
        if (id != currentId) lastLessonId = null
        currentId = id
        screen = if (overDailyCap()) Screen.TimeUp else Screen.Map
    }

    fun addProfile(name: String, avatar: String, band: Band) {
        val p = Profile(
            id = System.currentTimeMillis().toString(),
            name = name.trim().ifEmpty { "Kawan" },
            avatar = avatar,
            band = band,
            malayHelper = band == Band.TUNAS,   // Malay support fades as the child moves up
        )
        save(profiles + p)
        selectProfile(p.id)
    }

    fun deleteCurrent() {
        currentId?.let { recordings.deleteAll(it) }
        save(profiles.filterNot { it.id == currentId })
        currentId = null
        screen = Screen.Profiles
    }

    fun update(change: (Profile) -> Profile) {
        save(profiles.map { if (it.id == currentId) change(it) else it })
    }

    private fun save(list: List<Profile>) {
        profiles = list
        store.saveProfiles(list)
    }

    fun setDailyCap(minutes: Int) {
        dailyCapMinutes = minutes; store.dailyCapMinutes = minutes
    }

    fun setWeeklyTarget(days: Int) {
        weeklyTargetDays = days; store.weeklyTargetDays = days
    }

    fun chooseSpeechSpeed(speed: SpeechSpeed) {
        speechSpeed = speed; store.speechSpeed = speed
    }

    fun chooseSoundEffects(on: Boolean) {
        soundEffects = on; store.soundEffects = on
    }

    /** Kept here, not on the gate page, so leaving and coming back does not skip the wait. */
    val pinTries = PinTries()

    val hasParentPin: Boolean get() = store.parentPin != null

    fun setParentPin(pin: String) {
        require(ParentPin.isValid(pin))
        store.parentPin = ParentPin.encode(pin)
        pinTries.reset()
    }

    fun checkParentPin(pin: String): Boolean {
        val ok = store.parentPin?.let { ParentPin.matches(pin, it) } == true
        if (ok) pinTries.reset() else pinTries.missed(SystemClock.elapsedRealtime())
        return ok
    }

    /** Called every few seconds; counts play time for the parent view and time cap. */
    fun tick(seconds: Int) {
        if (!resumed || currentId == null) return
        val s = screen
        if (s is Screen.Map || s is Screen.Session || s is Screen.Reward || s is Screen.Stickers ||
            s is Screen.Games || s is Screen.DressUp) {
            val day = today()
            update { it.copy(secondsByDay = it.secondsByDay + (day to it.secondsToday(day) + seconds)) }
            if (s is Screen.Map && overDailyCap()) screen = Screen.TimeUp
        }
    }

    /**
     * Records a finished session. [results] maps word ids from Play to whether
     * the child got them right; they feed the spaced review queue.
     */
    fun finishSession(lessonId: String?, stars: Int, results: Map<String, Boolean>) {
        val day = today()
        val lesson = lessonId?.let { Content.lesson(it) }
        val before = current
        val hadSticker = lesson != null && current?.completedLessons?.containsKey(lesson.id) == true
        update { p ->
            var cards = p.cards
            lesson?.words?.forEach { w -> if (w.id !in cards) cards = cards + (w.id to Review.introduce(day)) }
            results.forEach { (id, ok) -> cards = cards + (id to Review.answer(cards[id], ok, day)) }
            val completed = if (lesson == null) p.completedLessons
            else p.completedLessons + (lesson.id to maxOf(stars, p.completedLessons[lesson.id] ?: 0))
            p.copy(cards = cards, completedLessons = completed, activeDays = p.activeDays + day)
        }
        val after = current
        val grew = before != null && after != null && after.buddyStage > before.buddyStage
        val gained = if (before == null || after == null) emptyList()
        else Accessories.all.filter { after.canWear(it) && !before.canWear(it) }
        // New accessories go straight on; the child can change them on the dress-up page.
        if (gained.isNotEmpty()) update { gained.fold(it) { p, item -> p.wear(item) } }
        screen = Screen.Reward(
            lessonId, stars,
            newSticker = if (lesson != null && !hadSticker) lesson.sticker else null,
            newAccessories = gained.map { it.id },
            buddyGrew = grew,
        )
    }
}
