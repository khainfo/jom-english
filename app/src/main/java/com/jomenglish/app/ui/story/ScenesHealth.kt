package com.jomenglish.app.ui.story

private fun Stage.canteen() { room(0xE4F2DC, 0xD9C3A0); window(16, 26, 60, 48, curtain = 0xFFD27A); box(206, 22, 100, 52, 0x9A6A42, 3); box(211, 27, 90, 42, 0x2F6B55, 1); apple(230, 50, 1); carrot(256, 48, 1); glass(282, 57, 1, c = 0xFFFFFF); box(196, 104, 124, 42, 0xE9B96E, 2); box(192, 100, 128, 7, 0xC98F56, 2); for (i in 0..2) pot(218 + i * 38, 100, .8, true) }
private fun Stage.bench() { table(160, 214, 270, 50, 0xC98F5E) }
private fun Stage.track() { sportsField(); grass(136); svg("M0 160L320 152L320 200L0 200Z", 0xD9805A); svg("M0 174L320 167M0 189L320 184", 0xFFFFFF, 2) }
private val ADAM_U = Cast.uniform(Cast.adam)
private val MEI_U = Cast.uniform(Cast.meiLing)

fun pk_eating() = listOf(
    scene("Adam opens his lunch box. There are chips and sweets.", 6, { canteen() }) {
        val o = go(1.2, 2); val p = pop(2.1)
        person(ADAM_U, 100, 208, s = 1.65, turn = .4, face = if (o < .5) Face.SMILE else Face.LAUGH, near = reach(136, 158), far = reach(142, 146 - 14 * o), look = 1, shadow = false); bench()
        lunchBox(184, 166, 1.75, o.coerceAtLeast(.02f)) { if (o > .5) { chips(-11, -15, .95 * p + .01); for (i in 0..4) sweet(3 + i * 4.6, -17 - (i % 2) * 5, .62 * p + .01, FUN[i], i * 30) } }; if (o < .5) box(140, 137, 88, 7, 0x3F87D9, 3)
        if (t > 2.4) { sparkles(184, 112, 70, 30, 5); chips(160, 74, 1.8 * pop(2.6) + .01); sweet(222, 84, 1.7 * pop(3) + .01, 0xF25C78, wob(.6, 14)) }
    },
    scene("After lunch, Adam is sleepy. He can't run fast.", 6.5, { track() }) {
        val x = mix(50, 128, lin(0, 6)); for ((i, w) in listOf(Cast.ravi, Cast.nina).withIndex()) { val q = (130 + i * 44 + t * 62) % 400; if (q > -40) { person(Cast.uniform(w), q, 172 + i * 4, s = 1.05, turn = .8, legs = Legs.RUN, face = Face.HAPPY); dust(q - 24, 172 + i * 4) } }
        val p = person(ADAM_U, x, 194, s = 1.55, turn = .5, legs = Legs.WALK, lean = 10, tilt = 6 + wob(.4, 6), face = if (t % 3 < 1.2) Face.OPEN else Face.SLEEP, near = arm(6, 6), far = arm(10, 8)); zzz(p.head.x + 22, p.head.y - 22, 0xFFFFFF); for (i in 0..1) { val f = (t * .6f + i * .5f) % 1f; oval(p.head.x - 24 - f * 8, p.head.y - 8 + f * 18, 2.4, 3.6, 0x8FD6F5, 1 - f) }
    },
    scene("Mei Ling eats a lot of vegetables and a little fish.", 6.5, { canteen() }) {
        val b = bite(.45); val h = between(spot(150, 150), spot(140, 122), b); val fishy = (t * .45f).toInt() % 3 == 2
        person(MEI_U, 128, 208, s = 1.65, turn = .2, face = if (b > .7) Face.OPEN else Face.CHEW, far = reach(h.x + 6, h.y + 4), near = reach(100, 156), shadow = false); bench()
        at(20, 3) { plate(172, 163, 2.1); for ((i, q) in listOf(136 to 158, 150 to 152, 164 to 158, 158 to 146, 178 to 152).withIndex()) broccoli(q.first, q.second, 1.3 + (i % 2) * .15); for (i in 0..2) carrot(188 + i * 7, 150 + i * 2, .9, 60 + i * 16); fish(214, 158, .6, 0, 0xE59A4E) }; glass(272, 164, 1.3)
        fork(h.x + 2, h.y - 6, 1.15, -60); if (b in .05f..1f && b > .1f) { if (fishy) oval(h.x - 7, h.y - 9, 4, 3, 0xE59A4E) else broccoli(h.x - 8, h.y - 6, .8) }; hearts(76, 70, 3)
    },
    scene("She runs and runs. \"How do you do it?\" asks Adam.", 6.5, { track() }) {
        val c = (t * 105) % 460; person(MEI_U, c - 60, 172, s = 1.25, turn = .8, legs = Legs.RUN, face = Face.LAUGH); speed(c - 92, 140, 40, 26); dust(c - 88, 172)
        val p = person(ADAM_U, 226, 196, dir = -1, s = 1.5, turn = .3, lean = 12, face = if (t % 2 < 1.3) Face.TALK else Face.WOW, near = reach(232, 152), far = if (t > 2) arm(80 + wob(1, 8), 30) else reach(214, 152), look = if (c < 280) 1 else -1)
        if (t > 1.6) bubble(150, 50, 30, 23, spot(p.mouth.x - 6, p.mouth.y - 14), pop(1.6)) { write("?", 0, 10, 21, 0xE5484D, 4.4) }; for (i in 0..1) { val f = (t * .8f + i * .5f) % 1f; oval(p.head.x + 28 + f * 6, p.head.y - 8 + f * 18, 2.2, 3.4, 0x8FD6F5, 1 - f) }
    },
    scene("\"I eat fruit every day. Try some grapes!\"", 6.5, { track() }) {
        val g = go(2, 3); val e = t > 3.8f; val h = spot(mix(136, 164, g), 134)
        person(MEI_U, 96, 194, s = 1.55, turn = .5, face = if (t % 1.8 < 1.2 && !e) Face.TALK else Face.HAPPY, far = reach(h.x - 6, h.y), near = reach(66, 146)); apple(62, 142, 1.1)
        val b = if (e) bite(.5) else 0f; val a = between(spot(190, 140), spot(214, 118), b); person(ADAM_U, 226, 194, dir = -1, s = 1.55, turn = .4, face = if (b > .7) Face.OPEN else if (e) Face.CHEW else Face.SMILE, far = if (g > .5) reach(a) else null, near = arm(-14, 10))
        grapes(h.x + 4, h.y - 4, 1.3); if (e && b > .1f) circ(a.x - 2, a.y - 5, 4, 0x8E5BB5); if (t > 5) hearts(222, 76, 4, from = 5); at(40, 60, pop(.6)) { banana(0, 0, 1.4) }; at(96, 40, pop(.9)) { cherries(0, 0, 1.3) }; at(150, 60, pop(1.2)) { apple(0, 0, 1.4, 0x7CC768) }
    },
    scene("The next day, there are carrots in Adam's lunch box, too.", 6.5, { canteen() }) {
        val o = go(.8, 1.6); val p = pop(1.7)
        person(ADAM_U, 66, 208, s = 1.65, turn = .4, face = if (o < .5) Face.SMILE else Face.LAUGH, look = 1, near = reach(98, 158), far = if (t > 3.4) reach(104, 118) else reach(106, 146 - 14 * o), shadow = false); person(MEI_U, 268, 208, dir = -1, s = 1.55, turn = .4, face = Face.LAUGH, far = if (t > 2.6) arm(120, 20) else null, shadow = false); bench()
        lunchBox(150, 166, 1.75, o.coerceAtLeast(.02f)) { if (o > .5) { sweet(-18, -16, .6 * p + .01, 0xF25C78, 20); chips(-7, -14, .75 * p + .01); for (i in 0..2) carrot(7 + i * 6, -17, .95 * p + .01, i * 10 - 8) } }; if (o < .5) box(106, 137, 88, 7, 0x3F87D9, 3)
        if (t > 3.4) carrot(108, 108, 1.4, 20); if (t > 1.8) sparkles(150, 112, 50, 26, 6)
    },
)

private val RIDER = Cast.ravi.copy(hat = Hat.HELMET)
private fun Stage.raviYard() { daySky(); cloud(52, 28); cloud(286, 18, .7); hills(112, 0xA8DC92); grass(146); box(190, 58, 124, 98, 0xF4C7A0, 2); poly(0xB9573F, 178, 62, 204, 20, 300, 20, 326, 62); box(210, 82, 32, 30, 0xFFFFFF, 2); box(213, 85, 26, 24, 0x7FC4E8); line(226, 85, 226, 109, 1.8, 0xFFFFFF); box(258, 84, 38, 72, 0x7E5636, 1); circ(290, 122, 2.2, 0xFFD23F); svg("M0 176L320 168L320 200L0 200Z", 0xD9D3C6) }
private fun Stage.crossing() { street(); box(0, 184, 320, 16, 0xD9D3C6); box(0, 182, 320, 3, 0xB8B1A3) }
private fun Stage.bike(x: N, y: N, s: N = 1.35, spin: N = 0) = bicycle(x, y, s, 1, 0x3F87D9, spin)
private fun Stage.look(x: N, y: N, right: Boolean, p: Float) = at(x, y, p, 0, sx = if (right) 1 else -1) { circ(0, 0, 19, 0xFFC83D); svg("M-9 0L8 0M8 0L1 -7M8 0L1 7", 0x33222A, 4) }

fun pk_safety() = listOf(
    scene("Ravi has a new bicycle. He wants to ride now!", 6, { raviYard() }) {
        bike(146, 192, 1.5); at(122, 140, pop(.3)) { svg("M0 0C-10 -10 -14 2 0 0C10 -10 14 2 0 0ZM0 0L-6 11M0 0L6 11", 0xE5484D, 3.4) }; val up = hop(1.8, 12); person(Cast.ravi, 66, 194 - up, s = 1.5, turn = .5, face = Face.LAUGH, near = arm(-140, 0), far = arm(120, 0), look = 1); sparkles(150, 154, 60, 34, 8)
        person(Cast.raviAyah, 262, 192, dir = -1, s = 1.15, turn = .4, face = Face.HAPPY)
    },
    scene("\"Wait! Wear your helmet first,\" says Ayah.", 6.5, { raviYard() }) {
        val on = go(2, 3.2); bike(100, 194, 1.45); val k = person(if (on >= 1) RIDER else Cast.ravi, 170, 194, s = 1.5, turn = .1, face = if (on >= 1) Face.LAUGH else Face.WOW, near = if (on >= 1) arm(-130, 0) else null)
        val hx = mix(214, k.head.x, on); val hy = mix(128, k.head.y - 6, on) - 26 * bump(2, 3.2); person(Cast.raviAyah, 250, 192, dir = -1, s = 1.2, turn = .5, face = if (t < 2.2) Face.TALK else Face.HAPPY, far = if (on < 1) reach(hx + 14, hy + 2) else arm(50, 60), near = if (t < 2) arm(-30, -100) else null, lean = 6 * on)
        if (on < 1) at(hx, hy, 1.5 * 16.5 / 50) { svg("M-54 -14C-56 -78 56 -78 54 -14C30 -26 -30 -26 -54 -14Z", 0xE5484D); svg("M-24 -62L-28 -30M0 -66L0 -32M24 -62L28 -30", 0xFFFFFF, 6) } else { sparkles(170, 92, 34, 26, 7); yes(214, 66, 16, pop(3.4)) }; if (t < 2) write("WAIT!", 150, 60, 16 * pop(.3) + .1, 0xE5484D, 3.6)
    },
    scene("They come to the road. \"Stop! Look left and right.\"", 7, { crossing() }) {
        val p = lin(0, 1.8); val l = if (p < 1) Legs.WALK else Legs.STAND; val d = mix(-150, 0, p); val left = t in 2.6f..4f; val right = t in 4.2f..5.6f; bike(190 + d, 196, 1.35, p * 700)
        person(RIDER, 166 + d, 196, dir = if (left) -1 else 1, s = 1.4, turn = if (left || right) .8 else .5, legs = l, face = if (p < 1) Face.HAPPY else Face.THINK, far = if (left) null else reach(206 + d, 148), look = 1); person(Cast.raviAyah, 96 + d, 194, dir = 1, s = 1.2, turn = .4, legs = l, face = if (t in 1.8f..3f) Face.TALK else Face.SMILE, far = if (p >= 1) reach(136, 118) else null)
        if (p >= 1) at(278, 124, pop(1.8)) { box(-2, 20, 4, 56, 0x8A8590); svg("M-9 -22L9 -22L22 -9L22 9L9 22L-9 22L-22 9L-22 -9Z", 0xE5484D); write("STOP", 0, 5, 9.5, 0xFFFFFF, 2.2) }; if (t > 2.6) look(120, 48, false, pop(2.6)); if (t > 4.2) look(208, 48, true, pop(4.2))
    },
    scene("\"Listen, too,\" says Ayah. They hear a loud sound.", 6.5, { crossing() }) {
        val s = t > 2.4; bike(190, 196, 1.35); person(RIDER, 166, 196, s = 1.4, turn = .5, face = if (s) Face.WOW else Face.SMILE, near = reach(144, 112), far = reach(206, 148), look = if (s) -1 else 0, tilt = if (s) -6 else 0); person(Cast.raviAyah, 96, 194, s = 1.2, turn = .3, face = if (s) Face.WOW else Face.TALK, near = reach(74, 92), far = reach(132, 118), look = if (s) -1 else 0)
        if (s) { for (i in 0..1) noise(6, 126 + i * 24, i * 16 - 8, 0xE5484D, 2.4); write("NEE NAW!", 78, 46 + wob(3, 2), 17 * pop(2.4) + .1, 0xE5484D, 4); val f = (t * 4).toInt() % 2; glow(0, 150, 60, if (f == 0) 0xFF3A3A else 0x3A7AFF, .5) }
    },
    scene("An ambulance goes past, very fast. \"Don't move, Ravi.\"", 4.6, { crossing() }) {
        val c = t % 3.2f; val x = -90 + c * 210; ambulance(x, 180, 1.25); if (x < 420) { speed(x - 70, 140, 50, 40); dust(x - 60, 180) }
        bike(190, 199, 1.35); person(RIDER, 166, 199, s = 1.4, turn = .5, face = Face.WOW, far = reach(206, 151), look = if (x < 160) -1 else 1); person(Cast.raviAyah, 100, 198, s = 1.2, turn = .4, face = if (t % 2 < 1.3) Face.TALK else Face.WOW, far = reach(158, 142), look = if (x < 100) -1 else 1)
    },
    scene("Now the road is clear. \"Good job! Let's go.\"", 7, { crossing(); for (i in 0..5) box(136 + i * 14, 150, 8, 32, 0xFFFFFF, 1) }) {
        val p = go(2.4, 6); val x = mix(166, 232, p); val y = mix(196, 160, p); val k = mix(1.4, 1.1, p); val sp = t * 260 * (if (p > 0 && p < 1) 1 else 0)
        val ax = mix(96, 170, p); val ay = mix(194, 160, p); val a = person(Cast.raviAyah, ax, ay, s = mix(1.2, .98, p), turn = .4, legs = if (p > 0 && p < 1) Legs.WALK else Legs.STAND, step = p * 4, face = if (t < 2.4) Face.TALK else Face.HAPPY, far = if (t < 2.4) arm(130, 0) else null); if (t < 2.4) at(a.far.x, a.far.y - 5, 1) { line(0, 0, 0, -7, 4, Cast.raviAyah.skin) }
        val b = p > 0; val bx = if (b) x + 6 else 190f; val bk = if (b) k * .98f else 1.35f; bike(bx, y, bk, sp)
        if (!b) person(RIDER, 166, 196, s = 1.4, turn = .5, face = Face.LAUGH, far = reach(206, 148), near = arm(-140, 0)) else person(RIDER, bx - 9.5 * bk, y, s = k * .94, turn = .8, seat = 37.5, lean = 12, face = Face.LAUGH, near = reach(bx + 13 * bk, y - 36.5 * bk), far = reach(bx + 14.5 * bk, y - 36.5 * bk), nearFoot = reach(pedal(bx, y, bk, 1, sp.toFloat(), 0)), farFoot = reach(pedal(bx, y, bk, 1, sp.toFloat(), 1)), shadow = false)
        if (t in .4f..2.4f) yes(230, 56, 20, pop(.4))
    },
)

private fun Stage.mess(a: Float = 1f) { if (a > 0) ghost(a) {
    for ((i, p) in listOf(40 to 168, 110 to 184, 190 to 172, 270 to 186, 230 to 160).withIndex()) { val c = FUN[i]; oval(p.first, p.second, 17, 5, c); oval(p.first + 14, p.second + 4, 6, 2, c); oval(p.first - 16, p.second - 4, 4, 1.6, c) }
    for ((i, p) in listOf(74 to 160, 150 to 190, 300 to 166, 20 to 188).withIndex()) at(p.first, p.second, 1, i * 40) { svg("M-9 -5L-2 -8L7 -6L9 2L3 7L-7 5Z", 0xFFFFFF); svg("M-4 -5L1 3M4 -4L-2 5", 0xC5CBD6, 1) }
    for ((i, p) in listOf(180 to 120, 88 to 128).withIndex()) { circ(p.first, p.second, 7, FUN[i + 2]); circ(p.first + 9, p.second + 4, 3, FUN[i + 2]); line(p.first, p.second, p.first, p.second + 13, 3, FUN[i + 2]) }
} }
private fun Stage.artTable(x: N, clean: Float) { table(x, 196, 104, 36, 0xC98F5E); if (clean < 1) ghost(1 - clean) { for (i in 0..2) oval(x.toFloat() - 28 + i * 28, 162, 11, 2.6, FUN[(i * 2) % 6]) } }

fun pk_helping() = listOf(
    scene("The classroom is very dirty after the art lesson.", 6, { classroom(); mess(); artTable(90, 0f); artTable(232, 0f) }) {
        for ((i, p) in listOf(70 to 158, 112 to 158, 214 to 158, 256 to 158).withIndex()) if (i % 2 == 0) palette(p.first, p.second - 4, .9) else brush(p.first, p.second - 2, .8, 80, FUN[i])
        val b = go(.8, 1.8); at(180, 156 + 4 * b, 1, -80 * b) { box(-8, -18, 16, 18, 0x3F87D9, 2) }; oval(196 + 10 * b, 188, 34 * b, 7 * b, 0x3F87D9); person(Cast.teacher, 160, 178, s = 1, turn = 0, face = if (t > 1) Face.WOW else Face.THINK, near = if (t > 1) reach(148, 98) else null, far = if (t > 1) reach(172, 98) else null, look = wob(.5, 3)); for (i in 0..3) { val f = (t * .4f + i / 4f) % 1f; arc(50 + i * 74, 140 - f * 20, 5, 4, 180, 180, 1.4, 0x8A9A5A, 1 - f) }
    },
    scene("\"Can you help me?\" asks the teacher. \"Yes, we can!\"", 6.5, { classroom(); mess() }) {
        val y = t > 2.6; person(Cast.teacher, 48, 188, s = 1.12, turn = .4, face = if (y) Face.HAPPY else Face.TALK, far = arm(65 + wob(1, 8), 40), near = arm(-14, 60))
        for ((i, w) in listOf(Cast.nina, Cast.adam, Cast.ravi, Cast.meiLing).withIndex()) person(Cast.uniform(w), 122 + i * 54, 196 - (if (y) hop(1.8, 8, i * .25) else 0f), dir = -1, s = 1.3, turn = .3, face = if (y) Face.LAUGH else Face.SMILE, far = if (y) arm(158 + wob(1.4, 6, i * .2), 0) else null); if (y) write("YES!", 160, 64, 18 * pop(2.6) + .1, 0xFFE36B, 4)
    },
    scene("Adam takes the rubbish out. Ravi helps him.", 6.5, { schoolFront() }) {
        val p = lin(0, 3.2); val d = go(3.4, 4.4); val done = t > 4.5; val l = if (p < 1) Legs.WALK else Legs.STAND; val o = -130f * (1 - p); val lid = go(2.8, 3.4) * (1 - go(4.6, 5.2))
        bin(268, 192, 1.7, lid)
        if (!done) clip(0, 0, 320, 200) { val bx = mix(180 + o, 268, d); val by = mix(186, 150, d) - 60 * bump(3.4, 4.4); if (d < .75f) rubbish(bx, by, 1.15) else clip(230, 0, 80, 134) { rubbish(268, by + (d - .75f) * 60, 1.15) } }
        person(ADAM_U, 132 + o, 194, s = 1.4, turn = .6, legs = l, face = if (done) Face.LAUGH else Face.SMILE, far = if (done) arm(140, 0) else reach(172 + o + d * 30, 154 - d * 30)); val r = person(Cast.uniform(Cast.ravi), 220 + o - 0, 194, dir = if (p < 1) 1 else -1, s = 1.4, turn = .5, legs = l, face = if (done) Face.LAUGH else Face.SMILE, near = if (done) arm(-140, 0) else if (p < 1) reach(192 + o, 154) else null, far = if (done) null else if (p < 1) null else reach(196 + d * 30, 154 - d * 20)); if (done) sparkles(r.head.x + 30, 120, 30, 24, 6)
    },
    scene("Nina washes the tables. Mei Ling gives her a sponge.", 7, { classroom() }) {
        val g = go(.6, 1.8); val c = lin(2, 6); val w = t > 2; val sx = if (w) 150 + wob(.6, 34) else mix(222, 150, g); val sy = if (w) 154f else mix(130, 138, g)
        person(Cast.uniform(Cast.nina), 118, 200, s = 1.55, turn = .4, face = Face.HAPPY, far = reach(if (w) sx - 4 else 150f, sy - 2), near = if (w) reach(94, 150) else null, lean = if (w) 8 else 0, shadow = false); person(Cast.uniform(Cast.meiLing), 254, 200, dir = -1, s = 1.5, turn = .5, face = if (t < 2) Face.TALK else Face.HAPPY, far = if (g < 1) reach(sx + 6, sy) else null, near = arm(-10, 10), shadow = false)
        table(150, 210, 176, 50, 0xC98F5E); for (i in 0..4) { val q = (1 - c * 5 + i).coerceIn(0f, 1f); if (q > 0) oval(80 + i * 34, 163, 13 * q, 3, FUN[i]) }; bucket(284, 198, 1.3, 0xF08A24)
        sponge(sx, sy, 1.3); if (w) bubbles(sx, 158, 26, 9); if (c > .9f) sparkles(150, 150, 80, 16, 8)
    },
    scene("Ten minutes later, everything is clean and bright.", 6, { classroom(); table(160, 190, 190, 32, 0xC98F5E); glow(160, 100, 190, 0xFFF6C4, .5) }) {
        at(160, 56, pop(.2)) { circ(0, 0, 24, 0xFFFDF4); arc(0, 0, 24, 24, 0, 360, 3, 0xE5484D); pie(0, 0, 21, 21, -90, 60 * go(.4, 2), 0x57B368, .6); at(0, 0, 1, 60 * go(.4, 2)) { line(0, 0, 0, -18, 2.4, 0x33222A) }; line(0, 0, -10, 6, 3, 0x33222A) }
        for ((i, w) in listOf(Cast.nina, Cast.adam, Cast.ravi, Cast.meiLing).withIndex()) person(Cast.uniform(w), 46 + i * 76, 198 - hop(1.5, 6, i * .25), s = 1.35, turn = 0, face = Face.LAUGH, near = arm(-140, 0), far = arm(140, 0)); for (i in 0..3) sparkles(40 + i * 80, 130, 34, 44, 4, 0xFFFFFF, 7)
    },
    scene("\"Thank you, children!\" The teacher gives them cookies.", 6.5, { classroom() }) {
        val g = go(.8, 2); val e = t > 3; val px = mix(70, 100, g); person(Cast.teacher, 44, 190, s = 1.12, turn = .5, face = if (t < 2.6) Face.TALK else Face.HAPPY, far = reach(px - 14, 134), near = reach(px - 24, 136)); cookies(px + 6, 132, 1.05, if (e) 3 else 7)
        for ((i, w) in listOf(Cast.nina, Cast.adam, Cast.ravi, Cast.meiLing).withIndex()) { val x = 146 + i * 48; val b = if (e) bite(.45 + i * .03) else 0f; val h = between(spot(x - 17, 152), spot(x - 8, 128), b); person(Cast.uniform(w), x, 196, dir = -1, s = 1.25, turn = .4, face = if (b > .7) Face.OPEN else if (e) Face.CHEW else Face.HAPPY, far = if (e) reach(h) else if (i == 0) reach(118, 138) else null); if (e) cookie(h.x - 2, h.y - 4, 1) }; if (t > 3.4) hearts(210, 78, 5, from = 3.4)
    },
)
