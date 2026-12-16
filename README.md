# Null

An Android launcher that replaces the home screen with a single command bar. No app drawer, no icon grid, no feed: you unlock the phone, say or type what you want, and Null answers with one generative UI card or runs the action directly.

This repository is **Phase 1: The Shell**.

<p align="center">
  <img src="docs/branding/null-logo.jpg" alt="Null" width="320">
</p>

## Screens

<p align="center">
  <img src="docs/screenshots/home.png" alt="The Null shell: status strip, mark and command bar" width="290">
  <img src="docs/screenshots/card.png" alt="A SummaryCard answering a command" width="290">
</p>

Left, the empty shell: clock and battery, the active agent pill (`on-device` when no model key is set), the mark, the command bar. Right, one command answered: `what can you do` produced a `SummaryCard` from the on-device provider, rendered in the card stack with the command kept as a label above it.

Both are captures from the debug APK on a Pixel-class API 34 emulator by `.github/workflows/screenshots.yml`, not mockups.

## What Phase 1 does

- **Launcher.** The app declares `CATEGORY_HOME`, so Android can set it as the default home screen. One screen: status strip, card stack, command bar.
- **Fast paths first.** "open spotify", "directions to Indiranagar", "play lofi beats on spotify", "search kotlin flows", or a bare domain are resolved on-device in milliseconds and handed to the app that owns them. No model round trip.
- **Intent router.** Anything a fast path cannot answer goes to a model behind a provider abstraction, which must reply with a card that matches a strict JSON schema. A card the shell cannot render is dropped rather than displayed.
- **Three generative UI cards.** `SummaryCard`, `ComparisonCard`, `ActionConfirmCard`, rendered natively in Compose from that schema.
- **Deep-link execution.** Links are validated by scheme before anything opens, then routed to the owning app with a browser fallback.
- **History.** Every command and its card is stored locally in Room. Nothing leaves the device except the prompt you typed, and only when a model is configured.

Voice input, the accessibility automation engine, the floating overlay and the payment safety gate are Phase 2 and Phase 3. The command bar shows where voice will live; it does not pretend to listen yet.

## Modules

| Module | Responsibility |
| --- | --- |
| `:app` | Application, `@HiltAndroidApp`, launcher activity (`CATEGORY_HOME`), DI wiring, build-time key plumbing. |
| `:ui-shell` | Compose launcher screen, MVI view model, status strip, command bar, card renderers. |
| `:agent-core` | `IntentRouter`, `FastPathMatcher`, `DeepLinkCatalog`, `DeepLinkPolicy`, the `AgentProvider` abstraction (Gemini, OpenAI, on-device) and the card JSON contract. |
| `:core:model` | Pure Kotlin domain: the `GenUiCard` sealed hierarchy, `PendingAction`, turn records, repository interfaces. |
| `:core:designsystem` | `NullTheme`: colour, type, spacing and radius tokens plus shared atoms. Screens use tokens, never raw colours. |
| `:core:data` | Room (turn history), DataStore (provider choice), and the Android intent executor behind `LinkExecutor`. |

Dependencies point one way: `app → ui-shell / agent-core / core:data`, `ui-shell → design / model / agent-core`, `core:data → model / agent-core`, `agent-core → model`. The intent layer has no Compose dependency, which is what lets Phase 2's automation engine slot in behind the same router.

## Build and run

```bash
git clone git@github.com:vedant48/null-launcher.git
cd null-launcher
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds also accept a command on the launch intent, so tooling and the screenshot workflow can drive the shell without typing:

```bash
adb shell "am start -n com.vedant.nullapp/.MainActivity --es com.vedant.nullapp.extra.COMMAND 'what can you do'"
```

Release builds ignore that extra.

Requires JDK 17 and Android SDK 35. `minSdk` is 26, `targetSdk` is 35.

To use Null as the home screen: install it, press Home, and pick Null. It is also listed in the app drawer so you can open it without changing your launcher.

CI (`.github/workflows/android.yml`) runs the unit tests and assembles the debug APK on every pull request.

## Model keys

No key is committed and none is baked into source. Provide one of:

```properties
# local.properties (git-ignored)
GEMINI_API_KEY=...
OPENAI_API_KEY=...
```

or export the same variables before building. They reach the app through `BuildConfig` in `app/build.gradle.kts`.

With no key, Null still works: fast paths run, and everything else is answered by the on-device provider, which says plainly that it has no model rather than inventing an answer. The active provider is shown in the status strip.

Optional overrides: `GEMINI_MODEL` (default `gemini-2.0-flash`), `OPENAI_MODEL` (default `gpt-4o-mini`).

## Release signing

Release APKs are signed with a project keystore that is **not** in this repository. It lives in two places: the GitHub Actions secrets below, and a base64 backup in the owner's vault. Keep it. Android will not install an update signed with a different key, so losing it means a fresh install with a new package identity for every user.

Repository secrets used by `.github/workflows/release.yml`:

| Secret | What it is |
| --- | --- |
| `NULL_KEYSTORE_BASE64` | The keystore file, base64-encoded |
| `NULL_STORE_PASSWORD` | Keystore password |
| `NULL_KEY_ALIAS` | Key alias inside the keystore |
| `NULL_KEY_PASS` | Password for that key |

The build reads them as environment variables (`NULL_KEYSTORE_PATH`, `NULL_KEYSTORE_PASSWORD`, `NULL_KEY_ALIAS`, `NULL_KEY_PASSWORD`); the workflow maps the two password secrets onto the last two. With no keystore present, `assembleRelease` produces an unsigned APK and nothing else changes, so a local build never needs the key.

The keystore is PKCS12, so the key password must equal the store password; `NULL_KEY_PASS` exists but is not used by the workflow.

A tag pushed with a deploy key does not start a workflow in this repository, so a release is started by hand: Actions -> Release -> Run workflow, with the tag in its input. That builds one APK per ABI plus a universal APK, generates `update.json` with the version code and each APK's SHA-256, and attaches all five files to the release.

Because the updater in the app installs over this build, a changed keystore breaks updates for everyone who installed from here. Keep it.

## Safety rules in code

- `DeepLinkPolicy` allows only `https`, `http`, `upi`, `tel`, `mailto`, `sms`, `geo`, `market`, and rejects `javascript:`, `file:`, `content:`, `intent:`, `data:`, `blob:`, `about:`. A `upi:` link must carry a payee address.
- Model output cannot invent a new card type: `GenUiCardSerializer` only knows the three cards, so anything else fails to parse.
- Anything irreversible comes back as an `ActionConfirmCard` and waits for a tap. `IntentRouter` never executes a model-proposed action on its own when its risk is `HIGH`.
- Package visibility is declared with `<queries>` rather than `QUERY_ALL_PACKAGES`.

## Tests

```bash
./gradlew :agent-core:testDebugUnitTest
```

Covers the fast-path grammar, the link policy (including the schemes it must refuse), and the card parser (valid, fenced, bare and malformed model output).

## Roadmap

- **Phase 1 (this repository):** launcher shell, command bar, router, three cards, deep links.
- **Phase 2:** `AccessibilityService` UI-tree dumper, gesture executor, floating overlay kill switch, human-in-the-loop gate for payments, passwords and OTP screens.
- **Phase 3:** full-duplex voice with barge-in, optional Shizuku virtual display execution.
