package com.jomenglish.app.ui.story

private val ninaRaya = Cast.nina.copy(top = 0x35B565, bottom = 0x35B565, wear = Wear.DRESS, longSleeve = true, shoes = 0xFFC83D)
private fun Stage.rayaNight() { nightSky(); hills(120, 0x2F4A5E); grass(150, 0x3F6A52); palm(300, 156, 1, 6); stiltHouse(170, 166, 1.3); glow(170, 120, 90, 0xFFC04A, .3) }

fun fest1() = listOf(
    scene("It is Hari Raya! Nina visits Tok Wan.", 6, { rayaNight() }) {
        crescent(60, 40, 1.1)
        for (i in 0..5) pelita(16 + i * 58, 172, .7)
        firework(110, 50, 26, 0xFFC83D, 1.5); firework(262, 40, 28, 0xFF7FA3, 2.4); firework(200, 26, 22, 0x7FE0C0, 3.2)
        val meet = t > 2.8
        person(Cast.tokWan, 214, 190, dir = -1, s = 1.1, turn = .5, face = Face.HAPPY, far = if (meet) arm(62, 20) else arm(118 + wob(1.5, 10), 26), near = if (meet) arm(50, 24) else null, lean = if (meet) 6 else 0)
        comes(ninaRaya, -20, 168, 192, 0, 2.8, 1.2, face = Face.HAPPY) { person(ninaRaya, 168, 192, s = 1.2, turn = .8, face = Face.HAPPY, far = arm(92, 14), near = arm(80, 14), lean = 10 * bump(2.9, 4.4)) }
    },
    scene("Nina has a new dress. It is green.", 5.5, { living(0xF7E6C8); box(222, 30, 66, 130, 0xB07E4C, 4); box(227, 35, 56, 120, 0xCFEAF3, 2); line(236, 60, 256, 40, 3, 0xFFFFFF, .8) }) {
        val spin = lin(1.2, 3); val a = kotlin.math.cos(spin * 6.28f * 2)
        val sw = go(3, 3.6)
        person(ninaRaya, 136, 194, s = 1.75, turn = 0, face = Face.HAPPY, back = spin > 0 && spin < 1 && a < 0, dir = 1, near = arm(-55 - wob(.8, 8), -20), far = arm(55 + wob(.8, 8), 20), tilt = wob(.6, 4) * sw)
        sparkles(136, 130, 70, 60, 9, 0xD8FFD0); if (sw > 0) glow(136, 160, 50, 0x7CFFA0, .3)
    },
    scene("The lamps are bright.", 5.5, { nightSky(); hills(120, 0x2F4A5E); grass(150, 0x3F6A52); stiltHouse(160, 150, .9); }) {
        crescent(270, 36, 1)
        for (i in 0..6) { val on = pop(.5 + i * .4, .4); pelita(28 + i * 44, 194 - (i % 2) * 12, 1.45, on) }
        val all = go(3.4, 4.2); fade(0, 0, 320, 200, 0xFFC04A, 0xFFB03A, .05 * all, .22 * all)
        sparkles(160, 120, 150, 40, 8)
    },
    scene("Tok Wan gives Nina cookies. Selamat Hari Raya!", 6, { living(0xF7E6C8, night = true); sofa(256, 164, 0xB5583F, 1.1) }) {
        val g = go(1, 2.4); val px = mix(200, 154, g)
        person(Cast.tokWan, 226, 192, dir = -1, s = 1.25, turn = .6, face = if (t < 3) Face.HAPPY else Face.TALK, far = reach(px + 20, 136), near = reach(px + 26, 138))
        person(ninaRaya, 98, 194, s = 1.45, turn = .7, face = if (g < 1) Face.WOW else Face.LAUGH, far = reach(mix(120, px - 20, g), 138), near = if (t > 3.4 && t < 6) reach(116, 124 + wob(1.5, 4)) else reach(px - 24, 142))
        cookies(px, 138, .95, if (t > 3.4) 6 else 7); if (t > 3.4) cookie(120, 122 + wob(1.5, 4), 1.1)
        if (g >= 1) { sparkles(154, 126, 40, 24, 6); hearts(160, 80, 4, from = 2.6) }
        for (i in 0..5) { val y = 8 + (i % 2) * 7; line(20 + i * 56, 0, 20 + i * 56, y, 1, 0x9A6A42); at(20 + i * 56, y + 7, 1, 45 + wob(.4, 6, i * .2)) { box(-6, -6, 12, 12, if (i % 2 == 0) 0x35B565 else 0xFFC83D, 1); line(-6, 0, 6, 0, 1.4, 0xFFFFFF, .7); line(0, -6, 0, 6, 1.4, 0xFFFFFF, .7) } }
    },
)

private val raviGold = Cast.ravi.copy(top = 0xF7C548, longSleeve = true, bottom = 0xF7F3EC, wear = Wear.TROUSERS)
private val meiRed = Cast.meiLing.copy(top = 0xE0303A, bottom = 0xFFC83D)
fun fest2() = listOf(
    scene("It is Chinese New Year. Mei Ling sees red lanterns.", 6, { nightSky(); street(true) }) {
        for (i in 0..4) { val d = pop(.6 + i * .35, .6); lantern(36 + i * 62, 24 + (i % 2) * 20 - 50 * (1 - d.coerceAtMost(1f)), 1.25, lit = .6) }
        firework(120, 90, 20, 0xFFC83D, 2.5); firework(250, 86, 22, 0xFF7FA3, 3.4)
        comes(meiRed, -20, 150, 192, 0, 1.8, 1.4) { person(meiRed, 150, 192, s = 1.4, turn = .15, face = if (t < 3) Face.WOW else Face.HAPPY, far = arm(136 + wob(.8, 6), 6), tilt = -8, look = .5) }
    },
    scene("Grandma gives Mei Ling a red packet.", 6, { living(0xFBD9C0); lantern(110, 40, 1); lantern(196, 40, 1) }) {
        val g = go(1, 2.4); val p = spot(mix(196, 152, g), mix(140, 142, g))
        person(Cast.meiGrandma, 220, 192, dir = -1, s = 1.3, turn = .55, face = Face.HAPPY, far = reach(p.x + 8, p.y), near = reach(p.x + 12, p.y + 4), lean = 6)
        person(meiRed, 104, 194, s = 1.45, turn = .7, face = if (g < 1) Face.SMILE else Face.HAPPY, far = reach(p.x - 9, p.y + 2), near = reach(p.x - 12, p.y + 5), lean = 12 * bump(2.6, 4.4))
        redPacket(p.x, p.y - 4, 1.35 + .2 * bump(2.4, 3)); if (g >= 1) { sparkles(p.x, p.y - 6, 32, 28, 6); hearts(160, 80, 3, from = 3) }
    },
    scene("It is Deepavali. Ravi lights a lamp.", 6.5, { nightSky(); box(0, 0, 320, 200, 0x3A2A55, a = .55); box(0, 150, 320, 50, 0x6E4A5E); box(0, 148, 320, 3, 0x8A6078)
        // A kolam of coloured rice.
        at(190, 180, 1, 0, sy = .35f) { for (i in 0..7) at(0, 0, 1, i * 45) { oval(0, -30, 11, 18, FUN[i % 6]); circ(0, -50, 4, 0xFFFFFF) }; circ(0, 0, 18, 0xFFC83D); circ(0, 0, 10, 0xE5484D) } }) {
        val lit = go(2, 2.5); val back = go(2.8, 3.6)
        for (i in 0..5) diya(28 + i * 53, 156, .8, pop(3 + i * .25))
        val hand = spot(mix(mix(140, 176, go(.8, 1.8)), 140, back), mix(mix(134, 160, go(.8, 1.8)), 140, back))
        person(raviGold, 112, 194, s = 1.4, legs = Legs.KNEEL, turn = .8, lean = 10 * (1 - back), face = if (back < 1) Face.SMILE else Face.HAPPY, far = reach(hand), look = 1)
        diya(194, 184, 1.7, lit)
        if (back < 1) { line(hand.x, hand.y, hand.x + 24, hand.y - 4, 2, 0xE8D0A0); at(hand.x + 25, hand.y - 5, .7, wob(2, 6)) { svg("M0 0C-4 -3 -2 -7 0 -11C2 -7 4 -3 0 0Z", 0xFF9A1F); glow(0, -5, 16, 0xFFC04A, .6) } }
        if (back >= 1) { firework(80, 50, 26, 0xFFC83D, 3.8); firework(240, 44, 30, 0x7FE0C0, 4.4) }
    },
    scene("Friends come to eat. Everyone is happy!", 7, { living(0xF7DDB8, night = true); for (i in 0..5) at(26 + i * 54, 12) { poly(FUN[i], -10, -4, 10, -4, 0, 14) } }) {
        val c = Cast
        person(c.raviAyah, 160, 178, turn = 0, s = 1, face = Face.HAPPY, near = arm(-20, 70), far = arm(20, -70))
        val seats = listOf(Triple(c.adam, 56, 0f), Triple(raviGold, 112, .5f), Triple(meiRed, 212, 1f), Triple(ninaRaya, 266, 1.5f))
        for ((i, s) in seats.withIndex()) {
            val p = go(s.third, s.third + 1.6f); val left = i < 2; val x = mix(if (left) -40 else 360, s.second, p); val eat = bite(.6f + i * .06f)
            if (p < 1) person(s.first, x, 188, dir = if (left) 1 else -1, legs = Legs.WALK, s = 1.2, face = Face.HAPPY)
            else person(s.first, x, 196, dir = if (left) 1 else -1, turn = .2, s = 1.2, seat = 22, face = if (t > 5.4) Face.LAUGH else if (eat > .7) Face.OPEN else Face.CHEW, far = if (t > 5.4) arm(130 + wob(1.4, 12, i * .2), 10) else reach(x + (if (left) 1 else -1) * mix(20, 8, eat), mix(152, 142, eat)), shadow = false)
        }
        table(160, 204, 290, 46, cloth = 0xFFF3D6); chickenRice(70, 156, .75); cookies(122, 156, .65); burger(160, 150, .9); at(204, 156) { bananas(0, -8, 1) }; plate(256, 156, .75); cake(256, 154, .8)
        if (t > 5) confetti(5)
    },
)
