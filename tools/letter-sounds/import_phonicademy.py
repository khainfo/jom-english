"""Turn the Phonicademy letter-sound MP3s into the app's clips.

Phonicademy (phonicademy.com) offers its phonics sounds free for apps, with
credit (licence: https://phonicademy.com/audio-license). The app shows the
credit line on the Parent screen. Don't share these files on their own.

Stops and other short sounds come said three times ("t ... t ... t"); the
app needs one, so each file is cut at its first silence. Every clip is then
trimmed, levelled to the same loudness and given 20 ms of lead-in.

usage: python3 import_phonicademy.py MP3_DIR OUT_RAW_DIR [SOUND ...]
       (MP3_DIR holds the MP3s under their Phonicademy names: a.mp3, qu.mp3,
       sh.mp3, th-voiced.mp3 ...; with no SOUND, every sound is made)
"""
import sys, os, subprocess, numpy as np, soundfile as sf, librosa

SRC, OUT = sys.argv[1], sys.argv[2]
SR = 22050

# Clip name in the app -> name on Phonicademy, where they differ.
SOURCE = {'q': 'qu', 'dh': 'th-voiced'}
SOUNDS = sys.argv[3:] or list('abcdefghijklmnopqrstuvwxyz') + ['sh', 'ch', 'th', 'dh', 'ee']

def first_utterance(y):
    hop = 220  # 10 ms
    e = librosa.feature.rms(y=y, frame_length=882, hop_length=hop)[0]
    on = e > e.max() * 0.03
    i = np.where(on)[0]
    start = i[0]
    end = start
    gap = 0
    for j in range(start, len(on)):
        if on[j]:
            end, gap = j, 0
        else:
            gap += 1
            if gap >= 15:  # 150 ms of silence ends the first utterance
                break
    a = max(0, start * hop - 220)
    b = min(len(y), (end + 1) * hop + 660)
    return y[a:b]

for L in SOUNDS:
    name = SOURCE.get(L, L)
    y, _ = librosa.load(os.path.join(SRC, name + '.mp3'), sr=SR, mono=True)
    y = first_utterance(y)
    f = int(0.01 * SR)
    y[-f:] *= np.linspace(1, 0, f)
    loud = y[np.abs(y) > np.abs(y).max() * 0.05]
    y = y * (10 ** (-18 / 20)) / np.sqrt(np.mean(loud ** 2))
    if np.abs(y).max() > 0.89:
        y *= 0.89 / np.abs(y).max()
    y = np.concatenate([np.zeros(int(0.02 * SR)), y, np.zeros(int(0.08 * SR))])
    wav = f'/tmp/_snd_{L}.wav'
    sf.write(wav, y, SR, subtype='PCM_16')
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', wav, '-c:a', 'libvorbis', '-q:a', '5',
                    os.path.join(OUT, f'snd_{L}.ogg')], check=True)
    os.remove(wav)
    print(L, f'{len(y) / SR:.2f}s')
