package com.jomenglish.app.ui.story

fun zoo1() = listOf(
    scene("Adam and Ayah go to the zoo.", 5.5, { zoo(); svg("M100 200L136 150L184 150L220 200Z", 0xEBD9A8)
        box(84, 62, 16, 92, 0x9A6A42, 2); box(220, 62, 16, 92, 0x9A6A42, 2); svg("M78 66C110 30 210 30 242 66L242 46C210 12 110 12 78 46Z", 0x4C9A52); write("ZOO", 160, 46, 17, 0xFFF3C4); fence(0, 154, 8, 0xC98F5E); fence(240, 154, 8, 0xC98F5E); circ(92, 58, 9, 0xF59B32); circ(228, 58, 9, 0x9AA7BC) }) {
        at(52, 154) { elephant(0, 0, .55, 1, .5f + wob(.4, .5)) }; monkey(276, 150, .9, -1, .5f + wob(.7, .4)); fence(0, 154, 8, 0xC98F5E); fence(240, 154, 8, 0xC98F5E)
        val p = lin(0, 3.6); val y = mix(210, 180, p); val s = mix(1.5, 1.1, p); val x = mix(100, 150, p); val l = if (p < 1) Legs.WALK else Legs.STAND
        val hold = spot(x + 17 * s, y - 40 * s)
        person(Cast.ayah, x + 32 * s, y, legs = l, step = p * 4, s = s, turn = .4, face = Face.HAPPY, near = reach(hold))
        person(Cast.adam, x, y, legs = l, step = p * 6, s = s, turn = .4, face = Face.HAPPY, far = reach(hold), near = if (p >= 1) arm(-140 + wob(1.4, 12), 0) else null)
    },
    scene("Look! An elephant. It is very big.", 6, { zoo() }) {
        val a = go(.2, 1.8)
        elephant(mix(430, 204, a), 186, 1.72, -1, go(2.4, 3.4) * (1 + wob(.5, .2)))
        if (t > 3.2) for (i in 0..6) { val f = (t * 1.2f + i / 7f) % 1f; circ(104 - f * 30 + i * 3, 42 - 60 * f * (1 - f) + f * 50, 2.4, 0x8FD6F5, 1 - f) }
        person(Cast.adam, 46, 192, s = 1.05, turn = .7, face = Face.WOW, far = arm(110 + wob(1, 5), 0), tilt = -10, look = 1)
        if (a >= 1) burst(204, 190, 90, lin(1.8, 2.3), 0xD9C39A, 10)
    },
    scene("The monkeys jump and play.", 6, { zoo(); tree(60, 186, 1.5); tree(262, 186, 1.5, 0x5DB764); line(40, 96, 280, 96, 7, 0x9A6A42) }) {
        val f = (t * .55f) % 1f; val g = kotlin.math.abs(f * 2 - 1); val x = mix(92, 168, g)
        monkey(x, 178 - 90 * kotlin.math.sin(g * 3.14f) * .5f, 1.25, if (f < .5) -1 else 1, .9f, laugh = true)
        at(236, 96, 1, wob(.55, 24)) { monkey(0, 62, 1.15, 1, 1f, c = 0xB0703F, laugh = true) }
        val h = hop(1.1, 22); monkey(120, 92 - h, .95, 1, h / 22, c = 0x86502C, laugh = true)
        val b = hop(.9, 34); bananas(130, 176 - b * .5, .8)
        monkey(40, 190 - hop(1.5, 10), 1.1, 1, .7f + wob(1.5, .3), laugh = true)
    },
    scene("The tiger is sleeping. Shh!", 5.5, { zoo(); fade(0, 0, 320, 200, 0x3A4A7A, 0x3A4A7A, .15, .05) }) {
        tiger(116, 186, 1.6); zzz(196, 128, 0xFFFFFF)
        val p = lin(.4, 2.4)
        if (p < 1) person(Cast.adam, mix(350, 268, p), 192, dir = -1, s = 1.25, legs = Legs.WALK, step = p * 2, lean = 8, face = Face.CALM)
        else { val j = person(Cast.adam, 268, 192, dir = -1, s = 1.25, turn = .25, face = Face.KISS, far = reach(263, 143)); line(j.far.x - 1, j.far.y, j.far.x - 2, j.far.y - 8, 3, Cast.adam.skin); if (t > 2.6) bubble(262, 58, 30, 16, spot(262, 122), pop(2.6)) { write("SHH", 0, 6, 12, 0x5B6BB5) } }
    },
)

private val hike = Cast.ayah.copy(hat = Hat.STRAW, top = 0xC9A45C)
fun zoo2() = listOf(
    scene("Nina and Ayah walk in the jungle.", 5.5, { jungle() }) {
        val p = lin(0, 4.6); val x = mix(-10, 150, p); val l = if (p < 1) Legs.WALK else Legs.STAND
        for (i in 0..2) { val bx = (t * 18 + i * 120) % 360 - 20; at(bx, 60 + i * 26 + wob(.8, 8, i * .3), 1, 0, sx = .3f + kotlin.math.abs(wob(3, .7))) { svg("M0 0C-10 -12 -14 -2 0 2C14 -2 10 -12 0 0Z", FUN[i + 1]) } }
        person(hike, x + 46, 188, legs = l, s = 1.2, face = Face.SMILE, near = reach(x + 24, 140), look = 1)
        person(Cast.nina, x, 192, legs = l, s = 1.25, face = Face.HAPPY, far = reach(x + 24, 140), look = wob(.3, 1))
        for (i in 0..5) at(i * 62 + 10, 206, 1.1, wob(.4, 2, i * .2)) { for (r in listOf(-50, -20, 10, 40)) at(0, 0, 1, r) { svg("M0 0C-5 -10 -3 -22 0 -26C3 -22 5 -10 0 0Z", 0x3F8C52) } }
    },
    scene("Look! An orangutan in the tree. It is orange.", 6, { jungle(); svg("M206 200C214 140 210 60 200 0L250 0C240 60 246 140 262 200Z", 0x7E5636); svg("M120 66C160 56 260 60 330 48L330 62C260 74 160 70 120 76Z", 0x7E5636); svg("M150 124C190 116 280 118 330 112L330 126C270 132 190 130 150 134Z", 0x8A6040) }) {
        val a = go(.4, 1.6)
        at(0, -110 * (1 - a)) { orangutan(196, 118, 1.05, if (t > 2) 1f else 0f) }
        for (i in listOf(0, 3, 4, 5, 6)) circ(130 + i * 34, 58 - i % 2 * 9, 16, if (i % 2 == 0) 0x4F9E5C else 0x57A862)
        if (t > 3) { sparkles(196, 90, 54, 44, 7, 0xFFD9A8); glow(196, 90, 50, 0xFF9A3A, .35) }
        person(Cast.nina, 58, 194, s = 1.3, turn = .5, face = if (a > .4) Face.WOW else Face.SMILE, far = arm(130 + wob(.9, 5), 0), tilt = -10, look = 1)
    },
    scene("A frog jumps. Hop, hop!", 5.5, { jungle(); oval(270, 182, 60, 12, 0x5FB8D8); oval(270, 181, 50, 8, 0x8FD6EE); oval(262, 180, 16, 4, 0x4C9A52) }) {
        val n = (t / 1.25f).toInt().coerceAtMost(3); val f = ((t / 1.25f) - n).coerceIn(0f, 1f); val q = ((f - .25f) / .6f).coerceIn(0f, 1f)
        val x = 44 + (n + q) * 54; val up = 62 * 4 * q * (1 - q) * .8f
        oval(x, 188, 24, 4, 0x1B1440, .2)
        for (i in 0..n) if (i > 0) arc(44 + i * 54 - 27, 170, 25, 38, 195, 150, 1.6, 0xFFFFFF, .45)
        frog(x, if (n >= 3 && q >= 1) 182 else 187, 1.8, 1, if (n >= 4) 0f else up)
        if (q > .1 && q < .9) write("HOP!", x, 88 - up * .4, 14, 0xFFFFFF, 3.4)
    },
    scene("A crocodile is in the river. Run, Nina, run!", 6, { jungle(); svg("M0 168C80 160 240 160 320 168L320 200L0 200Z", 0x3F9AB8); svg("M0 168C80 160 240 160 320 168", 0xBFE8F2, 2.4) }) {
        waves(180, 2, a = .5, gap = 11)
        val c = go(0, 2)
        crocodile(mix(-90, 96, c) + (if (t > 2) (t - 2).coerceAtMost(3f) * 6 else 0f), 186, 1.25, 1, if (t > 1.8) .5f + kotlin.math.abs(wob(1.6, .5)) else 0f)
        val run = lin(2, 4.6); val nx = 170 + 90 * run
        if (t < 2) person(Cast.nina, 170, 166, s = 1.2, dir = -1, turn = .5, face = if (t < 1) Face.SMILE else Face.SCARED, near = if (t > 1) arm(-60, 0) else null, far = if (t > 1) arm(70, 40) else null)
        else { speed(nx - 22, 100, 44); dust(nx - 10, 164); person(Cast.nina, nx, 166, s = 1.2, legs = Legs.RUN, step = t * 2.1f, face = Face.SCARED) }
    },
)
