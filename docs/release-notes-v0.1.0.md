# Null v0.1.0 - Phase 1, the shell

An Android launcher that replaces the home screen with one command bar. No app drawer, no icon grid, no feed.

## Install

Pick the APK that matches your phone and sideload it:

- `app-arm64-v8a-release.apk` - almost every phone made since 2017
- `app-armeabi-v7a-release.apk` - older 32-bit phones
- `app-x86_64-release.apk` - emulators and x86 tablets
- `app-universal-release.apk` - all of the above in one file, if you are unsure

`adb install -r <file>.apk`, or open the file on the phone and allow install from that source. To make Null the home screen, press Home after installing and pick Null. It also stays in the app drawer so you can try it without switching.

## What it does

- Replaces the home screen with a single screen: clock and battery, an agent pill, a card stack and a command bar.
- Handles fast commands on-device in milliseconds: `open spotify`, `directions to Indiranagar`, `play lofi beats on spotify`, `search kotlin flows`, or just a domain.
- Routes everything else to a model, and renders the answer as one card: a summary, a comparison, or an action that waits for your tap before it runs.
- Keeps a local history of what you asked and what it showed you.

## What it does not do yet

- **No voice input.** The command bar shows where it will live. Voice with barge-in is Phase 3.
- **No accessibility automation.** It cannot drive other apps' screens yet, so it cannot book a cab or place an order for you. That is Phase 2.
- **No payment or password gate.** Nothing is automated in other apps at all yet, so there is nothing to gate.
- **No model key in this build.** This APK ships without any API key, so it runs on the on-device provider: fast paths work, and anything else tells you plainly that it has no model instead of guessing. To use Gemini or OpenAI, build from source with `GEMINI_API_KEY` or `OPENAI_API_KEY` in `local.properties`.

## Notes

- `minSdk` 26, `targetSdk` 35. Tested on an API 34 emulator.
- Signed with a project release key. Keep installing over this build with APKs from this repository; a different key cannot update it.
