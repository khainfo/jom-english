package com.jomenglish.app.ui.story

private fun Stage.post(x: N, w1: String, c: Int) = at(x, 190) { line(-34, 0, -34, -120, 4, 0x8A5A34); line(34, 0, 34, -120, 4, 0x8A5A34); box(-40, -126, 80, 24, c, 3); write(w1, 0, -108, 13, 0xFFFFFF, 3) }
/** The desert slides by at [d]. */
private fun Stage.dunes(d: Float) { for (i in 0..5) { val x = ((i * 96 - d) % 576 + 576) % 576 - 90; oval(x, 184 + (i % 2) * 8, 26, 3, 0xD6984A, .7); if (i % 2 == 0) at(x + 30, 166, .8) { line(0, 0, 0, -30, 8, 0x5DA45C); svg("M0 -12L-10 -12L-10 -22M0 -8L10 -8L10 -19", 0x5DA45C, 5) } else svg0rock(x) } }
private fun Stage.svg0rock(x: Float) = at(x, 172) { svg("M-12 0C-10 -10 2 -14 8 -6C14 -5 14 0 12 0Z", 0xB9834A) }

fun pk_animals() = listOf(
    scene("Horse and Camel are going to race across the hot desert.", 6.5, { desert() }) {
        sun(274, 34, 17, true); post(262, "START", 0xE5484D); horse(170, 180, 1.12, 1, talk = false); camel(92, 192, 1.12, 1); val d = 3 - (t * .7f).toInt()
        if (d > 0) write("$d", 122, 58, 30, 0xE5484D, 6) else write("GO!", 122, 58, 26 * pop(4.3) + .1, 0x2E9E5B, 5.500);
    },
    scene("\"I am faster than you,\" says Horse. \"I will win!\"", 6.5, { desert() }) {
        sun(290, 28, 15, true); val s = hop(1.4, 4); horse(240, 188 - s, 1.25, -1, talk = t % 1.8 < 1.3); camel(74, 190, 1.15, 1)
        bubble(94, 46, 58, 34, spot(168, 104), pop(.8)) { horse(-20, 24, .55, 1, run = t * 1.4f); at(28, 14, 1.05) { trophy(0, 0, 1) } }
    },
    scene("The race starts. Horse runs and runs. Camel walks slowly.", 7, { desert() }) {
        val p = lin(.6, 6); sun(272, 32, 15, true); dunes(p * 130); if (p < .5f) post(40 - p * 130, "START", 0xE5484D); val hx = mix(100, 250, go(.6, 5)); horse(hx, 172 , 1.1, 1, run = if (p < 1 && p > 0) t * 1.9f else if (p >= 1) t * 1.2f else -1f)
        speed(hx - 46, 132, 46, 34); for (i in 0..2) dust(hx - 40 - i * 10, 172 + i * 2, 0xF3D7A0); camel(mix(66, 84, p), 194, 1.15, 1, step = t * .4f)
    },
    scene("It gets hotter and hotter. Horse is thirsty and stops.", 7, { desert() }) {
        val h = go(0, 4); box(0, 0, 320, 200, 0xFF6A2A, 0, .2 * h); sun(70, 48, 17 + 17 * h, true); for (i in 0..4) { val f = (t * .4f + i / 5f) % 1f; svg0heat(60f + i * 52, 150 - f * 34, 1 - f) }
        val stop = go(1.6, 2.6); val x = mix(120, 196, lin(0, 2.4)); horse(x, 192, 1.45, 1, run = if (stop < 1) t * (1.4f - stop) else -1f, tired = stop); if (stop >= 1) { for (i in 0..2) { val f = (t * .7f + i / 3f) % 1f; oval(x + 46 + i * 9, 122 + f * 30, 2.4, 3.8, 0x8FD6F5, 1 - f) }; bubble(262, 50, 42, 32, spot(236, 108), pop(3), think = true) { glass(0, 15, 1.8, .95) } }
    },
    scene("Camel keeps walking. She doesn't need water today.", 7, { desert() }) {
        box(0, 0, 320, 200, 0xFF6A2A, 0, .14); sun(282, 40, 30, true); val p = lin(0, 6.5); dunes(p * 90); horse(mix(250, 46, p), 172, .95, 1, tired = 1f); camel(mix(84, 196, p), 192, 1.4, 1, step = t * .55f)
        if (t > 2.6) at(74, 46, pop(2.6)) { circ(0, 0, 30, 0xFFFFFF); glass(0, 15, 1.7, .95); no(0, 0, 20, pop(3.2)) }; music(236, 84, 3, 34, 0xC23B4E)
    },
    scene("Camel wins! \"You are faster,\" she says, \"but I am stronger.\"", 7, { desert(); post(252, "FINISH", 0x2E9E5B); for (i in 0..9) for (j in 0..1) box(218 + i * 7, 186 + j * 5, 7, 5, if ((i + j) % 2 == 0) 0xFFFFFF else 0x33222A) }) {
        sun(40, 34, 15, true); val p = lin(0, 2.4); val x = mix(110, 228, p); val won = p >= 1; if (p < .8f) line(219, 134, 286, 134, 3, 0xE5484D) else if (won) { svg("M252 134C240 146 262 154 250 168", 0xE5484D, 3) }
        horse(mix(-10, 62, go(1.6, 4.5)), 190, 1.15, 1, run = if (t in 1.6f..4.5f) t * .7f else -1f, tired = .7f); camel(x, 190 - (if (won && t < 4) hop(1.6, 6) else 0f), 1.3, if (t > 4) -1 else 1, step = if (p < 1) t * .8f else -1f, talk = t > 4 && t % 1.8 < 1.3, hat = won)
        if (won) confetti(2.4); if (t > 4.4) bubble(136, 48, 40, 30, spot(180, 96), pop(4.4)) { svg("M-22 14C-26 0 -18 -6 -12 -14C-6 -18 2 -14 0 -8L-6 -6C-4 0 2 -2 6 -4C18 -6 26 4 20 14Z", 0xD9A25C); star(12, -12, 7) }
    },
)
private fun Stage.svg0heat(x: Float, y: Float, a: Float) = at(x, y) { svg("M0 0C-5 -5 5 -9 0 -14C-5 -19 5 -23 0 -28", 0xFFFFFF, 2.4, .6 * a) }

private fun team(who: Look) = who.copy(top = 0xE5484D, bottom = 0xFFFFFF, wear = Wear.SHORTS, stripes = -1, shoes = 0x3F87D9)
private val TALL = Look(Build(30f, 25f, 15.5f, 9.5f, 13f, 7.5f), 0xE0A67C, 0x3A2320, Hair.LONG, 0x3F5FC2, 0x2B3A78, Wear.SHORTS, 0xFFFFFF, lashes = true)
private val PLAYER = team(Cast.meiLing)
/** Rackets are red for our team, yellow for the tall girl. */
private fun Stage.bat(p: androidx.compose.ui.geometry.Offset, rot: N, c: Int = 0xE5484D, s: N = 1.25) = racket(p.x, p.y, s, rot, c)
private fun Stage.midNet(x: N = 170) = at(x, 0) { line(0, 188, 0, 104, 4, 0x5A5A6C); box(-3, 104, 6, 42, 0xFFFFFF, 1, .9); for (i in 0..6) line(-3, 108 + i * 6, 3, 108 + i * 6, .9, 0x8A93A0); oval(0, 189, 12, 3, 0x33303A) }
private fun Stage.fans(cheer: Boolean) { for (i in 0..8) { val c = FUN[i % 6]; val y = 60 - (if (cheer) hop(1.8, 5, i * .23) else 0f); val sk = listOf(0xF2BE94, 0xB87848, 0xFBD9BC)[i % 3]; at(18 + i * 36, y) { box(-9, 4, 18, 20, c, 6); if (cheer) { line(-8, 8, -14, -8, 4.5, sk); line(8, 8, 14, -8, 4.5, sk) }; circ(0, -4, 9, sk); svg("M-9 -4C-10 -16 10 -16 9 -4C4 -8 -4 -8 -9 -4Z", 0x2B2130); circ(-3, -3, 1.1, 0x33222A); circ(3, -3, 1.1, 0x33222A); if (cheer) pie(0, 0, 3.4, 3.4, 0, 180, 0x9A2F3A) else arc(0, 0, 3, 2, 20, 140, 1.1, 0x33222A) } }; box(0, 80, 320, 18, 0x3F6FC2); box(0, 80, 320, 3, 0x7FA6E0) }

fun pk_sport() = listOf(
    scene("Mei Ling is the shortest player in the team.", 6, { court() }) {
        for ((i, q) in listOf(Cast.ravi to 1.75, Cast.nina to 1.6, Cast.adam to 1.68, Cast.meiLing to 1.12).withIndex()) { val x = 52 + i * 66; val p = person(team(q.first), x, 192, s = q.second, turn = .05, face = if (i == 3) Face.SMILE else Face.HAPPY, far = reach(x + 14 * q.second, 192 - 27 * q.second), look = if (i < 3 && t > 3) 1 else 0); bat(p.far, 168, s = 1) }
        val g = go(1, 2.4); line(20, 192 - 1.75 * 72 * g, 300, 192 - 1.75 * 72 * g, 1.6, 0xFFFFFF, .7); if (t > 2) { at(250, 96 - hop(1.3, 5), pop(2)) { svg("M0 14L-9 2L-3 2L-3 -12L3 -12L3 2L9 2Z", 0xFFC22E) }; line(286, 192, 286, 111, 2, 0xFFFFFF); line(281, 111, 291, 111, 2, 0xFFFFFF); line(281, 192, 291, 192, 2, 0xFFFFFF) }
    },
    scene("Today she plays the tallest girl in the school.", 6, { court(); fans(false) }) {
        midNet(); val p = lin(0, 1.8); val l = if (p < 1) Legs.WALK else Legs.STAND; val g = person(TALL, mix(350, 246, p), 194, dir = -1, s = 1.5, turn = .6, legs = l, face = Face.SMILE, far = reach(mix(350, 246, p) - 24, 134)); bat(g.far, -10, 0xFFC83D)
        val m = person(PLAYER, 84, 194, s = 1.12, turn = .6, face = if (t > 1.6) Face.WOW else Face.SMILE, tilt = if (t > 1.6) -10 else 0, look = 1, far = reach(102, 152)); bat(m.far, 12)
    },
    scene("\"She is the best player here,\" says Mei Ling. \"I'm scared.\"", 6.5, { court(); fans(false) }) {
        midNet(196); val c = t % 1.6f; val sm = c in .5f..0.9f; val g = person(TALL, 264, 188 - 16 * kotlin.math.sin((c / 1.2f).coerceAtMost(1f) * 3.14f), dir = -1, s = 1.3, turn = .7, face = Face.HAPPY, far = if (sm) arm(110, 0) else arm(170, 0)); bat(g.far, if (sm) -70 else 10, 0xFFC83D)
        val f = ((c - .6f) / .8f).coerceIn(0f, 1f); if (c > .6f) { shuttle(mix(232, 206, f), mix(96, 180, f), 1.1, -160); speed(mix(240, 216, f), mix(90, 160, f), 16, 14, dir = -1) }; if (sm) burst(238, 92, 20, (c - .5f) / .4f, 0xFFC22E)
        val m = person(PLAYER, 124 + wob(9, .9), 196, dir = -1, s = 1.35, turn = .3, face = if (t % 2 < 1.3) Face.TALK else Face.SCARED, near = reach(114, 146), far = reach(134, 148)); bat(m.near, -14); val n = person(team(Cast.nina), 50, 192, s = 1.6, turn = .6, face = Face.THINK, look = 1); if (n.head.x < 200) for (i in 0..1) { val q = (t * .8f + i * .5f) % 1f; oval(m.head.x + 26 + q * 6, m.head.y - 8 + q * 18, 2.2, 3.4, 0x8FD6F5, 1 - q) }
    },
    scene("\"You are the fastest,\" says Nina. \"Just run and try!\"", 6.5, { court(); fans(false) }) {
        val h = t > 3; val n = person(team(Cast.nina), 96, 194, s = 1.6, turn = .6, face = if (t % 1.8 < 1.3) Face.TALK else Face.HAPPY, far = reach(152, 142)); val m = person(PLAYER, 188, 194, dir = -1, s = 1.35, turn = .5, face = if (h) Face.HAPPY else Face.THINK, far = if (h) arm(20, 110) else null, near = arm(-20, 10)); bat(m.near, 16)
        bubble(206, 56, 50, 32, spot(n.mouth.x + 10, n.mouth.y - 14), pop(.8)) { person(PLAYER, 4, 26, s = .68, turn = .8, legs = Legs.RUN, step = t * 1.7f, face = Face.HAPPY, shadow = false); speed(-20, -2, 26, 18, 0x9CC6E8) }; if (h) sparkles(188, 120, 36, 34, 6)
    },
    scene("Mei Ling runs left and right. She hits every shot!", 7, { court(); fans(true) }) {
        // A rally: each side hits in turn; she gets to a new place for every shot.
        val beat = 1.1f; val n = (t / beat).toInt(); val f = (t % beat) / beat; val spots = listOf(110, 34, 132, 60, 124, 30, 90)
        val mine = n % 2 == 1; fun at(i: Int) = spots[((i % spots.size) + spots.size) % spots.size]
        val from = at(n / 2); val to = at(n / 2 + 1); val u = ((t % (2 * beat)) / (2 * beat)); val x = mix(from, to, go2((u * 1.5f).coerceAtMost(1f))); val run = u * 1.5f < 1; val hit = (t % (2 * beat)) < .22f && t > .3f
        midNet(); val dir = if (run && to < from) -1 else 1; val m = person(PLAYER, x, 194, dir = dir, s = 1.3, turn = .7, legs = if (run) Legs.RUN else Legs.STAND, face = if (hit) Face.LAUGH else Face.HAPPY, far = arm(if (hit) 120 else 150, 0)); bat(m.far, if (hit) 60 * dir else 20 * dir); if (run) dust(x - dir * 22, 194, 0xBFE0C8)
        val tx = 262f; val gh = mine && f < .2f; val g = person(TALL, tx + wob(.45, 14), 192, dir = -1, s = 1.4, turn = .7, face = Face.WOW, far = arm(if (gh) 110 else 150, 0)); bat(g.far, if (gh) -60 else -14, 0xFFC83D)
        val a = if (mine) spot(238, 104) else spot(from + 26, 116); val b = if (mine) spot(to + 26, 116) else spot(238, 104); val sx = mix(a.x, b.x, f); val sy = mix(a.y, b.y, f) - 60 * 4 * f * (1 - f) * .5f; shuttle(sx, sy, 1.3, if (mine) -100 + 20 * f else 100 - 20 * f); if (f < .25f) burst(a.x, a.y, 18, f * 4, 0xFFC22E)
    },
    scene("She doesn't win, but it is the most exciting match ever.", 7, { court(); fans(true) }) {
        at(160, 46) { box(-46, -20, 92, 36, 0x2B2A3A, 4); write("20", -24, 7, 17, 0xFF7A6A, 3.6); write("22", 24, 7, 17, 0xFFE36B, 3.6); circ(0, -5, 2, 0xFFFFFF); circ(0, 4, 2, 0xFFFFFF) }
        val g = person(TALL, 200, 194, dir = -1, s = 1.5, turn = .6, face = Face.LAUGH, far = reach(162, 154 + wob(1.4, 3)), near = arm(-160, 0)); val m = person(PLAYER, 134, 194, s = 1.35, turn = .6, face = Face.LAUGH, far = reach(160, 156 + wob(1.4, 3)), near = arm(-20, 0)); bat(m.near, -20); bat(g.near, 10, 0xFFC83D)
        person(team(Cast.nina), 52, 194 - hop(1.8, 10), s = 1.6, turn = .4, face = Face.LAUGH, near = arm(-140, 0), far = arm(140, 0)); at(276, 170, pop(1)) { trophy(0, 20, 1.2) }; confetti(.4); if (t > 2) hearts(150, 90, 3, from = 2)
    },
)
private fun go2(p: Float) = p * p * (3 - 2 * p)

private const val PARTY = 0xFBE3EC
private fun Stage.adamInBed(face: Face, near: Arm? = null, far: Arm? = null) { at(108, 131, 1, -62) { person(Cast.adam, 0, 62, s = 1.45, turn = .15, face = face, near = near, far = far, shadow = false) } }
private fun Stage.adamRoom() { bedroom(true); bed(176, 192, 1.75) }

fun pk_matter() = listOf(
    scene("After the party, Adam ate ten sweets and two cakes.", 7.5, { living(PARTY); for (i in 0..8) poly(FUN[i % 6], i * 38, 4, i * 38 + 24, 4, i * 38 + 12, 24); line(0, 4, 320, 4, 2, 0x8A6A52) }) {
        val n = (t * 1.8f).toInt().coerceAtMost(12); val left = (10 - n).coerceAtLeast(0); val cakes = 2 - (n - 10).coerceIn(0, 2); val b = bite(1.8); val fin = n >= 12
        for (i in 0..1) balloon(30 + i * 262, 66, 1.3, FUN[i * 2]); val h = between(spot(188, 148), spot(172, 122), b)
        person(Cast.adam.copy(hat = Hat.PARTY), 160, 208, s = 1.7, turn = .1, face = if (fin) Face.SICK else if (b > .6) Face.OPEN else Face.CHEW, far = if (fin) reach(172, 156) else reach(h), near = if (fin) reach(148, 156) else arm(-20, 30), shadow = false); table(160, 214, 284, 50, cloth = 0xFFF3D6)
        for (i in 0 until left) sweet(40 + (i % 5) * 19, 160 - (i / 5) * 9, .95, FUN[i % 6], i * 33); for (i in 0..1) { plate(230 + i * 44, 164, .8); if (i < cakes) cake(230 + i * 44, 162, 1.15) }
        for (i in 0 until n.coerceAtMost(10)) at(116 + (i * 37 % 76), 160 + (i * 5 % 8), .55, i * 50) { poly(light(FUN[i % 6], .4f), -8, -5, 8, -3, 6, 5, -9, 4) }; if (!fin && b > .2f) if (n < 10) sweet(h.x - 2, h.y - 5, .8, FUN[n % 6]) else cake(h.x - 2, h.y - 3, .55)
    },
    scene("That night he had a stomach ache. \"Ouch!\"", 6.5, { adamRoom() }) {
        adamInBed(if (t % 2.4 < 1.2) Face.SICK else Face.SAD, reach(6, 26), reach(-4, 24)); quilt(176, 192, 1.75, 0x6FA8E8, 5 + wob(.8, 2)); for (i in 0..2) { val f = (t * .8f + i / 3f) % 1f; at(158, 146, 1, 0) { svg("M-6 -${(12 + f * 22).toInt()}L2 -${(18 + f * 22).toInt()}L-1 -${(22 + f * 22).toInt()}L7 -${(28 + f * 22).toInt()}", 0xE5484D, 3, 1 - f) } }
        write("OUCH!", 200, 72 + wob(3, 1.5), 19 * pop(.8) + .1, 0xFFFFFF, 4.4); star(290, 84, 4)
    },
    scene("\"What's the matter?\" asked Mum. \"My tummy hurts.\"", 6.5, { adamRoom() }) {
        val a = t > 2.8; val m = person(Cast.mum, 254, 196, dir = -1, s = 1.25, turn = .5, lean = 10, face = if (a) Face.SAD else Face.TALK, far = reach(200, 136), near = arm(-10, 30), shadow = false); adamInBed(if (a && t % 1.8 < 1.2) Face.TALK else Face.SAD, reach(6, 26), reach(-4, 24)); quilt(176, 192, 1.75, 0x6FA8E8, 5)
        if (!a) bubble(166, 62, 28, 21, spot(m.mouth.x - 10, m.mouth.y - 10), pop(.4)) { write("?", 0, 9, 19, 0xE5484D, 4) } else bubble(166, 60, 40, 28, spot(114, 96), pop(2.8)) { oval(0, 2, 17, 15, Cast.adam.skin); circ(0, 5, 1.6, 0xB57A5A); svg("M-10 -20L-4 -12L-8 -10L-1 -2M11 -20L6 -12L10 -10L3 -2", 0xE5484D, 2.8) }
    },
    scene("They went to the doctor. \"You shouldn't eat so many sweets.\"", 7, { clinic(); box(16, 150, 122, 10, 0xFFFFFF, 3); box(22, 160, 6, 34, 0xAAB6C2); box(126, 160, 6, 34, 0xAAB6C2) }) {
        patient(if (t > 2) Face.SAD else Face.SICK); val d = person(Cast.doctor, 236, 194, dir = -1, s = 1.25, turn = .5, face = if (t % 1.8 < 1.3) Face.TALK else Face.SMILE, far = arm(90 + wob(1.2, 8), 40)); steth(d)
        bubble(166, 50, 46, 34, spot(d.mouth.x - 10, d.mouth.y - 10), pop(.8)) { for (i in 0..5) sweet(-22 + (i % 3) * 22, -10 + (i / 3) * 20, .95, FUN[i], i * 30); no(0, 0, 28, pop(2)) }
    },
    scene("\"You should drink water and rest today.\"", 6.5, { clinic(); box(16, 150, 122, 10, 0xFFFFFF, 3); box(22, 160, 6, 34, 0xAAB6C2); box(126, 160, 6, 34, 0xAAB6C2) }) {
        patient(if (t > 3) Face.HAPPY else Face.SMILE, true); val d = person(Cast.doctor, 236, 194, dir = -1, s = 1.25, turn = .5, face = if (t % 1.8 < 1.3) Face.TALK else Face.HAPPY, far = arm(90 + wob(1.2, 8), 40)); steth(d)
        bubble(164, 50, 58, 36, spot(d.mouth.x - 10, d.mouth.y - 10), pop(.4)) { glass(-32, 18 , 1.9 * pop(.8) + .01, .95); at(16, 20, .5 * pop(2.4) + .01) { bed(0, 0, 1); at(-26, -28, 1, -78) { person(Cast.adam, 0, 38, s = .85, turn = .1, face = Face.SLEEP, shadow = false) }; quilt(0, 0, 1, 0x6FA8E8, 3); zzz(4, -46) }; yes(-14, -16, 8, pop(1.6)); yes(44, -20, 8, pop(3)) }
    },
    scene("The next day Adam felt better. He asked for an apple!", 6.5, { kitchen() }) {
        val g = go(2, 3); val e = t > 3.4; val b = if (e) bite(.5) else 0f; val h = if (e) between(spot(140, 146), spot(128, 122), b) else spot(mix(206, 140, g), 146)
        person(Cast.adam, 112, 206, s = 1.65, turn = .3, face = if (b > .7) Face.OPEN else if (e) Face.CHEW else if (t < 2) Face.TALK else Face.HAPPY, far = if (g >= 1) reach(h.x - 6, h.y + 3) else arm(80 + wob(1.2, 6), 10), near = arm(-30, -20), shadow = false); person(Cast.mum, 238, 206, dir = -1, s = 1.25, turn = .4, face = Face.HAPPY, far = if (g < 1) reach(h.x + 6, h.y + 3) else arm(30, 60), shadow = false); table(170, 214, 270, 48, cloth = 0xFFF3D6)
        apple(h.x, h.y - 6, 1.35); if (t < 2) bubble(168, 56, 28, 22, spot(136, 108), pop(.4)) { apple(0, 2, 1.4) }; plate(270, 164, .9); apple(262, 156, .9, 0x7CC768); apple(278, 156, .9); if (e) { hearts(100, 60, 4, from = 3.4); sparkles(112, 100, 50, 40, 6) }
    },
)
private fun Stage.steth(d: Spots) { val x = (d.head.x + d.hip.x) / 2; val y = d.head.y + 26; svg("M${x - 8} ${y}C${x - 9} ${y + 16} ${x + 7} ${y + 16} ${x + 6} ${y}M${x - 1} ${y + 13}L${x - 1} ${y + 22}", 0x33303A, 2); circ(x - 1, y + 24, 3, 0xAAB6C2) }
/** Adam sits on the clinic bed with Mum behind him. */
private fun Stage.patient(face: Face, fine: Boolean = false) { person(Cast.mum, 44, 190, s = 1.2, turn = .5, face = if (fine) Face.SMILE else Face.THINK, far = reach(72, 118), shadow = false); box(16, 150, 122, 10, 0xFFFFFF, 3); person(Cast.adam, 92, 178, s = 1.5, turn = .5, seat = 18, legs = Legs.SIT, face = face, near = if (fine) null else reach(96, 142), far = if (fine) null else reach(104, 142), look = 1, shadow = false) }
