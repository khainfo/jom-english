package com.jomenglish.app.ui.story

private val KARATE = Cast.ravi.copy(top = 0xFFFFFF, bottom = 0xF1F4FA, wear = Wear.TROUSERS, longSleeve = true, shoes = Cast.ravi.skin)
private fun Stage.belt(x: N, y: N, s: N) = at(x, y, s) { box(-9, -2, 18, 4, 0xF08A24, 1); line(1, 1, -3, 10, 2.6, 0xF08A24); line(1, 1, 5, 9, 2.6, 0xF08A24) }

fun pk_myweek() = listOf(
    scene("Ravi has a very busy week.", 6.5, { living(0xDDEBF7) }) {
        person(Cast.ravi, 160, 196, s = 1.55, turn = 0, face = if (t < 3) Face.WOW else Face.HAPPY, near = arm(-70 - wob(1, 12), -40), far = arm(70 + wob(1, 12), 40), look = wob(.5, 3))
        for (i in 0..4) { val g = go(.3 + i * .5, .9 + i * .5); val a = (-164 + i * 37) * .01745f; at(160 + kotlin.math.cos(a) * 112 * g, 146 + kotlin.math.sin(a) * 108 * g + wob(.6, 3, i * .2), g) {
            circ(0, 0, 25, 0xFFFFFF); arc(0, 0, 25, 25, 0, 360, 3, FUN[i])
            when (i) { 0 -> { person(KARATE, -2, 19, s = .52, turn = .7, face = Face.CALM, farFoot = arm(85, 0), shadow = false); belt(-2, 8, .5) }; 1 -> guitar(-4, 3, .72); 2 -> { chessman(-7, 14, 1.7, 0xD9A66E); chessman(9, 14, 1.7, 0x5A3A2A, true) }; 3 -> { openBook(0, 6, 1); pencil(12, -5, .9, 30) }; else -> { box(-17, -15, 34, 31, 0xF4F6FB, 3); box(-17, -15, 34, 9, 0xE5484D, 3); for (k in 0..6) circ(-11 + (k % 4) * 7.3, 0 + (k / 4) * 8, 2.2, FUN[k % 6]) } }
        } }
    },
    scene("He has karate on Monday and Wednesday.", 6, { room(0xF6E7CF, 0xD6B27C); box(0, 150, 320, 50, 0x7FB59A); for (i in 0..4) line(i * 80, 150, i * 100 - 40, 200, 1.6, 0x69A085); box(196, 26, 100, 70, 0xFFFDF4, 2); circ(246, 61, 22, 0xE5484D) }) {
        val c = t % 3f; val kick = c in 1.7f..2.3f; val p1 = c in .3f..0.7f; val p2 = c in .9f..1.3f; val x = 150f
        person(KARATE, x, 194, s = 1.65, turn = .8, legs = if (kick) Legs.STAND else Legs.APART, face = if (kick || p1 || p2) Face.TALK else Face.CALM, near = if (p1) arm(92, 0) else arm(40, 110), far = if (p2) arm(92, 0) else arm(60, 80), farFoot = if (kick) arm(96, 0) else null, lean = if (kick) -16 else 4).let { belt(it.hip.x, it.hip.y - 3, 1.5) }
        if (p1 || p2) burst(202, 124, 16, (c % .6f), 0xFFC22E); if (kick) { burst(204, 156, 24, (c - 1.7f) / .6f, 0xE5484D); write("HA!", 236, 128, 15, 0xE5484D, 3.4) }
        dayCard("MON", 0xE5484D); at(48, 104, pop(1)) { dayCard("WED", 0xE5B21E, 0, 0) }
    },
    scene("On Tuesday he has to practise the guitar.", 6, { bedroom(wall = 0xDDEBF7); box(60, 150, 200, 10, 0xE59A4E, 5, .4) }) {
        chair(160, 192, 1.35, 0x9A6A42); val st = wob(2.2, 7)
        val r = person(Cast.ravi, 160, 192, s = 1.6, turn = .2, seat = 21, legs = Legs.SIT, nearFoot = reach(150, 190), farFoot = reach(172, 190), face = if (t % 4 < 2.6) Face.THINK else Face.HAPPY, far = reach(198, 122), near = reach(152 + st * .2, 136 + st), look = 1, shadow = false)
        guitar(164, 138, 1.3, -20); circ(150 + st * .2, 138 + st, 5.6, Cast.ravi.skin); line(r.far.x, r.far.y, r.far.x - 1, r.far.y + 3, 9, Cast.ravi.skin)
        music(236, 100, 6, 50); box(20, 170, 4, 24, 0x5A5A6C); poly(0x5A5A6C, 4, 194, 22, 180, 40, 194); box(2, 132, 40, 32, 0xFFFFFF, 1); for (i in 0..3) line(7, 138 + i * 6, 37, 138 + i * 6, 1, 0x5A5A6C)
        dayCard("TUE", 0xF08A24)
    },
    scene("On Thursday he always plays chess with his grandpa.", 6.5, { living(0xDDEBF7) }) {
        val m = go(1, 2); val m2 = go(3, 4); val think = t % 4 < 2
        person(Cast.ravi, 84, 204, s = 1.6, turn = .6, face = if (m2 > 0) Face.THINK else Face.HAPPY, look = 1, far = if (t < 2.4) reach(mix(130, 154, m), 146 - 14 * bump(1, 2)) else arm(40, 110), shadow = false)
        person(Cast.grandpa, 244, 204, dir = -1, s = 1.25, turn = .5, face = if (m2 > 0) Face.LAUGH else Face.THINK, look = 1, far = if (m2 > 0) reach(mix(202, 182, m2), 146 - 14 * bump(3, 4)) else arm(30, 120), shadow = false)
        table(164, 212, 180, 46, 0x9A6A42); chess(164, 170, 2.2); for (i in 0..2) { chessman(122 + i * 5, 169 - i * 7, 1.35, 0xFFFFFF, i == 1); chessman(206 - i * 5, 169 - i * 7, 1.35, 0x3A2A28, i == 1) }
        chessman(mix(136, 156, m), 164 - 20 * bump(1, 2), 1.45, 0xFFFFFF); chessman(mix(196, 178, m2), 164 - 20 * bump(3, 4), 1.45, 0x3A2A28);
        dayCard("THU", 0x57B368)
    },
    scene("On Friday he has to finish his homework.", 6.5, { bedroom(wall = 0xDDEBF7) }) {
        val p = lin(.4, 4.4); val done = p >= 1
        person(Cast.ravi, 160, 206, s = 1.65, turn = .1, face = if (done) Face.LAUGH else Face.THINK, far = if (done) arm(150, 0) else reach(184 + wob(2, 4), 154), near = if (done) arm(-150, 0) else reach(134, 158), shadow = false, tilt = if (done) 0 else 4)
        desk(166, 214, 230, 48); box(136, 156, 58, 9, 0xFFFFFF, 1); for (i in 0..4) if (p > i / 5f) line(140 + i * 10, 158, 147 + i * 10, 163, 1.2, 0x3F6FC2)
        if (!done) pencil(186 + wob(2, 4), 146, 1.2, 35); for (i in 0..2) box(234, 160 - i * 8, 38, 8, FUN[i * 2], 1); box(82, 146, 18, 20, 0x3F9E8F, 2); pencil(88, 144, .9, -8); pencil(95, 143, .9, 8, 0x3F87D9)
        if (done) { at(246, 92, pop(4.4)) { circ(0, 0, 20, 0x57B368); svg("M-9 0L-3 7L9 -8", 0xFFFFFF, 5) }; sparkles(160, 110, 80, 40, 8) }; dayCard("FRI", 0x3F87D9)
    },
    scene("\"What do you do on Sunday?\" asks Adam. \"Nothing! I love Sundays.\"", 7, { daySky(); cloud(180, 24); hills(112, 0xA8DC92); grass(144); tree(128, 178, 1.5); tree(302, 178, 1.5) }) {
        sun(222, 40, 14); val sw = wob(.4, 5)
        at(216, 100, 1, sw * .5f) { svg("M-84 0C-50 50 50 50 84 -2C54 80 -54 80 -84 0Z", 0xD8604B); at(20, 32, 1, 74) { person(Cast.ravi, 0, 62, s = 1.3, turn = .1, rot = 0, face = if (t < 3) Face.HAPPY else if (t < 5.4) Face.TALK else Face.HAPPY, near = arm(-150, -90), far = arm(150, 90), shadow = false) }; svg("M-84 0C-54 52 54 52 84 -2C56 84 -56 84 -84 0Z", 0xE98A6B); svg("M-62 20C-34 56 34 56 62 19", 0xFFF1CF, 3) }
        val a = person(Cast.adam, 56, 194, s = 1.5, turn = .6, face = if (t < 2.8) Face.TALK else Face.SMILE, far = arm(80 + wob(1, 6), 20)); if (t < 2.8) bubble(74, 66, 28, 20, spot(a.mouth.x + 4, a.mouth.y - 22), pop(.6)) { write("?", 0, 9, 19, 0xE5484D, 4) }
        if (t > 3) hearts(200, 90, 4, from = 3); dayCard("SUN", 0xE5484D, 44, 34)
    },
)

private val BOY = Look(KID, 0xE8B088, 0x2B2130, Hair.NEAT, 0xF7F5EC, 0x4C7A5A, Wear.SHORTS, 0x8A5A36, hat = Hat.SONGKOK)
private val FRIEND = Look(KID, 0xC98F62, 0x2B2130, Hair.SPIKY, 0xC24B42, 0x5B4636, Wear.SHORTS, 0x8A5A36)
/** Long ago: the picture turns a little brown, with soft corners. */
private fun Stage.longAgo() { box(0, 0, 320, 200, 0xC98B3C, 0, .17); svg("M0 0L320 0L320 200L0 200ZM8 8L8 192L312 192L312 8Z", 0xFFF4DC, a = .55) }
private fun Stage.nowRoom() { living(0xEDE3CB); sofa(236, 178, 0x4FA3A5, 1.3) }
private fun Stage.oldField() { daySky(); cloud(60, 28); cloud(210, 20, .8); hills(110, 0xB9DDA0); grass(142, 0x92CC74) }

fun pk_past1() = listOf(
    scene("\"What was it like when you were a boy?\" asks Nina.", 6.5, { nowRoom() }) {
        val n = person(Cast.nina, 76, 194, s = 1.45, turn = .6, face = if (t % 1.8 < 1.3) Face.TALK else Face.SMILE, far = arm(75 + wob(1, 7), 30)); person(Cast.tokWan, 238, 194, dir = -1, s = 1.25, turn = .45, seat = 34, legs = Legs.SIT, nearFoot = reach(222, 194), farFoot = reach(210, 194), face = Face.SMILE, shadow = false)
        bubble(146, 56, 48, 42, spot(n.mouth.x + 6, n.mouth.y - 10), pop(.7), think = true) { clip(-46, -40, 92, 78) { person(BOY, -8, 34, s = .95, turn = .1, face = Face.HAPPY, far = wave(), shadow = false) }; write("?", 28, 10, 22, 0xE5484D, 4) }
    },
    scene("\"We didn't have television or phones,\" says Tok Wan.", 6.5, { nowRoom() }) {
        val w = person(Cast.tokWan, 238, 194, dir = -1, s = 1.25, turn = .4, seat = 34, legs = Legs.SIT, nearFoot = reach(222, 194), farFoot = reach(210, 194), face = if (t % 1.8 < 1.3) Face.TALK else Face.SMILE, far = arm(60 + wob(.8, 8), 50), tilt = wob(1, 5), shadow = false); person(Cast.nina, 60, 194, s = 1.45, turn = .6, face = if (t > 3) Face.WOW else Face.SMILE)
        bubble(130, 58, 60, 40, spot(w.mouth.x - 8, w.mouth.y - 14), pop(.4)) { tv(-24, 26, .72); no(-24, 6, 18, pop(1.6)); phone(30, 4, 2.2); no(30, 4, 18, pop(2.8)) }
    },
    scene("\"I walked to school every day. It took one hour.\"", 7, { daySky(); cloud(70, 26); hills(110, 0xB9DDA0); grass(140, 0x92CC74); svg("M0 172L320 166L320 200L0 200Z", 0xE6CF9C) }) {
        val p = lin(0, 6); val d = p * 520
        for (i in 0..8) { val x = i * 84 - d * .8f + 20; if (x in -60f..380f) if (i % 3 == 1) stiltHouse(x, 158, .55) else palm(x, 160, .7, (i % 3 - 1) * 8) }
        val sx = 700 - d; if (sx < 420) { box(sx - 46, 100, 100, 62, 0xD9A46A, 1); svg("M${sx - 58} 104L${sx - 40} 78L${sx + 48} 78L${sx + 66} 104Z", 0x9A6A42); box(sx - 8, 126, 22, 36, 0x7E5636, 1); box(sx - 36, 108, 74, 13, 0xFFF6DC, 1); write("SCHOOL", sx + 1, 118, 7.5, 0x7E5636, 1.6) }
        person(BOY, 120, 194, s = 1.45, turn = .75, legs = if (p < 1) Legs.WALK else Legs.STAND, step = p * 9, face = if (p < 1) Face.SMILE else Face.LAUGH, near = if (p < 1) null else arm(150, 0)).let { schoolBag(it.hip.x - 16, it.hip.y - 14, .7, 0x9A6A42) }; if (p < 1) dust(104, 194)
        at(270, 44) { circ(0, 0, 27, 0x7E5636); circ(0, 0, 23, 0xFFFDF4); pie(0, 0, 21, 21, -90, 360 * p, 0xF2B84B, .55); for (i in 0..11) at(0, 0, 1, i * 30) { line(0, -20, 0, -17, 1.6, 0x33222A) }; at(0, 0, 1, p * 360) { line(0, 0, 0, -17, 2.2, 0x33222A) }; at(0, 0, 1, 180 + p * 30) { line(0, 0, 0, -11, 3, 0x33222A) }; circ(0, 0, 2.4, 0xE5484D) }; longAgo()
    },
    scene("\"I wrote letters to my friends in the city.\"", 7, { room(0xD9B07C, 0xA9744A); for (i in 0..9) line(i * 36, 0, i * 36, 146, 1.2, 0xBE935F); window(210, 24, 84, 66) }) {
        val w = t < 3.4f; val f = lin(3.4, 5.8)
        for (i in 0..3) box(222 + i * 17, 72 - (i % 2) * 14, 14, 18 + (i % 2) * 14, listOf(0xF4B183, 0x9CC6E8, 0xF7D77E, 0xB9A3DC)[i])
        person(BOY, 118, 206, s = 1.6, turn = .25, face = if (w) Face.SMILE else Face.HAPPY, look = if (w) 0 else 1, far = if (w) reach(144 + wob(2, 5), 154) else arm(120 + wob(1.4, 10), 10), near = reach(98, 158), shadow = false)
        table(120, 212, 200, 46, 0x8A5A34); box(84, 160, 54, 8, 0xFFFDF4, 1); for (i in 0..4) if (t > .3 + i * .55) line(90 + i * 8, 162, 95 + i * 8, 166, 1.2, 0x3F6FC2); if (w) pencil(146 + wob(2, 5), 146, 1.1, 30, 0x5A5A6C)
        if (!w) { val x = mix(140, 262, f); val y = mix(140, 58, f) - 40 * f * (1 - f); at(x, y, mix(1.5, .45, f), wob(1, 8)) { letter(0, 0, 1) }; if (f < 1) for (i in 1..4) circ(x - i * 9, y + i * 6, 1.6, 0xFFFFFF, 1 - i * .2) else heart(262, 40, 1.4 * pop(5.8)) }; letter(56, 156, 1, -8); longAgo()
    },
    scene("\"After school, we made kites and flew them.\"", 7.5, { oldField(); stiltHouse(286, 150, .7) }) {
        val m = t < 3f
        if (m) {
            person(BOY, 108, 186, s = 1.4, turn = .7, legs = Legs.KNEEL, face = Face.HAPPY, lean = 16, far = reach(144, 166 + wob(2, 3)), near = reach(136, 172)); person(FRIEND, 218, 186, dir = -1, s = 1.4, turn = .7, legs = Legs.KNEEL, face = Face.HAPPY, lean = 16, far = reach(182, 166 - wob(2, 3)), near = reach(190, 172))
            at(163, 178, 1, 0, sy = .55) { kite(0, 0, 1.5 * go(0, 1), 0) }; pencil(196, 192, 1, 80); at(128, 194) { oval(0, 0, 8, 4, 0xF4F1E4); line(-5, -1, 5, 1, 1, 0xC5CBD6) }
        } else {
            val u = go(3, 5); val k1 = spot(mix(98, 128, u) + wob(.4, 8), mix(150, 40, u) + wob(.6, 5)); val k2 = spot(mix(226, 264, u) + wob(.45, 8, .4), mix(150, 52, u) + wob(.7, 5, .3))
            val a = person(BOY, 56, 192, s = 1.4, turn = .5, face = Face.LAUGH, far = arm(130 + wob(.8, 6), 10), near = arm(80, 60), look = 1, tilt = -8); val b = person(FRIEND, 188, 194, s = 1.4, turn = .5, face = Face.LAUGH, far = arm(130 - wob(.8, 6), 10), near = arm(80, 60), look = 1, tilt = -8)
            kiteString(k1.x, k1.y, a.far.x, a.far.y); kiteString(k2.x, k2.y, b.far.x, b.far.y); kite(k1.x, k1.y, 1.4, 12 + wob(.6, 8)); kite(k2.x, k2.y, 1.2, 12 - wob(.6, 8), 0x3F87D9); wind(.6)
        }; longAgo()
    },
    scene("\"That sounds fun!\" says Nina. \"Can we make one now?\"", 6.5, { nowRoom() }) {
        val g = t > 2.6; person(Cast.tokWan, 238, 206, dir = -1, s = 1.25, turn = .4, face = Face.LAUGH, far = if (g) reach(192, 146) else arm(40, 40), shadow = false)
        val y = 200 - (if (!g) hop(1.8, 14) else 0f); person(Cast.nina, 86, y, s = 1.5, turn = .5, face = if (t % 1.8 < 1.2) Face.TALK else Face.LAUGH, near = if (g) reach(114, 152) else arm(-140, 0), far = if (g) reach(140, 150) else arm(140, 0), shadow = false)
        table(164, 212, 190, 46); at(164, 162, 1, 0, sy = .5) { kite(0, 0, 1.6 * go(2.4, 3.4) + .01, 0, 0xFF8FB3) }; pencil(98, 160, 1, 80); at(224, 161) { oval(0, 0, 9, 4, 0xF4F1E4); line(-5, -1, 5, 1, 1, 0xC5CBD6) }; box(236, 156, 22, 6, 0xFFC83D, 1); if (g) { sparkles(164, 130, 60, 26, 7); hearts(164, 80, 3, from = 2.6) }
    },
)

private const val HOME = 0xFDE3C8
private const val PURR = 0xF0A04A
private fun Stage.partyCat(x: N, y: N, s: N, dir: Int, flour: Boolean, pose: Cat = Cat.SIT) { cat(x, y, s, dir, PURR, pose, -1, true); if (flour) at(x, y, s, 0, sx = dir) { for ((i, p) in listOf(-4 to -30, 5 to -38, 9 to -22, -6 to -14, 3 to -10, -9 to -22, 10 to -34).withIndex()) { oval(p.first, p.second, 4.2 - i * .3, 2.8, 0xFFFFFF, .95) } }; if (flour) for (i in 0..5) { val f = (t * .5f + i / 6f) % 1f; circ(x.toFloat() + (scatter(i, 9) * 2 - 1) * 22, y.toFloat() - 40 + f * 40, 1.6, 0xFFFFFF, 1 - f) } }
private fun Stage.heartCard(x: N, y: N, s: N, p: Float = 1f, rot: N = 0) = at(x, y, s, rot) { box(-16, -20, 32, 40, 0xFFF3D6, 2); box(-16, -20, 32, 40, 0xFFFFFF, 2, .35); if (p > .1f) heart(0, -4, 1.1 * p.coerceAtMost(.5f) * 2); if (p > .5f) write("MUM", 0, 16, 7.5, 0x9B62C4, 1.8); if (p > .8f) { flower(-10, -10, .3, 0xFF7FA3); flower(10, -10, .3, 0xFFC83D) } }
private fun Stage.threeBalloons(x: N, y: N, s: N = 1f, hx: N = x, hy: N = y) { for ((i, c) in listOf(0xE5484D, 0xFFC83D, 0x3F87D9).withIndex()) { val bx = x.toFloat() + (i - 1) * 20 * s.toFloat(); val by = y.toFloat() - (if (i == 1) 14 else 0) * s.toFloat() + wob(.5, 2, i * .3); line(bx, by, hx, hy, 1, 0x8A8590); balloon(bx, by, s, c, 6) } }

fun pk_celebrate() = listOf(
    scene("It is Mum's birthday tomorrow. It is a secret plan!", 6.5, { living(HOME) }) {
        val a = person(Cast.ayah, 160, 192, s = 1.15, turn = .1, lean = 6, face = if (t % 2 < 1.4) Face.KISS else Face.HAPPY, far = reach(170, 100), near = arm(-40, -20)); person(Cast.nina, 100, 196, s = 1.4, turn = .5, face = Face.HAPPY, far = arm(40, 60)); person(Cast.brother, 222, 196, dir = -1, s = 1.4, turn = .5, face = Face.HAPPY, far = arm(40, 60))
        write("SHH!", 196, 76, 11 * pop(.6) + .1, 0x9B62C4, 2.4); bubble(82, 56, 54, 40, spot(a.head.x - 20, a.head.y), pop(1.4), think = true) { clip(-50, -36, 60, 70) { person(Cast.mum, -22, 60, s = .85, turn = 0, face = Face.LAUGH, shadow = false) }; birthdayCake(22, 20, .55, 5) }
        partyCat(284, 192, 1, -1, false)
    },
    scene("\"I'm going to bake a cake,\" says Ayah.", 6.5, { kitchen() }) {
        val st = t * 5; val hx = 150 + kotlin.math.cos(st) * 9; val puff = t > 3
        person(Cast.ayah.copy(apron = 0xFFFFFF), 142, 206, s = 1.3, turn = .15, face = if (t % 2 < 1.4) Face.TALK else Face.HAPPY, far = reach(hx + 6, 130 + kotlin.math.sin(st) * 2), near = reach(120, 146), shadow = false); table(150, 212, 230, 48, cloth = 0xF6C9D9)
        line(hx + 6, 128 + kotlin.math.sin(st) * 2, hx - 2, 154, 3, 0xC98F5E); svg("M116 138L178 138C178 156 164 164 158 164L136 164C130 164 116 156 116 138Z", 0x6FA8E8); oval(147, 138, 31, 5, 0xF9E3B0)
        at(222, 162) { box(-15, -34, 30, 34, 0xFFFDF4, 3); box(-12, -28, 24, 12, 0xE59A4E, 1); write("FLOUR", 0, -19, 5.500, 0xFFFFFF, 1.2) }; egg(86, 156, 1.1); egg(72, 157, 1.1); for (i in 0..8) { val f = (t * .6f + i / 9f) % 1f; circ(222 + (scatter(i, 3) * 2 - 1) * 26, 134 - f * 26, 3 * (1 - f) + 1, 0xFFFFFF, .8 * (1 - f)) }
        partyCat(278, 196, 1.15, -1, puff); if (puff) for (i in 0..5) { val f = lin(2.6 + i * .1, 3.6 + i * .1); if (f < 1) circ(mix(230, 276, f) + i * 2, mix(140, 150, f) + f * 20, 4, 0xFFFFFF, 1 - f) }
    },
    scene("\"I'm going to make a card,\" says Nina.", 6.5, { living(HOME) }) {
        val p = lin(.4, 4.4); val hx = 178 + wob(1.6, 9)
        person(Cast.nina, 150, 206, s = 1.65, turn = .15, face = if (t % 2 < 1.4) Face.TALK else Face.HAPPY, far = if (p < 1) reach(hx, 146) else reach(180, 152), near = if (p < 1) reach(126, 156) else reach(136, 152), shadow = false); table(160, 212, 230, 46)
        if (p < 1) { at(158, 164, 1.3, 0, sy = .62) { heartCard(0, 0, 1, p) }; pencil(hx + 2, 140, 1.1, 35, 0xE5484D) } else heartCard(158, mix(164, 157, go(4.4, 5)), 1.3)
        for (i in 0..4) pencil(230 + i * 9, 160, .95, 80 - i * 6, FUN[i]); box(66, 158, 26, 6, 0xFF8FB3, 1); if (p >= 1) sparkles(158, 130, 60, 36, 8)
    },
    scene("\"And I'm going to buy balloons,\" says her brother.", 6.5, { street(); box(180, 60, 140, 96, 0xFFF1CF, 2); stall(184, 156, 134, 0x9B62C4) }) {
        val b = go(2.4, 3.2); for (i in 0..5) { val x = 204 + i * 19; val y = 76 - (i % 2) * 14; line(x, y + 12, 250, 128, .9, 0xB8B1A3); balloon(x, y, .85, FUN[i], 6) }
        val p = lin(0, 1.8); val s = person(Cast.brother, mix(-10, 118, p), 190, s = 1.5, turn = .6, legs = if (p < 1) Legs.WALK else Legs.STAND, face = if (t % 2 < 1.4) Face.TALK else Face.HAPPY, far = if (p < 1) null else if (b < 1) reach(150, 134) else arm(140, 10), near = arm(-20, 20))
        if (p >= 1 && b < 1) money(mix(152, 196, b), 130, 1.1, -10); if (b > 0) threeBalloons(mix(214, s.far.x + 2, b), mix(84, s.far.y - 40, b), 1.15, s.far.x, s.far.y)
    },
    scene("The next day, Mum opens the door. \"Surprise!\"", 6.5, { living(HOME) }) {
        val o = go(.6, 1.4); val hi = t > 1.4
        box(246, 50, 62, 126, 0x7E5636, 2); box(251, 55, 52, 121, 0xBFE8F7, 1); box(251, 140, 52, 36, 0x9ED68B); if (o > 0) person(Cast.mum, 277, 178, dir = -1, s = 1.08, turn = .4, face = if (hi) Face.WOW else Face.SMILE, near = if (hi) reach(262, 100) else null, far = if (hi) reach(272, 98) else null, shadow = false); box(251, 55, 52 * (1 - o) + 4, 121, 0x3F9E8F, 1); if (o < .5) circ(251 + 44 * (1 - o), 118, 2.6, 0xFFD23F)
        val up = if (hi) hop(1.8, 9) else 0f; person(Cast.ayah, 92, 190, s = 1.08, turn = .5, face = if (hi) Face.LAUGH else Face.KISS, far = reach(112, 150), near = reach(78, 150)); birthdayCake(96, 152, .72, 5)
        val b = person(Cast.brother, 34, 196 - up, s = 1.35, turn = .4, face = if (hi) Face.LAUGH else Face.SMILE, near = arm(-150, 0), far = if (hi) arm(140, 0) else null); threeBalloons(b.near.x + 16, 62 - up, 1, b.near.x, b.near.y)
        val n = person(Cast.nina, 168, 196 - up, s = 1.35, turn = .5, face = if (hi) Face.LAUGH else Face.SMILE, far = arm(100, 20)); heartCard(n.far.x + 6, n.far.y - 6, .72); if (hi) { write("SURPRISE!", 150, 40, 19 * pop(1.4) + .1, 0xE5484D, 4.4); confetti(1.5) }
    },
    scene("Mum laughs. \"I knew! There was flour on the cat!\"", 6.5, { living(HOME) }) {
        val m = person(Cast.mum, 84, 192, s = 1.2, turn = .5, face = Face.LAUGH, far = if (t > 1.6) arm(66 + wob(1, 4), 0) else reach(94, 120), near = arm(-20, 60), lean = wob(1.8, 2)); partyCat(188, 194, 1.65, -1, true)
        if (t > 1.6) at(188, 108 - hop(1.4, 5), pop(1.6)) { svg("M0 14L-9 2L-3 2L-3 -12L3 -12L3 2L9 2Z", 0xFFC22E) }; person(Cast.ayah, 294, 190, dir = -1, s = 1.08, turn = .3, face = if (t > 2) Face.WOW else Face.LAUGH, near = if (t > 2) reach(306, 84) else null); person(Cast.nina, 244, 196, dir = -1, s = 1.25, turn = .4, face = Face.LAUGH, near = arm(-30, -20)); table(128, 196, 52, 24, 0xC98F5E); birthdayCake(128, 170, .45, 5); person(Cast.brother, 30, 196, s = 1.25, turn = .4, face = Face.LAUGH, far = arm(140 + wob(1.4, 12), 0))
        threeBalloons(208, 56, .9, 212, 110); if (t > 3) hearts(120, 60, 4, from = 3)
    },
)
