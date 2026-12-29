# Vocal Practice

An Android app for daily singing warm-ups. Six exercises, each moving up and down through the keys
with a piano, and a display that shows how close your voice is to each note.

<p>
  <img src="docs/screenshot.png" alt="Home screen with the six warm-up exercises" width="300">
  <img src="docs/practice.png" alt="Practice screen: the notes of the exercise with the sung pitch traced over them" width="300">
</p>

Each exercise starts by playing one run of the pattern from a real lesson, then your turn begins.
"Skip demo" goes straight to practice. "Hear my lesson" plays more runs of the same exercise.

## Install

Download `vocal-practice.apk` from the
[latest release](https://github.com/soichih/vocal-practice/releases/latest) and open it on an
Android phone (6.0 or later). It needs no account and no internet access. The microphone is optional
and the sound stays on the phone.

Version 6.1 is signed with a new key. If you have an earlier version, uninstall it first. That
erases its practice history and settings.

## Privacy

The app keeps everything on the phone. It has no account, no analytics and no network access, and
the microphone is only used for the live pitch display. Nothing is recorded or sent anywhere.
Practice history and settings stay in the app's own storage.

## How it works

The app is one web page, `assets/index.html`, in a small Android shell. It has no dependencies.
To try it in a browser:

    cd assets && python3 -m http.server

- `assets/index.html` - the whole app: exercises, player, pitch tracking, tone display
- `assets/demo1-6.mp3` - one run of each pattern, played before the exercise
- `assets/lesson1-6.mp3` - more runs, with the talking cut out
- `assets/p33-p87.mp3` - piano notes, every third semitone
- `android/base/` - the compiled Android shell (manifest, code, icon)
- `android/MainActivity.java` - readable source of that code, recovered from the compiled app
- `build.sh` - packs and signs the app

## Build

Needs `python3`, `zipalign`, `apksigner` and a signing key:

    KEYSTORE=key.p12 KEYSTORE_PASS_FILE=pass ./build.sh

The key and its password file stay out of git (see `.gitignore`). Android only updates an
installed app when it is signed with the same key, so keep a backup of it.

## License

MIT, see [LICENSE](LICENSE). That covers the code and the audio, including the lesson clips, which
are from my own recording.
