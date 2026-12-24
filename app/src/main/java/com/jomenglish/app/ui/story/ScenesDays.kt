package com.jomenglish.app.ui.story

private fun Stage.pond() { park0(); svg("M20 168C60 140 260 138 306 166C330 190 300 206 160 206C30 206 0 190 20 168Z", 0x4FB3D9); svg("M34 170C80 148 250 146 292 168", 0x8FD6EE, 3); for (x in listOf(18, 28, 300, 310)) { line(x, 172, x - 1, 138, 2, 0x5A8A3A); box(x - 3, 130, 5, 13, 0x8A5A2C, 2.5) } }
private fun Stage.park0() { daySky(); cloud(60, 26); cloud(240, 34, .8f); hills(108, 0xA8DC92); grass(134) }
private fun Stage.raviLooks(face: Face) { person(Cast.ravi, 42, 158, s = 1.2, turn = .7, face = face, look = 1, far = arm(95 + wob(.9, 6), 0)) }
/** Ducks that swim to their places; the last [new] arrive while the page is read. */
private fun Stage.ducks(total: Int, new: Int, start: N = .4) {
    val at = listOf(130 to 172, 196 to 178, 250 to 168, 160 to 192, 222 to 194)
    for (i in 0 until total) {
        val n = i - (total - new); val p = if (n < 0) 1f else go(start.toFloat() + n * .6f, start.toFloat() + 1.8f + n * .6f)
        val x = mix(360, at[i].first, p); val y = at[i].second
        duck(x, y, if (i == total - 1 && total == 5) 1.05 else 1.15, -1, 0xFFD84A, if (p >= 1 && t % 1.6f < .5f && (i + (t / 1.6f).toInt()) % 2 == 0) 1f else 0f)
        if (n >= 0 && p < 1 && p > 0) { splash(x - 24, y, 12, (t * 2) % 1f); line(x + 22, y + 2, x + 44, y + 4, 1.6, 0xFFFFFF, .7) }
    }
}
private fun Stage.count(from: N, vararg n: String) { for ((i, d) in n.withIndex()) { val a = from.toFloat() + i * .7f; if (t >= a && (i == n.size - 1 || t < a + .7f)) at(280, 56, pop(a, .35)) { circ(0, 0, 25, 0xFFFFFF); write(d, 0, 12, 24, 0x2F6FC2, 5) } } }

fun numbers1() = listOf(
    scene("Ravi sees one duck.", 5, { pond() }) { raviLooks(if (t < 1.6) Face.SMILE else Face.HAPPY); ducks(1, 1); count(2.4, "1") },
    scene("Now he sees two ducks.", 5, { pond() }) { raviLooks(Face.HAPPY); ducks(2, 1); count(1.8, "1", "2") },
    scene("Splash! Two more ducks come. Now there are four!", 6.5, { pond() }) {
        raviLooks(if (t < 2.4) Face.WOW else Face.LAUGH); ducks(4, 2, .6)
        splash(250, 170, 40, lin(1.8, 2.8)); splash(160, 194, 40, lin(2.4, 3.4)); splash(250, 170, 26, lin(2.1, 3)); if (t in .4f..2f) write("SPLASH!", 170, 60, 17, 0xFFFFFF, 4)
        count(3.4, "1", "2", "3", "4")
    },
    scene("Here comes one more duck. Five ducks! Quack, quack!", 7, { pond() }) {
        raviLooks(Face.LAUGH); ducks(5, 1, .3); count(2, "1", "2", "3", "4", "5")
        if (t > 5) { for ((i, p) in listOf(110 to 130, 190 to 122).withIndex()) if ((t * 1.2f + i * .5f) % 1f < .6f) bubble(p.first, p.second - 28, 34, 13, spot(p.first + 6, p.second)) { write("QUACK!", 0, 4, 9, 0xF08A24) } }
    },
)

private val birthday = Cast.meiLing.copy(hat = Hat.PARTY)
private fun Stage.partyRoom() { living(0xFCE0EA); svg("M0 14C60 34 100 34 160 16C220 34 260 34 320 14", 0x9A6A42, 1.2); for (i in 0..11) at(14 + i * 26.5f, 17 + 15 * (((i * 26.5f + 14) / 160) % 1f).let { 4 * it * (1 - it) }) { poly(FUN[i % 6], -7, 0, 7, 0, 0, 12) } }
fun numbers2() = listOf(
    scene("It is Mei Ling's birthday. She is seven.", 5.5, { partyRoom() }) {
        person(birthday, 118, 194 - hop(1.3, 8), s = 1.55, turn = .1, face = Face.LAUGH, near = arm(-120, -20), far = arm(120, 20))
        val g = pop(1.4); at(234, 116, g, wob(.5, 4)) { circ(0, 0, 40, 0xFFC83D); circ(0, 0, 34, 0xFFFFFF); write("7", 0, 21, 42, 0xE5484D, 9) }
        if (g > .9) sparkles(234, 116, 60, 50, 8); gift(40, 192, 1.2); gift(284, 194, 1, 0x3F87D9); confetti(0, 20)
    },
    scene("There are seven candles on the cake.", 7, { partyRoom() }) {
        table(160, 214, 250, 50, cloth = 0xFFF3D6)
        val n = ((t - .6f) / .7f).toInt().coerceIn(-1, 6) + 1
        birthdayCake(160, 166, 2.1, 7, n)
        for (i in 0 until n) { val cx = 160 + (i - 3) * 54 / 7f * 2.1f; val a = .6f + i * .7f; circ(cx, 42 - 8 * bump(a, a + .5), 8.6, 0xFFFFFF, if (t < a + .7f || t > 5.8f) 1 else 0); if (t < a + .7f || t > 5.8f) write("${i + 1}", cx, 47 - 8 * bump(a, a + .5), 11, FUN[i % 6], 3) }
        person(birthday, 34, 200, s = 1.35, turn = .7, face = Face.HAPPY, look = 1, far = arm(80 + wob(1, 5), 20))
    },
    scene("Adam counts the balloons. Eight, nine, ten!", 7.5, { partyRoom() }) {
        val shown = if (t < 1.6f) 7 else (7 + ((t - 1.6f) / 1.3f).toInt() + 1).coerceAtMost(10)
        for (i in 0 until 10) { val x = 132 + (i % 5) * 40 + (i / 5) * 14; val y = 62 + (i / 5) * 50; val a = 1.6f + (i - 7) * 1.3f; val on = i < shown; balloon(x + wob(.4, 2, i * .2), y + wob(.5, 3, i * .3), if (i >= 7 && on) 1 + .4 * bump(a, a + .7) else 1.0, if (on) FUN[i % 6] else FUN[i % 6]); if (on && i >= 7) write("${i + 1}", x, y + 5, 11, 0xFFFFFF, 3) }
        val i = (shown - 1).coerceAtLeast(7); val p = spot(132 + (i % 5) * 40 + 14, 112)
        person(Cast.adam, 64, 194, s = 1.55, turn = .6, face = Face.TALK, look = 1, far = if (t > 1.6) reach(p) else arm(100, 0), near = arm(20, 60))
        if (t > 1.6) at(64, 46, pop(1.6 + (shown - 8) * 1.3, .4)) { circ(0, 0, 24, 0xFFFFFF); write("$shown", 0, 11, 21, 0xE5484D, 4.6) }
    },
    scene("Mei Ling blows out the candles. Happy birthday!", 6.5, { partyRoom() }) {
        val out = t > 2.2f; val suck = go(.4, 1.4)
        person(Cast.adam, 278, 186, dir = -1, s = 1.2, turn = .3, face = if (out) Face.LAUGH else Face.SMILE, near = if (out) arm(-150 + wob(1.5, 12), 0) else null, far = if (out) arm(150 - wob(1.5, 12), 0) else null)
        person(birthday, 78, 198, s = 1.55, turn = .75, lean = if (out) 0 else mix(-4, 16, go(1.4, 1.8)), face = if (out && t > 2.8f) Face.LAUGH else if (t > 1.4) Face.KISS else Face.OPEN, look = 1, shadow = false, near = if (t > 2.8) arm(140 + wob(1.5, 10), 0) else null)
        table(180, 214, 200, 50, cloth = 0xFFF3D6); birthdayCake(182, 166, 1.55, 7, if (t < 1.8) 7 else (7 - ((t - 1.8f) * 14).toInt()).coerceAtLeast(0), out)
        if (t in 1.4f..2.8f) for (i in 0..4) { val f = (t * 2.4f + i / 5f) % 1f; line(112 + f * 60, 112 + (i - 2) * 5 * (1 + f * .3f), 124 + f * 70, 111 + (i - 2) * 6 * (1 + f * .3f), 2, 0xFFFFFF, 1 - f) }
        if (t > 2.8) { confetti(2.8); hearts(80, 70, 3, from = 2.8) }
    },
)

/** The day of the week on a page of a calendar. */
internal fun Stage.dayCard(day: String, c: Int, x: N = 48, y: N = 40) = at(x, y, .6 + .4 * pop(.1)) { box(-34, -24, 68, 50, 0xFFFFFF, 5); box(-34, -24, 68, 16, c, 5); box(-34, -13, 68, 5, c); for (i in listOf(-18, 18)) box(i - 2, -30, 4, 11, 0x5A5A6C, 2); write(day, 0, 17, 18, 0x33222A, 4) }

fun days1() = listOf(
    scene("On Monday, Adam reads a book.", 5.5, { living(0xE3EDDA); sofa(190, 170, 0xE98A6B, 1.6) }) {
        val turnPage = (t / 2.2f) % 1f
        person(Cast.adam, 190, 184, s = 1.45, turn = .05, seat = 26, legs = Legs.SIT, nearFoot = reach(182, 184), farFoot = reach(198, 184), face = if (t % 4 < 2.4) Face.HAPPY else Face.WOW, near = reach(172, 140), far = reach(210, 140), shadow = false)
        openBook(191, 140, 1.5, 0, 0xE5484D); if (turnPage < .3f) at(191, 134, 1.5, 0, sx = 1 - turnPage / .15f) { svg("M0 0C5 -6 12 -7 17 -6L17 9C12 8 5 9 0 13Z", 0xFFF6DC) }
        for (i in 0..2) { val f = (t * .35f + i / 3f) % 1f; at(191 + listOf(-62, 60, -78)[i] + wob(.5, 3, i * .3), 122 - f * 60, .8) { ghost(kotlin.math.sin(f * 3.14f)) { when (i) { 0 -> star(0, 0, 9); 1 -> dinoLittle(); else -> heart(0, 0, 1) } } } }
        dayCard("MON", 0xE5484D)
    },
    scene("On Tuesday, he plays football.", 5.5, { sportsField(); grass(134); line(262, 170, 262, 92, 4, 0xFFFFFF); line(262, 92, 318, 104, 4, 0xFFFFFF); line(318, 104, 318, 190, 4, 0xFFFFFF); for (i in 0..5) { line(262 + i * 10, 93 + i * 2, 262 + i * 10, 172 + i * 3, .8, 0xFFFFFF, .7); line(262, 104 + i * 12, 318, 116 + i * 13, .8, 0xFFFFFF, .7) } }) {
        val c = t % 2.8f; val run = (c / 1f).coerceAtMost(1f); val k = ((c - 1f) / .9f).coerceIn(0f, 1f); val x = mix(70, 128, run)
        val kick = c in .9f..1.5f
        person(Cast.adam, x, 190, s = 1.45, turn = .8, legs = if (run < 1) Legs.RUN else Legs.STAND, face = if (c > 1.8f) Face.LAUGH else Face.HAPPY, farFoot = if (kick) reach(x + 24, 174) else null, near = if (c > 1.8f) arm(150, 0) else null, far = if (c > 1.8f) arm(150, 0) else null)
        football(if (k > 0) mix(156, 292, k) else mix(98, 156, run), if (k > 0) mix(182, 142, k) - 34 * 4 * k * (1 - k) * .6f else 182, 9, t * 400)
        if (c > 1.9f) write("GOAL!", 200, 60, 17, 0xFFFFFF, 4)
        dayCard("TUE", 0xF08A24)
    },
    scene("On Wednesday, he paints.", 5.5, { living(0xE9DDF5) }) {
        val g = lin(.4, 4.4)
        easel(216, 194, 1.7) { box(-38, -86, 76, 54, 0xBFE8F7); if (g > .1) circ(20, -72, 7, 0xFFD23F); if (g > .25) box(-38, -46, 76, 14, 0x7CC768); if (g > .4) box(-20, -62, 30, 22, 0xE59A4E); if (g > .6) poly(0xE5484D, -26, -61, -5, -78, 16, -61); if (g > .8) box(-9, -52, 9, 12, 0x7E5636) }
        val hx = 160 + wob(.8, 5); val hy = 100 + wob(1.1, 9)
        person(Cast.adam.copy(apron = 0xFFF1CF), 118, 194, s = 1.45, turn = .8, face = Face.HAPPY, look = 1, far = reach(hx - 14, hy + 10), near = reach(112, 148)); palette(108, 144, 1); brush(hx - 4, hy + 4, 1.1, 48, FUN[(g * 5).toInt() % 6]); circ(hx - 16, hy + 15, 4.8, Cast.adam.skin)
        dayCard("WED", 0xE5B21E)
    },
    scene("On Thursday, he swims.", 5.5, { daySky(); cloud(200, 26); box(0, 84, 320, 24, 0xE9DDC6); fade(0, 104, 320, 96, 0x5FCBEA, 0x2F9FD8); box(0, 102, 320, 6, 0xFFFFFF); for (j in 0..1) for (i in 0..15) circ(i * 21 + 5, 130 + j * 54, 4, if (i % 2 == 0) 0xE5484D else 0xFFFFFF) }) {
        waves(116, 5, a = .5, gap = 17); swimmer(Cast.adam, 60 + (t * 30) % 220, 162, 1.5)
        dayCard("THU", 0x57B368)
    },
    scene("On Friday, he eats a burger with Ayah. Yum!", 6, { living(0xFBE3B8) }) {
        val a = bite(.5); val b = bite(.43); val h1 = between(spot(128, 156), spot(116, 128), a); val h2 = between(spot(196, 146), spot(212, 116), b)
        person(Cast.adam, 104, 208, s = 1.55, turn = .3, face = if (a > .7) Face.OPEN else Face.CHEW, far = reach(h1), near = reach(h1.x - 12, h1.y + 2), shadow = false)
        person(Cast.ayah, 226, 208, dir = -1, s = 1.2, turn = .3, face = if (b > .7) Face.OPEN else Face.CHEW, far = reach(h2), near = reach(h2.x + 14, h2.y + 2), shadow = false)
        burger(h1.x - 4, h1.y - 4, 1.05); burger(h2.x + 6, h2.y - 4, 1.05)
        table(165, 212, 240, 44, cloth = 0xF6A8A0); plate(120, 170, 1); plate(204, 170, 1); chips(162, 164, 1.1); hearts(165, 86, 4)
        dayCard("FRI", 0x3F87D9)
    },
)

private fun Stage.dinoLittle() { svg("M-10 6C-12 -4 -2 -6 2 -6C2 -14 12 -14 12 -7L6 -5C8 2 4 6 2 6L2 10L-1 10L-2 6L-6 6L-6 10L-9 10Z", 0x57B368); circ(6, -9, 1.2, 0x33222A) }
/** Someone doing front crawl; the water covers what is under it. */
internal fun Stage.swimmer(who: Look, x: N, y: N, s: N, dir: Int = 1, water: Int = 0x46B4DE) {
    val f = t * .8f; val xx = x.toFloat(); val yy = y.toFloat() + wob(.8, 2); val k = s.toFloat()
    val a1 = (f % 1f) * 360; val a2 = ((f + .5f) % 1f) * 360
    val p = person(who.copy(top = who.skin, stripes = -1, bottom = 0xE5484D), xx - dir * 34 * k, yy + 6, dir = dir, rot = 74, turn = .5, s = k, tilt = -58, face = if (t % 2 < 1) Face.HAPPY else Face.OPEN, near = arm(180 - a1), far = arm(180 - a2), nearFoot = arm(wob(2, 16), -10), farFoot = arm(-wob(2, 16), -10), shadow = false)
    svg0(xx - 90 * k, yy + 7, 150 * k, water)
    splash(xx - dir * 58 * k, yy + 6, 15 * k, (t * 2) % 1f); if (a1 in 60f..150f) splash(xx + dir * 24 * k, yy + 7, 9 * k, (a1 - 60) / 90)
    for (i in 0..2) arc(xx + i * 6 - 10, yy + 12 + i * 5, 34 * k, 4, 200, 140, 1.8, 0xFFFFFF, .7)
}
private fun Stage.svg0(x: Float, y: Float, w: Float, c: Int) { oval(x + w / 2, y + 10, w * .52, 11, c, .82) }

fun days2() = listOf(
    scene("It is Saturday morning. Nina rides her bicycle.", 5.5, { dawnSky(); cloud(80, 40, 1, 0xFFF3E0); hills(112, 0xA8DC92); grass(142); svg("M0 168L320 164L320 200L0 200Z", 0xEBD9A8) }) {
        sun(262, 104 - 44 * go(0, 3), 15)
        val d = t * 70; for (i in 0..5) tree(((i * 74 - d * .5f) % 440 + 440) % 440 - 50, 156, .62); for (i in 0..5) flower(((i * 70 - d) % 400 + 400) % 400 - 30, 198, .8, FUN[i])
        val sp = t * 300; val x = 160f; val y = 190f + hop(3, .8); val s = 1.45f
        bicycle(x, y, s, 1, 0x9B62C4, sp)
        person(Cast.nina, x - 14, y, s = 1.35, turn = .8, seat = 37, lean = 12, face = Face.HAPPY, near = reach(x + 19, y - 53), far = reach(x + 21, y - 53), nearFoot = reach(pedal(x, y, s, 1, sp, 0)), farFoot = reach(pedal(x, y, s, 1, sp, 1)), shadow = false)
        speed(104, 110, 50, 24); dayCard("SAT", 0x9B62C4)
    },
    scene("In the afternoon, she plays at the park.", 5.5, { park(); at(206, 186, 1.7) { line(-24, 0, -24, -62, 4, 0xE5484D); line(-6, 0, -6, -62, 4, 0xE5484D); for (i in 0..4) line(-24, -8 - i * 11, -6, -8 - i * 11, 3, 0xFFC83D); svg("M-24 -60L-6 -60C16 -54 28 -8 54 -4L54 1C24 0 12 -44 -6 -52L-24 -52Z", 0x3F87D9); box(-27, -64, 24, 5, 0xE5484D, 2) } }) {
        sun(160, 26, 15)
        val c = t % 3.6f
        if (c < 1.2f) person(Cast.nina, 172 + 6 * c, 186 - c / 1.2f * 100, s = 1.1, turn = .5, face = Face.HAPPY, legs = Legs.WALK, step = c * 2.2f, near = arm(130 + wob(1.6, 20), 20), far = arm(130 - wob(1.6, 20), 20), shadow = false)
        else { val p = ((c - 1.2f) / 1.3f).coerceIn(0f, 1f); val q = p * p; val x = mix(190, 296, q); val y = mix(98, 184, kotlin.math.sin(q * 1.57f)); person(Cast.nina, x, y, s = 1.1, turn = .5, face = Face.LAUGH, seat = 7, near = arm(140, 0), far = arm(140, 0), nearFoot = arm(82, 0), farFoot = arm(88, 0), rot = 18 * (1 - q), shadow = false) }
    },
    scene("On Sunday, Nina and her family go to the beach.", 6, { beach(); palm(20, 164, 1, -8) }) {
        waves(98); val p = lin(0, 3.8); val l = if (p < 1) Legs.WALK else Legs.STAND; val d = mix(-190, 0, p)
        val a = person(Cast.ayah, 246 + d, 184, s = 1.1, legs = l, face = Face.HAPPY, far = arm(16, 6)); umbrella(a.far.x + 2, a.far.y + 14, .8, 18)
        val m = person(Cast.mum, 194 + d, 186, s = 1.08, legs = l, face = Face.HAPPY, near = arm(-10, 20)); box(m.near.x - 10, m.near.y, 20, 15, 0xD9A66E, 2)
        val n = person(Cast.nina, 146 + d, 192, s = 1.2, legs = l, face = Face.LAUGH, far = if (p >= 1) wave() else null); bucket(n.near.x, n.near.y + 18, .85)
        person(Cast.brother, 104 + d, 194, s = 1.05, legs = l, face = Face.HAPPY).let { beachBall(it.near.x - 5, it.near.y - 1, 9, t * 40) }
        dayCard("SUN", 0xE5484D, 270, 36)
    },
    scene("At night, Nina is tired. Good night, Nina!", 6, { bedroom(true); bed(180, 190, 1.7) }) {
        val lie = go(1.6, 2.4)
        if (lie < 1) { person(Cast.nina, 140, 158, s = 1.4, turn = .1, seat = 5, legs = Legs.FLOOR, face = Face.OPEN, far = reach(150, 104), near = arm(-150 * go(.3, 1), 0), tilt = wob(.4, 6), shadow = false) }
        else { at(126, 131, 1, -78) { person(Cast.nina, 0, 62, s = 1.4, turn = .1, face = Face.SLEEP, shadow = false) }; zzz(140, 102, 0xFFFFFF) }
        quilt(180, 190, 1.7, 0xFF9AB5, 7 * lie + wob(.28, 2) * lie); star(130, 24, 5); star(290, 80, 4); star(150, 56, 3)
        if (t > 3) fade(0, 0, 320, 200, 0x141A45, 0x141A45, .3 * go(3, 4.5), .3 * go(3, 4.5))
    },
)
