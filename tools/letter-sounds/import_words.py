"""Turn Phonicademy's word recordings (British voice) into the app's clips.

Same licence and credit as import_phonicademy.py. Only words the app speaks on
their own are bundled: lesson words, example words, sound twins, Blend words,
tricky words, and words a child can tap in a story. Clips are trimmed,
levelled to the same loudness and written as w_<word>.ogg.

A recording is left out, so the phone's voice reads the word, when:
- it is in SKIP, or
- its speech is under 0.2 s or 0.052 s a letter (the word is cut or swallowed).

usage: python3 import_words.py MP3_DIR OUT_RAW_DIR
       (MP3_DIR holds <word>.mp3, one per word)
"""
import os, re, sys, subprocess
from concurrent.futures import ThreadPoolExecutor
import numpy as np

SRC, OUT = sys.argv[1], sys.argv[2]
SR, HOP = 22050, 220

# the, a: always read in a phrase (see Pronounce.kt). in: ends in a click.
SKIP = {'the', 'a', 'an', 'in'}


def convert(name):
    word = name[:-4]
    if word in SKIP or not re.fullmatch('[a-z]+', word):
        return word, 'skipped'
    raw = subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', os.path.join(SRC, name), '-ac', '1',
                          '-ar', str(SR), '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    y = np.frombuffer(raw, np.float32).copy()
    rms = np.sqrt((y[:len(y) // HOP * HOP].reshape(-1, HOP) ** 2).mean(axis=1))
    on = np.where(rms > rms.max() * 0.03)[0]
    speech = (on[-1] - on[0] + 1) * HOP / SR
    if speech < 0.2 or speech / len(word) < 0.052:
        return word, f'too short ({speech:.2f}s)'
    # Quiet starts and ends ("f", "th", a released "t") lie outside the loud part.
    y = y[max(0, on[0] * HOP - 882):(on[-1] + 1) * HOP + 1764]
    fade = min(110, len(y))
    y[:fade] *= np.linspace(0, 1, fade)
    y[-fade:] *= np.linspace(1, 0, fade)
    loud = y[np.abs(y) > np.abs(y).max() * 0.05]
    y *= 10 ** (-18 / 20) / np.sqrt(np.mean(loud ** 2))
    y *= min(1, 0.89 / np.abs(y).max())
    y = np.concatenate([np.zeros(441), y, np.zeros(1764)]).astype(np.float32)
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-f', 'f32le', '-ar', str(SR), '-ac', '1', '-i', '-',
                    '-c:a', 'libvorbis', '-q:a', '4', os.path.join(OUT, f'w_{word}.ogg')],
                   input=y.tobytes(), check=True)
    return word, None


names = sorted(f for f in os.listdir(SRC) if f.endswith('.mp3'))
with ThreadPoolExecutor(4) as pool:
    results = list(pool.map(convert, names))
print(sum(1 for _, why in results if why is None), 'clips')
for word, why in results:
    if why:
        print(f'  {word}: {why}')
