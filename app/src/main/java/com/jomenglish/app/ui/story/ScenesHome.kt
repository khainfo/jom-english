package com.jomenglish.app.ui.story

fun home1() = listOf(
    scene("This is Nina's family.", 5.5, { living(); sofa(160, 162, s = 1.7) }) {
        val c = Cast
        val hop = if (t > 3.2f) hop(1.3, 5) else 0f
        person(c.ayah, mix(-30, 108, go(.2, 1.4)), 186, turn = 0, s = 1.15, face = Face.HAPPY, legs = if (t < 1.4) Legs.WALK else Legs.STAND, near = if (t > 3) arm(-120 + wob(1.4, 14), -10) else null)
        person(c.mum, mix(350, 206, go(.6, 1.8)), 186, dir = if (t < 1.8) -1 else 1, turn = if (t < 1.8) .6 else 0, s = 1.12, face = Face.HAPPY, legs = if (t < 1.8) Legs.WALK else Legs.STAND, near = arm(26, 50), far = arm(-20, -60))
        if (t > .6) person(c.baby, mix(350, 204, go(.6, 1.8)), 160, turn = 0, s = 1.05, face = Face.SMILE, shadow = false)
        person(c.nina, 156, 194 - hop + 120 * (1 - go(1.6, 2.4)), turn = 0, s = 1.2, face = Face.LAUGH, near = arm(-100, -20), far = arm(100, 20))
        person(c.brother, mix(-60, 60, go(1, 2.4)), 194, turn = if (t < 2.4) .6 else 0, s = 1.1, legs = if (t < 2.4) Legs.WALK else Legs.STAND, face = Face.HAPPY, near = if (t > 3) wave().let { arm(-118 + wob(1.5, 12), -26) } else null)
        if (t > 2.6) hearts(160, 60, 5, from = 2.6)
    },
    scene("This is Ayah. He is tall.", 5, { living() }) {
        person(Cast.ayah, 180, 194, turn = 0, s = 1.65 * (.75 + .25 * go(.3, 1.6)), face = Face.HAPPY, near = arm(-40, 115), far = arm(40, -115))
        val g = go(1.6, 2.8)
        line(252, 192, 252, 192 - 164 * g, 3, 0xE5484D); for (i in 0..8) if (i * 20 < 164 * g) line(252, 192 - i * 20, 260, 192 - i * 20, 2.4, 0xE5484D)
        if (g >= 1) { poly(0xE5484D, 252, 18, 244, 32, 260, 32); sparkles(180, 50, 60, 30, 6) }
        person(Cast.nina, 92, 194, s = 1.1, turn = .7, tilt = -14 * g, face = if (g > .3) Face.WOW else Face.SMILE, far = if (g > .3) arm(130, 10) else null)
    },
    scene("This is Mum. She is kind.", 5.5, { living(); sofa(250, 164, s = 1.3) }) {
        val hug = go(1.6, 2.6)
        person(Cast.mum, 184, 192, dir = -1, turn = .55, s = 1.3, face = Face.HAPPY, lean = 8 * hug, far = if (hug > .5) reach(130, 138) else arm(60, 20), near = if (hug > .5) reach(146, 146) else arm(50, 20))
        comes(Cast.nina, -20, 142, 194, 0, 1.8, 1.25, run = true, face = Face.HAPPY) { person(Cast.nina, 142, 194, turn = .7, s = 1.25, face = Face.HAPPY, tilt = 10 * hug, far = arm(90, 10)) }
        if (hug > .5) { line(172, 130, 140, 146, 11, 0xE58FB8); circ(138, 147, 5.6, Cast.mum.skin); hearts(158, 70, 5, from = 2.2) }
    },
    scene("This is the baby. He is small. Wah, wah!", 6, { living(0xDDEBF7); }) {
        // The cot.
        val cry = t > 2.4f
        for (i in 0..8) box(98 + i * 15.5f, 96, 4, 78, 0xF4F1E4, 2)
        box(92, 146, 136, 14, 0xFFFFFF, 4)
        person(Cast.nina, 52, 194, s = 1.6, turn = .7, face = if (cry) Face.WOW else Face.SMILE, look = 1, lean = 6, near = if (cry) reach(44, 114) else null, far = if (cry) reach(74, 114) else arm(60, 30))
        person(Cast.baby, 160, 154, turn = 0, s = 1.55, face = if (cry) Face.OPEN else Face.SMILE, near = if (cry) arm(-110 + wob(2.6, 26), 0) else arm(-40, 0), far = if (cry) arm(110 - wob(2.6, 26), 0) else arm(40, 0), tilt = if (cry) wob(2.6, 6) else 0, shadow = false, legs = Legs.FLOOR)
        if (cry) for (side in listOf(-1, 1)) for (i in 0..2) { val f = (t * 1.3f + i / 3f) % 1f; oval(160 + side * (13 + f * 20), 122 - 26 * f * (1 - f) * 2 + f * 26, 2.6, 4, 0x8FD6F5, 1 - f) }
        for (i in 0..8) if (i !in 3..5) box(98 + i * 15.5f, 146, 4, 36, 0xF4F1E4, 2)
        box(90, 140, 140, 6, 0xE6DFCC, 3); box(90, 176, 140, 6, 0xE6DFCC, 3); box(90, 92, 7, 96, 0xE6DFCC, 3); box(223, 92, 7, 96, 0xE6DFCC, 3)
        if (cry) { noise(200, 122, -20, 0xE5484D, 1.4); noise(120, 122, 200, 0xE5484D, 1.4) }
        at(160, 20, 1, wob(.3, 3)) { line(0, -20, 0, 6, 1.4, 0x9A6A42); for (i in 0..2) { line(0, 6, -26 + i * 26, 18, 1.2, 0x9A6A42); star(-26 + i * 26, 26, 7, FUN[i + 1]) } }
    },
)

private fun Stage.diningRoom() { living(0xFBE3B8); }

fun home2() = listOf(
    scene("It is lunch time.", 5.5, { diningRoom(); circ(160, 44, 25, 0x9A6A42); circ(160, 44, 21, 0xFFFFFF); for (i in 0..11) at(160, 44, 1, i * 30) { line(0, -18, 0, -15, 2, 0x33222A) } }) {
        val h = go(.3, 1.8)
        at(160, 44, 1, 330 + 30 * h) { line(0, 0, 0, -10, 3, 0x33222A) }; at(160, 44, 1, 360 * h) { line(0, 0, 0, -15, 2, 0x33222A) }; circ(160, 44, 2, 0xE5484D)
        if (t > 1.8 && t < 3.6) { noise(190, 40, -20, 0xE5484D, 1); noise(130, 40, 200, 0xE5484D, 1) }
        person(Cast.adam, 66, 196, s = 1.2, seat = 26, legs = Legs.SIT, turn = .7, face = Face.HAPPY, far = arm(80, 20))
        person(Cast.nina, 254, 196, dir = -1, s = 1.2, seat = 26, legs = Legs.SIT, turn = .7, face = Face.HAPPY, far = arm(80, 20))
        person(Cast.mum, 160, 178, turn = 0, s = 1, face = Face.HAPPY, near = arm(-20, 70), far = arm(20, -70))
        table(160, 196, 170, 44, cloth = 0xF6A8A0)
        plate(110, 150, .8); plate(210, 150, .8); at(160, 150 - 60 * (1 - go(1.8, 2.8)) * .4) { ghost(go(1.8, 2.6)) { pot(0, 0, 1); smoke(0, -20, 1.4) } }
    },
    scene("Mum puts rice on a plate.", 6, { kitchen() }) {
        val c = (t / 2f) % 1f; val lift = if (c < .5f) c * 2 else 2 - c * 2; val n = (t / 2f).toInt()
        table(170, 200, 270, 40, cloth = 0xF6A8A0)
        val hand = between(spot(150, 134), spot(212, 126), lift).let { spot(it.x, it.y - 24 * lift * (1 - lift) * 2) }
        person(Cast.mum, 152, 190, turn = .3, s = 1.2, face = Face.HAPPY, far = reach(hand), near = reach(112, 142), shadow = false)
        table(170, 200, 270, 40, cloth = 0xF6A8A0)
        pot(110, 158, 1.3); smoke(110, 134, 1.4, a = .9)
        plate(222, 157, 1.3)
        val amount = (n + (if (c > .5f) 1 else 0)).coerceAtMost(3); if (amount > 0) rice(222, 155, .6 + amount * .28)
        spoon(hand.x + 6, hand.y + 4, 1.1, 118); if (c < .5f || amount == 0) { if (c in .08f..0.5f) rice(hand.x + 12, hand.y + 5, .45) }
        for (i in 0..4) { val f = ((c - .5f) * 3).coerceIn(0f, 1f); if (f > 0 && f < 1) oval(214 + i * 4, 128 + f * 20, 1.6, .9, 0xFFFFFF) }
    },
    scene("Adam has a spoon and a fork.", 5, { diningRoom() }) {
        val a = go(.6, 1.4); val b = go(1.8, 2.6)
        val j = person(Cast.adam, 160, 206, turn = 0, s = 1.8, face = if (b > 0) Face.HAPPY else Face.SMILE, near = arm(-30 - 85 * a, -20 - 20 * a), far = arm(30 + 85 * b, 20 + 20 * b), shadow = false)
        spoon(j.near.x, j.near.y - 16, 1.9, -6 + wob(1.2, 6) * a); fork(j.far.x, j.far.y - 12, 1.9, 6 - wob(1.2, 6) * b)
        circ(j.near.x, j.near.y, 6.5, Cast.adam.skin); circ(j.far.x, j.far.y, 6.5, Cast.adam.skin)
        table(160, 210, 250, 38, cloth = 0xF6A8A0); plate(160, 170, 1.5); rice(160, 168, 1)
        if (a >= 1) sparkles(j.near.x, j.near.y - 24, 16, 20, 3); if (b >= 1) sparkles(j.far.x, j.far.y - 24, 16, 20, 3)
    },
    scene("The fish is yummy. Adam eats it all!", 7, { diningRoom() }) {
        val left = 1 - lin(1, 5.6); val done = t > 5.6
        val b = if (done) 0f else bite(.75)
        val hand = between(spot(186, 160), spot(170, 124), b)
        person(Cast.adam, 160, 206, turn = .05, s = 1.8, face = if (done) Face.LAUGH else if (b > .7f) Face.OPEN else Face.CHEW, far = if (done) arm(125, 20) else reach(hand), near = if (done) arm(-125, -20) else reach(126, 168), shadow = false)
        table(160, 210, 250, 38, cloth = 0xF6A8A0); plate(160, 170, 1.9)
        // Bite by bite, only the bones are left.
        at(160, 160) {
            svg("M-26 0L26 0", 0xEFE7D2, 2.6); for (i in 0..6) line(-20 + i * 6, -6, -20 + i * 6, 6, 1.6, 0xEFE7D2); svg("M-26 0L-36 -8L-36 8Z", 0xEFE7D2); circ(30, 0, 7, 0xEFE7D2); circ(32, -2, 1.6, 0x33222A)
            if (left > 0) clip(-50, -26, 24 + 74 * left, 52) { fish(0, 0, 1.75, c = 0xE59A4E) }
        }
        if (!done) { fork(hand.x + 2, hand.y - 8, 1.2, -40); if (b in .05f..0.7f) circ(hand.x - 6, hand.y - 16, 4, 0xFFF1DC) }
        if (done) sparkles(160, 100, 90, 50, 8) else hearts(110, 90, 3)
    },
)

fun park1() = listOf(
    scene("Ravi and Adam are at the park.", 5, { park(); at(250, 176, 1.1) { line(-26, 0, -14, -76, 4, 0x3F87D9); line(26, 0, 14, -76, 4, 0x3F87D9); line(-16, -76, 16, -76, 4, 0x3F87D9) } }) {
        val s = wob(.45, 26)
        at(250, 94, 1.1, s) { line(-9, 0, -9, 52, 1.4, 0x8A8794); line(9, 0, 9, 52, 1.4, 0x8A8794); box(-12, 51, 24, 4, 0xE5484D, 1) }
        val r = s * .01745f; val sx = 250 - kotlin.math.sin(r) * 60; val sy = 94 + kotlin.math.cos(r) * 60
        person(Cast.adam, sx, sy + 20, rot = s, s = 1, turn = .5, seat = 21, legs = Legs.SIT, face = Face.LAUGH, near = arm(125, 30), far = arm(125, 30), shadow = false)
        comes(Cast.ravi, -20, 120, 190, .2, 2.6, 1.4) { person(Cast.ravi, 120, 190, s = 1.4, turn = .3, face = Face.HAPPY, far = wave()) }
    },
    scene("Ravi has a kite. It is red.", 5, { park() }) {
        val up = go(.6, 1.6)
        val j = person(Cast.ravi, 120, 194, s = 1.6, turn = .2, face = if (up < 1) Face.SMILE else Face.HAPPY, far = arm(mix(30, 105, up), mix(10, 25, up)))
        kite(j.far.x + 26, j.far.y - 14 + 14 * (1 - up), 1.5 + .2 * bump(1.6, 2.4), 14 + wob(.6, 5))
        circ(j.far.x, j.far.y, 5.6, Cast.ravi.skin)
        if (up >= 1) { sparkles(j.far.x + 26, j.far.y - 16, 46, 44, 7, 0xFFFFFF) }
    },
    scene("The wind blows. Up, up, up!", 6, { park() }) {
        wind(); leaves(12, 130)
        val step = (go(1, 1.7) + go(2.3, 3) + go(3.6, 4.3)) / 3
        val kx = 210 + 40 * step + wob(.7, 6); val ky = mix(134, 38, step) + wob(.9, 4)
        val j = person(Cast.ravi, 96, 192, s = 1.4, turn = .7, lean = -8, face = Face.HAPPY, look = 1, far = arm(120 + wob(1.2, 6), 10), near = arm(80, 30))
        kiteString(kx, ky, j.far.x, j.far.y); kite(kx, ky, 1.05, 24 + wob(.8, 10))
        for ((i, a) in listOf(1, 2.3, 3.6).withIndex()) if (t > a.toFloat()) at(290, 140 - i * 38, pop(a)) { svg("M0 10L0 -8M-8 0L0 -10L8 0", 0xFFFFFF, 4.5) }
    },
    scene("The kite is high, like a bird!", 6, { daySky(); cloud(60, 110, 1.3); cloud(250, 130, 1.5); fade(0, 172, 320, 28, 0x9ED68B, 0x7CC768); for (i in 0..7) bush(i * 46, 182, .5) }) {
        cloud(((t * 8) % 400) - 40, 50, 1)
        val kx = 120 + wob(.28, 26); val ky = 62 + wob(.5, 9)
        kiteString(kx, ky, 70, 172); kite(kx, ky, 1.25, 12 + wob(.28, 16))
        person(Cast.ravi, 60, 193, s = .42, turn = .4, face = Face.HAPPY, far = arm(130, 0), tilt = -10); person(Cast.adam, 38, 193, s = .42, turn = .4, face = Face.HAPPY, far = arm(130, 0), tilt = -10)
        bird(kx + 100, ky - 8 + wob(.7, 5), 1.5, -1); bird(kx + 144, ky + 34 + wob(.6, 5, .3), 1, -1, 0x57B368)
    },
)

private fun Stage.artRoom() { living(0xE9DDF5); }
private fun Stage.artPicture(sun: Float, tree: Float, bow: Float) {
    box(-38, -86, 76, 54, 0xDFF3FC); box(-38, -44, 76, 12, 0x9ED68B)
    if (bow > 0) for ((i, c) in listOf(0xE5484D, 0xF58220, 0xFFC83D, 0x57B368, 0x3F87D9, 0x9B62C4).withIndex()) arc(0, -42, 34 - i * 3.5f, 32 - i * 3.500f, 180, 180 * (bow * 6 - i).coerceIn(0f, 1f), 3.7, c)
    if (sun > 0) { circ(-22, -72, 8 * sun, 0xFFD23F); for (i in 0..7) if (sun > i / 8f) at(-22, -72, 1, i * 45) { line(10, 0, 13.5, 0, 2, 0xFFC22E) } }
    if (tree > 0) { box(17, -44 - 14 * (tree * 2).coerceAtMost(1f), 5, 14 * (tree * 2).coerceAtMost(1f), 0x9A6A42); val g = (tree * 2 - 1).coerceIn(0f, 1f); circ(13, -60, 8 * g, 0x3F9650); circ(26, -60, 8 * g, 0x3F9650); circ(19.5, -67, 9 * g, 0x4FB05E) }
}
private fun Stage.painter(paint: Int, hx: Float, hy: Float, face: Face = Face.HAPPY) {
    person(Cast.meiLing.copy(apron = 0xFFF1CF), 98, 194, s = 1.4, turn = .8, face = face, far = reach(hx - 14, hy + 10), near = reach(92, 146), look = 1)
    palette(88, 142, 1); brush(hx - 6, hy + 5, 1.1, 48, paint); circ(hx - 18, hy + 16, 4.6, Cast.meiLing.skin)
}

fun park2() = listOf(
    scene("Mei Ling likes to paint.", 5, { artRoom() }) {
        easel(204, 194, 1.75) { for (i in 0..3) { val g = go(.5 + i * .9, 1.3 + i * .9); if (g > 0) line(-26, -76 + i * 12, -26 + 52 * g, -76 + i * 12 + wob(1, 0), 7, FUN[i]) } }
        val k = ((t - .5f) / .9f).toInt().coerceIn(0, 3); val g = go(.5 + k * .9, 1.3 + k * .9)
        painter(FUN[k], 142 + minOf(g * 60, 6f), 110 + k * 5 + wob(1.2, 4)); hearts(96, 86, 3)
    },
    scene("She paints a yellow sun.", 5, { artRoom() }) {
        val g = go(.6, 3)
        easel(196, 194, 1.75) { artPicture(g, 0f, 0f) }
        painter(0xFFD23F, 146 + wob(.9, 6) * (if (g < 1) 1 else 0), 72 + wob(.9, 6, .25) * (if (g < 1) 1 else 0)); if (g >= 1) sparkles(158, 68, 24, 22, 5, 0xFFF0A0)
    },
    scene("She paints a green tree.", 5, { artRoom() }) {
        val g = go(.6, 3.2)
        easel(176, 194, 1.75) { artPicture(1f, g, 0f) }
        person(Cast.meiLing.copy(apron = 0xFFF1CF), 276, 194, dir = -1, s = 1.4, turn = .8, face = Face.HAPPY, far = reach(236, 120 + wob(1, 5)), near = reach(284, 146), look = 1)
        palette(286, 142, 1); brush(224 + wob(1, 4) * (if (g < 1) 1 else 0), 92 + wob(1, 6, .2) * (if (g < 1) 1 else 0), 1.2, -40, 0x4FB05E); if (g >= 1) sparkles(212, 80, 26, 26, 5, 0xC8F5B8)
    },
    scene("Now she paints a rainbow. So pretty!", 6.5, { artRoom() }) {
        val g = lin(.5, 4)
        easel(196, 194, 1.75) { artPicture(1f, 1f, g) }
        val k = (g * 6).toInt().coerceIn(0, 5); val q = (g * 6 - k) * 3.14f
        if (g < 1) painter(listOf(0xE5484D, 0xF58220, 0xFFC83D, 0x57B368, 0x3F87D9, 0x9B62C4)[k], 152 + 10 * q, 116 - 30 * kotlin.math.sin(q))
        else { person(Cast.meiLing.copy(apron = 0xFFF1CF), 92, 194 - hop(1.4, 8), s = 1.4, turn = .3, face = Face.LAUGH, near = arm(-130, -10), far = arm(130, 10)); sparkles(196, 90, 70, 50, 9, 0xFFFFFF); hearts(196, 40, 4, from = 4) }
    },
)
