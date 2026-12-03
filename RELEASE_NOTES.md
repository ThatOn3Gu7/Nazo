# Nazo release notes

This is Nazo's single living release ledger. **Next release** collects concise,
timestamped reminders as player-visible work is completed. At release time those
reminders are rewritten into the handwritten GitHub notes and in-app changelog,
then archived below; there should be no per-version release-note files.

## Next release

### 2026-11-04 UTC

- **Fixed** — If a configured AI provider cannot generate a profile nickname, the editor now keeps the current name, identifies the failed provider, and offers Nazo's local generator in one tap without requiring a trip to Offline mode. That local option now stays available for repeated suggestions throughout the current edit session, while refresh remains available to retry the provider; the complete recovery area also fades and expands into place instead of making the sheet jump.

- **Improved** — Focused Home now animates the Recent topics row away while its topic field is active, giving the default or filtered suggestion tray one clear space; Recent topics returns when focus ends, and Classic Home remains unchanged.

- **Improved** — Recent-topic selection now relies on its highlighted fill, border, and text instead of adding a redundant check mark. Choosing a recent topic highlights that choice immediately while its name types into the field, and choosing either a recent topic or autocomplete suggestion keeps the cursor at the trailing edge of every bounded Unicode-safe frame before committing it; Remove animations applies the choice immediately.

- **Improved** — Home's game-mode sheet now gives Cancel the standard outlined secondary treatment, while Streak & routine groups momentum, shield protection, and routine choices into aligned bordered tables instead of loose labels and values.

- **Improved** — Recovery Mode now opens directly with its clear failure heading and report-first content instead of repeating status in an “App stopped · Report ready” pill.

- **Improved** — The app navigation now slides beneath the attached system edge when a full-screen destination hides it and reverses smoothly from its current position during rapid navigation; reduced motion remains immediate. Floating landscape navigation also keeps system insets outside its capsule, giving the selected Home and Settings pills matching edge spacing. Switching Home and Settings now moves one elastic highlight between their measured positions in both portrait bars and landscape rails instead of fading separate fills in and out.

- **Improved** — The predictive-back destination cue now waits out quick everyday back flicks instead of flashing unnecessarily. When a gesture is held for its preview, the cue grows from a small dot into its complete “Back to …” label, then reverses through the same shape and fades only after the gesture is committed or cancelled instead of disappearing on release.

- **Fixed** — Next for you now balances its compact status row: Offline practice stacks into two short lines, a guaranteed gutter separates it from Daily cleared, and Daily cleared combines score, XP, and challenge set into one traveling detail line beneath its heading. Both badges now share a similar two-line height; reduced motion keeps overflowing details still with an ellipsis.

- **Fixed** — Quiz progress milestones now derive their dot, label, flame, check, and miss colors from the active palette and measured contrast instead of assuming black or white content. The halfway marker, final “F,” and related gameplay status icons remain readable in both monochrome themes and every other accent.

- **Fixed** — Long AI provider and model names on the quiz-generation card now stay together on one status line. Overflowing names travel horizontally when motion is allowed and use a stable ellipsis when reduced motion is active.

- **Added** — Appearance now places an experimental painter’s palette beside the default accent. Its scroll-safe studio provides separate light and dark recipes, a live interface preview, a visual color tray, and validated `#RGB` or `#RRGGBB` input for accent, canvas, cards, ink, success, and error colors. Nazo derives the supporting shades, corrects unsafe contrast, saves both recipes with Appearance backups, and carries the chosen custom accent into the widget and Recovery Mode.

- **Improved** — The Custom Palette Studio now glides its highlight between light and dark recipes, smoothly morphs the miniature interface through semantic palette changes, and adds an app-themed visual picker for dragging through saturation, brightness, and hue while keeping color trays and manual hex entry available. Its tray entry is a circular multicolor wheel with a clear eyedropper center, matching the neighboring swatches while signaling the broader choice. Android Remove animations still applies every preview change immediately.

- **New** — Settings now opens search from a top-right magnifying glass that animates into a focused field and reverses on close or Back. Live multi-word and everyday aliases return the actual matching control—with its Settings path—across offline mode, reminders, provider/API/model configuration, Appearance, Accessibility Studio, and Backup & Restore. Selecting a result navigates in phone or landscape list-detail layouts, centres that control whenever the available scroll range permits, and briefly outlines its edges; bottom-most controls settle at the nearest reachable position, provider results expand first, and Remove animations remains respected.

- **Improved** — Quiz launches now use one explicit coordinator from source selection to play: local preparation, cache lookup, provider generation, manual retry, automatic alternate-model fallback, source-specific success, failure, and cancellation are distinct tested states. Monotonic attempt identities prevent cancelled or superseded provider responses from opening a stale quiz, changing models starts a clean retry, leaving Loading cancels its work, and instant Daily, Practice, mistake-rematch, Challenge Pack, and Blitz decks report the same Local source contract.

- **Improved** — AI quiz questions now pass a deterministic quality score before cache or play. Nazo removes malformed placeholders, missing explanations, ambiguous or context-free wording, leaked answers, meta or overlapping options, obvious correct-answer formatting/length clues, exact duplicates, and near-rewordings of the current or recent deck. A small bounded candidate surplus replaces rejected items without another request, Adaptive and Category Climb retain balanced tiers, finale questions keep their final slot, incomplete batches use the existing alternate-model/local recovery, and older cached decks are re-checked before use.

- **Improved** — Generated-quiz caching now has explicit freshness and offline rules. A recent mostly-unseen exact setup opens instantly for 30 minutes; completed, heavily seen, expired, or differently modeled setups regenerate online for variety. Up to 20 quality-checked decks survive process restarts outside backup data, and exact saved setups—including custom topics—remain available for offline fallback for up to 30 days before the packaged local bank takes over.

- **Improved** — Gameplay completion now uses a durable on-device event ledger before an active run is cleared. Quiz and Guessing statistics, bonus XP, Daily rewards, Challenge Pack progress, records, rival ghosts, streak milestones, and level progression replay safely after process interruption without counting the same session twice; restored Daily runs retain their original calendar date, corrupt ledger data repairs locally, and transient session events remain outside backup and device transfer.

- **Added** — Unexpected uncaught errors now open an isolated, report-first Recovery Mode instead of leaving players without context. The failure summary and complete selectable, credential-redacted report are visible immediately—not hidden behind a disclosure—and the screen now follows Nazo's saved light/dark/system mode and accent with one cohesive Material surface hierarchy. Copy remains beside the report; Restart and Close sit side by side above secondary ZIP sharing. Nothing uploads automatically, reports stay outside backup, and debug/workflow snapshots expose a confirmed one-tap crash test in About while production releases hide that dangerous control.

- **Improved** — Quiz, Survival, Sudden Death, Confidence, Blitz, Versus, and Guessing timers now share one lifecycle for starting, pausing, resuming, answering, expiring, and recovering after Android stops the app. Quit confirmations preserve the exact visible time without extending a clock twice, answered reveals keep their scoring value, Guessing still waits for its image before starting, Timer Assist remains mode-accurate, and an expiration restored at zero can grade or finish only once.

- **Improved** — Every Daily Ladder now shows a compact versioned challenge code on Home and Results. Matching codes identify the same exact questions and option order across supported devices—even after a run is restored or crosses midnight—while collection order and platform random-number behavior can no longer silently change a set; the same reproducible contract also defines stable Monday-to-Sunday sets for testing and future weekly tooling.

- **Improved** — About now includes a private, copyable Performance budget report for startup, frame smoothness, image memory, foreground battery context, and reduced-motion compliance. The measurements remain process-local and outside backup, image caches have an explicit memory ceiling, crash reports receive only a bounded summary, and Battery Saver now settles decorative motion just like Accessibility Studio or Android Remove animations—including previously continuous loading, streak, Daily, backup, and preview effects.

- **Improved** — Long-form details, editors, media previews, recovery choices, gameplay quit actions, backup/restore confirmations, and profile cover removal now use one scroll-safe bottom-sheet hierarchy in portrait and landscape. Compact confirmations that intentionally sit above an existing sheet remain dialogs, avoiding stacked drag surfaces and preserving Cancel-to-return behavior.

- **Improved** — Gameplay on tablets, desktop-sized windows, and other wide displays now uses a centered shared frame: mode/progress information can occupy a broader chrome lane while questions, answers, mystery images, explanations, and sticky actions stay within a narrower aligned reading width. Phone layouts and landscape pane/action alignment remain unchanged.

- **Improved** — Recent-topic pills now rely only on their existing border-shape morph for press feedback, removing the competing dark pressed overlay without changing selection, accessibility, or any other chip style.

- **Improved** — Active Quiz, Daily, Survival, Sudden Death, Confidence, Blitz, Versus, Challenge Pack, and Guessing play now share one compact gameplay header: mode/source leads, question or round progress stays on the same line as right-aligned player, score, timer, and landscape hint actions, and topic context yields safely below. Mode panels reserve their space for unique information such as lives, pressure, calibration guidance, and turn state instead of duplicating common metrics.

- **Improved** — Removing a saved setup from Play Library now fades that card out while the remaining portrait list or landscape grid glides smoothly into the released space. Android Remove animations still updates the collection immediately.

- **Improved** — Play Library’s stacked landscape rail now uses the same elastic traveling highlight as its portrait tabs, moving vertically between Curated and My Collections instead of replacing separate backgrounds.

- **Improved** — Difficulty, question/round length, and Play Library section selectors now share one physical highlight that stretches toward its destination, glides between equal segments, and settles back into place instead of fading between separate buttons. Android Remove animations still changes selection immediately.

- **Fixed** — The landscape Next/Finish button now keeps an inner horizontal gutter inside its answer-pane sheet, so the button edge no longer touches the highlighted surface edge.

- **Improved** — Saved setups now use compact, complete labels such as “Naruto · Hard · 10” in Classic Home and Play Library. Mode-specific presets retain the meaningful variant and length—including Climb, Guessing, Survival, Sudden Death, Confidence, Blitz, Reverse, and Versus—without repeating ordinary Quiz wording.

- **Fixed** — In landscape quiz play, the sticky Next/Finish background sheet now belongs only to the answer pane instead of stretching beneath the question pane.

- **Improved** — After an answer is graded, Next or Finish now settles into a persistent bottom action zone instead of waiting below the complete scrolling answer stack. The zone reserves its own space so explanations remain fully readable, aligns with the answer pane in landscape, preserves every Daily, Boss, Survival, and Sudden Death ending label, stays absent from Blitz auto-advance, and appears immediately for restored or reduced-motion grades.

- **Improved** — Guessing rounds now use the same connected answer flow as Quiz: wrong choices stay clearly marked, the correct choice owns a tethered round explanation, typed answers receive matching wrong/correct rows, and Next Round or See Results settles into a persistent bottom action zone outside the scrolling mystery content in portrait and landscape. Restored or reduced-motion rounds reveal the complete state immediately.

- **Improved** — Results now use one compact action hierarchy across Quiz, Daily, special modes, Guessing, and Versus. Review, Home, Share, and any alternate replay balance into one short row or a two-by-two grid instead of stacking as full-width bricks, while exact-miss practice or the best replay/return action stays filled, full-width, and thumb-ready at the bottom. Short utility wording, retained privacy guidance, clear icons, haptics, and two-line support keep every destination readable while substantially shortening the screen.

- **Improved** — Statistics now shares a theme-aware 4:5 progression and collection card instead of the legacy level snapshot. The static PNG includes level title and XP progress, headline play stats, unlocked badge highlights, collectible titles, Bronze/Silver/Gold crowns, personal-best history, top mastery, and the current weekly rhythm, with visible preparation/retry feedback and no profile, question, or answer content.

- **Added** — Home now keeps a compact newest-first row of the six most recently played topics in small pills beneath its editable topic field in both focused and Classic layouts. A tap reuses the topic without retyping, the current choice stays visibly selected, Quiz and Guessing completions update the same restart- and backup-safe trail, and restored blanks, unknown placeholders, or casing duplicates cannot crowd the row.

- **Improved** — Questions now carry one deterministic content ID across built-in and AI decks, cache entries, recent-history checks, missed-question practice, Reverse Quiz transformations, and process restoration. Unicode, case, punctuation, apostrophe, and whitespace variants resolve consistently while identical generic prompts from different anime remain distinct; existing text-only history backups continue to load conservatively.

- **Improved** — Every Home mode now declares one offline capability contract: whether it has packaged questions and whether online play requires AI, prefers AI with a local fallback, or always stays local. The same deterministic route now controls Home validation, launch labels and portals, question-mode starts, and Guessing retry/prefetch behavior, keeping Offline, disconnected, missing-provider, and ready-AI decisions consistent without changing gameplay.

- **Improved** — Home now validates a custom setup before launch in both its focused and Classic layouts. Guessing and AI-generated modes explain missing connectivity, provider keys, or models beside provider status, while Offline, Blitz, and local-fallback modes mark unsupported typed topics directly at the topic field, offer suggested or mixed recovery, and keep the start action disabled until the setup can work. Validation cards retain their copy through coordinated fade-and-size exits, field and status states settle with them, and Remove animations remains immediate.

- **Added** — After seven quiet days, Home now offers one concise Welcome Back sheet with an honest recap from private Weekly Recap aggregates and saved mastery, plus the same easy next action already selected by personalized Home guidance. It never warns about a lost streak or asks players to catch up, works entirely on device, carries its acknowledgement through normal backup, and stays out of the way after either action or dismissal until a genuinely new return period.

- **Added** — Topic Mastery Map cards now award Bronze, Silver, and Gold crowns from sustained answer volume, overall accuracy, recent recall, confidence, and misconception-free evidence. Every card shows the next exact threshold and the maintenance rule; because crowns remain evidence-based, slipping recent recall can lower a tier without changing lifetime totals.

- **Added** — The Home streak detail now lets players choose a Daily, any-3-days-a-week, or Weekend routine. Existing private activity days drive weekly progress, personalized Home guidance waits for the selected routine’s real opportunity window, Weekend weekdays stay quiet, the choice travels in backup, and switching never erases classic daily-streak records or consumes shields.

- **Added** — Home can now offer a gentle five-question Topic Comeback when a once-familiar subject has been quiet for at least a week. The suggestion derives only from existing mastery and private dated recap aggregates, never lowers earned confidence, yields to streak, mistake, Daily, and current weak-topic priorities, and stays absent when there is not enough dated evidence.

- **Added** — Statistics now keeps a bounded, newest-first Personal Best Timeline for strict accuracy gains, fastest perfect-run average pace within the same mode/difficulty/length setup, Survival and Sudden Death runs, Blitz scores, and meaningful streak thresholds. The expandable history stores no question content, survives restart, and travels in the existing personal-records backup.

- **Improved** — Statistics now surfaces the closest locked achievement with its exact current count and progress bar, while every ordinary locked badge announces that progress to accessibility services and still opens its full requirement detail. A dedicated spoiler-safe rule keeps deliberately hidden conditions out of previews instead of leaking their counts.

- **Added** — Levels now unlock a permanent catalog of optional profile titles instead of stopping at an empty number. Appearance shows every requirement, the next reward, and a non-spendable equip choice; Profile displays the selected badge, Results names newly reached titles, locked or retired saved values fall back safely without being destroyed, and the selection travels with existing appearance backups.

- **Added** — **Weekly Learning Recap** turns the last seven days into a private, rolling learning story: active days, games, answers, accuracy, a seven-day rhythm, comparison with the previous week, strongest and improving topics, a humane focus area, and one useful five-question Adaptive next step. Nazo stores only four weeks of small on-device daily totals—never question text—includes them in statistics backups, updates after every completed game, and treats an inactive week without guilt or catch-up pressure.

- **Added** — The new **Topic Mastery Map**, opened from Statistics, turns durable accuracy, recent direction, repetition, and Confidence Mode evidence into an action-first view of every tracked subject. Search or filter by Strong, Improving, Building, and Needs practice with smoothly settling topic cards and a crossfading result summary, inspect the evidence behind each signal, follow a recommended next topic, and launch a five-question Adaptive practice run in one tap. Topic identities now remain stable when an AI provider changes only capitalization or whitespace between games, and Android’s Remove animations setting keeps every map transition still.

- **Improved** — Replay-first Results now pair their rematch action with an explicit **Back to Home** button in Survival, Sudden Death, Confidence, Category Climb, Reverse Quiz, Blitz, and curated Challenge Packs, so returning Home never depends on knowing the system back gesture.

- **Added** — Reverse Quiz flips familiar trivia into an answer-first challenge: each clue reveals a correct answer and asks players to identify the question it solves. Local and AI source decks, cross-mode anti-repeat memory, per-difficulty timers and hints, exact process recovery, saved Collections, statistics, separate records, backups, dedicated replay/Results, mistake rematches, and privacy-safe sharing carry the mode end to end.

- **Added** — Category Climb turns one chosen theme into a visible four-tier journey from Broad Knowledge through Core Theme and Deep Cuts to Specialist. Local and AI decks are tier-calibrated, sparse offline themes borrow the nearest fair material without duplicates, and in-play tier progress, saved Collections, process recovery, statistics, backups, privacy-safe sharing, replay, and a separate personal best carry the mode end to end.
- **Fixed** — Mode-selection identity artwork now has a shared centered inset, keeping labels and symbols—including Confidence Mode’s **ANSWER → RATE** and **? ~ !** marks—balanced inside their containers.

- **Added** — Confidence Mode asks for **Guessing**, **Pretty sure**, or **Certain** only after an answer is locked and its timer stops, but before correctness is revealed. Dedicated calibration Results distinguish known answers, uncertain or lucky clears, acknowledged gaps, confidently held misconceptions, and hint-assisted evidence; those bounded signals now refine Topic Mastery and recommendations without changing answer truth, normal XP, accuracy, misses, or ordinary Quiz records. Local and AI finite launches, saved Collections, exact process recovery, backward-compatible statistics and backups, separate personal bests, accessibility settings, and privacy-safe result cards all carry the mode end to end.

- **Added** — Sudden Death brings a true one-strike hardcore run to Home: one wrong answer or timeout ends the streak, hints are disabled, every correct answer earns double answer XP, and durable personal records unlock dedicated first-run, five-streak, and ten-streak achievements. Its one-life state, process restoration, saved Collections, backups, Results rewards, and privacy-safe result cards preserve the same integrity and accessibility guarantees as Nazo's existing modes.

- **Fixed** — Update checks now identify Nazo explicitly to GitHub and fall back to GitHub's stable-release redirect when the public API is unavailable or its shared-IP rate limit is exhausted, instead of reporting a generic failure on otherwise working connections.
- **Fixed** — The default docked navigation bar now sits completely above Android's tappable three-button controls in portrait and landscape, while gesture-navigation devices retain the intentional edge-to-edge surface behind the gesture handle.
- **Improved** — Android's three-button navigation area now has an opaque background matched to the active Nazo theme, preventing app content from showing through behind the system buttons.
- **Improved** — Sound styles now play a one-off preview when selected even if Sound effects are switched off, while gameplay remains silent until effects are enabled.
- **Fixed** — Starting the first onboarding game with an empty topic now launches with a randomized popular anime instead of silently leaving onboarding without a game.
- **Improved** — Light and dark themes now sweep in from opposite top corners while accent palettes retain their smooth whole-app color morph; swatches and sun/moon selectors follow the wave without rapid-switch flicker or stuck animation frames.
- **Added** — Starting a ready local-bank challenge now expands the tapped button into a readable launch portal before revealing the first question; AI-backed quizzes and Guessing go directly to their existing Loading or preparation screen, while Remove animations stays immediate.
- **Improved** — The local launch portal now breathes through two larger counter-spinning wavy rings and collapses on one stable drawing layer, while the first question settles behind it before starting decorative motion for a smoother reveal.
- **Improved** — Daily Challenge and Practice Your Misses now use the same direct-to-question launch portal, and answer feedback follows one restrained rhythm from the chosen option through grading and explanation to the Next action; Remove animations reveals the full result immediately.
- **Improved** — Quiz, Survival, Blitz, Daily, and practice completions now tell a short results story: the score lands first, time, accuracy, and average pace follow, earned XP and milestones gather into one reward chapter, then the actions arrive; Remove animations shows the complete summary immediately.
- **Added** — Results with wrong answers now lead with a one-tap mistake rematch that retries only the questions missed in that completed run, works without generation or a network connection, and keeps correctly retried questions graduating from Practice Your Misses.
- **Added** — Progression & Insights now includes Topic Mastery: confidence grows from accuracy and repeated exposure, recent answers identify improving or slipping topics, and compact Strong, Improving, Needs work, and Building signals turn long-term learning into something visible without discarding existing statistics.
- **Improved** — Daily Challenge is now a visible three-stage ladder: two Easy Warm-up questions lead into two Medium Climb questions and one Hard Summit, with the current stage shown throughout play and a definitive ladder-clear summary at the finish.
- **Added** — Quiz now offers an Adaptive difficulty that starts from existing topic mastery, raises the target after sustained fast and accurate answers, eases it after misses or timeouts, accounts for hint use, and explains its current and final calibration without changing Daily or special-mode rules.
- **Added** — Home can now save up to eight favorite challenge collections across Quiz, Guessing, Survival, Blitz, and Versus, restore every meaningful setup field with one tap, remove outdated entries, deduplicate repeated saves, and carry the collection through backup and restore.
- **Improved** — Collection cards now enter, rearrange, and leave without abrupt layout jumps, while loading one visibly applies its mode, progressively types its topic, then selects difficulty and length instead of changing the entire setup in one frame.
- **Added** — Standard finite Quiz runs now reserve an elevated final Boss question, introduce it with a distinct finale state, and award a durable +20 XP clear bonus without inflating accuracy, records, question totals, or special-mode scoring; generated, cached, local, Adaptive, restored, and backed-up progression paths preserve the same contract.
- **Added** — Home now surfaces one personalized “Next for you” action: protect a live streak with the Daily Ladder, retry outstanding misses, strengthen a recently weak topic, or continue a recent topic through a prepared five-question Adaptive run. Daily status remains one tap away when another action takes priority, duplicate practice actions collapse, and the existing Home length does not gain another full section.
- **Added** — Every five completed games now earns a streak shield, with an inventory capped at two. Shields automatically cover missed days only when they can preserve the entire gap, never spend on clock changes or an already-broken streak, appear in completion rewards and the existing streak detail, and remain durable through restart and portable backup without payment or notification pressure.
- **Improved** — Quiz, Daily, Adaptive, Practice, Survival, Blitz, Guessing, and Versus results now export a polished theme-matched 4:5 image without freezing Results. Cards use fixed result-only fields, omit profiles, typed topics, questions, and answers, explain that privacy boundary before sharing, and report preparation failures instead of silently doing nothing.
- **Added** — Finite Quiz setups now save a bounded local best score-and-time ghost automatically. Repeating the exact topic, difficulty, and length shows the target on Home, races its projected pace during play, compares both runs at Results, and replaces the target only with a higher score or an equally accurate faster finish. Friendly rivals require no account or live opponent, survive process restoration, and travel in backup/restore.
- **Added** — Settings now includes an Accessibility studio that centralizes reduced motion, enhanced 7:1 text contrast, Standard/Large/Extra large text, standard/50%-longer/double gameplay timers, haptic feedback, sound effects, and sound style. Android font scaling and Remove animations remain authoritative, Blitz preserves its competitive 60-second rule, and every assist persists locally and travels through backup/restore.
- **Added** — Home now offers four curated offline challenge packs—Shinobi Legacy, Grand Line Odyssey, Titan Frontlines, and Hashira Trial—with fixed quality-reviewed question lineups, distinct play and result identity, durable best scores, completion counts, perfect-pack mastery, process-safe recovery, and portable progress in backup/restore. Packs remain separate from player-saved Collections and can be replayed directly from Results.
- **Improved** — Home is now a focused launchpad: mode, topic, difficulty, length, saving, rival status, and Start share one compact game builder before recommendations. Curated packs and saved Collections move to a polished one-tap Play Library, keeping reusable content organized without pushing the core setup onto a second page. Topic suggestions now retain a clearly highlighted, readable treatment in light themes.
- **Added** — Accessibility Studio includes an opt-in Classic Home layout for players who prefer the familiar scrolling shelves. The focused launchpad remains the default, while Classic restores on-page Challenge Packs, Collections, staged Collection loading, and the original setup flow.
- **Improved** — Advancing between questions now uses one restrained stage rhythm: progress settles first, followed by the prompt, answer group, and timer. The sequence affects only later questions, preserves the existing first-screen transition, remains measurement-stable in portrait and landscape, and paints immediately for restored or reduced-motion states.
- **Improved** — Answer explanations now grow from the graded answer itself instead of appearing as a detached card. Wrong picks explicitly name the correct answer, timeouts tether to the revealed correct option, and the final action remains predictably after the complete answer group in portrait and landscape.
- **Added** — About → Updates & Settings can now browse recent successful GitHub Actions snapshots, show their branch, commit, and availability, then download, extract, verify, and hand a compatible signed release APK to Android’s installer. A rolling public mirror avoids GitHub’s account-only Actions download endpoint, the newest 30 snapshots remain selectable, and a 15-minute disk cache prevents repeat catalog requests whenever About is reopened. Unavailable runs offer an explicit newest-available or stable/beta fallback instead of silently substituting another build, and installed snapshots identify their exact workflow commit in About.
- **Fixed** — Nazo now removes app-owned stable, pre-release, and workflow-snapshot installer APKs only after Android confirms that Nazo was successfully replaced. Cancelled or failed installs keep their verified APK available for retry, and a launch-time package timestamp check safely covers delayed replacement broadcasts.
- **Improved** — Finite quiz progress is now a readable path with persistent flame markers for earned combo points, a halfway waypoint, a final-question marker, and a distinct Boss finish. The markers preserve existing grading and reduced-motion behavior and expose reached or upcoming status to accessibility services.
- **Improved** — Combo feedback now burns instead of bouncing: the question seal carries one smoothly flickering ranked flame and an ember-lit edge, while earned 2×, 6×, and 10× timeline milestones return to balanced opaque badges with one static flame each and increasingly hot colors. Remove animations keeps the same clear hierarchy in a settled state.
- **Fixed** — Advancing after scrolling through a tall graded question now restores the portrait page smoothly before the next question transition, and the Friendly Rival panel joins the progress-stage entrance instead of snapping abruptly into view. Final actions and landscape’s independent panes remain immediate.
- **Improved** — Moving between Updates and the workflow-build browser now lets each sheet finish its exit before the destination enters. Downloads reveal their progress panel smoothly, refresh keeps cached runs visible behind an animated status, and refreshed or newly scrolled-to build cards settle in with a quick entrance instead of popping into place.
- **Improved** — Landscape quizzes now prioritize two independently scrollable, full-height question and answer panes, move hints into the compact header, and combine finite-run progress with Friendly Rival status so secondary chrome no longer crowds out play.
- **Improved** — Play Library now uses a compact left navigation rail in landscape while preserving portrait tabs. The rail starts directly beneath the Back control instead of floating midway down the screen, Curated packs use the wider stage cleanly, and Collections reorganize into an adaptive card grid without changing any play, load, or removal action.
- **Added** — Timed gameplay now builds a subtle edge field as the clock runs low, then strengthens its glow, corner brackets, timer ring, and optional pulse through the final five seconds. Shape and thickness keep urgency readable without color, and Remove animations retains a clear settled warning.
- **Added** — Quiz, Survival, Blitz, Versus, and Guessing now carry quiet mode-specific atmosphere behind play: calm breathing halos, a life-sensitive danger heartbeat, speed trails, opposing player-side glows, and mystery focus rings. These effects never block input, settle while gameplay dialogs are open, and remain recognizable as motion-free stills when Remove animations is enabled.
- **Improved** — A missed or timed-out Survival answer now carries its lost heart down from the life row into the tethered question outcome before the remaining lives settle. The outcome states exactly how many lives remain or that the run has ended, while restored and Remove animations states render immediately without replaying the transfer.
- **Improved** — Versus now hands the phone from Player 1 to Player 2 with a directional slate-to-accent wipe, a one-way arrow, and matching rail emphasis instead of an ambiguous static swap. Player 1’s score remains secret, the existing screen navigation stays intact, and Remove animations shows the settled Player 2-ready state immediately.
- **Improved** — Loaded Guessing artwork now resolves through a short top-to-bottom materialization veil instead of replacing the fetching state in one hard frame. The established image source, single software decode, optional crop, and blur/pixel reveal paths remain unchanged; failed images still use the existing placeholder, and Remove animations settles immediately.
- **Improved** — Quiz, Daily, Survival, Blitz, Challenge Pack, and Guessing results now gather the XP already earned with new levels, records, bonuses, streak shields, and achievement badges into one compact reward constellation. The summary remains presentation-only, keeps existing reward totals and persistence unchanged, and settles immediately when animations are removed or Results is reconstructed.
- **Fixed** — Standard Quiz, Adaptive, and Practice results now label their real destination as **Back to Home** with a Home icon instead of promising **Play Another Quiz** with a replay icon while performing the same home navigation. Survival, Blitz, and Challenge Pack retain their genuine replay actions.
- **Improved** — Newly unlocked achievements now land in Results as one focused stamped plaque with a single optional tactile impact, then settle permanently into the reward summary. Multiple achievements share that one moment instead of multiplying effects, reconstructed Results do not replay it, and Remove animations shows the completed stamp immediately.
- **Added** — Predictive-back swipes now name the destination being uncovered, fading a compact “Back to …” cue in with the same progress-scrubbed screen transition so the gesture's destination is clear before release.
- **Fixed** — Play Library now participates in the app's shared predictive-back preview instead of intercepting the system gesture and immediately returning Home; its toolbar Back control and ordinary back behavior remain unchanged.
- **Improved** — Empty and completed states now carry small theme-aware illustrations instead of disappearing or relying on plain text: a clear Practice deck, first-visit Progression history, missing AI provider setup, and the completed Daily Ladder each receive their own static visual and useful next-step copy.

## Release archive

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
