"""Acoustic checks on the letter-sound clips. Can't replace a human ear, but
catches the mistakes that matter most: a letter NAME instead of a sound
("ess", "ay"), a voiced sound coming out voiceless (z heard as s), "sh" for
s, the wrong place of a stop (t vs k vs p), or a clip too short to hear.

usage: python3 check_letter_sounds.py app/src/main/res/raw
"""
import sys, numpy as np, soundfile as sf, parselmouth

D = sys.argv[1]
fails = []

def load(L):
    y, sr = sf.read(f'{D}/snd_{L}.ogg')
    y = y if y.ndim == 1 else y.mean(1)
    e = np.abs(y) > np.abs(y).max() * 0.05
    i = np.where(e)[0]
    return y[i[0]:i[-1] + 1], sr

def voiced_share(y, sr):
    pad = np.concatenate([y, np.zeros(int(0.1 * sr))])
    p = parselmouth.Sound(pad, sr).to_pitch(time_step=0.005)
    f, t = p.selected_array['frequency'], p.xs()
    f = f[t < len(y) / sr]
    return float(np.mean(f > 0)) if len(f) else 0.0

def spectrum(y, sr):
    S = np.abs(np.fft.rfft(y * np.hanning(len(y)))) ** 2
    f = np.fft.rfftfreq(len(y), 1 / sr)
    sm = np.convolve(S, np.ones(50) / 50, 'same')
    return dict(centroid=(S * f).sum() / S.sum(), above4k=S[f > 4000].sum() / S.sum(),
                below1k=S[f < 1000].sum() / S.sum(), peak=f[np.argmax(sm * (f > 1000))])

def f2_track(y, sr):
    s = parselmouth.Sound(y, sr)
    fo = s.to_formant_burg(time_step=0.005, max_number_of_formants=5, maximum_formant=5500)
    pts = np.linspace(0.15, 0.85, 5) * s.duration
    return [np.nanmedian([fo.get_value_at_time(2, q + d) for d in (-0.01, -0.005, 0, 0.005, 0.01)]) for q in pts]

def check(L, ok, what):
    print(f"  {'ok  ' if ok else 'FAIL'} {L}: {what}")
    if not ok: fails.append(f'{L}: {what}')

print('Voicing (a voiceless sound must not buzz; a voiced one must)')
for L in 'sfhtpkcx':
    y, sr = load(L); v = voiced_share(y, sr); check(L, v < 0.15, f'voiceless, voiced {v:.0%} of the clip')
for L in 'mnlrvzwyaeiou':
    y, sr = load(L); v = voiced_share(y, sr); check(L, v > 0.8, f'voiced, voiced {v:.0%} of the clip')
for L in 'bdgj':
    y, sr = load(L); v = voiced_share(y, sr); check(L, v > 0.4, f'voiced stop, voiced {v:.0%} of the clip')

print('Length (held sounds are held, stops are short)')
for L in 'sfmnlrvz':
    y, sr = load(L); d = len(y) / sr; check(L, d >= 0.4, f'held for {d:.2f}s')
for L in 'tpkcbdgx':
    y, sr = load(L); d = len(y) / sr; check(L, 0.03 <= d <= 0.2, f'{d * 1000:.0f} ms (audible, but short)')

print('Fricative spectrum')
y, sr = load('s'); sp = spectrum(y, sr)
check('s', sp['peak'] > 4500 and sp['above4k'] > 0.8, f"hiss peak {sp['peak']:.0f} Hz, {sp['above4k']:.0%} above 4 kHz (sh would peak near 2.5-3.5 kHz)")
y, sr = load('z'); sp = spectrum(y, sr)
check('z', sp['peak'] > 4500 and sp['below1k'] > 0.25, f"hiss peak {sp['peak']:.0f} Hz with {sp['below1k']:.0%} of energy in the voice bar")
for L in 'mnlrw':
    y, sr = load(L); sp = spectrum(y, sr); check(L, sp['below1k'] > 0.85, f"{sp['below1k']:.0%} of energy below 1 kHz")

print('Stop bursts (place of the tongue or lips)')
b = {L: spectrum(load(L)[0][:int(0.02 * load(L)[1])], load(L)[1]) for L in 'tpkbdg'}
for L in 'td': check(L, b[L]['centroid'] > 4500, f"alveolar burst is high, centroid {b[L]['centroid']:.0f} Hz")
for L in 'kg': check(L, 1200 < b[L]['peak'] < 3200, f"velar burst has a compact mid peak, {b[L]['peak']:.0f} Hz")
for L in 'pb': check(L, b[L]['centroid'] < b['t' if L == 'p' else 'd']['centroid'], f"labial burst lower than {'t' if L == 'p' else 'd'}, centroid {b[L]['centroid']:.0f} Hz")

print('Short vowels (a steady vowel; letter names like "ay", "eye", "oh" glide)')
f2 = {}
for L in 'aeiou':
    y, sr = load(L); t = f2_track(y, sr); f2[L] = np.median(t); r = max(t) - min(t)
    check(L, r < 250, f'F2 moves {r:.0f} Hz across the clip (letter names move 500-1200 Hz)')
order = sorted('aeiou', key=lambda L: -f2[L])
check('vowels', order == list('ieauo'), 'front-to-back order i, e, a, u, o by F2: ' + ' > '.join(f'{L} {f2[L]:.0f}' for L in order))

print()
print('All checks passed' if not fails else f'{len(fails)} check(s) failed')
sys.exit(1 if fails else 0)
