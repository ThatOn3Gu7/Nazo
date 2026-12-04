<p align="center">
  <img src="assets/logo.png" width="120" alt="Nazo logo"/>
</p>

<h1 align="center">Nazo</h1>

<p align="center">
  An offline-first anime quiz and learning game for Android.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Platform: Android"/>
  <img src="https://img.shields.io/badge/language-Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Language: Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="UI: Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Material%203-themed-FF4081" alt="Material 3 themed"/>
  <img src="https://img.shields.io/badge/minSdk-26-34A853" alt="Minimum SDK 26"/>
  <img src="https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white" alt="CI: GitHub Actions"/>
  <img src="https://img.shields.io/github/v/release/ThatOn3Gu7/Nazo" alt="Latest GitHub release"/>
</p>

## What is Nazo?

**Nazo** (謎, “mystery”) is a private, highly customizable anime knowledge and
learning game for Android. It combines nine distinct play modes, a reproducible
Daily Ladder, curated offline packs, adaptive practice, explainable topic
mastery, collectible progression, and optional AI-generated questions from a
provider the player chooses.

Most question modes can use the packaged local bank with no connection. Fresh
AI decks are available through Google Gemini, OpenRouter, or OpenCode Zen;
Guessing Game needs an online provider for its generated target and image path.
Nazo has no account requirement and no ads, and gameplay data stays on the
device unless the player explicitly exports a backup or shares a result.

## Screenshots

| Home | Play Library |
|:---:|:---:|
| <img src="assets/screenshots/Home.png" width="180" alt="Focused Nazo Home screen"/> | <img src="assets/screenshots/PlayLibrary.png" width="180" alt="Curated packs and saved setups in Play Library"/> |

| Quiz | Guessing Game |
|:---:|:---:|
| <img src="assets/screenshots/Quiz.png" width="180" alt="Active quiz screen"/> | <img src="assets/screenshots/Guessing.png" width="180" alt="Guessing Game screen"/> |

| Results | Review |
|:---:|:---:|
| <img src="assets/screenshots/Results.png" width="180" alt="Quiz results and rewards"/> | <img src="assets/screenshots/Review.png" width="180" alt="Answer review screen"/> |

| Progression & Insights | Topic Mastery Map |
|:---:|:---:|
| <img src="assets/screenshots/Stats.png" width="180" alt="Progression and insights screen"/> | <img src="assets/screenshots/TopicMasteryMap.png" width="180" alt="Topic Mastery Map screen"/> |

| Weekly Recap | Profile |
|:---:|:---:|
| <img src="assets/screenshots/WeeklyRecap.png" width="180" alt="Weekly Learning Recap screen"/> | <img src="assets/screenshots/Profile.png" width="180" alt="Profile and equipped title"/> |

| Appearance | AI Providers |
|:---:|:---:|
| <img src="assets/screenshots/Appearance.png" width="180" alt="Appearance and palette settings"/> | <img src="assets/screenshots/Provider.png" width="180" alt="AI provider settings"/> |

<p align="center">
  <strong>Backup &amp; Restore</strong><br/>
  <img src="assets/screenshots/Backup.png" width="180" alt="Backup and restore screen"/>
</p>


## Play modes

Nazo exposes one setup flow for nine play experiences, with clear capability
rules for local, online, and provider-backed launches.

- **Quiz** — choose a topic, length, and Easy, Medium, Hard, Otaku Master, or
  Adaptive difficulty. Timers, hints, explanations, Boss finales, mistake
  practice, and full answer review carry the run from setup to Results.
- **Category Climb** — move through four visible tiers, from broad facts to
  specialist knowledge in one theme.
- **Reverse Quiz** — see the answer first, then identify the question it solves.
- **Guessing Game** — identify an anime character or subject while an image
  gradually unblurs or depixelates; Easy/Medium use choices and harder tiers use
  fuzzy autocomplete.
- **Survival** — protect three lives through an endless stream of questions,
  with local fallback when AI is unavailable.
- **Sudden Death** — one mistake ends the run; hints are disabled and correct
  answers earn double answer XP.
- **Confidence** — answer, rate how sure you were, then reveal correctness so
  mastery can distinguish knowledge, uncertainty, lucky clears, and firmly held
  misconceptions.
- **Blitz** — answer as many questions as possible on one global 60-second
  clock. It is always local and auto-advances after every answer.
- **Versus** — pass one phone between two players, keep Player 1’s score secret,
  and compare both attempts on the same reshuffled questions.

### Daily, packs, and focused practice

- **Daily Ladder** — one five-question Warm-up → Climb → Summit set per local
  date, available offline. A versioned challenge code identifies the exact
  reproducible question and option order for fair comparison and debugging.
- **Play Library** — a dedicated home for four shipped, quality-reviewed
  Challenge Packs and up to eight reusable saved setups across supported modes.
- **Practice Your Misses** — wrong answers build a private offline practice deck;
  getting one right later graduates it.
- **Instant mistake rematch** — Results can immediately replay only the questions
  missed in the run that just ended.
- **Friendly Rival** — race a saved local score-and-time ghost without accounts,
  servers, or live multiplayer.

## Learning and progression

- **Topic Mastery Map** turns durable accuracy, recent recall, repetition, and
  Confidence evidence into Strong, Improving, Building, and Needs practice
  signals, with Bronze, Silver, and Gold crowns.
- **Weekly Learning Recap** summarizes seven days of private on-device activity,
  compares the previous week, highlights topic movement, and offers one useful
  Adaptive next step without guilt language.
- **Personalized Home focus** prioritizes Daily, streak goals, mistakes, weak or
  returning topics, and other useful next actions.
- **Flexible routines** support Daily, any three days per week, or Weekend goals;
  earned streak protection can cover a missed daily without spending money.
- **Progression and records** include XP levels, unlockable profile titles,
  achievement progress, quiz/Guessing/Survival/Sudden Death/Blitz records, and a
  personal-best timeline. A privacy-safe 4:5 collection card can share level,
  badges, crowns, mastery, bests, and weekly activity without profile or answer
  content.
- **Quality-controlled generation** rejects malformed, ambiguous, duplicate, or
  giveaway AI questions before cache or play. Cache freshness, model identity,
  recent history, and offline fallback are explicit rather than accidental.

## Personalization and accessibility

- Whole-app light, dark, and system themes with 15 built-in accent palettes,
  plus an experimental contrast-checked studio for separate custom light and
  dark color recipes.
- Static and animated profile covers, GIF/video avatars, built-in gradient
  artwork, image cropping, and optional launcher icons.
- Configurable celebration, ambient background, sparkle, Guessing reveal, sound,
  and haptic styles.
- **Accessibility Studio** centralizes text scale, high contrast, reduced motion,
  timer assistance, haptics, and sound behavior.
- Shared large-screen gameplay framing, landscape two-pane play, predictive-back
  destination cues, and motion-free settled states when Android’s Remove
  animations preference is enabled.
- Searchable Settings with practical aliases and direct spotlight navigation to
  the matching control.

## Privacy, offline use, and recovery

- No Nazo account is required. Statistics, mastery, records, active sessions,
  caches, and preferences are local app data.
- All modes except Guessing Game have a packaged local path; explicit Offline
  mode prevents provider calls.
- API keys use Android secure storage and are intentionally excluded from backup.
- Manual and scheduled JSON backups cover portable player data while excluding
  active sessions, caches, crash reports, and device-bound secrets.
- Active Quiz, Daily, Survival, Sudden Death, Confidence, Blitz, Versus handoff,
  and Guessing sessions recover after Android process death. Shared timer and
  completion state machines prevent resumed clocks or rewards from firing twice.
- Unexpected uncaught errors open an isolated, report-first Recovery Mode. Its
  credential-redacted report remains local unless the player explicitly copies
  or shares it; nothing is uploaded automatically.
- **About → Performance budget** reports process-local startup, frame smoothness,
  image memory, foreground battery context, and reduced-motion compliance. It
  sends no telemetry, stays outside backup, and never attributes whole-device
  battery change solely to Nazo.

## Updates and builds

Stable releases are published on the repository’s
[GitHub Releases](https://github.com/ThatOn3Gu7/Nazo/releases) page. Nazo can
check that channel on a player-selected schedule, show the curated handwritten
changelog, download an APK with visible progress, verify it, and hand it to
Android’s system installer. Each GitHub release keeps that player-facing summary
first and places every raw commit since the previous official release inside an
optional collapsed disclosure at the bottom.

Successful branch builds also publish bounded signed tester snapshots. The
in-app **About → Workflow Builds** browser identifies the exact commit and run,
checks package identity, signing certificate, and version compatibility, then
uses the same installer path.

## How the app is organized

1. **Launch routing** — every Home mode declares whether it uses the built-in
   bank, requires AI while online, prefers AI with local fallback, or is always
   local. One launch coordinator owns local preparation, cache checks, provider
   generation, retry, alternate-model fallback, cancellation, and stale-result
   rejection.
2. **Question gameplay** — Quiz-family modes share `ActiveQuizScreen`, the
   gameplay header/frame, answer choreography, progression gates, and one timer
   lifecycle while retaining mode-specific scoring and end rules.
3. **Guessing gameplay** — `modes/guessing_game` owns target generation, safe
   image-source policy, one software decode, optional portrait crop, reveal
   effects, fuzzy matching, and time-decay scoring.
4. **Persistence** — bounded JSON stores in `SharedPreferences` hold player data;
   active-session checkpoints and an idempotent completion ledger make process
   recovery safe without a database.
5. **Learning model** — statistics feed topic mastery, crowns, weekly recap,
   personal records, recommendations, achievements, streak routines, and level
   rewards.
6. **Appearance** — a shared theme palette and Compose component library drive
   phones, wide windows, profile media, motion, sound, and accessibility choices.
7. **Performance budget** — bounded process-local counters monitor startup,
   frame timing, image allocations, battery context, and the central reduced-motion
   policy without retaining gameplay content or sending telemetry.

## Development

### Prerequisites

- **JDK 17**
- **Android SDK** with `compileSdk = 36`
- Android 8.0/API 26 or newer for installation (`minSdk = 26`)

The Gradle wrapper is included; a separate Gradle installation is not needed.

### Build and test from source

```bash
# Clone
git clone https://github.com/ThatOn3Gu7/Nazo.git
cd Nazo
chmod +x gradlew

# JVM test suite
./gradlew testDebugUnitTest

# APKs
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease     # app/build/outputs/apk/release/app-release.apk
```

Ordinary local release assembly may be unsigned. Official version tags are
validated against the Android version, require all signing inputs, build both
variants, verify every APK signature, and publish through
`.github/workflows/build-release.yml`.

### Project structure

```text
Nazo/
├── AGENTS.md                      # contributor and Arena workflow rules
├── RELEASE_NOTES.md               # living next-release ledger + release archive
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml     # launcher, recovery process, aliases, providers
│       ├── kotlin/quiz/thaton3app/nazo/
│       │   ├── achievements/       # achievement definitions and evaluation
│       │   ├── challenge/          # curated challenge packs
│       │   ├── crash/              # local reports and isolated Recovery Mode
│       │   ├── daily/              # Daily Ladder and seeded challenge contracts
│       │   ├── data/               # questions, stats, learning, updates, stores
│       │   ├── modes/              # Guessing Game implementation
│       │   ├── performance/        # local runtime budgets and summaries
│       │   ├── progression/        # XP, mastery, rewards, streak routines
│       │   ├── records/            # records, rival ghosts, best timeline
│       │   ├── session/            # active checkpoints, event ledger, timers
│       │   ├── ui/
│       │   │   ├── components/     # shared Compose surfaces and interactions
│       │   │   ├── home/           # recommendations and return paths
│       │   │   ├── launch/         # deck launch state machine
│       │   │   ├── mode/           # mode identity and offline capabilities
│       │   │   ├── screens/        # Home, gameplay, Results, Settings, Profile
│       │   │   └── theme/          # palettes, contrast, type, transitions
│       │   ├── vision/             # image validation and portrait cropping
│       │   └── widget/             # home-screen stats widget
│       └── res/                     # Android resources and bundled media
└── .github/
    ├── workflows/
    │   ├── PR-assemble.yml          # tests, debug/release APKs, tester snapshot
    │   └── build-release.yml        # signed tag release pipeline
    └── scripts/                     # release-note and release-build validation
```

### Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.1, JVM 17 |
| UI | Jetpack Compose + Material 3 |
| Persistence | SharedPreferences with validated JSON payloads |
| Background work | WorkManager |
| Images/media | Coil, Android media APIs, Media3 Transformer |
| Build | Gradle Kotlin DSL + Android Gradle Plugin |
| Tests/CI | JUnit 4 + GitHub Actions |

Contributor conventions, commit format, CI expectations, and the required live
verification guide are documented in [`AGENTS.md`](AGENTS.md).

## Release notes

Player-facing changes for the next version and the complete release archive live
in [`RELEASE_NOTES.md`](RELEASE_NOTES.md). Before tagging, work on the same
unreleased feature is consolidated into one description of its final behavior,
not a diary of interim fixes. Tagged builds publish that matching handwritten
block and append a collapsed, linked raw commit list for developer-level detail;
Nazo’s in-app changelog reads only the curated section.

## License

Nazo is free software licensed under the
**[GNU General Public License v3.0](LICENSE)**. You may use, study, share, and
modify it. Distributed modified versions must remain GPL-3.0 and make their
source available under the same terms.

Third-party dependencies and their licenses are listed in the app under
**About → Licenses**.

---

<p align="center">
  Made with ❤️ for anime fans.
</p>
