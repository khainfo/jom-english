#!/usr/bin/env python3
"""Makes res/font/newer_emoji.ttf: the lesson pictures that older phones lack.

Android 7 only knows emoji up to Emoji 4, so a kite or a chair can show as an
empty box there. This copies just those pictures out of Noto Color Emoji into a
small font that ships with the app. Other pictures still use the phone's own.

Joined pictures (man + pan = a man cooking) are all copied too, old or new: if
the font held only the pan, the phone would draw a man and a pan side by side.

Run it again after adding pictures to content.json, then build a new APK:
    pip install fonttools emoji uharfbuzz
    python3 tools/emoji-font/make_emoji_font.py /usr/share/fonts/truetype/noto/NotoColorEmoji.ttf

Use the bitmap (CBDT) build of the font; Android before 13 cannot draw the
COLRv1 one. Noto Color Emoji is under the SIL Open Font License 1.1 (see OFL.txt).
"""
import pathlib
import sys

import emoji
import uharfbuzz as hb
from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = pathlib.Path(__file__).resolve().parents[2]
NEWEST_ON_ANDROID_7 = 4

source = sys.argv[1]
font = TTFont(source)
assert "CBDT" in font, "use the bitmap (CBDT) build of Noto Color Emoji"

app = ROOT / "app/src/main"
texts = [app / "resources/jom/content.json", *sorted(app.rglob("*.kt"))]
used = {e["emoji"] for t in texts for e in emoji.emoji_list(t.read_text(encoding="utf-8"))}
in_lessons = {e["emoji"] for e in emoji.emoji_list(texts[0].read_text(encoding="utf-8"))}
# Number keys and flags stay with the phone: their digits and letters would
# otherwise change how plain numbers look, and none of their parts are in here.
# Families too: Noto now draws them as grey signs (see pictureFont in Common.kt).
joined = {e for e in used if "\u200d" in e and not {"👧", "👦"} & set(e)}
needed = sorted(joined | {e for e in in_lessons if emoji.EMOJI_DATA[e]["E"] > NEWEST_ON_ANDROID_7})
missing = [e for e in needed if any(ord(c) not in font.getBestCmap() for c in e if c != "\ufe0f")]
assert not missing, f"not in this font: {missing}"

options = subset.Options()
options.layout_features = ["*"]
options.name_IDs = ["*"]     # keeps the copyright and licence text
options.notdef_outline = True
cutter = subset.Subsetter(options)
cutter.populate(text="".join(needed))
cutter.subset(font)
out = ROOT / "app/src/main/res/font/newer_emoji.ttf"
font.save(out)

assert not any(chr(c).isalnum() for c in font.getBestCmap()), "plain letters or digits in the font"

# Each joined picture must come out as one drawing.
face = hb.Font(hb.Face(out.read_bytes()))
for e in joined:
    buf = hb.Buffer()
    buf.add_str(e)
    buf.guess_segment_properties()
    hb.shape(face, buf)
    drawn = [g for g, p in zip(buf.glyph_infos, buf.glyph_positions) if p.x_advance]
    assert len(drawn) == 1 and drawn[0].codepoint != 0, f"{e} is drawn as {len(drawn)} pictures"

print(f"{len(joined)} joined:", " ".join(sorted(joined)))
print(f"{len(needed)} pictures, {out.stat().st_size // 1024} KB:", " ".join(needed))
