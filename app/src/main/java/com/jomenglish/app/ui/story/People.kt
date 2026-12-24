package com.jomenglish.app.ui.story

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- what a person looks like ----------

enum class Hair { SPIKY, CURLY, BOB, PIGTAILS, LONG, BUN, SHORT, NEAT, BALD, BRAIDS, TUFT, SCARF }
enum class Wear { SHORTS, TROUSERS, SKIRT, DRESS, GOWN, SARONG, PINAFORE }
enum class Hat { NONE, SONGKOK, STRAW, HELMET, PARTY, CAP, WOOLLY, CROWN }

class Build(val leg: Float, val torso: Float, val head: Float, val half: Float, val arm: Float, val limb: Float)

val KID = Build(18f, 21f, 16.5f, 9f, 9.5f, 7f)
val ADULT = Build(37f, 33f, 15.5f, 13f, 16.5f, 9f)
val OLD = Build(31f, 31f, 15.5f, 13f, 15.5f, 9f)
val BABY = Build(7f, 12f, 13.5f, 7.5f, 6f, 6.5f)

data class Look(
    val build: Build, val skin: Int, val hairColor: Int, val hair: Hair, val top: Int, val bottom: Int, val wear: Wear,
    val shoes: Int, val scarf: Int = 0x8E5BB5, val longSleeve: Boolean = false, val glasses: Boolean = false,
    val moustache: Boolean = false, val beard: Boolean = false, val hat: Hat = Hat.NONE, val coat: Boolean = false,
    val lashes: Boolean = false, val stripes: Int = -1, val mask: Boolean = false, val apron: Int = -1, val clip: Int = 0xF25C78,
)

private const val TAN = 0xF2BE94
private const val FAIR = 0xFBD9BC
private const val BROWN = 0xB87848
private const val BLACK = 0x2B2130

object Cast {
    val nina = Look(KID, TAN, 0x3A2320, Hair.PIGTAILS, 0xFF7FA3, 0x7A5CC8, Wear.SKIRT, 0xE4486A, lashes = true)
    val adam = Look(KID, TAN, 0x33211F, Hair.SPIKY, 0xFF9A3C, 0x3B5BA5, Wear.SHORTS, 0xE8453C, stripes = 0xFFD27A)
    val meiLing = Look(KID, FAIR, BLACK, Hair.BOB, 0x35BFB0, 0xF7C548, Wear.SKIRT, 0xF25C78, lashes = true)
    val ravi = Look(KID, BROWN, 0x241A20, Hair.CURLY, 0x4CB050, 0x7A5136, Wear.SHORTS, 0x2F6FDB)
    val sara = Look(KID, 0xE8AE80, 0x5A3320, Hair.SHORT, 0xF7C548, 0xE4604E, Wear.SKIRT, 0x7A5CC8, lashes = true, glasses = true)
    val emma = Look(KID, 0xFFE0CC, 0xF0BE58, Hair.BRAIDS, 0xE5484D, 0x3B5BA5, Wear.TROUSERS, 0x7A5136, lashes = true, longSleeve = true)
    val ken = Look(KID, FAIR, BLACK, Hair.NEAT, 0x4C8DEB, 0x44506B, Wear.SHORTS, 0xFFFFFF)
    val laila = Look(KID, 0xD69A66, 0x2E1C18, Hair.LONG, 0xF7A23C, 0x2FA39A, Wear.SKIRT, 0xE5484D, lashes = true)
    val brother = Look(KID, TAN, 0x33211F, Hair.NEAT, 0x57B368, 0x44506B, Wear.SHORTS, 0xF08A24)
    val baby = Look(BABY, TAN, 0x4A2E28, Hair.TUFT, 0xBFE3FF, 0xBFE3FF, Wear.TROUSERS, 0xBFE3FF, longSleeve = true)

    val ayah = Look(ADULT, TAN, 0x2B1D1C, Hair.NEAT, 0x3F87D9, 0x46506A, Wear.TROUSERS, 0x3A2A28, moustache = true)
    val mum = Look(ADULT, TAN, 0x33211F, Hair.SCARF, 0xE58FB8, 0xC45A92, Wear.GOWN, 0x8A3A62, scarf = 0x9B62C4, longSleeve = true, lashes = true)
    val meiMum = Look(ADULT, FAIR, BLACK, Hair.LONG, 0xF25C78, 0x3F4C7A, Wear.TROUSERS, 0x7A2C48, lashes = true)
    val raviAyah = Look(ADULT, BROWN, 0x1E1519, Hair.CURLY, 0xF7C548, 0x5B4636, Wear.TROUSERS, 0x33241F, moustache = true)
    val tokWan = Look(OLD, 0xE8B088, 0xEDEDF2, Hair.SHORT, 0xF7F5EC, 0x4C7A5A, Wear.SARONG, 0x8A5A36, moustache = true, beard = true, hat = Hat.SONGKOK)
    val meiGrandma = Look(OLD, 0xF6D0B0, 0xD9D9E2, Hair.BUN, 0xC23B4E, 0x5A3A58, Wear.TROUSERS, 0x33241F, glasses = true, longSleeve = true, lashes = true)
    val grandma = Look(OLD, 0xEDB890, 0xD9D9E2, Hair.SCARF, 0x7FB7A6, 0x4F8C7C, Wear.GOWN, 0x5A3A30, scarf = 0xF3E3C0, longSleeve = true, glasses = true, lashes = true)
    val grandpa = Look(OLD, 0xA9693F, 0xE6E6EC, Hair.BALD, 0xEFE8D8, 0x6A5A8C, Wear.TROUSERS, 0x33241F, moustache = true, glasses = true)
    val teacher = Look(ADULT, 0xF0B88E, 0x6A3A24, Hair.LONG, 0x3FA796, 0x3B4A78, Wear.GOWN, 0x33241F, glasses = true, longSleeve = true, lashes = true)
    val doctor = Look(ADULT, FAIR, 0x3A2320, Hair.BUN, 0x7FC4E8, 0x46506A, Wear.TROUSERS, 0x33241F, coat = true, longSleeve = true, lashes = true)
    val dentist = Look(ADULT, BROWN, 0x241A20, Hair.NEAT, 0x64C7B4, 0x46506A, Wear.TROUSERS, 0x33241F, coat = true, longSleeve = true)
    val emmaDad = Look(ADULT, 0xFFE0CC, 0xC9843A, Hair.SHORT, 0x3F7A5A, 0x46506A, Wear.TROUSERS, 0x5A3A28, longSleeve = true, beard = true, hat = Hat.WOOLLY)

    /** School clothes: white shirt with a navy pinafore or shorts. */
    fun uniform(who: Look) = who.copy(top = 0xFDFDFF, bottom = 0x2C4C93, stripes = -1, shoes = 0x2A2A38,
        wear = if (who.wear == Wear.SKIRT || who.wear == Wear.DRESS || who.lashes) Wear.PINAFORE else Wear.SHORTS)
}

// ---------- what a person is doing ----------

enum class Face { SMILE, HAPPY, LAUGH, SAD, WOW, SLEEP, SCARED, SICK, TALK, CHEW, THINK, OPEN, KISS, ANGRY, CALM }
enum class Legs { STAND, WALK, RUN, SIT, FLOOR, KNEEL, APART }

/** Where an arm goes: at an angle (0 hangs down, 90 points forward, 180 up) or to a place on the stage. */
class Arm(val angle: Float, val bend: Float, val target: Offset?)

fun arm(angle: N, bend: N = 0f) = Arm(angle.toFloat(), bend.toFloat(), null)
fun reach(x: N, y: N) = Arm(0f, 0f, Offset(x.toFloat(), y.toFloat()))
fun reach(p: Offset) = Arm(0f, 0f, p)

/** Where a drawn person's hands, head and mouth are on the stage, to put things there. */
class Spots(val near: Offset, val far: Offset, val head: Offset, val mouth: Offset, val top: Offset, val hip: Offset)

private const val RAD = PI.toFloat() / 180f

/**
 * Draws a person standing with their feet at [x], [y]. [dir] 1 faces right and
 * -1 left; [turn] is how far they turn that way, from 0 (looking at the child)
 * to 1. The near arm is the one on the back side, drawn in front of the body.
 * Walking and running legs step by themselves as [x] changes, so feet don't slide.
 */
fun Stage.person(
    who: Look, x: N, y: N, dir: Int = 1, turn: N = .6f, face: Face = Face.SMILE, near: Arm? = null, far: Arm? = null,
    legs: Legs = Legs.STAND, step: N? = null, s: N = 1f, lean: N = 0f, tilt: N = 0f, seat: N? = null, rot: N = 0f,
    wet: N = 0f, back: Boolean = false, look: N = 0f, nearFoot: Arm? = null, farFoot: Arm? = null, shadow: Boolean = true,
): Spots {
    val b = who.build
    val k = s.toFloat(); val px = x.toFloat(); val py = y.toFloat(); val q = turn.toFloat()
    val seed = (who.hairColor + who.top) % 97 / 97f
    val cr = cos(rot.toFloat() * RAD * dir); val sr = sin(rot.toFloat() * RAD * dir)
    fun toLocal(p: Offset): Offset {
        val dx = p.x - px; val dy = p.y - py
        return Offset((dx * cr + dy * sr) / k * dir, (-dx * sr + dy * cr) / k)
    }
    fun toStage(p: Offset): Offset {
        val lx = p.x * k * dir; val ly = p.y * k
        return Offset(px + lx * cr - ly * sr, py + lx * sr + ly * cr)
    }

    // Legs first: they decide how high the hips are.
    val long = who.wear == Wear.GOWN || who.wear == Wear.SARONG
    val ph = (step?.toFloat() ?: (px * dir / k / (b.leg * if (legs == Legs.RUN) 3.6f else if (long) 1.3f else 1.85f))) * 2 * PI.toFloat()
    var na = 0f; var nb = 0f; var fa = 0f; var fb = 0f
    var air = 0f; var bodyLean = lean.toFloat()
    when (legs) {
        Legs.WALK -> {
            val sw = if (long) 17f else 27f
            na = sin(ph) * sw; fa = -na
            nb = -max(0f, cos(ph)) * 38f; fb = -max(0f, -cos(ph)) * 38f
            bodyLean += 2f
        }
        Legs.RUN -> {
            na = 12 + sin(ph) * 46; fa = 12 - sin(ph) * 46
            nb = -25 - max(0f, cos(ph)) * 75; fb = -25 - max(0f, -cos(ph)) * 75
            air = abs(sin(ph)) * b.leg * .16f; bodyLean += 10f
        }
        Legs.SIT -> { na = 84f; fa = 78f; nb = -82f; fb = -76f }
        Legs.KNEEL -> { na = 8f; nb = -98f; fa = 14f; fb = -104f }
        Legs.APART -> { na = -16f; fa = 16f }
        else -> { na = -2f; fa = 2f }
    }
    val half = b.leg / 2
    val hx = b.half * mixf(.5f, .22f, q)
    fun foot(a: Float, bd: Float) = Offset(sin(a * RAD) * half + sin((a + bd) * RAD) * half, cos(a * RAD) * half + cos((a + bd) * RAD) * half)
    fun knee(a: Float) = Offset(sin(a * RAD) * half, cos(a * RAD) * half)
    val hip = when {
        seat != null -> seat.toFloat()
        legs == Legs.FLOOR -> b.limb * .7f
        legs == Legs.SIT -> half + 1f
        else -> max(max(foot(na, nb).y, foot(fa, fb).y), max(knee(na).y, knee(fa).y)) + 1.5f + air
    }
    val hipY = -hip
    val breathe = wob(.35f, .35f, seed)
    val lr = bodyLean * RAD
    val shY = hipY - b.torso * cos(lr) + breathe
    val shX = b.torso * sin(lr)
    val nearSh = Offset(shX - b.half * mixf(.92f, .25f, q), shY + b.limb * .55f)
    val farSh = Offset(shX + b.half * mixf(.92f, .42f, q), shY + b.limb * .55f)
    val headR = b.head
    val headC = Offset(shX + sin((bodyLean + tilt.toFloat()) * RAD) * headR + q * 1.5f, shY - headR * .82f)

    fun elbowAndHand(a: Arm, sh: Offset): Pair<Offset, Offset> {
        val l = b.arm
        if (a.target != null) {
            val p = toLocal(a.target)
            var dx = p.x - sh.x; var dy = p.y - sh.y
            var d = sqrt(dx * dx + dy * dy).coerceAtLeast(.01f)
            if (d > l * 1.98f) { dx *= l * 1.98f / d; dy *= l * 1.98f / d; d = l * 1.98f }
            if (d < l * .5f) { dx *= l * .5f / d; dy *= l * .5f / d; d = l * .5f }
            val h = sqrt(max(0f, l * l - d * d / 4))
            val m = Offset(sh.x + dx / 2, sh.y + dy / 2)
            val n = Offset(-dy / d * h, dx / d * h)
            val e = if (n.y > 0 || (abs(n.y) < .3f && n.x < 0)) m + n else m - n
            return e to Offset(sh.x + dx, sh.y + dy)
        }
        val e = Offset(sh.x + sin(a.angle * RAD) * l, sh.y + cos(a.angle * RAD) * l)
        return e to Offset(e.x + sin((a.angle + a.bend) * RAD) * l, e.y + cos((a.angle + a.bend) * RAD) * l)
    }
    val swing = when (legs) { Legs.WALK -> sin(ph) * 28; Legs.RUN -> sin(ph) * 55; else -> 0f }
    val elbow = if (legs == Legs.RUN) 85f else if (legs == Legs.WALK) 18f else 10f
    val rest = if (legs == Legs.SIT) 32f else 0f
    val nArm = elbowAndHand(near ?: arm(-swing - 9 * (1 - q) + rest, if (q < .3f && legs == Legs.STAND) -6 else elbow + rest), nearSh)
    val fArm = elbowAndHand(far ?: arm(swing + 9 * (1 - q) + rest, if (q < .3f && legs == Legs.STAND) 6 else elbow + rest), farSh)

    val spots = Spots(toStage(nArm.second), toStage(fArm.second), toStage(headC), toStage(headC + Offset(headR * .3f * q, headR * .5f)),
        toStage(headC - Offset(0f, headR)), toStage(Offset(0f, hipY)))

    if (shadow && rot.toFloat() == 0f) oval(px, py, b.half * 1.7f * k, 2.6f * k, 0x1B1440, .16f)
    val wetness = wet.toFloat()
    val top = if (wetness > 0) blend(who.top, dark(who.top, .45f), wetness * .6f) else who.top
    val bottom = if (wetness > 0) blend(who.bottom, dark(who.bottom, .45f), wetness * .6f) else who.bottom
    val sleeve = if (who.coat) 0xFFFFFF else top

    at(px, py, k, rot.toFloat() * dir, sx = dir) {
        fun leg(ox: Float, a: Float, bd: Float, isFar: Boolean, custom: Arm?) {
            val shade = if (isFar) .12f else 0f
            val h = Offset(ox, hipY)
            val kn: Offset; val ft: Offset
            if (custom != null) {
                val pair = if (custom.target != null) {
                    val p = toLocal(custom.target)
                    val dx = p.x - h.x; val dy = p.y - h.y
                    val d = sqrt(dx * dx + dy * dy).coerceIn(.01f, half * 1.98f)
                    val u = atan2(dy, dx); val hh = sqrt(max(0f, half * half - d * d / 4))
                    Offset(h.x + cos(u) * d / 2 + sin(u) * hh, h.y + sin(u) * d / 2 - cos(u) * hh) to Offset(h.x + cos(u) * d, h.y + sin(u) * d)
                } else (h + knee(custom.angle)) to (h + foot(custom.angle, custom.bend))
                kn = pair.first; ft = pair.second
            } else { kn = h + knee(a); ft = h + foot(a, bd) }
            val w = b.limb * 1.08f
            val cloth = dark(bottom, shade)
            val bare = dark(who.skin, shade * .7f)
            val covered = who.wear == Wear.TROUSERS
            line(h.x, h.y, kn.x, kn.y, w, if (covered || who.wear == Wear.SHORTS) cloth else bare)
            line(kn.x, kn.y, ft.x, ft.y, if (covered) w * .95f else w * .8f, if (covered) cloth else bare)
            if (who.wear == Wear.SHORTS) line(h.x, h.y, mixf(h.x, kn.x, .95f), mixf(h.y, kn.y, .95f), w * 1.18f, cloth)
            val ang = atan2(ft.y - kn.y, ft.x - kn.x) / RAD - 90
            at(ft.x, ft.y, 1, ang.coerceIn(-80f, 80f)) {
                if (!covered && !long && who.build !== BABY) box(-w * .42f, -3.5f, w * .84f, 3.5f, 0xFFFFFF, 1)
                box(-w * .55f, -2.6f, w * mixf(1.1f, 1.55f, q), 4.4f, dark(who.shoes, shade), 2.2f)
            }
        }
        fun atFace(h: Offset) = !back && (h - headC).getDistance() < headR * 1.05f
        fun armDraw(p: Pair<Offset, Offset>, sh: Offset, isFar: Boolean) {
            val shade = if (isFar && q > .25f) .14f else if (atFace(p.second)) .1f else 0f
            val w = b.limb * .84f
            val (e, h) = p
            val cl = dark(sleeve, shade); val sk = dark(who.skin, shade * .7f)
            line(e.x, e.y, h.x, h.y, w * .88f, if (who.longSleeve) cl else sk)
            line(sh.x, sh.y, e.x, e.y, w, if (who.longSleeve) cl else sk)
            if (!who.longSleeve) line(sh.x, sh.y, mixf(sh.x, e.x, .62f), mixf(sh.y, e.y, .62f), w * 1.28f, cl)
            circ(h.x, h.y, w * .6f, sk)
        }
        // A hand at the face goes in front of it, whichever arm it is.
        val farOver = atFace(fArm.second)
        val farFront = q < .3f
        if (!farFront && !farOver) armDraw(fArm, farSh, true)
        val tails = who.hair == Hair.PIGTAILS || who.hair == Hair.BRAIDS || who.hair == Hair.BUN
        if (hasBackHair(who.hair) && (!back || tails)) at(headC.x, headC.y, headR / 50f, tilt.toFloat() + bodyLean * .5f) { backHair(who, q, wob(.4f, 2f, seed)) }

        if (legs == Legs.FLOOR) {
            val w = b.limb * 1.15f
            val c = if (who.wear == Wear.TROUSERS || long) bottom else who.skin
            val reachX = b.leg * .62f
            for (side in listOf(1f, -1f)) {
                line(side * hx, hipY, side * reachX, -b.limb * .55f, w, if (side > 0) dark(if (who.wear == Wear.SHORTS) bottom else c, .1f) else if (who.wear == Wear.SHORTS) bottom else c)
                line(side * reachX, -b.limb * .5f, -side * reachX * .3f, -b.limb * .35f, w * .8f, if (side > 0) dark(c, .1f) else c)
                box(-side * reachX * .3f - 4, -b.limb * .75f, 8, 4.5f, who.shoes, 2.2f)
            }
        } else {
            leg(hx, fa, fb, true, farFoot)
            leg(-hx, na, nb, false, nearFoot)
        }

        // Skirts follow the knees.
        val ww = b.half * mixf(.95f, .78f, q)
        if (who.wear != Wear.SHORTS && who.wear != Wear.TROUSERS && legs != Legs.FLOOR) {
            val len = if (long) .93f else .62f
            val kn = knee(max(na, fa)); val kf = knee(kotlin.math.min(na, fa))
            val sway = wob(.5f, .6f, seed) + ww * .25f
            val low = if (legs == Legs.SIT || legs == Legs.KNEEL) hipY + (if (long && legs == Legs.SIT) b.leg * .5f else b.limb * .8f) else hipY + (hip - 1.5f) * len
            val right = max(kn.x + hx, ww) + sway; val left = kotlin.math.min(kf.x - hx, -ww) - sway
            val skirt = androidx.compose.ui.graphics.Path().apply {
                moveTo(-ww, hipY - b.torso * .18f)
                lineTo(ww, hipY - b.torso * .18f)
                quadraticTo(right, hipY, right, low)
                quadraticTo((left + right) / 2, low + 2.5f, left, low)
                quadraticTo(left, hipY, -ww, hipY - b.torso * .18f)
                close()
            }
            ds.drawPath(skirt, rgb(if (who.wear == Wear.DRESS) top else bottom))
            if (who.wear == Wear.SARONG) for (i in 1..2) line(mixf(left, right, i / 3f), hipY + 4, mixf(left, right, i / 3f), low - 1, 1.1f, light(bottom, .3f), .8f)
            if (who.wear == Wear.DRESS) line(left + 1.5f, low - 1.5f, right - 1.5f, low - 1.5f, 1.8f, light(top, .55f))
        } else if (legs != Legs.FLOOR || true) {
            box(-ww, hipY - b.limb * .55f, ww * 2, b.limb * 1.05f, bottom, b.limb * .45f)
        }

        // Body.
        val th = b.torso + 1.5f
        at(0, hipY + 1.5f, 1, bodyLean) {
            val sw = b.half * mixf(1f, .82f, q)
            at(0, -th - breathe * .5f, 1, 0, sx = sw / 50f, sy = (th + breathe * .5f) / 100f) {
                svg(TORSO, top)
                if (who.stripes >= 0) for (i in 0..2) box(-46, 34 + i * 20, 92, 8, blend(who.stripes, top, wetness * .4f))
                svg("M-50 22C-49 5 -34 0 -20 0L-28 0C-36 40 -36 80 -34 100L-46 100Z", dark(top, .3f), a = .35f)
            }
            if (!back) {
                if (who.wear == Wear.PINAFORE) {
                    box(-sw * .72f, -th * .66f, sw * 1.44f, th * .68f, bottom, 2)
                    line(-sw * .52f, -th * .6f, -sw * .52f, -th * .97f, 3, bottom); line(sw * .52f, -th * .6f, sw * .52f, -th * .97f, 3, bottom)
                } else if (who.top == 0xFDFDFF) {
                    svg("M0 -20L-1.6 -18L0 -8L1.6 -18Z", 0x2C4C93)
                    box(sw * .2f, -th * .66f, 5, 5, 0xE6E9F5, 1)
                }
                if (who.coat) {
                    at(0, -th, 1, 0, sx = sw / 50f, sy = th / 100f) {
                        svg("M-50 18Q-46 0 -22 0L-6 62L-6 122L-54 122Z", 0xFFFFFF); svg("M50 18Q46 0 22 0L6 62L6 122L54 122Z", 0xF1F4FA)
                    }
                }
                if (who.apron >= 0) {
                    box(-sw * .7f, -th * .72f, sw * 1.4f, th * 1.05f, who.apron, 3)
                    box(-sw * .35f, -th * .3f, sw * .7f, th * .26f, dark(who.apron, .1f), 2)
                }
                if (who.build !== KID && who.build !== BABY && !who.coat && who.apron < 0 && who.wear == Wear.TROUSERS && who.moustache) {
                    line(0, -th * .9f, 0, -2, .8f, dark(top, .25f)); for (i in 1..4) circ(0, -th * (.18f + i * .15f), .8f, light(top, .7f))
                }
                if (who.build === OLD && who.wear == Wear.SARONG) for (i in 1..3) circ(0, -th * (.35f + i * .13f), .9f, 0xCDB98A)
            } else if (who.wear == Wear.PINAFORE) box(-sw * .8f, -th * .7f, sw * 1.6f, th * .72f, bottom, 2)
            if (wetness > 0) for (i in 0..5) {
                val f = ((t * .7f + i * .17f) % 1f)
                oval(-sw * .8f + sw * 1.6f * scatter(i, 3), -th * (1 - f), .9f, 1.7f, 0xBDE8FF, wetness * (1 - f * .6f))
            }
        }

        // Neck and head.
        line(shX, shY + 1.5f, headC.x, headC.y + headR * .6f, headR * .5f, dark(who.skin, .1f))
        if (who.wear != Wear.PINAFORE && !back && who.hair != Hair.SCARF && who.top != 0xFDFDFF) arc(shX + q, shY + .5f, headR * .34f, headR * .2f, 10, 160, 1.6f, light(top, .45f))
        if (who.top == 0xFDFDFF && !back) poly(0xFFFFFF, shX - 6, shY, shX + 6, shY, shX + 3.4f, shY + 4.5f, shX, shY + 1.5f, shX - 3.4f, shY + 4.5f)
        if (farFront && !farOver) armDraw(fArm, farSh, false)
        at(headC.x, headC.y, headR / 50f, tilt.toFloat() + bodyLean * .3f) { head(who, face, q, back, wetness, seed, look.toFloat()); if (back && hasBackHair(who.hair) && !tails) backHair(who.copy(hairColor = light(who.hairColor, .08f)), 0f, wob(.4f, 2f, seed)) }
        if (farOver) armDraw(fArm, farSh, false)
        armDraw(nArm, nearSh, false)
    }
    return spots
}

fun mixf(a: Float, b: Float, p: Float) = a + (b - a) * p

private const val TORSO = "M-50 20C-49 5 -34 0 -20 0L20 0C34 0 49 5 50 20L46 92Q45 100 36 100L-36 100Q-45 100 -46 92Z"
private const val FACE = "M-44 -6C-44 -52 44 -52 44 -6C45 24 25 47 0 47C-25 47 -45 24 -44 -6Z"

private fun hasBackHair(h: Hair) = h == Hair.PIGTAILS || h == Hair.BOB || h == Hair.LONG || h == Hair.BUN || h == Hair.BRAIDS || h == Hair.SHORT

private fun Stage.backHair(who: Look, q: Float, sway: Float) {
    val c = who.hairColor; val d = dark(c, .3f)
    when (who.hair) {
        Hair.PIGTAILS -> for (side in listOf(-1, 1)) at(side * 44 - q * 8, -8, 1, side * -8f + sway, sx = side) {
            svg("M0 -8C26 -20 44 6 34 34C30 48 18 56 12 60C14 44 2 28 -2 10Z", c)
            svg("M10 0C24 4 28 22 20 40", light(c, .25f), 3)
            circ(3, 0, 7, who.clip)
        }
        Hair.BRAIDS -> for (side in listOf(-1, 1)) {
            for (i in 0..3) oval(side * (42 + i * 1.5f) - q * 6 + sway * i * .4f, 14 + i * 15, 11 - i, 10, if (i % 2 == 0) c else dark(c, .08f))
            circ(side * 47 - q * 6 + sway * 1.6f, 66, 6, who.clip)
            oval(side * 47 - q * 6 + sway * 1.7f, 75, 6, 8, c)
        }
        Hair.BOB -> svg("M-54 -6C-56 -62 56 -62 54 -6L57 38C50 48 34 48 30 40L-30 40C-34 48 -50 48 -57 38Z", d)
        Hair.LONG -> svg("M-54 -6C-56 -62 56 -62 54 -6C56 30 66 60 54 82C36 92 20 80 0 80C-20 80 -36 92 -54 82C-66 60 -56 30 -54 -6Z", d)
        Hair.BUN -> { circ(-q * 14, -58, 19, c); arc(-q * 14, -58, 12, 12, 200, 120, 3, light(c, .3f)) }
        Hair.SHORT -> svg("M-51 -6C-56 -60 56 -60 51 -6C54 14 48 26 40 28L-40 28C-48 26 -54 14 -51 -6Z", d)
        else -> {}
    }
}

private fun Stage.head(who: Look, face: Face, q: Float, back: Boolean, wet: Float, seed: Float, look: Float) {
    val skin = if (face == Face.SICK) blend(who.skin, 0xB5D69A, .55f) else who.skin
    val c = who.hairColor
    if (who.hair == Hair.SCARF) {
        val sc = who.scarf
        svg("M-53 0C-58 -68 58 -68 53 0C54 28 62 48 72 74C40 96 -40 96 -72 74C-62 48 -54 28 -53 0Z", sc)
        svg("M-34 58C-10 78 30 74 58 50", dark(sc, .3f), 2.5f, .5f); svg("M-52 66C-20 90 30 88 66 66", dark(sc, .3f), 2.5f, .4f)
        if (back) return
        at(q * 6, 2, .84f) { svg(FACE, skin) }
        svg("M-38 -10C-36 -44 36 -44 42 -10C36 -34 -30 -34 -38 -10Z", dark(sc, .35f), a = .8f)
        at(q * 4, 3, .86f) { features(who, skin, face, q, seed, look) }
        hat(who, q)
        return
    }
    if (back) {
        svg(FACE, c)
        svg("M-52 -4C-54 -60 54 -60 52 -4C54 24 44 38 30 42L-30 42C-44 38 -54 24 -52 -4Z", c)
        shine("M-26 -34C-10 -46 14 -46 28 -32", c)
        hat(who, q); return
    }
    // Ears.
    if (who.hair != Hair.BOB && who.hair != Hair.LONG) {
        val e1 = -44 - q * -4; val e2 = 44 - q * 6
        oval(e1, 5, 8.5f, 11, dark(skin, .05f)); oval(e1 + 1, 6, 4, 6, dark(skin, .2f))
        if (q < .8f) oval(e2, 5, 8.5f * (1 - q * .6f), 11, dark(skin, .05f))
    }
    svg(FACE, skin)
    features(who, skin, face, q, seed, look)
    // Hair on top.
    val sh = q * 5
    when (who.hair) {
        Hair.SPIKY -> {
            svg("M-49 -2C-60 -40 -44 -58 -34 -56C-34 -66 -14 -72 -8 -64C0 -76 22 -72 22 -62C36 -68 46 -52 42 -46C54 -42 52 -16 48 -2C46 -14 42 -22 36 -26C32 -20 24 -20 20 -28C12 -18 2 -18 -2 -28C-10 -18 -20 -18 -24 -26C-34 -24 -44 -16 -49 -2Z", c)
            shine("M-30 -46C-18 -56 -2 -58 10 -54", c)
        }
        Hair.CURLY -> {
            for ((i, p) in CURLS.withIndex()) circ(p.first, p.second, if (i % 2 == 0) 14 else 12, c)
            svg("M-46 -10C-46 -50 46 -50 46 -10C30 -30 -30 -30 -46 -10Z", c)
            arc(-20, -46, 7, 6, 190, 130, 3, light(c, .3f)); arc(8, -52, 7, 6, 190, 130, 3, light(c, .3f)); arc(28, -38, 6, 5, 190, 130, 3, light(c, .3f))
        }
        Hair.BOB -> {
            svg("M-55 30C-60 -66 60 -66 55 30C48 36 42 30 41 18L40 -8C24 -14 -24 -14 -40 -8L-41 18C-42 30 -48 36 -55 30Z", c)
            shine("M-34 -34C-14 -48 16 -48 34 -34", c)
            at(-36, -22, 1, -20) { box(-9, -4, 18, 8, who.clip, 4) }
        }
        Hair.PIGTAILS -> {
            svg("M-48 0C-56 -64 56 -64 48 0C46 -14 38 -26 24 -30C10 -20 -18 -16 -32 -24C-40 -18 -46 -10 -48 0Z", c)
            shine("M-30 -40C-12 -52 14 -52 30 -40", c)
        }
        Hair.BRAIDS -> {
            svg("M-49 2C-56 -64 56 -64 49 2C47 -14 34 -30 2 -36C-28 -30 -46 -14 -49 2Z", c)
            svg("M2 -54L2 -38", dark(c, .2f), 2); shine("M-32 -36C-18 -48 -8 -50 -4 -50", c)
        }
        Hair.LONG -> {
            svg("M-53 16C-58 -66 58 -66 53 16C48 0 46 -14 34 -28C14 -14 -20 -16 -34 -26C-44 -14 -48 0 -53 16Z", c)
            shine("M-32 -40C-14 -52 16 -52 32 -40", c)
        }
        Hair.BUN -> {
            svg("M-48 -2C-54 -62 54 -62 48 -2C42 -22 26 -34 0 -34C-26 -34 -42 -22 -48 -2Z", c)
            shine("M-28 -42C-14 -50 14 -50 28 -42", c)
        }
        Hair.SHORT -> {
            svg("M-51 8C-58 -64 58 -64 51 8C46 2 46 -12 40 -20C20 -14 -6 -20 -22 -32C-28 -20 -40 -14 -44 -8C-46 0 -48 4 -51 8Z", c)
            shine("M-26 -44C-10 -52 14 -52 30 -42", c)
        }
        Hair.NEAT -> {
            svg("M-47 0C-56 -62 56 -66 47 0C45 -10 43 -18 38 -24C14 -18 -14 -24 -28 -34C-32 -24 -42 -14 -47 0Z", c)
            shine("M-22 -46C-4 -54 16 -52 30 -42", c)
        }
        Hair.BALD -> { svg("M-50 10C-54 -10 -46 -20 -42 -20C-42 -8 -44 4 -50 10Z", c); svg("M50 10C54 -10 46 -20 42 -20C42 -8 44 4 50 10Z", c) }
        Hair.TUFT -> svg("M-6 -40C-14 -56 0 -62 2 -52C6 -64 18 -56 8 -40", c, 5)
        Hair.SCARF -> {}
    }
    if (wet > .1f) {
        for (i in 0..3) { val x = -30 + i * 19 + sh; svg2(x, -26, c) }
        for (i in 0..2) {
            val f = (t * .8f + i * .33f) % 1f
            oval(-34 + i * 32, -20 + f * 70, 3, 5.5f, 0xBDE8FF, wet * (1 - f * f))
        }
    }
    hat(who, q)
}

/** The light on top of the hair. */
private fun Stage.shine(d: String, c: Int) = at(0, 11, .92f) { svg(d, light(c, .16f), 4) }

private fun Stage.svg2(x: Float, y: Int, c: Int) = at(x, y) { svg("M-5 -6L5 -6L1 14Z", c) }

private val CURLS = listOf(-46 to -14, -46 to -32, -36 to -46, -20 to -56, -2 to -60, 18 to -57, 34 to -47, 46 to -33, 47 to -14, 0 to -46, -22 to -40, 24 to -40)

private fun Stage.hat(who: Look, q: Float) {
    when (who.hat) {
        Hat.SONGKOK -> { svg("M-46 -24L-40 -62C-20 -70 20 -70 40 -62L46 -24C20 -34 -20 -34 -46 -24Z", 0x2B2A3A); svg("M-38 -58C-20 -66 20 -66 38 -58", 0x55536B, 3) }
        Hat.STRAW -> { oval(0, -30, 74, 15, 0xE6BC62); svg("M-40 -34C-38 -80 38 -80 40 -34Z", 0xF2CF7E); svg("M-40 -37C-20 -30 20 -30 40 -37", 0xC24B42, 7) }
        Hat.HELMET -> { svg("M-54 -14C-56 -78 56 -78 54 -14C30 -26 -30 -26 -54 -14Z", 0xE5484D); svg("M-24 -62L-28 -30M0 -66L0 -32M24 -62L28 -30", 0xFFFFFF, 6); svg("M-44 -14C-42 20 -30 44 0 50C30 44 42 20 44 -14", 0x3A3A48, 3.5f) }
        Hat.PARTY -> { svg("M-24 -40L4 -100L30 -40C12 -34 -8 -34 -24 -40Z", 0x7A5CC8); svg("M-14 -56L20 -62M-6 -74L12 -78", 0xFFD23F, 5); circ(4, -100, 8, 0xFF7FA3) }
        Hat.CAP -> { svg("M-49 -18C-52 -72 52 -72 49 -18C20 -28 -20 -28 -49 -18Z", 0xE5484D); svg("M10 -26C40 -30 74 -22 78 -12C60 -14 30 -14 8 -18Z", 0xB9303A) }
        Hat.WOOLLY -> { svg("M-50 -14C-54 -76 54 -76 50 -14Z", 0x3F87D9); box(-54, -26, 108, 17, 0xF4F6FB, 8); circ(0, -70, 12, 0xF4F6FB) }
        Hat.CROWN -> svg("M-34 -40L-38 -74L-18 -56L0 -82L18 -56L38 -74L34 -40Z", 0xFFC83D)
        Hat.NONE -> {}
    }
}

private fun Stage.features(who: Look, skin: Int, face: Face, q: Float, seed: Float, look: Float) {
    val ink = 0x33222A
    val ox = q * 12
    val blink = ((t + seed * 3) % 3.4f) < .13f
    val lx = -18.5f + ox; val rx = 18.5f + ox * .8f
    val rw = 1 - q * .16f
    val old = who.build === OLD
    // Cheeks.
    if (face != Face.SICK) {
        oval(-28 + ox, 18, 8, 5.5f, 0xF0626A, .3f); oval(28 + ox * .7f, 18, 8 * rw, 5.5f, 0xF0626A, .3f)
    }
    val browUp = when (face) { Face.WOW, Face.SCARED -> -7f; Face.SAD, Face.SICK -> -1f; Face.ANGRY -> 3f; else -> 0f }
    val brow = if (old) blend(who.hairColor, 0x8A8590, .3f) else if (who.hair == Hair.SCARF) 0x4A302A else blend(who.hairColor, skin, .15f)
    val slant = when (face) { Face.SAD, Face.SICK, Face.SCARED -> 4f; Face.ANGRY -> -4f; else -> 0f }
    val think = if (face == Face.THINK) -5f else 0f
    line(lx - 7, -17 + browUp + slant - 0, lx + 6, -18 + browUp - slant, 3.4f, brow)
    line(rx - 6, -18 + browUp - slant + think, rx + 7, -17 + browUp + slant + think, 3.4f, brow)
    // Eyes.
    val g = look * 3 + q * 1.5f
    for (side in 0..1) {
        val ex = if (side == 0) lx else rx
        val w = if (side == 0) 1f else rw
        when {
            face == Face.HAPPY || face == Face.LAUGH -> arc(ex, 3, 8 * w, 8, 195, 150, 4, ink)
            face == Face.SLEEP -> { arc(ex, -1, 8 * w, 6, 15, 150, 3.4f, ink) }
            face == Face.SICK -> { line(ex - 6, -3, ex + 5, 1 , 3.4f, ink) }
            blink -> line(ex - 7 * w, 1, ex + 7 * w, 1, 3.4f, ink)
            else -> {
                val big = if (face == Face.WOW || face == Face.SCARED) 1.18f else 1f
                oval(ex, 0, 9.4f * w * big, 11.4f * big, 0xFFFFFF)
                val up = if (face == Face.THINK) -4f else 0f
                val pupil = if (face == Face.SCARED) .72f else 1f
                oval(ex + g, .8f + up, 6.8f * w * pupil, 8.8f * pupil, if (who.hairColor == 0xF0BE58) 0x3A6EA8 else ink)
                circ(ex + g + 2.2f, -2.6f + up, 2.7f * pupil, 0xFFFFFF); circ(ex + g - 2.2f, 4 + up, 1.3f, 0xFFFFFF, .8f)
                arc(ex, 0, 9.4f * w * big, 11.4f * big, 200, 140, 2.4f, ink)
                if (who.lashes) { val o = if (side == 0) -1 else 1; line(ex + o * 8.5f * w, -5, ex + o * 12.5f * w, -8.5f, 2.4f, ink) }
            }
        }
    }
    // Nose.
    val nx = ox * 1.35f + 1
    svg3(nx, skin)
    val mx = ox * 1.1f
    if (who.mask) {
        svg("M-34 14C-16 6 24 6 42 14C44 34 26 46 4 46C-20 46 -36 34 -34 14Z", 0x9FDCEB); svg("M-22 24C-6 20 18 20 32 24M-18 34C-4 30 16 30 28 34", 0x7CC4D6, 2); return
    }
    // Mouth.
    val red = 0xA8323E
    when (face) {
        Face.SMILE, Face.CALM, Face.THINK, Face.SLEEP -> {
            if (face == Face.THINK) line(mx - 5, 29, mx + 7, 27, 3, ink)
            else if (face == Face.SLEEP) oval(mx + 2, 29, 4, 3.4f + wob(.35f, 1.2f), red)
            else arc(mx, 21, if (face == Face.CALM) 7 else 11, if (face == Face.CALM) 5 else 9, 25, 130, 3.2f, ink)
        }
        Face.HAPPY -> { pie(mx, 22, 13, 15, 0, 180, red); pie(mx, 22, 11, 5, 0, 180, 0xFFFFFF) }
        Face.LAUGH -> { val o = 15 + wob(3.2f, 2.5f); pie(mx, 20, 15, o + 3, 0, 180, red); pie(mx, 20, 13, 5.5f, 0, 180, 0xFFFFFF); oval(mx, 20 + o * .72f, 7, 3.5f, 0xF0737C) }
        Face.TALK -> { val o = 3.5f + abs(wob(2.1f, 1f) * wob(3.4f, 1f, .2f)) * 8; oval(mx, 27, 8.5f, o, red); if (o > 6) oval(mx, 27 - o * .62f, 5.5f, 1.8f, 0xFFFFFF) }
        Face.CHEW -> { val m = wob(2.4f, 2.4f); oval(mx + 14, 22, 6.5f, 5.5f, dark(skin, .06f)); line(mx - 6 + m, 28, mx + 8 + m, 28 + wob(4.8f, 1), 3.4f, ink) }
        Face.SAD -> arc(mx, 35, 9, 7, 205, 130, 3.2f, ink)
        Face.SICK -> svg4(mx, ink)
        Face.WOW -> oval(mx, 28, 6.5f, 8.5f, red)
        Face.SCARED -> { oval(mx, 28, 10, 6.5f, red); box(mx - 7, 23, 14, 3, 0xFFFFFF, 1) }
        Face.OPEN -> { oval(mx, 27, 12.5f, 13.5f, red); oval(mx, 17.5f, 8.5f, 3, 0xFFFFFF); oval(mx, 35, 7.5f, 4.5f, 0xF0737C) }
        Face.KISS -> { circ(mx + 5, 27, 5, red); circ(mx + 5, 27, 2, 0x5A1820) }
        Face.ANGRY -> arc(mx, 34, 8, 5, 205, 130, 3.4f, ink)
    }
    if (who.beard) svg5(ox, who.hairColor)
    if (who.moustache) at(mx, 18) { svg("M0 0C-6 -5 -16 -2 -19 6C-12 5 -5 6 0 3C5 6 12 5 19 6C16 -2 6 -5 0 0Z", who.hairColor) }
    if (who.glasses) {
        val gc = 0x55405E
        oval(lx, 1, 13.5f, 13.5f, 0xDDF2FF, .28f); oval(rx, 1, 13.5f * rw, 13.5f, 0xDDF2FF, .28f)
        arc(lx, 1, 13.5f, 13.5f, 0, 360, 2.8f, gc); arc(rx, 1, 13.5f * rw, 13.5f, 0, 360, 2.8f, gc)
        line(lx + 13, 0, rx - 13 * rw, 0, 2.8f, gc)
    }
}

private fun Stage.svg3(x: Float, skin: Int) = at(x, 12) { svg("M-4 0C-3 4 4 4 5 0", dark(skin, .32f), 2.8f) }
private fun Stage.svg4(x: Float, ink: Int) = at(x, 28) { svg("M-10 1C-6 -4 -4 4 0 0C4 -4 6 4 10 -1", ink, 3) }
private fun Stage.svg5(x: Float, c: Int) = at(x * .6f, 0) { svg("M-36 20C-30 44 -16 56 0 56C16 56 30 44 36 20C26 38 16 40 0 40C-16 40 -26 38 -36 20Z", c) }

// ---------- things people often do ----------

/** An arm that waves hello. */
fun Stage.wave(phase: N = 0) = arm(118 + wob(1.5f, 10, phase), 26 + wob(1.5f, 16, phase))

/** Walks (or runs) from [from] to [to] between [a] and [b] seconds, then [after] draws what they do there. */
inline fun Stage.comes(who: Look, from: N, to: N, y: N, a: N, b: N, s: N = 1f, run: Boolean = false, face: Face = Face.SMILE, turn: N = .75f, after: Stage.() -> Unit) {
    val p = lin(a, b)
    if (p < 1f) person(who, mix(from, to, p), y, dir = if (to.toFloat() >= from.toFloat()) 1 else -1, legs = if (p <= 0f) Legs.STAND else if (run) Legs.RUN else Legs.WALK, face = face, turn = turn, s = s)
    else after()
}

/** Eats or drinks: the hand goes between [plate] and the mouth. 1 is at the mouth. */
fun Stage.bite(freq: N = .5f): Float { val f = (t * freq.toFloat()) % 1f; return if (f < .3f) f / .3f else if (f < .55f) 1f else if (f < .8f) 1 - (f - .55f) / .25f else 0f }

fun Stage.between(a: Offset, b: Offset, p: N) = Offset(mix(a.x, b.x, p), mix(a.y, b.y, p))
fun spot(x: N, y: N) = Offset(x.toFloat(), y.toFloat())
