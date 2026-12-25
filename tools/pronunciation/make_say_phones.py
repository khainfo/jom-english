"""Writes the speech sounds of every word the app asks for in "Say it".

usage: python3 make_say_phones.py cmudict.dict     (run again after adding lesson words or sentences)
dictionary: https://raw.githubusercontent.com/cmusphinx/cmudict/master/cmudict.dict
writes app/src/main/resources/jom/say_phones.txt: word, tab, sounds in ARPABET. "T|TH" means either is right.

"Say it" rewards being understood, never accent, so sounds that Malay speakers
often swap without being misunderstood (th/t, th/d, final s/z, v/w) both count.
"""
import json, re, sys
from pathlib import Path

RES = Path(__file__).resolve().parents[2] / 'app/src/main/resources/jom'
VOWELS = set('AA AE AH AO EH IH IY UH UW ER EY OW AY AW OY'.split())
# Not in the dictionary, or said another way here.
OWN = {
    'ayah': 'AA Y AH', 'chilli': 'CH IH L IY', 'headscarf': 'HH EH D S K AA R F', 'toothache': 'T UW TH EY K',
    'a': 'AH|EY', 'the': 'D|DH AH|IY', 'and': 'AH|AE N D', 'to': 'T UW|AH', 'orangutan': 'AO|AA R AE|AH NG UW T AE|AA N',
    'chocolate': 'CH AA|AO K L AH|IH T', 'wednesday': 'W EH N Z D EY|IY',
}
# The usual sound goes last: the model takes the last consonant as what was just said.
EITHER = {'AA': 'AA|AO', 'AO': 'AO|AA', 'TH': 'T|TH', 'DH': 'D|DH', 'V': 'W|V', 'ZH': 'JH|SH', 'ER': 'ER|AH'}


def targets(node):
    """The sentences of a lesson, or its words if it has none."""
    if isinstance(node, list):
        for v in node: yield from targets(v)
    elif isinstance(node, dict):
        if 'words' in node and 'phonics' in node:
            if node.get('sentences'): yield from (s['text'] for s in node['sentences'])
            else: yield from (w['en'] for w in node['words'])
        else:
            for v in node.values(): yield from targets(v)


def sounds(cmu):
    out = [re.sub(r'\d', '', p) for p in cmu]
    stressed = [p.endswith(('1', '2')) for p in cmu]
    for i, p in enumerate(out):
        if p == 'AH' and not stressed[i]: out[i] = 'AH|IH'
        elif p == 'IH' and not stressed[i]: out[i] = 'IH|AH'
        elif p == 'Z' and i == len(out) - 1: out[i] = 'S|Z'
        else: out[i] = EITHER.get(p, p)
    return ' '.join(out)


def main():
    cmu = {}
    for line in open(sys.argv[1], encoding='utf-8'):
        word, *phones = line.split('#')[0].split()
        cmu.setdefault(word, phones)
    content = json.loads((RES / 'content.json').read_text(encoding='utf-8'))
    # Split the same way as SayPhones in Phones.kt.
    words = sorted({w for t in targets(content) for w in re.findall(r"[a-z']+", t.lower())})
    missing = [w for w in words if w not in cmu and w not in OWN]
    if missing: sys.exit(f'Add these to OWN: {missing}')
    lines = [f'{w}\t{OWN.get(w) or sounds(cmu[w])}' for w in words]
    head = ['# Made by tools/pronunciation/make_say_phones.py from the CMU Pronouncing Dictionary.',
            '# Copyright (C) 1993-2015 Carnegie Mellon University. All rights reserved. Licence: tools/pronunciation/CMUDICT-LICENSE']
    (RES / 'say_phones.txt').write_text('\n'.join(head + lines) + '\n', encoding='utf-8')
    print(len(lines), 'words')


if __name__ == '__main__':
    main()
