package com.jomenglish.app.ui.story

/**
 * The moving picture for one story page. It belongs to the page with exactly
 * this [text]: if a lesson's words change over the air, the page shows its
 * emoji again until a new app version brings a picture that fits.
 * After [secs] the story of the page has been told, and small movements go on.
 */
class Scene(val text: String, val secs: Float, val back: Stage.() -> Unit, val play: Stage.() -> Unit)

fun scene(text: String, secs: N, back: Stage.() -> Unit, play: Stage.() -> Unit) = Scene(text, secs.toFloat(), back, play)

object Scenes {
    private val made = HashMap<String, List<Scene>>()

    fun of(lesson: String): List<Scene> = made.getOrPut(lesson) { all[lesson]?.invoke() ?: emptyList() }

    /** The moving picture for this page, or null when there is none that fits its words. */
    fun find(lesson: String, text: String): Scene? = of(lesson).firstOrNull { it.text == text }

    val all: Map<String, () -> List<Scene>> = mapOf(
        "school1" to ::school1, "school2" to ::school2, "market1" to ::market1, "market2" to ::market2,
        "kampung1" to ::kampung1, "kampung2" to ::kampung2, "beach1" to ::beach1, "beach2" to ::beach2,
        "home1" to ::home1, "home2" to ::home2, "park1" to ::park1, "park2" to ::park2,
        "fest1" to ::fest1, "fest2" to ::fest2, "zoo1" to ::zoo1, "zoo2" to ::zoo2,
        "town1" to ::town1, "town2" to ::town2, "sport1" to ::sport1, "sport2" to ::sport2,
        "harbour1" to ::harbour1, "harbour2" to ::harbour2, "clinic1" to ::clinic1, "clinic2" to ::clinic2,
        "numbers1" to ::numbers1, "numbers2" to ::numbers2, "days1" to ::days1, "days2" to ::days2,
        "rooms1" to ::rooms1, "rooms2" to ::rooms2, "clothes1" to ::clothes1, "clothes2" to ::clothes2,
        "pk_welcome" to ::pk_welcome, "pk_everyday" to ::pk_everyday, "pk_rightnow" to ::pk_rightnow, "pk_seasons1" to ::pk_seasons1,
        "pk_holiday1" to ::pk_holiday1, "pk_world1" to ::pk_world1, "pk_from" to ::pk_from, "pk_myweek" to ::pk_myweek, "pk_past1" to ::pk_past1, "pk_celebrate" to ::pk_celebrate,
        "pk_house1" to ::pk_house1, "pk_food" to ::pk_food, "pk_directions" to ::pk_directions, "pk_yesterday" to ::pk_yesterday,
        "pk_eating" to ::pk_eating, "pk_safety" to ::pk_safety, "pk_helping" to ::pk_helping,
        "pk_animals" to ::pk_animals, "pk_sport" to ::pk_sport, "pk_matter" to ::pk_matter,
    )
}
