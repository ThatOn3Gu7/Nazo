package quiz.thaton3app.nazo.data

/**
 * Static content for the About section: the changelog, the licence inventory and
 * the credits.
 *
 * These are deliberately hand-maintained constants rather than anything
 * generated at runtime:
 *
 *  - The **changelog** is written for players, in the same voice as the
 *    canonical `RELEASE_NOTES.md` ledger. The raw commit log is not a changelog —
 *    most of the commits between 8.0 and 9.0, for instance, were failed attempts at
 *    one bug that cancelled each other out. Entries here describe what actually
 *    changed for someone using the app.
 *  - The **licence list** mirrors `gradle/libs.versions.toml`. Nazo does not use
 *    a licence-scanning plugin (AboutLibraries and friends pull in a Gradle
 *    plugin plus a generated asset), so this list must be updated by hand when a
 *    dependency is added. It is short enough that this is honest work, and it
 *    lets us state real versions instead of a vague list.
 *
 * When cutting a release: promote the accumulated section in
 * `RELEASE_NOTES.md`, then add its player-facing summary as a [ChangelogEntry]
 * here.
 */

/** One shipped version, newest first in [NAZO_CHANGELOG]. */
data class ChangelogEntry(
    val version: String,
    val date: String,
    /** Short player-facing lines. Keep them concrete; no commit hashes. */
    val changes: List<String>,
)

/**
 * Every released version, newest first.
 *
 * Dates are the GitHub release dates. Summaries are condensed from each
 * release's own notes and commit range.
 */
val NAZO_CHANGELOG: List<ChangelogEntry> = listOf(
    ChangelogEntry(
        version = "15.0",
        date = "4 Nov 2026",
        changes = listOf(
            "Sudden Death, Confidence, Category Climb, and Reverse Quiz join the main mode lineup. Each has its own rules, records, Results identity, replay path, saved setup support, process recovery, and privacy-safe sharing without fragmenting the familiar answer flow.",
            "Adaptive difficulty now responds to durable topic mastery and in-run evidence, standard finite quizzes finish with a rewarded Boss question, the Daily Challenge follows a reproducible Warm-up → Climb → Summit ladder, and four curated offline challenge packs provide quality-reviewed themed journeys.",
            "Local launches now open through a clear challenge portal, while AI-backed work keeps its honest preparation state. One capability map and launch coordinator keep local, offline, cached, provider-required, fallback, retry, cancellation, and stale-response behavior consistent across Home and play.",
            "Focused Home puts one compact game builder first, with the optional Classic layout still available. Play Library organizes curated packs and up to eight reusable saved setups, recent-topic shortcuts make returning easy, and setup validation explains unsupported topics, missing connectivity, providers, or models before Start can fail.",
            "“Next for you” can prioritize Daily, misses, weak or returning topics, while a gentle Welcome Back summary and Topic Comeback offer useful re-entry after time away. Daily, any-three-days, and Weekend routines adapt that guidance, and earned streak shields can protect a complete missed daily gap without payment or pressure.",
            "Topic Mastery now grows into a searchable action-first map built from durable accuracy, recent recall, repetition, and Confidence evidence. Strong, Improving, Building, and Needs practice signals explain themselves, launch focused Adaptive practice, and award evidence-based Bronze, Silver, or Gold crowns with visible thresholds.",
            "Weekly Learning Recap turns four weeks of small private daily aggregates into a seven-day rhythm, previous-week comparison, topic movement, and one humane next step. It stores no question text and travels with the existing statistics backup.",
            "Progression now includes permanent unlockable profile titles, spoiler-safe locked-badge progress, and a bounded personal-best timeline for accuracy, pace, endless modes, Blitz, and meaningful streaks. Statistics can share a polished collection card with level and XP, badge highlights, titles, crowns, mastery, personal-best evidence, and the current week—never profile, question, or answer content.",
            "Quiz-family and Guessing rounds now keep feedback connected to the graded answer, mark wrong and correct responses separately, and dock Next, Finish, or See Results outside scrolling content. Shared compact headers, wide-screen reading frames, independent landscape panes, staged questions, urgency cues, and mode-specific atmosphere keep play readable without changing scoring.",
            "Timed modes now share one lifecycle for starting, pausing, expiring, restoring, and completing. A durable idempotent event ledger safely replays statistics, XP, Daily rewards, records, packs, rivals, streaks, and unlocks after interruption without counting a session twice.",
            "AI decks pass deterministic quality checks for malformed, ambiguous, duplicate, giveaway, or leaked-answer content before cache or play. Stable question identities, bounded freshness-aware caches, recent-history checks, model-specific keys, and explicit offline fallback keep generated sessions varied and recoverable.",
            "Results now land as one short score-and-reward story, gathering earned XP, levels, records, bonuses, shields, titles, and badges before a compact action hierarchy. One-tap mistake rematches retry only the missed questions, and Friendly Rival ghosts let repeated finite setups race a private local score-and-time target.",
            "Quiz-family, Guessing, and Versus Results export theme-matched 4:5 cards asynchronously with clear privacy guidance and retry feedback. Review, Home, Share, replay, rematch, and miss-practice actions stay balanced and reachable in portrait, landscape, and larger text instead of forming a long stack.",
            "Accessibility Studio centralizes text size, high contrast, reduced motion, timer assistance, haptics, and sound. Android font scale, Remove animations, and Battery Saver remain authoritative, while the optional Classic Home and wide-window layouts provide additional structural choices.",
            "Appearance gains an experimental custom palette studio with separate light and dark recipes, validated color input, a visual picker, live preview, derived support shades, and automatic contrast correction. Theme changes reveal from the correct corner, accent changes morph cohesively, and sound styles can be previewed even while gameplay sound is off.",
            "Settings search understands practical aliases and opens the real matching control. Navigation uses one traveling selection highlight across portrait bars, landscape rails, Play Library, and segmented controls; floating navigation now targets each fully expanded label from the first frame, so the highlight glides continuously while Home or Settings is revealed instead of pausing to chase changing layout bounds. Deliberate predictive-back previews name their destination, while quick everyday back flicks stay visually quiet.",
            "Unexpected uncaught errors now open an isolated, theme-aware Recovery Mode with an immediate credential-redacted report, local copy and ZIP sharing, Restart, and Close. Nothing uploads automatically, and crash reports remain outside backup.",
            "About can install verified signed workflow snapshots, reports local startup/frame/image/battery budgets without telemetry, and keeps stable or opted-in pre-release updates resilient to GitHub API limits. Official tagged builds still require matching versions, complete signing inputs, and verified APK signatures before publication.",
        ),
    ),
    ChangelogEntry(
        version = "14.0",
        date = "4 Nov 2026",
        changes = listOf(
            "Profile picture and cover tools now use consistent Nazo sheets. Choosing, previewing and viewing profile media feels connected, while custom photos and videos remain available when switching between built-in covers.",
            "The cover library gains 13 offline gradients: three static designs and ten animated loops, all available immediately without a network connection.",
            "Animated profile media stays fluid. GIF avatars keep moving during predictive-back gestures, MP4 avatars remain aligned through scrolling and stretch overscroll, and an applied video cover keeps playing while its selection sheet is open.",
            "Interrupted games can recover after Android kills the app. Quiz, Survival, Blitz, Versus handoff and Guessing restore their exact content, progress and adjusted timers; completed, explicitly quit, corrupt and sessions older than six hours stay closed.",
            "Quit confirmations now pause the game honestly. Question, Survival, Blitz, Versus and Guessing timers resume precisely after cancellation, while confirmed exits and completed results cannot advance or record twice.",
            "Offline topics no longer change scope silently. If a typed topic is not in the local bank, Nazo asks whether to change it or intentionally use the full collection.",
            "Guessing images are safer and more compatible. Optional avatar sources load only when opened, unexpected hosts and failed providers stay isolated, DuckDuckGo fallback uses strict Safe Search plus local filtering, and Blur Reveal remains obscured on Android 8–11.",
            "AI failures behave predictably. Authentication, billing, quota, network, request and provider errors no longer trigger hidden extra calls; only an unavailable model or unusable response can make one clearly reported same-provider retry.",
            "Backup and profile state are handled more defensively. Corrupt statistics recover safely, unsafe restore data is rejected, cover deletion stays inside app-owned storage, and Keystore-bound API keys remain local and preserved.",
            "The update experience is clearer. Download and GitHub actions share a clean row, check frequency uses Nazo's option sheet, and a default-off pre-release channel lets willing testers include beta and release-candidate builds without changing the stable experience for everyone else.",
            "Provider and information screens are easier to read. AI providers gain recognizable brand marks and a reliably tappable save action, backup status no longer flickers, and Credits reflects the current developer projects.",
            "Official downloads fail closed. Tagged builds must match the app version, include every signing input and pass signature verification; the in-app What's New entry follows the newest stable or pre-release changelog instead of disappearing on test builds.",
        ),
    ),
    ChangelogEntry(
        version = "14.0-beta01",
        date = "12 Nov 2026",
        changes = listOf(
            "Update actions now share one clean row, with Download & Install on the left and View on GitHub on the right.",
            "Auto-check frequency now opens a Nazo-style option sheet instead of a drop-up field, and its selected text no longer exposes selection handles.",
            "A default-off pre-release switch lets willing testers include beta and release-candidate builds in manual and scheduled checks, with clear warnings and reliable alpha, beta, RC and final version ordering.",
        ),
    ),
    ChangelogEntry(
        version = "13.0",
        date = "11 Nov 2026",
        changes = listOf(
            "Sumi Ember becomes Nazo's new hand-painted identity across launchers, themed icons, splash screens, Home and Appearance; Sakura, Midnight and Ocean now share its balanced kanji footprint.",
            "Quiz, Survival, Blitz, Versus and Guessing now carry distinct setup, live-play and results identities while preserving their original rules, scoring and timers.",
            "Quiz play gains restrained answer feedback, polished explanations, consecutive-correct combo seals and a travelling wavy progress line that Blitz also uses for its global clock.",
            "Progression connects Results, Profile and Statistics through one level and XP model, clearer completion rewards and an expanded collection of 20 achievement badges.",
            "Home's new Challenge Focus and Challenge Setup surfaces bring topic suggestions, difficulty, Questions or Rounds and a live selection summary into one responsive flow.",
            "App-wide corner-only press feedback replaces generic shrinking on interactive surfaces while preserving ripples, haptics, accessibility, scrolling and Android Remove animations.",
            "Navigation, predictive back and profile media hand-offs are more stable; completed Results no longer replay, and awarded quiz time stays frozen through Review and cancelled back gestures.",
            "Final fixes keep About reachable in landscape Settings, smooth transient-message exits, preserve rotation state, and give onboarding a deliberate hand-off to Home.",
        ),
    ),
    ChangelogEntry(
        version = "12.0",
        date = "6 Nov 2026",
        changes = listOf(
            "Back gestures preview the real destination screen as you swipe on Android 13 and newer, then commit or cancel naturally with your finger.",
            "Animated profile pictures: choose a GIF, animated WebP or short MP4, preview it before saving, view it full size, and carry it in backups.",
            "Custom profile covers: use your own photo, one of 14 included artworks, or one of five animated gradients in the redesigned profile header.",
            "Video and automatic covers: use a muted MP4 loop or let Nazo create a soft matching image or blurred video from the current avatar.",
            "Cover changes now crossfade smoothly, rapid choices settle on the latest selection, and animated media keeps stable playback without extra players.",
            "Quiz play feels more responsive with restrained question hand-offs, an always-wobbling music-player-style progress line, rewarding correct-answer glow, clear wrong-answer motion, polished explanations and subtle consecutive-answer combos.",
            "Progression now feels connected from results to Profile and Statistics, with a richer level card, animated XP progress, a compact scrollable collection of 20 achievement badges—including combo and long-term mastery goals—and restrained level-up or unlock moments.",
        ),
    ),
    ChangelogEntry(
        version = "12.0-beta01",
        date = "25 Oct 2026",
        changes = listOf(
            "Back gestures show where they'll take you: swipe from the screen edge and the current screen slides away with your finger, revealing the screen behind it. Release to go back — or slide back to change your mind. Gesture navigation on Android 13 and newer; buttons and older devices keep the usual instant back.",
        ),
    ),
    ChangelogEntry(
        version = "11.0",
        date = "13 Oct 2026",
        changes = listOf(
            "Sound styles: choose Chime, Arcade, Marimba or Bell for every sound in the app.",
            "Press and hold your profile picture to see it full size; the picture picker also gains an Emoji tab.",
            "Quiz questions show which anime they are about.",
            "All 15 accent colours now meet accessibility contrast in both themes; buttons use the app font, and Settings state reads honestly.",
            "Home, play and results screens tidied: clearer order, the question leads, and results celebrate behind the score instead of over it.",
            "Backup & Restore reports its progress inline, includes your profile picture in backups, and restores now refresh the whole app immediately.",
            "Nazo respects Android's \"Remove animations\": the drifting background stands still and celebration confetti stands down.",
            "Fixed: no more \"Not quite\" flash after a correct answer, Survival hearts drop instantly, the daily streak resets when you miss a day, the Daily Challenge stays identical all day, broken AI replies are rejected instead of scored, and pop-ups survive rotating the screen.",
        ),
    ),
    ChangelogEntry(
        version = "10.0",
        date = "15 Sep 2026",
        changes = listOf(
            "Profile pictures from the system photo picker or a pasted link, with a preview before you accept.",
            "Links to a photo's page work too — Nazo finds the actual image instead of rejecting the link.",
            "Crop your profile picture with a draggable square box; your original photo is never modified.",
            "New About section: changelog, licence, third-party libraries and a credits page.",
            "Send feedback now opens a pre-filled GitHub issue form, with email still available.",
            "Tap the daily streak flame for your current and best streak, quizzes played and today's status.",
            "Backup and Restore are usable in landscape — the confirmation buttons were previously off-screen.",
            "Fixed bottom sheets juddering when flung to the top of the screen in landscape.",
            "Buttons share one visual language, so a destructive action never looks like a cancel.",
            "Nickname suggestions no longer repeat, and fall back instantly when offline.",
        ),
    ),
    ChangelogEntry(
        version = "9.0",
        date = "10 Sep 2026",
        changes = listOf(
            "Landscape mode across the whole app, with a vertical nav rail and two-pane quiz, results, guessing and settings layouts.",
            "Fixed badly discoloured guessing-game images — the app was downloading a low-quality thumbnail instead of the original artwork.",
            "Reveal effects are drawn over the mystery image instead of being baked into it, so the picture is no longer damaged.",
            "Auto-crop is gentler: it frames the character rather than zooming into the face.",
            "Bottom sheets scroll properly in landscape instead of cutting off their lower options.",
            "The Settings back button now leaves in one press instead of replaying every screen you visited.",
            "In-app update notes show a written summary instead of a raw commit list.",
        ),
    ),
    ChangelogEntry(
        version = "8.0",
        date = "6 Sep 2026",
        changes = listOf(
            "Offline mode is now a real switch you control, and it always reflects the actual state.",
            "Quiz, Survival and Versus fall back to the local question bank when the network is down instead of failing.",
            "Removed the connectivity popup that appeared on startup.",
            "Releases are restricted to an author allowlist.",
        ),
    ),
    ChangelogEntry(
        version = "7.0",
        date = "2 Sep 2026",
        changes = listOf(
            "Redesigned the floating bottom navigation bar.",
            "Fixed share-card stat rows overflowing the card and colliding with the footer.",
            "Added the screenshot gallery to the project README.",
        ),
    ),
    ChangelogEntry(
        version = "6.0",
        date = "1 Sep 2026",
        changes = listOf(
            "Much better guessing-game images: franchise-aware character matching, plus AniList, Jikan and Kitsu as sources.",
            "Cosplay and real-person photos are rejected by an on-device image check.",
            "Questions no longer repeat within a session, in either game mode.",
            "On-topic fallback images replace blank placeholders.",
        ),
    ),
    ChangelogEntry(
        version = "5.0",
        date = "31 Aug 2026",
        changes = listOf(
            "Guessing games now feed the statistics screen and your level.",
            "Pixel Reveal starts fully obscured instead of briefly showing the answer.",
            "Smaller release builds through minification and resource shrinking.",
        ),
    ),
    ChangelogEntry(
        version = "4.0",
        date = "29 Aug 2026",
        changes = listOf(
            "Ambient background redesigned with seven distinct particle shapes.",
            "Statistics screen animates its numbers with count-ups.",
            "Provider cards show animated status.",
            "Subtle outlines added to cards across About, Appearance and the nav bar.",
        ),
    ),
    ChangelogEntry(
        version = "3.0",
        date = "28 Aug 2026",
        changes = listOf(
            "Real backup and restore to a file you choose, plus scheduled automatic backups.",
            "Backup files are validated before anything is overwritten.",
            "Version numbers shown in the app are now taken from the build itself.",
        ),
    ),
    ChangelogEntry(
        version = "2.0",
        date = "26 Aug 2026",
        changes = listOf(
            "System back now pops one screen at a time, with double-back-to-exit on Home.",
            "Floating navigation bar, with a toggle to turn it off.",
            "Refined the floating-particles background.",
        ),
    ),
    ChangelogEntry(
        version = "1.0",
        date = "26 Aug 2026",
        changes = listOf(
            "First release.",
            "Accent colours are full palettes that theme the entire app.",
            "AI-generated quizzes using your own provider key, with a local question bank as a fallback.",
        ),
    ),
)

// ---------------------------------------------------------------------------
// Licences
// ---------------------------------------------------------------------------

/** Nazo's own licence, shown as the highlighted card on the Licenses screen. */
const val NAZO_LICENSE_ID = "GPL-3.0"

/**
 * The standard GPL "this program is free software" paragraph. The full text
 * lives in `LICENSE` at the repository root, which the screen links to.
 */
const val NAZO_LICENSE_SUMMARY: String =
    "Nazo is free software: you can redistribute it and/or modify it under the " +
        "terms of the GNU General Public License as published by the Free Software " +
        "Foundation, either version 3 of the License, or (at your option) any " +
        "later version."

/** A runtime component represented in Nazo's release dependency graph. */
data class ThirdPartyLibrary(
    val name: String,
    val version: String,
    val license: String,
    val module: String,
    val url: String,
)

/**
 * Top-level third-party modules declared for Nazo's release code, plus the
 * Kotlin runtime components referenced directly by app source. This intentionally
 * mirrors the app's dependency surface rather than listing every transitive
 * implementation detail. Optional modules such as GIF decoding, Lifecycle's
 * Compose bridge, and Media3 effects stay visible instead of being hidden behind
 * one broad family name.
 *
 * Compose artifacts show the BOM version that pins them. The Compose BOM itself
 * is a dependency platform, not code bundled into the APK, so it is not counted
 * here. Build plugins, test-only dependencies, and debug-only tooling are also
 * excluded. Keep this list synchronized with `app/build.gradle.kts` and
 * `gradle/libs.versions.toml`; ThirdPartyLibrariesTest enforces that contract.
 */
val NAZO_LIBRARIES: List<ThirdPartyLibrary> = listOf(
    ThirdPartyLibrary(
        "Activity Compose", "1.11.0", "Apache-2.0",
        "androidx.activity:activity-compose",
        "https://developer.android.com/jetpack/androidx/releases/activity",
    ),
    ThirdPartyLibrary(
        "AndroidX ExifInterface", "1.3.7", "Apache-2.0",
        "androidx.exifinterface:exifinterface",
        "https://developer.android.com/jetpack/androidx/releases/exifinterface",
    ),
    ThirdPartyLibrary(
        "Coil Compose", "2.7.0", "Apache-2.0",
        "io.coil-kt:coil-compose",
        "https://github.com/coil-kt/coil",
    ),
    ThirdPartyLibrary(
        "Coil GIF", "2.7.0", "Apache-2.0",
        "io.coil-kt:coil-gif",
        "https://github.com/coil-kt/coil",
    ),
    ThirdPartyLibrary(
        "Compose Material 3", "BOM 2025.10.01", "Apache-2.0",
        "androidx.compose.material3:material3",
        "https://developer.android.com/jetpack/androidx/releases/compose-material3",
    ),
    ThirdPartyLibrary(
        "Compose Material Icons Extended", "BOM 2025.10.01", "Apache-2.0",
        "androidx.compose.material:material-icons-extended",
        "https://developer.android.com/jetpack/androidx/releases/compose-material",
    ),
    ThirdPartyLibrary(
        "Compose UI", "BOM 2025.10.01", "Apache-2.0",
        "androidx.compose.ui:ui",
        "https://developer.android.com/jetpack/androidx/releases/compose-ui",
    ),
    ThirdPartyLibrary(
        "Compose UI Graphics", "BOM 2025.10.01", "Apache-2.0",
        "androidx.compose.ui:ui-graphics",
        "https://developer.android.com/jetpack/androidx/releases/compose-ui",
    ),
    ThirdPartyLibrary(
        "Compose UI Tooling Preview", "BOM 2025.10.01", "Apache-2.0",
        "androidx.compose.ui:ui-tooling-preview",
        "https://developer.android.com/jetpack/androidx/releases/compose-ui",
    ),
    ThirdPartyLibrary(
        "Core KTX", "1.17.0", "Apache-2.0",
        "androidx.core:core-ktx",
        "https://developer.android.com/jetpack/androidx/releases/core",
    ),
    ThirdPartyLibrary(
        "Core SplashScreen", "1.2.0", "Apache-2.0",
        "androidx.core:core-splashscreen",
        "https://developer.android.com/jetpack/androidx/releases/core",
    ),
    ThirdPartyLibrary(
        "Kotlin Coroutines", "1.9.0", "Apache-2.0",
        "org.jetbrains.kotlinx:kotlinx-coroutines-android",
        "https://github.com/Kotlin/kotlinx.coroutines",
    ),
    ThirdPartyLibrary(
        "Kotlin Standard Library", "2.1.0", "Apache-2.0",
        "org.jetbrains.kotlin:kotlin-stdlib",
        "https://github.com/JetBrains/kotlin",
    ),
    ThirdPartyLibrary(
        "Lifecycle Runtime Compose", "2.9.2", "Apache-2.0",
        "androidx.lifecycle:lifecycle-runtime-compose",
        "https://developer.android.com/jetpack/androidx/releases/lifecycle",
    ),
    ThirdPartyLibrary(
        "Lifecycle Runtime KTX", "2.9.2", "Apache-2.0",
        "androidx.lifecycle:lifecycle-runtime-ktx",
        "https://developer.android.com/jetpack/androidx/releases/lifecycle",
    ),
    ThirdPartyLibrary(
        "Media3 Effect", "1.5.1", "Apache-2.0",
        "androidx.media3:media3-effect",
        "https://developer.android.com/media/media3/transformer",
    ),
    ThirdPartyLibrary(
        "Media3 Transformer", "1.5.1", "Apache-2.0",
        "androidx.media3:media3-transformer",
        "https://developer.android.com/media/media3/transformer",
    ),
    ThirdPartyLibrary(
        "WorkManager KTX", "2.9.1", "Apache-2.0",
        "androidx.work:work-runtime-ktx",
        "https://developer.android.com/jetpack/androidx/releases/work",
    ),
)

// ---------------------------------------------------------------------------
// Credits
// ---------------------------------------------------------------------------

/**
 * The lead developer's GitHub avatar.
 *
 * Loaded live so that changing the picture on GitHub changes it in the app,
 * with no release needed. Coil caches it in memory and on disk and revalidates
 * against GitHub's cache headers, so repeat visits do not re-download it and a
 * changed picture is still picked up.
 *
 * These are the stable numeric-ID URLs rather than `github.com/<login>.png`,
 * because the latter breaks if an account is ever renamed — and it does not
 * work at all for the bot, whose avatar is served from the `/in/` (GitHub App
 * installation) path.
 */
const val GITHUB_AVATAR_OWNER = "https://avatars.githubusercontent.com/u/147610938?v=4&s=256"

/** The Arena coding agent's GitHub App avatar. */
const val GITHUB_AVATAR_ARENA = "https://avatars.githubusercontent.com/in/4187077?v=4&s=256"

/** Someone who worked on Nazo. */
data class Contributor(
    val name: String,
    val role: String,
    val detail: String,
    /** Null for entries with nowhere to link (e.g. a tool rather than a person). */
    val url: String?,
    /** Remote avatar. Falls back to the name's initial if it cannot be loaded. */
    val avatarUrl: String? = null,
)

/**
 * Everyone who has contributed. Short by design — this is the honest list, not
 * a padded one.
 */
val NAZO_CONTRIBUTORS: List<Contributor> = listOf(
    Contributor(
        name = "ThatOn3Gu7",
        role = "Lead developer",
        detail = "Created Nazo; design, direction and the majority of the app.",
        url = "https://github.com/ThatOn3Gu7",
        avatarUrl = GITHUB_AVATAR_OWNER,
    ),
    Contributor(
        name = "Arena AI",
        role = "Coding agent",
        detail = "Paired on features, bug fixes and refactors from v5.0 onwards.",
        url = "https://github.com/apps/arena-ai-coding-agent",
        avatarUrl = GITHUB_AVATAR_ARENA,
    ),
)

/** Services the app can talk to. Shown under the contributors list. */
val NAZO_SERVICES: List<String> = listOf(
    "Google Gemini, OpenRouter and OpenCode Zen — optional AI question generation",
    "AniList, Jikan, Kitsu, Fandom, Wikimedia and Openverse — guessing-game artwork",
    "GitHub — update checks and releases",
)
