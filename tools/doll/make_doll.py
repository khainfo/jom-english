#!/usr/bin/env python3
"""Draws the doll who cheers in the feedback bubble.

    python3 tools/doll/make_doll.py [--svg FOLDER]

Writes app/src/main/res/drawable/doll_<stage>_<pose>.xml, one Android vector
picture for each outfit and pose, and doll_flower.xml, the flower in her hair
(apart, so that a bow or butterfly the child has earned can take its place).
Each accessory gets two pictures: acc_<name>.xml, which fits over the doll, and
icon_<name>.xml for its button in Hias. Which spot it goes on and when it
unlocks is in data/Accessories.kt. With --svg it also writes the same pictures as SVG, to look at in a
browser. The doll is our own design: do not add names, logos or features of a
real toy brand.
"""
import argparse
from pathlib import Path

# The part of the drawing that is kept: left, top, width, height.
FRAME = (22, 8, 204, 230)
RES = Path(__file__).resolve().parents[2] / "app/src/main/res/drawable"


class Lin:
    """A straight gradient from (x1, y1) to (x2, y2)."""
    def __init__(self, x1, y1, x2, y2, *stops):
        self.at, self.stops = (x1, y1, x2, y2), stops


class Rad:
    """A round gradient."""
    def __init__(self, cx, cy, r, *stops):
        self.at, self.stops = (cx, cy, r), stops


def P(d, fill=None, stroke=None, w=0.0, a=1.0):
    return dict(d=" ".join(d.split()), fill=fill, stroke=stroke, w=w, a=a)


def E(cx, cy, rx, ry=None, fill=None, a=1.0):
    ry = rx if ry is None else ry
    return P(f"M{cx - rx:g},{cy:g} a{rx:g},{ry:g} 0 1,1 {2 * rx:g},0 a{rx:g},{ry:g} 0 1,1 {-2 * rx:g},0 Z", fill, a=a)


HAIR = Lin(0, 20, 0, 235, (0, "#5A3222"), (.45, "#7A4329"), (1, "#B06A3B"))
HAIR_TOP = Lin(60, 20, 180, 90, (0, "#6B3A26"), (.5, "#8F5232"), (1, "#5A3222"))
SKIN = Rad(120, 100, 66, (0, "#FBD3AE"), (.7, "#F3BD92"), (1, "#E5A578"))
SKIN_SHADE = "#D8946A"
SKIN_FLAT = "#F3BD92"
GOLD = Lin(80, 170, 160, 200, (0, "#FFE08A"), (.5, "#F3B53A"), (1, "#FFE08A"))


class Outfit:
    """Her clothes at one stage. [motif] draws one woven figure at (x, y), or is None for plain cloth."""
    def __init__(self, light, mid, deep, fold, trim, motif=None, extra=None):
        self.dress = Lin(70, 175, 170, 250, (0, light), (.55, mid), (1, deep))
        self.sleeve = Lin(0, 170, 0, 250, (0, light), (1, mid))
        self.fold, self.trim, self.motif, self.extra = fold, trim, motif, extra


def flower(cx, cy, r, petal, a=1.0):
    """A small five-petal gold flower, like the ones woven in songket."""
    from math import cos, pi, sin
    out = [E(round(cx + r * cos(2 * pi * k / 5 - pi / 2), 2), round(cy + r * sin(2 * pi * k / 5 - pi / 2), 2),
             round(r * .62, 2), fill=petal, a=a) for k in range(5)]
    return out + [E(cx, cy, round(r * .45, 2), fill="#FFF6D8", a=a)]


def hair_back():
    return [
        P("""M120,14 C78,12 52,42 52,86 C52,112 40,128 36,152 C32,176 46,186 42,206 C40,218 46,230 60,234
             C76,238 88,226 92,210 L148,210 C152,226 164,238 180,234 C194,230 200,218 198,206 C194,186 208,176 204,152
             C200,128 188,112 188,86 C188,42 162,12 120,14 Z""", HAIR),
        P("M58,120 C48,146 60,160 54,184 C51,198 54,212 62,222", stroke="#C98450", w=3, a=.7),
        P("M70,130 C60,156 74,172 68,196", stroke="#C98450", w=2.4, a=.5),
        P("M182,120 C192,146 180,160 186,184 C189,198 186,212 178,222", stroke="#C98450", w=3, a=.7),
        P("M170,130 C180,156 166,172 172,196", stroke="#C98450", w=2.4, a=.5),
    ]


def body(o, arms):
    """Neck and a baju kurung top. [arms] is drawn behind the hair locks."""
    out = [
        P("M106,138 L106,170 C106,184 134,184 134,170 L134,138 Z", SKIN_FLAT),
        P("M106,146 C112,158 128,158 134,146 L134,154 C128,166 112,166 106,154 Z", SKIN_SHADE, a=.55),
        P("""M104,166 C96,173 82,173 73,179 C64,186 72,214 78,250 L162,250 C168,214 176,186 167,179
             C158,173 144,173 136,166 C132,180 108,180 104,166 Z""", o.dress),
        P("M104,166 C108,180 132,180 136,166", stroke=o.trim, w=5),
        P("M120,177 L120,204", stroke=o.trim, w=4),
        E(120, 186, 1.6, fill=o.fold), E(120, 195, 1.6, fill=o.fold),
    ]
    if o.motif:
        for x, y in ((96, 200), (144, 200), (104, 226), (136, 226), (84, 240), (156, 240), (120, 246)):
            out += o.motif(x, y)
    return out + (o.extra() if o.extra else []) + arms


def sleeve_down(o, s):
    """An arm at her side. [s] is -1 for the left of the picture, 1 for the right."""
    x = lambda v: 120 + s * v
    return [P(f"M{x(34)},174 C{x(54)},176 {x(61)},196 {x(64)},250 L{x(42)},250 C{x(42)},226 {x(41)},212 {x(38)},200 C{x(36)},190 {x(34)},182 {x(34)},174 Z", o.sleeve),
            P(f"M{x(42)},250 C{x(42)},226 {x(41)},212 {x(38)},201", stroke=o.fold, w=1.6, a=.6)]


def hand(cx, cy, turn, s):
    """An open hand with the fingers up, turned by [turn] degrees around the wrist."""
    from math import cos, radians, sin
    def at(px, py):
        a = radians(turn)
        px *= s
        return f"{cx + px * cos(a) - py * sin(a):.1f},{cy + px * sin(a) + py * cos(a):.1f}"
    out = [P(f"M{at(-6, 2)} C{at(-9, -8)} {at(-8, -16)} {at(-6, -18)} L{at(7, -18)} C{at(9, -12)} {at(8, -6)} {at(5, 2)} Z", SKIN_FLAT)]
    for x0, x1, top in ((-5, -8, -30), (-1.4, -2.2, -34), (2.4, 3.2, -33), (6, 8.4, -28)):
        out.append(P(f"M{at(x0, -15)} L{at(x1, top)}", stroke=SKIN_FLAT, w=4.6))
        out.append(P(f"M{at(x1, top - .6)} L{at(x1, top - 1.4)}", stroke="#FF5FA8", w=3))
    out.append(P(f"M{at(-5, -5)} C{at(-10, -9)} {at(-13, -13)} {at(-14.5, -18)}", stroke=SKIN_FLAT, w=5))
    return out


def arm_wave(o):
    return hand(209, 160, 12, 1) + [
        P("M150,173 C172,174 182,192 190,204 C196,194 198,178 200,160 L219,164 C218,190 212,220 198,230 C184,236 170,222 158,206 C152,196 149,184 150,173 Z", o.sleeve),
        P("M199,163 L219,167", stroke=o.trim, w=5),
        P("M190,204 C189,210 187,213 183,215", stroke=o.fold, w=1.8, a=.6),
    ]


def arm_heart(o):
    """A hand on her heart, for a kind word."""
    return [
        P("M150,173 C174,174 190,206 185,226 C180,240 158,237 142,226 L148,210 C156,214 161,214 162,209 C158,200 149,190 150,173 Z", o.sleeve),
        P("M162,209 C160,204 156,198 153,190", stroke=o.fold, w=1.8, a=.6),
        P("M148,212 C140,204 130,202 124,205 C118,208 118,216 126,219 C132,222 138,224 143,226 Z", SKIN_FLAT),
        P("M126,206 L113,205", stroke=SKIN_FLAT, w=5), P("M125,211 L110,211.5", stroke=SKIN_FLAT, w=5),
        P("M126,216 L112,218", stroke=SKIN_FLAT, w=5), P("M134,205 L128,197", stroke=SKIN_FLAT, w=5),
        P("M124,208.4 L115,208.2", stroke=SKIN_SHADE, w=.9, a=.8), P("M124,213.8 L114,214.8", stroke=SKIN_SHADE, w=.9, a=.8),
        P("M147,210 L141,227", stroke=o.trim, w=5),
    ]


def eye(x, s):
    """An open eye centred on [x]; [s] is the side the lashes sweep to."""
    X = lambda v: f"{x + s * v:g}"
    iris = Rad(x, 107, 9.5, (0, "#B9733C"), (.6, "#7A421F"), (1, "#40200F"))
    return [
        P(f"M{X(-12)},106 C{X(-8)},92 {X(8)},90 {X(14)},101 C{X(12)},113 {X(-6)},116 {X(-12)},106 Z", "#FFFFFF"),
        E(x + s * .5, 103.5, 8.4, 9.6, iris), E(x + s * .5, 103.5, 4.2, 5, "#1E0E07"),
        E(x - 2.6, 99.4, 3, 3.3, "#FFFFFF"), E(x + 3.6, 108, 1.5, fill="#FFFFFF", a=.9),
        P(f"M{X(-13)},106 C{X(-8)},91 {X(8)},89 {X(14)},100 L{X(20)},95 C{X(17)},102 {X(15)},104 {X(13.5)},104 C{X(8)},95 {X(-6)},95 {X(-13)},106 Z", "#2B130A"),
        P(f"M{X(11)},95 L{X(16)},89.5", stroke="#2B130A", w=1.8), P(f"M{X(6)},92.5 L{X(9)},86.8", stroke="#2B130A", w=1.6),
        P(f"M{X(-9)},112 C{X(-3)},115.5 {X(8)},114 {X(12)},106", stroke=SKIN_SHADE, w=1.2),
    ]


def eye_shut(x, s, smile):
    X = lambda v: f"{x + s * v:g}"
    if smile:
        return [P(f"M{X(-12)},108 C{X(-6)},94 {X(8)},94 {X(13)},107", stroke="#2B130A", w=3.6),
                P(f"M{X(11)},102 L{X(18)},98", stroke="#2B130A", w=2), P(f"M{X(7)},98.5 L{X(12)},93", stroke="#2B130A", w=1.8)]
    return [P(f"M{X(-12)},104 C{X(-6)},113 {X(8)},113 {X(13)},103", stroke="#2B130A", w=3.2),
            P(f"M{X(10)},107.5 L{X(16)},110", stroke="#2B130A", w=1.8), P(f"M{X(5)},110 L{X(8)},115", stroke="#2B130A", w=1.6)]


def face(eyes, mouth, brow=0):
    out = [
        P("M120,42 C88,42 74,70 75,100 C76,128 100,152 120,153 C140,152 164,128 165,100 C166,70 152,42 120,42 Z", SKIN),
        E(120, 146, 9, 3, "#FFE3C6", a=.35),
    ]
    for x, s in ((98, -1), (142, 1)):
        X = lambda v: f"{x + s * v:g}"
        out += [
            P(f"M{X(-12)},104 C{X(-8)},86 {X(10)},84 {X(18)},96 C{X(8)},92 {X(-4)},92 {X(-12)},104 Z", "#F4A0BE", a=.38),
            P(f"M{X(-12)},{85 - brow} C{X(-4)},{77 - brow} {X(8)},{77} {X(16)},85 C{X(8)},{80.5} {X(-4)},{81.5 - brow} {X(-12)},{85 - brow} Z", "#6B3A26"),
            E(x + s * 8, 121, 11, 7, Rad(x + s * 8, 121, 11, (0, "#80FF7F98"), (1, "#00FF6F91"))),
        ]
        out += eye(x, s) if eyes == "open" else eye_shut(x, s, eyes == "smile")
    out += [P("M116.5,122 C118.5,124.5 121.5,124.5 123.5,122", stroke=SKIN_SHADE, w=1.8),
            E(120, 114, 1.8, 4.5, "#FFF1DF", a=.6)]
    if mouth == "laugh":
        out += [
            P("M105,129.5 C112,128 116,127.6 120,129 C124,127.6 128,128 135,129.5 C133,142 126,146 120,146 C114,146 107,142 105,129.5 Z", "#D92B6A"),
            P("M108.5,131.5 C116,130.8 124,130.8 131.5,131.5 C129.5,139.5 125,142.4 120,142.4 C115,142.4 110.5,139.5 108.5,131.5 Z", "#7B1734"),
            P("M108.5,131.5 C116,130.8 124,130.8 131.5,131.5 C131,134 130,135.5 129.4,136 C123,137 117,137 110.6,136 C110,135.5 109,134 108.5,131.5 Z", "#FFFFFF"),
            P("M113.5,140 C117,137.8 123,137.8 126.5,140 C124.6,141.8 122.4,142.4 120,142.4 C117.6,142.4 115.4,141.8 113.5,140 Z", "#FF7F9C"),
        ]
    else:
        out += [
            P("M103,129 C110,131 115,130 120,131.4 C125,130 130,131 137,129 C131,140 126,143 120,143 C114,143 109,140 103,129 Z", "#EE5C8D"),
            P("M102,128 C109,136.5 131,136.5 138,128", stroke="#B02A5E", w=1.9),
            P("M114.5,139.4 C118,140.6 122,140.6 125.5,139.4", stroke="#FFC2D5", w=1.8),
        ]
    return out


def hair_front():
    out = [
        # Long soft locks in front of the shoulders.
        P("M76,76 C64,104 72,128 62,152 C54,174 66,188 60,214 C78,206 86,184 80,164 C76,146 86,126 76,76 Z", HAIR),
        P("M164,76 C176,104 168,128 178,152 C186,174 174,188 180,214 C162,206 154,184 160,164 C164,146 154,126 164,76 Z", HAIR),
        P("M70,118 C74,140 64,154 68,176 C70,186 70,194 67,202", stroke="#D0905C", w=2, a=.7),
        P("M170,118 C166,140 176,154 172,176 C170,186 170,194 173,202", stroke="#D0905C", w=2, a=.7),
        # A side parting that sweeps across the forehead.
        P("""M104,30 C130,18 170,34 174,78 C175,94 172,104 168,110 C166,88 150,66 104,46
             C94,64 78,76 72,110 C66,100 62,60 80,42 C88,33 96,30 104,30 Z""", HAIR_TOP),
        P("M110,36 C138,38 160,56 167,84", stroke="#D0905C", w=3, a=.75),
        P("M118,30 C142,32 162,46 170,68", stroke="#D0905C", w=2, a=.5),
        P("M96,42 C84,54 76,68 73,86", stroke="#D0905C", w=2.6, a=.65),
        # Earrings.
        E(74, 128, 3.4, fill=GOLD), E(166, 128, 3.4, fill=GOLD),
        E(74, 135.5, 2.6, fill="#FF5FA8"), E(166, 135.5, 2.6, fill="#FF5FA8"),
    ]
    return out


def hibiscus(cx, cy):
    """A bunga raya, Malaysia's flower, worn in her hair."""
    from math import cos, radians, sin
    out = [P(f"M{cx - 8},{cy + 12} C{cx - 24},{cy + 10} {cx - 28},{cy + 22} {cx - 26},{cy + 28} C{cx - 14},{cy + 28} {cx - 6},{cy + 22} {cx - 8},{cy + 12} Z", "#3DAA66")]
    red = Rad(cx, cy, 21, (0, "#A3122F"), (.35, "#E8344E"), (1, "#FF6B78"))
    for k in range(5):
        def at(r, deg):
            t = radians(72 * k - 100 + deg)
            return f"{cx + r * cos(t):.1f},{cy + r * sin(t):.1f}"
        out.append(P(f"M{cx},{cy} C{at(9, -52)} {at(20, -46)} {at(20, -14)} C{at(21, -6)} {at(21, 6)} {at(20, 14)} C{at(20, 46)} {at(9, 52)} {cx},{cy} Z",
                     red, stroke="#C41F3C", w=.8))
    out += [P(f"M{cx},{cy} C{cx + 4},{cy - 3} {cx + 8},{cy - 9} {cx + 10},{cy - 14}", stroke="#FFD766", w=2.6)]
    return out + [E(cx + x, cy + y, 1.7, fill="#FFE9A0") for x, y in ((10, -15), (6.4, -12), (11.6, -10.6))]


def sparkle(x, y, r, color="#FFC83D"):
    q = r * .18
    return P(f"M{x},{y - r} Q{x + q},{y - q} {x + r},{y} Q{x + q},{y + q} {x},{y + r} Q{x - q},{y + q} {x - r},{y} Q{x - q},{y - q} {x},{y - r} Z", color)


def pose(o, arms, *face_args):
    return hair_back() + body(o, arms) + face(*face_args) + hair_front()


def songket(x, y):
    return flower(x, y, 3.6, "#FFD766", .95)


def star(x, y):
    return [sparkle(x, y, 7, "#FFE9A0")]


def sash():
    """A gold sash and brooch, for the princess."""
    return [P("M80,181 C100,196 130,224 146,250 L164,250 C146,218 112,188 92,175 Z", GOLD),
            P("M84,182 C104,197 134,226 149,250", stroke="#C98A1E", w=1.2, a=.8),
            E(96, 187, 6, fill="#FFF6D8"), E(96, 187, 4, fill="#E8344E"), E(94.6, 185.6, 1.2, fill="#FFFFFF", a=.9)]


# One for each stage in Profile.buddyStage (data/Progress.kt).
OUTFITS = [
    Outfit("#8FDCCB", "#4FBFA8", "#35A08B", "#2C8573", "#FFFFFF"),
    Outfit("#FF7DBC", "#EE3F97", "#C92A80", "#B8246F", GOLD, songket),
    Outfit("#A98BF0", "#7A55D6", "#5B38B5", "#4A2C9A", GOLD, star),
    Outfit("#5FA8F5", "#2A6FD6", "#1B4FA8", "#173F88", GOLD, songket, sash),
]


def poses(o):
    down = sleeve_down(o, -1)
    return {
        "idle": pose(o, down + sleeve_down(o, 1), "open", "smile"),
        "blink": pose(o, down + sleeve_down(o, 1), "shut", "smile"),
        "happy": pose(o, down, "open", "laugh", 1) + arm_wave(o) + [sparkle(214, 96, 10), sparkle(36, 104, 7), sparkle(196, 70, 6)],
        "kind": pose(o, down, "open", "smile", 3) + arm_heart(o),
    }


PICTURES = {f"{stage}_{name}": shapes for stage, o in enumerate(OUTFITS) for name, shapes in poses(o).items()}
PICTURES["flower"] = hibiscus(78, 54)


# ---- Accessories -----------------------------------------------------------
# Drawn on the same grid as the doll, but with room around her for hats and wings.

PEARL = "#FFF7EC"
DIAMOND = "#BFEFFF"


def ring(cx, cy, r, color, w):
    return P(E(cx, cy, r)["d"], stroke=color, w=w)


def heart(cx, cy, r, fill, a=1.0):
    return P(f"M{cx:g},{cy + r:g} C{cx - 1.5 * r:g},{cy:g} {cx - 1.1 * r:g},{cy - 1.1 * r:g} {cx - .5 * r:g},{cy - r:g} "
             f"C{cx - .2 * r:g},{cy - r:g} {cx:g},{cy - .75 * r:g} {cx:g},{cy - .45 * r:g} "
             f"C{cx:g},{cy - .75 * r:g} {cx + .2 * r:g},{cy - r:g} {cx + .5 * r:g},{cy - r:g} "
             f"C{cx + 1.1 * r:g},{cy - 1.1 * r:g} {cx + 1.5 * r:g},{cy:g} {cx:g},{cy + r:g} Z", fill, a=a)


def star5(cx, cy, r, fill, stroke=None):
    from math import cos, pi, sin
    pts = [(cx + (r if k % 2 == 0 else r * .5) * sin(pi * k / 5), cy - (r if k % 2 == 0 else r * .5) * cos(pi * k / 5)) for k in range(10)]
    return P("M" + " L".join(f"{x:.1f},{y:.1f}" for x, y in pts) + " Z", fill, stroke=stroke, w=2 if stroke else 0)


def gem(cx, cy, r, light, mid, dark):
    """A cut stone: a diamond shape with facets."""
    return [P(f"M{cx - r:g},{cy - r * .3:g} L{cx - r * .55:g},{cy - r:g} L{cx + r * .55:g},{cy - r:g} L{cx + r:g},{cy - r * .3:g} L{cx:g},{cy + r:g} Z", mid),
            P(f"M{cx - r:g},{cy - r * .3:g} L{cx - r * .55:g},{cy - r:g} L{cx - r * .35:g},{cy - r * .3:g} Z M{cx - r * .35:g},{cy - r * .3:g} L{cx:g},{cy - r:g} L{cx + r * .35:g},{cy - r * .3:g} Z", light),
            P(f"M{cx + r * .35:g},{cy - r * .3:g} L{cx + r:g},{cy - r * .3:g} L{cx:g},{cy + r:g} Z", dark)]


def curve(x0, y0, x1, y1, x2, y2, n):
    """[n] points along a hanging curve."""
    return [((1 - t) ** 2 * x0 + 2 * t * (1 - t) * x1 + t * t * x2, (1 - t) ** 2 * y0 + 2 * t * (1 - t) * y1 + t * t * y2)
            for t in (k / (n - 1) for k in range(n))]


def bow():
    red, dark = Rad(76, 52, 32, (0, "#FF9CC9"), (1, "#F0408F")), "#C92A74"
    return [P("M72,58 C62,68 58,78 60,86 L68,80 L74,86 C76,76 78,68 78,60 Z", red), P("M80,58 C88,66 94,74 94,84 L86,79 L81,86 C78,76 76,68 76,60 Z", red),
            P("M76,52 C66,34 44,32 44,46 C42,62 52,72 76,56 Z", red), P("M78,52 C88,34 110,32 110,46 C112,62 102,72 78,56 Z", red),
            P("M72,53 C64,48 56,47 51,49", stroke=dark, w=2, a=.7), P("M82,53 C90,48 98,47 103,49", stroke=dark, w=2, a=.7),
            P("M70,46 C73,43 81,43 84,46 C87,50 87,58 84,62 C81,65 73,65 70,62 C67,58 67,50 70,46 Z", "#FFC2DE"),
            P("M73,48 C71,52 71,56 73,60", stroke="#F0408F", w=1.6, a=.6)]


def big_flower(cx, cy, r, petal, tip, n=5, eye="#FFD766"):
    from math import cos, pi, sin
    out = []
    for ring_, k0, c in ((1, 0, tip), (.68, .5, petal)):
        for k in range(n):
            t = 2 * pi * (k + k0) / n - pi / 2
            out.append(E(round(cx + r * .62 * ring_ * cos(t), 1), round(cy + r * .62 * ring_ * sin(t), 1), round(r * .46 * ring_, 1), fill=c))
    return out + [E(cx, cy, r * .24, fill=eye), E(cx - r * .06, cy - r * .07, r * .08, fill="#FFFFFF", a=.8)]


def orchid():
    return [P("M60,66 C48,66 44,78 46,84 C56,84 64,78 64,70 Z", "#3DAA66"), P("M94,64 C104,66 108,74 106,80 C98,80 90,76 90,70 Z", "#3DAA66")] + \
        big_flower(62, 70, 14, "#FFE3F1", "#FF9CC9") + big_flower(94, 40, 13, "#F1E4FF", "#C59BF5") + big_flower(74, 50, 20, "#FFF3FA", "#FF6FB0")


def butterfly(cx=76, cy=50, k=1.0):
    X, Y = lambda v: f"{cx + v * k:g}", lambda v: f"{cy + v * k:g}"
    out = []
    for s in (-1, 1):
        x = lambda v: X(s * v)
        out += [P(f"M{X(0)},{Y(0)} C{x(6)},{Y(-26)} {x(34)},{Y(-30)} {x(32)},{Y(-10)} C{x(31)},{Y(2)} {x(14)},{Y(6)} {X(0)},{Y(2)} Z", Lin(cx, cy - 28 * k, cx, cy + 6 * k, (0, "#6FD3FF"), (1, "#3B7BE8")), stroke="#24408F", w=1.8 * k),
                P(f"M{X(0)},{Y(3)} C{x(12)},{Y(6)} {x(28)},{Y(10)} {x(24)},{Y(22)} C{x(18)},{Y(32)} {x(4)},{Y(20)} {X(0)},{Y(6)} Z", Lin(cx, cy, cx, cy + 28 * k, (0, "#B58CFF"), (1, "#FF8AC4")), stroke="#24408F", w=1.8 * k),
                E(cx + s * 22 * k, cy - 14 * k, 4 * k, fill="#FFF6D8", a=.95), E(cx + s * 15 * k, cy + 15 * k, 3 * k, fill="#FFF6D8", a=.95),
                P(f"M{X(0)},{Y(-8)} C{x(2)},{Y(-18)} {x(7)},{Y(-22)} {x(9)},{Y(-23)}", stroke="#24408F", w=1.6 * k)]
    return out + [E(cx, cy + 2 * k, 2.6 * k, 11 * k, "#24408F")]


def star_clip():
    return [star5(76, 52, 27, Lin(60, 26, 92, 78, (0, "#FFF0A8"), (.5, "#FFC93D"), (1, "#F29A1F")), "#E08A14"), E(76, 53, 6, fill="#FFFFFF", a=.75),
            star5(104, 32, 11, "#FFE27A", "#E08A14"), star5(52, 80, 10, "#FFE27A", "#E08A14")]


def sun_hat():
    straw = Lin(0, -20, 0, 50, (0, "#FFE9AE"), (1, "#EFC163"))
    return [P("M40,42 C60,18 180,18 200,42 C212,56 178,50 120,46 C62,50 28,56 40,42 Z", straw), P("M72,34 C72,-20 168,-20 168,34 C150,42 90,42 72,34 Z", straw),
            P("M71,22 C90,32 150,32 169,22 L168,36 C150,44 90,44 72,36 Z", "#FF6FB0"),
            P("M86,8 C92,-4 104,-9 114,-10", stroke="#FFF7DC", w=3, a=.8), P("M46,43 C76,34 164,34 194,43", stroke="#D9A542", w=1.4, a=.7)] + \
        big_flower(150, 27, 13, "#FFFFFF", "#FFE3F1") + big_flower(132, 32, 8, "#FFF3C4", "#FFD766", eye="#F29A1F")


def top_hat():
    return [P("M82,30 C82,8 78,-10 76,-26 C100,-32 140,-32 164,-26 C162,-10 158,8 158,30 Z", Lin(76, 0, 164, 0, (0, "#4B3A78"), (.4, "#6F58A8"), (1, "#352758"))),
            P("M81,14 C100,20 140,20 159,14 L158,30 C140,36 100,36 82,30 Z", "#FF6FB0"),
            P("M58,28 C66,40 174,40 182,28 C190,36 172,46 120,46 C68,46 50,36 58,28 Z", Lin(58, 0, 182, 0, (0, "#4B3A78"), (.4, "#7D66B8"), (1, "#352758"))),
            star5(142, 23, 9, "#FFD766")]


def grad_cap():
    return [P("M78,14 L78,38 C96,48 144,48 162,38 L162,14 Z", "#27346B"), P("M120,-22 L198,6 L120,34 L42,6 Z", Lin(42, -20, 198, 30, (0, "#4A5EB5"), (1, "#2C3B80"))),
            P("M120,-22 L198,6 L120,34 L42,6 Z", stroke="#6F84DB", w=1.6), P("M120,5 C150,8 172,14 180,20 L180,44", stroke="#FFC93D", w=3),
            P("M175,42 L185,42 L188,62 L172,62 Z", "#FFC93D"), E(120, 5, 4, 2.6, "#FFC93D")]


def flower_crown():
    out = [P("M54,52 C70,18 170,18 186,52", stroke="#3DAA66", w=6)]
    for x, y in ((60, 56), (180, 56), (84, 20), (156, 20), (108, 12), (134, 12)):
        out.append(E(x, y, 6, 4, "#57C480"))
    for x, y, r, a, b in ((60, 44, 11, "#FFF3FA", "#FF8FC2"), (180, 44, 11, "#FFF3FA", "#FF8FC2"), (78, 30, 12, "#FFFFFF", "#FFE08A"), (162, 30, 12, "#FFFFFF", "#FFE08A"),
                          (98, 22, 13, "#F1E4FF", "#B58CFF"), (142, 22, 13, "#F1E4FF", "#B58CFF"), (120, 19, 16, "#FFF3FA", "#FF5FA8")):
        out += big_flower(x, y, r, a, b, eye="#F2A51F" if b == "#FFE08A" else "#FFD766")
    return out


def tiara():
    silver = Lin(0, -20, 0, 36, (0, "#FFFFFF"), (1, "#B9C8E6"))
    out = [P("M62,36 C80,20 160,20 178,36 C170,18 158,16 152,2 C146,14 140,12 134,4 C130,-6 124,-14 120,-24 C116,-14 110,-6 106,4 C100,12 94,14 88,2 C82,16 70,18 62,36 Z", silver, stroke="#8FA3CC", w=1.6)]
    out += gem(120, 6, 9, "#FFE3F1", "#FF6FB0", "#D93A85") + gem(92, 17, 5.5, "#E9FBFF", DIAMOND, "#7CC8E8") + gem(148, 17, 5.5, "#E9FBFF", DIAMOND, "#7CC8E8")
    return out + [E(120, -24, 4, fill=PEARL), E(88, 1, 3.2, fill=PEARL), E(152, 1, 3.2, fill=PEARL), sparkle(136, -14, 7, "#FFFFFF"), sparkle(74, 14, 5, "#FFFFFF")]


def crown():
    gold = Lin(0, -26, 0, 38, (0, "#FFE98F"), (.6, "#FFC22E"), (1, "#EE9A17"))
    out = [P("M70,36 L60,-8 L88,12 L102,-22 L120,8 L138,-22 L152,12 L180,-8 L170,36 C150,44 90,44 70,36 Z", gold, stroke="#D9820F", w=2),
           P("M69,26 C90,34 150,34 171,26", stroke="#FFF3C4", w=2.4)]
    for x, y in ((60, -8), (102, -22), (138, -22), (180, -8)):
        out += [E(x, y, 5, fill="#FF6FB0"), E(x - 1.5, y - 1.5, 1.6, fill="#FFFFFF", a=.8)]
    return out + gem(120, 24, 9, "#FFB3BF", "#E8344E", "#A3122F") + gem(94, 21, 6, "#C9F2D8", "#3DAA66", "#1F7A45") + gem(146, 21, 6, "#C9E0FF", "#3B7BE8", "#24408F")


def both(draw, left=74, right=166):
    """The same earring on each ear."""
    return draw(left, 1) + draw(right, -1)


def heart_earrings(*at):
    return both(lambda x, s: [E(x, 128, 3.6, fill=GOLD), heart(x, 141, 8.5, "#FF3F80"), heart(x - 2, 138.5, 3, "#FFB3CC")], *at)


def star_earrings(*at):
    return both(lambda x, s: [E(x, 127, 3.4, fill=GOLD), P(f"M{x},130 L{x},138", stroke="#F3B53A", w=1.6), star5(x, 146, 10, "#FFD23F", "#E8971C")], *at)


def diamond_earrings(*at):
    return both(lambda x, s: [E(x, 127, 4, fill="#FFFFFF"), P(f"M{x},130 L{x},136", stroke="#B9C8E6", w=1.8)] + gem(x, 143, 7.5, "#FFFFFF", DIAMOND, "#6DBEE3")
                + [P(f"M{x},150 L{x},156", stroke="#B9C8E6", w=1.8)] + gem(x, 161, 5, "#FFFFFF", DIAMOND, "#6DBEE3") + [sparkle(x + 7 * s, 136, 5, "#FFFFFF")], *at)


def pearls():
    out = []
    for x, y in curve(101, 164, 120, 212, 139, 164, 13):
        out += [E(round(x, 1), round(y, 1), 4.3, fill=Rad(round(x - 1, 1), round(y - 1, 1), 5, (0, "#FFFFFF"), (.6, PEARL), (1, "#E3CDB4")))]
    return out


def heart_necklace():
    return [P("M102,165 C108,190 114,196 120,197 C126,196 132,190 138,165", stroke="#F3B53A", w=2.6), heart(120, 206, 11, Rad(117, 202, 14, (0, "#FF9FB8"), (1, "#E8204E"))),
            E(116, 201, 2.4, fill="#FFFFFF", a=.8), ring(120, 196, 2.6, "#F3B53A", 1.6)]


def ruby_necklace():
    out = [P("M100,165 C104,190 136,190 140,165", stroke=GOLD, w=5), P("M99,168 C102,200 138,200 141,168", stroke=GOLD, w=3)]
    for x, y in curve(103, 178, 120, 206, 137, 178, 5):
        out += [E(round(x, 1), round(y, 1), 4.4, fill="#F3B53A"), E(round(x, 1), round(y, 1), 2.9, fill="#E8344E"), E(round(x - 1, 1), round(y - 1, 1), 1, fill="#FFFFFF")]
    return out + [E(120, 206, 10.5, 12, GOLD)] + gem(120, 206, 8, "#FFB3BF", "#E8344E", "#A3122F")


def heart_glasses():
    rim = "#FF3F80"
    return [heart(98, 106, 17, "#FF9CC2", .32), heart(142, 106, 17, "#FF9CC2", .32), P(heart(98, 106, 17, rim)["d"], stroke=rim, w=4), P(heart(142, 106, 17, rim)["d"], stroke=rim, w=4),
            P("M115,100 C118,97 122,97 125,100", stroke=rim, w=4), P("M78,98 L72,96", stroke=rim, w=4), P("M162,98 L168,96", stroke=rim, w=4)]


def star_glasses():
    out = []
    for x in (97, 143):
        d = star5(x, 106, 23, "#FFC93D")["d"]
        out += [P(d, "#FFE27A", a=.3), P(d, stroke="#F2A51F", w=4.2)]
    return out + [P("M117,99 L123,99", stroke="#F2A51F", w=4)]


def lace_collar():
    out = []
    for x, y in curve(90, 178, 120, 222, 150, 178, 9):
        out += [E(round(x, 1), round(y, 1), 8.8, fill="#F7A8CB"), E(round(x, 1), round(y, 1), 7.8, fill="#FFFFFF"), E(round(x, 1), round(y + 1, 1), 2, fill="#FFB3D3")]
    return out + [P("M102,165 C92,170 86,174 84,178 C92,204 148,204 156,178 C154,174 148,170 138,165 C134,184 106,184 102,165 Z", "#FFFFFF"),
                  P("M92,180 C102,198 138,198 148,180", stroke="#FFB3D3", w=1.8), E(120, 196, 4, fill="#FF6FB0")]


def gold_collar():
    """A tiered gold collar, like the dokoh worn with royal Malay dress."""
    out = [P("M101,164 C88,170 80,174 76,180 C88,222 152,222 164,180 C160,174 152,170 139,164 C134,184 106,184 101,164 Z", GOLD, stroke="#D08A1A", w=1.6),
           P("M88,181 C100,208 140,208 152,181", stroke="#D08A1A", w=1.6), P("M95,176 C104,195 136,195 145,176", stroke="#D08A1A", w=1.4)]
    for x, y in curve(82, 184, 120, 234, 158, 184, 9):
        out += [E(round(x, 1), round(y, 1), 3.4, fill="#FFE98F"), E(round(x, 1), round(y, 1), 1.8, fill="#E8344E")]
    return out + flower(120, 199, 5, "#FFF3C4")


def wings(top, low, line, dots):
    out = []
    for s in (-1, 1):
        x = lambda v: f"{120 + s * v:g}"
        out += [P(f"M{x(30)},170 C{x(50)},60 {x(112)},36 {x(124)},66 C{x(132)},104 {x(104)},160 {x(30)},180 Z", top, stroke=line, w=2.4),
                P(f"M{x(30)},178 C{x(70)},166 {x(122)},176 {x(118)},208 C{x(110)},238 {x(60)},232 {x(30)},190 Z", low, stroke=line, w=2.4),
                P(f"M{x(40)},166 C{x(66)},120 {x(96)},84 {x(114)},70", stroke=line, w=1.6, a=.7), P(f"M{x(40)},184 C{x(70)},190 {x(96)},200 {x(110)},208", stroke=line, w=1.6, a=.7)]
        for dx, dy, r in ((110, 84, 5), (104, 106, 4), (102, 192, 4.5), (94, 214, 3.6)):
            out.append(E(120 + s * dx, dy, r, fill=dots, a=.9))
    return out


def fairy_wings():
    return wings(Lin(0, 40, 0, 180, (0, "#E6F7FF"), (1, "#BFE3FF")), Lin(0, 170, 0, 236, (0, "#F3E4FF"), (1, "#FFD3EA")), "#9CC4F0", "#FFFFFF") + \
        [sparkle(20, 40, 8, "#FFD766"), sparkle(220, 40, 8, "#FFD766")]


def butterfly_wings():
    return wings(Lin(0, 40, 0, 180, (0, "#FF8AC4"), (.6, "#B565F0"), (1, "#5E7BF2")), Lin(0, 170, 0, 236, (0, "#FFC93D"), (1, "#FF7A59")), "#5B2A8C", "#FFF3C4")


def magic_stars():
    out = []
    for x, y, r in ((22, 60, 13), (218, 60, 13), (40, 20, 8), (200, 20, 8), (12, 110, 8), (228, 110, 8), (24, 160, 11), (216, 160, 11), (74, 0, 9), (166, 0, 9), (120, -16, 12)):
        out.append(sparkle(x, y, r, "#FFC83D"))
    return out + [E(x, y, 3, fill=c) for x, y, c in ((32, 86, "#FF8AC4"), (208, 86, "#6FD3FF"), (56, 8, "#6FD3FF"), (184, 8, "#FF8AC4"), (16, 138, "#B58CFF"), (224, 138, "#B58CFF"), (98, -10, "#FF8AC4"), (142, -10, "#6FD3FF"))]


def rainbow():
    out = []
    for r, c in ((122, "#FF6B78"), (113, "#FFA94D"), (104, "#FFD84D"), (95, "#6FD08C"), (86, "#5FA8F5"), (77, "#B58CFF")):
        out.append(P(f"M{120 - r},{108} a{r},{r} 0 0,1 {2 * r},0", stroke=c, w=9.4))
    for s in (-1, 1):
        for dx, dy, r in ((112, 112, 13), (96, 116, 14), (80, 112, 12), (102, 104, 13), (88, 105, 13)):
            out.append(E(120 + s * dx, dy, r, fill="#FFFFFF"))
    return out


# name: (drawing, left, top and size of the square shown on its button)
ACCESSORIES = {
    "bow": (bow, 40, 23, 74), "orchid": (orchid, 40, 20, 72), "butterfly": (butterfly, 40, 13, 74), "star_clip": (star_clip, 40, 18, 78),
    "sun_hat": (sun_hat, 32, -72, 176), "top_hat": (top_hat, 50, -62, 140), "grad_cap": (grad_cap, 36, -62, 168), "flower_crown": (flower_crown, 44, -36, 152),
    "tiara": (tiara, 58, -56, 124), "crown": (crown, 52, -60, 136),
    "heart_earrings": (heart_earrings, 98, 114, 44), "star_earrings": (star_earrings, 94, 114, 52), "diamond_earrings": (diamond_earrings, 95, 119, 50),
    "pearls": (pearls, 94, 154, 52), "heart_necklace": (heart_necklace, 92, 163, 56), "ruby_necklace": (ruby_necklace, 91, 162, 58),
    "heart_glasses": (heart_glasses, 68, 54, 104), "star_glasses": (star_glasses, 70, 56, 100),
    "lace_collar": (lace_collar, 76, 146, 88), "gold_collar": (gold_collar, 72, 146, 96),
    "fairy_wings": (fairy_wings, -8, 8, 256), "butterfly_wings": (butterfly_wings, -8, 8, 256),
    "magic_stars": (magic_stars, 0, -40, 240), "rainbow": (rainbow, -10, -72, 260),
}
# What is kept of each accessory picture: the doll's frame with room around it.
WIDE = (-8, -34, 256, 272)


def split(c):
    """#AARRGGBB to (#RRGGBB, opacity)."""
    return (c, 1.0) if len(c) == 7 else ("#" + c[3:], int(c[1:3], 16) / 255)


def paint_xml(kind, paint):
    if isinstance(paint, str):
        return f'android:{kind}Color="{paint}"', ""
    stops = "".join(f'<item android:offset="{o:g}" android:color="{c}"/>' for o, c in paint.stops)
    if isinstance(paint, Lin):
        a = 'android:type="linear" android:startX="%g" android:startY="%g" android:endX="%g" android:endY="%g"' % paint.at
    else:
        a = 'android:type="radial" android:centerX="%g" android:centerY="%g" android:gradientRadius="%g"' % paint.at
    return "", f'<aapt:attr name="android:{kind}Color"><gradient {a}>{stops}</gradient></aapt:attr>'


def to_vector(shapes, frame):
    x0, y0, w, h = frame
    out = ['<!-- Made by tools/doll/make_doll.py. Change that file, not this one. -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"',
           f'    android:width="{w}dp" android:height="{h}dp" android:viewportWidth="{w}" android:viewportHeight="{h}">',
           f'    <group android:translateX="{-x0}" android:translateY="{-y0}">']
    for s in shapes:
        attrs, inner = [f'android:pathData="{s["d"]}"'], ""
        for kind in ("fill", "stroke"):
            if s[kind]:
                a, i = paint_xml(kind, s[kind])
                attrs += [a] if a else []
                inner += i
                if s["a"] != 1:
                    attrs.append(f'android:{kind}Alpha="{s["a"]:g}"')
        if s["stroke"]:
            attrs.append(f'android:strokeWidth="{s["w"]:g}" android:strokeLineCap="round" android:strokeLineJoin="round"')
        out.append(f'    <path {" ".join(attrs)}' + (f'>{inner}</path>' if inner else '/>'))
    return "\n".join(out + ["    </group>", "</vector>", ""])


def to_svg(shapes, frame):
    defs, body_ = [], []
    def paint(p):
        if p is None:
            return "none"
        if isinstance(p, str):
            return p
        name = f"g{len(defs)}"
        stops = "".join('<stop offset="%g" stop-color="%s" stop-opacity="%.3f"/>' % ((o,) + split(c)) for o, c in p.stops)
        if isinstance(p, Lin):
            defs.append('<linearGradient id="%s" gradientUnits="userSpaceOnUse" x1="%g" y1="%g" x2="%g" y2="%g">' % ((name,) + p.at) + stops + "</linearGradient>")
        else:
            defs.append('<radialGradient id="%s" gradientUnits="userSpaceOnUse" cx="%g" cy="%g" r="%g">' % ((name,) + p.at) + stops + "</radialGradient>")
        return f"url(#{name})"
    for s in shapes:
        body_.append(f'<path d="{s["d"]}" fill="{paint(s["fill"])}" stroke="{paint(s["stroke"])}" stroke-width="{s["w"]:g}" '
                     f'stroke-linecap="round" stroke-linejoin="round" opacity="{s["a"]:g}"/>')
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{" ".join(map(str, frame))}"><defs>{"".join(defs)}</defs>{"".join(body_)}</svg>'


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--svg", type=Path, help="also write SVG copies here")
    args = ap.parse_args()
    pictures = {f"doll_{name}": (shapes, FRAME) for name, shapes in PICTURES.items()}
    for name, (draw, x, y, size) in ACCESSORIES.items():
        shapes = draw()
        pictures[f"acc_{name}"] = (shapes, WIDE)          # on the doll
        # On its button. Earrings hang close together there, so they can be drawn larger.
        # The stars around her are too small to see on a button, so it shows a few big ones.
        icon = shapes
        if name.endswith("earrings"):
            icon = draw(108, 132)
        elif name == "magic_stars":
            icon = [sparkle(105, 130, 70), sparkle(185, 55, 40, "#FF8AC4"), sparkle(190, 150, 30, "#6FD3FF"), sparkle(45, 50, 26, "#B58CFF")]
        pictures[f"icon_{name}"] = (icon, (x, y, size, size))
    for name, (shapes, frame) in pictures.items():
        (RES / f"{name}.xml").write_text(to_vector(shapes, frame))
        if args.svg:
            args.svg.mkdir(parents=True, exist_ok=True)
            (args.svg / f"{name}.svg").write_text(to_svg(shapes, frame))
