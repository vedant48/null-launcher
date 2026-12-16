# Null v0.1.2

Small release, two real fixes.

## The updater no longer asks GitHub on every unlock

Null is a launcher, so it starts many times a day. The update check now runs at most once every six hours, and a fresh install checks immediately. Nothing about the install flow changed: you still tap the row, still see the confirm card, still approve the system installer.

## "open something" that is not installed says so

Before, a command like `open zomato` with no such app installed fell through to the model, which could answer with something invented. Now Null says plainly that it checked your installed apps and did not find it, and asks for the exact name or what you want instead.

## Install

Same four APKs as before: arm64-v8a, armeabi-v7a, x86_64, and a universal build. If you already have Null installed, the update row in the app will offer this build; installing over it keeps your history.

`update.json` carries versionCode 3 and the SHA-256 of each APK, so the app verifies what it downloads before handing it to the installer.
