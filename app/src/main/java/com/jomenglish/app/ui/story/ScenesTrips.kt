package com.jomenglish.app.ui.story

private val SUN_MUM = Cast.mum.copy(hat = Hat.STRAW)

/** A small passenger boat; [riders] stand on its deck, 22 above the water line. */
private fun Stage.ferry(x: N, y: N, s: N = 1f, riders: Stage.() -> Unit = {}) = at(x, y, s, wob(.35, 1.6)) {
    box(-62, -50, 34, 34, 0xFFFFFF, 3); box(-57, -44, 11, 11, 0x7FC4E8, 1); box(-43, -44, 11, 11, 0x7FC4E8, 1); box(-66, -54, 42, 6, 0xE5484D, 2)
    riders(); line(-26, -34, 58, -34, 1.6, 0xF4F1E4); for (i in 0..4) line(-22 + i * 19, -34, -22 + i * 19, -18, 1.4, 0xF4F1E4)
    svg("M-76 -20L74 -20C70 -8 62 2 54 6L-60 6C-70 0 -75 -10 -76 -20Z", 0x2F6FC2); svg("M-75 -15L72 -15", 0xFFFFFF, 3)
}
private fun Stage.sunnySea() { sea(104); svg("M0 160C80 146 220 150 320 166L320 200L0 200Z", 0xF5DFA6) }
private fun Stage.smallHotel(x: N, y: N, s: N = 1f) = at(x, y, s) {
    box(-40, -58, 80, 58, 0xFFF1CF, 1); svg("M-48 -56L-34 -76L34 -76L48 -56Z", 0xE08A4B); for (wx in listOf(-24, 24)) { box(wx - 9, -38, 18, 16, 0x7FC4E8, 1); line(wx, -38, wx, -22, 1.6, 0xFFFFFF) }
    box(-8, -30, 16, 30, 0x7E5636, 1); circ(4, -14, 1.4, 0xFFD23F); box(-26, -55, 52, 13, 0x2FA39A, 2); write("HOTEL", 0, -45.500, 7.500, 0xFFFFFF)
}

fun pk_holiday1() = listOf(
    scene("Last week, Adam's family went to Langkawi.", 6.5, { sunnySea(); box(196, 152, 130, 9, 0xB07E4C, 1); for (i in 0..3) box(206 + i * 32, 158, 6, 34, 0x8A5A34); box(252, 78, 4, 76, 0x8A5A34); box(204, 52, 104, 32, 0x2FA39A, 4); write("LANGKAWI", 252, 66, 11, 0xFFFFFF, 2.4); svg("M226 75L274 75M274 75L267 71M274 75L267 79", 0xFFFFFF, 2.4) }) {
        waves(114, 3, gap = 12); val p = lin(0, 4); val d = mix(-210, 0, p); val l = if (p < 1) Legs.WALK else Legs.STAND
        val m = person(SUN_MUM, 184 + d, 186, s = 1.08, legs = l, face = Face.HAPPY, far = if (p >= 1) arm(110, 20) else null)
        val a = person(Cast.ayah, 128 + d, 188, s = 1.08, legs = l, face = Face.HAPPY, near = arm(-14, 6)); suitcase(a.near.x - 2, a.near.y + 34, 1)
        val k = person(Cast.adam, 78 + d, 194 - (if (p >= 1) hop(1.6, 10) else 0f), s = 1.25, legs = l, face = Face.LAUGH, near = if (p >= 1) arm(-140, 0) else null, far = if (p >= 1) arm(140, 0) else null)
    },
    scene("They went by boat and stayed at a small hotel.", 7.5, { sea(112); svg("M196 200C190 160 210 136 320 128L320 200Z", 0xF5DFA6); svg("M206 146C240 120 290 116 320 118L320 132C280 132 230 138 206 146Z", 0x7CC768); smallHotel(264, 150, 1); palm(312, 156, .8, 8) }) {
        waves(122, 5, gap = 15); val p = go(0, 3.2); val x = mix(-70, 122, p); val off = t > 3.4
        ferry(x, 172, 1.15) { if (!off) { person(Cast.ayah, -8, -16, s = .62, face = Face.HAPPY, shadow = false); person(SUN_MUM, 18, -16, s = .62, face = Face.HAPPY, shadow = false); person(Cast.adam, 44, -16, s = .74, face = Face.LAUGH, far = wave(), shadow = false) } }
        if (p < 1) for (i in 0..2) arc(x - 86 - i * 12, 178, 8, 4, 200, 140, 2, 0xFFFFFF, .8)
        if (off) for ((i, w) in listOf(Cast.adam, SUN_MUM, Cast.ayah).withIndex()) { val q = lin(3.4 + i * .5, 5.8 + i * .4); val tx = listOf(262, 238, 212)[i]; val sc = if (i == 0) .78 else .66; person(w, mix(190, tx, q), mix(184, 176 - i, q), s = sc, legs = if (q < 1) Legs.WALK else Legs.STAND, face = Face.HAPPY, turn = if (q < 1) .7 else .2, far = if (q >= 1 && i == 0) wave() else null) }
    },
    scene("In the morning, Adam and Ayah swam in the sea.", 6, { dawnSky(); cloud(70, 38, 1, 0xFFF3E0); cloud(236, 26, .8, 0xFFF3E0); fade(0, 92, 320, 108, 0x5FC0E6, 0x2F8FCB); svg("M0 92C20 80 50 78 74 92Z", 0x6FB57A) }) {
        clip(0, 0, 320, 92) { sun(262, 92 - 40 * go(0, 3), 16) }; waves(102, 6, gap = 17); val d = (t * 22) % 120
        swimmer(Cast.ayah, 226 + kotlin.math.abs(60 - d) * .7, 130, .8, water = 0x4FB0DE); swimmer(Cast.adam, 100 + kotlin.math.abs(60 - d) * .8, 182, 1.3, water = 0x3A9BD3)
    },
    scene("Mum took a lot of photos. A monkey watched her.", 7, { sunnySea(); palm(296, 170, 1.25, -10); svg("M262 182C258 160 280 152 300 158C318 156 326 176 320 184Z", 0x9AA2AA) }) {
        waves(114, 3, gap = 12)
        val c = t % 1.7f; val flash = c in 1f..1.25f; val pose = (t / 1.7f).toInt() % 3
        val a = person(Cast.ayah, 44, 186, s = 1.02, turn = .2, face = Face.HAPPY, far = if (pose == 1) arm(120, 40) else reach(76, 128), near = if (pose == 2) arm(-130, 0) else arm(-30, -100)); person(Cast.adam, 84, 192, s = 1.2, turn = .2, face = Face.LAUGH, near = arm(if (pose == 0) -140 else -40, 0), far = arm(if (pose == 2) 140 else 100, if (pose == 1) -90 else 0))
        val m = person(SUN_MUM, 178, 188, dir = -1, s = 1.12, turn = .75, face = Face.SMILE, far = reach(152, 112), near = reach(158, 116)); camera(150, 108, .95)
        if (flash) { glow(140, 106, 60, 0xFFFFFF, .9); burst(140, 106, 26, (c - 1f) / .25f, 0xFFFFFF) }
        for (i in 0..2) { val f = lin(1.2 + i * 1.7, 2.2 + i * 1.7); if (f > 0) at(mix(150, 122 + i * 44, f), mix(106, 40, f), f, -8 + i * 8) { box(-18, -14, 36, 30, 0xFFFFFF, 1); box(-15, -11, 30, 20, 0x8FD3F5); box(-15, 3, 30, 6, 0xF5DFA6); person(Cast.adam, -1, 9, s = .27, face = Face.LAUGH, near = arm(-130, 0), far = arm(130, 0), turn = 0, shadow = false) } }
        val up = go(.8, 1.8); clip(230, 40, 90, 124) { monkey(280, 166 + 40 * (1 - up), 1.15, -1) }
    },
    scene("Oh no! The monkey took her hat and ran away!", 6, { sunnySea(); palm(306, 172, 1.25, -8) }) {
        waves(114, 3, gap = 12); val grab = go(.3, 1.1); val run = lin(1.5, 4.4); val took = t > 1.1
        val mx = if (run > 0) mix(154, 300, run) else mix(214, 150, grab); val my = if (run > 0) mix(100, 186, go(1.5, 2)) - hop(2.6, 14) * (if (run < 1) 1 else 0) else mix(186, 100, grab) - 26 * bump(.3, 1.1)
        val m = person(if (took) Cast.mum else SUN_MUM, 108, 188, s = 1.15, turn = .65, face = if (took) Face.WOW else Face.SMILE, far = if (took) arm(105 + wob(1.4, 10), 10) else null, near = if (took) arm(60, 100) else null, lean = 8 * go(1.5, 2)); camera(108, 134, .7); line(100, 106, 105, 128, 1.4, 0x3A3A48); line(116, 106, 111, 128, 1.4, 0x3A3A48)
        person(Cast.adam, 48, 192, s = 1.2, turn = .7, face = if (took) Face.WOW else Face.HAPPY, far = if (took) arm(95, 0) else null)
        if (run > 0 && run < 1) { speed(mx - 26, my - 20, 24, 18); dust(mx - 14, 186) }
        monkey(mx, my, 1.35, if (run > 0) 1 else -1, arms = if (took) 1f else .6f, laugh = took); if (took) strawHat(mx, my - 70, 1, wob(1.4, 6))
        if (took && t < 3.4) write("OH NO!", 106, 48, 15, 0xE5484D, 3.6)
    },
    scene("They didn't get the hat back, but they had a great photo.", 6.5, { room(0xFFF1CF, 0xC98F5E); window(12, 34, 44, 44, curtain = 0x7FC4E8); window(264, 34, 44, 44, curtain = 0x7FC4E8) }) {
        val p = pop(.4, .7); val tl = wob(.4, 1.2)
        at(160, 70, 1.05 * p, tl) {
            box(-72, -54, 144, 112, 0xFFFFFF, 3); box(-66, -48, 132, 88, 0x8FD3F5); box(-66, -4, 132, 18, 0x3AA6DC); box(-66, 12, 132, 28, 0xF5DFA6)
            clip(-66, -48, 132, 88) { person(Cast.mum, -34, 70, s = 1.05, turn = .5, face = Face.WOW, far = arm(100, 20), near = arm(-100, -20), shadow = false); monkey(30, 38, 1.5, -1, laugh = true, arms = .5f); strawHat(30, -29, 1) }
        }
        person(Cast.mum, 60, 206, s = 1.12, turn = .4, face = Face.LAUGH, far = arm(110, 10), tilt = wob(1.2, 3), shadow = false); person(Cast.adam, 160, 212, s = 1.4, turn = 0, back = false, face = Face.LAUGH, tilt = wob(1.4, 4), shadow = false); person(Cast.ayah, 260, 206, dir = -1, s = 1.12, turn = .4, face = Face.LAUGH, far = arm(110, 10), shadow = false)
        if (t > 1.4) hearts(160, 34, 5, from = 1.4)
    },
)

private fun Stage.globe(x: N, y: N, r: N) = at(x, y, r.toFloat() / 20) { circ(0, 0, 20, 0x4DB2E6); svg("M-14 -12C-6 -20 4 -16 2 -8C-2 -2 -8 0 -10 4C-16 2 -18 -6 -14 -12Z", 0x6CC04A); svg("M4 0C12 -4 18 0 15 8C10 14 4 12 4 0Z", 0x6CC04A); svg("M-8 10C-2 8 2 14 -2 18C-6 17 -10 14 -8 10Z", 0x6CC04A); arc(0, 0, 16, 16, 190, 70, 2, 0xBDE8FF) }
private fun Stage.asker(face: Face, point: Boolean = true) = person(Cast.teacher, 62, 190, s = 1.12, turn = .5, face = face, far = if (point) reach(104, 86) else arm(60 + wob(1, 8), 30), near = arm(-14, 40))
private fun Stage.bigBoard() { classroom(false); box(88, 12, 150, 92, 0x9A6A42, 3); box(94, 18, 138, 80, 0x2F6B55, 1) }
private fun Stage.onBoard(block: Stage.() -> Unit) = clip(94, 18, 138, 80, block)
private fun Stage.mountain(p: Float) { fade(94, 18, 138, 80, 0x8FD3F5, 0xE6F7FD); at(163, 98, 1, 0, sy = p) { poly(0x6E7F8E, -62, 0, -34, -38, -22, -52, -14, -46, -8, -66, 2, -56, 10, -62, 20, -44, 34, -34, 66, 0); poly(0x8C9BA8, -22, -52, -14, -46, -8, -66, 0, -57, -6, -30, -26, 0, -62, 0); svg("M-69 0C-50 -20 -30 -8 -10 -18C10 -26 30 -8 69 -14L69 0Z", 0x57A05A) }; cloud(120, 58, .5); cloud(206, 66, .45) }

fun pk_world1() = listOf(
    scene("\"Let's have a quiz about the world!\" says the teacher.", 6, { bigBoard() }) {
        person(Cast.teacher, 50, 190, s = 1.12, turn = .4, face = Face.TALK, far = arm(80 + wob(.8, 10), 40), near = arm(-14, 40))
        write("QUIZ", 163, 44, 19 * pop(.3) + .1, 0xFFE36B, 4); at(163, 74, pop(.8), wob(.4, 6)) { globe(0, 0, 18) }; for (i in 0..1) write("?", 122 + i * 82, 84, 20 * pop(1.2 + i * .3) + .1, 0xFFFFFF, 4)
        for ((i, w) in listOf(Cast.ravi, Cast.adam, Cast.meiLing, Cast.nina).withIndex()) person(Cast.uniform(w), 116 + i * 58, 224, s = 1.35, turn = 0, back = true, near = if (i == 2 && t > 2) arm(-160 + wob(1.6, 8), 0) else null, far = if (i == 0 && t > 2.4) arm(160 + wob(1.6, 8), 0) else null, tilt = wob(.7, 3, i * .3), shadow = false)
    },
    scene("\"What is our highest mountain?\" \"Mount Kinabalu!\" shouts Ravi.", 6.5, { bigBoard() }) {
        val a = t > 2.4; onBoard { if (!a) { write("?", 163, 78, 46, 0xFFFFFF, 8); poly(0xBFE3D6, 112, 94, 132, 66, 146, 94) } else mountain(go(2.4, 3.4)); if (t > 3.4) { line(155, 32, 155, 20, 1.4, 0x7E5636); flagMalaysia(163, 26, .5) } }
        asker(if (a) Face.HAPPY else Face.TALK)
        val r = person(Cast.uniform(Cast.ravi), 256, 194 - (if (a) hop(1.8, 12) else 0f), dir = -1, s = 1.4, turn = .5, face = if (a) Face.TALK else Face.THINK, far = if (a) arm(165, 0) else arm(40, 120), near = if (a) arm(-60, -30) else null); if (a) noise(r.mouth.x - 14, r.mouth.y, 180, 0xE5484D, 1.2)
    },
    scene("\"What is the biggest animal?\" \"The elephant!\" says Adam.", 6.5, { bigBoard() }) {
        val a = t > 2.4; onBoard { if (!a) { write("?", 190, 80, 40, 0xFFFFFF, 7); footprint(130, 74, 0xBFE3D6, .9); footprint(152, 58, 0xBFE3D6, .9) } else { fade(94, 18, 138, 80, 0xFFE9B0, 0xCDE8A0); elephant(163, 94, .95 * pop(2.4), -1, wob(.6, .5) + .5f) } }
        asker(if (a) Face.SMILE else Face.TALK); person(Cast.uniform(Cast.adam), 256, 194, dir = -1, s = 1.4, turn = .5, face = if (a) Face.TALK else Face.THINK, far = if (a) arm(150 + wob(1.4, 10), 0) else arm(40, 120), near = if (a) arm(-50, -40) else null)
    },
    scene("\"It is big, but there is a bigger animal in the sea.\"", 6.5, { bigBoard() }) {
        val a = go(2, 3.2); onBoard {
            fade(94, 18, 138, 80, 0xFFE9B0, 0xCDE8A0); elephant(mix(163, 118, a), mix(94, 60, a), mix(.95, .42, a), -1, .4f)
            if (a > 0) { fade(94, 98 - 38 * a, 138, 40, 0x4DB2E6, 0x1F5F9E); waves(mix(98, 60, a), 1, a = .8); at(170, 82, 1, wob(.3, 2)) { ghost(a) { svg("M-60 0C-50 -16 20 -20 50 -6C58 0 54 10 34 12C0 16 -40 10 -52 4L-72 12L-66 0L-72 -12Z", 0x1B3F70) } }; if (a >= 1) write("?", 170, 92, 18, 0xFFFFFF, 3.6) }
        }
        asker(Face.TALK); person(Cast.uniform(Cast.adam), 230, 196, dir = -1, s = 1.35, turn = .5, face = if (a > .5) Face.WOW else Face.SMILE); person(Cast.uniform(Cast.meiLing), 286, 196, dir = -1, s = 1.35, turn = .5, face = Face.THINK, far = arm(40, 120))
    },
    scene("\"The blue whale!\" says Mei Ling. \"Yes! Well done!\"", 6.5, { bigBoard() }) {
        val a = go(.6, 2); onBoard { fade(94, 18, 138, 80, 0x4DB2E6, 0x1F5F9E); for (i in 0..6) circ(104 + i * 20, 90 - ((t * 14 + i * 23) % 70), 1.6, 0xFFFFFF, .6); whale(mix(300, 168, a), 58, .66, -1) }
        asker(if (t > 2.8) Face.LAUGH else Face.SMILE, t < 2.8); if (t > 2.8) yes(108, 116, 17, pop(2.8))
        person(Cast.uniform(Cast.meiLing), 262, 194 - (if (t > 3) hop(1.7, 12) else 0f), dir = -1, s = 1.4, turn = .4, face = if (t > 2.8) Face.LAUGH else Face.TALK, far = arm(155 + wob(1.4, 8), 0), near = if (t > 3) arm(-150, 0) else arm(-20, 30)); if (t > 3) sparkles(262, 96, 44, 40, 9)
    },
    scene("Mei Ling's team has the most points. They are the winners!", 6.5, { bigBoard() }) {
        val rows = listOf(Cast.uniform(Cast.meiLing) to 5, Cast.uniform(Cast.ravi) to 3)
        for ((j, r) in rows.withIndex()) { val y = 38 + j * 38; circ(112, y, 14, if (j == 0) 0xFFE36B else 0xBFE3D6); clip(98, y - 14, 28, 27) { person(r.first, 112, y + 36, s = .8, turn = 0, face = if (j == 0) Face.LAUGH else Face.SMILE, shadow = false) }; for (i in 0 until r.second) star(138 + i * 19, y, 8.5 * pop(.2 + i * .35 + j * .1)) }
        if (t > 2.2) box(95, 19, 136, 38, 0xFFE36B, 4, .2 + .1 * wob(1))
        person(Cast.teacher, 40, 190, s = 1.12, turn = .4, face = Face.LAUGH, far = arm(70, 60 + wob(3, 10)), near = arm(20, 80 - wob(3, 10)))
        for ((i, w) in listOf(Cast.nina, Cast.meiLing, Cast.sara).withIndex()) { val y = 194 - hop(1.6, 9, i * .3); val m = i == 1; person(Cast.uniform(w), 126 + i * 62, y, s = 1.4, turn = 0, face = Face.LAUGH, near = if (m) reach(180, y - 78) else arm(-140, 0), far = if (m) reach(196, y - 78) else arm(140, 0)); if (m) trophy(188, y - 84, 1) }
        if (t > 2) confetti(2)
    },
)

/** A video call: the picture fills the screen, with the caller's name under it. */
private fun Stage.callFrame(name: String) { box(0, 0, 320, 7, 0x2B2A3A); box(0, 193, 320, 7, 0x2B2A3A); box(0, 0, 7, 200, 0x2B2A3A); box(313, 0, 7, 200, 0x2B2A3A); box(16, 168, 20 + name.length * 13, 20, 0x2B2A3A, 6, .8); write(name, 26 + name.length * 6.5, 183, 11, 0xFFFFFF, 2.2); circ(300, 20, 4, 0xE5484D, .6 + .4 * wob(.5)) }
private fun Stage.japan() { daySky(); poly(0x7E95C2, 150, 130, 224, 38, 250, 38, 320, 126); poly(0xFFFFFF, 204, 62, 224, 38, 250, 38, 268, 60, 256, 56, 246, 66, 234, 56, 220, 68); hills(124, 0x9ED68B); grass(150); for (x in listOf(26, 294)) { box(x - 3, 110, 6, 52, 0x7A5136, 2); for (i in 0..5) circ(x + (scatter(i, 5) * 2 - 1) * 24, 98 + (scatter(i, 6) * 2 - 1) * 16, 14, if (i % 2 == 0) 0xFFB7CB else 0xFFC9D8) } }
private fun Stage.egypt() { fade(0, 0, 320, 200, 0x9FD8F2, 0xFFF1CC); for ((x, k) in listOf(230f to 1f, 292f to .7f)) { poly(0xE8C070, x - 62 * k, 128, x, 128 - 84 * k, x + 62 * k, 128); poly(0xCF9F4E, x, 128 - 84 * k, x + 62 * k, 128, x + 14 * k, 128) }; box(0, 126, 320, 74, 0xEBCB85); svg("M0 140C90 130 200 148 320 136L320 164C200 176 90 158 0 168Z", 0x3FA6D8); palm(24, 142, .9, -6); palm(56, 140, .7, 6) }
private fun Stage.lailaScene() { waves(148, 2, a = .5, gap = 9); at(((t * 9) % 420) - 40, 152) { svg("M-14 0L14 0L9 6L-9 6Z", 0x7E5636); svg("M0 -2L0 -28L14 -4Z", 0xFFFFFF) } }

fun pk_from() = listOf(
    scene("Today Nina's class meets children from other countries online.", 6, { classroom(false); box(78, 8, 164, 98, 0x2B2A3A, 5); box(84, 14, 152, 86, 0x4A5266, 2) }) {
        val p = pop(.6); if (p > .1f) for ((i, w) in listOf(Cast.ken, Cast.laila).withIndex()) { val x = 88 + i * 74; clip(x, 18, 70, 78) { if (i == 0) { box(x, 18, 70, 78, 0xBFE8F7); poly(0x7E95C2, x + 4, 80, x + 35, 34, x + 66, 80); poly(0xFFFFFF, x + 24, 50, x + 35, 34, x + 46, 50); box(x, 78, 70, 20, 0x9ED68B) } else { box(x, 18, 70, 78, 0xFFF1CC); poly(0xE8C070, x + 14, 80, x + 48, 34, x + 80, 80); box(x, 78, 70, 20, 0xEBCB85) }; person(w, x + 35, 116, s = 1.05, turn = 0, face = Face.LAUGH, far = wave(i * .3), shadow = false) } }
        for ((i, w) in listOf(Cast.ravi, Cast.nina, Cast.meiLing, Cast.adam).withIndex()) person(Cast.uniform(w), 52 + i * 72, 216, s = 1.45, turn = 0, back = true, far = if (t > 1.4) wave(i * .2) else null, tilt = wob(.7, 3, i * .3), shadow = false)
        glow(160, 60, 110, 0xBFE3FF, .15)
    },
    scene("\"Hello! I'm Ken. I come from Japan. I am ten.\"", 7, { japan() }) {
        for (i in 0..7) { val f = (t * .16f + i / 8f) % 1f; oval(scatter(i, 7) * 320 + f * 40, f * 200, 3, 2, 0xFFB7CB) }
        person(Cast.ken, 130, 212, s = 2, turn = .1, face = if (t % 1.6 < 1.2) Face.TALK else Face.HAPPY, far = if (t < 2.4) wave() else if (t < 4.4) arm(80, 40) else arm(130, 0), near = if (t > 4.4) arm(-130, 0) else null, shadow = false)
        if (t > 2.4) at(240, 100, pop(2.4)) { flagJapan(0, 0, 2) }; if (t > 4.4) at(240, 158, pop(4.4)) { circ(0, 0, 22, 0xFFC83D); write("10", 0, 9, 19, 0xFFFFFF, 4) }; callFrame("KEN")
    },
    scene("\"I'm Laila. I live in Egypt, near the Nile.\"", 6.5, { egypt() }) {
        lailaScene(); person(Cast.laila, 128, 212, s = 2, turn = .15, face = if (t % 1.6 < 1.2) Face.TALK else Face.HAPPY, far = if (t < 2.2) wave() else arm(80 + wob(.8, 6), 10), shadow = false)
        if (t > 2.2) at(222, 44, pop(2.2)) { flagEgypt(0, 0, 1.9) }; if (t > 3.8) at(236, 122 + wob(1, 3), pop(3.8)) { box(-24, -26, 48, 18, 0x2F7FC0, 4); write("NILE", 0, -12.500, 9.500, 0xFFFFFF, 2); svg("M-6 -9L6 -9L0 0Z", 0x2F7FC0) }; callFrame("LAILA")
    },
    scene("\"What do you eat for breakfast?\" asks Laila.", 6, { egypt() }) {
        lailaScene(); val p = person(Cast.laila, 112, 212, s = 2, turn = .2, face = if (t % 1.8 < 1.3) Face.TALK else Face.SMILE, far = arm(80 + wob(.8, 8), 40), tilt = wob(.5, 4), shadow = false)
        bubble(236, 66, 62, 44, spot(p.mouth.x + 26, p.mouth.y - 8), pop(.5)) { sun(-34, -20, 8); plate(0, 18, 1.35); fork(-42, 12, 1); spoon(42, 12, 1); write("?", 0, 14, 28, 0xE5484D, 5.500) }; callFrame("LAILA")
    },
    scene("\"I love nasi lemak,\" says Nina. \"It is rice with egg.\"", 6.5, { classroom() }) {
        val p = person(Cast.uniform(Cast.nina), 108, 208, s = 1.9, turn = .2, face = if (t % 1.8 < 1.2) Face.TALK else Face.HAPPY, near = reach(100, 140), far = arm(80 + wob(.8, 8), 30), shadow = false)
        bubble(232, 78, 70, 50, spot(p.mouth.x + 24, p.mouth.y - 6), pop(.4)) { svg("M-56 14C-44 -26 42 -30 56 6C44 34 -34 38 -56 14Z", 0x4FA85A); svg("M-54 13C-20 6 20 4 54 6", 0x3C8A48, 1.6); at(-12, 18, 1.8 * pop(1)) { rice(0, 0, 1) }; at(24, 16, 1.4 * pop(2.6)) { friedEgg(0, 0, 1) }; for (i in 0..2) oval(-36 + i * 5, 18 + (i % 2) * 4, 2.6, 1.8, 0xB5703A); smoke(-10, -10, .7) }
        hearts(60, 60, 3)
    },
    scene("\"I eat rice for breakfast, too!\" says Ken. They all smile.", 6.5, { box(0, 0, 320, 200, 0x2B2A3A) }) {
        val hi = t > 3; for (i in 0..2) { val x = 6 + i * 104; clip(x, 14, 100, 168) {
            when (i) { 0 -> { fade(x, 0, 100, 200, 0x8FD3F5, 0xE6F7FD); poly(0x7E95C2, x, 124, x + 56, 50, x + 110, 124); poly(0xFFFFFF, x + 40, 70, x + 56, 50, x + 71, 70); box(x, 122, 100, 70, 0x9ED68B) }; 1 -> { box(x, 0, 100, 200, 0xFBEBC8); box(x + 10, 24, 80, 44, 0x9A6A42, 2); box(x + 14, 28, 72, 36, 0x2F6B55) }; else -> { fade(x, 0, 100, 200, 0x9FD8F2, 0xFFF1CC); poly(0xE8C070, x + 20, 124, x + 72, 54, x + 124, 124); box(x, 122, 100, 70, 0xEBCB85) } }
            val w = listOf(Cast.ken, Cast.uniform(Cast.nina), Cast.laila)[i]; val h = bite(.4)
            person(w, x + 50, 204, s = 1.6, turn = 0, face = if (hi) Face.LAUGH else if (i == 0) Face.TALK else Face.SMILE, near = if (i == 0) reach(x + 42, 156) else if (hi) arm(-20, -20) else null, far = if (i == 0) reach(x + 58, 156) else if (hi) wave(i * .3) else null, tilt = if (hi) wob(1, 4, i * .3) else 0, shadow = false)
            if (i == 0) { svg0r(x + 50, 160 + h * 0); }
        }; write(listOf("KEN", "NINA", "LAILA")[i], x + 50, 194, 7.5, 0xFFFFFF, 1.6) }
        if (hi) hearts(160, 40, 6, from = 3)
    },
)
/** A bowl of rice. */
private fun Stage.svg0r(x: N, y: N) = at(x, y, 1.25) { rice(0, -3, .95); svg("M-15 -5L15 -5C14 5 8 9 5 9L-5 9C-8 9 -14 5 -15 -5Z", 0xE5484D); line(-14, -4, 14, -4, 2, 0xFFFFFF); smoke(0, -18, .5) }
