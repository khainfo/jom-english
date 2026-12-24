package com.jomenglish.app.ui.story

private fun Stage.adamAndMum() {
    person(Cast.mum, 0, 52, turn = 0, s = .72, face = Face.HAPPY, shadow = false)
    person(Cast.adam, 26, 34, turn = 0, s = .78, face = Face.HAPPY, shadow = false, far = arm(118 + wob(1.5, 10), 26))
}
/** Buildings sliding past, for things that drive but stay in the middle. */
private fun Stage.passing(speed: N) {
    val cs = listOf(0xF4B183, 0x9CC6E8, 0xF7D77E, 0xB9A3DC, 0x9ED6B4, 0xF29C9C)
    val d = speed.toFloat() % 336
    for (i in 0..13) { val x = i * 48 - d; if (x > -50 && x < 330) { val h = 50 + scatter(i % 7, 31) * 40; box(x, 140 - h, 46, h, cs[i % 7 % 6]); for (r in 0..2) for (k in 0..2) box(x + 6 + k * 13, 148 - h + r * 16, 8, 9, 0xEAF7FD, 1) } }
    box(0, 136, 320, 12, 0xD9D3C6); box(0, 146, 320, 3, 0xB8B1A3); box(0, 149, 320, 51, 0x6B6F7C)
    for (i in 0..8) box(i * 44 - (speed.toFloat() * 1.6f) % 44, 184, 24, 3, 0xF4F1E4, 1)
}

fun town1() = listOf(
    scene("Adam and Mum go to town on the bus.", 6, { daySky(); cloud(60, 22); cloud(230, 30) }) {
        passing(t * 46)
        at(0, hop(3, 1)) { at(160, 178, 1.55, 0) { val sp = t * 60; at(0, 0) { bus(0, 0, 1) { adamAndMum() } }; for (wx in listOf(-44, 38)) at(wx, -9, 1, sp * 5) { for (i in 0..2) at(0, 0, 1, i * 60) { line(-4, 0, 4, 0, 1, 0x7A8594) } } } }
        speed(44, 110, 50)
    },
    scene("There are many cars.", 5.5, { street() }) {
        for (i in 0..4) { val x = ((t * (34 + i % 2 * 6) + i * 84) % 440) - 60; car(x, 168, .95, 1, FUN[i % 6]) }
        for (i in 0..3) { val x = 380 - ((t * 42 + i * 112) % 450); car(x, 196, 1.15, -1, FUN[(i + 3) % 6]) }
        for (i in 0..2) { val x = ((t * 34 + i * 170) % 440) - 60; if (t % 2 < .6) noise(x + 40, 150, 0, 0xFFFFFF, .8) }
    },
    scene("The light is red. The bus stops.", 6, { street() }) {
        val p = 1 - (1 - lin(0, 2.6)).let { it * it }
        trafficLight(270, 158, 1.45, 0)
        val x = mix(-150, 128, p); val stopped = t > 2.6
        bus(x, 186, 1.25, 1, brake = t > 1) { adamAndMum() }
        if (t in 1.4f..3f) for (i in 0..2) smoke(x - 60 + i * 50, 186, .7, 0xE6E6EC, .7)
        if (stopped) { glow(270, 38, 70 + wob(.8, 6), 0xFF3A3A, .5); at(200, 60, pop(2.8)) { svg("M-8 -19L8 -19L19 -8L19 8L8 19L-8 19L-19 8L-19 -8Z", 0xE5383B); svg("M-7.500 -16.500L7.500 -16.500L16.500 -7.500L16.500 7.500L7.500 16.500L-7.500 16.500L-16.500 7.500L-16.500 -7.500Z", 0xFFFFFF, 1.6); write("STOP", 0, 5, 9, 0xFFFFFF, 2) } }
    },
    scene("Now it is green. Go, bus, go!", 5.5, { street() }) {
        val on = if (t < 1) 0 else 2
        trafficLight(270, 158, 1.45, on)
        val u = (t - 1.5f).coerceAtLeast(0f); val x = 120 + minOf(u * u * 26, 400f)
        val back = if (x > 440) ((t * 90) % 620) - 150 else x
        if (u > 0) { speed(back - 92, 120, 50); smoke(back - 92, 180, 1, 0xE6E6EC) }
        bus(back, 186, 1.25) { adamAndMum() }
        if (t >= 1) glow(270, 82, 60, 0x3BD16F, .5)
    },
)

private fun Stage.shopShelves() { shop(); for (i in 0..5) { football(40 + i * 48, 28, 7); if (i % 2 == 0) box(30 + i * 48, 48, 18, 20, FUN[i], 2) else gift(40 + i * 48, 68, .8, FUN[i]) } }

fun town2() = listOf(
    scene("Ravi has some money. He goes to the shop.", 6, { street(); box(176, 40, 150, 106, 0xFFF1CF, 2); box(176, 40, 150, 20, 0x3F87D9, 2); write("SHOP", 250, 56, 12, 0xFFFFFF); for (i in 0..7) { box(176 + i * 19, 60, 19, 12, if (i % 2 == 0) 0xE5484D else 0xFFFFFF) }; box(262, 78, 52, 44, 0xBFE8F7, 2); teddy(278, 120, .6); football(300, 114, 6); box(196, 78, 44, 68, 0x7E5636, 2); box(200, 82, 36, 64, 0xFFE9B0) }) {
        val go = lin(2.4, 4.8)
        if (t < 2.4) { val j = person(Cast.ravi, 90, 190, s = 1.6, turn = .15, face = Face.HAPPY, far = arm(112, 30), near = arm(-20, 0)); money(j.far.x + 4, j.far.y - 10, 1.3, -14); money(j.far.x + 10, j.far.y - 14, 1.3, 10, 0x6FA8E8); sparkles(j.far.x + 6, j.far.y - 12, 30, 22, 5) }
        else { val x = mix(90, 212, go); val s = mix(1.6, .95, go); val j = person(Cast.ravi, x, mix(190, 152, go), s = s, legs = if (go < 1) Legs.WALK else Legs.STAND, turn = if (go < 1) .7 else 0, face = Face.HAPPY, far = arm(70, 30)); money(j.far.x + 3, j.far.y - 5, .8 * s, -14) }
    },
    scene("He sees a toy bear. It is big.", 5.5, { shopShelves() }) {
        val g = go(1, 2.4)
        at(0, 0) { teddy(216, 190, 1.3 + 1.5 * g, .3f + wob(.8, .3)) }
        comes(Cast.ravi, -20, 92, 192, 0, 1.4, 1.3) { person(Cast.ravi, 92, 192, s = 1.3, turn = .7, face = Face.WOW, tilt = -10 * g, look = 1, near = arm(-60 * g, 0), far = arm(100 * g + wob(1, 5), 0)) }
        if (g >= 1) sparkles(216, 110, 60, 60, 6)
    },
    scene("He sees ice cream. It is cold.", 5.5, { shop(); box(150, 92, 150, 90, 0x6FC4E8, 6); box(158, 100, 134, 42, 0xE9F8FF, 4) }) {
        for (i in 0..3) iceCream(178 + i * 32, 124, 1.15)
        box(158, 100, 134, 42, 0xFFFFFF, 4, .18); box(150, 144, 150, 6, 0x4CA6CC)
        for (i in 0..4) at(168 + i * 28, 164 , 1, t * 14 + i * 30) { for (k in 0..2) at(0, 0, 1, k * 60) { line(-6, 0, 6, 0, 1.8, 0xFFFFFF) } }
        for (i in 0..6) { val f = (t * .35f + i / 7f) % 1f; circ(160 + i * 20 + wob(.4, 5, i * .2), 146 + f * 40, 5 + f * 6, 0xFFFFFF, .35 * (1 - f)) }
        val cold = t > 2.6
        comes(Cast.ravi, -20, 108, 192, 0, 1.4, 1.4) { person(Cast.ravi, 108, 192, s = 1.4, turn = .7, face = if (cold) Face.HAPPY else Face.WOW, look = 1, far = if (cold) reach(120, 142) else reach(134, 132), near = if (cold) reach(118, 146) else null, lean = if (cold) wob(7, 1.5) else 8) }
    },
    scene("Ravi buys an ice cream. Yum!", 6, { shop(); box(210, 116, 110, 74, 0xB07E4C, 3); box(204, 110, 116, 8, 0xD9A66E, 2) }) {
        val pay = go(.5, 1.3); val got = go(1.8, 2.8); val b = if (t > 3.2) bite(.6) else 0f
        person(Cast.meiMum.copy(apron = 0xFFFFFF), 262, 190, dir = -1, s = 1.15, face = Face.HAPPY, shadow = false, far = if (t in 1.4f..2.4f) reach(222, 106) else arm(30, 30))
        box(210, 116, 110, 74, 0xB07E4C, 3); box(204, 110, 116, 8, 0xD9A66E, 2)
        val hand = if (t < 1.6) spot(mix(150, 184, pay), 132) else between(spot(182, 130), between(spot(158, 144), spot(148, 128), b), got)
        person(Cast.ravi, 130, 194, s = 1.6, turn = if (t < 2.8) .7 else .2, face = if (t < 2.8) Face.SMILE else if (b > .6) Face.OPEN else Face.HAPPY, far = reach(hand))
        if (t < 1.6) money(hand.x + 8, hand.y - 4, 1, -10) else iceCream(hand.x + 2, hand.y - 8, 1.35, if (t < 3.2) 1f else 1 - .45 * lin(3.2, 6))
        if (t > 3.4) hearts(130, 74, 4, from = 3.4)
    },
)

private fun Stage.gym() { sportsField() }
fun sport1() = listOf(
    scene("Nina claps her hands. Clap, clap!", 4.5, { park() }) {
        val c = kotlin.math.abs(wob(1, 1)); val gap = 26 * c
        person(Cast.nina, 160, 194, s = 1.8, turn = 0, face = Face.HAPPY, near = reach(159 - gap, 142 - gap * .15), far = reach(161 + gap, 142 - gap * .15))
        burst(160, 140, 34, ((t * 2) % 1f) * 1.4, 0xFFC22E, 10)
        if (c < .35f) write("CLAP!", 160, 34, 17, 0xFFFFFF, 4)
    },
    scene("Adam stamps his feet. Stamp, stamp!", 4.5, { park() }) {
        val f = (t * 1.1f) % 1f; val left = f < .5f; val u = (f * 2) % 1f; val lift = kotlin.math.sin((u * 1.5f).coerceAtMost(1f) * 3.14f) * 17
        person(Cast.adam, 160, 188, s = 1.8, turn = 0, face = Face.HAPPY, nearFoot = reach(149, 186 - if (left) lift else 0f), farFoot = reach(171, 186 - if (left) 0f else lift), near = arm(-50, 90), far = arm(50, -90), tilt = if (left) 4 else -4)
        if (u > .62f) { burst(if (left) 146 else 174, 190, 32, (u - .62f) / .38f, 0xFFFFFF, 8, 3); for (k in listOf(-1, 1)) circ((if (left) 146 else 174) + k * 26 * (u - .5f) * 2, 190, 5 * (1 - u) + 1, 0xD9C39A, .8) }
        if (u > .6f) write("STAMP!", 160, 34, 17, 0xFFFFFF, 4)
    },
    scene("Nina touches her nose.", 5, { park(); fade(0, 0, 320, 200, 0xFFFFFF, 0xFFFFFF, .2, .2) }) {
        val g = go(.6, 1.6); val s = 2.5
        val nose = spot(163, 210 - s * 52 + 9)
        val j = person(Cast.nina, 160, 212, s = s, turn = 0, face = if (g < 1) Face.SMILE else Face.HAPPY, far = reach(between(spot(200, 160), spot(nose.x + 13, nose.y + 15), g)), near = arm(-14, -6), shadow = false)
        line(j.far.x, j.far.y, j.far.x - 11 * g, j.far.y - 12 * g, 6, dark(Cast.nina.skin, .1))
        if (t in 1.6f..2.4f) burst(nose.x, nose.y, 22, lin(1.6, 2.4), 0xFFC22E)
        if (t > 2.4) burst(nose.x, nose.y, 20, (t * .8f) % 1f, 0xFFFFFF)
    },
    scene("They laugh and laugh!", 5, { park() }) {
        val b = kotlin.math.abs(wob(2.4, 5))
        person(Cast.nina, 116, 192 - b, s = 1.5, turn = .3, face = Face.LAUGH, near = reach(112, 148), far = reach(126, 148), lean = wob(.7, 8), tilt = wob(.7, 6))
        person(Cast.adam, 206, 192 - kotlin.math.abs(wob(2.4, 5, .25)), dir = -1, s = 1.5, turn = .3, face = Face.LAUGH, near = reach(212, 148), far = reach(198, 148), lean = wob(.7, 8, .4), tilt = wob(.7, 6, .4))
        for (i in 0..4) { val f = (t * .6f + i / 5f) % 1f; at(110 + i * 25 + wob(.6, 3, i * .2), 96 - f * 50, 1, wob(1, 10, i * .3)) { ghost(1 - f) { write("HA", 0, 0, 11, FUN[i], 3) } } }
    },
)

fun sport2() = listOf(
    scene("It is sports day at school!", 5.5, { sportsField(); at(230, 134, .5) { box(-90, -76, 180, 76, 0xFFF1CF); svg("M-100 -74L-80 -98L80 -98L100 -74Z", 0xD8604B); for (i in 0..4) box(-78 + i * 34, -60, 20, 20, 0x8FD3F5); box(-14, -34, 28, 34, 0x7E5636); box(-34, -76, 68, 13, 0x3F6FB5); write("SCHOOL", 0, -65, 9, 0xFFFFFF) } }) {
        val cs = listOf(Cast.ravi, Cast.nina, Cast.meiLing, Cast.adam)
        for ((i, c) in cs.withIndex()) { val p = lin(i * .3, 2 + i * .3); val x = mix(-30, 220 - i * 54, p); person(c, x, 190 - (if (p >= 1 && t > 3) hop(1.4, 8, i * .25) else 0f), s = 1.2, turn = if (p < 1) .7 else 0, legs = if (p < 1) Legs.WALK else Legs.STAND, face = Face.HAPPY, near = if (p >= 1 && i % 2 == 0) arm(-150 + wob(1.4, 12), 0) else null, far = if (p >= 1) arm(150 - wob(1.4, 12), 0) else null) }
        val f = pop(2.4); at(284, 188, f.coerceAtLeast(.01f)) { line(0, 0, 0, -84, 3, 0x9A6A42); for (i in 0..4) for (k in 0..3) box(1 + i * 6, -83 + k * 6 + wob(1, 1.4, i * .15), 6, 6, if ((i + k) % 2 == 0) 0x2B2A3A else 0xFFFFFF) }
    },
    scene("Mei Ling runs fast.", 5, { daySky(); cloud(250, 30, .9) }) {
        val d = t * 210
        for (i in 0..5) { val x = i * 80 - (d * .3f) % 80; tree(x, 140, .8) }
        box(0, 136, 320, 14, 0x7CC768); box(0, 148, 320, 52, 0xD9714E); for (k in 0..2) box(0, 150 + k * 22, 320, 2, 0xFFFFFF, a = .85); for (i in 0..4) { val x = i * 90 - (d % 90); box(x, 194, 40, 3, 0xFFFFFF, a = .6) }
        for (i in 0..11) { val x = i * 32 - (d * .8f) % 32; at(x, 141, .42) { person(listOf(Cast.adam, Cast.nina, Cast.ravi, Cast.sara)[((i + (d * .8f / 32).toInt()) % 4)], 0, 0, turn = 0, face = Face.HAPPY, near = arm(-150), far = arm(150), shadow = false) } }
        speed(108, 112, 66, 50); dust(130, 188, 0xF0C0A8)
        person(Cast.meiLing, 170, 188, s = 1.5, legs = Legs.RUN, step = t * 2.6f, turn = .85, face = Face.HAPPY)
    },
    scene("Adam jumps high, like a kangaroo.", 6, { sportsField() }) {
        val f = (t * .62f) % 1f; val q = ((f - .25f) / .6f).coerceIn(0f, 1f); val up = 4 * q * (1 - q)
        bubble(238, 66, 46, 34, null, pop(.8)) { at(-2, 28 - up * 14, .62) { kangaroo(up) } }
        for (i in 0..2) circ(196 - i * 12, 98 + i * 8, 5 - i * 1.3f, 0xFFFFFF)
        val sq = if (f < .25f) f / .25f else 0f
        oval(120, 190, 26 - up * 10, 4, 0x1B1440, .22)
        person(Cast.adam, 120, 190 - up * 74, s = 1.5, turn = .4, face = if (up > .3) Face.LAUGH else Face.SMILE, seat = if (up > .05) null else 18 - 7 * kotlin.math.sin(sq * 3.14f), nearFoot = if (up > .05) arm(30, -80 * up) else reach(113, 189), farFoot = if (up > .05) arm(44, -90 * up) else reach(128, 189), near = arm(if (up > .1) 150 else 30, 20), far = arm(if (up > .1) 150 else 40, 20), shadow = false)
        if (up > .1) for (i in -1..1) line(120 + i * 16, 186, 120 + i * 16, 186 - 24 * up, 2.4, 0xFFFFFF, .7)
    },
    scene("They get medals. Hooray!", 6, { sportsField(); box(76, 150, 60, 40, 0xF4F1E4, 2); box(184, 150, 60, 40, 0xE6E0CE, 2); box(130, 134, 60, 56, 0xFFFFFF, 2); write("1", 160, 172, 18, 0xE5A81E, 4); write("2", 106, 180, 14, 0x8A93A0, 3); write("3", 214, 180, 14, 0xB5793A, 3) }) {
        val on = t > 2
        val hold = if (on) hop(1.5, 9) else 0f
        for ((c, x, y) in listOf(Triple(Cast.adam, 106, 150), Triple(Cast.meiLing, 160, 134), Triple(Cast.ravi, 214, 150))) {
            val yy = y - hold; person(c, x, yy, s = 1.15, turn = 0, face = if (on) Face.LAUGH else Face.SMILE, near = if (on) arm(-150 + wob(1.5, 10), 0) else null, far = if (on) arm(150 - wob(1.5, 10), 0) else null, shadow = false)
            val m = go(.6, 1.8); if (m > 0) { val my = mix(-20, yy - 30, m); line(x - 7, my - 14, x, my - 4, 3, 0x3F87D9); line(x + 7, my - 14, x, my - 4, 3, 0x3F87D9); medal(x, my, .95, listOf(0xC5CBD6, 0xFFC83D, 0xD9934E)[(x - 106) / 54], "${listOf(2, 1, 3)[(x - 106) / 54]}") }
        }
        confetti(2)
    },
)

private fun Stage.kangaroo(up: Float) {
    val c = 0xC98A4E; val d = dark(c, .15f)
    svg("M-14 -8C-30 -4 -38 2 -46 2", c, 7)
    if (up > .1f) { svg("M-6 -12C-16 -8 -12 2 -20 8L-26 12", c, 8) } else { oval(-6, -11, 12, 12, d); box(-10, -4, 26, 5, d, 2.5) }
    svg("M-18 -12C-16 -30 0 -40 8 -46L16 -40C16 -24 10 -8 0 -4C-10 -2 -18 -4 -18 -12Z", c); svg("M2 -14C6 -20 10 -28 12 -34C16 -24 10 -8 2 -6Z", 0xF0D2A8)
    svg("M10 -32L22 -26L20 -20", c, 4); svg("M8 -52L4 -70L12 -58ZM14 -54L16 -72L20 -56Z", c); oval(15, -50, 10, 8, c); oval(24, -47, 6, 4.500f, c); circ(28, -48, 1.8, 0x33222A); circ(17, -52, 1.8, 0x33222A)
}
