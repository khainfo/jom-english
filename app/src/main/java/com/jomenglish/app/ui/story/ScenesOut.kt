package com.jomenglish.app.ui.story

private const val TOMPOK = 0xF0A04A
private fun Stage.tompok(x: N, y: N, s: N = 1f, dir: Int = 1, pose: Cat = Cat.SIT, happy: Boolean = false) = cat(x, y, s, dir, TOMPOK, pose, 0xFFFFFF, happy)

fun pk_house1() = listOf(
    scene("Ravi has got a new house. There are boxes everywhere!", 6, { living(0xDDEBF7) }) {
        for ((i, p) in listOf(Triple(40, 188, 1.3), Triple(96, 170, 1.1), Triple(246, 190, 1.5), Triple(296, 172, 1.2), Triple(44, 148, 1.0), Triple(250, 142, 1.1), Triple(98, 135, .9)).withIndex()) { val a = .2 + i * .3; val g = go(a, a + .5); if (g > 0) carton(p.first, mix(-20, p.second, g * g), p.third) }
        person(Cast.ravi, 164, 194, s = 1.5, turn = 0, face = if (t < 2.4) Face.WOW else Face.LAUGH, near = arm(-90 - wob(1, 10), -20), far = arm(90 + wob(1, 10), 20))
    },
    scene("\"Where is Tompok?\" asks Ravi. Tompok is his cat.", 6, { living(0xDDEBF7); carton(284, 188, 1.4); carton(246, 170, 1) }) {
        val j = person(Cast.ravi, 90, 194, s = 1.5, turn = .3, face = Face.TALK, near = arm(-60, -50), far = arm(60, 50), look = wob(.6, 2))
        bubble(212, 74, 62, 50, spot(j.head.x + 24, j.head.y), pop(.6), think = true) { tompok(-12, 36, 1.7); write("?", 38, 12, 26, 0xE5484D, 5) }
    },
    scene("Is she behind the television? No, she isn't.", 6, { living(0xDDEBF7); cupboard(196, 178, 110, 30) }) {
        comes(Cast.ravi, -20, 106, 194, 0, 1.6, 1.4) { val pk = go(1.8, 2.6); person(Cast.ravi, 106, 194, s = 1.4, turn = .8, lean = 14 * pk * (1 - go(3.2, 3.6)), face = if (t > 3.4) Face.SAD else Face.THINK, far = reach(150, 134), look = 1, tilt = if (t > 3.4) wob(1.3, 8) else 0) }
        val sh = if (t in 1.8f..3.2f) go(1.8, 2.4) * 22 else 22 * (1 - go(3.2, 3.6)) * go(1.8, 2.4)
        for (i in 0..1) svg("M230 150C250 160 256 170 270 168", 0x33303A, 1.6); tv(196 + sh, 148, 1.45); if (t > 3.4) no(256, 60, 22, pop(3.4))
    },
    scene("Is she under the bed? No, there is only a shoe.", 6, { bedroom(wall = 0xDDEBF7); bed(210, 178, 1.75); box(110, 160, 200, 16, 0x8A6A52, 0, .35); quilt(210, 178, 1.75, 0x57B368) }) {
        val f = t > 2.6; shoe(212, 176, 1.4 + .3 * bump(2.6, 3.4), 0x3F87D9)
        if (f) burst(212, 170, 34, (t * .8f) % 1f, 0xFFC22E, 10)
        comes(Cast.ravi, -20, 90, 196, 0, 1.6, 1.4) { person(Cast.ravi, 90, 196, s = 1.4, turn = .85, legs = Legs.KNEEL, lean = 44 * go(1.7, 2.3), tilt = -20, face = if (t > 3) Face.SAD else Face.THINK, far = reach(134, 174), near = reach(106, 190), look = 1) }
        if (t > 3) no(212, 74, 22, pop(3))
    },
    scene("There is a noise in a big box next to the door.", 6, { living(0xDDEBF7); box(232, 48, 62, 126, 0x7E5636, 2); box(237, 53, 52, 121, 0xE5484D, 1); circ(244, 114, 2.6, 0xFFD23F) }) {
        val sh = if (t % 2 < 1.1) wob(7, 3) else 0f
        at(184, 190, 1, sh) { carton(0, 0, 1.7) }; if (sh != 0f) { noise(228, 144, -20, 0xE5484D, 1.2); noise(140, 144, 200, 0xE5484D, 1.2) }
        person(Cast.ravi, 78, 194, s = 1.45, turn = .75, face = Face.WOW, near = reach(66, 118), look = 1, lean = 6); if (t > 2) write("?", 100, 70, 20, 0xE5484D, 4)
    },
    scene("Meow! Tompok is in the box, on Ravi's hat!", 6.5, { living(0xDDEBF7); box(232, 48, 62, 126, 0x7E5636, 2); box(237, 53, 52, 121, 0xE5484D, 1); circ(244, 114, 2.6, 0xFFD23F) }) {
        val o = go(.5, 1.2); val u = go(1.2, 2)
        carton(184, 190, 1.7, o.coerceAtLeast(.02f)); clip(100, 0, 180, 176) { at(0, 34 * (1 - u)) { at(184, 146, 1.4) { oval(0, 0, 21, 5, 0x3F6FC2); svg("M-12 -1C-12 -13 12 -13 12 -1Z", 0x4F83DD); svg("M-12 -2C-6 1 6 1 12 -2", 0xFFC83D, 3) }; tompok(182, 142, 1.35, -1, happy = t > 3) } }; cartonFront(184, 190, 1.7)
        if (u >= 1) bubble(248, 66, 34, 15, spot(196, 98), pop(2)) { write("MEOW!", 0, 5.500, 11, 0xF08A24) }
        person(Cast.ravi, 82, 194, s = 1.45, turn = .7, face = if (u < .4) Face.WOW else Face.LAUGH, near = if (u >= 1) arm(140, 0) else null, far = arm(80, 10)); if (t > 3) hearts(150, 80, 4, from = 3)
    },
)

private fun Stage.lunchTable() { table(170, 212, 270, 52, cloth = 0xFFF3D6) }
private fun Stage.chef(x: N, face: Face, near: Arm? = null, far: Arm? = null, turn: N = .3, look: N = 0, dir: Int = 1) = person(Cast.adam.copy(apron = 0xFFFFFF), x, 206, dir = dir, s = 1.55, turn = turn, face = face, near = near, far = far, shadow = false, look = look)
fun pk_food() = listOf(
    scene("Adam is hungry. \"I can make lunch!\" he says.", 6, { kitchen() }) {
        val idea = t > 2.8
        val j = person(Cast.adam.copy(apron = 0xFFFFFF), 150, 194, s = 1.6, turn = .1, face = if (idea) Face.TALK else Face.SAD, near = reach(142, 138), far = if (idea) arm(125, 20) else reach(158, 138), tilt = if (idea) 0 else wob(1, 4))
        if (!idea) { bubble(236, 74, 40, 32, spot(j.head.x + 22, j.head.y), pop(.3), think = true) { sandwich(0, 6, 1.3) }; for (i in 0..2) { val f = (t * 1.2f + i / 3f) % 1f; arc(150, 146, 14 + f * 14, 9 + f * 9, 20, 140, 2, 0xF08A24, 1 - f) } }
        else { sparkles(150, 70, 60, 34, 7); at(228, 60, pop(2.8)) { glow(0, 0, 34, 0xFFE36B, .8); circ(0, -4, 13, 0xFFE36B); box(-6, 8, 12, 8, 0x9AA8B5, 2) } }
    },
    scene("\"Have we got any bread?\" \"Yes, there is some bread.\"", 6, { kitchen() }) {
        val yes = t > 2.8; val a = chef(94, if (yes) Face.HAPPY else Face.TALK, far = arm(60 + wob(1, 6), 20), near = arm(20, 60))
        val m = person(Cast.mum, 250, 196, dir = -1, s = 1.2, turn = .4, face = if (yes) Face.TALK else Face.SMILE, far = if (yes) reach(212, 136) else arm(20, 40), shadow = false); lunchTable()
        if (!yes) bubble(150, 58, 42, 26, spot(a.mouth.x + 10, a.mouth.y - 12), pop(.3)) { bread(-10, 9, .85); write("?", 28, 7, 15, 0xE5484D, 3) }
        else { bread(180, 158, 1.3 * pop(2.8)); sparkles(180, 142, 40, 18, 6); yes(180, 100, 18, pop(3.4)) }
    },
    scene("\"Have we got any cheese?\" \"No, we haven't got any.\"", 6, { kitchen() }) {
        val no = t > 2.8; val a = chef(94, if (no) Face.SAD else Face.TALK, far = arm(60 + wob(1, 6), 20), near = arm(20, 60))
        val o = go(1.6, 2.4); box(268, 40, 46, 108, 0xCFE6F2, 5); for (i in 0..2) line(272, 66 + i * 26, 310, 66 + i * 26, 2, 0x9FC0D2); box(268, 40, 46 * (1 - o) + 3, 108, 0xEEF3F7, 4)
        person(Cast.mum, 232, 196, dir = if (t in 1.4f..2.8f) 1 else -1, s = 1.2, turn = .4, face = if (no) Face.TALK else Face.SMILE, near = if (no) arm(-55, -60) else null, far = if (no) arm(55, 60) else if (t > 1.4) reach(264, 110) else null, tilt = if (no) wob(1.2, 7) else 0, shadow = false); lunchTable(); bread(176, 158, 1.1)
        if (t < 2.8) bubble(150, 58, 42, 26, spot(a.mouth.x + 10, a.mouth.y - 12), pop(.3)) { cheese(-10, 8, 1); write("?", 26, 7, 15, 0xE5484D, 3) } else bubble(158, 54, 36, 24, spot(212, 98), pop(2.8)) { cheese(0, 8, 1.1); no(0, 0, 17, pop(3.2)) }
    },
    scene("Adam looks around. There are some bananas and some honey.", 6.5, { kitchen() }) {
        val a = t > 2; val b = t > 3.6
        chef(82, if (a) Face.HAPPY else Face.THINK, look = wob(.6, 3), far = if (a) arm(75, 0) else reach(100, 126), dir = if (t < 1) -1 else 1); lunchTable(); bread(142, 158, 1)
        bananas(204, 146, 1.6 + .3 * bump(2, 2.8)); honey(262, 158, 1.4 + .3 * bump(3.6, 4.4)); if (a) { sparkles(204, 140, 28, 20, 5); at(204, 92 - hop(1.4, 5), pop(2)) { svg("M0 14L-9 2L-3 2L-3 -12L3 -12L3 2L9 2Z", 0xFFC22E) } }; if (b) { sparkles(262, 140, 24, 20, 5); at(262, 92 - hop(1.4, 5), pop(3.6)) { svg("M0 14L-9 2L-3 2L-3 -12L3 -12L3 2L9 2Z", 0xFFC22E) } }
    },
    scene("He cuts the bananas and puts honey on the bread.", 7.5, { kitchen() }) {
        val cut = t < 3.4f; val c = hop(1.8, 14)
        chef(150, Face.HAPPY, turn = .05, near = reach(if (cut) 128 else 134, 156), far = reach(if (cut) 176 else 182 + wob(.7, 9), if (cut) 140 - c else 126)); lunchTable()
        box(80, 154, 116, 6, 0xD9A66E, 2)
        val n = if (cut) (t * 1.8f).toInt().coerceAtMost(6) else 6
        if (cut) { at(122, 148, 1, 0) { box(-28 , -6, 60 - n * 7, 11, 0xFFD93B, 5) }; at(176, 140 - c, 1, 0) { box(-22, 2, 20, 7, 0xC5CFDA, 1); box(-3, 1, 12, 5, 0x5A4A3E, 2) } }
        for (i in 0 until n) { if (cut) { oval(98 + i * 15f + 60 * 0, 157, 6, 3, 0xFFF0B0); arc(98 + i * 15f, 157, 6, 3, 0, 360, 1, 0xE8C85A) } }
        at(238, 158, 1, 0, sy = .5) { slice(0, 0, 2) }
        if (!cut) { for (i in 0..5) { val g = go(3.4 + i * .15, 3.9 + i * .15); oval(mix(98 + i * 15, 220 + (i % 3) * 17, g), mix(157, 150 + (i / 3) * 9, g) - 40 * g * (1 - g), 6, 3, 0xFFF0B0); arc(mix(98 + i * 15, 220 + (i % 3) * 17, g), mix(157, 150 + (i / 3) * 9, g) - 40 * g * (1 - g), 6, 3, 0, 360, 1, 0xE8C85A) }
            if (t > 4.6) { val hx = 236 + wob(.7, 12); at(hx - 14, 104, 1, 118) { honey(0, 0, 1.1) }; line(hx + 4, 108, hx + 4, 150, 3, 0xF5A623); for (i in 0..4) if (t > 4.8f + i * .3f) line(216 + i * 9, 148, 222 + i * 8, 164, 3, 0xF5A623, .9) } } else honey(280, 158, 1.2)
        bananas(48, 148, 1.1)
    },
    scene("\"Would you like some?\" Mum takes a bite. \"It is delicious!\"", 7, { kitchen() }) {
        val g = go(.8, 1.8); val b = bump(2.4, 3.8); val eat = t > 3.6; val h = between(spot(mix(140, 184, g), 138), spot(208, 106), if (t < 2.4) 0 else if (t < 3.1) go(2.4, 3) else 1 - go(3.4, 4))
        chef(100, if (eat) Face.LAUGH else Face.TALK, far = if (g < 1 || t < 2) reach(h.x - 8, h.y + 4) else arm(if (eat) 130 else 40, 20), near = if (eat) arm(-120, -10) else arm(20, 60))
        person(Cast.mum, 230, 200, dir = -1, s = 1.25, turn = .4, face = if (b > .7) Face.OPEN else if (eat && t < 5) Face.CHEW else Face.HAPPY, far = if (t > 1.8) reach(h) else arm(30, 40), near = if (t > 5) arm(-50, -90) else null, shadow = false); lunchTable()
        sandwich(h.x - 2, h.y, 1); plate(150, 158, 1); if (eat) { hearts(230, 60, 5, from = 3.6); sparkles(222, 90, 40, 30, 5) }
    },
)

private fun Stage.woods() { daySky(); cloud(60, 24); cloud(250, 30); hills(104, 0x9ED68B); grass(136); tree(20, 148, .8); tree(304, 150, .9) }
private fun Stage.kids(x1: N, x2: N, y: N, face: Face = Face.HAPPY, legs: Legs = Legs.STAND, s: N = 1.3, map: Boolean = true) {
    val n = person(Cast.nina, x1, y, s = s, turn = .6, legs = legs, face = face, far = if (map) arm(66, 40) else null, near = if (map) arm(50, 50) else null); if (map) map(n.far.x + 3, n.far.y - 6, .62 * s.toFloat() / 1.3f)
    person(Cast.ravi, x2, y, s = s, turn = .6, legs = legs, face = face)
}
fun pk_directions() = listOf(
    scene("Nina and Ravi find an old map in a book.", 6, { living(0xEFE0C6); for (j in 0..2) { box(188, 34 + j * 38, 126, 5, 0x9A6A42); for (i in 0..12) if ((i + j) % 6 != 5) box(192 + i * 9, 34 + j * 38 - 22 - (i % 3) * 3, 8, 22 + (i % 3) * 3, FUN[(i * 2 + j) % 6], 1) } }) {
        val p = go(1.6, 2.8)
        person(Cast.nina, 98, 206, s = 1.45, turn = .4, face = if (p > 0) Face.WOW else Face.SMILE, far = reach(136, 156), near = reach(108, 158), shadow = false); person(Cast.ravi, 222, 206, dir = -1, s = 1.45, turn = .4, face = if (p > 0) Face.WOW else Face.SMILE, far = reach(186, 156), near = reach(212, 158), shadow = false)
        table(160, 212, 220, 44); openBook(160, 160, 2, 0, 0x7A5136); if (p > 0) { glow(160, 100, 60 * p, 0xFFE9A8, .7); map(160, mix(156, 88, p), .5 + .9 * p, wob(.5, 4)); if (p >= 1) sparkles(160, 88, 56, 34, 7) }
    },
    scene("\"Go over the bridge,\" reads Nina. They walk over the bridge.", 7, { woods(); svg("M0 200L0 158C40 156 70 156 86 164L96 200ZM320 200L320 158C280 156 250 156 234 164L224 200Z", 0x86C96B); svg("M86 164L234 164L224 200L96 200Z", 0x4FB3D9) }) {
        waves(176, 2, a = .6, gap = 12)
        fun deck(x: Float): Float { val u = ((x - 80) / 160).coerceIn(0f, 1f); return 164 - 30 * 4 * u * (1 - u) }
        svg("M76 166C120 124 200 124 244 166L238 176C196 138 124 138 82 176Z", 0xB07E4C)
        val p = lin(.2, 6); val n = mix(6, 250, p); val r = n - 42
        val l = if (p < 1) Legs.WALK else Legs.STAND
        person(Cast.ravi, r, deck(r) + 4, s = 1.05, turn = .7, legs = l, face = Face.HAPPY); val j = person(Cast.nina, n, deck(n) + 4, s = 1.05, turn = .7, legs = l, face = Face.TALK, far = arm(66, 40), near = arm(50, 50)); map(j.far.x + 3, j.far.y - 5, .5)
        for (i in 0..8) { val u = i / 8f; val x = 80 + u * 160; val y = 170 - 30 * 4 * u * (1 - u); line(x, y, x, y - 20, 3, 0x8A5A34) }; svg("M80 150C124 108 196 108 240 150", 0x9A6A42, 3.6)
    },
    scene("\"Turn left at the big tree. Don't run!\"", 6, { woods(); tree(186, 176, 1.9, 0x3F9650); svg("M0 184L320 178L320 200L0 200Z", 0xEBD9A8) }) {
        val p = lin(0, 3); kids(mix(40, 102, p), mix(-2, 56, p), 192, Face.TALK, if (p < 1) Legs.WALK else Legs.STAND)
        at(256, 70, pop(1.2)) { box(-2, 0, 5, 100, 0x8A5A34); box(-34, -24, 70, 36, 0xFFC83D, 4); svg("M24 -6L-12 -6M-12 -6L0 -17M-12 -6L0 5", 0x33222A, 6) }
        if (t > 3) at(62, 52, pop(3)) { circ(0, 0, 29, 0xFFFFFF); clip(-26, -26, 52, 52) { person(Cast.ravi, -4, 24, s = .62, turn = .8, legs = Legs.RUN, step = t * 1.6f, face = Face.HAPPY, shadow = false) }; arc(0, 0, 27, 27, 0, 360, 5, 0xE5383B); line(-19, -19, 19, 19, 5, 0xE5383B) }
    },
    scene("They turn left. There is a box under the tree.", 6, { woods(); tree(92, 180, 1.9, 0x3F9650); svg("M0 184L320 178L320 200L0 200Z", 0xEBD9A8) }) {
        chest(96, 188, 1.35); if (t > 2.6) { sparkles(96, 168, 40, 24, 7); burst(96, 170, 44, lin(2.6, 3.4), 0xFFC22E, 12) }
        at(296, 100) { box(-2, 0, 4, 80, 0x8A5A34); box(-20, -16, 40, 24, 0xFFC83D, 3); svg("M12 -4L-10 -4M-10 -4L-3 -11M-10 -4L-3 3", 0x33222A, 4) }
        val p = lin(0, 2.8); val x = mix(330, 186, p); val l = if (p < 1) Legs.WALK else Legs.STAND; val f = if (t > 2.4) Face.WOW else Face.HAPPY
        val j = person(Cast.nina, x, 194, dir = -1, s = 1.3, turn = .7, legs = l, face = f, far = if (p >= 1) arm(75, 0) else arm(66, 40), look = 1); if (p < 1) map(j.far.x - 3, j.far.y - 6, .62) else map(j.near.x + 5, j.near.y + 4, .55, 20)
        person(Cast.ravi, x + 52, 194, dir = -1, s = 1.3, turn = .7, legs = l, face = f, look = 1)
    },
    scene("\"Open it!\" says Ravi. There are two medals inside.", 6.5, { woods(); tree(160, 172, 1.9, 0x3F9650); svg("M0 184L320 178L320 200L0 200Z", 0xEBD9A8) }) {
        val o = go(1.6, 2.4); val u = go(2.4, 3.4)
        person(Cast.nina, 84, 194, s = 1.4, turn = .7, face = if (o > .5) Face.WOW else Face.SMILE, far = if (o < 1) reach(134, 150 - 14 * o) else arm(90, 10), look = 1); val r = person(Cast.ravi, 238, 194, dir = -1, s = 1.4, turn = .7, face = if (o < .3) Face.TALK else Face.LAUGH, far = arm(75 + wob(1, 6), 10), look = 1)
        chest(162, 192, 1.6, o); if (u > 0) for (i in 0..1) { val x = 162 + (i * 2 - 1) * 24 * u; medal(x, mix(164, 92, u) + wob(.7, 3, i * .4), 1.6 * u + .3, n = "") ; star(x, mix(164, 92, u) + wob(.7, 3, i * .4) + 6, 5, 0xB57A12) }; if (u >= 1) sparkles(162, 94, 56, 34, 9)
    },
    scene("\"Well done, children!\" Tok Wan laughs. It is his game!", 6.5, { woods(); tree(160, 172, 1.9, 0x3F9650); svg("M0 184L320 178L320 200L0 200Z", 0xEBD9A8); chest(268, 192, 1.1, 1f) }) {
        val p = go(.2, 1.6)
        person(Cast.tokWan, mix(160, 212, p), 188, dir = -1, s = 1.25, turn = .4, face = Face.LAUGH, near = reach(214, 128), far = arm(110 + wob(1.4, 14), 20), lean = wob(2, 2)); if (p < 1) box(148, 90, 22, 84, 0x9A6A42, 6)
        for ((i, w) in listOf(Cast.ravi, Cast.nina).withIndex()) { val x = 62 + i * 66; val y = 194 - hop(1.5, 9, i * .4); person(w, x, y, s = 1.35, turn = .15, face = Face.LAUGH, near = arm(-140, 0), far = arm(140, 0)); line(x - 8, y - 48, x, y - 34, 3, 0x3F87D9); line(x + 8, y - 48, x, y - 34, 3, 0x3F87D9); medal(x, y - 30, 1, n = ""); star(x, y - 26, 3.4, 0xB57A12) }
        confetti(1.6)
    },
)

private fun Stage.ninaHouse() { daySky(); cloud(70, 26); hills(112, 0xA8DC92); grass(146); box(120, 54, 210, 104, 0xF6C9A0, 2); svg("M100 60L136 14L330 14L330 60Z", 0x9B62C4); svg("M112 45L330 45M124 30L330 30", 0x7F4AA8, 1.6); for (x in listOf(136, 270)) { box(x, 80, 36, 34, 0xFFFFFF, 2); box(x + 3, 83, 30, 28, 0x6E8AA5); line(x + 18, 83, x + 18, 111, 2, 0xFFFFFF); line(x + 3, 97, x + 33, 97, 2, 0xFFFFFF) }; box(194, 72, 52, 86, 0xFFFFFF, 2); box(198, 76, 44, 82, 0x3F9E8F, 1); box(204, 84, 32, 28, 0x57B5A6, 1); box(204, 118, 32, 32, 0x57B5A6, 1); circ(236, 118, 2.4, 0xFFD23F); svg("M150 200L198 158L242 158L276 200Z", 0xEBD9A8) }
private fun Stage.museum() { room(0xF0E6D2, 0xC9B79C); for (x in listOf(8, 288)) { box(x, 10, 24, 136, 0xFFFBF0); box(x - 4, 6, 32, 8, 0xE0D3B8, 2); box(x - 4, 138, 32, 8, 0xE0D3B8, 2); for (i in 0..2) line(x + 6 + i * 6, 18, x + 6 + i * 6, 134, 1.4, 0xE0D3B8) } }
fun pk_yesterday() = listOf(
    scene("On Saturday, Mei Ling was at Nina's door. Knock, knock!", 6, { ninaHouse() }) {
        val k = t > 2; val c = (t * 1.5f) % 1f; val h = if (k && t % 2.6f < 1.5f) kotlin.math.sin(c * 3.14f) else 0f
        comes(Cast.meiLing, -20, 180, 186, 0, 2, 1.25) { person(Cast.meiLing, 180, 186, s = 1.25, turn = .75, face = Face.HAPPY, far = reach(200 + 4 * h, 132), look = 1) }
        if (h > .5) { burst(206, 128, 24, c, 0xFFC22E); write("KNOCK!", 220 - (if ((t * 1.5f).toInt() % 2 == 0) 70 else 0), 62, 12, 0xFFFFFF, 3) }; at(46, 44) { box(-28, -20, 56, 42, 0xFFFFFF, 5); box(-28, -20, 56, 13, 0x9B62C4, 5); write("SAT", 0, 15, 15, 0x33222A, 3.4) }
    },
    scene("There was no answer. The house was quiet.", 6, { ninaHouse() }) {
        val away = go(4, 6)
        person(Cast.meiLing, 180 - 40 * away, 186, s = 1.25, turn = if (t < 4) .3 else .6, dir = if (t < 4) 1 else -1, legs = if (t in 4f..6f) Legs.WALK else Legs.STAND, face = if (t < 1.6) Face.THINK else Face.SAD, near = arm(-55, -60), far = arm(55, 60), tilt = 6)
        bubble(118, 60, 34, 25, spot(168, 110), pop(1), think = true) { write("...?", 6, 8, 16, 0x5B6BB5, 3) }
        for (i in 0..1) { val f = (t * .12f + i * .5f) % 1f; at(f * 340 - 10, 176 + wob(.5, 6, f), .9, t * 90) { svg("M-4 0C-2 -4 3 -3 5 0C3 3 -2 3 -4 0Z", 0xE59A4E) } }
    },
    scene("On Monday they were at school. \"Where were you on Saturday?\"", 6, { schoolFront(); at(46, 34) { box(-28, -20, 56, 42, 0xFFFFFF, 5); box(-28, -20, 56, 13, 0xE5484D, 5); write("MON", 0, 15, 15, 0x33222A, 3.4) } }) {
        val a = person(Cast.uniform(Cast.meiLing), 108, 192, s = 1.45, turn = .6, face = Face.TALK, far = arm(70 + wob(1, 8), 20)); person(Cast.uniform(Cast.nina), 222, 192, dir = -1, s = 1.45, turn = .5, face = Face.SMILE)
        bubble(170, 52, 56, 34, spot(a.mouth.x + 6, a.mouth.y - 8), pop(.5)) { at(-20, 24, .3) { box(-60, -80, 120, 80, 0xF6C9A0); svg("M-72 -78L-48 -120L48 -120L72 -78Z", 0x9B62C4); box(-16, -50, 32, 50, 0x3F9E8F) }; write("SAT", 26, -6, 11, 0x9B62C4, 2.4); write("?", 26, 18, 18, 0xE5484D, 3.6) }
    },
    scene("\"I was at the museum with Ayah,\" said Nina.", 6, { daySky(); cloud(60, 24); box(0, 156, 320, 44, 0xD9D3C6); box(60, 66, 230, 92, 0xF6EEDD); poly(0xE6D9BD, 46, 68, 175, 18, 304, 68); poly(0xF6EEDD, 82, 62, 175, 27, 268, 62); for (i in 0..5) box(72 + i * 39, 70, 15, 82, 0xFFFFFF, 2); box(50, 150, 250, 8, 0xE6D9BD); box(156, 92, 38, 60, 0x7E5636, 2); write("MUSEUM", 175, 56, 12, 0x7E5636, 2.6) }) {
        val p = lin(0, 4); val l = if (p < 1) Legs.WALK else Legs.STAND; val x = mix(-10, 142, p); val h = spot(x + 23, 146)
        person(Cast.ayah, x + 44, 188, s = 1.2, turn = .5, legs = l, face = Face.HAPPY, near = reach(h)); person(Cast.nina, x, 192, s = 1.25, turn = .5, legs = l, face = Face.LAUGH, far = reach(h), near = if (p >= 1) arm(-130 + wob(1.4, 12), 0) else null)
    },
    scene("\"There was a big dinosaur! I was so excited.\"", 6, { museum(); box(120, 176, 190, 14, 0x9A7A56, 3) }) {
        dinosaur(212, 178, 1.35, .5f + wob(.35, .5)); glow(230, 90, 100, 0xFFF1C0, .25)
        person(Cast.nina, 58, 194 - hop(1.8, 14), s = 1.3, turn = .5, face = Face.LAUGH, near = arm(-140, 0), far = arm(140, 0), look = 1); person(Cast.ayah, 22, 186, s = 1.05, turn = .6, face = Face.WOW, look = 1); if (t > 1) write("WOW!", 66, 66, 15, 0xE5484D, 3.4)
    },
    scene("\"And at night I was very tired!\"", 6, { bedroom(true); bed(190, 192, 1.7) }) {
        val p = lin(0, 2.4); val f = go(2.4, 3)
        if (f <= 0) person(Cast.nina, mix(-10, 112, p), 190, s = 1.4, turn = .6, legs = Legs.WALK, step = p * 2.4f, lean = 12, face = Face.OPEN, far = reach(mix(-10, 112, p) + 10, 136), tilt = 8)
        else at(mix(112, 136, f), mix(190, 133, f), 1, mix(0, -78, f)) { person(Cast.nina, 0, 62 * f, s = 1.4, turn = .2, face = Face.SLEEP, shadow = false) }
        quilt(190, 192, 1.7, 0xFF9AB5, 7 * f); if (f >= 1) zzz(150, 102, 0xFFFFFF); star(130, 24, 5); star(290, 80, 4)
    },
)
