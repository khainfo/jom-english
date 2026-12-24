#!/usr/bin/env python3
"""Draws the doll who cheers in the feedback bubble.

    python3 tools/doll/make_doll.py [--svg FOLDER]

Writes app/src/main/res/drawable/doll_<stage>_<pose>.xml, one Android vector
picture for each outfit and pose, and doll_flower.xml, the flower in her hair
(apart, so that a bow or butterfly the child has earned can take its place). With --svg it also writes the same pictures as SVG, to look at in a
browser. The doll is our own design: do not add names, logos or features of a
real toy brand.
"""
import argparse
from pathlib import Path

# The part of the drawing that is kept: left, top, width, height.
X0, Y0, W, H = 22, 8, 204, 230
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


def to_vector(shapes):
    out = ['<!-- Made by tools/doll/make_doll.py. Change that file, not this one. -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"',
           f'    android:width="{W}dp" android:height="{H}dp" android:viewportWidth="{W}" android:viewportHeight="{H}">',
           f'    <group android:translateX="{-X0}" android:translateY="{-Y0}">']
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


def to_svg(shapes):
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
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{X0} {Y0} {W} {H}"><defs>{"".join(defs)}</defs>{"".join(body_)}</svg>'


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--svg", type=Path, help="also write SVG copies here")
    args = ap.parse_args()
    for name, shapes in PICTURES.items():
        (RES / f"doll_{name}.xml").write_text(to_vector(shapes))
        if args.svg:
            args.svg.mkdir(parents=True, exist_ok=True)
            (args.svg / f"{name}.svg").write_text(to_svg(shapes))
