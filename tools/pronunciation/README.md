# The speech model that rates pronunciation

`app/src/main/assets/speech` holds `sherpa-onnx-kws-zipformer-zh-en-3M-2025-12-20` from the
[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) project (epoch 13, chunk 16, left 64; int8 encoder and
joiner). It knows English speech sounds (ARPABET), which is what makes rating single sounds in a word possible.
`tokens.txt` is cut to the English tokens. Download:

    https://github.com/k2-fsa/sherpa-onnx/releases/download/kws-models/sherpa-onnx-kws-zipformer-zh-en-3M-2025-12-20.tar.bz2

**Licence: check before selling the app or putting it on Google Play.** The project's code is Apache-2.0, but the
download has no licence file of its own, and what it was trained on was not confirmed.

## How well it does (24 December 2026)

Measured with the Python version of the scoring (`tools/pronunciation/score.py`), with the pass mark between -2 and -3 (the app uses -2.5):

| Test | Right word passes | Wrong word caught |
|---|---|---|
| Lesson words in two computer voices, one raised in pitch; wrong words differ by one sound | 85 to 92% of 366 | 89 to 95% of 262 |
| Real people, everyday recordings (Speech Commands), 12 words | 85 to 93% of 300 | 64 to 80% of 300 |

The hardest pair for Malay speakers there, three and tree, was told apart in about 9 of 10 recordings.
Most misses were short vowels (bag/bug, pin/pen) and very soft last sounds.

**Not tested**: children's voices, Malaysian accents, and a phone's own microphone. Raising adult voices by a quarter
cut the pass rate by several points, so a lowered copy is also scored, which won back about half. Tune
`SoundResult.OK_MARGIN` once real recordings of children have been heard.

A Gaussian model (PocketSphinx) was tried first and could not tell even different words apart in this set-up.

## Say it, when the phone's own recogniser fails (25 December 2026)

Scored on the distance alone: how much better the model's best guess fits than the right word. Measured on 70 words and
30 sentences from the lessons, in two computer voices (one raised in pitch), against another word or sentence of about the same length:

| | Right one: median, 95th percentile | Wrong one: 5th percentile, median |
|---|---|---|
| Words | 0.0, 6.9 | 11.1, 22.3 |
| Sentences | 0.0, 2.8 | 61.6, 84.4 |

3 stars up to 5 (or 1 for each sound), 2 stars up to 13 (or 3 for each sound). Not tested with children's voices.

`say_phones.txt` comes from the CMU Pronouncing Dictionary (licence in `CMUDICT-LICENSE`).

## Test clips

`app/src/test/resources/speech/*.wav` are from Speech Commands v0.02 (Pete Warden, Google), CC BY 4.0, unchanged.
Don't use the Phonicademy clips to test the model: their licence does not allow it.
