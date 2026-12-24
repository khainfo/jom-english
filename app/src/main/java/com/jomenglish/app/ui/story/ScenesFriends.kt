package com.jomenglish.app.ui.story

// Stories for ages 9 to 10: school friends, the farm, Grandma's visit and a letter.

private val adam = Cast.uniform(Cast.adam)
private val nina = Cast.uniform(Cast.nina)
private val ravi = Cast.uniform(Cast.ravi)
private val mei = Cast.uniform(Cast.meiLing)
private val sara = Cast.uniform(Cast.sara)

/** Children at their desks, seen from the front, along the bottom. */
private fun Stage.pupils(vararg who: Look, y: N = 204, face: Face = Face.SMILE, up: Float = 0f, clap: Boolean = false, look: N = 0) {
    val gap = 320f / who.size
    for ((i, w) in who.withIndex()) { val x = gap * (i + .5f); val c = kotlin.math.abs(wob(1.4, 9, i * .13))
        person(w, x, y.toFloat() - up * hop(1.4, 5, i * .2), s = 1.05, turn = 0, face = face, shadow = false, look = look, near = if (clap) reach(x - 1 - c, y.toFloat() - 34) else arm(-20, 50), far = if (clap) reach(x + 1 + c, y.toFloat() - 34) else arm(20, -50)) }
}
private fun Stage.saraCat(p: Float) {
    // Her drawing appears line by line.
    if (p > 0) { oval(0, 6, 15 * p, 12 * p, 0xF0A04A); circ(0, -10, 11 * p, 0xF0A04A) }
    if (p > .4f) { svg("M-10 -16L-9 -28L-1 -20ZM10 -16L9 -28L1 -20Z", 0xF0A04A); svg("M13 12C26 10 24 -6 18 -8", 0xF0A04A, 4) }
    if (p > .7f) { circ(-4, -11, 1.8, 0x33222A); circ(4, -11, 1.8, 0x33222A); svg("M-2 -7L2 -7L0 -5ZM0 -5C-1 -2 -4 -2 -5 -4M0 -5C1 -2 4 -2 5 -4M-8 -7L-17 -9M-8 -5L-17 -4M8 -7L17 -9M8 -5L17 -4", 0x33222A, 1) }
}

fun pk_welcome() = listOf(
    scene("There is a new girl in class today.", 5.5, { classroom() }) {
        person(Cast.teacher, 214, 176, dir = -1, s = 1, turn = .4, face = if (t > 2) Face.TALK else Face.SMILE, far = if (t > 2) arm(80, 5) else null)
        comes(sara, -20, 150, 178, .3, 2.2, 1.1) { person(sara, 150, 178, s = 1.1, turn = 0, face = Face.HAPPY, far = wave()) }
        if (t > 2.4) sparkles(150, 120, 40, 40, 6)
        for ((i, w) in listOf(adam, nina, mei, ravi).withIndex()) person(w, 40 + i * 80, 226, s = 1.1, turn = 0, back = true, shadow = false, far = if (t > 3 && i % 2 == 0) wave(i * .2) else null)
    },
    scene("Her name is Sara. She has got short hair and glasses.", 6, { classroom() }) {
        person(sara, 160, 216, s = 2.1, turn = 0, face = if (t < 2) Face.HAPPY else Face.SMILE, far = if (t < 1.8) wave() else if (t < 4) reach(191, 114) else reach(180, 108), near = if (t in 1.8f..4f) reach(129, 114) else null, tilt = if (t in 1.8f..4f) wob(.8, 7) else 0, shadow = false)
        if (t < 2.2) bubble(248, 60, 40, 17, spot(196, 106), pop(.3)) { write("SARA", 0, 7, 14, 0x7A5CC8, 3) }
        if (t in 2f..4f) sparkles(160, 78, 60, 24, 7); if (t > 4) { sparkles(160, 106, 44, 14, 6, 0xFFFFFF); burst(160, 104, 60, lin(4, 4.8), 0xFFC22E, 12) }
    },
    scene("\"I can draw,\" says Sara. \"Can you draw, Adam?\"", 6, { classroom() }) {
        val ask = t > 3
        val a = person(sara, 112, 194, s = 1.45, turn = .5, face = Face.TALK, near = arm(18, 60), far = if (ask) arm(80 + wob(1, 6), 10) else arm(110 + wob(1.4, 10), 20))
        if (!ask) pencil(a.far.x + 2, a.far.y - 12, 1.3, 200)
        person(adam, 222, 194, dir = -1, s = 1.45, turn = .5, face = if (ask) Face.WOW else Face.SMILE, near = if (ask) arm(-30, -50) else null)
        if (!ask) bubble(72, 56, 34, 28, spot(116, 104), pop(.4)) { at(0, 5, .8) { saraCat(1f) } } else bubble(154, 48, 38, 26, spot(124, 104), pop(3)) { pencil(-12, 0, 1.1, 30); write("?", 14, 8, 17, 0xE5484D, 3.4) }
    },
    scene("\"No, I can't,\" says Adam. \"But I can sing!\"", 6, { classroom() }) {
        val sing = t > 2.6
        person(sara, 84, 194, s = 1.4, turn = .6, face = if (sing) Face.HAPPY else Face.SMILE)
        person(adam, 196, 194, dir = -1, s = 1.55, turn = .25, face = if (sing) Face.OPEN else Face.TALK, tilt = if (sing) wob(.9, 7) else wob(1.6, 7), near = if (sing) arm(-70 - wob(.9, 10), -20) else arm(-50, -70), far = if (sing) arm(100 + wob(.9, 12), 10) else arm(50, 70))
        if (sing) music(206, 96, 6, 110, 0xE5484D) else bubble(252, 50, 34, 25, spot(206, 100), pop(.4)) { pencil(0, 0, 1.1, 30); no(0, 0, 16, pop(.8)) }
    },
    scene("Sara draws a cat. Adam sings a funny cat song.", 7, { classroom() }) {
        val g = lin(.4, 3.4)
        at(160, 60, 1.05) { saraCat(g) }; at(160, 60, 1.05) { ghost(.4) { box(0, 0, .1, .1, 0xFFFFFF) } }
        val hx = 136 + wob(1.1, 9); val hy = 82 + wob(1.5, 8)
        person(sara, 108, 194, s = 1.5, turn = .8, back = false, face = Face.HAPPY, far = if (g < 1) reach(hx, hy + 24) else arm(60, 40), look = 1)
        if (g < 1) box(hx - 1, hy + 14, 4, 11, 0xFFFFFF, 1)
        person(adam, 232, 194 - hop(1.6, 6), dir = -1, s = 1.5, turn = .2, face = Face.OPEN, near = reach(243, 116), far = reach(218, 116), tilt = wob(.8, 10))
        for (k in listOf(-1, 1)) at(230 + k * 15 + wob(.8, 3), 88 - hop(1.6, 6), 1, k * 14 + wob(.8, 10)) { svg("M-7 6L0 -14L7 6Z", 0xF0A04A); svg("M-3.500 4L0 -8L3.500 4Z", 0xF4A9A0) }
        music(248, 80, 5, 90, 0x7A5CC8); if (t % 2.4 < 1.2) bubble(286, 60, 30, 13, spot(244, 104)) { write("MEOW", 0, 4.500, 9, 0xF08A24) }
    },
    scene("The class laughs and claps. Now they are all friends.", 6.5, { classroom(); at(160, 60, 1.05) { saraCat(1f) } }) {
        val hug = go(3, 4)
        if (hug <= 0f) { person(sara, 126, 178, s = 1.2, turn = .2, face = Face.HAPPY); person(adam, 196, 178, dir = -1, s = 1.2, turn = .2, face = Face.HAPPY, lean = 20 * bump(.6, 2)); pupils(nina, ravi, mei, y = 214, face = Face.LAUGH, clap = true); for (i in 0..2) burst(53 + i * 107, 178, 20, (t * 1.4f + i * .13f) % 1f, 0xFFC22E, 6) }
        else { for ((i, w) in listOf(ravi, adam, sara, nina, mei).withIndex()) { val x = 160 + (i - 2) * mix(66, 47, hug); person(w, x, 192 - hop(1.2, 5, i * .2), s = 1.25, turn = 0, face = Face.LAUGH, near = if (i == 0) arm(-140 + wob(1.4, 12), 0) else reach(x - 30, 146), far = if (i == 4) arm(140 - wob(1.4, 12), 0) else reach(x + 30, 146)) }; hearts(160, 96, 6, from = 3.4) }
    },
)

private val farmer = Cast.tokWan.copy(hat = Hat.STRAW)
private fun Stage.farm() { daySky(); cloud(200, 26); hills(108, 0x8FCB86); for (i in 0..4) box(0, 134 + i * 7, 320, 7, if (i % 2 == 0) 0xA8D86A else 0x8CC653); grass(166, 0x86C96B); stiltHouse(250, 150, .75); palm(306, 160, .9f, 6) }
fun pk_everyday() = listOf(
    scene("Tok Wan is a farmer. He works every day.", 6, { farm() }) {
        val c = (t * .55f) % 1f; val sw = if (c < .5f) c * 2 else 2 - c * 2
        val hx = mix(124, 146, sw); val hy = mix(92, 148, sw)
        for (i in 0..6) at(176 + i * 22, 192) { val g = (.5f + .5f * go(i * .5, i * .5 + 1)); at(0, 0, g) { svg("M0 0L0 -18M0 -6C-8 -8 -9 -14 -9 -18M0 -9C8 -11 9 -17 9 -20", 0x3F9650, 2.6) } }
        person(farmer, 108, 192, s = 1.35, turn = .75, lean = 6 + 16 * sw, face = Face.SMILE, far = reach(hx, hy), near = reach(hx - 14, hy + 8))
        at(hx, hy, 1.1, mix(-40, 40, sw)) { line(0, 34, 0, -22, 3, 0x9A6A42); svg("M-2 32L16 34L14 40L-3 38Z", 0x8A93A0) }
        if (sw > .9f) dust(168, 190, 0xB08A5A, -1)
        val s = (t * .12f) % 1f; sun(30 + s * 260, 60 - 40 * kotlin.math.sin(s * 3.14f), 11)
    },
    scene("He gets up at five and drinks hot tea.", 7, { bedroom(false, 0xE9D9BE); window(30, 28, 60, 48, 0x4A4A8A, 0xFF9AB5); box(236, 120, 60, 70, 0xB07E4C, 3); box(230, 114, 72, 7, 0xC98F5E, 2); bed(110, 192, 1.6) }) {
        val up = go(1.4, 2.4); val tea = t > 3.4f
        clock(252, 96, 1.2, 5, 0, if (t < 1.6) 1f else 0f); if (t < 1.6) { noise(276, 88, -20, 0xE5484D); noise(228, 88, 200, 0xE5484D) }
        cup(288, 114, .8, steam = !tea)
        val who = Cast.tokWan
        if (up < 1) { at(mix(58, 100, up), 134, 1, mix(-78, 0, up)) { person(who, 0, mix(90, 32, up), s = 1.25, turn = .1, seat = if (up > .5) 10 else null, face = if (t < 1) Face.SLEEP else Face.WOW, shadow = false) }; quilt(110, 192, 1.6, 0x57A868, 7 * (1 - up)) }
        else { val b = if (tea) bite(.5) else 0f; val h = between(spot(206, 122), spot(188, 98), b); person(who, 176, 194, s = 1.35, turn = .35, face = if (b > .6) Face.KISS else Face.HAPPY, far = reach(h), near = null); quilt(110, 192, 1.6, 0x57A868); at(h.x + 6, h.y + 8, 1.15, -30 * b) { cup(0, 0) } }
    },
    scene("He feeds the hens and finds the eggs.", 7, { farm(); box(210, 128, 100, 12, 0xC98F5E, 2); fade(210, 140, 100, 40, 0xD9A66E, 0xB98249); for (i in 0..4) line(214 + i * 23, 142, 214 + i * 23, 178, 1.4, 0x9A6A42); svg("M200 130L226 100L296 100L320 130Z", 0xA8503C) }) {
        val find = t > 3.6f
        svg("M222 176C222 162 298 162 298 176Z", 0xE8C465)
        for (i in 0..3) { val x = 122 + i * 26 + wob(.3, 5, i * .3); hen(x, 194 - i % 2 * 12, .95, if (i % 2 == 0) 1 else -1, listOf(0xF3EDE2, 0xC9743A, 0x8A5A3C, 0xF3EDE2)[i], hop(1.2, 1, i * .3)) }
        if (!find) { for (i in 0..11) { val f = (t * 1.1f + i / 12f) % 1f; circ(92 + f * (34 + i * 5), 128 - 30 * f * (1 - f) + f * 58, 1.6, 0xF2C14E) }; person(farmer, 58, 194, s = 1.3, turn = .7, face = Face.HAPPY, far = arm(80 + wob(1.1, 18), 10), near = arm(24, 50)); bucket(46, 158, .9, 0x57A868, true); for (i in 0..2) egg(240 + i * 20, 168, .9) }
        else { val p = go(3.6, 4.4); val g = go(5, 5.8); person(farmer, mix(58, 186, p), 194, s = 1.3, turn = .7, legs = if (p < 1) Legs.WALK else Legs.STAND, lean = 14 * go(4.4, 4.8), face = if (g > 0) Face.HAPPY else Face.WOW, far = if (p >= 1) reach(226, mix(162, 128, g)) else null); if (p >= 1) { egg(228, mix(156, 118, g), 1.1 + .4 * g); if (g >= 1) sparkles(228, 118, 24, 20, 6) }; for (i in 1..2) egg(240 + i * 20, 168, .9) }
    },
    scene("Nina eats an egg for breakfast. Yum!", 5.5, { kitchen() }) {
        val b = if (t < 1) 0f else bite(.5); val h = between(spot(184, 156), spot(170, 126), b)
        person(nina, 160, 208, s = 1.75, turn = .05, face = if (b > .7) Face.OPEN else if (t < 1) Face.HAPPY else Face.CHEW, far = reach(h), near = reach(130, 160), shadow = false)
        table(160, 214, 250, 46, cloth = 0xFFF3D6); plate(160, 168, 1.6); friedEgg(156, 164, 1.6 - .5 * lin(1, 6)); slice(192, 160, .8, 20); glass(98, 168, 1.2, c = 0xFFFFFF)
        fork(h.x + 2, h.y - 8, 1.1, -40); if (b in .05f..0.7f) { circ(h.x - 6, h.y - 15, 3.6, 0xFFB52E) }; hearts(160, 74, 4)
    },
    scene("Then Nina goes to school by bus.", 6, { street(); box(214, 60, 106, 86, 0xFFF1CF, 2); svg("M206 62L222 42L320 42L320 62Z", 0xD8604B); box(232, 66, 70, 13, 0x3F6FB5, 2); write("SCHOOL", 267, 76, 7.5, 0xFFFFFF); box(254, 108, 28, 38, 0x7E5636); for (i in 0..1) box(224 + i * 66, 92, 20, 20, 0x8FD3F5) }) {
        val p = 1 - (1 - lin(0, 4)).let { it * it }
        bus(mix(-120, 130, p), 186, 1.3, 1, brake = t > 3) { person(nina, 26, 34, turn = 0, s = .78, face = Face.HAPPY, shadow = false, far = arm(118 + wob(1.5, 10), 26)) }
        if (p < .9) speed(mix(-120, 130, p) - 92, 120, 50)
    },
    scene("\"I want to be a farmer, too,\" says Nina.", 6, { farm() }) {
        person(farmer, 236, 192, dir = -1, s = 1.25, turn = .5, face = if (t > 3) Face.LAUGH else Face.SMILE, far = if (t > 3) arm(60, 30) else null)
        person(nina, 146, 194, s = 1.4, turn = .5, face = Face.TALK, far = arm(80 + wob(1, 8), 20), near = arm(20, 40))
        bubble(78, 62, 56, 44, spot(134, 108), pop(.5), think = true) { box(-46, 20, 92, 8, 0x8CC653, 4); person(nina.copy(hat = Hat.STRAW), -10, 24, s = .72, turn = .2, face = Face.HAPPY, shadow = false); hen(26, 24, .62, -1, peck = hop(1.2, 1)); corn(-36, 12, .7) }
        if (t > 3.4) hearts(192, 90, 4, from = 3.4)
    },
)

private val gScarf = Cast.grandma
fun pk_rightnow() = listOf(
    scene("The phone rings. \"Grandma is coming today!\" says Mum.", 7, { living(); box(206, 128, 66, 46, 0xB07E4C, 3); box(200, 122, 78, 7, 0xC98F5E, 2) }) {
        val ans = t > 2.4f
        homePhone(238, 122 - (if (!ans) hop(8, 2) else 0f), 1.3, if (ans) 1f else 0f)
        if (!ans) { noise(266, 100, -20, 0xE5484D, 1.4, 3); noise(210, 100, 200, 0xE5484D, 1.4, 3) }
        if (!ans) person(Cast.mum, mix(40, 158, lin(.6, 2.2)), 192, s = 1.25, turn = .7, legs = if (t in .6f..2.2f) Legs.WALK else Legs.STAND, face = Face.WOW)
        else { val m = person(Cast.mum, 158, 192, s = 1.25, turn = .2, face = if (t > 3.4) Face.TALK else Face.SMILE, far = reach(177, 90), near = if (t > 3.4) arm(-60 + wob(1.2, 14), -30) else null); at(178, 90, 1, 75) { box(-15, -3, 30, 6, 0xC2303A, 3); box(-16, -3, 8, 9, 0xC2303A, 3); box(8, -3, 8, 9, 0xC2303A, 3) }
            if (t > 3.4) bubble(78, 62, 46, 40, spot(m.mouth.x - 8, m.mouth.y), pop(3.4)) { at(-8, 34, .62) { person(gScarf, 0, 0, turn = 0, face = Face.HAPPY, shadow = false, far = wave()) }; heart(28, -8, 1.2) } }
    },
    scene("Everyone is busy. Mum is cleaning the floor.", 6, { living() }) {
        val m = wob(.6, 24)
        for (i in 0..6) { val x = 150 + i * 22; if ((x / 40) % 2 == 0) star(x, 184, 3, 0xFFFFFF, 0, .7) }
        val hand = spot(150 + m * .5f, 124)
        person(Cast.mum, 122, 188, s = 1.25, turn = .6, lean = 6 + m * .2f, face = Face.SMILE, far = reach(hand), near = reach(hand.x - 8, hand.y + 18))
        mop(180 + m, 176, 1.3, -26 + m * .3f); oval(190 + m, 191, 30, 3.5, 0xBDE8FF, .7); sparkles(200, 180, 50, 12, 6, 0xFFFFFF)
        bucket(262, 188, 1.4, 0x57A868); bubbles(262, 162, 12, 5)
        person(Cast.ayah.copy(apron = 0xFFFFFF), 292, 168, dir = if (t % 4 < 2) -1 else 1, s = .9, turn = .6, legs = Legs.WALK, step = t * .8f, face = Face.CALM); 
    },
    scene("Ayah is cooking chicken and rice.", 6, { kitchen() }) {
        val st = wob(1, 9)
        val f = (t % 2.4f) / 2.4f; val tos = ((f - .5f) / .35f).coerceIn(0f, 1f)
        pot(140, 106, 1.25); smoke(140, 82, 1.5, a = .9); at(140, 86) { rice(0, 2, .9) }
        val h = spot(196 + st * .4f, 104 - 6 * bump2(tos)); pan(224 + st * .3f, 102 - 6 * bump2(tos), 1.2)
        for (i in 0..2) chicken(214 + i * 9 + st * .3f, 96 - 46 * 4 * tos * (1 - tos) * (1 - i * .15f), .85, tos * 360)
        for (i in 0..3) { val q = (t * 1.6f + i / 4f) % 1f; circ(214 + i * 6, 96 - q * 12, 1.2, 0xFFE08A, 1 - q) }; smoke(228, 86, 1.6, a = .9)
        person(Cast.ayah.copy(apron = 0xFFFFFF), 176, 194, s = 1.3, turn = .2, face = Face.HAPPY, near = reach(146 + wob(1, 5), 104), far = reach(214, 106))
        spoon(146 + wob(1, 5), 92, 1.2, 180)
    },
    scene("\"Where is Adam? Is he helping?\" asks Mum.", 6, { living() }) {
        table(238, 190, 130, 60, cloth = 0xF6A8A0)
        val x = 92; val m = person(Cast.mum, x, 192, s = 1.3, turn = .3, dir = if (t % 3 < 1.5) -1 else 1, face = Face.TALK, near = arm(-60, -50), far = arm(60, 50))
        bubble(168, 48, 48, 30, spot(m.mouth.x + 16, m.mouth.y - 4), pop(.4)) { at(-14, 34, .72) { clip(-40, -90, 80, 74) { person(Cast.adam, 0, 0, turn = 0, shadow = false) } }; write("?", 24, 10, 22, 0xE5484D, 4) }
        if (t > 3) { box(212, 186, 16, 5, 0xE8453C, 2.5); zzz(232, 128, 0x5B6BB5) }
    },
    scene("No, he isn't. He is sleeping under the table!", 6, { living() }) {
        at(160, 176, 1, 0) { person(Cast.adam, 56, 0, rot = -82, s = 1.35, turn = .3, face = Face.SLEEP, shadow = false, near = arm(20, 30), far = arm(30, 20)) }
        table(160, 192, 230, 84); box(44, 102, 232, 8, 0xF6A8A0, 3); for (i in 0..18) pie(50 + i * 12.2f, 109, 6.2, 9, 0, 180, 0xF6A8A0)
        zzz(92, 138, 0xFFFFFF)
        person(Cast.mum, mix(360, 292, go(1.2, 2.4)), 196, dir = -1, s = 1.2, turn = .7, lean = 14 * go(2.4, 3), face = if (t > 2.4) Face.WOW else Face.SMILE)
    },
    scene("Ding dong! Grandma is here. Adam is running to the door.", 7, { living(); box(236, 48, 62, 128, 0x7E5636, 2); box(241, 53, 52, 123, 0xBFE8F7) }) {
        val open = go(1.2, 2)
        clip(241, 40, 52, 140) { box(241, 140, 52, 40, 0x7CC768); person(gScarf, 268, 178, dir = -1, s = 1.05, turn = .4, face = Face.HAPPY, far = arm(112 + wob(1.5, 12), 20)) }
        box(241 + 46 * open, 53, 52 - 46 * open, 123, blend(0x4C8C7A, 0x2F6255, open), 1); if (open < .5) circ(248 + 40 * open, 116, 2.6, 0xFFD23F)
        if (t < 1.6) { bubble(178, 50, 46, 16, spot(230, 90), pop(.2)) { write("DING DONG!", 0, 4.500, 9, 0xE5484D, 2) }; noise(232, 84, 180, 0xE5484D) }
        val p = lin(1.6, 4); val x = mix(30, 196, p)
        if (p < 1) { speed(x - 26, 120, 44, 24, 0x9A6A42); person(Cast.adam, x, 192, s = 1.35, turn = .8, legs = Legs.RUN, face = Face.LAUGH) } else { person(Cast.adam, 196, 192, s = 1.35, turn = .7, face = Face.LAUGH, near = arm(110, 0), far = arm(105, 0)); hearts(222, 80, 5, from = 4) }
    },
)
private fun bump2(p: Float) = if (p <= 0f || p >= 1f) 0f else 1f

private val emma = Cast.emma.copy(hat = Hat.WOOLLY, top = 0xE5484D)
private fun Stage.meiRoom() { bedroom(wall = 0xE3F1E6); picture(270, 60, 26, 20) }
private fun Stage.meiAtDesk(face: Face, hx: Float, hy: Float) { person(Cast.meiLing, 92, 208, s = 1.55, turn = .4, face = face, far = reach(hx, hy), near = reach(84, 156), shadow = false); desk(110, 206, 190, 48) }

fun pk_seasons1() = listOf(
    scene("Mei Ling has a friend in England. Her name is Emma.", 6, { meiRoom() }) {
        val m = person(Cast.meiLing, 72, 196, s = 1.5, turn = .5, face = Face.HAPPY, far = arm(74, 20)); letter(m.far.x + 6, m.far.y - 6, 1.1, -8)
        val g = pop(1); at(212, 104, g) { box(-74, -72, 148, 144, 0xFFFFFF, 6); clip(-68, -66, 136, 132) { at(-160, -110) { snow() }; at(-38, 52, .8) { cottage(0, 0) }; person(emma, 22, 66, s = 1.35, turn = 0, face = Face.HAPPY, shadow = false, far = wave()) ; for (i in 0..14) { val f = (t * .2f + scatter(i)) % 1f; circ(-68 + scatter(i, 1) * 136, -66 + f * 132, 1.8, 0xFFFFFF) } } }
        if (t > 2) bubble(140, 32, 34, 14, spot(208, 74), pop(2)) { write("EMMA", 0, 5.500, 11, 0xE5484D) }
    },
    scene("\"It is winter here,\" writes Emma. \"It is cold and snowy.\"", 6, { room(0xE9C9A8, 0xA9744A); window(96, 16, 190, 104, 0xC5D9EE, 0xC23B4E); clip(96, 16, 190, 104) { at(20, -56, 1) { snow() }; cottage(200, 112, .8) } }) {
        clip(96, 16, 190, 104) { for (i in 0..36) { val f = (t * (.18f + scatter(i, 2) * .1f) + scatter(i)) % 1f; circ(96 + scatter(i, 1) * 190 + wob(.3, 5, scatter(i, 3)), 16 + f * 104, 1.4 + scatter(i, 4) * 1.6, 0xFFFFFF) } }
        line(191, 16, 191, 120, 3, 0xFFFFFF); line(96, 68, 286, 68, 3, 0xFFFFFF)
        val w = wob(1.4, 5)
        person(emma, 92, 208, s = 1.55, turn = .4, face = Face.SMILE, far = reach(126 + w, 150), near = reach(76, 154), shadow = false)
        desk(130, 206, 230, 48); at(136, 152, 1, 0, sy = .45) { box(-22, -16, 44, 32, 0xFFFDF4, 1); for (i in 0..3) { val g = go(i * 1.1, i * 1.1 + 1); if (g > 0) line(-17, -10 + i * 6, -17 + 34 * g, -10 + i * 6, 1.8, 0x7A86B0) } }; pencil(128 + w, 138, 1, 20); cup(206, 156, 1.1)
    },
    scene("\"In January I make a snowman with my dad.\"", 7, { snow(); cottage(252, 150, .8) }) {
        val a = pop(.4); val b = pop(1.6); val c = pop(2.8); val d = go(3.6, 4.2); val e = go(4.4, 5)
        circ(160, 164, 28 * a, 0xF6FAFF); arc(160, 164, 28 * a, 28 * a, 20, 120, 2, 0xC9DBEA)
        circ(160, 124, 21 * b, 0xF6FAFF); circ(160, 92, 15 * c, 0xF6FAFF)
        if (c > .9) { circ(154, 89, 2, 0x33222A); circ(166, 89, 2, 0x33222A); for (i in -2..2) circ(160 + i * 3.4f, 100 - i * i * .5f, .9, 0x33222A); for (i in 0..2) circ(160, 116 + i * 9, 1.8, 0x33222A); line(140, 122, 118, 108, 2.4, 0x7E5636); line(180, 122, 202, 108, 2.4, 0x7E5636) }
        poly(0xF58220, mix(100, 160, d), 91, mix(100, 160, d), 96, mix(100, 160, d) + 15, 95); if (e > 0) { at(160, 79 - 40 * (1 - e)) { box(-14, -3, 28, 4, 0x2B2A3A, 2); box(-9, -18, 18, 16, 0x2B2A3A, 1); box(-9, -6, 18, 3, 0xE5484D) }; box(146, 104, 28, 6, 0x57A868, 3); box(164, 106, 7, 16, 0x57A868, 2) }
        person(emma, 84, 194, s = 1.35, turn = .7, face = Face.HAPPY, far = if (t < 4.2) reach(106 + wob(1.4, 5), 140) else arm(130, 10), near = if (t > 5) arm(140 + wob(1.4, 10), 0) else null)
        person(Cast.emmaDad, 240, 194, dir = -1, s = 1.2, turn = .7, face = Face.HAPPY, far = if (t < 5) reach(200, mix(150, 82, e) + wob(1.3, 5)) else arm(130, 10)); snowfall(34)
    },
    scene("Mei Ling writes back. \"It is hot in Malaysia all year!\"", 6, { meiRoom() }) {
        val w = wob(1.4, 5); val h = person(Cast.meiLing, 92, 208, s = 1.55, turn = .4, face = Face.HAPPY, far = reach(126 + w, 152), near = reach(76, 156), shadow = false)
        desk(120, 206, 200, 48); at(136, 152, 1, 0, sy = .45) { box(-22, -16, 44, 32, 0xFFFDF4, 1); for (i in 0..3) { val g = go(i * 1.1, i * 1.1 + 1); if (g > 0) line(-17, -10 + i * 6, -17 + 34 * g, -10 + i * 6, 1.8, 0x7A86B0) } }; pencil(128 + w, 138, 1, 20)
        bubble(226, 70, 66, 52, spot(h.head.x + 14, h.head.y), pop(.8), think = true) { clip(-66, -52, 132, 104) { sun(0, -14, 15, true) }; box(-50, 26, 100, 8, 0xF6DDA0, 4); palm(-34, 30, .5); palm(38, 30, .45, -6); at(0, 24) { flagMalaysia(0, -2, .7) } }
    },
    scene("\"In December it is stormy, so I take my umbrella.\"", 6, { stormSky(); hills(110, 0x7DB07C); grass(140, 0x74AC62); svg("M0 160L320 156L320 200L0 200Z", 0xC5BBA8) }) {
        cloud(70, 26, 1.8, 0x5A6874); cloud(180, 18, 2, 0x64737F); cloud(280, 30, 1.8, 0x5A6874)
        if (t % 2.6f in 1.4f..1.65f) { box(0, 0, 320, 200, 0xFFFFFF, a = .35); svg("M246 46L232 80L244 78L234 112L262 72L249 74L258 46Z", 0xFFE36B) }
        palm(292, 170, 1.05, 14 + wob(1.2, 5)); val x = mix(30, 170, lin(0, 6)); rain(1, 60); 
        val h = person(Cast.meiLing, x, 190, s = 1.45, turn = .7, legs = if (t < 6) Legs.WALK else Legs.STAND, lean = 6, face = Face.SMILE, far = reach(x + 14, 122)); umbrella(h.far.x + 2, h.far.y + 2, 1.35, 10 + wob(1.2, 4)); leaves(7, 150)
    },
    scene("\"Come and visit me in summer!\" says Emma.", 6.5, { daySky(); hills(108, 0xA8DC92); grass(142); cottageSummer(66, 158, 1.05); tree(290, 156, .95) }) {
        sun(148, 34, 14); for (i in 0..7) flower(20 + i * 40, 196 - i % 2 * 8, 1, FUN[i % 6], wob(.4, 4, i * .2))
        val p = go(.4, 5); plane(mix(-60, 260, p), mix(70, 50, p) + wob(.4, 2), .8, -4)
        person(Cast.emma, 176, 192, s = 1.55, turn = .1, face = Face.TALK, near = arm(-60 + wob(1, 6), -20), far = arm(112 + wob(1.5, 12), 28)); if (t > 3) hearts(176, 86, 4, from = 3)
    },
)
private fun Stage.cottageSummer(x: N, y: N, s: N) = at(x, y, s) { box(-36, -44, 72, 44, 0xC97B5E); svg("M-36 -30L36 -30M-36 -16L36 -16", 0xB0654A, 1); poly(0x7A4438, -44, -42, 0, -78, 44, -42); box(18, -78, 10, 20, 0xB0654A); box(-8, -26, 16, 26, 0x4C7A5A, 1); for (wx in listOf(-24, 24)) { box(wx - 7, -30, 14, 13, 0xBFE8F7, 1); line(wx, -30, wx, -17, 1.4, 0xFFFFFF) } }
