package com.jomenglish.app.ui.story

private fun Stage.pier() { sea(96); box(0, 168, 320, 32, 0xB07E4C); for (i in 0..15) line(i * 22, 169, i * 22 - 6, 200, 1.2, 0x8A5A34); box(0, 166, 320, 5, 0xC9955E); for (i in 0..3) { box(20 + i * 92, 146, 7, 24, 0x7E5636, 2); circ(23.5 + i * 92, 146, 4.5, 0x9A6A42) } }
private fun Stage.fishShop() { room(0xCFEAF3, 0xB9CBD6); box(60, 18, 200, 24, 0x2F6FC2, 4); write("FISH", 160, 37, 15, 0xFFFFFF, 3); fish(94, 31, .8, c = 0xFFC83D); fish(226, 31, .8, c = 0xFFC83D, dir = -1) }
private fun Stage.fishBasket(x: N, y: N) = at(x, y) { svg("M-27 -36L27 -36L18 0L-18 0Z", 0xD9A66E); svg("M-24 -26L24 -26M-21 -14L21 -14M-11 -35L-8 -1M11 -35L8 -1", 0xB07E4C, 1.4); arc(0, -36, 26, 22, 180, 180, 2.6, 0xB07E4C) }
private val sixFish = listOf(0x7FA9C9, 0xE59A4E, 0x8FBF9A)
private fun Stage.counter() { box(176, 120, 150, 70, 0x3F87D9, 3); box(170, 112, 156, 12, 0xE9F8FF, 3); for (i in 0..13) circ(178 + i * 11, 113 + i % 2 * 3, 5, 0xF6FCFF) }
private val fishman = Cast.raviAyah.copy(apron = 0xFFFFFF, top = 0x57B368, hat = Hat.CAP)

fun harbour1() = listOf(
    scene("Adam sees a big ship.", 5.5, { pier() }) {
        waves(108, 4)
        val g = go(0, 3); ship(mix(420, 214, g), 158, 1.12, -1)
        box(0, 168, 320, 32, 0xB07E4C); for (i in 0..15) line(i * 22, 169, i * 22 - 6, 200, 1.2, 0x8A5A34); box(0, 166, 320, 5, 0xC9955E)
        person(Cast.adam, 56, 194, s = 1.45, turn = .75, face = Face.WOW, look = 1, far = arm(105 + wob(.9, 5), 0), tilt = -8)
        if (t > 3) noise(150, 70, 180, 0xFFFFFF, 1.6)
    },
    scene("Then he goes to the fish shop with Ayah.", 5.5, { daySky(); cloud(60, 26); box(0, 150, 320, 50, 0xD9C6A2); box(150, 46, 180, 106, 0xEAF6FA, 2); box(150, 40, 180, 26, 0x2F6FC2, 3); write("FISH SHOP", 238, 59, 12, 0xFFFFFF, 2.6); for (i in 0..8) box(150 + i * 20, 66, 20, 12, if (i % 2 == 0) 0x3F87D9 else 0xFFFFFF); box(172, 84, 52, 68, 0x2F5FA8, 2); box(177, 89, 42, 63, 0xBFE8F7); box(238, 88, 70, 40, 0xBFE8F7, 2); for (i in 0..2) fish(254 + i * 19, 104 + i % 2 * 10, .6, c = FUN[i + 1]); fade(0, 100, 150, 50, 0x3AA6DC, 0x6FD3E8) }) {
        waves(110, 2); box(150, 46, .1, 1, 0xEAF6FA)
        val p = lin(0, 4); val x = mix(-10, 160, p); val y = mix(194, 172, p); val l = if (p < 1) Legs.WALK else Legs.STAND; val h = spot(x + 21, y - 46)
        person(Cast.ayah, x + 40, y, s = 1.15, legs = l, near = reach(h), far = if (p < 1) null else arm(110, 0), face = Face.HAPPY)
        person(Cast.adam, x, y + 2, s = 1.2, legs = l, far = reach(h), face = Face.HAPPY)
    },
    scene("Ayah gets six fish.", 6.5, { fishShop() }) {
        person(fishman, 270, 180, dir = -1, s = 1.05, turn = .4, face = Face.HAPPY, shadow = false, far = arm(50 + wob(1, 10), 20)); counter()
        person(Cast.adam, 42, 194, s = 1.2, turn = .7, face = Face.WOW, look = 1)
        person(Cast.ayah, 98, 192, s = 1.2, turn = .6, face = Face.HAPPY, far = reach(128, 134), near = reach(118, 138))
        svg("M122 138L172 138L164 172L130 172Z", 0xC98F56); 
        for (i in 0..5) { val a = .6f + i * .7f; val p = go(a, a + .6); if (p > 0) { val sx = 214f; val ex = 132f + (i % 3) * 16; val y = mix(106, 132 - (i / 3) * 9, p) - 50 * p * (1 - p) * 4 * .6f; fish(mix(sx, ex, p), y, 1, if (p < 1) 0 else -70 + i * 6, c = listOf(0x7FA9C9, 0xE59A4E, 0x8FBF9A)[i % 3]) } else fish(196 + i * 19, 108, .75, c = listOf(0x7FA9C9, 0xE59A4E, 0x8FBF9A)[i % 3]) }
        fishBasket(147, 174)
        val n = ((t - 1.2f) / .7f).toInt().coerceIn(-1, 5) + 1; if (n > 0) at(147, 96, 1 + .3 * (1 - ((t - .5f) / .7f % 1f)).coerceIn(0f, 1f) * (if (n < 6) 1 else 0)) { circ(0, -6, 14, 0xFFFFFF); write("$n", 0, 1, 14, 0x2F6FC2, 3) }
    },
    scene("\"Is there a shark?\" asks Adam. \"No!\" says Ayah.", 6.5, { fishShop() }) {
        person(fishman, 270, 180, dir = -1, s = 1.05, turn = .4, face = Face.HAPPY, shadow = false); counter()
        for (i in 0..5) fish(100 + (i % 3) * 13, 160 - (i / 3) * 7, .8, -70 + i * 6, c = sixFish[i % 3]); at(107, 194, .85) { fishBasket(0, 0) }
        val no = t > 3.2
        val a = person(Cast.adam, 60, 194, s = 1.4, turn = .6, face = if (no) Face.LAUGH else Face.TALK, far = if (no) null else arm(80 + wob(1, 8), 20), look = 1)
        val b = person(Cast.ayah, 146, 194, dir = -1, s = 1.25, turn = .35, face = if (no) Face.LAUGH else Face.SMILE, tilt = if (no) wob(1.3, 7) else 0, near = if (no) arm(-60, 10) else null, far = if (no) arm(60 + wob(1.6, 14), 40) else null)
        if (!no) bubble(74, 66, 52, 24, spot(a.mouth.x + 4, a.mouth.y - 12), pop(.5)) { shark(-6, 0, .85); write("?", 41, 8, 16, 0xE5484D, 3) }
        else { bubble(206, 72, 36, 24, spot(b.mouth.x + 10, b.mouth.y), pop(3.2)) { shark(0, 0, .7); no(0, 0, 18, pop(3.5)) } }
    },
)

private fun Stage.seaTable() { sea(100); fade(0, 150, 320, 50, 0xF6DDA0, 0xE8C67F); svg("M160 0L20 26L300 26Z", 0xE5484D); svg("M160 0L110 26L210 26Z", 0xFFFFFF); box(157, 20, 6, 130, 0xF4F1E4) }
fun harbour2() = listOf(
    scene("Mei Ling has chicken and chips.", 5.5, { seaTable() }) {
        waves(112, 3)
        val b = if (t < 1.2) 0f else bite(.55)
        val hand = between(spot(182, 150), spot(168, 120), b)
        person(Cast.meiLing, 158, 206, s = 1.8, turn = .05, face = if (t < 1.2) Face.HAPPY else if (b > .6) Face.OPEN else Face.CHEW, near = reach(134, 156), far = reach(hand), shadow = false)
        table(160, 212, 240, 44, cloth = 0xFFF3D6); plate(128, 168, 1.6); chicken(112, 156, 1.35, -10); chicken(134, 158, 1.3, 8); chips(200, 160, 1.6)
        if (b > .05) box(hand.x - 1, hand.y - 10, 3.4, 13, 0xFFD55A, .8)
        if (t < 1.4) sparkles(160, 150, 70, 20, 6)
    },
    scene("Ravi has a red chilli. It is too hot!", 6, { seaTable() }) {
        waves(112, 3)
        val e = go(.8, 1.8); val hot = t > 2.6
        person(if (hot) Cast.ravi.copy(skin = blend(0xB87848, 0xE8452A, go(2.6, 3.6) * .6)) else Cast.ravi, 160, 206, s = 1.8, turn = .05, face = if (hot) Face.OPEN else if (t > 1.9) Face.CHEW else Face.HAPPY, far = if (hot) reach(182 + wob(3, 8), 128) else reach(between(spot(192, 146), spot(172, 124), e)), near = if (hot) reach(138 - wob(3, 8), 128) else arm(-20, 30), tilt = if (hot) wob(3, 4) else 0, shadow = false)
        if (!hot) chilli(mix(196, 178, e), mix(140, 119, e), 1.3 * (if (t > 1.9) .6 else 1.0), -20)
        if (hot) { for (i in 0..2) { val f = (t * 2.2f + i / 3f) % 1f; at(166 + f * 46, 126 - f * 6, .8 + f * 1.3, 78) { ghost(1 - f) { svg("M0 0C-7 -5 -4 -12 0 -18C4 -12 7 -5 0 0Z", 0xFF7A1F); svg("M0 0C-4 -3 -2 -7 0 -10C2 -7 4 -3 0 0Z", 0xFFE36B) } } }; smoke(128, 86, 1.6, a = .9); smoke(192, 86, 1.6, a = .9); for (i in 0..3) { val f = (t + i / 4f) % 1f; oval(136 + i * 16, 86 + f * 22, 2, 3.2, 0x8FD6F5, 1 - f) } }
        table(160, 212, 240, 44, cloth = 0xFFF3D6); plate(108, 168, 1.2); chilli(100, 162, 1); chilli(114, 160, 1, 14); glass(230, 166, 1.4)
    },
    scene("He drinks lots of water.", 5.5, { seaTable() }) {
        waves(112, 3)
        val n = (t / 1.6f).toInt(); val f = (t / 1.6f) - n; val up = kotlin.math.sin((f * 1.25f).coerceAtMost(1f) * 3.14f)
        val hand = between(spot(190, 154), spot(174, 128), (up * 1.6f).coerceAtMost(1f))
        person(Cast.ravi, 160, 206, s = 1.8, turn = .05, face = if (up > .5) Face.KISS else Face.HAPPY, far = reach(hand), tilt = -8 * up, near = reach(140, 158), shadow = false)
        table(160, 212, 240, 44, cloth = 0xFFF3D6)
        for (i in 0..4) if (i != 2) glass(66 + i * 28 + (if (i > 2) 46 else 0), 166, 1.35, if (i < n) 0 else .8)
        at(hand.x + 3, hand.y + 6, 1.5, -58 * up) { glass(0, 0, 1, .85 * (1 - f)) }
        if (up > .5) for (i in 0..2) { val q = (t * 2 + i / 3f) % 1f; oval(150 - i * 4, 126 + q * 22, 1.8, 2.8, 0x8FD6F5, 1 - q) }
    },
    scene("Then they share the cherries. Yum!", 6, { seaTable() }) {
        waves(112, 3)
        val b = bite(.5); val c = bite(.42)
        person(Cast.meiLing, 104, 206, s = 1.55, turn = .3, face = if (b > .7) Face.OPEN else Face.HAPPY, far = reach(between(spot(136, 160), spot(114, 132), b)), shadow = false)
        person(Cast.ravi, 220, 206, dir = -1, s = 1.55, turn = .3, face = if (c > .7) Face.OPEN else Face.HAPPY, far = reach(between(spot(188, 160), spot(210, 132), c)), shadow = false)
        table(160, 212, 260, 44, cloth = 0xFFF3D6); plate(162, 170, 1.5); for (i in 0..6) cherries(142 + (i % 4) * 13 + i / 4 * 7, 160 - i / 4 * 10, 1)
        if (b in .1f..0.95f) between(spot(136, 156), spot(114, 128), b).let { cherries(it.x, it.y, 1) }; if (c in .1f..0.95f) between(spot(188, 156), spot(210, 128), c).let { cherries(it.x, it.y, 1) }
        hearts(162, 90, 4)
    },
)

fun clinic1() = listOf(
    scene("Nina has a bad tooth.", 5.5, { living(0xE9DDF5) }) {
        person(Cast.nina, 104, 200, s = 1.8, turn = .1, face = Face.SAD, near = reach(84, 128), far = reach(122, 128), tilt = wob(.8, 5), shadow = false)
        oval(84, 126, 6, 6, Cast.nina.skin); oval(80, 118, 8, 6, 0xF0626A, .5)
        bubble(228, 82, 52, 54, spot(118, 116), pop(.8)) { tooth(0, 4, 1.7, 1f, Face.SAD); at(16, -18) { svg("M0 0L6 -10L3 -11L10 -22", 0xE5484D, 2.6, .5 + wob(2, .5)) } }
        for (i in 0..2) burst(72, 114, 24, (t * 1.2f + i / 3f) % 1f, 0xE5484D, 5)
    },
    scene("She goes to the clinic with Mum.", 5.5, { clinicFront() }) {
        val p = lin(0, 4); val x = mix(-16, 196, p); val y = mix(190, 172, p); val l = if (p < 1) Legs.WALK else Legs.STAND; val h = spot(x + 21, y - 44)
        if (p > .8) { box(222, 84, 38, 72, 0xFFF3D0); val d = go(3.2, 4); box(222 - 15 * d, 84, 18.6, 72, 0x8FD3F5, 0, .9); box(241.4 + 15 * d, 84, 18.6, 72, 0x8FD3F5, 0, .9) }
        person(Cast.mum, x + 38, y, s = 1.05, legs = l, near = reach(h), face = Face.CALM)
        person(Cast.nina, x, y + 2, s = 1.15, legs = l, far = reach(h), near = reach(x - 2, y - 58), face = Face.SAD)
    },
    scene("\"Open your mouth,\" says the dentist.", 6, { clinic(); svg("M150 0L150 26L196 44", 0x9AA8B5, 4); box(180, 40, 34, 10, 0xEEF3F7, 5) }) {
        val o = go(1.6, 2.4); glow(150, 118, 90, 0xFFF8D0, .5)
        // The dentist's chair.
        svg("M58 96L70 90L98 156L150 160L152 172L90 172Z", 0x5FB5C4); box(102, 172, 18, 18, 0x8794A2); box(88, 188, 46, 6, 0x8794A2, 3)
        val nn = person(Cast.nina, 116, 200, s = 1.55, turn = .55, rot = -14, seat = 26, legs = Legs.SIT, face = if (o > .4) Face.OPEN else Face.CALM, near = arm(50, 30), far = arm(50, 30), shadow = false)
        val d = person(Cast.dentist.copy(mask = t > 2.6), 236, 194, dir = -1, s = 1.2, turn = .6, lean = 8, face = Face.TALK, far = reach(mix(200, 164, o), mix(130, 120, o)), near = reach(206, 140))
        if (o > .5) { at(d.far.x, d.far.y, 1, -50) { line(0, 0, 0, -16, 2, 0x9AA8B5); circ(0, -19, 4, 0xCFE6EC); arc(0, -19, 4, 4, 0, 360, 1.2, 0x9AA8B5) } }
        if (t < 2.4) bubble(232, 40, 34, 21, spot(d.mouth.x, d.mouth.y - 14), pop(.4)) { oval(0, 0, 14, 12 , 0xA8323E); box(-10, -11, 20, 5, 0xFFFFFF, 2); oval(0, 7, 8, 4, 0xF0737C) }
    },
    scene("Now the tooth is good. Thumbs up!", 5.5, { clinic() }) {
        val c = go(.4, 1.4)
        tooth(96, 84, 2.3 + .15 * wob(.8, 1), 1 - c); if (c >= 1) { sparkles(96, 78, 60, 56, 9, 0xFFFFFF) }
        val j = person(Cast.nina, 226, 198, dir = -1, s = 1.7, turn = .1, face = Face.HAPPY, far = arm(100, 26), near = arm(-24, 40), shadow = false)
        val k = pop(1.2)
        at(j.far.x - 4, j.far.y - 4, 1.2 * k.coerceAtLeast(.6f)) { box(-8, -5, 15, 13, Cast.nina.skin, 5); box(-7, -19 * k, 7, 18, Cast.nina.skin, 3.5); for (i in 0..2) line(-4, 0 + i * 3.4, 6, 0 + i * 3.4, 1, dark(Cast.nina.skin, .25)) }
        if (t > 1.6) burst(j.far.x - 4, j.far.y - 12, 34, (t * .7f) % 1f, 0xFFC22E)
    },
)

fun clinic2() = listOf(
    scene("Adam sneezes. Achoo! Achoo!", 5, { living(0xE3EDDA) }) {
        val f = (t / 2.2f) % 1f; val gather = if (f < .4f) f / .4f else 0f; val out = if (f in .4f..0.75f) (f - .4f) / .35f else 0f
        person(Cast.adam, 128, 200, s = 1.8, turn = .5, face = if (out > 0) Face.KISS else if (gather > .3f) Face.OPEN else Face.SAD, tilt = -16 * gather + 22 * kotlin.math.sin(out * 3.14f), lean = -4 * gather + 12 * kotlin.math.sin(out * 3.14f), far = reach(176, 140), shadow = false)
        box(168, 132, 20, 16, 0xFFFFFF, 2); circ(174, 144, 5.6, Cast.adam.skin)
        if (out > 0) { for (i in 0..13) { val a = (scatter(i) - .5f) * 1.2f; val d = 20 + out * (50 + scatter(i, 1) * 60); circ(158 + kotlin.math.cos(a) * d, 116 + kotlin.math.sin(a) * d, 2.2, 0x8FD6F5, 1 - out) }; at(238, 56, 1 + .3 * kotlin.math.sin(out * 3.14f)) { svg("M-58 -4L-44 -14L-46 -28L-26 -22L-12 -34L0 -22L18 -34L24 -20L46 -26L42 -10L60 0L44 9L48 24L26 18L12 32L-2 20L-20 30L-26 16L-48 22L-42 8Z", 0xFFFFFF); write("ACHOO!", 0, 6, 13, 0xE5484D, 3) } }
        for (i in 0..2) box(226 + i * 16, 188 - i % 2 * 4, 12, 8, 0xFFFFFF, 3)
    },
    scene("\"You need to sleep,\" says the doctor.", 5.5, { clinic(); chair(98, 190, 1.4) }) {
        person(Cast.adam, 96, 192, s = 1.35, turn = .55, seat = 25, legs = Legs.SIT, face = Face.SAD, tilt = 6)
        val d = person(Cast.doctor, 214, 194, dir = -1, s = 1.25, turn = .5, face = Face.TALK, far = arm(70 + wob(.8, 8), 30), near = arm(20, 60))
        svg("M-8 0C-8 16 8 16 8 0M0 12L0 22", 0x44506B, 0.01); at(210, 116) { svg("M-8 -6C-8 10 6 10 6 -6M-1 6L-1 16", 0x44506B, 2.2); circ(-1, 18, 3.4, 0x9AA8B5) }
        bubble(118, 42, 50, 30, spot(d.mouth.x, d.mouth.y), pop(.7)) { at(0, 24, .62) { bed(0, 0); person(Cast.adam, -44, -32, s = .8, rot = 0, face = Face.SLEEP, turn = 0, seat = -6, shadow = false, legs = Legs.FLOOR); quilt(0, 0) }; zzz(12, -8) }
    },
    scene("Adam sleeps and sleeps.", 6, { bedroom(true); bed(166, 190, 1.7) }) {
        val hump = 7 + wob(.28, 2)
        at(112, 131, 1, -78) { person(Cast.adam, 0, 62, s = 1.45, turn = .1, face = Face.SLEEP, shadow = false) }
        quilt(166, 190, 1.7, hump = hump); zzz(120, 104, 0xFFFFFF)
        // The moon goes down and the sun comes up in the window.
        clip(30, 28, 60, 48) { val d = (t * .16f) % 1f; if (d > .5) box(30, 28, 60, 48, 0xA9E0F7, 0, ((d - .5f) * 6).coerceAtMost(1f)); if (d < .5f) moon(36 + d * 100, 60 - 60 * d * 2 * (1 - d * 2) * 1.2, 7) else sun(36 + (d - .5f) * 100, 62 - 60 * (d - .5f) * 2 * (2 - d * 2) * 1.2, 7) }
        line(60, 28, 60, 76, 2, 0xFFFFFF); line(30, 52, 90, 52, 2, 0xFFFFFF)
    },
    scene("Now he is well. See his big smile!", 5, { bedroom(); sun(286, 26, 12) }) {
        val g = go(.4, 1.2)
        person(Cast.adam, 160, 214, s = 2.2, turn = 0, face = Face.HAPPY, near = arm(-40 - 70 * g, 10 - 40 * g), far = arm(40 + 70 * g, -10 + 40 * g), tilt = wob(.7, 4), shadow = false)
        // A closer look at the smile.
        val y = 214 - 2.2f * 54 + 9.5f
        at(161, y, .9 + .15 * wob(.8, 1) + g * .3) { pie(0, 0, 13, 14, 0, 180, 0xA8323E); pie(0, 0, 12, 7, 0, 180, 0xFFFFFF); for (i in -2..2) line(i * 4, 1, i * 4, 5, .5, 0xD5DAE3) }
        sparkles(161, y, 70, 50, 9)
    },
)
