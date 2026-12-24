package com.jomenglish.app.ui.story

private fun Stage.ninaSeeks(x: N, y: N = 192, found: Boolean = false, s: N = 1.4, no: Boolean = false, dir: Int = 1) =
    person(Cast.nina, x, y, dir = dir, s = s, turn = .7, face = if (no) Face.SAD else if (found) Face.HAPPY else Face.THINK, far = reach(x.toFloat() + dir * 20, y.toFloat() - 72), look = wob(.8, 2), tilt = if (no) wob(1.3, 8) else 0)

fun rooms1() = listOf(
    scene("Nina looks for Tok Wan's cat. Where is it?", 5.5, { living(0xF3E3C8); sofa(246, 166, 0x7FA86B, 1.3) }) {
        val p = lin(0, 4); val x = if (p < .5f) mix(40, 170, p * 2) else mix(170, 120, p * 2 - 1); val d = if (p < .5f || p >= 1f) 1 else -1
        person(Cast.tokWan, 292, 192, dir = -1, s = 1.1, turn = .4, face = Face.THINK, near = arm(-60, -60), far = arm(60, 60))
        person(Cast.nina, x, 192, dir = d, s = 1.4, turn = .7, legs = if (p < 1) Legs.WALK else Legs.STAND, face = Face.THINK, look = wob(.8, 2), far = reach(x + d * 20, 122))
        bubble(x.coerceAtMost(150f) + 40, 58, 32, 25, spot(x + 8, 106), pop(.4), think = true) { cat(-6, 17, .85); write("?", 20, 6, 15, 0xE5484D, 3) }
    },
    scene("Is it in the kitchen? No!", 5.5, { kitchen() }) {
        val open = if (t > 1.6) go(1.6, 2.2) else 0f
        if (open > 0) { box(268, 40, 46, 108, 0xCFE6F2, 5); for (i in 0..2) line(272, 66 + i * 26, 310, 66 + i * 26, 2, 0x9FC0D2); apple(282, 58, .7); glass(300, 64, .8, c = 0xFFFFFF); carrot(284, 82, .7); fish(296, 110, .6); box(268, 40, 46 * (1 - open) + 4, 108, 0xDDE6EE, 3) }
        comes(Cast.nina, -20, 222, 192, 0, 1.6, 1.4, face = Face.THINK) { ninaSeeks(222, no = t > 3) }
        if (t > 3) { no(120, 70, 26, pop(3)) }
    },
    scene("Is it in the bathroom? No!", 5.5, { bathroom(); bathtub(230, 172, 1.2) }) {
        for (i in 0..5) circ(186 + i * 17, 124 - (i % 2) * 4, 8, 0xFFFFFF, .95); bubbles(230, 116, 34, 8)
        val h = hop(.6, 3); duck(248, 118 - h, .75, 1, quack = if (t % 2 < .4) 1f else 0f, swim = false); at(230, 172, 1.2) { box(-54, -40, 108, 8, 0xFFFFFF, 4); svg("M-48 -33L48 -33C46 -8 38 -4 28 -4L-28 -4C-38 -4 -46 -8 -48 -33Z", 0xF3F8FB) }
        comes(Cast.nina, -20, 128, 192, 0, 1.6, 1.4, face = Face.THINK) { ninaSeeks(128, no = t > 3) }
        if (t > 3) no(170, 54, 24, pop(3))
    },
    scene("It is in the bedroom. The cat is on the bed!", 6, { bedroom(); bed(214, 192, 1.6); quilt(214, 192, 1.6, 0xFFC95E) }) {
        val f = t > 1.8f
        cat(236, 140, 1.55, -1, 0x35323F, if (t < 2.2) Cat.SLEEP else Cat.SIT, happy = t > 3.2)
        if (t < 2) zzz(212, 108)
        comes(Cast.nina, -20, 94, 194, 0, 1.8, 1.45, face = Face.THINK) { person(Cast.nina, 94, 194 - hop(1.5, 8) * (if (t > 2.4) 1 else 0), s = 1.45, turn = .7, face = if (t < 2.4) Face.WOW else Face.LAUGH, far = arm(90, 0), near = if (t > 2.4) arm(140, 0) else null) }
        if (f) { sparkles(234, 116, 46, 34, 6); if (t > 3) hearts(234, 84, 4, from = 3) }
    },
)

private fun Stage.newHouse() {
    daySky(); cloud(40, 24); cloud(286, 20, .8f); hills(112, 0xA8DC92); grass(146)
    box(130, 58, 180, 96, 0xFFE3A8, 2); svg("M112 64L144 18L296 18L328 64Z", 0x3F87D9); svg("M122 50L318 50M132 36L308 36", 0x2F6FC2, 1.6)
    for (x in listOf(146, 262)) { box(x, 84, 34, 32, 0xFFFFFF, 2); box(x + 3, 87, 28, 26, 0x8FD3F5); line(x + 17, 87, x + 17, 113, 2, 0xFFFFFF) }
    box(198, 78, 44, 76, 0xFFFFFF, 2); box(202, 82, 36, 72, 0xFFEFC2); svg("M196 200L206 154L236 154L250 200Z", 0xEBD9A8)
}
fun rooms2() = listOf(
    scene("Ravi has a new house. Ayah has the key.", 6, { newHouse() }) {
        val show = t < 2.8; val op = go(3.6, 4.6)
        box(202, 82, 36 * (1 - op) + 4, 72, blend(0xE5484D, 0xA5303A, op), 1); circ(202 + 31 * (1 - op) + 2, 122, 2, 0xFFD23F)
        val hand = if (show) spot(166, 78 + wob(1, 3)) else between(spot(166, 78), spot(192, 124), go(2.8, 3.4))
        val a = person(Cast.raviAyah, 150, 190, s = 1.2, turn = .5, face = Face.HAPPY, far = reach(hand))
        if (op < .6) key(a.far.x + 2, a.far.y - 8, if (show) 1.5 + .2 * wob(1, 1) else .9, if (show) 0 else 90); if (show) sparkles(a.far.x + 2, a.far.y - 8, 22, 22, 5)
        person(Cast.ravi, 90, 192 - hop(1.6, 9), s = 1.35, turn = .5, face = Face.LAUGH, near = arm(-140, 0), far = arm(140, 0))
    },
    scene("The living room has a big window.", 5.5, { room(0xF7DDB8, 0xC98F5E); window(84, 16, 176, 108, curtain = 0xE98A6B); sofa(50, 172, 0x4FA3A5, .9); oval(190, 178, 90, 13, 0xE8785A, .5) }) {
        clip(84, 16, 176, 108) { bird(((t * 30) % 240) + 50, 40 + wob(.7, 5), .8) }
        line(172, 16, 172, 124, 2, 0xFFFFFF)
        svg("M100 128L250 128L290 190L70 190Z", 0xFFF3B8, a = .28)
        val p = go(1.6, 3); arc(172, 70, 102, 66, 180, 360 * p, 3, 0xFFC22E, if (p < 1) 1 else .5 + wob(1, .4))
        comes(Cast.ravi, 300, 236, 192, 0, 1.4, 1.35) { person(Cast.ravi, 236, 192, dir = -1, s = 1.35, turn = .6, face = Face.WOW, near = arm(-100, 0), far = arm(130 + wob(.8, 5), 0), tilt = -8) }
    },
    scene("Ravi looks in the mirror. Hello, Ravi!", 5.5, { living(0xDDEBF7); box(178, 26, 104, 164, 0xB07E4C, 8); box(186, 34, 88, 148, 0xD6EFF7, 4) }) {
        val w = t > 2.2
        clip(186, 34, 88, 148) { box(186, 160, 88, 30, 0xB98A62); person(Cast.ravi, 230, 186, dir = -1, s = 1.4, turn = .25, face = if (w) Face.LAUGH else Face.SMILE, near = null, far = if (w) arm(118 + wob(1.5, 10), 26 + wob(1.5, 16)) else null, shadow = false) }
        svg("M196 60L222 36M196 82L240 40", 0xFFFFFF, 4, .55)
        comes(Cast.ravi, -20, 116, 196, 0, 1.6, 1.55) { person(Cast.ravi, 116, 196, s = 1.55, turn = .75, face = if (w) Face.LAUGH else Face.SMILE, far = if (w) wave() else null) }
        if (w) bubble(130, 42, 38, 16, spot(126, 92), pop(2.4)) { write("HELLO!", 0, 6, 12, 0x4C9A52) }
    },
    scene("There are flowers in the garden. Ravi is happy!", 6, { garden(); }) {
        for (i in 0..12) { val g = pop(.3 + i * .16, .7); at(14 + i * 24.5f, 190 - (i % 3) * 13, g.coerceAtLeast(.01f)) { flower(0, 0, 1.7, FUN[i % 6], wob(.4, 5, i * .15)) } }
        for (i in 0..2) { val bx = 60 + i * 90 + wob(.2, 30, i * .3); at(bx, 84 + i * 14 + wob(.7, 9, i * .3), 1.2, 0, sx = .3f + kotlin.math.abs(wob(3, .7))) { svg("M0 0C-10 -12 -14 -2 0 2C14 -2 10 -12 0 0Z", FUN[(i + 4) % 6]) } }
        person(Cast.ravi, 160, 186 - hop(1.4, 12), s = 1.45, turn = 0, face = Face.LAUGH, near = arm(-130, -10), far = arm(130, 10)); for (i in 0..5) flower(90 + i * 28, 202, 1.5, FUN[(i * 2 + 1) % 6], wob(.4, 5, i * .2))
        if (t > 3) hearts(160, 70, 4, from = 3)
    },
)

private val vest = Cast.adam.copy(top = 0xFFFFFF, stripes = -1, bottom = 0xBFD8F2, shoes = 0xF2BE94)
private val dressedTop = Cast.adam.copy(top = 0x2F7DE0, stripes = -1)
private fun Stage.dressRoom() { bedroom(); box(250, 52, 64, 98, 0xC98F5E, 3); box(254, 57, 27, 88, 0xD9A66E, 2); box(283, 57, 27, 88, 0xD9A66E, 2); circ(278, 102, 2, 0x7E5636); circ(286, 102, 2, 0x7E5636) }
fun clothes1() = listOf(
    scene("Adam puts on a blue T-shirt.", 5.5, { dressRoom() }) {
        val d = go(1, 2.6); val on = t > 2.7f
        val sy = 196 - 1.65f * 28
        person(if (on) dressedTop.copy(bottom = 0xBFD8F2, shoes = 0xF2BE94) else vest, 150, 196, s = 1.65, turn = 0, face = if (on) Face.HAPPY else Face.SMILE, near = if (on) arm(-60, 100) else reach(134, mix(78, 128, d)), far = if (on) arm(60, -100) else reach(166, mix(78, 128, d)))
        if (!on) shirt(150, mix(54, sy, d), 1.55) else { star(150, sy, 7, 0xFFFFFF); sparkles(150, sy, 50, 40, 7, 0x9CC6FF) }
    },
    scene("Now he puts on his trousers.", 5.5, { dressRoom() }) {
        val a = go(.6, 1.6); val up = go(1.8, 2.8); val on = up >= 1; val trousers = 0x7A5136
        val who = dressedTop.copy(bottom = if (on) trousers else 0xBFD8F2, wear = if (on) Wear.TROUSERS else Wear.SHORTS, shoes = 0xF2BE94)
        val y = mix(190, 176, up)
        person(who, 150, 194 - (if (!on) hop(2, 5) else 0f), s = 1.65, turn = 0, face = if (on) Face.HAPPY else Face.CALM, near = if (on) arm(-60, 100) else reach(134, mix(168, 154, up)), far = if (on) arm(60, -100) else reach(166, mix(168, 154, up)), lean = if (on) 0 else wob(1, 5) * (1 - up))
        star(150, 148, 7, 0xFFFFFF)
        if (!on) { val leg = mix(24, 34, up); for (k in listOf(-1, 1)) box(150 + k * 9 - 8, y - leg * .5f, 16, leg * .55f, trousers, 3); box(133, y - leg * .62f, 34, 9, dark(trousers, .15), 3) } else sparkles(150, 176, 44, 24, 6)
        ghost(1 - a) { trousers(80, 130, 1.5) }
    },
    scene("Where are his socks? They are under the bed!", 6.5, { bedroom(); bed(214, 176, 1.75) ; quilt(214, 176, 1.75) }) {
        val f = t > 2.8
        box(118, 158, 190, 16, 0x8A6A52, 0, .35)
        val w = if (f) 1 + .25 * bump(2.8, 3.6) else 1.0
        sock(194, 166, .95 * w, -10); sock(222, 167, .95 * w, 14)
        if (f) { sparkles(208, 162, 36, 14, 6); burst(208, 166, 36, (t * .8f) % 1f, 0xFFC22E, 10) }
        val who = dressedTop.copy(bottom = 0x7A5136, wear = Wear.TROUSERS, shoes = 0xF2BE94)
        if (t < 2.4) { person(who, 80, 194, s = 1.45, turn = .3, face = Face.THINK, near = arm(-60, -60), far = arm(60 + wob(1, 10), 60), look = wob(.8, 2)); bubble(130, 48, 30, 22, spot(94, 100), pop(.4), think = true) { sock(-8, 0, .9); write("?", 14, 7, 14, 0xE5484D, 3) } }
        else person(who, 96, 196, s = 1.45, turn = .85, legs = Legs.KNEEL, lean = mix(0, 44, go(2.4, 3)), tilt = -20, face = if (f) Face.HAPPY else Face.WOW, far = reach(140, 172), near = reach(112, 188), look = 1)
    },
    scene("It is cold on the bus. Adam takes his jacket.", 6.5, { fade(0, 0, 320, 200, 0xF2C95A, 0xE0AC34); box(0, 0, 320, 18, 0xF9E3A0); for (i in 0..2) { box(16 + i * 104, 32, 92, 62, 0x5A4A3E, 6) }; box(0, 172, 320, 28, 0x6E6A78); box(94, 108, 20, 66, 0x3F6FB5, 5); box(98, 142, 62, 14, 0x4F83CC, 5); box(104, 156, 48, 18, 0x33507F) }) {
        for (i in 0..2) { clip(20 + i * 104, 36, 84, 54) { box(0, 30, 320, 70, 0xA9BFD0); for (k in 0..6) { val x = ((k * 60 - t * 60) % 420 + 420) % 420 - 50; box(x, 60 - k % 3 * 9, 40, 60, listOf(0x8FA3B8, 0xA3B4C6, 0x7E93AA)[k % 3]) } } }
        box(120, 20, 80, 7, 0xBFD8E2, 3); val on = go(2.6, 3.8)
        if (t < 3.6) for (i in 0..5) { val f = (t * .8f + i / 6f) % 1f; at(126 + i * 13 + wob(.6, 4, i * .2), 28 + f * 60) { svg("M0 0C-5 5 5 9 0 15", 0xFFFFFF, 2.2, 1 - f) } }
        val y = 176 + hop(2.4, 1); val who = if (on >= 1) dressedTop.copy(top = 0xE5A81E, longSleeve = true, bottom = 0x7A5136, wear = Wear.TROUSERS) else dressedTop.copy(bottom = 0x7A5136, wear = Wear.TROUSERS)
        val shiver = if (t < 2.4) wob(8, 1.4) else 0f
        person(who, 132 + shiver, y, s = 1.5, turn = .35, seat = 24, legs = Legs.SIT, face = if (on >= 1) Face.HAPPY else if (t < 2.4) Face.SCARED else Face.SMILE, near = if (t < 2.4) reach(140, 128) else if (on < 1) reach(mix(150, 116, on), 118) else arm(30, 60), far = if (t < 2.4) reach(126, 130) else if (on < 1) reach(mix(196, 152, on), 122) else arm(40, 60), shadow = false)
        if (on < 1) jacket(mix(222, 134, on), mix(136, 128, on), 1.4, wob(.5, 3)); else { line(134, 108, 134, 142, 1.8, 0xFFFFFF); sparkles(134, 120, 40, 34, 5) }
        if (on < .05) { line(222, 100, 222, 112, 2, 0x5A4A3E) }
    },
)

private fun Stage.puddleStreet() { stormSky(); cloud(60, 24, 1.3f, 0x93A3B0); cloud(240, 20, 1.5f, 0x8796A3); hills(110, 0x86B386); grass(140, 0x7FB56C); svg("M0 156L320 152L320 200L0 200Z", 0xC5BBA8) }
fun clothes2() = listOf(
    scene("Mum wears a new headscarf.", 5.5, { living(0xF3E3EE); box(28, 40, 74, 110, 0xB07E4C, 6); box(34, 46, 62, 98, 0xD6EFF7, 4); svg("M42 70L62 50", 0xFFFFFF, 3) }) {
        val p = go(.8, 2.2); val c = 0xF7A23C
        val on = p >= 1
        person(if (on) Cast.mum.copy(scarf = c) else Cast.mum.copy(scarf = blend(0x9B62C4, c, 0)), 190, 212, s = 1.6, turn = .05, face = if (on) Face.HAPPY else Face.SMILE, near = if (!on) reach(166, 88) else reach(168, 112), far = if (!on) reach(214, 88) else arm(40, -80), tilt = if (on) wob(.5, 5) else 0, shadow = false)
        if (!on) at(190, mix(-34, 74, p), 1, 0, sx = 1 + wob(1, .05)) { svg("M-30 -16C-10 -24 14 -24 32 -14C40 6 44 26 36 34C10 24 -14 26 -38 36C-42 16 -38 -2 -30 -16Z", c); svg("M-24 -8C-6 -14 12 -14 26 -6M-28 12C-8 4 14 6 32 14", light(c, .35), 2) }
        else { for (i in 0..5) circ(160 + i * 12, 124 + kotlin.math.abs(i - 2.5f) * -3 + 6, 1.8, 0xFFF3C4); sparkles(190, 80, 60, 50, 9) }
    },
    scene("Ayah wears his glasses.", 5.5, { living() }) {
        val p = go(.8, 2); val on = p >= 1
        val s = 1.9f; val y = 232f
        val a = person(if (on) Cast.ayah.copy(glasses = true) else Cast.ayah, 160, y, s = s, turn = 0, face = if (on) Face.HAPPY else Face.SMILE, near = arm(-20, 10), far = if (p < 1) reach(mix(204, 186, p), mix(150, 78, p)) else if (t < 3) reach(186, 78) else arm(30, -10), shadow = false)
        if (!on) at(mix(196, 160, p), mix(140, 73, p), s * .31f) { for (k in listOf(-18.5f, 18.5f)) { circ(k, 0, 13.5, 0xDDF2FF, .4); arc(k, 0, 13.5, 13.5, 0, 360, 3.4, 0x55405E) }; line(-5, 0, 5, 0, 3, 0x55405E) }
        else { sparkles(160, 72, 46, 16, 5, 0xFFFFFF); at(150, 68, .8 * bump(2.1, 2.8) + .01) { svg("M0 -10Q0 0 10 0Q0 0 0 10Q0 0 -10 0Q0 0 0 -10Z", 0xFFFFFF) } }
    },
    scene("It is wet! Nina wears her boots.", 5.5, { puddleStreet(); oval(250, 186, 46, 7, 0x8FB8CC); oval(60, 192, 34, 5, 0x8FB8CC) }) {
        rain()
        val a = go(.8, 1.6); val b = go(1.9, 2.7); val c = 0xFFC22E; val s = 1.65f
        person(Cast.nina.copy(shoes = if (b >= 1) c else 0xF2BE94, hat = Hat.NONE), 150, 184, s = s, turn = .15, face = if (b >= 1) Face.HAPPY else Face.CALM, nearFoot = if (a < 1) reach(140, 184 - 14 * bump(.7, 1.7)) else null, farFoot = if (b < 1 && t > 1.7) reach(161, 184 - 14 * bump(1.8, 2.8)) else null, near = if (b >= 1) arm(-60, 80) else reach(132, 146), far = if (b >= 1) arm(60, -80) else reach(170, 146))
        boot(mix(96, 139, a), 187 - 22 * bump(.8, 1.6), 1.25, c); boot(mix(210, 160, b), 187 - 22 * bump(1.9, 2.7), 1.25, c)
        if (b >= 1) sparkles(150, 176, 40, 14, 6, 0xFFF1A0)
    },
    scene("Nina jumps in the water. Splash! They all laugh.", 6.5, { puddleStreet() }) {
        rain(.6)
        val f = (t % 1.7f) / 1.7f; val q = (f / .55f).coerceAtMost(1f); val up = 4 * q * (1 - q); val sp = ((f - .5f) / .5f)
        val l = t > .8f
        person(Cast.mum.copy(scarf = 0xF7A23C), 60, 180, s = 1.05, turn = .4, face = if (l) Face.LAUGH else Face.WOW, near = reach(58, 116), far = reach(70, 116), tilt = wob(1.2, 4))
        person(Cast.ayah.copy(glasses = true), 262, 180, dir = -1, s = 1.08, turn = .4, face = if (l) Face.LAUGH else Face.WOW, far = arm(14, 8), near = reach(284, 108), tilt = wob(1.2, 4, .3))
        umbrella(284, 110, 1.55, 0, 0x3F87D9)
        oval(160, 187, 62, 10, 0x8FC4DA); oval(160, 186, 48, 6, 0xBFE3F0)
        person(Cast.nina.copy(shoes = 0xFFC22E), 160, 188 - up * 44, s = 1.4, turn = 0, face = Face.LAUGH, near = arm(-130 - up * 20, 0), far = arm(130 + up * 20, 0), nearFoot = if (up > .1) arm(-14, -50 * up) else null, farFoot = if (up > .1) arm(14, -50 * up) else null, shadow = false)
        for (x in listOf(-6, 6)) if (up < .1) box(160 + x * 1.4f - 6, 172, 12, 15, 0xFFC22E, 3)
        splash(160, 184, 46, sp); splash(160, 186, 70, sp * .9f); if (sp > 0) write("SPLASH!", 160, 40, 16, 0xFFFFFF, 4)
    },
)
