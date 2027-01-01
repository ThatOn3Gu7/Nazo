# Nazo release notes

This is Nazo's single living release ledger. **Next release** collects concise,
timestamped reminders as player-visible work is completed. At release time those
reminders are consolidated into the final player experience—not every intermediate
fix—then archived here as the handwritten GitHub and in-app changelog. Public
GitHub releases append a collapsed raw commit list for anyone who wants the full
history; there should be no per-version release-note files.

## Next release

### 2027-01-01 UTC

- **Improved** — The correct-answer sound for Nazo Signature (the default Sound style) is now a soft, warm two-note "ding~dong" instead of a fast six-note flourish, which read as a busy, artificial "clank" rather than a single rewarding chime. Neon Circuit, Hearthwood, and Astral Veil keep their existing energetic multi-note success run.

### 2026-11-04 UTC

- **Improved** — Automatic update checks now spell out their real cadence as every app launch, every 7 days, every 14 days, or manual only instead of using ambiguous “bi-weekly” wording. The choices share one divided settings table, while Custom opens and closes as a smoothly animated inline editor with a rotating disclosure arrow rather than an unnecessary check mark. A custom schedule can repeat in whole minutes, hours, days, or weeks from 15 minutes through 90 days; the saved interval drives WorkManager directly, while the chooser explains that Android may defer background work for battery or connectivity.
- **Improved** — The third-party license inventory now audits 18 top-level release/runtime components instead of hiding optional modules behind broad family entries. Coil GIF, Compose UI Graphics and Tooling Preview, Lifecycle Runtime Compose, and Media3 Effect are called out explicitly; expanded entries expose their Maven module, search includes module names, and a source contract guards the inventory against dependency drift.
- **Improved** — The root Settings screen now replaces five fragmented sections with two cohesive divided tables: Play & Services keeps providers, Offline mode, and Daily reminder together, while App & Data unifies appearance, accessibility, statistics, backup, App updates, and About. App updates is now a searchable full-screen release center with an animated status hero, dedicated release and download flow, automatic-check controls, pre-release channel, workflow lab, and installer cleanup; About is focused again on project, support, build, license, and credit information.
- **Improved** — Daily Challenge reminders now use a notification-sized monochrome version of Nazo’s real brand mark in the status bar, lock screen, and notification shade instead of borrowing the updater’s download arrow. Update alerts keep their purpose-specific download icon.
- **Improved** — Saved setups can be toggled directly from Home again, while removals from Home or Play Library open independent screen-local Undo cards. Consecutive removals remain individually recoverable in their exact shelf order for their own ten-second windows, with a right-to-left timer draining inside every Undo button; leaving the originating screen immediately discards its stack.
- **Improved** — Focused Home’s Friendly rival target now expands, fades, and collapses as one retained surface, so the Generate action and surrounding setup controls settle smoothly instead of snapping when a matching rival appears or disappears. Reduced motion uses a brief fade instead.
- **Improved** — Sakura Rain replaces Digital Rain with hand-drawn notched petals that drift through layered depth, shared gusts, drag, flutter, lift, and tumbling instead of falling in straight lines. Deeper pinks, stronger painted edges, and four subtly asymmetric obovate silhouettes with shallow clefts and softly rounded attachment ends keep each petal readable and organic without crowding the quiz. A new selection releases them as a steady opening stream that flows directly into later respawns without a first-launch pause. Snowfall joins it with varied crystalline flakes whose fall, sway, rotation, opacity, and restrained cool bloom change with depth; pale flakes stay frosty on dark themes while icy blue linework keeps them legible on light themes. Snowflakes and petals briefly flatten or bounce, rotate, slide, occupy a shallow layered band near the lower edge, and fade instead of forming permanent clutter. Cached low-alpha halos give Shapes, Orbs, nearby Sakura petals, and Snow a little more depth without brightening Constellation or distracting from content. Transitions still scale and fade, reduced motion keeps distributed quiet still arrangements, and Appearance, onboarding, widgets, persistence, and backup share the same seasonal identities.
- **Improved** — Credits now gives only the Lead developer card a compact festive header: a shallow evergreen garland carries berries and hanging red-and-gold baubles, while a small bow and paired bells finish the centre. The trim adapts to light, dark, and custom surfaces and stays above the avatar instead of becoming another app-wide background choice.
- **Added** — Distant Storm joins the actual ambient-background choices with a shallow, slowly drifting cloud bank and rare dramatic lightning. Bright branching strikes alternate sides and travel from the upper clouds to the bottom edge in portrait and landscape, while localized glow avoids a full-screen flash. Reduced motion holds a quiet cloud-and-bolt frame, and Appearance, onboarding, search, widgets, persistence, and custom surfaces all recognize the same storm identity.
- **Improved** — Victory confetti presets now pair their existing motion with distinct particle artwork: Classic Burst keeps paper slips, Ribbon Fountain throws curling streamers, Dot Rain drifts soft circles, Diamond Cannons launch angular gems, and Star Fireworks scatter bright sparks. Appearance previews show the same artwork—including still samples under reduced motion—and saved preset IDs remain compatible with existing installs and backups.
- **Fixed** — Sound effects now prepare their audio and native playback tracks in the background when Nazo starts, so the first Sound style preview or first correct/wrong answer responds like later cues instead of arriving late, glitching, or disappearing. Playback now follows the device’s real audio progress before releasing a clip, and rapidly changing preview styles drops stale auditions rather than building a delayed queue.
- **Improved** — Sound feedback now uses 36 individually scored procedural cues instead of passing one melody through four oscillator tones. Nazo Signature blends warm anime-adventure tactility with paper, breath, and restrained magic; Neon Circuit is punchy and futuristic; Hearthwood explores deep wood, bamboo, percussion, and seed-like detail; and Astral Veil is crystalline, ambient, and mysterious. Correct answers now play a compact six-part rising success stinger instead of reading as a lone thud, while wrong, completion, record, and every celebration vary their composition, timing, material, space, impact, and tail. Existing sound-style choices and backups remain compatible.

## Release archive

### Nazo 15.0 — 4 Nov 2026

<!--NAZO_RELEASE_15.0_START-->
<!--NAZO_NOTES_START-->
# Nazo 15.0 — Mastery in Motion

Version 15 turns Nazo into a more complete learning game: more ways to play, clearer evidence of progress, smarter return paths, and stronger recovery—all while keeping profiles and learning data on the device.

## More ways to play

- Sudden Death, Confidence, Category Climb, and Reverse Quiz join the main mode lineup. Each has its own rules, records, Results identity, replay path, saved setup support, process recovery, and privacy-safe sharing without fragmenting the familiar answer flow.
- Adaptive difficulty now responds to durable topic mastery and in-run evidence, standard finite quizzes finish with a rewarded Boss question, the Daily Challenge follows a reproducible Warm-up → Climb → Summit ladder, and four curated offline challenge packs provide quality-reviewed themed journeys.
- Local launches now open through a clear challenge portal, while AI-backed work keeps its honest preparation state. One capability map and launch coordinator keep local, offline, cached, provider-required, fallback, retry, cancellation, and stale-response behavior consistent across Home and play.

## A Home that helps without nagging

- Focused Home puts one compact game builder first, with the optional Classic layout still available. Play Library organizes curated packs and up to eight reusable saved setups, recent-topic shortcuts make returning easy, and setup validation explains unsupported topics, missing connectivity, providers, or models before Start can fail.
- “Next for you” can prioritize Daily, misses, weak or returning topics, while a gentle Welcome Back summary and Topic Comeback offer useful re-entry after time away. Daily, any-three-days, and Weekend routines adapt that guidance, and earned streak shields can protect a complete missed daily gap without payment or pressure.

## Progress you can understand

- Topic Mastery now grows into a searchable action-first map built from durable accuracy, recent recall, repetition, and Confidence evidence. Strong, Improving, Building, and Needs practice signals explain themselves, launch focused Adaptive practice, and award evidence-based Bronze, Silver, or Gold crowns with visible thresholds.
- Weekly Learning Recap turns four weeks of small private daily aggregates into a seven-day rhythm, previous-week comparison, topic movement, and one humane next step. It stores no question text and travels with the existing statistics backup.
- Progression now includes permanent unlockable profile titles, spoiler-safe locked-badge progress, and a bounded personal-best timeline for accuracy, pace, endless modes, Blitz, and meaningful streaks. Statistics can share a polished collection card with level and XP, badge highlights, titles, crowns, mastery, personal-best evidence, and the current week—never profile, question, or answer content.

## Smoother play and Results

- Quiz-family and Guessing rounds now keep feedback connected to the graded answer, mark wrong and correct responses separately, and dock Next, Finish, or See Results outside scrolling content. Shared compact headers, wide-screen reading frames, independent landscape panes, staged questions, urgency cues, and mode-specific atmosphere keep play readable without changing scoring.
- Timed modes now share one lifecycle for starting, pausing, expiring, restoring, and completing. A durable idempotent event ledger safely replays statistics, XP, Daily rewards, records, packs, rivals, streaks, and unlocks after interruption without counting a session twice.
- AI decks pass deterministic quality checks for malformed, ambiguous, duplicate, giveaway, or leaked-answer content before cache or play. Stable question identities, bounded freshness-aware caches, recent-history checks, model-specific keys, and explicit offline fallback keep generated sessions varied and recoverable.
- Results now land as one short score-and-reward story, gathering earned XP, levels, records, bonuses, shields, titles, and badges before a compact action hierarchy. One-tap mistake rematches retry only the missed questions, and Friendly Rival ghosts let repeated finite setups race a private local score-and-time target.
- Quiz-family, Guessing, and Versus Results export theme-matched 4:5 cards asynchronously with clear privacy guidance and retry feedback. Review, Home, Share, replay, rematch, and miss-practice actions stay balanced and reachable in portrait, landscape, and larger text instead of forming a long stack.

## Personal, accessible, and resilient

- Accessibility Studio centralizes text size, high contrast, reduced motion, timer assistance, haptics, and sound. Android font scale, Remove animations, and Battery Saver remain authoritative, while the optional Classic Home and wide-window layouts provide additional structural choices.
- Appearance gains an experimental custom palette studio with separate light and dark recipes, validated color input, a visual picker, live preview, derived support shades, and automatic contrast correction. Theme changes reveal from the correct corner, accent changes morph cohesively, and sound styles can be previewed even while gameplay sound is off.
- Settings search understands practical aliases and opens the real matching control. Navigation uses one traveling selection highlight across portrait bars, landscape rails, Play Library, and segmented controls; floating navigation now targets each fully expanded label from the first frame, so the highlight glides continuously while Home or Settings is revealed instead of pausing to chase changing layout bounds. Deliberate predictive-back previews name their destination, while quick everyday back flicks stay visually quiet.
- Unexpected uncaught errors now open an isolated, theme-aware Recovery Mode with an immediate credential-redacted report, local copy and ZIP sharing, Restart, and Close. Nothing uploads automatically, and crash reports remain outside backup.
- About can install verified signed workflow snapshots, reports local startup/frame/image/battery budgets without telemetry, and keeps stable or opted-in pre-release updates resilient to GitHub API limits. Official tagged builds still require matching versions, complete signing inputs, and verified APK signatures before publication.

Existing profiles, settings, statistics, achievements, records, saved setups, backups, provider configuration, and custom media carry forward normally.
<!--NAZO_NOTES_END-->
<!--NAZO_RELEASE_15.0_END-->

### Nazo 14.0 — 4 Nov 2026

<!--NAZO_RELEASE_14.0_START-->
<!--NAZO_NOTES_START-->
# Nazo 14.0 — Motion That Remembers

Version 14 makes Nazo safer, more recoverable and easier to personalize, while carrying the optional update channel from beta into a stable release.

## A more complete Profile

- Profile picture and cover tools now use consistent Nazo sheets. Choosing, previewing and viewing profile media feels connected, while custom photos and videos remain available when switching between built-in covers.
- The cover library gains 13 offline gradients: three static designs and ten animated loops, all available immediately without a network connection.
- Animated profile media stays fluid. GIF avatars keep moving during predictive-back gestures, MP4 avatars remain aligned through scrolling and stretch overscroll, and an applied video cover keeps playing while its selection sheet is open.

## Safer, more resilient play

- Interrupted games can recover after Android kills the app. Quiz, Survival, Blitz, Versus handoff and Guessing restore their exact content, progress and adjusted timers; completed, explicitly quit, corrupt and sessions older than six hours stay closed.
- Quit confirmations now pause the game honestly. Question, Survival, Blitz, Versus and Guessing timers resume precisely after cancellation, while confirmed exits and completed results cannot advance or record twice.
- Offline topics no longer change scope silently. If a typed topic is not in the local bank, Nazo asks whether to change it or intentionally use the full collection.
- Guessing images are safer and more compatible. Optional avatar sources load only when opened, unexpected hosts and failed providers stay isolated, DuckDuckGo fallback uses strict Safe Search plus local filtering, and Blur Reveal remains obscured on Android 8–11.
- AI failures behave predictably. Authentication, billing, quota, network, request and provider errors no longer trigger hidden extra calls; only an unavailable model or unusable response can make one clearly reported same-provider retry.
- Backup and profile state are handled more defensively. Corrupt statistics recover safely, unsafe restore data is rejected, cover deletion stays inside app-owned storage, and Keystore-bound API keys remain local and preserved.

## Updates and finishing work

- The update experience is clearer. Download and GitHub actions share a clean row, check frequency uses Nazo's option sheet, and a default-off pre-release channel lets willing testers include beta and release-candidate builds without changing the stable experience for everyone else.
- Provider and information screens are easier to read. AI providers gain recognizable brand marks and a reliably tappable save action, backup status no longer flickers, and Credits reflects the current developer projects.
- Official downloads fail closed. Tagged builds must match the app version, include every signing input and pass signature verification; the in-app What's New entry follows the newest stable or pre-release changelog instead of disappearing on test builds.

Existing profiles, settings, statistics, achievements, backups, provider configuration and saved custom media carry forward normally.
<!--NAZO_NOTES_END-->
<!--NAZO_RELEASE_14.0_END-->

### Nazo 14.0-beta01 — 2026-11-12

<!--NAZO_RELEASE_14.0-beta01_START-->
<!--NAZO_NOTES_START-->
# Nazo 14.0-beta01 — Test the Channel

This beta makes Nazo's updater itself ready for beta testing, while keeping every existing installation on stable releases unless its owner explicitly opts in.

## A clearer update sheet

- **Update actions now share one clean row.** Download & Install stays on the lower left, View on GitHub sits on the right, and a small gap keeps their containers visually separate.
- **Auto-check frequency now speaks Nazo's design language.** The old drop-up field is replaced by the standard settings row and a dedicated option-card sheet.
- Holding the selected frequency no longer exposes text-selection handles like a web form.

## An optional pre-release channel

- A new default-off **Include pre-release updates** switch adds beta and release-candidate builds to both manual and scheduled checks.
- Stable releases remain part of the opted-in channel, and everyone who leaves the switch off continues using GitHub's stable-only feed.
- Pre-release update cards and notifications identify test builds clearly and warn that they may be less stable.
- Version ordering understands alpha, beta, RC and final builds, including numeric steps such as beta02 to beta10. Drafts and older pre-releases stay hidden.

This is a pre-release build intended to validate the full opt-in, download and installation path before Nazo 14.0 is finalized.
<!--NAZO_NOTES_END-->
<!--NAZO_RELEASE_14.0-beta01_END-->

### Nazo 13.0 — 2026-11-11 18:39 UTC

<!--NAZO_RELEASE_13.0_START-->
<!--NAZO_NOTES_START-->
# Nazo 13.0 — Ink & Momentum

Version 13 gives Nazo a stronger identity and makes the whole app feel more connected—from the first press on Home to the final reward on Results.

## A new Nazo identity

- **Meet Sumi Ember.** The new default launcher mark is a hand-painted `謎` with warm ivory ink, a restrained cinnabar edge, and bottle-green or forest-black grounds. It carries through the system splash, zoom-through intro, Home branding, Appearance previews, adaptive icons, legacy launchers, and Android themed icons.
- **The kanji family now feels like one family.** Sakura, Midnight, and Ocean keep their own pigments and backgrounds while sharing Sumi Ember’s optical size, balance, and centre. Paper Lantern remains unchanged.
- **Safe migration from older icons.** Brush N and Pixel N leave the visible picker, while compatibility shims move existing shortcuts safely to Sumi Ember instead of breaking them.

## Five modes with distinct character

- **Quiz remains the calm baseline**, with cleaner question hand-offs and a focused presentation.
- **Survival makes its three lives readable**, with escalating pressure, last-life emphasis, and run-focused results.
- **Blitz promotes the real 60-second deadline** into a large rolling clock, urgency stages, draining time segments, and a live correct count.
- **Versus keeps both players visible**, strengthens the pass-the-phone hand-off, and carries the head-to-head hierarchy into the final result.
- **Guessing now communicates the reveal journey** from heavily obscured to revealed and closes each game with a mystery-archive result style.

The rules, scoring, question selection, timers, local fallback, and progression behavior behind each mode remain intact.

## More expressive quiz play

- Correct selections receive one soft success halo and settle; wrong selections use a small damped shake while the correct answer remains clear.
- Explanations reveal from the answer area with outcome-aware colour and iconography.
- Consecutive correct answers build a compact combo seal beginning at 2×, without changing scoring.
- The stock progress bar is replaced by a Material-Expressive wavy line whose completed section travels in place while its endpoint stays honest. Blitz uses the same renderer for its global countdown.
- Android **Remove animations** keeps all semantic colours, labels, icons, and static progress information while decorative movement stands down.

## Progress that connects

- Results, Profile, and Statistics now share one level and XP model, including Daily bonus XP and exact distance to the next level.
- Completion can show a restrained level-up or newly earned badge moment exactly once; returning from Review does not replay it.
- The achievement collection expands from 12 to **20 badges**, adding combo, quiz-count, answer-count, Daily, and long-streak mastery goals while preserving every original condition.
- Statistics gains a stronger level medallion, lifetime XP, collected count, clearer progress, and a compact three-row scrollable badge wall.
- Profile’s progression summary opens the same snapshot, so level, XP, accuracy, games, streak, and collection count stay consistent everywhere.

## A sharper Home setup

- **Challenge Focus** gives the topic field a high-contrast home with optional/ready guidance, curated starters, compact autocomplete, and a clear mixed-challenge path.
- **Challenge Setup** combines difficulty and run length into one responsive surface with consistent difficulty icons and a live summary.
- Quiz and Versus use Quick, Standard, or Long question counts; Guessing uses Quick, Standard, or Marathon rounds; Survival and Blitz keep their count-free rules.
- Questions, Rounds, and Practice now appear or collapse with layout-aware motion instead of making Generate and nearby content jump.

## One interaction language

- Interactive surfaces across Home, gameplay, Settings, Appearance, Profile, backup, onboarding, sheets, dialogs, and navigation now respond by changing their corners instead of generically shrinking or moving.
- Quick taps remain visible, holds stay transformed until release, scrolling cancels safely, and existing ripple, haptics, callbacks, disabled states, accessibility semantics, and long-press behavior remain authoritative.
- Dialogs and sheets share a clearer header and dismissal rhythm. Ordinary navigation and predictive back now use the same restrained directional language.

## Stability and finishing work

- Home ↔ Profile transitions keep animated avatars and video covers stable without stretching, duplicate playback, black frames, or premature decoder work.
- Completed Results are session-owned and one-shot: score entrances, sound, confetti, records, Daily bonuses, and progression rewards do not replay after Review or cancelled predictive-back gestures.
- Quiz time freezes at completion and remains identical through navigation previews, cancellations, and reconstruction.
- Landscape Settings can always reach **Info → About**, and rotating after a hard fling no longer leaves portrait scrolling temporarily blocked.
- Backup, provider, Profile, onboarding, and update feedback retain their content through exit so surrounding controls settle smoothly instead of snapping.
- Onboarding now leaves through a deliberate rounded-card hand-off to Home, with a fade-only path under Remove animations.

Existing profiles, statistics, achievements, settings, backups, missed-question practice decks, and provider configuration carry forward normally.
<!--NAZO_NOTES_END-->
<!--NAZO_RELEASE_13.0_END-->

### Nazo 12.0 — 6 Nov 2026

- Back gestures preview the real destination screen as you swipe on Android 13 and newer, then commit or cancel naturally with your finger.
- Animated profile pictures: choose a GIF, animated WebP or short MP4, preview it before saving, view it full size, and carry it in backups.
- Custom profile covers: use your own photo, one of 14 included artworks, or one of five animated gradients in the redesigned profile header.
- Video and automatic covers: use a muted MP4 loop or let Nazo create a soft matching image or blurred video from the current avatar.
- Cover changes now crossfade smoothly, rapid choices settle on the latest selection, and animated media keeps stable playback without extra players.
- Quiz play feels more responsive with restrained question hand-offs, an always-wobbling music-player-style progress line, rewarding correct-answer glow, clear wrong-answer motion, polished explanations and subtle consecutive-answer combos.
- Progression now feels connected from results to Profile and Statistics, with a richer level card, animated XP progress, a compact scrollable collection of 20 achievement badges—including combo and long-term mastery goals—and restrained level-up or unlock moments.

### Nazo 12.0-beta01 — 25 Oct 2026

- Back gestures show where they'll take you: swipe from the screen edge and the current screen slides away with your finger, revealing the screen behind it. Release to go back — or slide back to change your mind. Gesture navigation on Android 13 and newer; buttons and older devices keep the usual instant back.

### Nazo 11.0 — 13 Oct 2026

- Sound styles: choose Chime, Arcade, Marimba or Bell for every sound in the app.
- Press and hold your profile picture to see it full size; the picture picker also gains an Emoji tab.
- Quiz questions show which anime they are about.
- All 15 accent colours now meet accessibility contrast in both themes; buttons use the app font, and Settings state reads honestly.
- Home, play and results screens tidied: clearer order, the question leads, and results celebrate behind the score instead of over it.
- Backup & Restore reports its progress inline, includes your profile picture in backups, and restores now refresh the whole app immediately.
- Nazo respects Android's "Remove animations": the drifting background stands still and celebration confetti stands down.
- Fixed: no more "Not quite" flash after a correct answer, Survival hearts drop instantly, the daily streak resets when you miss a day, the Daily Challenge stays identical all day, broken AI replies are rejected instead of scored, and pop-ups survive rotating the screen.

### Nazo 10.0 — 15 Sep 2026

- Profile pictures from the system photo picker or a pasted link, with a preview before you accept.
- Links to a photo's page work too — Nazo finds the actual image instead of rejecting the link.
- Crop your profile picture with a draggable square box; your original photo is never modified.
- New About section: changelog, licence, third-party libraries and a credits page.
- Send feedback now opens a pre-filled GitHub issue form, with email still available.
- Tap the daily streak flame for your current and best streak, quizzes played and today's status.
- Backup and Restore are usable in landscape — the confirmation buttons were previously off-screen.
- Fixed bottom sheets juddering when flung to the top of the screen in landscape.
- Buttons share one visual language, so a destructive action never looks like a cancel.
- Nickname suggestions no longer repeat, and fall back instantly when offline.

### Nazo 9.0 — 10 Sep 2026

- Landscape mode across the whole app, with a vertical nav rail and two-pane quiz, results, guessing and settings layouts.
- Fixed badly discoloured guessing-game images — the app was downloading a low-quality thumbnail instead of the original artwork.
- Reveal effects are drawn over the mystery image instead of being baked into it, so the picture is no longer damaged.
- Auto-crop is gentler: it frames the character rather than zooming into the face.
- Bottom sheets scroll properly in landscape instead of cutting off their lower options.
- The Settings back button now leaves in one press instead of replaying every screen you visited.
- In-app update notes show a written summary instead of a raw commit list.

### Nazo 8.0 — 6 Sep 2026

- Offline mode is now a real switch you control, and it always reflects the actual state.
- Quiz, Survival and Versus fall back to the local question bank when the network is down instead of failing.
- Removed the connectivity popup that appeared on startup.
- Releases are restricted to an author allowlist.

### Nazo 7.0 — 2 Sep 2026

- Redesigned the floating bottom navigation bar.
- Fixed share-card stat rows overflowing the card and colliding with the footer.
- Added the screenshot gallery to the project README.

### Nazo 6.0 — 1 Sep 2026

- Much better guessing-game images: franchise-aware character matching, plus AniList, Jikan and Kitsu as sources.
- Cosplay and real-person photos are rejected by an on-device image check.
- Questions no longer repeat within a session, in either game mode.
- On-topic fallback images replace blank placeholders.

### Nazo 5.0 — 31 Aug 2026

- Guessing games now feed the statistics screen and your level.
- Pixel Reveal starts fully obscured instead of briefly showing the answer.
- Smaller release builds through minification and resource shrinking.

### Nazo 4.0 — 29 Aug 2026

- Ambient background redesigned with seven distinct particle shapes.
- Statistics screen animates its numbers with count-ups.
- Provider cards show animated status.
- Subtle outlines added to cards across About, Appearance and the nav bar.

### Nazo 3.0 — 28 Aug 2026

- Real backup and restore to a file you choose, plus scheduled automatic backups.
- Backup files are validated before anything is overwritten.
- Version numbers shown in the app are now taken from the build itself.

### Nazo 2.0 — 26 Aug 2026

- System back now pops one screen at a time, with double-back-to-exit on Home.
- Floating navigation bar, with a toggle to turn it off.
- Refined the floating-particles background.

### Nazo 1.0 — 26 Aug 2026

- First release.
- Accent colours are full palettes that theme the entire app.
- AI-generated quizzes using your own provider key, with a local question bank as a fallback.
