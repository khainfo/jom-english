#!/usr/bin/env python3
"""Makes res/font/newer_emoji.ttf: the lesson pictures that older phones lack.

Android 7 only knows emoji up to Emoji 4, so a kite or a chair can show as an
empty box there. This copies just those pictures out of Noto Color Emoji into a
small font that ships with the app. Other pictures still use the phone's own.

Run it again after adding pictures to content.json, then build a new APK:
    pip install fonttools emoji
    python3 tools/emoji-font/make_emoji_font.py /usr/share/fonts/truetype/noto/NotoColorEmoji.ttf

Use the bitmap (CBDT) build of the font; Android before 13 cannot draw the
COLRv1 one. Noto Color Emoji is under the SIL Open Font License 1.1 (see OFL.txt).
"""
import pathlib
import sys

import emoji
from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = pathlib.Path(__file__).resolve().parents[2]
NEWEST_ON_ANDROID_7 = 4

source = sys.argv[1]
font = TTFont(source)
assert "CBDT" in font, "use the bitmap (CBDT) build of Noto Color Emoji"

content = (ROOT / "app/src/main/resources/jom/content.json").read_text(encoding="utf-8")
needed = sorted({
    e["emoji"] for e in emoji.emoji_list(content)
    if emoji.EMOJI_DATA[e["emoji"]]["E"] > NEWEST_ON_ANDROID_7
})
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
print(f"{len(needed)} pictures, {out.stat().st_size // 1024} KB:", " ".join(needed))
