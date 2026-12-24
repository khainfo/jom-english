package com.jomenglish.app.ui.story

private val nina = Cast.uniform(Cast.nina)
private val adam = Cast.uniform(Cast.adam)

fun school1() = listOf(
    scene("This is Nina.", 4, { meadow(); for (i in 0..8) flower(30 + i * 33, 176 + (i % 3) * 9, .8, FUN[i % 6]) }) {
        comes(nina, -20, 160, 184, 0, 1.8, 1.6, face = Face.HAPPY) {
            person(nina, 160, 184, turn = 0, s = 1.6, face = if (t < 3.2f) Face.HAPPY else Face.SMILE, far = wave(), tilt = wob(.6, 4))
            sparkles(160, 100, 70, 50, 6)
        }
    },
    scene("Nina is at school.", 5, { schoolFront() }) {
        line(284, 148, 284, 52, 2, 0x9AA2B0); at(285, 54, 1, 0, sx = 1.2f + wob(.8, .08)) { at(15, 10) { flagMalaysia(0, wob(.8, 1)) } }
        person(Cast.uniform(Cast.meiLing), 340 - t * 26, 158, dir = -1, legs = Legs.WALK, s = .7)
        person(Cast.uniform(Cast.ravi), -40 + t * 28, 156, legs = Legs.WALK, s = .7)
        comes(nina, -20, 160, 190, .3, 2.8, 1.3) { person(nina, 160, 190, turn = 0, s = 1.3, face = Face.HAPPY, far = wave()) }
    },
    scene("Nina has a bag. The bag is red.", 5, { schoolFront(); fade(0, 0, 320, 200, 0xFFFFFF, 0xFFFFFF, .25, .1) }) {
        val up = go(.8, 1.8)
        val bx = 160; val by = mix(192, 186, up)
        person(nina, 160, 192, turn = 0, s = 1.7, face = if (up < 1) Face.SMILE else Face.HAPPY, near = reach(140, by - 34), far = reach(180, by - 34), look = 0)
        glow(bx, by - 25, 60 * go(2, 3), 0xFF6A5A, .35)
        schoolBag(bx, by + 6 - hop(1.2, 5) * go(2, 2.4), 1.25 + .15 * bump(2, 2.8))
        if (t > 2.2f) sparkles(bx, by - 26, 55, 35, 7, 0xFFFFFF)
    },
    scene("In the bag, there are two books and a pencil.", 6, { classroom(); box(0, 170, 320, 30, 0xC98F5E); box(0, 168, 320, 4, 0xE0A878) }) {
        person(nina, 60, 188, turn = .7, s = 1.45, face = if (t < 1) Face.SMILE else Face.HAPPY, far = arm(80 + wob(.8, 8), 10), near = arm(20, 60))
        box(0, 172, 130, 28, 0xC98F5E); box(0, 168, 320, 4, 0xE0A878)
        val a = pop(1); val b = pop(2.2); val c = pop(3.4)
        clip(120, 0, 200, 150) {
            if (a > 0) book(168, 176 - a * 90, 1.6, -14, 0x3F87D9)
            if (b > 0) book(212, 176 - b * 100, 1.6, 0, 0x57B368)
            if (c > 0) pencil(256, 176 - c * 92, 1.7, 12)
        }
        schoolBag(212, 188, 1.9, open = 1f)
        if (a > .9f) sparkles(212, 80, 80, 40, 5)
    },
)

fun school2() = listOf(
    scene("This is Adam. Adam is in class.", 5, { classroom() }) {
        person(Cast.uniform(Cast.meiLing), 262, 176, s = 1.1, dir = -1, seat = 20, legs = Legs.SIT); desk(238, 184, 54, 30)
        comes(adam, -20, 130, 186, 0, 2, 1.4) {
            person(adam, 130, 186, turn = 0, s = 1.4, face = Face.HAPPY, far = wave())
        }
        openBook(238, 148, .7)
    },
    scene("Adam has a pen. The pen is blue.", 5, { classroom() }) {
        val up = go(.8, 1.7)
        val j = person(adam, 130, 194, turn = .15, s = 1.7, face = if (up < 1) Face.SMILE else Face.HAPPY, far = arm(mix(20, 128, up), 12))
        if (up >= 1) glow(j.far.x + 14, j.far.y - 26, 34, 0x4C8DF0, .5)
        pen(j.far.x + 3, j.far.y - 18 * up, 1.7 + .5 * up, 180 + 12 * up + wob(.6, 5) * up)
        if (up >= 1) sparkles(j.far.x + 4, j.far.y - 22, 40, 34, 6, 0x9CC6FF)
    },
    scene("Where is the ruler? Is it on the chair?", 6, { classroom() }) {
        chair(236, 188, 1.7)
        val at = mix(30, 168, go(0, 2.2))
        if (t < 2.2f) person(adam, at, 190, s = 1.4, legs = Legs.WALK, face = Face.THINK, look = wob(.9, 2), near = arm(125, 40))
        else {
            val j = person(adam, 168, 190, s = 1.4, turn = .8, face = if (t < 3.6) Face.WOW else Face.SAD, lean = 14 * go(2.2, 3), far = arm(70, 0), near = arm(if (t < 3.6) 20 else 120, if (t < 3.6) 60 else 45))
            if (t > 2.8f) at(240, 128, 1 + .1 * wob(1, 1)) { ghost(.55f) { ruler(0, 0, .8) }; write("?", 0, -8, 18, 0xE5484D, 3) }
            if (t > 4) no(242, 146, 12, pop(4))
        }
        if (t < 2.6) bubble(at + 36, 60, 30, 20, spot(at + 14, 100), pop(.3), think = true) { ruler(0, 0, .85, -12) }
    },
    scene("No! It is in the bag. Thank you, teacher!", 6.5, { classroom() }) {
        val r = pop(2.2)
        val j = person(Cast.teacher, 236, 192, dir = -1, turn = .6, s = 1.15, face = Face.TALK, far = arm(if (t < 2) 55 else 30, 5))
        if (r > 0) { clip(100, 0, 130, 160) { ruler(168, 172 - 58 * r, 1.1, 76) } }
        schoolBag(168, 188, 1.25, open = 1f)
        person(adam, 92, 190, turn = .7, s = 1.4, face = if (t < 2.2) Face.WOW else Face.LAUGH, far = if (t < 2.2) arm(40, 30) else reach(130, 130), near = if (t > 3.8) arm(150 + wob(1.6, 14), 0) else null, lean = if (t > 4.6) 10 * bump(4.6, 5.8) else 0)
        if (t > 3.8f) hearts(110, 76, 3, from = 3.8)
        if (r > 0) sparkles(168, 100, 26, 26, 5)
    },
)

fun market1() = listOf(
    scene("Mei Ling is at the pasar malam with Mum.", 5, { nightMarket() }) {
        val x = mix(-20, 150, lin(0, 3.2)); val go = t < 3.2f
        person(Cast.meiMum, x + 32, 186, legs = if (go) Legs.WALK else Legs.STAND, s = 1.1, face = Face.HAPPY, near = reach(x + 18, 140), far = if (go) null else arm(100, 10))
        person(Cast.meiLing, x, 188, legs = if (go) Legs.WALK else Legs.STAND, s = 1.15, face = Face.WOW, far = reach(x + 18, 140), look = 1, near = if (go) null else arm(-140 + wob(1.5, 16), 0), turn = .5)
        smoke(276, 104, 1.4); smoke(30, 104, 1.2)
        for (i in 0..3) { apple(258 + i * 14, 108, .6); bananas(8 + i * 18, 106, .6) }
    },
    scene("She sees bananas. They are yellow.", 5, { nightMarket(false); stall(150, 176, 150, 0xFFC22E); glow(225, 90, 90, 0xFFD27A, .35) }) {
        for (i in 0..4) { val h = if (t > 2) hop(1.2, 4, i * .2) else 0f; bananas(172 + i * 27, 128 - h, 1.25) }
        for (i in 0..3) { bananas(185 + i * 27, 116 - (if (t > 2) hop(1.2, 4, i * .2 + .5) else 0f), 1.2) }
        if (t > 2) { glow(225, 122, 90, 0xFFE94A, .45); sparkles(225, 116, 70, 24, 8, 0xFFF6A0) }
        comes(Cast.meiLing, -20, 104, 190, 0, 1.6, 1.4) { person(Cast.meiLing, 104, 190, s = 1.4, turn = .7, face = if (t < 2.4) Face.WOW else Face.HAPPY, far = arm(100 + wob(1, 5), 0), look = 1) }
    },
    scene("She sees fish. The fish is big.", 5, { nightMarket(false); stall(140, 176, 170, 0x3F87D9); glow(225, 90, 90, 0xFFD27A, .3); box(150, 134, 150, 10, 0xDDF0F8, 3) }) {
        val g = 1 + 1.35 * go(1.6, 2.8)
        for (i in 0..11) circ(156 + i * 13, 137 + (i % 2) * 4, 5, 0xF4FBFF)
        if (g < 1.5) { fish(262, 130, .8, 4); fish(182, 131, .8, -4) }
        fish(224, 124 - g * 3, 1.2 * g, wob(.8, 5))
        comes(Cast.meiLing, -20, 96, 190, 0, 1.4, 1.4) { person(Cast.meiLing, 96, 190, s = 1.4, turn = .7, face = if (t < 1.8) Face.SMILE else Face.WOW, look = 1, near = if (t > 2.4) arm(-60 - wob(1, 8), -10) else null, far = if (t > 2.4) arm(75 + wob(1, 8), 10) else null) }
    },
    scene("Mei Ling likes cake. Yum, yum!", 6, { nightMarket() }) {
        val b = if (t < 1.2f) 0f else bite(.55)
        val hand = between(spot(186, 142), spot(172, 118), b)
        person(Cast.meiLing, 160, 194, s = 1.75, turn = .1, face = if (t < 1.2) Face.HAPPY else if (b > .8f) Face.OPEN else Face.CHEW, near = reach(144, 154), far = reach(hand), look = 0)
        at(154, 154) { cake(0, 0, 1.25) }
        spoon(hand.x - 2, hand.y - 2, .9, -50)
        if (b in .05f..0.95f) circ(hand.x - 8, hand.y - 6, 3, 0xF9DFA6)
        if (t > 1) hearts(160, 60, 4)
    },
)

fun market2() = listOf(
    scene("Ravi and Ayah go to the pasar malam.", 5, { nightMarket() }) {
        val p = lin(0, 4); val x = mix(-30, 170, p); val w = if (p < 1) Legs.WALK else Legs.STAND
        person(Cast.raviAyah, x + 34, 186, legs = w, s = 1.1, near = reach(x + 20, 140), face = Face.HAPPY)
        person(Cast.ravi, x, 188, legs = w, s = 1.15, far = reach(x + 20, 140), face = Face.HAPPY)
        for (i in 0..3) { corn(258 + i * 15, 104, .6); apple(10 + i * 18, 108, .6) }
        smoke(286, 98, 1.4)
    },
    scene("Ayah buys a burger.", 6, { nightMarket(false); stall(178, 176, 134, 0xE5484D); glow(245, 90, 90, 0xFFD27A, .35) }) {
        person(Cast.meiMum.copy(apron = 0xFFFFFF, top = 0xFFC83D), 262, 178, s = 1, dir = -1, face = Face.TALK, shadow = false, far = arm(if (t in 1.5f..3.6f) 70 else 25, 15))
        box(178, 142, 134, 34, 0xA87043); box(178, 140, 134, 6, 0xC98F56, 1); for (i in 0..2) burger(284 - i * 24 + 6, 132, .8)
        val pay = go(.8, 1.6); val got = go(2.4, 3.2); val eat = go(3.8, 4.4)
        val hand = if (t < 2.2) spot(mix(150, 192, pay), 116) else between(spot(200, 122), spot(150, mix(118, 100, eat)), got)
        person(Cast.ravi, 78, 188, s = 1.2, turn = .7, face = Face.WOW, look = 1)
        person(Cast.raviAyah, 128, 188, s = 1.15, turn = .6, far = reach(hand), face = if (eat >= 1) Face.CHEW else Face.HAPPY)
        if (t < 2.2) money(hand.x + 6, hand.y - 4, .8, -10) else burger(hand.x + 4, hand.y - 6, 1.05)
        if (t > 4.4f) hearts(142, 52, 3, from = 4.4)
    },
    scene("Ravi buys corn. The corn is hot!", 6, { nightMarket(false); stall(190, 176, 124, 0x57B368); glow(250, 90, 90, 0xFFD27A, .35) }) {
        for (i in 0..5) corn(208 + i * 17, 128, .85); smoke(230, 112, 1.3); smoke(270, 112, 1.3)
        val got = go(1, 2); val hot = t > 2.6f; val blow = t > 4.2f
        val hand = if (hot && !blow) spot(150 + wob(3.4, 7), 132 - hop(3.4, 12)) else between(spot(176, 134), spot(146, 134), got)
        person(Cast.ravi, 118, 192, s = 1.6, turn = .45, face = if (blow) Face.KISS else if (hot) Face.SCARED else Face.HAPPY, far = reach(hand), near = if (hot) reach(132 + (if (blow) 0f else wob(3.4, 6, .3)), 138) else null)
        corn(hand.x + (if (hot && !blow) 0f else 3f), hand.y - 14 - (if (hot && !blow) hop(3.4, 9) else 0f), 1.4, 8)
        smoke(hand.x + 4, hand.y - 40, 1.6, a = .95, n = 4)
        if (blow) for (i in 0..2) { val f = (t * 1.5f + i / 3f) % 1f; line(132 + f * 10, 104 + i * 2, 137 + f * 14, 103 + i * 2, 1.4, 0xFFFFFF, 1 - f) }
    },
    scene("Ravi is happy.", 4.5, { nightMarket() }) {
        val h = hop(1.4, 16)
        val j = person(Cast.ravi, 160, 190 - h, s = 1.6, turn = 0, face = Face.LAUGH, near = arm(-150 + wob(1.4, 10), 0), far = arm(150 - wob(1.4, 10), 0), legs = if (h > 4) Legs.APART else Legs.STAND, shadow = false)
        oval(160, 191, 24 - h * .6, 4 - h * .1, 0x1B1440, .25)
        corn(j.far.x + 2, j.far.y - 18, 1.1, 10)
        hearts(100, 100, 3); hearts(222, 96, 3); sparkles(160, 90, 90, 60, 8)
    },
)
