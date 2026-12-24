package com.jomenglish.app.ui.story

private fun Stage.porchHouse() {
    stormSky(); cloud(60, 24, 1.3f, 0x8796A3); cloud(150, 16, 1.5f, 0x7A8996); cloud(270, 20, 1.4f, 0x8796A3)
    hills(116, 0x7DB07C); grass(146, 0x74AC62); tree(28, 152, .95f, 0x47935A)
    // House.
    box(176, 50, 150, 110, 0xE9B872); for (i in 0..9) line(176, 60 + i * 10, 320, 60 + i * 10, .9f, 0xD29C55)
    svg("M156 58L186 14L330 14L330 58Z", 0xA8503C); svg("M165 46L330 46M172 34L330 34M180 23L330 23", 0x8E3F2F, 1.5f)
    box(156, 56, 170, 5, 0x8E3F2F, 2)
    box(276, 82, 34, 34, 0x7E5636, 2); box(279, 85, 28, 28, 0xFFE9A8); line(293, 85, 293, 113, 2, 0x7E5636); line(279, 99, 307, 99, 2, 0x7E5636); box(272, 115, 42, 4, 0x7E5636, 1)
    // The room behind the door.
    box(204, 74, 50, 86, 0x7E5636, 2); fade(208, 78, 42, 82, 0xFFEFC2, 0xFFD990); box(208, 148, 42, 12, 0xC98F5E); picture(222, 86, 15, 12)
    // Path and step.
    svg("M0 164L320 160L320 200L0 200Z", 0xD8C6A2); svg("M0 165L320 161", 0xBFA97F, 2)
    box(196, 158, 66, 6, 0xB7A07A, 2)
    oval(70, 190, 26, 4.5f, 0x9FC4D6); oval(150, 194, 18, 3, 0x9FC4D6)
}

fun kampung2() = listOf(
    scene("It is hot. The sun is big.", 5, { kampung(); fade(0, 0, 320, 200, 0xFFD27A, 0xFFE9A8, .35, .1) }) {
        sun(210, 64, 16 + 26 * go(.4, 1.8), face = true)
        for (i in 0..5) line(20 + i * 56, 140 + wob(1, 2, i * .2), 44 + i * 56, 140 + wob(1, 2, i * .2 + .4), 1.6, 0xFFFFFF, .35)
        person(Cast.adam, 92, 190, s = 1.45, turn = .3, face = if (t < 1.8) Face.SMILE else Face.OPEN, far = reach(112 + wob(2.2, 5), 128), near = reach(80, 106), look = 1)
        for (i in 0..3) { val f = (t * .9f + i / 4f) % 1f; oval(76 + i * 11, 98 + f * 26, 1.8, 3, 0x8FD6F5, 1 - f) }
    },
    scene("Adam sits under a tree.", 5, { kampung(); sun(60, 34, 14) }) {
        at(214, 184, 1, wob(.3, .8)) { tree(0, 0, 1.75) }
        oval(200, 186, 66, 8, 0x1B1440, .16)
        val sit = go(2.4, 3)
        comes(Cast.adam, -20, 172, 188, 0, 2.4, 1.3) {
            if (sit < 1) person(Cast.adam, 172, 188, s = 1.3, turn = .4, legs = Legs.STAND, seat = mix(18, 5, sit), nearFoot = reach(162, 187), farFoot = reach(184, 187))
            else person(Cast.adam, 172, 188, s = 1.3, turn = .1, legs = Legs.FLOOR, face = Face.HAPPY, near = arm(-20, 60), far = arm(20, -60), tilt = wob(.3, 4))
        }
        leaves(4, 26)
    },
    scene("Oh no! Rain!", 4.5, { kampung(); val d = 1f; fade(0, 0, 320, 200, 0x55687C, 0x8FA3B0, .8 * d, .3) }) {
        val c = go(0, 1.4)
        cloud(mix(-60, 70, c), 30, 1.7, 0x6E7E8C); cloud(mix(380, 230, c), 26, 1.9, 0x64737F); cloud(mix(-90, 150, c), 20, 1.8, 0x5A6874)
        tree(262, 178, 1.4, 0x47935A)
        if (t > 1.2) rain(go(1.2, 1.8))
        if (t > 2.6 && t < 2.85 || t > 3.6 && t < 3.75) { box(0, 0, 320, 200, 0xFFFFFF, a = .35); svg("M96 46L82 76L94 74L84 104L112 66L99 68L108 46Z", 0xFFE36B) }
        person(Cast.adam, 170, 190, s = 1.5, turn = .1, face = if (t < 1.2) Face.WOW else Face.SCARED, near = if (t > 1.4) reach(150, 88) else arm(-40, 0), far = if (t > 1.4) reach(190, 88) else arm(40, 0), wet = go(1.6, 3.6) * .8, lean = if (t > 1.4) wob(1.4, 2) else 0)
    },
    scene("Adam runs to the house. He is wet!", 7.5, { porchHouse() }) {
        val run = lin(.2, 2.7); val ax = mix(-24, 214, run)
        val climb = go(2.7, 3.2); val open = go(3.2, 3.9); val into = go(4.0, 5.0); val turn = go(5.0, 5.4)
        // Wet shoe marks stay where he stepped.
        for (i in 0..11) { val fx = i * 19f + 2; if (ax > fx + 6) footprint(fx, 178 + (i % 2) * 7, 0x6B6A6A, .75f * (1 - .25f * lin(5, 9))) }
        if (climb > .6f) { footprint(216, 161, 0x6B6A6A, .65f); if (into > .4f) footprint(224, 163.5, 0x6B6A6A, .65f) }
        if (into > .5f) { footprint(222, 153, 0x6E4526, .7f); footprint(230, 156, 0x6E4526, .7f) }
        if (t < 2.7f) splash(if (ax < 110) 70 else 150, 190, 13, if (ax < 110) lin(.95, 1.45) else lin(1.75, 2.25))
        val inside = into > 0f
        val adam: Stage.() -> Unit = {
            when {
                run < 1f -> person(Cast.adam, ax, 180, legs = Legs.RUN, face = Face.OPEN, turn = .8, wet = 1)
                climb < 1f -> person(Cast.adam, mix(214, 217, climb), mix(180, 162, climb), legs = Legs.WALK, step = climb, face = Face.OPEN, turn = .7, wet = 1)
                !inside -> person(Cast.adam, 217, 162, face = Face.OPEN, turn = .8, wet = 1, far = reach(238, 122))
                into < 1f -> person(Cast.adam, mix(217, 229, into), mix(162, 157, into), legs = Legs.WALK, step = into * 1.5f, s = mix(1, .97, into), wet = 1, back = into in .1f..0.99f, turn = .2)
                else -> person(Cast.adam, 229, 157, turn = 0, s = .97, wet = 1, face = if (t < 6.4f) Face.WOW else Face.LAUGH, near = arm(-30 - bump(5.4, 6.4) * 60, -10), far = arm(30 + bump(5.4, 6.4) * 60, 10), tilt = if (t < 6.4f) wob(3, 5) else 0f)
            }
        }
        if (inside) clip(208, 60, 42, 104) { adam() }
        if (turn >= 1f) { oval(229, 158, 13 * go(5.4, 7), 2.4f * go(5.4, 7), 0x9FD6EE, .8f); if (t < 6.4f) for (i in 0..5) { val f = (t * 2 + i / 6f) % 1f; circ(229 + (if (i % 2 == 0) -1 else 1) * (12 + f * 9), 100 - f * 12 + f * f * 26, 1.7f, 0xBDE8FF, 1 - f) } }
        // The door swings into the house.
        val w = mix(42, 6, open)
        box(208, 78, w, 82, blend(0x4C8C7A, 0x2F6255, open), 1); if (open < .7f) { box(208 + w * .15f, 86, w * .7f, 28, 0x5FA391, 1); box(208 + w * .15f, 120, w * .7f, 30, 0x5FA391, 1) }
        circ(208 + w * .86f, 122, 2.2f, 0xFFD23F)
        if (!inside) adam()
        rain()
        // The eaves keep him dry inside.
    },
)

fun kampung1() = listOf(
    scene("Nina visits Tok Wan in the kampung.", 5.5, { kampung(); stiltHouse(196, 164, 1.2) }) {
        val meet = t > 2.8f
        person(Cast.tokWan, 214, 188, dir = -1, turn = .5, s = 1.1, face = Face.HAPPY, far = if (meet) arm(70, 10) else arm(140 + wob(1.4, 16), 8), near = if (meet) arm(60, 14) else null)
        comes(Cast.nina, -20, 172, 190, 0, 2.8, 1.2, run = true, face = Face.HAPPY) { person(Cast.nina, 172, 190, s = 1.2, turn = .8, face = Face.HAPPY, far = arm(100, 8), near = arm(88, 8), tilt = 5) }
        if (meet) hearts(196, 92, 4, from = 2.8)
    },
    scene("Tok Wan has a cat. The cat is black.", 5.5, { kampung(); stiltHouse(210, 160, 1.05) }) {
        val arrive = go(.4, 2)
        person(Cast.tokWan, 104, 190, s = 1.3, turn = .5, face = Face.HAPPY, lean = 12 * go(2, 2.6), far = if (t > 2.4) reach(144 + wob(.9, 6), 128) else arm(40, 10), look = 1)
        if (arrive < 1) cat(mix(330, 172, arrive), 190, 1.7, -1, pose = Cat.WALK) else { cat(168, 190, 1.75, -1, happy = t > 2.8); if (t > 3) hearts(170, 118, 3, from = 3) }
        if (arrive >= 1) sparkles(168, 156, 40, 36, 5)
    },
    scene("There are three hens. Cluck, cluck!", 5.5, { kampung(); fence(0, 152, 32, 0xD9B48A, 20) }) {
        for (i in 0..2) {
            val a = .3f + i * .7f; val to = 76 + i * 84; val p = lin(a, a + 1.4f); val x = mix(-40, to, p)
            val peck = if (p >= 1) (((t * 1.1f + i * .37f) % 2f).let { if (it < .7f) kotlin.math.sin(it / .7f * 3.14f) else 0f }) else 0f
            hen(x, 186 - (i % 2) * 14, 1.7, 1, listOf(0xF3EDE2, 0xC9743A, 0x8A5A3C)[i], peck, if (p < 1) x / 26 else 0f)
            if (p >= 1) { write("${i + 1}", to, 104 - (i % 2) * 14 - 12 * bump(a + 1.4, a + 2), 17, 0xFFFFFF, 4); if (peck < .1f && t > 3) noise(to + 26, 142 - (i % 2) * 14, -10, 0xFFFFFF, .8) }
        }
        for (i in 0..14) oval(60 + scatter(i, 3) * 230, 178 + scatter(i, 2) * 14, 1.4, .8, 0xF7D77E)
    },
    scene("A cow says moo. Nina laughs.", 6, { kampung(); fence(0, 150, 32, 0xD9B48A, 20) }) {
        val moo = if (t in 1f..2.6f) bump(1, 2.6).coerceAtMost(.8f) * 1.2f else 0f
        cow(110, 188, 1.6, 1, moo)
        if (moo > .1f) { noise(186, 122, 0, 0xFFFFFF, 1.5); bubble(212, 60, 38, 18, spot(180, 108), pop(1.1)) { write("MOO!", 0, 7, 14, 0x33222A) } }
        val l = t > 2.6f
        person(Cast.nina, 262, 192, dir = -1, s = 1.4, turn = .4, face = if (l) Face.LAUGH else if (moo > .1f) Face.WOW else Face.SMILE, near = if (l) reach(266, 146) else null, far = if (l) reach(250, 146) else null, lean = if (l) wob(2.6, 4) else 0, tilt = if (l) -6 else 0)
    },
)

fun beach1() = listOf(
    scene("Mei Ling and Ravi go to the beach.", 5, { beach(); palm(292, 160, 1.1, 8) }) {
        waves(98)
        val p = lin(0, 3.6); val x = mix(-60, 130, p); val l = if (p < 1) Legs.WALK else Legs.STAND; val f = Face.HAPPY
        person(Cast.meiLing, x + 44, 184, s = 1.25, legs = l, face = f, far = if (p < 1) null else wave(), turn = if (p < 1) .7 else .2)
        val j = person(Cast.ravi, x, 190, s = 1.25, legs = l, face = f, near = if (p < 1) null else wave().let { arm(-150 + wob(1.5, 18), 0) }, turn = if (p < 1) .7 else .2, far = arm(12, 6))
        bucket(j.far.x, j.far.y + 18, .9)
        for (i in 0..8) if (x > i * 20 - 30) footprint(i * 20 - 34, 189 + i % 2 * 4, 0xCDA660, .7)
    },
    scene("The sea is blue.", 5, { daySky(); cloud(70, 28); cloud(240, 22, 1.1) }) {
        fade(0, 78, 320, 100, 0x1F6FD0, 0x4FC0EE)
        waves(92, 6, 0xBFE8FF, .8, 13)
        ship(mix(60, 250, lin(0, 12)), 92, .3)
        val s = wob(.22, 9)
        at(0, 162 + s) { svg("M0 0C40 -8 80 8 120 0C160 -8 200 8 240 0C270 -6 300 4 320 0L320 60L0 60Z", 0xFFFFFF, a = .9); svg("M0 7C40 -1 80 15 120 7C160 -1 200 15 240 7C270 1 300 11 320 7L320 60L0 60Z", 0xF6DDA0) }
        for (i in 0..2) bird(((t * 22 + i * 60) % 380) - 30, 40 + i * 13, .6, 1, 0xFFFFFF)
        sparkles(160, 110, 150, 26, 10, 0xFFFFFF)
        starfish(60, 190); starfish(262, 193)
    },
    scene("Ravi sees a crab. The crab is red.", 5.5, { beach() }) {
        waves(98)
        val c = go(.4, 2)
        crab(mix(340, 214, c) + (if (c >= 1) wob(.45, 14) else 0f), 188, 1.7)
        if (t > 2.4) sparkles(214, 160, 50, 30, 6, 0xFFC0B0)
        person(Cast.ravi, 96, 190, s = 1.45, turn = .75, face = if (t < 1.4) Face.SMILE else Face.WOW, far = if (t > 1.8) arm(78 + wob(1, 4), 0) else null, lean = 10 * go(1.8, 2.4), look = 1)
        if (t in 1.6f..2.6f) write("!", 118, 74, 20, 0xE5484D, 4)
    },
    scene("Mei Ling finds a big shell.", 5.5, { beach() }) {
        waves(98)
        val dig = t < 2.2f; val up = go(2.2, 3.2)
        oval(176, 190, 26, 5, 0xD9B870)
        if (dig) { person(Cast.meiLing, 130, 190, s = 1.4, legs = Legs.KNEEL, turn = .8, lean = 14, far = reach(160 + wob(2.4, 5), 178 - hop(2.4, 6)), near = reach(150 - wob(2.4, 5), 178)); for (i in 0..5) { val f = (t * 2.4f + i / 6f) % 1f; circ(166 - f * 30 - i * 2, 184 - 60 * f * (1 - f), 2, 0xE5C07A, 1 - f) }; shell(178, 186 - t * 3, 1.5) ; box(140, 190, 80, 14, 0xF2D797) }
        else { val y = mix(178, 160, up); person(Cast.meiLing, 146, 192, s = 1.5, turn = .1, face = Face.HAPPY, near = reach(128, y), far = reach(164, y)); glow(146, y - 12, 50 * up, 0xFFF1C0, .7); shell(146, y - 10, 1.5 + .3 * up, wob(.5, 5)); sparkles(146, y - 10, 46, 32, 7) }
    },
)

private fun Stage.starfish(x: N, y: N) = star(x, y, 7, 0xFF8A5A, 10)

fun beach2() = listOf(
    scene("Adam has a ball.", 4.5, { beach(); palm(30, 160, 1.1, -6) }) {
        waves(98)
        val h = hop(.9, 62)
        val up = h > 30
        person(Cast.adam, 160, 192, s = 1.5, turn = .1, face = if (up) Face.WOW else Face.HAPPY, near = arm(if (up) -120 else -150, -20), far = arm(if (up) 120 else 150, 20), look = 0)
        beachBall(160, 68 - h * .7, 18, t * 130)
        sparkles(160, 70, 60, 34, 4)
    },
    scene("Nina has a bucket.", 5, { beach(); palm(292, 160, 1.1, 8) }) {
        waves(98)
        val up = go(2, 2.8)
        comes(Cast.nina, -20, 150, 192, 0, 1.8, 1.5, face = Face.HAPPY) {
            val j = person(Cast.nina, 150, 192, s = 1.5, turn = .15, face = Face.HAPPY, far = arm(mix(15, 95, up), mix(6, 30, up)))
            bucket(j.far.x, j.far.y + 24 + wob(.8, 1.5), 1.5); if (up >= 1) sparkles(j.far.x, j.far.y + 14, 34, 28, 6)
        }
    },
    scene("They play in the sand.", 6, { beach() }) {
        waves(98)
        val g = go(.5, 4)
        at(160, 190, 1, 0, sy = .15f + .85f * g) { sandCastle(0, 0, 1.6) }
        val f = (t * 1.3f) % 1f
        val j = person(Cast.adam, 86, 192, s = 1.3, legs = Legs.KNEEL, turn = .8, lean = 8, face = Face.HAPPY, far = reach(112, 160 + wob(1.3, 10)))
        spade(j.far.x + 4, j.far.y + 10, 1, -50)
        val k = person(Cast.nina, 236, 192, s = 1.3, dir = -1, legs = Legs.KNEEL, turn = .8, lean = 8, face = Face.HAPPY, far = reach(208, 150 - wob(1.3, 8)))
        at(k.far.x - 2, k.far.y + 8, .8, -100) { bucket(0, 0, 1, sand = true) }
        for (i in 0..5) { val q = (f + i / 6f) % 1f; circ(k.far.x - 14 - i, k.far.y + q * 26, 1.8, 0xE5C07A, 1 - q * .5) ; circ(118 + q * 24, 158 - 50 * q * (1 - q), 1.6, 0xE5C07A, 1 - q) }
        bucket(56, 194, 1)
    },
    scene("They are happy. Time to go home!", 6, { fade(0, 0, 320, 200, 0xFF9E6B, 0xFFE0A8); circ(236, 88, 26, 0xFFF1B0); fade(0, 88, 320, 50, 0xE98A6B, 0xF7B98A); svg("M0 139C60 131 110 145 170 137C230 131 270 143 320 135L320 200L0 200Z", 0xEBC78C); sandCastle(70, 168, .9) }) {
        waves(98, 3, 0xFFF1D0, .6)
        val off = lin(2.2, 5.6)
        if (t < 2.2) { val h = hop(1.6, 12); person(Cast.adam, 134, 188 - h, s = 1.3, turn = 0, face = Face.LAUGH, near = arm(-150), far = arm(150)); person(Cast.nina, 190, 188 - hop(1.6, 12, .4), s = 1.3, turn = 0, face = Face.LAUGH, near = arm(-150), far = arm(150)) }
        else { val x = mix(0, 92, off); val l = if (off < 1) Legs.WALK else Legs.STAND; val a = person(Cast.adam, 134 + x, 188, s = 1.3, legs = l, face = Face.HAPPY, near = arm(-30, 10)); val b = person(Cast.nina, 190 + x, 188, s = 1.3, legs = l, face = Face.HAPPY, far = arm(14, 6)); beachBall(a.near.x - 8, a.near.y + 2, 11, t * 30); bucket(b.far.x, b.far.y + 18, 1)
            for (i in 0..12) if (i * 16 < x) footprint(136 + i * 16, 189 + i % 2 * 5, 0xBF9850, .7) }
    },
)
