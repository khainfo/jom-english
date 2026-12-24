#!/usr/bin/env python3
"""Makes the app's short game sounds (res/raw/fx_*.ogg) from plain sine tones.

The sounds are our own, so no credit or licence is needed.
Needs numpy and ffmpeg:  python3 tools/fun-sounds/make_fun_sounds.py
"""
import pathlib
import subprocess

import numpy as np

RATE = 44100
OUT = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/res/raw"
C5, D5, E5, G5, A5, C6, E6, G6 = 523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 1318.5, 1568.0


def bell(freq, secs, decay=7.0):
    """A soft xylophone-like note."""
    t = np.arange(int(RATE * secs)) / RATE
    wave = np.sin(2 * np.pi * freq * t) + 0.35 * np.sin(4 * np.pi * freq * t) * np.exp(-9 * t)
    return wave * np.exp(-decay * t) * np.minimum(1, t / 0.004)


def slide(start, end, secs, decay):
    """A note that slides from one pitch to another."""
    t = np.arange(int(RATE * secs)) / RATE
    freq = start * (end / start) ** (t / secs)
    return np.sin(2 * np.pi * np.cumsum(freq) / RATE) * np.exp(-decay * t) * np.minimum(1, t / 0.003)


def mix(*parts):
    """Adds (start time, volume, wave) parts together."""
    out = np.zeros(max(int(at * RATE) + len(w) for at, _, w in parts))
    for at, vol, w in parts:
        i = int(at * RATE)
        out[i:i + len(w)] += vol * w
    return out


SOUNDS = {
    "fx_correct": mix((0, 0.8, bell(C5, 0.4)), (0.09, 1, bell(E5, 0.4)), (0.18, 1, bell(G5, 0.5))),
    "fx_wrong": mix((0, 0.8, bell(E5, 0.3, 10)), (0.13, 0.8, bell(D5, 0.4, 10))),
    "fx_pop": mix((0, 1, slide(900, 260, 0.12, 22))),
    "fx_flip": mix((0, 0.7, slide(420, 760, 0.09, 18))),
    "fx_fanfare": mix(
        (0, 0.8, bell(C5, 0.5)), (0.12, 0.8, bell(E5, 0.5)), (0.24, 0.8, bell(G5, 0.5)),
        (0.38, 1, bell(C6, 1.0, 4)), (0.38, 0.6, bell(E6, 1.0, 4)), (0.38, 0.5, bell(G5, 1.0, 4))),
    "fx_gift": mix(*[(i * 0.06, 0.8, bell(f, 0.5)) for i, f in enumerate([G5, A5, C6, E6, G6])]),
    # A whoosh and two notes, for the next section of a lesson.
    "fx_next": mix((0, 0.5, slide(260, 1040, 0.3, 5)), (0.24, 0.8, bell(G5, 0.4)), (0.36, 1, bell(C6, 0.6, 5))),
}

for name, wave in SOUNDS.items():
    fade = int(RATE * 0.02)
    wave = wave.copy()
    wave[-fade:] *= np.linspace(1, 0, fade)
    pcm = (wave / np.abs(wave).max() * 0.7 * 32767).astype("<i2").tobytes()
    subprocess.run(
        ["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(RATE), "-ac", "1", "-i", "-",
         "-c:a", "libvorbis", "-q:a", "3", "-map_metadata", "-1", str(OUT / f"{name}.ogg")],
        input=pcm, check=True)
    print(name, f"{len(wave) / RATE:.2f}s")
