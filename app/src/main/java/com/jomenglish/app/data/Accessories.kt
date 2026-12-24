package com.jomenglish.app.data

/**
 * Where an accessory goes on the doll, from the back to the front. She wears
 * one thing on each spot, so things from different spots go on together.
 */
enum class Spot { GLOW, BACK, COLLAR, NECK, EARS, HAIR, EYES, HEAD }

/**
 * Something for the doll to wear. [stars] is the total that unlocks it. Its
 * pictures are acc_[id] and icon_[id], made by tools/doll/make_doll.py. [en] is
 * said when the child puts it on, so dressing up is English practice too.
 */
data class Accessory(val id: String, val en: String, val spot: Spot, val stars: Int)

object Accessories {
    /** Not bought with stars: it comes when the doll becomes a princess. */
    val crown = Accessory("crown", "a golden crown", Spot.HEAD, 0)

    // The first five are all for different spots, so they can be worn together.
    val all = listOf(
        Accessory("bow", "a pink bow", Spot.HAIR, 3),
        Accessory("pearls", "a pearl necklace", Spot.NECK, 6),
        Accessory("sun_hat", "a sun hat", Spot.HEAD, 9),
        Accessory("heart_earrings", "heart earrings", Spot.EARS, 12),
        Accessory("heart_glasses", "heart glasses", Spot.EYES, 15),
        Accessory("top_hat", "a top hat", Spot.HEAD, 18),
        Accessory("lace_collar", "a lace collar", Spot.COLLAR, 21),
        Accessory("fairy_wings", "fairy wings", Spot.BACK, 24),
        Accessory("magic_stars", "magic stars", Spot.GLOW, 27),
        Accessory("orchid", "pretty flowers", Spot.HAIR, 30),
        Accessory("heart_necklace", "a heart necklace", Spot.NECK, 34),
        Accessory("star_earrings", "star earrings", Spot.EARS, 38),
        Accessory("flower_crown", "a flower crown", Spot.HEAD, 42),
        Accessory("grad_cap", "a graduation cap", Spot.HEAD, 45),
        Accessory("star_glasses", "star glasses", Spot.EYES, 49),
        Accessory("gold_collar", "a gold collar", Spot.COLLAR, 53),
        Accessory("butterfly_wings", "butterfly wings", Spot.BACK, 57),
        Accessory("ruby_necklace", "a ruby necklace", Spot.NECK, 61),
        Accessory("butterfly", "a blue butterfly", Spot.HAIR, 65),
        Accessory("diamond_earrings", "diamond earrings", Spot.EARS, 70),
        Accessory("tiara", "a sparkling tiara", Spot.HEAD, 75),
        Accessory("rainbow", "a rainbow", Spot.GLOW, 82),
        Accessory("star_clip", "a gold star", Spot.HAIR, 90),
        crown,
    )

    private val byId = all.associateBy { it.id }

    fun find(id: String): Accessory? = byId[id]

    /** Hats saved as emoji before 0.16.0, when the child could wear only one. */
    private val oldHats = mapOf(
        "🎀" to "bow", "👒" to "sun_hat", "🎩" to "top_hat", "🌺" to "orchid",
        "🎓" to "grad_cap", "🦋" to "butterfly", "🌟" to "star_clip", "👑" to "crown",
    )

    fun fromOldHat(pic: String): Set<String> = setOfNotNull(oldHats[pic])
}
