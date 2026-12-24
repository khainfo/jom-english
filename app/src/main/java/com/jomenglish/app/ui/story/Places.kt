package com.jomenglish.app.ui.story

// Backgrounds. They don't move, so each is drawn once per page and kept as a picture.

fun Stage.daySky() = fade(0, 0, 320, 200, 0x8FD3F5, 0xE6F7FD)
fun Stage.duskSky() = fade(0, 0, 320, 200, 0x5B4B9A, 0xFFB27A)
fun Stage.dawnSky() = fade(0, 0, 320, 200, 0x9CC6F2, 0xFFE3B0)
fun Stage.nightSky() {
    fade(0, 0, 320, 200, 0x161D4D, 0x3E4A8C)
    for (i in 0..26) circ(scatter(i) * 320, scatter(i, 1) * 95, .6f + scatter(i, 2), 0xFFF6CF, .85f)
}
fun Stage.stormSky() = fade(0, 0, 320, 200, 0x5F7489, 0xB7C7D1)

fun Stage.cloud(x: N, y: N, s: N = 1f, c: Int = 0xFFFFFF, a: N = .95f) = at(x, y, s) {
    svg("M-26 8C-36 8 -36 -5 -25 -6C-24 -17 -8 -19 -4 -11C2 -19 18 -16 18 -5C30 -6 32 8 22 8Z", c, a = a)
}

fun Stage.hills(y: N = 130, c: Int = 0x9ED68B) = at(0, y) {
    svg("M0 30L0 6C40 -22 80 -14 120 6C160 -20 220 -24 260 2C285 -8 305 -8 320 0L320 80L0 80Z", c)
    svg("M0 30C60 4 110 14 160 26C220 6 280 8 320 24L320 80L0 80Z", dark(c, .08f))
}

fun Stage.grass(y: N = 150, c: Int = 0x7CC768) {
    fade(0, y, 320, 200 - y.toFloat(), c, dark(c, .16f))
    for (i in 0..22) at(scatter(i, 4) * 320, y.toFloat() + 6 + scatter(i, 5) * (190 - y.toFloat())) { svg("M-3 0L-4 -4M0 0L0 -5.5M3 0L4 -4", dark(c, .25f), 1, .6f) }
}

fun Stage.tree(x: N, y: N, s: N = 1f, c: Int = 0x4FA85A) = at(x, y, s) {
    svg("M-6 0C-3 -18 -4 -30 -6 -44L6 -44C4 -30 4 -16 8 0Z", 0x9A6A42)
    svg("M0 -30L12 -44", 0x9A6A42, 3)
    circ(-17, -52, 17, dark(c, .1f)); circ(17, -50, 18, dark(c, .1f)); circ(0, -64, 23, c); circ(-12, -62, 15, c); circ(13, -58, 14, c)
    circ(-7, -72, 8, light(c, .2f), .7f); circ(10, -66, 5, light(c, .2f), .7f)
}

fun Stage.bush(x: N, y: N, s: N = 1f, c: Int = 0x5DB764) = at(x, y, s) {
    circ(-12, -7, 9, dark(c, .1f)); circ(12, -7, 9, dark(c, .1f)); circ(0, -11, 12, c); box(-20, -7, 40, 7, c, 3.5f)
}

fun Stage.palm(x: N, y: N, s: N = 1f, lean: N = 0) = at(x, y, s, lean) {
    svg("M-4 0C0 -30 4 -50 14 -76L18 -74C10 -50 6 -28 5 0Z", 0xA97B4E)
    for (i in 1..6) line(-2 + i * 1.9f, -i * 11, 4 + i * 1.9f, -i * 11 - 1, 1, 0x80582F)
    for ((r, c) in listOf(-160 to 0x3F9650, -120 to 0x4FB05E, -60 to 0x4FB05E, -20 to 0x3F9650, 20 to 0x379048, 165 to 0x379048))
        at(16, -76, 1, r) { svg("M0 0C12 -12 30 -10 42 4C30 -1 12 0 0 4Z", c) }
    circ(13, -72, 4, 0x8A5A2C); circ(20, -71, 4, 0x9A6A36)
}

fun Stage.flower(x: N, y: N, s: N = 1f, c: Int = 0xFF7FA3, sway: N = 0) = at(x, y, s, sway) {
    line(0, 0, 0, -13, 1.6f, 0x3F9650); svg("M0 -4C5 -9 8 -8 9 -7C7 -3 3 -2 0 -3Z", 0x4FB05E)
    for (i in 0..4) at(0, -15, 1, i * 72) { oval(0, -4, 2.7f, 3.8f, c) }
    circ(0, -15, 2.5f, 0xFFD23F)
}

fun Stage.fence(x: N, y: N, n: Int, c: Int = 0xFFFFFF, h: N = 22) {
    val hh = h.toFloat()
    box(x, y.toFloat() - hh * .75f, n * 10, 3, dark(c, .1f)); box(x, y.toFloat() - hh * .35f, n * 10, 3, dark(c, .1f))
    for (i in 0 until n) at(x.toFloat() + i * 10 + 5, y) { poly(c, -3, 0, -3, -hh + 3, 0, -hh, 3, -hh + 3, 3, 0) }
}

/** Open land with hills, trees and a path. */
fun Stage.meadow() {
    daySky(); cloud(60, 34, .9f); cloud(236, 26, 1.1f); hills(118); grass(146)
    tree(18, 154, .8f); tree(306, 156, .95f); bush(280, 156, .8f); bush(46, 156, .7f)
}

fun Stage.park() {
    daySky(); cloud(50, 28); cloud(250, 40, .8f); hills(112, 0xA8DC92); grass(142)
    svg("M120 200C130 175 190 165 175 142L200 142C220 165 180 178 200 200Z", 0xEBD9A8)
    tree(24, 152, 1f); tree(296, 150, 1.05f, 0x5DB764); bush(262, 152, .8f)
    // A slide and swing far away.
    at(82, 146, .55f) { line(0, 0, 8, -40, 3, 0xE5484D); line(30, 0, 22, -40, 3, 0xE5484D); line(8, -40, 22, -40, 3, 0xE5484D); svg("M22 -40C36 -30 44 -6 60 -2", 0xFFC83D, 6) }
}

/** The wooden kampung house on stilts. The door is a gap 24 wide and 42 tall, with its foot at [x], [y] - 16. */
fun Stage.stiltHouse(x: N, y: N, s: N = 1f, wall: Int = 0xC98F56) = at(x, y, s) {
    for (px in listOf(-52, -18, 18, 52)) box(px - 3, -18, 6, 18, 0x7E5636)
    box(-62, -66, 124, 50, wall, 1)
    for (i in 0..5) line(-61, -58 + i * 8, 61, -58 + i * 8, .8f, dark(wall, .18f))
    for (wx in listOf(-44, 44)) { box(wx - 11, -54, 22, 20, 0x7E5636, 1); box(wx - 9, -52, 18, 16, 0xFFE9A8); line(wx, -52, wx, -36, 1.5f, 0x7E5636); box(wx - 12, -34, 24, 3, 0x7E5636) }
    svg("M-76 -62L-46 -98L46 -98L76 -62Z", 0xA8503C); svg("M-70 -69L70 -69M-62 -78L62 -78M-55 -88L55 -88", 0x8E3F2F, 1.4f)
    poly(0x8E3F2F, -8, -98, 0, -112, 8, -98)
    box(-12, -58, 24, 42, 0x5E3E26)
    for (i in 0..2) box(-13 - i * 2, -16 + i * 5.5f, 26 + i * 4, 4.5f, 0xB07E4C, 1)
}

fun Stage.kampung() {
    daySky(); cloud(230, 28); cloud(150, 44, .7f); hills(112, 0x8FCB86); grass(146, 0x86C96B)
    palm(296, 152, 1f, 6); palm(18, 150, .85f, -8); bush(270, 154, .7f)
}

fun Stage.beach() {
    daySky(); cloud(70, 30); cloud(250, 24, 1.1f)
    fade(0, 88, 320, 50, 0x2F9FD8, 0x6FD3E8)
    svg("M0 134C60 126 110 140 170 132C230 126 270 138 320 130L320 200L0 200Z", 0xFFFFFF, a = .8f)
    svg("M0 139C60 131 110 145 170 137C230 131 270 143 320 135L320 200L0 200Z", 0xF6DDA0)
    for (i in 0..30) circ(scatter(i, 7) * 320, 146 + scatter(i, 8) * 52, .9f, 0xD9B870)
}

/** A room: wall, skirting and floor. */
fun Stage.room(wall: Int, floor: Int, y: N = 146) {
    fade(0, 0, 320, y, light(wall, .15f), wall)
    fade(0, y, 320, 200 - y.toFloat(), floor, dark(floor, .12f)); box(0, y.toFloat() - 4, 320, 4, light(wall, .5f))
}

fun Stage.window(x: N, y: N, w: N, h: N, sky: Int = 0xA9E0F7, curtain: Int = -1, night: Boolean = false) {
    val ww = w.toFloat(); val hh = h.toFloat()
    at(x, y) {
        box(-3, -3, ww + 6, hh + 6, 0xFFFFFF, 2); box(0, 0, ww, hh, sky)
        clip(0, 0, ww, hh) {
            if (night) { circ(ww * .7f, hh * .3f, hh * .13f, 0xFFF3C4); for (i in 0..7) circ(scatter(i, 9) * ww, scatter(i, 10) * hh * .8f, .8f, 0xFFF6CF) }
            else { cloud(ww * .4f, hh * .35f, ww / 90); circ(ww * .2f, hh * 1.05f, hh * .3f, 0x7CC768); circ(ww * .75f, hh * 1.1f, hh * .38f, 0x6AB85C) }
        }
        line(ww / 2, 0, ww / 2, hh, 2, 0xFFFFFF); line(0, hh / 2, ww, hh / 2, 2, 0xFFFFFF)
        if (curtain >= 0) {
            box(-9, -7, ww + 18, 3, 0x9A6A42, 1.5f)
            at(-6, -5, 1, 0, sx = ww / 60, sy = (hh + 10) / 60) { svg("M0 0L20 0C18 20 12 36 2 46L4 60L-4 60Z", curtain) }
            at(ww + 6, -5, 1, 0, sx = -ww / 60, sy = (hh + 10) / 60) { svg("M0 0L20 0C18 20 12 36 2 46L4 60L-4 60Z", curtain) }
        }
    }
}

fun Stage.picture(x: N, y: N, w: N, h: N, c: Int = 0xFFE0A3) { box(x, y, w, h, 0x9A6A42, 1.5f); box(x.toFloat() + 2.5f, y.toFloat() + 2.5f, w.toFloat() - 5, h.toFloat() - 5, c); circ(x.toFloat() + w.toFloat() * .35f, y.toFloat() + h.toFloat() * .4f, h.toFloat() * .12f, 0xFF9A3C); clip(x.toFloat() + 2.5f, y.toFloat() + 2.5f, w.toFloat() - 5, h.toFloat() - 5) { circ(x.toFloat() + w.toFloat() * .6f, y.toFloat() + h.toFloat() * 1.1f, h.toFloat() * .5f, 0x7CC768) } }

fun Stage.classroom(board: Boolean = true) {
    room(0xFBEBC8, 0xD9A66E)
    if (board) { box(96, 22, 128, 68, 0x9A6A42, 3); box(101, 27, 118, 58, 0x2F6B55, 1); box(120, 88, 60, 4, 0x7E5636, 2); box(128, 86, 10, 2.4f, 0xFFFFFF, 1); box(144, 86, 8, 2.4f, 0xFFD27A, 1) }
    window(18, 30, 56, 48, curtain = 0x7FC4E8)
    box(246, 28, 26, 32, 0xFFFFFF, 1); write("A", 259, 54, 18, 0xE5484D); box(278, 28, 26, 32, 0xFFFFFF, 1); write("B", 291, 54, 18, 0x3F87D9)
    // Shelf of books.
    box(240, 104, 72, 42, 0xB07E4C, 2); box(244, 108, 64, 15, 0x7E5636); box(244, 127, 64, 15, 0x7E5636)
    for (i in 0..9) { box(246 + i * 6, 111 + (i % 3), 5, 12 - (i % 3), listOf(0xE5484D, 0x3F87D9, 0xFFC83D, 0x57B368, 0x9B62C4)[i % 5]); if (i < 7) box(246 + i * 6, 130, 5, 12, listOf(0x57B368, 0xFFC83D, 0x9B62C4, 0xE5484D, 0x3F87D9)[i % 5]) }
}

fun Stage.schoolFront() {
    daySky(); cloud(40, 26); cloud(280, 30, .8f); hills(110, 0xA8DC92); grass(146)
    svg("M130 200L150 146L176 146L200 200Z", 0xE6D3A6)
    box(62, 72, 200, 76, 0xFFF1CF, 1); box(62, 104, 200, 5, 0xE7B75E)
    svg("M52 74L70 48L254 48L272 74Z", 0xD8604B); svg("M59 64L265 64M64 56L260 56", 0xBC4C3A, 1.4f)
    box(136, 40, 52, 34, 0xFFF1CF); poly(0xD8604B, 128, 42, 162, 16, 196, 42); circ(162, 55, 9, 0xFFFFFF); arc(162, 55, 9, 9, 0, 360, 2, 0x9A6A42); line(162, 55, 162, 49, 1.4f, 0x33222A); line(162, 55, 166, 57, 1.4f, 0x33222A)
    for (i in 0..5) if (i != 2 && i != 3) { val wx = 72 + i * 33; box(wx, 80, 20, 18, 0xFFFFFF, 1); box(wx + 1.5f, 81.5f, 17, 15, 0x8FD3F5); line(wx + 10, 81, wx + 10, 97, 1.2f, 0xFFFFFF); box(wx, 116, 20, 20, 0xFFFFFF, 1); box(wx + 1.5f, 117.5f, 17, 17, 0x8FD3F5) }
    box(134, 76, 56, 14, 0x3F6FB5, 2); write("SCHOOL", 162, 87, 7.5f, 0xFFFFFF)
    box(146, 110, 32, 38, 0x7E5636, 1); box(148, 112, 13.5f, 36, 0xB07E4C); box(162.5f, 112, 13.5f, 36, 0xB07E4C); circ(159, 131, 1.2f, 0xFFD23F); circ(165, 131, 1.2f, 0xFFD23F)
    line(284, 148, 284, 52, 2, 0x9AA2B0)
    tree(24, 152, .85f); bush(230, 150, .7f); bush(92, 150, .7f)
}

fun Stage.stall(x: N, y: N, w: N, a: Int, b: Int = 0xFFFFFF) {
    val ww = w.toFloat(); val n = 6; val st = ww / n
    at(x, y) {
        box(4, -86, 3, 86, 0x8A6A52); box(ww - 7, -86, 3, 86, 0x8A6A52)
        for (i in 0 until n) { val c = if (i % 2 == 0) a else b; box(i * st, -92, st, 18, c); pie(i * st + st / 2, -74, st / 2, 5, 0, 180, c) }
        box(0, -94, ww, 4, dark(a, .2f), 2)
        box(0, -34, ww, 6, 0xC98F56, 1); box(3, -28, ww - 6, 28, 0xA87043); for (i in 1..4) line(3 + i * (ww - 6) / 5, -27, 3 + i * (ww - 6) / 5, -1, 1, 0x8A5A34)
    }
}

/** The pasar malam at night, with lit lamps. [stalls] leaves the space in front free when false. */
fun Stage.nightMarket(stalls: Boolean = true) {
    nightSky(); fade(0, 144, 320, 56, 0x57506E, 0x3F3A56)
    for (i in 0..5) box(i * 56 - 8, 92 - scatter(i, 11) * 24, 50, 60, 0x2B3166)
    for (i in 0..15) if (scatter(i, 12) > .4f) box(scatter(i, 13) * 310, 90 + scatter(i, 14) * 20, 4, 5, 0xFFDD8A, a = .8f)
    if (stalls) { stall(-20, 148, 92, 0xE5484D); stall(248, 148, 92, 0x3F9E8F); glow(26, 74, 60, 0xFFD27A, .35f); glow(294, 74, 60, 0xFFD27A, .35f) }
    svg("M0 30C50 56 100 56 160 34C220 56 270 56 320 30", 0x1B1440, 1.2f)
    for (i in 0..12) { val p = i / 12f; val x = p * 320; val u = (p * 2) % 1f; val y = 32 + 18 * 4 * u * (1 - u); glow(x, y + 4, 12, 0xFFE08A, .5f); circ(x, y + 3, 3, listOf(0xFFE08A, 0xFF9A7A, 0x9BE3C2)[i % 3]) }
}

fun Stage.living(wall: Int = 0xF7DDB8, night: Boolean = false) {
    room(wall, 0xC98F5E); window(28, 34, 58, 48, if (night) 0x1C2560 else 0xA9E0F7, 0xE98A6B, night); picture(214, 34, 36, 28); picture(258, 42, 24, 20, 0xBFE3FF)
    oval(160, 176, 96, 16, 0xE8785A, .55f); oval(160, 176, 80, 12, 0xF7D9A0, .7f)
}

fun Stage.sofa(x: N, y: N, c: Int = 0x4FA3A5, s: N = 1f) = at(x, y, s) {
    box(-46, -44, 92, 34, c, 9); box(-42, -24, 41, 14, light(c, .18f), 4); box(1, -24, 41, 14, light(c, .18f), 4)
    box(-54, -32, 14, 28, dark(c, .1f), 6); box(40, -32, 14, 28, dark(c, .1f), 6); box(-46, -12, 92, 9, dark(c, .1f), 3); box(-46, -4, 5, 5, 0x5E3E26); box(41, -4, 5, 5, 0x5E3E26)
}

fun Stage.kitchen() {
    room(0xDDF0E4, 0xE3C9A0)
    for (i in 0..15) for (j in 0..2) box(i * 20 + .5f, 76 + j * 10.5f, 19, 9.5f, 0xF6FBF7, 1)
    box(0, 12, 92, 40, 0x5FA98F, 2); box(4, 16, 40, 32, 0x74BFA4, 2); box(48, 16, 40, 32, 0x74BFA4, 2); circ(40, 42, 1.6f, 0xFFFFFF); circ(52, 42, 1.6f, 0xFFFFFF)
    window(128, 20, 56, 42, curtain = 0xFFD27A)
    // Fridge.
    box(268, 40, 46, 108, 0xEEF3F7, 5); line(268, 78, 314, 78, 1.6f, 0xC5D0DA); box(274, 54, 3, 16, 0xAAB6C2, 1.5f); box(274, 86, 3, 24, 0xAAB6C2, 1.5f); box(290, 50, 9, 9, 0xFFD27A, 1); box(300, 62, 8, 8, 0xFF9AB5, 1)
    // Counter and stove.
    box(0, 106, 260, 5, 0xF9F4EA, 1); box(0, 111, 260, 37, 0x5FA98F); for (i in 0..5) { box(4 + i * 43, 115, 38, 30, 0x74BFA4, 2); circ(36 + i * 43, 128, 1.6f, 0xFFFFFF) }
    box(196, 100, 56, 6, 0x4A4A5A, 2); box(200, 112, 48, 34, 0x5A5A6C, 3); box(205, 122, 38, 18, 0x33333F, 2); for (i in 0..3) circ(208 + i * 10, 117, 1.8f, 0xEEF3F7)
    svg("M20 106L20 92C20 86 30 86 30 92L30 94", 0xAAB6C2, 3); box(12, 104, 34, 3, 0xAAB6C2, 1)
}

fun Stage.bedroom(night: Boolean = false, wall: Int = 0xCFE0F7) {
    room(if (night) 0x55629C else wall, if (night) 0x6E5A62 else 0xD3A878); window(30, 28, 60, 48, if (night) 0x1C2560 else 0xA9E0F7, if (night) 0x7A5CC8 else 0xFF9AB5, night)
    picture(236, 30, 32, 26); if (!night) { svg("M206 24L209 31L216 31L210.500 35L213 42L206 38L199 42L201.500 35L196 31L203 31Z", 0xFFD23F) }
}

/** A bed seen from the side, with the pillow at the left; the mattress top is at [y] - 26. */
fun Stage.bed(x: N, y: N, s: N = 1f, c: Int = 0xA9744A) = at(x, y, s) {
    box(-66, -56, 7, 56, c, 3); box(59, -40, 7, 40, c, 3); box(-62, -20, 124, 9, c, 2); box(-60, -28, 120, 11, 0xFFFFFF, 4); box(-56, -36, 28, 11, 0xEFF4FF, 5)
}

fun Stage.quilt(x: N, y: N, s: N = 1f, c: Int = 0x6FA8E8, hump: N = 0f) = at(x, y, s) {
    val h = hump.toFloat()
    val p = androidx.compose.ui.graphics.Path().apply { moveTo(-26f, -29f); cubicTo(-20f, -36f - h, 0f, -36f - h, 20f, -34f - h * .6f); cubicTo(40f, -32f - h * .3f, 60f, -34f, 61f, -26f); lineTo(61f, -10f); lineTo(-28f, -10f); close() }
    ds.drawPath(p, rgb(c)); line(-24, -28 - h * .3f, -27, -11, 4, light(c, .5f))
    for (i in 0..3) circ(-8 + i * 18, -19, 2.6f, light(c, .45f))
}

fun Stage.bathroom() {
    room(0xBFE6EC, 0x9CC9D6)
    for (i in 0..15) for (j in 0..6) box(i * 20 + .5f, j * 20 + .5f, 19, 19, if ((i + j) % 5 == 0) 0xD6F1F4 else 0xE9F8FA, 1)
    box(0, 142, 320, 4, 0xFFFFFF)
    // Sink and mirror.
    box(30, 34, 44, 44, 0xFFFFFF, 8); box(34, 38, 36, 36, 0xBFE3F2, 6); line(42, 60, 56, 44, 2, 0xFFFFFF, .8f)
    svg("M24 98L80 98C78 114 66 118 52 118C38 118 26 114 24 98Z", 0xFFFFFF); box(46, 116, 12, 30, 0xF0F5F8); svg("M52 98L52 88L60 88L60 91", 0x9AA8B5, 3)
    // Towel.
    line(96, 62, 126, 62, 2, 0x9AA8B5); box(99, 62, 24, 34, 0xFF9AB5, 2); box(99, 86, 24, 4, 0xFFFFFF)
}

fun Stage.bathtub(x: N, y: N, s: N = 1f) = at(x, y, s) {
    line(38, -34, 38, -96, 3, 0x9AA8B5); svg("M38 -96C38 -108 18 -108 16 -98", 0x9AA8B5, 3); svg("M8 -92C10 -100 22 -100 24 -92Z", 0x9AA8B5)
    box(-54, -40, 108, 8, 0xFFFFFF, 4); svg("M-48 -33L48 -33C46 -8 38 -4 28 -4L-28 -4C-38 -4 -46 -8 -48 -33Z", 0xF3F8FB); circ(-30, -2, 4, 0xC9A45C); circ(30, -2, 4, 0xC9A45C)
}

fun Stage.garden() {
    daySky(); cloud(60, 26); cloud(220, 36, .8f); hills(108, 0xA8DC92); grass(142); fence(0, 148, 32)
}

fun Stage.clinic() {
    room(0xD9F0F2, 0xC4D8DE); box(22, 24, 46, 46, 0xFFFFFF, 6); box(40, 30, 10, 34, 0xE5484D, 2); box(28, 42, 34, 10, 0xE5484D, 2)
    box(240, 22, 56, 60, 0xFFFFFF, 3); for (i in 0..2) line(248, 36 + i * 16, 288, 36 + i * 16, 1.4f, 0xB9D3DA)
    for (i in 0..7) box(246 + (i % 4) * 11, 27 + (i / 4) * 16, 7, 9, listOf(0xFFB27A, 0x7FC4E8, 0x9BE3C2, 0xFF9AB5)[(i * 3) % 4], 1.5f)
}

fun Stage.clinicFront(door: Float = 0f) {
    daySky(); cloud(50, 30); cloud(140, 20, .7f); grass(148); box(0, 156, 320, 44, 0xD9D3C6); box(0, 154, 320, 4, 0xF1EDE4)
    box(176, 44, 132, 112, 0xFFFFFF, 2); box(176, 44, 132, 8, 0x3FA796); box(170, 38, 144, 8, 0x2F8C7C, 2)
    circ(242, 34, 17, 0xFFFFFF); box(238, 22, 8, 24, 0xE5484D, 1.5f); box(230, 30, 24, 8, 0xE5484D, 1.5f)
    box(192, 58, 100, 14, 0x3FA796, 2); write("CLINIC", 242, 69, 7.5f, 0xFFFFFF)
    for (wx in listOf(184, 270)) { box(wx, 84, 28, 30, 0xCFE6EC, 1); box(wx + 2, 86, 24, 26, 0x8FD3F5); line(wx + 14, 86, wx + 14, 112, 1.4f, 0xFFFFFF) }
    box(220, 82, 42, 74, 0xBFD8DE); box(222, 84, 38, 72, 0xFFF3D0)
    box(222 - 17 * door, 84, 18.6f, 72, 0x8FD3F5, a = .9f); box(241.4f + 17 * door, 84, 18.6f, 72, 0x8FD3F5, a = .9f)
    tree(30, 154, .9f); bush(160, 156, .8f)
}

fun Stage.zoo() {
    daySky(); cloud(70, 24); cloud(240, 34, .9f); hills(108, 0x8FCB86); grass(146, 0x94CF74); palm(300, 150, .8f, 6); tree(20, 150, .8f)
}

fun Stage.jungle() {
    fade(0, 0, 320, 200, 0xBFE8B0, 0x7CC08A)
    for (i in 0..9) { val x = i * 36 - 6; box(x, 0, 9 + scatter(i, 21) * 7, 160, 0x7FAF7C, a = .8f) }
    for (i in 0..14) circ(i * 24 - 6, scatter(i, 22) * 22, 26, if (i % 2 == 0) 0x4F9E5C else 0x3F8C52)
    fade(0, 150, 320, 50, 0x6BA956, 0x4E8A48)
    for (i in 0..9) at(i * 36 + 8, 156, .9f + scatter(i, 23) * .5f) { for (r in listOf(-60, -30, 0, 30, 60)) at(0, 0, 1, r) { svg("M0 0C-5 -10 -3 -22 0 -26C3 -22 5 -10 0 0Z", if (r % 20 == 0) 0x3F8C52 else 0x57A862) } }
    svg("M40 0C44 30 30 40 38 66M284 0C278 26 292 44 282 72", 0x3B7A46, 3)
}

fun Stage.street(night: Boolean = false) {
    if (night) nightSky() else { daySky(); cloud(60, 22); cloud(210, 30, .8f) }
    val cs = listOf(0xF4B183, 0x9CC6E8, 0xF7D77E, 0xB9A3DC, 0x9ED6B4, 0xF29C9C)
    for (i in 0..6) {
        val h = 56 + scatter(i, 31) * 46; val x = i * 48 - 8; val c = if (night) dark(cs[i % 6], .5f) else cs[i % 6]
        box(x, 140 - h, 46, h, c, 1); box(x, 140 - h, 46, 4, dark(c, .15f))
        for (r in 0..((h - 22) / 16).toInt()) for (k in 0..2) box(x + 6 + k * 13, 148 - h + r * 16, 8, 9, if (night) 0xFFE08A else 0xEAF7FD, 1)
    }
    box(0, 136, 320, 12, 0xD9D3C6); box(0, 146, 320, 3, 0xB8B1A3)
    box(0, 149, 320, 51, if (night) 0x3F4050 else 0x6B6F7C)
    for (i in 0..7) box(i * 44 + 8, 173, 24, 3, 0xF4F1E4, 1)
}

fun Stage.shop() {
    room(0xFDE7C5, 0xDDB889)
    for (j in 0..2) box(14, 36 + j * 32, 292, 5, 0xA9744A, 1)
    box(10, 14, 5, 134, 0x8A5A34); box(305, 14, 5, 134, 0x8A5A34)
}

fun Stage.sea(y: N = 110) {
    daySky(); cloud(60, 30); cloud(230, 22, 1.1f); fade(0, y, 320, 200 - y.toFloat(), 0x3AA6DC, 0x1F78B8)
}

/** Rows of small waves that slide along. */
fun Stage.waves(y: N, rows: Int = 3, c: Int = 0xFFFFFF, a: N = .5f, gap: N = 14) {
    for (r in 0 until rows) for (i in -1..8) {
        val x = i * 44 + (r % 2) * 22 + ((t * (6 + r * 2)) % 44)
        val yy = y.toFloat() + r * gap.toFloat() + wob(.4f, 1.2f, i * .2f + r * .3f)
        arc(x, yy, 9, 4, 200, 140, 1.8f, c, a)
    }
}

fun Stage.desert() {
    fade(0, 0, 320, 200, 0xFFD48A, 0xFFF0C9); svg("M0 120C50 96 90 100 140 118C190 92 250 90 320 116L320 200L0 200Z", 0xF0BE6E)
    svg("M0 146C70 128 130 142 190 140C240 132 290 136 320 142L320 200L0 200Z", 0xE8AC58)
    for ((x, s) in listOf(38f to .9f, 288f to 1.1f)) at(x, 146, s) { line(0, 0, 0, -30, 8, 0x5DA45C); svg("M0 -12L-10 -12L-10 -22M0 -8L10 -8L10 -19", 0x5DA45C, 5) }
}

fun Stage.snow() {
    fade(0, 0, 320, 200, 0xAFC9E6, 0xE9F3FB); svg("M0 128C60 104 120 112 170 126C220 104 280 106 320 120L320 200L0 200Z", 0xDCE9F5); svg("M0 150C80 138 200 148 320 142L320 200L0 200Z", 0xFFFFFF)
    for ((x, s) in listOf(22f to 1f, 52f to .7f, 300f to 1.1f)) at(x, 150, s) { box(-3, -10, 6, 10, 0x7E5636); for (i in 0..2) { poly(0x3F7A5A, -20 + i * 5, -8 - i * 16, 20 - i * 5, -8 - i * 16, 0, -34 - i * 15); poly(0xFFFFFF, -8 + i * 2, -23 - i * 15.4f, 8 - i * 2, -23 - i * 15.4f, 0, -34 - i * 15) } }
}

/** A cosy brick cottage in the snow. */
fun Stage.cottage(x: N, y: N, s: N = 1f) = at(x, y, s) {
    box(-36, -44, 72, 44, 0xC97B5E); svg("M-36 -30L36 -30M-36 -16L36 -16", 0xB0654A, 1); poly(0x7A4438, -44, -42, 0, -78, 44, -42); poly(0xFFFFFF, -46, -44, 0, -82, 46, -44, 38, -46, 0, -74, -38, -46)
    box(18, -78, 10, 20, 0xB0654A); box(16, -81, 14, 5, 0xFFFFFF, 2); box(-8, -26, 16, 26, 0x4C7A5A, 1); for (wx in listOf(-24, 24)) { box(wx - 7, -30, 14, 13, 0xFFE9A8, 1); line(wx, -30, wx, -17, 1.4f, 0xFFFFFF) }
}

fun Stage.sportsField() {
    daySky(); cloud(60, 24); cloud(250, 30, .9f); hills(104, 0xA8DC92); grass(134)
    box(0, 150, 320, 50, 0xD9714E); for (i in 0..3) box(0, 151 + i * 15, 320, 1.6f, 0xFFFFFF, a = .85f)
    svg("M0 40C60 62 100 62 160 42C220 62 260 62 320 40", 0xFFFFFF, 1.4f)
    for (i in 0..15) { val p = i / 15f; val u = (p * 2) % 1f; at(p * 320, 41 + 62 * u * (1 - u)) { poly(listOf(0xE5484D, 0xFFC83D, 0x3F87D9, 0x57B368)[i % 4], -6, 0, 6, 0, 0, 11) } }
}

/** An indoor court with a net in the middle. */
fun Stage.court() {
    room(0xCFE6D6, 0x4FA36C, 134); for (i in 0..5) box(i * 56 + 6, 14, 42, 26, 0xE9F8FA, 2)
    box(0, 134, 320, 66, 0x4FA36C); svg("M20 194L50 142L270 142L300 194Z", 0xFFFFFF, 2)
}
fun Stage.net() { line(160, 192, 160, 108, 3, 0x5A5A6C); for (i in 0..5) line(160, 110 + i * 7, 176 - 0, 100 + i * 6, .7f, 0xFFFFFF, .0f); box(158, 108, 4, 34, 0xFFFFFF, 1); for (i in 0..4) line(158, 113 + i * 6, 162, 113 + i * 6, .8f, 0x8A93A0) }
