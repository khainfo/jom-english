package com.jomenglish.app.ui.story

import androidx.compose.ui.geometry.Offset
import kotlin.math.floor

// Things that move by themselves: weather, sparkles, sounds and marks.

fun Stage.rain(a: N = 1f, n: Int = 46, left: N = 0, right: N = 320, bottom: N = 196) {
    val l = left.toFloat(); val w = right.toFloat() - l
    for (i in 0 until n) {
        val f = (t * (1.5f + scatter(i, 40) * .6f) + scatter(i, 41)) % 1f
        val x = l + ((scatter(i, 42) * w * 1.1f) - f * 14); val y = -14 + f * (bottom.toFloat() + 10)
        if (x > l) line(x, y, x - 1.8f, y + 10, 1.3f, 0xDDF1FF, .75f * a.toFloat())
    }
    for (i in 0 until n / 5) {
        val f = (t * 1.7f + scatter(i, 43)) % 1f; val k = floor(t * 1.7f + scatter(i, 43)).toInt()
        val x = l + scatter(i * 7 + k, 44) * w; val y = bottom.toFloat() - 4 - scatter(i * 5 + k, 45) * 34
        arc(x, y, 1 + f * 5, .6f + f * 1.6f, 0, 360, 1, 0xEAF7FF, (1 - f) * .8f * a.toFloat())
    }
}

fun Stage.sun(x: N, y: N, r: N = 18, face: Boolean = false) {
    glow(x, y, r.toFloat() * 3, 0xFFE680, .6f)
    for (i in 0..11) at(x, y, 1, i * 30 + t * 12) { line(r.toFloat() * 1.25f, 0, r.toFloat() * (1.5f + .12f * wob(.6f, 1, i % 2 * .5f)), 0, r.toFloat() * .14f, 0xFFC22E) }
    circ(x, y, r, 0xFFD23F); circ(x.toFloat() - r.toFloat() * .15f, y.toFloat() - r.toFloat() * .15f, r.toFloat() * .75f, 0xFFDF6B)
    if (face) at(x, y, r.toFloat() / 20) { arc(-6, -2, 2.6f, 3, 195, 150, 1.8f, 0x8A4A1C); arc(6, -2, 2.6f, 3, 195, 150, 1.8f, 0x8A4A1C); arc(0, 2, 6, 6, 20, 140, 1.8f, 0x8A4A1C); circ(-11, 4, 2.6f, 0xFF8A4A, .6f); circ(11, 4, 2.6f, 0xFF8A4A, .6f) }
}

fun Stage.moon(x: N, y: N, r: N = 14) { glow(x, y, r.toFloat() * 3, 0xFFF3C4, .4f); circ(x, y, r, 0xFFF3C4); circ(x.toFloat() - r.toFloat() * .3f, y.toFloat() + r.toFloat() * .2f, r.toFloat() * .18f, 0xEBDCA0); circ(x.toFloat() + r.toFloat() * .35f, y.toFloat() - r.toFloat() * .25f, r.toFloat() * .13f, 0xEBDCA0) }

fun Stage.crescent(x: N, y: N, s: N = 1f) = at(x, y, s) { glow(0, 0, 40, 0xFFF3C4, .4f); svg("M4 -16C-16 -14 -18 14 4 16C-6 8 -6 -8 4 -16Z", 0xFFE68A) }

fun Stage.star(x: N, y: N, r: N, c: Int = 0xFFD23F, rot: N = 0, a: N = 1f) = at(x, y, r.toFloat() / 10, rot) { svg("M0 -10L2.900 -4L9.500 -3L4.700 1.600L5.900 8.100L0 5L-5.900 8.100L-4.700 1.600L-9.500 -3L-2.900 -4Z", c, a = a) }

/** Small four-pointed lights that come and go around a place. */
fun Stage.sparkles(x: N, y: N, rx: N, ry: N, n: Int = 6, c: Int = 0xFFE680, size: N = 5) {
    for (i in 0 until n) {
        val f = (t * .8f + i / n.toFloat()) % 1f
        val k = floor(t * .8f + i / n.toFloat()).toInt()
        at(x.toFloat() + (scatter(i + k * 3, 50) * 2 - 1) * rx.toFloat(), y.toFloat() + (scatter(i + k * 5, 51) * 2 - 1) * ry.toFloat(), size.toFloat() / 5 * kotlin.math.sin(f * 3.14f)) { svg("M0 -5Q0 0 5 0Q0 0 0 5Q0 0 -5 0Q0 0 0 -5Z", c); svg("M0 -3L3 0L0 3L-3 0Z", c) }
    }
}

/** Curved lines that say "this makes a noise", opening towards [rot] degrees. */
fun Stage.noise(x: N, y: N, rot: N = 0, c: Int = 0xFFFFFF, s: N = 1f, freq: N = 2) {
    for (i in 0..2) { val f = (t * freq.toFloat() + i / 3f) % 1f; at(x, y, s, rot) { arc(0, 0, 5 + f * 13, 5 + f * 13, -32, 64, 2.2f, c, 1 - f) } }
}

/** Short lines bursting out of a place: a clap, a stamp or a knock. [p] goes 0 to 1. */
fun Stage.burst(x: N, y: N, r: N, p: N, c: Int = 0xFFC22E, n: Int = 8, w: N = 2.4f) {
    val q = p.toFloat(); if (q <= 0f || q >= 1f) return
    for (i in 0 until n) at(x, y, 1, i * 360f / n) { line(r.toFloat() * (.35f + q * .5f), 0, r.toFloat() * (.55f + q * .5f), 0, w.toFloat() * (1 - q * .6f), c, 1 - q * q) }
}

fun Stage.splash(x: N, y: N, r: N, p: N, c: Int = 0xBDE8FF) {
    val q = p.toFloat(); if (q <= 0f || q >= 1f) return
    for (i in 0..8) { val u = (i - 4) / 4f; val h = (1 - u * u * .5f) * r.toFloat(); oval(x.toFloat() + u * r.toFloat() * (.4f + q), y.toFloat() - h * 4 * q * (1 - q) , 2.2f, 3.2f, c, 1 - q * .6f) }
    arc(x, y, r.toFloat() * (.4f + q), r.toFloat() * .25f * (.4f + q), 0, 360, 1.8f, 0xFFFFFF, 1 - q)
}

fun Stage.heart(x: N, y: N, s: N = 1f, c: Int = 0xF25C78, a: N = 1f) = at(x, y, s) { svg("M0 7C-12 -2 -7 -10 0 -4C7 -10 12 -2 0 7Z", c, a = a) }

fun Stage.hearts(x: N, y: N, n: Int = 3, c: Int = 0xF25C78, from: N = 0) {
    if (t < from.toFloat()) return
    for (i in 0 until n) { val f = ((t - from.toFloat()) * .5f + i / n.toFloat()) % 1f; heart(x.toFloat() + (i - (n - 1) / 2f) * 9 + wob(.7f, 2, i * .3f), y.toFloat() - f * 26, .5f + f * .5f, c, 1 - f * f) }
}

fun Stage.music(x: N, y: N, n: Int = 4, spread: N = 40, c: Int = 0x7A5CC8) {
    for (i in 0 until n) {
        val f = (t * .45f + i / n.toFloat()) % 1f
        at(x.toFloat() + (i % 2 * 2 - 1) * spread.toFloat() * .3f * f + (scatter(i, 60) - .5f) * spread.toFloat(), y.toFloat() - f * 44, 1, wob(.8f, 14, i * .3f)) {
            val a = kotlin.math.sin(f * 3.14f)
            if (i % 2 == 0) { oval(0, 0, 3.4f, 2.6f, c, a); line(3, 0, 3, -12, 1.6f, c, a); svg("M3 -12C5 -9 8 -9 7 -5", c, 1.6f, a) }
            else { oval(-3, 0, 3, 2.4f, c, a); oval(6, -1, 3, 2.4f, c, a); svg("M-.4 0L-.4 -11L8.6 -12L8.600 -1", c, 1.8f, a) }
        }
    }
}

/** Coloured paper falling. */
fun Stage.confetti(from: N = 0, n: Int = 34, a: N = 1f) {
    if (t < from.toFloat()) return
    for (i in 0 until n) {
        val y = (t - from.toFloat()) * (34 + scatter(i, 70) * 30) - scatter(i, 71) * 190
        if (y < -5) continue
        val yy = if (y > 205) y % 205 else y
        at(scatter(i, 72) * 320 + wob(.5f, 6, scatter(i, 73)), yy, 1, t * 160 * (scatter(i, 74) - .5f) + i * 40, sy = .4f + abs1(wob(1.2f, 1, scatter(i, 75))) * .6f) { box(-2.6f, -1.8f, 5.2f, 3.6f, FUN[i % 6], .6f, a) }
    }
}
private fun abs1(v: Float) = if (v < 0) -v else v
val FUN = intArrayOf(0xE5484D, 0xFFC83D, 0x3F87D9, 0x57B368, 0x9B62C4, 0xFF8FB3)

fun Stage.smoke(x: N, y: N, s: N = 1f, c: Int = 0xFFFFFF, a: N = .6f, n: Int = 3) {
    for (i in 0 until n) { val f = (t * .4f + i / n.toFloat()) % 1f; at(x.toFloat() + wob(.4f, 3, i * .3f) * f, y.toFloat() - f * 22 * s.toFloat(), s.toFloat() * (.5f + f)) { svg("M0 4C-6 0 4 -4 -1 -9", c, 2.6f, a.toFloat() * kotlin.math.sin(f * 3.14f)) } }
}

fun Stage.zzz(x: N, y: N, c: Int = 0x5B6BB5, dir: Int = 1) {
    for (i in 0..2) { val f = (t * .35f + i / 3f) % 1f; at(x.toFloat() + dir * f * 22 + wob(.5f, 2, f), y.toFloat() - f * 30, .5f + f * .8f, wob(.4f, 10)) { svg("M-4 -4.500L4 -4.500L-4 4.500L4 4.500", c, 2.2f, kotlin.math.sin(f * 3.14f)) } }
}

/** A speech or thought bubble; [tail] is where it points. Draw what is said with its middle at 0, 0. */
inline fun Stage.bubble(x: N, y: N, rx: N, ry: N, tail: Offset?, p: N = 1f, think: Boolean = false, inside: Stage.() -> Unit) {
    val k = p.toFloat(); if (k <= 0.02f) return
    val tx = tail?.let { it.x - x.toFloat() } ?: 0f; val ty = tail?.let { it.y - y.toFloat() } ?: 0f
    at(x, y, k) {
        if (tail != null) {
            if (think) for (i in 0..2) { val f = .55f + i * .17f; circ(tx * f, ty * f, 4.6f - i * 1.3f, 0xFFFFFF) }
            else { val l = kotlin.math.hypot(tx, ty).coerceAtLeast(1f); val nx = -ty / l * 6; val ny = tx / l * 6; poly(0xFFFFFF, nx, ny, -nx, -ny, tx * .8f, ty * .8f) }
        }
        if (think) { oval(0, 0, rx, ry, 0xFFFFFF); for (i in 0..7) { val an = i * .785f; circ(kotlin.math.cos(an) * rx.toFloat() * .8f, kotlin.math.sin(an) * ry.toFloat() * .75f, ry.toFloat() * .38f, 0xFFFFFF) } }
        else box(-rx.toFloat(), -ry.toFloat(), rx.toFloat() * 2, ry.toFloat() * 2, 0xFFFFFF, minOf(rx.toFloat(), ry.toFloat()) * .7f)
        inside()
    }
}

fun Stage.no(x: N, y: N, r: N, p: N = 1f) = at(x, y, r.toFloat() / 10 * p.toFloat()) { line(-7, -7, 7, 7, 4.4f, 0xE5484D); line(7, -7, -7, 7, 4.4f, 0xE5484D) }
fun Stage.yes(x: N, y: N, r: N, p: N = 1f) = at(x, y, r.toFloat() / 10 * p.toFloat()) { svg("M-8 0L-2 6L8 -7", 0x2E9E5B, 4.4f) }

/** Lines behind something fast, going to the left of [x]. */
fun Stage.speed(x: N, y: N, h: N, len: N = 26, c: Int = 0xFFFFFF, dir: Int = 1) {
    for (i in 0..3) { val f = (t * 3 + scatter(i, 80)) % 1f; val yy = y.toFloat() + h.toFloat() * (i / 3f); val xx = x.toFloat() - dir * f * 12; line(xx, yy, xx - dir * len.toFloat() * (.5f + scatter(i, 81) * .5f), yy, 1.8f, c, (1 - f) * .85f) }
}

fun Stage.dust(x: N, y: N, c: Int = 0xD9C39A, dir: Int = 1) {
    for (i in 0..3) { val f = (t * 1.8f + i / 4f) % 1f; circ(x.toFloat() - dir * f * 22, y.toFloat() - f * 7, 2.5f + f * 4, c, (1 - f) * .6f) }
}

/** A mark that a wet shoe leaves, drying slowly. */
fun Stage.footprint(x: N, y: N, c: Int, a: N, dir: Int = 1) = at(x, y, 1.5, 0, sx = dir) {
    oval(2, 0, 4.4f, 2.1f, c, a); oval(-4.4f, .2f, 2.5f, 1.7f, c, a); box(-4, -1, 5, 2.2f, c, 1, a)
    oval(2.5f, -.7f, 2.2f, .6f, 0xEAF7FF, a.toFloat() * .75f); circ(-4.6f, -.3f, .7f, 0xEAF7FF, a.toFloat() * .75f)
}

fun Stage.leaves(n: Int = 10, speed: N = 60, c: Int = 0x7CC768) {
    for (i in 0 until n) { val f = (t * speed.toFloat() / 340 * (.7f + scatter(i, 90) * .6f) + scatter(i, 91)) % 1f; at(-10 + f * 340, 20 + scatter(i, 92) * 150 + wob(.6f, 9, scatter(i, 93)), 1, t * 200 + i * 50) { svg("M-4 0C-2 -4 3 -3 5 0C3 3 -2 3 -4 0Z", if (i % 3 == 0) 0xF7C548 else c) } }
}

/** Wind drawn as curling lines. */
fun Stage.wind(a: N = .9f) {
    for (i in 0..4) { val f = (t * .45f + scatter(i, 95)) % 1f; at(-60 + f * 420, 24 + i * 27, 1f) { svg("M-34 0C-16 -5 0 3 12 -2C20 -6 20 -14 13 -13C8 -12 9 -7 13 -7", 0xFFFFFF, 2.2f, a.toFloat() * kotlin.math.sin(f * 3.14f)) } }
}

fun Stage.snowfall(n: Int = 44) {
    for (i in 0 until n) { val f = (t * (.12f + scatter(i, 97) * .1f) + scatter(i, 98)) % 1f; circ(scatter(i, 99) * 330 + wob(.3f, 6, scatter(i, 96)), f * 210 - 6, 1.2f + scatter(i, 94) * 1.6f, 0xFFFFFF, .95f) }
}
