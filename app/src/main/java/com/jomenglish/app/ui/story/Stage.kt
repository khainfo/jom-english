package com.jomenglish.app.ui.story

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

/** Scenes are drawn on a stage this many units wide and tall, on every phone. */
const val STAGE_W = 320f
const val STAGE_H = 200f

typealias N = Number

/** Paths written as SVG text are read once and kept. */
private val paths = HashMap<String, Path>()

fun rgb(c: Int, a: N = 1f) = Color(c or (0xFF shl 24)).let { if (a.toFloat() >= 1f) it else it.copy(alpha = a.toFloat().coerceIn(0f, 1f)) }

/** Mixes two colours: 0 is all [a], 1 is all [b]. */
fun blend(a: Int, b: Int, p: N): Int {
    val q = p.toFloat().coerceIn(0f, 1f)
    fun ch(s: Int) = ((a shr s and 255) * (1 - q) + (b shr s and 255) * q).toInt() shl s
    return ch(16) or ch(8) or ch(0)
}

fun dark(c: Int, p: N = .18f) = blend(c, 0x1B1440, p)
fun light(c: Int, p: N = .3f) = blend(c, 0xFFFFFF, p)

/**
 * What a scene draws with: simple shapes on the 320 x 200 stage, and the time
 * [t] in seconds since the page opened. Colours are 0xRRGGBB.
 */
class Stage(val ds: DrawScope, val t: Float) {

    // ----- time -----

    /** Goes from 0 to 1 between [a] and [b] seconds, starting and ending gently. */
    fun go(a: N, b: N): Float = lin(a, b).let { it * it * (3 - 2 * it) }

    /** Goes from 0 to 1 between [a] and [b] seconds at a steady speed. */
    fun lin(a: N, b: N): Float = ((t - a.toFloat()) / (b.toFloat() - a.toFloat())).coerceIn(0f, 1f)

    /** Pops from 0 to 1 at [a], a little too big at first. */
    fun pop(a: N, len: N = .5f): Float {
        val p = lin(a, a.toFloat() + len.toFloat()) - 1
        return if (p <= -1f) 0f else 1 + 2.7f * p * p * p + 1.7f * p * p
    }

    /** Swings between -[amp] and [amp], [freq] times a second. */
    fun wob(freq: N, amp: N = 1f, phase: N = 0f): Float =
        sin((t * freq.toFloat() + phase.toFloat()) * 2 * PI.toFloat()) * amp.toFloat()

    /** Bounces from 0 up to [h], [freq] times a second. */
    fun hop(freq: N, h: N, phase: N = 0f): Float = abs(sin((t * freq.toFloat() + phase.toFloat()) * PI.toFloat())) * h.toFloat()

    /** One smooth bump: 0 before [a], 1 half way, 0 again after [b]. */
    fun bump(a: N, b: N): Float = sin(lin(a, b) * PI.toFloat())

    fun during(a: N, b: N) = t >= a.toFloat() && t < b.toFloat()

    fun mix(a: N, b: N, p: N): Float = a.toFloat() + (b.toFloat() - a.toFloat()) * p.toFloat()

    // ----- shapes -----

    fun oval(x: N, y: N, rx: N, ry: N, c: Int, a: N = 1f) {
        val w = rx.toFloat(); val h = ry.toFloat()
        if (w > 0f && h > 0f) ds.drawOval(rgb(c, a), Offset(x.toFloat() - w, y.toFloat() - h), Size(w * 2, h * 2))
    }

    fun circ(x: N, y: N, r: N, c: Int, a: N = 1f) = oval(x, y, r, r, c, a)

    /** A rectangle from its top left corner, with corners rounded by [r]. */
    fun box(x: N, y: N, w: N, h: N, c: Int, r: N = 0f, a: N = 1f) {
        if (w.toFloat() <= 0f || h.toFloat() <= 0f) return
        ds.drawRoundRect(rgb(c, a), Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()), CornerRadius(r.toFloat()))
    }

    fun line(x1: N, y1: N, x2: N, y2: N, w: N, c: Int, a: N = 1f) =
        ds.drawLine(rgb(c, a), Offset(x1.toFloat(), y1.toFloat()), Offset(x2.toFloat(), y2.toFloat()), w.toFloat(), StrokeCap.Round)

    /** A filled shape through points given as x, y, x, y... */
    fun poly(c: Int, vararg pts: N, a: N = 1f) {
        val path = Path()
        path.moveTo(pts[0].toFloat(), pts[1].toFloat())
        for (i in 2 until pts.size step 2) path.lineTo(pts[i].toFloat(), pts[i + 1].toFloat())
        path.close()
        ds.drawPath(path, rgb(c, a))
    }

    /** A shape that never changes, as SVG path text. With [w] it is a line that wide, not filled. */
    fun svg(d: String, c: Int, w: N = 0f, a: N = 1f) {
        val path = paths.getOrPut(d) { PathParser().parsePathString(d).toPath() }
        if (w.toFloat() > 0f) ds.drawPath(path, rgb(c, a), style = Stroke(w.toFloat(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        else ds.drawPath(path, rgb(c, a))
    }

    /** Part of an oval's edge. Angles go clockwise from the right, in degrees. */
    fun arc(x: N, y: N, rx: N, ry: N, start: N, sweep: N, w: N, c: Int, a: N = 1f) =
        ds.drawArc(rgb(c, a), start.toFloat(), sweep.toFloat(), false,
            Offset(x.toFloat() - rx.toFloat(), y.toFloat() - ry.toFloat()), Size(rx.toFloat() * 2, ry.toFloat() * 2),
            style = Stroke(w.toFloat(), cap = StrokeCap.Round))

    /** A slice of an oval, filled. */
    fun pie(x: N, y: N, rx: N, ry: N, start: N, sweep: N, c: Int, a: N = 1f) =
        ds.drawArc(rgb(c, a), start.toFloat(), sweep.toFloat(), true,
            Offset(x.toFloat() - rx.toFloat(), y.toFloat() - ry.toFloat()), Size(rx.toFloat() * 2, ry.toFloat() * 2))

    /** A rectangle that fades from [c1] at the top to [c2] at the bottom. */
    fun fade(x: N, y: N, w: N, h: N, c1: Int, c2: Int, a1: N = 1f, a2: N = 1f) = ds.drawRect(
        Brush.verticalGradient(listOf(rgb(c1, a1), rgb(c2, a2)), y.toFloat(), y.toFloat() + h.toFloat()),
        Offset(x.toFloat(), y.toFloat()), Size(w.toFloat(), h.toFloat()))

    /** A soft light around a point. */
    fun glow(x: N, y: N, r: N, c: Int, a: N = .5f) {
        if (r.toFloat() <= 0f) return
        val at = Offset(x.toFloat(), y.toFloat())
        ds.drawCircle(Brush.radialGradient(listOf(rgb(c, a), rgb(c, 0f)), at, r.toFloat()), r.toFloat(), at)
    }

    // ----- moving groups of shapes -----

    /** Draws [block] with its 0, 0 at [x], [y], [s] times as big, turned [rot] degrees. [sx] can mirror or squash it. */
    inline fun at(x: N, y: N, s: N = 1f, rot: N = 0f, sx: N = 1f, sy: N = 1f, block: Stage.() -> Unit) {
        if (s.toFloat() == 0f) return
        ds.withTransform({
            translate(x.toFloat(), y.toFloat())
            if (rot.toFloat() != 0f) rotate(rot.toFloat(), Offset.Zero)
            scale(s.toFloat() * sx.toFloat(), s.toFloat() * sy.toFloat(), Offset.Zero)
        }) { block() }
    }

    /** Draws only the part of [block] inside the rectangle. */
    inline fun clip(x: N, y: N, w: N, h: N, block: Stage.() -> Unit) {
        ds.clipRect(x.toFloat(), y.toFloat(), x.toFloat() + w.toFloat(), y.toFloat() + h.toFloat()) { block() }
    }

    /** Draws [block] see-through as one piece. */
    inline fun ghost(a: N, block: Stage.() -> Unit) {
        val alpha = a.toFloat().coerceIn(0f, 1f)
        if (alpha <= 0.01f) return
        if (alpha >= 0.99f) { block(); return }
        val canvas = ds.drawContext.canvas
        canvas.saveLayer(Rect(-400f, -400f, 800f, 800f), Paint().apply { this.alpha = alpha })
        block()
        canvas.restore()
    }

    // ----- writing -----

    /** Writes capital letters and digits, [h] units tall, centred on [x], with their feet on [y]. */
    fun write(text: String, x: N, y: N, h: N, c: Int, w: N = 0f) {
        val k = h.toFloat() / 10f
        val step = 8.6f * k
        var px = x.toFloat() - (text.length * step - 2.6f * k) / 2
        for (ch in text) {
            glyphs[ch]?.let { d -> at(px, y.toFloat() - h.toFloat(), k) { svg(d, c, if (w.toFloat() > 0) w.toFloat() / k else 1.9f) } }
            px += if (ch == ' ') step * .6f else step
        }
    }
}

/** Simple letters, 6 wide and 10 tall, as lines. */
private val glyphs = mapOf(
    'A' to "M0 10L3 0L6 10M1.2 6.5L4.8 6.5", 'B' to "M0 0L0 10L3.5 10C6.8 10 6.8 5 3.5 5L0 5L3 5C6 5 6 0 3 0L0 0",
    'C' to "M6 1.5C4 -1 0 0 0 5C0 10 4 11 6 8.5", 'D' to "M0 0L0 10L2 10C7.3 10 7.3 0 2 0L0 0",
    'E' to "M6 0L0 0L0 10L6 10M0 5L4.5 5", 'F' to "M6 0L0 0L0 10M0 5L4.5 5",
    'G' to "M6 1.5C4 -1 0 0 0 5C0 11 6 11 6 7.5L6 5.5L3.6 5.5", 'H' to "M0 0L0 10M6 0L6 10M0 5L6 5",
    'I' to "M3 0L3 10", 'J' to "M5 0L5 7C5 11 0 11 0 7.5", 'K' to "M0 0L0 10M6 0L0 6M2 4.2L6 10",
    'L' to "M0 0L0 10L5.5 10", 'M' to "M0 10L0 0L3 5.5L6 0L6 10", 'N' to "M0 10L0 0L6 10L6 0",
    'O' to "M3 0C-1 0 -1 10 3 10C7 10 7 0 3 0", 'P' to "M0 10L0 0L3 0C6.8 0 6.8 5.6 3 5.6L0 5.6",
    'Q' to "M3 0C-1 0 -1 10 3 10C7 10 7 0 3 0M3.8 7L6.3 10.5", 'R' to "M0 10L0 0L3 0C6.8 0 6.8 5.4 3 5.4L0 5.4M3 5.4L6 10",
    'S' to "M5.6 1.3C4 -.8 .3 -.2 .3 2.6C.3 5.6 5.8 4.4 5.8 7.4C5.8 10.6 1.6 10.7 0 8.6",
    'T' to "M0 0L6 0M3 0L3 10", 'U' to "M0 0L0 6.5C0 11.2 6 11.2 6 6.5L6 0", 'V' to "M0 0L3 10L6 0",
    'W' to "M0 0L1.4 10L3 4L4.6 10L6 0", 'X' to "M0 0L6 10M6 0L0 10", 'Y' to "M0 0L3 5L6 0M3 5L3 10",
    'Z' to "M0 0L6 0L0 10L6 10", '0' to "M3 0C-1 0 -1 10 3 10C7 10 7 0 3 0", '1' to "M1 2L3.5 0L3.5 10",
    '2' to "M.3 2.5C.5 -1 6 -.8 5.8 2.8C5.6 5.4 1.5 7 0 10L6 10", '3' to "M.3 1C2 -.8 5.6 -.2 5.6 2.5C5.6 4.8 3 4.8 2.2 4.8C4 4.8 6 5.2 6 7.4C6 10.6 1.6 10.8 0 8.8",
    '4' to "M4.6 10L4.6 0L0 7L6.4 7", '5' to "M5.5 0L.8 0L.4 4.4C3 3 6 4 6 6.8C6 10.4 1.8 10.8 0 8.8",
    '6' to "M5 0C1 1.5 0 4.5 0 7C0 11 6 11 6 7C6 3.4 1 3.6 .2 6", '7' to "M0 0L6 0L2 10",
    '8' to "M3 4.8C-.2 4.8 -.2 0 3 0C6.2 0 6.2 4.8 3 4.8C-1 4.8 -1 10 3 10C7 10 7 4.8 3 4.8",
    '9' to "M6 3.4C6 -1 0 -1 0 3.2C0 6.6 5.4 6.6 6 3.4C6 7 5 9 2 10", '!' to "M3 0L3 6.6M3 9.6L3 9.8",
    '?' to "M.4 2.4C.6 -.8 5.8 -.8 5.6 2.6C5.5 4.6 3 4.6 3 7M3 9.6L3 9.8", '+' to "M3 2L3 8M0 5L6 5", '-' to "M.8 5L5.2 5",
    ':' to "M3 3L3 3.2M3 7.6L3 7.8", '\'' to "M3 0L3 2",
)

/** Phones slow to a crawl if every shape is remade, so repeating random-looking places come from here. */
fun scatter(i: Int, salt: Int = 0): Float {
    val v = sin(i * 127.1f + salt * 311.7f) * 43758.547f
    return v - kotlin.math.floor(v)
}

fun atLeast(a: Float, b: N) = max(a, b.toFloat())
