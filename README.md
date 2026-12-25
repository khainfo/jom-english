# Jom English (MVP)

An offline-first Android app that helps Malay-speaking children aged 6 to 10 learn English
through a daily 10 to 15 minute "adventure". Built from the project's research doc.

## What's in the MVP

- **Up to 3 child profiles** with an avatar, no passwords. Each child is set to the Tunas (6–7), Pucuk (7–8) or Pokok (9–10) band. A Pokok child starts at the first Pokok lesson, with the younger lessons further down the map; younger children reach Pokok after their own lessons.
- **Town map** with four places (Sekolah, Pasar malam, Kampung, Pantai) and eight lessons that unlock in order.
- **The daily session**, with the same six steps every time:
  1. **Listen**: new words with a picture, audio and a Malay gloss. Words shared with Malay (bas, beg, kek) are marked as "almost the same as BM".
  2. **Sound it out**: explicit phonics, with letter *sounds* rather than names, in the order s a t p i n, m d, g o, c k, e u, r h, b f l. The child taps each letter tile, then blends decodable words: the Blend button plays each sound with its letter lit, then the whole word. Letters that make one sound together (sh, ch, th, ee) share one tile and light up together. Tricky words (the, is, are, was) are flagged as sight words. A 🎤 button on the letter and Blend pages records the child saying the word and gives 1 to 5 stars; on Blend, each tile turns green, or orange if that sound was off (see "Rating pronunciation").
  3. **Say it**: the phone's own speech recogniser gives a gentle 1 to 3 star score that rewards being understood, never accent. If the recogniser is missing or fails, the app listens and scores by itself (see "When the phone's recogniser fails"). Children never get zero stars. In Pokok lessons the child says whole sentences, scored by how many of the words were heard.
  4. **Play**: Listen and point, Sound twins (ship/sheep, pen/pan, cap/cab, book/books, three/tree), sentence patterns for plural -s, is/are and a/the, and words due for review.
  5. **Bonus game**: balloon pop or memory cards with the lesson's words, taking turns by lesson. Nobody can lose, it can be skipped, and it does not change the stars or the review queue.
  6. **Read together**: a short local story (Nina, Adam, Mei Ling, Ravi, Tok Wan) read aloud with word highlighting and two picture questions. It ends with a Malay prompt for the parent.
- **Spaced review queue**: missed words come back after 1 day. Correct recalls return after 3, 7 and then 14 days. When words are due, an "Ulang kaji" button appears on the map.
- **Sections**: each part of a lesson has its own colour (background, title and progress). Moving on shows a full-screen overlay in the next colour, where the doll hops to the next icon and the voice says the name. It goes on by itself after about 3 seconds, or at a tap. Going Back only changes the colour. Names and colours are in `ui/SectionIntro.kt`.
- **Praise**: every right answer gets a different line ("Fantastic!", "You got it!") in the voice and in the doll's speech bubble, with a cheerful sound and confetti. No line comes back until the whole list has been used. A miss gets a kind line and the right answer. The lines are in `data/Praise.kt`.
- **Rewards**: stars, a sticker book (each new sticker comes in a gift box to open), 24 accessories for the doll that unlock with stars (the crown comes when she becomes a princess, at 30 words) and can be worn together, one on each spot (`data/Accessories.kt`), and new outfits for her that come with words learned, not with taps. The games can also be played from the map with words from finished lessons. The streak is forgiving: it counts days per week against a target, and it never resets.
- **Parent area** behind a 4-digit PIN that the parent chooses the first time. "Lupa PIN?" lets them choose a new one after passing the phone's own screen lock (fingerprint, pattern or PIN), and five wrong tries mean a 30-second wait. It has a progress view (words learned, sounds mastered, minutes this week, next KSSR topic), the child's Sound it out recordings to play or delete, a weekly tip in Malay with a WhatsApp share button, a daily time cap with a "Jumpa esok!" screen, a voice speed choice (slow by default), a switch for the game sounds, a Malay-helper toggle, a switch per child that opens every lesson in any order, a switch per child for skip buttons (see below), a band setting and profile delete.
- **Skip buttons** (off by default, for a parent checking lessons): an unanswered question shows "Skip ▶" instead of a greyed-out Next, ⏭ goes to the next section, and a tap on a section's icon goes straight to it, without the overlay. A lesson with anything skipped is not recorded: no stars, sticker, review words or active day.
- **Malay helper**: Malay instructions are always shown for Tunas. For Pucuk and Pokok, a "BM" button shows them. It reads them aloud too if the phone has a Malay voice.
- **Privacy**: no ads and no analytics. Progress is stored on the phone, and speech is recognised and rated on the device. Sound it out recordings are kept on the phone for the parent (newest 100 per child, 30 days, outside Android's backup), and a parent can turn that off or delete them. "Say it" keeps no recording. The only network use is downloading the public lesson file and new versions of the app (see below); nothing about the child is sent.
- **App updates from inside the app** (0.19.0+): see "Updating the app" below.
- **Lesson updates over the air** (0.2.0+): see "Updating lessons" below.

## Build

Requirements: JDK 17 or later and the Android SDK (platform 35). The easiest route is to open the folder in Android Studio.

```
./gradlew testDebugUnitTest     # content and learning-logic tests
./gradlew assembleRelease       # app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the debug key so the pilot APK installs directly. Before publishing on Google Play, switch to a real upload key in `app/build.gradle.kts`.

If you push this folder to GitHub, `.github/workflows/build.yml` builds the APK and attaches it to the workflow run.

## Where things are

| Path | What |
|---|---|
| `app/src/main/resources/jom/content.json` | All lessons, words, phonics, sound twins, stories, parent prompts, weekly tips and TTS respellings (the copy bundled in the APK) |
| `data/Content.kt`, `data/Pack.kt` | Loads content.json, the file format, and `ContentCheck` (rejects broken files) |
| `ContentUpdater.kt` | Downloads newer lessons, caches them offline, switches them in between lessons |
| `AppUpdater.kt`, `data/UpdateFile.kt`, `ui/UpdateScreen.kt` | Downloads a newer APK and opens Android's install prompt |
| `data/Model.kt` | Content model (Band → Place → Lesson), with CEFR, KSSR year and trouble-spot tags |
| `data/Progress.kt` | Profile, spaced review, Say-it scoring, stars |
| `data/Play.kt` | Builds the Play round |
| `AppState.kt`, `Store.kt` | Navigation, time tracking, saving to the phone |
| `audio/Speaker.kt` | Recorded clips if bundled, otherwise text-to-speech |
| `audio/Listener.kt` | The phone's own speech recogniser, for Say it, and whether it works |
| `audio/SayCoach.kt`, `audio/SoundJudge.kt`, `data/Rating.kt`, `data/Phones.kt` | Records and rates Sound it out: the microphone, the speech model, the stars, and the sounds of each word |
| `data/Recordings.kt` | The recordings kept for the parent |
| `audio/Sfx.kt` | Short game sounds (`res/raw/fx_*.ogg`, made by `tools/fun-sounds`) |
| `data/Praise.kt`, `data/Games.kt` | Praise lines, and the rounds and cards of the bonus games |
| `ui/Fun.kt` | Confetti, bounces and the feedback bubble |
| `ui/Doll.kt` | The doll who cheers the child on, with an outfit for each stage. Her pictures come from `tools/doll/make_doll.py`; she is our own design, so keep real toy brands out of it |
| `ui/story/` | The moving pictures in Read along: one scene for each story page, drawn in code (see "Moving pictures for stories") |
| `ui/` | Compose screens |

A word with no emoji can use a short text as its picture: the days show the Malay calendar names (`Isn`, `Sel`, ...).

Emoji newer than Android 7 (kite, chair, bucket) come from `res/font/newer_emoji.ttf`, so older phones don't show empty boxes. After adding pictures, run `tools/emoji-font/make_emoji_font.py` and build a new APK. This matters for new joined pictures too (man + pan = cooking): if only some of their parts are in the font, phones draw them as separate pictures.

To add a lesson, add it to `content.json`. `ContentTest` and `ContentCheck` check that blend words only use sounds already taught.

## Moving pictures for stories

Every Read along page has a short animation that acts out its sentence. They are drawn in code (`ui/story`), so they work offline and add very little to the download.

- A scene belongs to a lesson id and the exact words of a page. **If the words are changed over the air, that page shows its emoji (`pic`) instead**, until a new APK has a scene for the new words. `StoryScenesTest` lists any page without one, so change the scene and the lesson together.
- In one story, a person, their clothes and every object must look the same on all pages. Different stories may differ. Take people from `Cast` (`People.kt`) and keep one `copy(...)` for the whole story.
- `scene(text, secs, back) { play }`: `back` is the still background, drawn once. `play` is drawn about 30 times a second from the time `t`; after `secs` the action is over and only small movements go on. The stage is 320 x 200.
- A tap on the picture, or on 🔊, plays it again. If animations are switched off on the phone, the picture shows how the scene looks at `secs`.
- Places are in `Places.kt`, objects in `Things.kt`, animals in `Animals.kt`, rain, sparkles and the like in `Effects.kt`. Add a new lesson's scenes to `Scenes.all`.

## Updating lessons (no reinstall)

The app checks `CONTENT_URL` (in `app/build.gradle.kts`) when it opens or comes back to the front, at most every 30 minutes:

`https://raw.githubusercontent.com/khainfo/jom-english/main/app/src/main/resources/jom/content.json`

That is the same file the APK bundles, so there is only one copy to edit: a change pushed to `main` reaches phones, and the next APK build includes it too.

- It uses the newest good copy it has: the last download, or the bundled copy, whichever has the higher `version`. Offline, it keeps using that.
- A download that fails `ContentCheck` (bad JSON, answer out of range, untaught sounds, duplicate ids, a `schema` newer than the app) is ignored. The parent area shows the reason under "Kemas kini".
- New lessons are switched in on the profile or map screen, never mid-lesson.
- To publish: edit `app/src/main/resources/jom/content.json` on `main` (on github.com, open the file and click the pencil), add 1 to `"version"`, commit. Phones pick it up within about 30 minutes of opening the app (GitHub caches for up to 5 minutes).
- Keep word and lesson `id`s stable: progress and the review queue are stored by id.
- `schema` changes only when the app's code must change to read the file. Unknown fields are ignored, so adding optional fields is safe.
- `"app"` names the newest APK. The home screen shows the app (lesson content) version and the APK version, and compares the installed `versionCode` with this block: it says "APK terkini", or "APK ini sudah lama" with a button that updates it. The parent area has a "Kemas kini app" button too.

## Updating the app

The update button on the home screen asks for the parent PIN, then downloads `apkUrl` into the app's cache with a progress bar and opens Android's own install prompt. The one in the parent area does the same without asking again.

- The first time, Android asks the parent to allow Jom English to install apps. This is a phone setting, and it is asked once.
- The download must be complete, be this app and have the `versionCode` from the `"app"` block, or it is thrown away. Android itself refuses an APK signed with another key.
- If it fails, the page has a "Cuba lagi" button and a link that downloads the APK in the phone's browser instead. Apps before 0.19.0 always use the browser.
- Google Play does not allow apps to update themselves this way: remove this and the `REQUEST_INSTALL_PACKAGES` permission before publishing there.

## Letters that share a sound

`blendWords` are split into one tile per letter. For words with sh, ch, th or ee, use `soundWords` in the lesson's `phonics` and split them by hand: `"sh-i-p"`, `"t-ee-th"`. The first four are shown, instead of `blendWords`.

- Each part is a sound's `letter`, or its `sound` name where the same letters have two sounds: `dh` is the buzzing th, so `"dh-i-s"` shows "this".
- Always fill `blendWords` too, with plain words such as "sit". Apps before 0.6.0 ignore `soundWords` and would split "ship" into four letters.
- The clip for a sound is `res/raw/snd_<name>.ogg`.

## Releasing a new APK

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`.
2. In `content.json`, set `"app"` to the same numbers, point `apkUrl` at `apk/jom-english-<version>.apk` on `main`, and add 1 to `"version"`. `AppStatusTest` fails if the numbers differ.
3. Build with the project's own signing key (the APK from GitHub Actions has a different key and will not install over the old app).
4. Commit the APK in `apk/` (replacing the old one) in the same pull request, so phones are told about it only once it can be downloaded.

## Rating pronunciation

Sound it out uses a small speech model inside the app (`assets/speech`), so it needs no internet and no Google speech service. It compares the recording with the right word and with the same word with one sound swapped or left out. If "tree" fits better than "three", the "th" was off.

- It rates sounds inside a word, not a lone "sss". Tests showed the model can't judge lone sounds, so a letter page asks for the example word ("sun") and judges that letter's sound in it.
- 5 stars: every sound clear. 4: every sound right, but not all clear. 3: one sound off. 2: more off. 1: every sound off, or another word. On a letter page, the rest of the word counts as one sound.
- The stars are an estimate. See `tools/pronunciation/README.md` for the test results, and for what has not been tested (children's voices above all). `SoundResult.OK_MARGIN` sets how strict it is.
- A new blend word needs nothing extra if its sounds are in `Phones.kt`. A new example word for a letter needs its sounds added there; until then its page shows no 🎤.
- The app has the speech library for ARM phones only, so it can't be installed on an x86 emulator that does not run ARM apps.

## When the phone's recogniser fails

Some phones have no working speech recogniser: no English speech pack, no microphone permission for the Google app, or a child's account. It beeps and stops at once. That is never scored as a bad try.

- After such a failure, or two tries in a row with no words, Say it uses the app's own microphone code and speech model (the same as Sound it out) until the app is started again. The error number is in the phone's log under `Listener`.
- The model needs the sounds of every word, in `resources/jom/say_phones.txt`. After adding lesson words or sentences, run `tools/pronunciation/make_say_phones.py` (`PhonesTest` fails if one is missing). A word added over the air that is not in the list gets 2 stars for speaking up.
- The star limits are in `SayItScore.stars(distance, sounds)`.

## KSSR alignment

Checked against KSSR (Semakan 2017) English for Year 1 and Year 2 and its Super Minds 1 textbook: Year 1 uses the Introduction unit to Unit 4, Year 2 uses Units 5 to 9. Each lesson's `kssrYear` in content.json says which year it supports.

| # | Lesson | Year | Super Minds 1 / DSKP theme |
|---|---|---|---|
| 1-2 | School: My school bag, In my classroom | 1 | Unit 1 At school |
| 3-4 | Night market: Yummy food, Shopping with Ayah | 1 | Unit 4 Lunchtime |
| 5 | Kampung: Animals at Tok Wan's house | 1 | Unit 3 Pet show |
| 6 | Kampung: Sun and rain | 2 | World of knowledge (weather) |
| 7-8 | Beach: By the sea, Fun in the sand | 2 | Unit 9 At the beach |
| 9 | Home: My family | 1 | Introduction (Friends); World of self, family and friends |
| 10 | Home: In the kitchen | 1 | Unit 4 Lunchtime |
| 11 | Park: At the park | 1 | Unit 2 Let's play! |
| 12 | Park: Colours | 1 | Introduction (colours) |
| 13-14 | Festivals: Hari Raya, Many festivals | 2 | World of knowledge; Malaysian festivals (no textbook unit) |
| 15-16 | Zoo: Big animals, In the jungle | 2 | Extends Unit 3 Pet show |
| 17 | Town: Going to town | 2 | Extends Unit 2 (car, train, bike) |
| 18 | Town: At the shop | 2 | Unit 7 Get dressed (shoes), shopping language |
| 19 | Sports: My body | 2 | Unit 8 The robot (body parts) |
| 20 | Sports: Sports day | 2 | Unit 5 Free time |
| 21 | Harbour: The fish shop (sh) | 1 | DSKP Year 1 phonemes; food and shopping words |
| 22 | Harbour: Chicken and chips (ch) | 1 | DSKP Year 1 phonemes; extends Unit 4 Lunchtime |
| 23 | Clinic: A bad tooth (th) | 1 | DSKP Year 1 phonemes; body parts |
| 24 | Clinic: Adam needs to sleep (ee) | 1 | DSKP Year 1 phonemes; body and health words |
| 25-26 | Numbers: One to five, Six to ten | 1 | Introduction (numbers) |
| 27-28 | Days of the week: Monday to Friday, Saturday and Sunday | 2 | Unit 5 Free time |
| 29-30 | Rooms: Rooms in my house, My new house | 2 | Unit 6 The old house |
| 31-32 | Clothes: Get dressed, What do you wear? | 2 | Unit 7 Get dressed |

Phonics follows the DSKP Year 1 phoneme order: s a t p, i n m d, g o c k, e u r, h b f l, j v w x, y z qu (steps 1 to 11). Steps 12 to 20 review sounds Malay speakers mix up (short vowels, final t/d, p/b, g/k, s/z, f/v). Steps 21 to 24 teach sh, ch, th (soft as in "thin", buzzing as in "this") and ee. Steps 25 to 32 review single sounds, including pairs that children mix up (b/d, p/f).

Gaps: the DSKP's other Year 1 digraphs (ng, ai igh oa oo, ar or ur ow) are not taught yet. The Blend screen can show them (see "Letters that share a sound"), but each needs a recorded clip in a new APK.

### Pokok: Year 3 and Year 4

One lesson for each textbook unit, in the same order. Phonics steps 33 to 52 practise consonant clusters (hand, stop, frog) and words with sh, ch, th and ee.

| # | Lesson | Unit | Grammar |
|---|---|---|---|
| 33 | My new friend | Y3 U1 Welcome! | have got, can, his/her |
| 34 | Every day | Y3 U2 Every day | present simple, want to be |
| 35 | Right now | Y3 U3 Right now | present continuous |
| 36 | Year in, year out | Y3 U4 Year in, year out | in + month, on + day, weather |
| 37 | Where is it? | Y3 U5 My new house | there is/are, whose, prepositions of place |
| 38 | Food, please! | Y3 U6 Food, please! | some, any, would like |
| 39 | Which way? | Y3 U7 Out and about | instructions, don't, irregular plurals |
| 40 | Where were you yesterday? | Y3 U8 Where were you yesterday? | was, were |
| 41 | On holiday | Y3 U9 On holiday | past simple |
| 42 | The world around us | Y3 U10 The world around us | short comparatives and superlatives |
| 43 | Where are you from? | Y4 U1 Where are you from? | personal questions, present simple |
| 44 | My week | Y4 U2 My week | have to, how often |
| 45 | In the past | Y4 U3 In the past | past simple, irregular verbs |
| 46 | Celebrations | Y4 U4 Celebrations | going to |
| 47 | Eating right | Y4 U5 Eating right | how much/many, a few, a little |
| 48 | Getting around safely | Y4 U6 Getting around | instructions, by bus |
| 49 | Helping out | Y4 U7 Helping out | me, him, her, us, them |
| 50 | Amazing animals | Y4 U8 Amazing animals | comparatives with more |
| 51 | Get active! | Y4 U9 Get active! | superlatives |
| 52 | What's the matter? | Y4 U10 What's the matter? | should, shouldn't |

Sources: the Year 3 units and grammar come from the Ministry's "Primary Year 3 SK Scheme of Work" (Get Smart plus 3). The Year 4 units and grammar were pieced together from search summaries of the Year 4 SK Scheme of Work and teachers' material for Get Smart plus 4, because the document itself could not be opened; check them against the Year 4 book. Words, stories and sentences were written for this app, not copied from the textbooks.

**Where Pokok lessons go**: in the top-level `"pokok"` list of content.json, never in `"places"`. Apps before 0.8.0 ignore `"pokok"`, but a `POKOK` band or a newer trouble spot inside `"places"` would make them reject the whole file, including the notice that a new app is out. `PokokTest` and `ContentCheck` guard this. Each Pokok lesson also has `"sentences"`, one for each word, used in Say it.

### KP2027 (Year 1 from January 2027, Year 2 from 2028)

Checked on 23 December 2026 against the ministry's *Dokumen Kurikulum Bahasa Inggeris Sekolah Kebangsaan Tahun 1* (uploaded 29 November 2026). It sets no topic or word list, so no lesson had to be removed or moved.

| KP2027 Year 1 asks for | In the lessons |
|---|---|
| Level Pre-A1 (A1 Low in Year 2) | Matches: Year 1 lessons are Pre-A1, Year 2 lessons A1 or below |
| Themes: Self, Family and Friends; Stories; Knowledge | Covered. The stories are original ones, not folk tales |
| Topics: health, sea and land life, money, road safety | Covered by the clinic, beach, zoo, shop and town lessons |
| Phonics groups a to g: single letters, ck, ff, ll, ss, zz, qu | All 26 letters taught; the letter pairs ck, ff, ll, ss, zz, qu are not |
| Phonics groups h to j | sh, ch, th, ee taught; ng, ai, igh, oa, oo, ar, or, ur, ow, oi are not |
| Blend and segment CVC and CCVC words | CVC only (no "frog", "stop") |
| Grammar: is/are/am, a/an/the, in/on/under, pronouns, my/his/her/your/their, colours and sizes | Covered, but "am" appears only once |
| Grammar: negatives ("I don't like frogs"), our/its, us/them, shapes, "Why?" | Not covered |
| Greet, thank, apologise, take leave; say name and age | Only "Thank you", "Hello" and age |
| Read signs, prices, menus and invitations; writing | Not covered (the app has no writing) |

## Known limits and next steps

- **Audio**: sounds for all 26 letters and sh, ch, th (two sounds) and ee are bundled clips in `app/src/main/res/raw/` (`snd_a.ogg` to `snd_z.ogg`, `snd_sh.ogg` and so on) from [Phonicademy](https://phonicademy.com), free for use in apps with credit ([licence](https://phonicademy.com/audio-license)); the credit is on the Parent screen. The licence does not allow sharing the sound files on their own, so don't copy them out of this app. `tools/letter-sounds/import_phonicademy.py` makes the clips from their MP3s. 452 single words are bundled too (`w_<word>.ogg`), from Phonicademy's British recordings, made by `tools/letter-sounds/import_words.py`; the app plays one wherever that word is spoken on its own (lesson words, games, Blend, tricky words, tapped story words). Everything else uses the phone's text-to-speech: sentences, praise, instructions, "the" and "a", and words Phonicademy has no good recording of. A lesson word added over the air uses its clip if there is one. The two words of a sound twin always come from the same voice. A sound added later over the air with no clip (for example "ng") falls back to saying the example word twice.
- **Pictures**: they're emoji, so the app needs no image downloads. Some newer emoji (🫘, 🛖, 🪣) may show as boxes on old phones without Google Play services. Swap in WebP illustrations later.
- **Content**: 52 lessons in 26 places and about 250 core words (content version 9), against the MVP target of about 20 units and 400 words. See "KSSR alignment" below.
- **Say it**: on-device recognition quality varies by phone. It keeps no recording; only Sound it out does.
- **Not built yet** (from the doc): download-by-band audio packs, cloud backup or sync beyond Android's own backup and the Sentence builder.
