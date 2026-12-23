# Letter-sound clips

`app/src/main/res/raw/snd_<letter>.ogg` holds one phonics sound per letter,
plus `sh`, `ch`, `ee`, `th` (soft, "thin") and `dh` (the buzzing th of "this"):
the sound, not the letter name (/s/ "sss", not "ess"). The app plays the
clip when a child taps a letter, and on the blending page.

## Current clips: Phonicademy (since 0.3.1)

The clips now come from [Phonicademy](https://phonicademy.com), made for
teaching phonics. Their [licence](https://phonicademy.com/audio-license)
allows use inside apps, including paid ones, with the credit line
"Phonics sounds: Phonicademy (phonicademy.com)" (shown on the Parent
screen). It does not allow sharing the files on their own, training AI on
them, or presenting the voice as a real named person.

`import_phonicademy.py MP3_DIR ../../app/src/main/res/raw` builds the clips
from their MP3s (one per sound on each phonics page of phonicademy.com):
it keeps the first of the three repeats in the stop sounds, trims, and levels
the loudness. To add a few sounds without touching the rest, name them:
`import_phonicademy.py MP3_DIR RAW_DIR sh ch`.

## Word clips: Phonicademy (since 0.10.0)

`w_<word>.ogg` is a single word in Phonicademy's British voice, under the same
licence and credit. `import_words.py MP3_DIR ../../app/src/main/res/raw` builds
them. The MP3s are the "UK" example-word buttons on phonicademy.com; only words
that a page there plays were used. About 200 of the 550 words the lessons teach
have no recording there (such as "teacher" and "banana") and stay with the
phone's voice. The script lists the recordings it rejects as cut short.

Checked by measurement only (length, loudness, cut-off starts and ends). The
licence doesn't allow testing AI models on the files, so they were not run
through speech recognition. A person should listen on a phone.

## Earlier clips: generated (0.3.0)

The rest of this page describes the first set, cut from a text-to-speech
voice. A listening test found 13 of 26 not good enough, so they were
replaced. The scripts stay here in case a sound is needed that Phonicademy
doesn't have.

## Why not just text-to-speech?

Asked for "s", a TTS voice says the letter name "ess"; asked for "sss" it
says "ess ess ess". Asked for a bare phoneme, the neural voice used here
mumbles a vowel whatever the phoneme is. So each sound is cut out of a word
or syllable the voice says well, at exactly the point where the sound is.

## How each sound is made (`make_letter_sounds.py`)

Voice: Kokoro-82M (Apache-2.0), British female voice `bf_emma`, speed 0.85.

| Sounds | Taken from | Then |
|---|---|---|
| a e i o u | the vowel inside "pat", "pet", "pit", "pot", "cut" (voicing onset + 30 ms to the t closure) | stretched to 0.34 s |
| s f | the stressed onset of "ʌˈsʌ", "ʌˈfʌ" (the voiceless stretch) | lengthened to 0.55 s from random grains (no audible loop) |
| m n | the final m of "hum", final n of "sun" | lengthened to 0.5 s, hiss above 5 kHz removed |
| l r | the l of "a lamp", the r of "a ring" | as m, n |
| t k | the stressed onset of "ʌˈtʌ", "ʌˈkʌ": burst and breath, stopping before the vowel | no "uh" |
| p | the released p at the end of "up" (the medial one is too faint) | 60 ms |
| b d g j | the stressed onset of "ʌˈbʌ" etc.: burst plus the first 50 ms of the vowel | a short "b", since a voiced stop needs a vowel to be heard |
| q | "ʌˈkwʌ": the kw plus 30 ms of vowel | taught as "qu" /kw/ |
| w y | the glide in "ʌˈwʌ", "ʌˈjʌ" plus 40 ms of vowel | a held w turns into "oo", so it stays short |
| x | /ks/ at the end of "ox" | |
| v z | the voice's own frication from "ʌˈvʌ", "ʌˈzʌ", which it says almost voiceless, plus a voice bar (the m murmur below 400 Hz) with the noise pulsed at the voice's pitch | a buzzing "vvv", "zzz" |
| h | breath shaped by the "u" vowel of "cut" (h is a whispered vowel) | 0.28 s |
| c | same clip as k | |

All clips are normalised in loudness, faded in and out, and start after
20 ms of silence so taps feel immediate.

## How they are checked (`check_letter_sounds.py`)

Run on the final `.ogg` files. Its limits were tuned on the generated
voice, so some of them flag the Phonicademy clips without a real problem. It checks: voiceless sounds don't buzz and
voiced ones do (z isn't heard as s); held sounds last at least 0.4 s and
stops are short but audible; s has its hiss peak above 4.5 kHz (sh would be
near 3 kHz); m n l r w keep their energy below 1 kHz; stop bursts match
their place (t d high, k g a compact mid peak, p b lower); and the five
short vowels are steady (letter names such as "ay", "eye", "oh" glide, and
glide 500 to 1200 Hz in the same voice) and in the right front-to-back order.

These checks can't tell whether a clip *sounds* natural. A person should
listen to all 26 once, ideally a phonics teacher.

## Regenerating

```
pip install kokoro-onnx soundfile librosa scipy praat-parselmouth
mkdir -p models && cd models
curl -LO https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/kokoro-v1.0.onnx
curl -LO https://github.com/thewh1teagle/kokoro-onnx/releases/download/model-files-v1.0/voices-v1.0.bin
cd ..
python3 make_letter_sounds.py models /tmp/letter-sounds
for f in /tmp/letter-sounds/?.wav; do
  ffmpeg -y -i "$f" -ac 1 -ar 22050 -c:a libvorbis -q:a 5 "../../app/src/main/res/raw/snd_$(basename "$f" .wav).ogg"
done
python3 check_letter_sounds.py ../../app/src/main/res/raw
```

The voice is deterministic, so this reproduces the same clips.
