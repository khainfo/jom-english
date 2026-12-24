package com.jomenglish.app.ui.story

import kotlin.math.abs

// Animals. x, y is the ground under them; dir 1 faces right.

private const val INK = 0x33222A

private fun Stage.eye(x: N, y: N, r: N, seed: N = 0f, closed: Boolean = false) {
    if (closed || (t + seed.toFloat()) % 3.6f < .13f) arc(x, y, r, r.toFloat() * .7f, 15, 150, r.toFloat() * .5f, INK)
    else { circ(x, y, r, INK); circ(x.toFloat() + r.toFloat() * .3f, y.toFloat() - r.toFloat() * .35f, r.toFloat() * .38f, 0xFFFFFF) }
}

enum class Cat { SIT, WALK, SLEEP, LOAF }

fun Stage.cat(x: N, y: N, s: N = 1f, dir: Int = 1, c: Int = 0x35323F, pose: Cat = Cat.SIT, patch: Int = -1, happy: Boolean = false) = at(x, y, s, 0, sx = dir) {
    val tail = wob(.5f, 8); val d = dark(c, .25f); val belly = light(c, .16f)
    fun face(hx: Float, hy: Float, asleep: Boolean) = at(hx, hy) {
        svg("M-10 -4L-9 -15L-2 -9ZM10 -4L9 -15L2 -9Z", c); svg("M-8 -7L-7.500 -12L-4 -9ZM8 -7L7.500 -12L4 -9Z", 0xF4A9A0)
        oval(0, 0, 11.5f, 9.5f, c); if (patch >= 0) { oval(-6, -3, 5, 5, patch) ; oval(7, -5, 3.5f, 3, 0x33303A) }
        if (asleep || happy) { arc(-4.5f, 0, 2.6f, 2.2f, if (happy) 195 else 15, 150, 1.4f, if (c < 0x606060) 0xFFE9A8 else INK); arc(4.5f, 0, 2.6f, 2.2f, if (happy) 195 else 15, 150, 1.4f, if (c < 0x606060) 0xFFE9A8 else INK) }
        else { oval(-4.5f, 0, 3, 3.2f, 0xFFE27A); oval(4.5f, 0, 3, 3.2f, 0xFFE27A); if (t % 3.3f > .13f) { oval(-4.2f, 0, 1.2f, 2.8f, INK); oval(4.8f, 0, 1.2f, 2.8f, INK) } }
        svg("M-1.500 3L1.500 3L0 4.800Z", 0xF4A9A0); svg("M0 4.800C-.5 7 -3 7 -3.500 6M0 4.800C.5 7 3 7 3.500 6", light(c, .5f), 1)
        svg("M-8 3L-15 2M-8 5L-15 6M8 3L15 2M8 5L15 6", light(c, .6f), .7f)
    }
    when (pose) {
        Cat.SIT -> {
            at(-9, -3, 1, tail) { svg("M0 0C-14 2 -18 -8 -13 -17", c, 4.5f) }
            svg("M-11 0C-14 -16 -6 -26 2 -27C9 -26 12 -14 11 0Z", c); oval(3, -10, 5, 8, belly); oval(-1, -1.5f, 4, 2.6f, d); oval(8, -1.5f, 4, 2.6f, d)
            face(3f, -31f + wob(.35f, .4f), false)
        }
        Cat.WALK -> {
            at(-16, -17, 1, tail) { svg("M0 0C-12 -4 -14 -14 -9 -21", c, 4.5f) }
            for ((i, lx) in listOf(-12, -7, 8, 13).withIndex()) { val a = wob(1.8f, 22, if (i % 2 == 0) 0f else .5f); at(lx, -11, 1, a) { line(0, 0, 0, 9, 4.4f, if (i % 2 == 0) d else c) } }
            box(-19, -23, 36, 14, c, 7); if (patch >= 0) oval(-4, -20, 7, 4, patch)
            face(19f, -26f, false)
        }
        Cat.SLEEP, Cat.LOAF -> {
            oval(0, -8, 20, 9 + wob(.3f, .5f), c); if (patch >= 0) oval(-6, -13, 7, 4, patch); svg("M-16 -4C-22 2 -4 3 6 0", d, 4.5f); face(13f, if (pose == Cat.LOAF) -18f else -9f, pose == Cat.SLEEP)
        }
    }
}

fun Stage.hen(x: N, y: N, s: N = 1f, dir: Int = 1, c: Int = 0xF3EDE2, peck: Float = 0f, step: Float = 0f) = at(x, y, s, 0, sx = dir) {
    val a = kotlin.math.sin(step * 6.28f) * 24
    at(-1, -9, 1, a) { svg("M0 0L0 9M-3 9L4 9", 0xF08A24, 1.8f) }; at(3, -9, 1, -a) { svg("M0 0L0 9M-3 9L4 9", 0xF08A24, 1.8f) }
    svg("M-14 -18C-24 -28 -20 -34 -14 -33C-12 -24 0 -26 8 -22C14 -14 8 -6 0 -7C-8 -6 -14 -10 -14 -18Z", c)
    svg("M-9 -18C-6 -9 4 -10 5 -18Z", dark(c, .14f)); svg("M-18 -30L-13 -24M-14 -32L-10 -25", dark(c, .2f), 1.4f)
    at(6, -20, 1, peck * 95) {
        svg("M-6 6C-3 -4 -5 -12 1 -16C8 -18 10 -10 8 -4L6 4Z", c); svg("M-3 -15C-4 -21 0 -21 0 -18C1 -23 5 -22 4 -18C7 -21 9 -17 6 -14Z", 0xE5484D)
        poly(0xF7A92B, 8, -12, 14, -9.5f, 8, -7.5f); oval(8, -4.5f, 1.8f, 3, 0xE5484D); circ(4.5f, -11, 1.5f, INK)
    }
}

fun Stage.cow(x: N, y: N, s: N = 1f, dir: Int = 1, moo: Float = 0f) = at(x, y, s, 0, sx = dir) {
    at(-30, -44, 1, wob(.6f, 12)) { svg("M0 0C-7 6 -6 16 -8 24", 0xF7F3EC, 2.4f); oval(-8, 26, 2.6f, 5, 0x3A3340) }
    for (lx in listOf(-24, -14, 12, 21)) { box(lx - 3.5f, -20, 7, 20, if (lx == -14 || lx == 12) 0xE3DCD2 else 0xF7F3EC, 2); box(lx - 3.5f, -4, 7, 4, 0x4A3A34, 1) }
    oval(-3, -17, 8, 4, 0xF6B6B0); svg("M-32 -40C-34 -56 -20 -54 0 -54C16 -56 30 -52 29 -38C30 -22 20 -16 0 -17C-20 -15 -32 -20 -32 -40Z", 0xF7F3EC)
    svg("M-22 -53C-28 -42 -14 -34 -8 -42C-4 -50 -8 -54 -22 -53ZM8 -20C2 -30 14 -38 20 -30C24 -22 16 -16 8 -20ZM-28 -24C-24 -32 -16 -28 -18 -20Z", 0x3A3340)
    at(32, -50 + wob(.4f, .8f), 1, -moo * 14) {
        svg("M-10 -8C-20 -14 -22 -4 -12 -2ZM10 -8C20 -14 22 -4 12 -2Z", 0xE3DCD2); svg("M-7 -12C-12 -16 -11 -21 -8 -22M7 -12C12 -16 11 -21 8 -22", 0xD9C08A, 3)
        svg("M-11 -10C-10 -17 10 -17 11 -10L9 8C6 14 -6 14 -9 8Z", 0xF7F3EC); svg("M-11 -10C-10 -17 -2 -16 -1 -14L-3 0C-8 0 -11 -4 -11 -10Z", 0x3A3340)
        eye(-5.5f, -4, 2.3f, 1); eye(5.5f, -4, 2.3f, 1); circ(-6.3f, -5, .9f, 0xFFFFFF)
        oval(0, 9 , 10, 6.5f, 0xF6B6B0); circ(-3.5f, 7.5f, 1.3f, 0xB9716E); circ(3.5f, 7.5f, 1.3f, 0xB9716E); if (moo > .1f) oval(0, 14, 5, 5 * moo, 0x9E3A48)
    }
}

fun Stage.crab(x: N, y: N, s: N = 1f, c: Int = 0xE5402F) = at(x, y, s) {
    for (side in listOf(-1, 1)) {
        for (i in 0..2) { val a = wob(2.5f, 9, i * .33f + side * .2f); at(side * 13, -8 + i * 2.5f, 1, a * side) { svg(if (side > 0) "M0 0L9 -2L12 7" else "M0 0L-9 -2L-12 7", dark(c, .15f), 2.4f) } }
        at(side * 13, -14, 1, side * (10 + wob(1.4f, 9, side * .2f)), sx = side) { svg("M0 0C6 -2 9 -6 9 -9", c, 4); svg("M9 -8C2 -14 6 -24 13 -23L11 -16L17 -20C20 -14 16 -7 9 -8Z", c) }
        line(side * 5, -17, side * 6, -24, 2, c); circ(side * 6, -25, 3.6f, 0xFFFFFF); circ(side * 6 + wob(.3f, 1), -25, 1.9f, INK)
    }
    oval(0, -11, 17, 10, c); oval(-3, -15, 9, 3.5f, light(c, .3f), .6f); arc(0, -10, 5, 4, 20, 140, 1.5f, 0x8A1F1A)
}

fun Stage.bird(x: N, y: N, s: N = 1f, dir: Int = 1, c: Int = 0x3F87D9, fly: Boolean = true) = at(x, y, s, 0, sx = dir) {
    svg("M-10 0L-20 -5L-18 3Z", dark(c, .2f)); oval(0, 0, 11, 7, c); oval(1, 3, 7, 4, 0xFFF1D6); circ(9, -5, 5.6f, c); poly(0xF7A92B, 14, -6, 19, -4, 14, -3); circ(10.5f, -6, 1.3f, INK)
    if (fly) at(-1, -3, 1, 0, sy = wob(2.6f, 1)) { svg("M-6 0C-10 -10 -4 -16 -8 -20C2 -18 6 -8 5 0Z", dark(c, .25f)) } else svg("M-8 -2C-4 -7 4 -5 5 0C0 4 -6 3 -8 -2Z", dark(c, .25f))
}

fun Stage.duck(x: N, y: N, s: N = 1f, dir: Int = 1, c: Int = 0xFFD84A, quack: Float = 0f, swim: Boolean = true) = at(x, y + (if (swim) wob(.6f, 1.2f, x.toFloat() * .013f) else 0f).toDouble(), s, 0, sx = dir) {
    svg("M-20 -14C-24 -18 -20 -20 -16 -17C-6 -20 4 -18 14 -12C16 -4 8 2 -2 2C-12 2 -18 -4 -20 -14Z", c); svg("M-10 -11C-8 -3 2 -2 6 -9C0 -13 -6 -13 -10 -11Z", dark(c, .12f))
    at(11, -14, 1, -quack * 10) { oval(0, -9, 9, 9, c); eye(3, -11, 1.9f, x.toFloat() * .01f); svg("M7 -10C12 -12 17 -10 18 -8L8 -6Z", 0xF08A24); at(8, -7, 1, quack * 24) { svg("M0 0L9 0C7 3 3 3 0 2Z", 0xD8701C) } }
    if (swim) { oval(-2, 2.5f, 20, 2.6f, 0xFFFFFF, .55f) }
}
private operator fun N.plus(f: Double): Float = this.toFloat() + f.toFloat()

fun Stage.elephant(x: N, y: N, s: N = 1f, dir: Int = 1, trunk: Float = 0f) = at(x, y, s, 0, sx = dir) {
    val c = 0x9AA7BC; val d = dark(c, .14f)
    at(-42, -52, 1, wob(.5f, 10)) { svg("M0 0C-6 6 -5 14 -6 20", d, 3) }
    for (lx in listOf(-20, 24)) box(lx - 8, -28, 16, 28, d, 5)
    svg("M-46 -48C-48 -78 -24 -84 0 -82C26 -84 40 -70 38 -46C38 -26 20 -20 -4 -22C-30 -20 -46 -26 -46 -48Z", c)
    for (lx in listOf(-32, 12)) { box(lx - 9, -34, 18, 34, c, 6); for (i in -1..1) oval(lx + i * 5, -1.5f, 2.2f, 1.8f, 0xF1EDE4) }
    at(40, -66 + wob(.3f, 1)) {
        circ(6, 0, 21, c)
        val lift = trunk
        val p = androidx.compose.ui.graphics.Path().apply { moveTo(18f, 6f); cubicTo(34f, 14f, 34f, mixf(34f, 20f, lift), mixf(28f, 44f, lift) + wob(.5f, 2f), mixf(46f, -14f, lift)) }
        ds.drawPath(p, rgb(c), style = androidx.compose.ui.graphics.drawscope.Stroke(10f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        svg("M16 14C20 20 26 20 30 16", 0xFFFBEF, 4); eye(13, -5, 2.6f)
        arc(18, 10, 6, 5, 60, 90, 1.6f, dark(c, .4f)); at(-4, -2, 1, 0, sx = 1 + wob(.7f, .1f)) { svg("M6 -18C-14 -30 -34 -14 -28 8C-24 26 -4 24 4 12Z", d); svg("M2 -12C-12 -20 -26 -10 -22 6C-18 18 -4 16 0 8Z", 0xE9B8BE, a = .7f) }
    }
}

/** [arms] is how high the arms are, 0 to 1. */
fun Stage.monkey(x: N, y: N, s: N = 1f, dir: Int = 1, arms: Float = 0f, c: Int = 0x9A6238, hat: Boolean = false, hang: Boolean = false, laugh: Boolean = false, holds: (Stage.() -> Unit)? = null) = at(x, y, s, 0, sx = dir) {
    val skin = 0xF3CFA0; val d = dark(c, .15f)
    at(-7, -12, 1, wob(.7f, 8)) { svg("M0 0C-16 4 -24 -8 -16 -18C-12 -22 -8 -16 -12 -13", d, 3) }
    if (!hang) { line(-4, -9, -7, -2, 5, c); line(4, -9, 7, -2, 5, c); oval(-9, -1.5f, 5, 2.4f, skin); oval(9, -1.5f, 5, 2.4f, skin) } else { line(-4, -8, -8, 2, 5, c); line(4, -8, 7, 3, 5, c); circ(-8, 3, 3, skin); circ(7, 4, 3, skin) }
    oval(0, -17, 9.5f, 12, c); oval(1, -15, 6, 8.5f, skin)
    val a = mixf(35f, 160f, arms)
    for (side in listOf(-1, 1)) at(side * 7, -25, 1, -side * a + wob(1.5f, 6 * arms)) { line(0, 0, 0, 14, 4.6f, c); circ(0, 15, 3, skin); if (side == 1) at(0, 17, 1, side * a) { holds?.invoke(this) } }
    circ(-11, -38, 4.5f, c); circ(-11, -38, 2.6f, skin); circ(11, -38, 4.5f, c); circ(11, -38, 2.6f, skin); circ(0, -38, 11, c)
    svg("M0 -43C-9 -48 -11 -36 -6 -34C-10 -28 10 -28 6 -34C11 -36 9 -48 0 -43Z", skin)
    eye(-3.6f, -39, 1.7f, 2, laugh); eye(3.6f, -39, 1.7f, 2, laugh); circ(-1, -34.5f, .6f, INK); circ(1, -34.5f, .6f, INK)
    if (laugh) pie(0, -33, 4, 4, 0, 180, 0xA8323E) else arc(0, -34, 4, 3, 20, 140, 1.2f, INK)
    if (hat) at(0, -46) { strawHat(0, 0, .62f) }
}

fun Stage.orangutan(x: N, y: N, s: N = 1f, wave: Float = 0f) = at(x, y, s) {
    val c = 0xF07A1E; val d = dark(c, .16f); val skin = 0xC78F66
    // Both long arms: one holds the branch above, one waves.
    svg("M-14 -34C-34 -40 -34 -62 -24 -78", d, 10); circ(-24, -80, 5.5f, skin)
    svg("M-18 -8C-28 0 -26 8 -18 8", c, 10); svg("M18 -8C28 0 26 8 18 8", c, 10); oval(-17, 9, 6, 4, skin); oval(17, 9, 6, 4, skin)
    svg("M-22 -4C-26 -40 -12 -46 0 -46C12 -46 26 -40 22 -4C14 6 -14 6 -22 -4Z", c); for (i in 0..5) line(-17 + i * 7, -10 + i % 2 * 4, -18 + i * 7, 2 + i % 2 * 3, 2, d, .6f)
    at(17, -34, 1, -wave * 26 + wob(1.4f, 16 * wave)) { svg("M0 0C12 4 22 -6 24 -22", c, 10); circ(24.5f, -25, 5.5f, skin); for (i in -1..1) line(24.5f, -26, 24.5f + i * 4, -33, 2.4f, skin) }
    at(0, -54, 1, wob(.35f, 3)) { circ(0, -2, 19, c); svg("M-9 -18C-8 -28 -2 -24 0 -28C2 -24 8 -28 9 -18Z", c); oval(0, 1, 15.5f, 13, dark(skin, .08f)); oval(0, 6, 10.5f, 8, light(skin, .22f)); eye(-5, -3, 2.3f, 1); eye(5, -3, 2.3f, 1); circ(-1.6f, 3, .8f, INK); circ(1.6f, 3, .8f, INK); arc(0, 5, 6, 4.5f, 20, 140, 1.7f, INK) }
}

/** [up] is how far off the ground it is; legs stretch as it leaps. */
fun Stage.frog(x: N, y: N, s: N = 1f, dir: Int = 1, up: Float = 0f) = at(x, y.toFloat() - up, s, if (up > 1) -14 * dir else 0, sx = dir) {
    val c = 0x5CB83E; val d = dark(c, .16f); val fly = (up / 12).coerceIn(0f, 1f)
    at(-9, -6, 1, fly * 48) { svg("M0 0C-10 -6 -14 4 -6 5L4 6", d, 5); if (fly > .3f) svg("M-6 5L-18 8L-24 7", d, 4) }
    svg("M-16 -3C-16 -16 -4 -20 6 -19C18 -18 18 -4 10 -1C2 2 -10 2 -16 -3Z", c); oval(7, -4, 9, 5, 0xE4F2B8); line(6, -4, 9, 1, 3.6f, d); line(9, 1, 13, 1, 2.6f, d)
    for (ex in listOf(3, 12)) { circ(ex, -20, 5, c); circ(ex, -20, 3.4f, 0xFFFFFF); circ(ex + 1, -20, 1.9f, INK) }
    svg("M1 -10C7 -6 14 -7 18 -11", 0x2F6E22, 1.5f)
}

/** Only the back and head show above the water. [jaw] opens the mouth, 0 to 1. */
fun Stage.crocodile(x: N, y: N, s: N = 1f, dir: Int = 1, jaw: Float = 0f) = at(x, y, s, 0, sx = dir) {
    val c = 0x5C8F48; val d = dark(c, .2f)
    svg("M-66 0C-54 -8 -46 -12 -30 -14C-10 -18 10 -16 24 -10L26 2L-66 2Z", c); for (i in 0..7) poly(d, -52 + i * 9, -8 - minOf(i, 4) * 1.6f, -48 + i * 9, -15 - minOf(i, 4) * 1.4f, -43 + i * 9, -8 - minOf(i, 4) * 1.6f)
    at(22, -3, 1, jaw * 6) { svg("M-2 -4L40 -1C46 1 44 6 38 6L-2 6Z", dark(c, .08f)); for (i in 0..6) poly(0xFFFFFF, 8 + i * 5, -1.6f, 10.500f + i * 5, -6, 13 + i * 5, -1.4f) }
    at(20, -8, 1, -jaw * 26) { svg("M-4 4C-4 -10 6 -12 12 -8L40 -4C48 -3 47 4 40 4Z", c); for (i in 0..5) poly(0xFFFFFF, 11 + i * 5, 3.5f, 13.500f + i * 5, 8, 16 + i * 5, 3.5f); circ(8, -10, 4.8f, c); circ(8, -10, 3.2f, 0xFFF2A0); oval(9, -10, 1.1f, 2.8f, INK); circ(41, -4, 1.2f, INK) }
}

fun Stage.tiger(x: N, y: N, s: N = 1f) = at(x, y, s) {
    val c = 0xF59B32; val br = wob(.28f, 1.2f)
    svg("M-44 -8C-64 -10 -62 4 -44 0L-24 0", c, 7); svg("M-58 -8L-56 -2M-50 -11L-49 -5", 0x33222A, 3)
    svg("M-48 0C-54 -30 -26 -38 -2 -34C22 -34 34 -22 34 0Z", c); oval(-8, -4 , 34, 7, 0xFFF3DC)
    for (i in 0..4) at(-36 + i * 13, -31 - br * .5f + abs(i - 2) * 2, 1, -8 + i * 5) { svg("M-2.500 0L2.500 0L0 16Z", 0x33222A) }
    oval(20, -2.5f, 14, 4.5f, c); oval(33, -2, 5, 4, 0xFFF3DC)
    at(38, -15 + br, 1, 8) {
        circ(-12, -14, 6, c); circ(-12, -14, 3.4f, 0xFFF3DC); circ(12, -14, 6, c); circ(12, -14, 3.4f, 0xFFF3DC); oval(0, 0, 19, 16.5f, c)
        oval(-6, 7, 7.5f, 6, 0xFFF3DC); oval(6, 7, 7.5f, 6, 0xFFF3DC); svg("M-3 2L3 2L0 5.500Z", 0xD9626A); svg("M0 5.500L0 8M0 8C-1 11 -5 11 -6 9M0 8C1 11 5 11 6 9", 0x33222A, 1.4f)
        arc(-8, -2, 4, 3, 15, 150, 2, 0x33222A); arc(8, -2, 4, 3, 15, 150, 2, 0x33222A); svg("M0 -16L0 -9M-5 -15L-4 -10M5 -15L4 -10M-18 -2L-13 -1M-18 3L-13 3M18 -2L13 -1M18 3L13 3", 0x33222A, 2)
    }
}

fun Stage.shark(x: N, y: N, s: N = 1f, dir: Int = 1) = at(x, y, s, wob(.5f, 3), sx = dir) {
    val c = 0x6E8AA8
    at(-34, 0, 1, 0, sx = 1 + wob(1.2f, .2f)) { svg("M6 0C-6 -4 -12 -16 -16 -18C-14 -6 -14 6 -16 14C-10 12 -4 6 6 2Z", c) }
    svg("M-36 0C-16 -18 22 -20 40 -2C28 14 -10 16 -36 0Z", c); svg("M-28 3C-6 8 24 8 38 0C28 14 -10 16 -28 3Z", 0xF1F5F8); svg("M-6 -13C-4 -24 2 -30 6 -31C6 -22 8 -16 12 -12Z", dark(c, .1f)); svg("M2 6C-2 14 -8 18 -12 19C-10 12 -10 8 -8 5Z", dark(c, .1f))
    eye(25, -5, 2.4f); svg("M18 4C24 7 30 5 34 2", 0x33222A, 1.6f); for (i in 0..2) poly(0xFFFFFF, 20 + i * 4, 5, 22 + i * 4, 9, 24 + i * 4, 4.5f); svg("M10 -5L10 1M6 -5L6 1", dark(c, .3f), 1.2f)
}

fun Stage.whale(x: N, y: N, s: N = 1f, dir: Int = 1, spout: Boolean = false) = at(x, y, s, wob(.25f, 2), sx = dir) {
    val c = 0x3F6FC2
    at(-86, -8, 1, wob(.5f, 10)) { svg("M12 4C-4 2 -14 -14 -30 -18C-26 -6 -18 2 -10 6C-20 8 -26 14 -28 22C-12 20 2 14 12 10Z", c) }
    svg("M-84 -4C-50 -38 40 -46 84 -14C96 0 90 20 60 26C10 36 -40 22 -84 2Z", c); svg("M92 4C60 12 20 10 -10 16C10 30 50 30 66 25C86 20 92 12 92 4Z", 0xCFE3F7)
    for (i in 0..5) svg3w(i); svg("M10 18C4 34 -10 40 -18 40C-16 28 -10 20 -4 16Z", dark(c, .16f)); eye(56, -2, 3.6f); arc(72, 2, 14, 7, 60, 70, 2, 0x26457F)
    for (i in 0..6) circ(-40 + i * 13, -14 - (i % 3) * 4, 1.8f, light(c, .35f), .8f)
    if (spout) for (i in -2..2) { val f = (t * 1.1f + i * .13f + 1) % 1f; circ(30 + i * 7 * f * 2, -34 - f * 30 + f * f * 14, 3, 0xE6F7FF, 1 - f) }
}
private fun Stage.svg3w(i: Int) = line(20 + i * 9, 15, 24 + i * 9, 25 - i * .6f, 1.1f, 0x9DBCE0)

/** [run] steps the legs; [tired] hangs the head. */
fun Stage.horse(x: N, y: N, s: N = 1f, dir: Int = 1, run: Float = -1f, tired: Float = 0f, talk: Boolean = false) = at(x, y, s, 0, sx = dir) {
    val c = 0xA8653A; val d = dark(c, .18f); val mane = 0x4A2C22; val g = run >= 0
    val b = if (g) abs(kotlin.math.sin(run * 6.28f)) * 5 else 0f
    at(0, -b) {
        at(-28, -44, 1, if (g) 40 + wob(1.5f, 10) else wob(.5f, 8)) { svg("M0 0C-12 4 -12 18 -9 28C-4 22 0 12 3 4Z", mane) }
        for ((i, lx) in listOf(-20, 20, -24, 24).withIndex()) { val a = if (g) kotlin.math.sin(run * 6.28f + (if (lx > 0) 2.4f else 0f) + (i / 2) * .7f) * 40 else 0f; at(lx, -28, 1, a) { line(0, 0, 0, 13, 7, if (i < 2) d else c); at(0, 13, 1, if (g) abs(a) * .9f else 0f) { line(0, 0, 0, 12, 5, if (i < 2) d else c); box(-3.2f, 10, 7, 5, 0x3A2A28, 1) } } }
        svg("M-30 -40C-30 -54 -10 -50 4 -51C20 -54 32 -48 30 -36C28 -24 10 -26 -4 -25C-20 -22 -30 -26 -30 -40Z", c)
        at(24, -46, 1, tired * 55 + wob(.4f, 2)) {
            svg("M-8 8C-6 -10 2 -28 12 -34L22 -26C16 -16 14 -4 8 6Z", c); svg("M-10 4C-10 -14 0 -32 10 -38L14 -34C4 -24 -2 -10 -4 4Z", mane)
            at(14, -32, 1, 18) { svg("M-4 -8L-5 -16L1 -9Z", c); svg("M-8 -4C-4 -12 6 -10 12 -4L24 4C28 8 24 14 18 12L2 8C-6 8 -10 2 -8 -4Z", c); oval(21, 8, 5.5f, 5, light(c, .3f)); circ(22, 6, 1, INK); eye(5, -2, 2.3f, 1, tired > .8f && t % 2 < 1); if (talk) oval(18, 13, 4, 1 + abs(wob(2.2f, 3)), 0x8E2F3A) else arc(17, 9, 4, 3, 40, 90, 1.2f, INK); svg("M-4 -10C2 -12 6 -8 6 -5", mane, 3.4f) }
        }
    }
}

fun Stage.camel(x: N, y: N, s: N = 1f, dir: Int = 1, step: Float = -1f, talk: Boolean = false, hat: Boolean = false) = at(x, y, s, 0, sx = dir) {
    val c = 0xD9A25C; val d = dark(c, .16f); val g = step >= 0
    at(-28, -46, 1, wob(.5f, 9)) { svg("M0 0C-6 6 -5 12 -7 18", d, 2.6f); oval(-7, 20, 2.4f, 4, 0x7A5230) }
    for ((i, lx) in listOf(-18, 18, -23, 23).withIndex()) { val a = if (g) kotlin.math.sin(step * 6.28f + (if (lx > 0) 3.14f else 0f) + (i / 2) * 1.57f) * 20 else 0f; at(lx, -32, 1, a) { line(0, 0, 0, 28, 5.6f, if (i < 2) d else c); circ(0, 14, 3.6f, if (i < 2) d else c); oval(1.5f, 30, 5, 2.6f, 0x8A6038) } }
    svg("M-30 -44C-28 -56 -18 -54 -14 -60C-8 -78 8 -78 13 -60C18 -54 30 -54 30 -42C28 -30 10 -30 -4 -30C-22 -28 -30 -32 -30 -44Z", c); svg("M-10 -64C-6 -74 6 -74 10 -64C4 -60 -4 -60 -10 -64Z", 0xB5793A)
    svg("M-16 -58L14 -58L18 -40L-18 -40Z", 0xC23B4E); svg("M-17 -48L17 -48", 0xFFC83D, 3); svg("M-18 -40L18 -40", 0xFFC83D, 2)
    at(26, -44, 1, if (g) kotlin.math.sin(step * 6.28f) * 4 else wob(.4f, 2)) {
        svg("M-2 2C12 8 14 -8 14 -24", c, 9.5f); at(16, -30) { svg("M-6 -8L-8 -14L-2 -10Z", c); svg("M-9 -4C-6 -12 6 -11 12 -5C20 -4 20 6 13 6C4 8 -8 6 -9 -4Z", c); eye(2, -4, 2.4f, .5f); line(5, -8, 8, -9, 1.2f, INK); circ(15, -2, .9f, INK); if (talk) oval(12, 4, 4, 1 + abs(wob(2.2f, 2.6f)), 0x8E2F3A) else arc(11, 1, 5, 3.500f, 30, 110, 1.3f, INK); if (hat) at(-1, -10, .5f) { crownHat() } }
    }
}
private fun Stage.crownHat() = svg("M-14 0L-16 -16L-7 -8L0 -20L7 -8L16 -16L14 0Z", 0xFFC83D)

/** A museum dinosaur made of bones. */
fun Stage.dinosaur(x: N, y: N, s: N = 1f, roar: Float = 0f) = at(x, y, s) {
    val c = 0xF6EBCF; val d = 0xD9C69A
    svg("M-20 -64C-50 -62 -70 -40 -96 -26", d, 7); for (i in 0..7) at(-30 - i * 8.5f, -61 + i * 4.500f, 1 - i * .08f) { line(0, -5, 0, 5, 4, c) }
    svg("M-12 -58L-20 -34L-6 -20L-14 -2", c, 7); svg("M8 -58L16 -36L4 -20L10 -2", d, 7); svg("M-20 -1L-4 -1M4 -1L20 -1", c, 5)
    svg("M-22 -66C0 -74 22 -78 34 -98", d, 7); for (i in 0..5) svg3r(i); svg("M26 -72L38 -62L34 -56M26 -72L36 -56", c, 3)
    at(36, -102, 1, wob(.3f, 2)) { svg("M-14 2C-16 -16 0 -22 12 -18L42 -10C48 -8 47 0 42 0L4 2Z", c); circ(4, -9, 5, 0x5A4A3E); circ(4, -9, 1.6f, 0xFFD23F); circ(36, -7, 1.6f, 0x5A4A3E); for (i in 0..6) poly(0xFFFFFF, 12 + i * 4.500f, 0, 14 + i * 4.500f, 6, 16 + i * 4.500f, 0); at(0, 2, 1, 10 + roar * 14) { svg("M-6 0L38 4C40 8 36 10 32 10L2 10C-6 10 -8 6 -6 0Z", d); for (i in 0..5) poly(0xFFFFFF, 12 + i * 4.500f, 2.500f, 14 + i * 4.500f, -3, 16 + i * 4.500f, 2.500f) } }
}
private fun Stage.svg3r(i: Int) = at(-14 + i * 7, -67 - i * 2.2f, 1, -8) { svg("M0 0C-8 8 -6 20 4 24", 0xF6EBCF, 3) }
