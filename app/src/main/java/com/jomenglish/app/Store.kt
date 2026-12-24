package com.jomenglish.app

import com.jomenglish.app.audio.SpeechSpeed
import com.jomenglish.app.data.Band
import com.jomenglish.app.data.Accessories
import com.jomenglish.app.data.Profile
import com.jomenglish.app.data.ReviewCard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything is stored on the phone (offline-first, nothing leaves the device).
 * A small JSON blob in SharedPreferences is enough for 3 profiles.
 */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("jom_english", Context.MODE_PRIVATE)

    var dailyCapMinutes: Int
        get() = prefs.getInt("daily_cap", 15)
        set(v) = prefs.edit().putInt("daily_cap", v).apply()

    var weeklyTargetDays: Int
        get() = prefs.getInt("weekly_target", 4)
        set(v) = prefs.edit().putInt("weekly_target", v).apply()

    var speechSpeed: SpeechSpeed
        get() = SpeechSpeed.entries.firstOrNull { it.name == prefs.getString("speech_speed", null) } ?: SpeechSpeed.SLOW
        set(v) = prefs.edit().putString("speech_speed", v.name).apply()

    var soundEffects: Boolean
        get() = prefs.getBoolean("sound_effects", true)
        set(v) = prefs.edit().putBoolean("sound_effects", v).apply()

    /** Keep the child's Sound it out recordings on this phone, for the parent to play. */
    var keepRecordings: Boolean
        get() = prefs.getBoolean("keep_recordings", true)
        set(v) = prefs.edit().putBoolean("keep_recordings", v).apply()

    /** Salted hash of the parent's PIN (see ParentPin), or null before one is chosen. */
    var parentPin: String?
        get() = prefs.getString("parent_pin", null)
        set(v) = prefs.edit().putString("parent_pin", v).apply()

    fun loadProfiles(): List<Profile> {
        val raw = prefs.getString("profiles", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun saveProfiles(profiles: List<Profile>) {
        val arr = JSONArray()
        profiles.forEach { arr.put(toJson(it)) }
        prefs.edit().putString("profiles", arr.toString()).apply()
    }

    private fun toJson(p: Profile) = JSONObject().apply {
        put("id", p.id)
        put("name", p.name)
        put("avatar", p.avatar)
        put("band", p.band.name)
        put("malayHelper", p.malayHelper)
        put("worn", JSONArray().apply { p.worn.forEach { put(it) } })
        put("allUnlocked", p.allUnlocked)
        put("skipButtons", p.skipButtons)
        put("completed", JSONObject().apply { p.completedLessons.forEach { (k, v) -> put(k, v) } })
        put("cards", JSONObject().apply {
            p.cards.forEach { (k, c) -> put(k, JSONArray().put(c.box).put(c.dueDay)) }
        })
        put("activeDays", JSONArray().apply { p.activeDays.forEach { put(it) } })
        put("seconds", JSONObject().apply { p.secondsByDay.forEach { (k, v) -> put(k.toString(), v) } })
    }

    private fun fromJson(o: JSONObject): Profile {
        val completed = o.optJSONObject("completed") ?: JSONObject()
        val cards = o.optJSONObject("cards") ?: JSONObject()
        val days = o.optJSONArray("activeDays") ?: JSONArray()
        val secs = o.optJSONObject("seconds") ?: JSONObject()
        return Profile(
            id = o.getString("id"),
            name = o.getString("name"),
            avatar = o.getString("avatar"),
            band = runCatching { Band.valueOf(o.getString("band")) }.getOrDefault(Band.TUNAS),
            malayHelper = o.optBoolean("malayHelper", true),
            worn = o.optJSONArray("worn")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() }
                ?: Accessories.fromOldHat(o.optString("hat")),
            allUnlocked = o.optBoolean("allUnlocked", false),
            skipButtons = o.optBoolean("skipButtons", false),
            completedLessons = completed.keys().asSequence().associateWith { completed.getInt(it) },
            cards = cards.keys().asSequence().associateWith {
                val a = cards.getJSONArray(it); ReviewCard(a.getInt(0), a.getLong(1))
            },
            activeDays = (0 until days.length()).map { days.getLong(it) }.toSet(),
            secondsByDay = secs.keys().asSequence().associate { it.toLong() to secs.getInt(it) },
        ).let {
            // Before 0.9.0 a king always wore the crown and no hat was saved, so it keeps the crown.
            if (!o.has("hat") && !o.has("worn") && it.buddyStage == 3) it.wear(Accessories.crown) else it
        }
    }
}
