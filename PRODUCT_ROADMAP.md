# Nazo product roadmap

A quick-reading backlog for future Nazo work. It keeps the full 74-idea set in one place; it is a direction, not a promise or release schedule.

## Legend

- **★** — strongest recommendation
- **P0** — build first · **P1** — high value · **P2** — worthwhile · **P3** — explore later
- **S** — small · **M** — medium · **L** — large

## Recommended first batch

Build these in order because they form one clear journey from launch to learning:

- **#1 Quiz-launch portal** — connect local-ready starts on Home—including Daily Challenge and Practice Your Misses—to the first question without duplicating AI Loading. **Implemented.**
- **#2 Answer choreography** — make every answer feel immediate and clear. **Implemented.**
- **#3 Animated results story** — turn completion into a satisfying summary. **Implemented.**
- **#4 Instant mistake rematch** — convert errors into one-tap practice. **Implemented.**
- **#5 Topic mastery foundation** — make long-term learning visible. **Implemented.**
- **#6 Smart Daily ladder** — turn the Daily into a visible Easy-to-Hard path with a clear finish. **Implemented.**
- **#7 Adaptive difficulty** — tune upcoming questions from accuracy, pace, hints, recent misses, and topic mastery. **Implemented.**
- **#8 Quiz collections** — save and quickly restore favorite topic, mode, difficulty, and length combinations. **Implemented.**
- **#9 Boss question** — end selected finite runs with a higher-value question that feels like a finale. **Implemented.**
- **#10 Personalized Home focus** — surface the best next action from streaks, misses, and recent topics. **Implemented.**
- **#11 Streak protection token** — earn limited protection through play rather than notifications or payment. **Implemented.**
- **#12 Shareable result card** — export a polished result image without exposing profile or quiz content. **Implemented.**
- **#13 Friendly rival ghost** — race a saved local score-and-time profile without live multiplayer. **Implemented.**
- **#14 Accessibility studio** — centralize motion, contrast, text size, timer, haptic, and sound assists. **Implemented.**
- **#15 Curated challenge packs** — ship themed, quality-reviewed offline sets with their own identity and progress. **Implemented.**

---

## Best ideas

1. **★ Quiz-launch portal** — **P0 · M** — Expand a ready local-bank Start button into the first question; let AI use its dedicated Loading flow.
2. **★ Answer choreography** — **P0 · M** — Give selection, grading, explanation, and Next one clean visual rhythm.
3. **★ Animated results story** — **P0 · M** — Reveal score, accuracy, speed, XP, and rewards in a short sequence.
4. **★ Instant mistake rematch** — **P0 · S** — Add a Results action that immediately quizzes only the missed questions.
5. **★ Topic mastery foundation** — **P0 · L** — Track confidence by topic and show what is strong, weak, or improving.
6. **★ Smart Daily ladder** — **P1 · M** — Offer a short daily path with escalating difficulty and a clear finish.
7. **Adaptive difficulty** — **P1 · L** — Adjust upcoming questions from accuracy, speed, hints, and recent misses.
8. **Quiz collections** — **P1 · M** — Let players save favorite topic, mode, difficulty, and length combinations. **Implemented.**
9. **Boss question** — **P1 · M** — End selected runs with a higher-value question that feels like a finale. **Implemented.**
10. **Personalized Home focus** — **P1 · M** — Surface the best next action from streaks, misses, and recent topics. **Implemented.**
11. **Streak protection token** — **P2 · M** — Earn limited protection through play rather than notifications or payment. **Implemented.**
12. **Shareable result card** — **P1 · M** — Export a polished result image without exposing personal data. **Implemented.**
13. **Friendly rival ghost** — **P2 · L** — Race a saved score-and-time profile without requiring live multiplayer. **Implemented.**
14. **Accessibility studio** — **P1 · M** — Centralize motion, contrast, text size, timer, haptic, and sound assists. **Implemented.**
15. **Curated challenge packs** — **P2 · L** — Ship themed, quality-reviewed sets with their own identity and progress. **Implemented.**

## Animation and visual improvements

16. **Button-to-card continuity** — **P1 · M** — Morph source controls toward their destination card where it improves orientation. **Dropped after visual review; the existing screen transitions are clearer.**
17. **Question-stage entrance** — **P1 · S** — Bring in progress, prompt, answers, and timer with restrained timing offsets. **Implemented.**
18. **Explanation tether** — **P1 · S** — Grow the explanation directly from the graded answer instead of inserting a detached block. **Implemented.**
19. **Progress path milestones** — **P2 · M** — Mark combo, halfway, final, and boss points on the quiz progress line. **Implemented.**
20. **Mode-specific ambient motion** — **P2 · M** — Give Quiz, Survival, Blitz, Versus, and Guessing subtle distinct background behavior. **Implemented.**
21. **Timer urgency field** — **P1 · S** — Shift edge glow and motion as time runs low without relying on color alone. **Implemented.**
22. **Life-loss choreography** — **P1 · S** — Move a lost Survival heart into the question outcome, then settle the remaining lives. **Implemented.**
23. **Versus handoff wipe** — **P2 · M** — Use player color and direction to make phone handoffs unmistakable. **Implemented.**
24. **Image-reveal materialization** — **P2 · M** — Make Guessing images resolve progressively rather than appear as a hard swap. **Implemented.**
25. **Reward constellation** — **P2 · M** — Let earned XP and badges gather into the final Results summary. **Implemented.**
26. **Achievement stamp motion** — **P2 · S** — Use one tactile stamp and settle instead of generic confetti everywhere. **Implemented.**
27. **Predictive-back destination cues** — **P2 · M** — Expose the title or identity of the screen being revealed during back gestures. **Implemented.**
28. **Contextual empty-state illustrations** — **P3 · M** — Add lightweight artwork for no misses, no history, no provider, and completed Daily states. **Implemented.**

## Game modes

29. **Mistake sprint** — **P1 · M** — A fast run made entirely from recent wrong answers. **Dropped as redundant with Next for you, Practice Your Misses, and Results rematches.**
30. **Sudden death** — **P2 · S** — One wrong answer ends the run; score is the correct streak. **Implemented with one life, no hints, double answer XP, records, and dedicated achievements.**
31. **Confidence mode** — **P2 · M** — Answer, then rate confidence so lucky guesses can be separated from mastery. **Implemented with pre-reveal Guessing / Pretty sure / Certain ratings, assisted-evidence weighting, calibration Results, mastery and recommendation signals, exact session recovery, and privacy-safe sharing.**
32. **Category climb** — **P2 · L** — Clear themed tiers from broad knowledge to specialist questions. **Implemented with four visible broad-to-specialist tiers, tier-calibrated local and AI deck construction, finite-run recovery, saved Collections, separate personal bests, and accessible in-play progress.**
33. **Reverse quiz** — **P2 · M** — Show an answer or clue and choose the matching question, character, or series. **Implemented as answer-first question matching with local and AI source decks, cross-mode anti-repeat memory, exact session recovery, dedicated Results and records, saved Collections, and privacy-safe sharing.**
34. **Timeline order** — **P3 · L** — Arrange events, arcs, releases, or transformations in the correct sequence. **Skipped by product decision; the current mode lineup is broad enough.**
35. **Connection chains** — **P3 · L** — Link characters, studios, powers, creators, or series through shared clues. **Skipped by product decision; the current mode lineup is broad enough.**
36. **Draft-and-duel Versus** — **P2 · L** — Players choose categories before alternating equal question sets. **Skipped by product decision; the current mode lineup is broad enough.**
37. **Co-op lives** — **P3 · L** — Two players share hearts and try to extend one local run. **Skipped by product decision; the current mode lineup is broad enough.**
38. **Weekly gauntlet** — **P2 · L** — A seeded multi-stage challenge that stays comparable for the whole week. **Skipped by product decision; the current mode lineup is broad enough.**
39. **Mystery topic** — **P2 · M** — Hide the topic until clues across several questions reveal it. **Skipped by product decision; the current mode lineup is broad enough.**
40. **Speed sorting** — **P3 · L** — Drag items into groups under a short timer with accessible tap controls too. **Skipped by product decision; the current mode lineup is broad enough.**
41. **Study mode** — **P1 · M** — Remove score pressure, allow reveal-first learning, and repeat weak material. **Skipped by product decision; the current mode lineup is broad enough.**

## Progression and retention

42. **★ Topic mastery map** — **P0 · L** — Build the durable topic-level model needed by practice and recommendations. **Implemented with canonical topic identities, an action-first full map, motion-aware status/search filters, evidence and trend detail, a recommended next topic, and one-tap five-question Adaptive practice.**
43. **Weekly learning recap** — **P1 · M** — Summarize play, improvement, weak topics, and one suggested next step. **Implemented as a private rolling seven-day recap with four weeks of bounded daily aggregates, previous-week and topic comparisons, a gentle empty week, one recommended Adaptive practice action, Statistics integration, and backup-safe persistence.**
44. **Meaningful level rewards** — **P1 · M** — Unlock visual choices, challenge variants, or titles rather than empty numbers. **Implemented with a deterministic profile-title catalog derived from the existing XP level, explicit locked requirements and next reward in Appearance, durable backup-safe selection, safe legacy/locked fallback, equipped Profile badges, and named level-up notices in Results.**
45. **Badge progress previews** — **P1 · S** — Show exact progress toward locked achievements when it does not spoil them. **Implemented with a closest-locked badge preview, exact count and progress bar, accessible per-badge progress announcements, deterministic ties, and an explicit spoiler-safe policy that excludes hidden conditions from previews.**
46. **Personal best timeline** — **P2 · M** — Record notable accuracy, speed, Survival, Blitz, and streak milestones. **Implemented as a bounded, backup-safe Statistics timeline for strict accuracy improvements, fair same-setup perfect-run speed records, Survival/Sudden Death and Blitz bests, and meaningful streak thresholds, with newest-first dates and an expandable history.**
47. **Topic comeback goals** — **P2 · M** — Suggest a short return session when confidence in a past topic has decayed. **Implemented as a gentle five-question Adaptive Home recommendation derived from dated Weekly Recap aggregates and existing mastery: familiar non-weak topics become eligible after seven quiet days, estimated decay never rewrites earned confidence, and profiles without dated evidence receive no fabricated comeback pressure.**
48. **Flexible streak goals** — **P2 · M** — Let players choose daily, three-days-a-week, or weekend routines. **Implemented with backup-safe Daily, any-three-days, and Weekend choices in the Home streak detail; calendar-week progress counts existing private activity days, Home recommendations respect each routine’s real opportunity window, weekdays stay quiet for Weekend players, and changing goals never erases the classic best streak or spends shields.**
49. **Mastery crowns** — **P2 · M** — Award topic crowns from sustained evidence, with visible requirements and decay rules. **Implemented with Bronze, Silver, and Gold crowns on every Topic Mastery Map card, requiring progressively stronger answer volume, overall accuracy, recent recall, confidence, and zero misconceptions; the next threshold and maintenance rule stay visible, and crowns derive downward when recent evidence decays.**
50. **Collection titles** — **P3 · M** — Earn profile titles from varied accomplishments, not repetitive grinding.
51. **Seasonal archive, not pass** — **P3 · L** — Add optional themed chapters that remain playable after the season ends.
52. **Gentle return path** — **P1 · S** — Welcome returning players with a recap and easy next action, never guilt language. **Implemented as a once-per-return Welcome Back sheet after seven quiet days, combining private Weekly Recap aggregates and saved mastery with the existing personalized Home action; dismissing or starting the action records a backup-safe acknowledgement, while later activity can establish a new return period.**

## Layout and usability

53. **★ One-thumb Home priority** — **P1 · M** — Keep mode, topic, setup, and Start in a clear reachable sequence, with reusable packs and Collections organized in a separate Play Library. **Implemented.**
54. **Sticky quiz action zone** — **P1 · M** — Keep the graded answer’s Next action reachable without covering explanations. **Implemented with a reserved bottom action surface that appears only after grading and explanation choreography, spans the available width in portrait, aligns to the answer pane in landscape, and consumes layout space instead of overlaying learning content. Next, finish, Daily, Boss, Survival, and Sudden Death labels remain mode-accurate; restored and reduced-motion grades settle immediately, Blitz keeps auto-advance, scrolling still restores the next question to the top, and duplicate taps are guarded.**
55. **Preset chips with summaries** — **P1 · S** — Show saved setups as short labels such as “Naruto · Hard · 10.” **Implemented with compact, one-tap preset chips in Classic Home and the same summary identity in Play Library. Every label keeps the meaningful topic, mode variant, difficulty, and finite or fixed length while omitting redundant Quiz wording; Mixed, Climb, Guessing, Survival, Sudden Death, Confidence, Blitz, Reverse, and Versus remain distinguishable, long labels ellipsize safely, and loading/deletion stay accessible.**
56. **Recent topics row** — **P1 · S** — Offer a small, editable list below topic search instead of making users retype. **Implemented with one bounded newest-first trail shared by Quiz and Guessing results, persisted in statistics and backup, and exposed as compact pills beneath the editable topic field in both focused and Classic Home. One tap reuses a topic, the active choice is clear, and defensive trimming plus case-insensitive deduplication keeps restored data from crowding the row.**
57. **Unified gameplay header** — **P1 · M** — Standardize close, progress, score, timer, player, and mode hierarchy. **Implemented with one shared active-play header across Quiz, Daily, special question modes, Versus, Challenge Packs, and Guessing. Mode/source identity leads; question or round progress shares one compact line with right-aligned player, score, timer, and landscape hint actions; topic context follows and yields safely on narrow widths. Common score/timer/player data was removed from mode panels so Survival hearts, Confidence guidance, Blitz pressure, and Versus turn cards retain only their unique information; timer urgency and Remove animations remain respected.**
58. **Results action hierarchy** — **P1 · S** — Make Rematch, Practice misses, Review, and Home visually unambiguous. **Implemented across Quiz, Daily, practice, replayable special modes, Guessing, and Versus: each Results screen now has one filled primary action; exact-miss practice leads when useful, replay remains an accent-outlined alternative, Review and Back to Home share one quiet compact utility row when both apply, and Share follows the complete play/navigation group. Consistent labels, icons, haptics, two-line large-text support, and focused hierarchy tests preserve the same destinations while making their priority explicit.**
59. **Large-screen gameplay frame** — **P2 · M** — Constrain reading width while using side space for progress and mode information. **Implemented with one shared centered gameplay frame for active Quiz variants, Versus rounds, Challenge Packs, and Guessing. Wide-window mode/progress chrome can use a broader 960dp portrait or 1200dp landscape lane, while prompts, answer stacks, mystery images, explanations, preparing/error states, and sticky actions remain in a narrower aligned reading lane. Ordinary phones retain their existing fill behavior, two-pane landscape alignment stays intact, and deterministic width contracts cover both orientations.**
60. **Setup validation in place** — **P1 · S** — Explain unavailable topics/providers beside the relevant control before a launch fails. **Implemented with one deterministic Home preflight shared by the focused and Classic layouts: AI-only/provider-required modes explain missing connectivity, keys, or models beside provider status; every local-bank route marks unsupported typed topics at the field, offers suggested or mixed recovery, and disables launch until the setup is valid; retained-content fade/size transitions keep validation entry and recovery smooth without overriding Remove animations.**
61. **Searchable settings** — **P3 · M** — Find appearance, sound, provider, backup, and accessibility options by name. **Implemented with a top-right search action that animates into a focused field while temporarily replacing the Settings back/title header, then reverses cleanly on close or system Back. Deterministic live multi-word matching covers real controls and practical aliases across the Settings hub, provider configuration, Appearance, Accessibility Studio, and Backup & Restore; every result names the exact setting and shows its breadcrumb path. Selecting one uses the existing portrait or landscape list-detail navigation, expands a provider when needed, centres the precise control when the scroll range allows (or settles at the nearest boundary), and briefly pulses only that control's outer edge, with reduced-motion and accessibility semantics preserved.**

## Logic and technical quality

62. **★ Unified launch coordinator** — **P1 · L** — Model local, cached, generated, retry, fallback, and cancellation as explicit launch states. **Implemented with one tested deck-launch state machine shared by capability-routed Quiz modes and immediate local decks. Resolving, local preparation, cache checks, provider generation, user retries, automatic alternate-model fallback, source-specific readiness, failure, and cancellation now carry monotonic attempt identities; cancelled or superseded attempts reject late success/failure events before they can navigate. The generation screen consumes this same state directly, model changes start clean retries, leaving Loading cancels its work, and Daily, Practice, mistake rematches, Challenge Packs, and Blitz record the same Local source contract as generated modes.**
63. **Deterministic question identity** — **P1 · M** — Normalize IDs so cache, history, misses, and anti-repeat logic agree. **Implemented with one versioned, Unicode-normalized, franchise-aware content ID that survives option shuffles, Reverse Quiz transforms, process snapshots, missed-deck persistence, and legacy backup migration; local/generated dedup, cache entries, session memory, and persistent history now consume the same identity.**
64. **Question quality scoring** — **P1 · L** — Reject ambiguous, duplicate, malformed, or giveaway AI questions before play. **Implemented with one deterministic provider-independent scorer between response parsing and cache/play. It rejects placeholders, missing explanations, subjective or context-free prompts, answer leakage, meta/labelled/overlapping choices, format and length giveaways, malformed extremes, exact duplicates, near-rewordings within a batch, and near-rewordings of recent questions. Providers return a small bounded candidate surplus so rejected items can be replaced without another request; fixed decks retain order and finale identity while Adaptive/Category Climb selection preserves balanced tiers. Incomplete approved batches follow the existing alternate-model/error/local path, and older cached decks are re-scored before reuse so legacy weak content cannot bypass the gate.**
65. **Cache freshness policy** — **P1 · M** — Balance instant launches with topic variety, age, model changes, and offline availability. **Implemented with a deterministic freshness policy and a bounded, backup-excluded on-device snapshot. Exact provider/model/deck-shape keys normalize cosmetic topic differences; online launches reuse a deck for 30 minutes only while roughly 80% remains unseen, then regenerate for variety, while an exact setup can remain an offline fallback for up to 30 days. Completed decks cannot loop after process restart because persistent and session history participate in the decision, model or mode-shape changes select distinct entries, LRU eviction caps storage at 20 decks, and every persisted hit is re-checked for completeness and question quality before play. Cached custom topics now remain launchable offline when the selected provider/model still identifies their exact saved setup; misses continue through the packaged local bank.**
66. **Session event ledger** — **P2 · L** — Record idempotent gameplay events so restore, stats, and rewards cannot diverge. **Implemented with a durable, backup-excluded completion outbox and stable per-run IDs shared by Quiz, Daily, Survival, Sudden Death, Blitz, Confidence, Category Climb, Reverse Quiz, Challenge Packs, rival ghosts, and Guessing. A completion is appended before its active checkpoint is cleared; statistics, bonus XP, Daily day rewards, challenge progress, personal-best/streak records, ghost updates, and derived progression then apply from the same event, and the ledger acknowledges it only after all effects succeed. Startup silently replays interrupted events, already-completed snapshots cannot reopen, event-aware stores atomically remember bounded IDs, Daily remembers rewarded dates as well as callbacks, legacy snapshots gain deterministic IDs, the Daily run date survives midnight restoration, corrupt ledgers repair safely, and a full pending queue refuses to discard unapplied play.**
66a. **Crash recovery diagnostics** — **P1 · M** — Replace unexplained process exits with a private, actionable recovery path. **Implemented with a process-wide uncaught-exception bridge and an isolated Recovery Mode process that remains usable after the main process fails. A bounded local report captures the redacted exception chain, build/device context, and a small payload-free lifecycle trail; the report is immediately visible and selectable in a dedicated report-first reading surface, Copy stays beside it, and a persistent action dock pairs primary Restart with Close above optional ZIP sharing. Recovery follows Nazo's saved light/dark/system mode and selected accent through a unified Material surface hierarchy without initializing feature state. Nothing uploads automatically. The launcher reopens any report whose immediate handoff was blocked, old reports are pruned, backup remains disabled, and debug/workflow builds expose a confirmation-gated intentional crash while production releases hide it.**
67. **Timer state machine** — **P1 · M** — Share pause, resume, process-restoration, and deadline rules across timed modes. **Implemented with one immutable countdown lifecycle shared by ordinary Quiz-family questions, Blitz’s run-wide clock, and Guessing rounds. Monotonic running deadlines, exact paused/frozen values, launch-cover extensions, Timer Assist durations, schema-v8 process checkpoints, legacy migration, and persisted-outcome expiration gates now follow the same tested rules; quit confirmations pause once without double extension, only running timers charge process downtime, answered reveals remain frozen, and restored expirations cannot grade or finish a run twice.**
68. **Seeded challenge reproducibility** — **P2 · M** — Make Daily and weekly sets reproducible for debugging and fair comparison. **Implemented with one versioned SHA-256 ranking contract over stable question identities, calendar periods, and option text, independent of authored collection order or platform random-number behavior. Daily ladders now expose a compact `D1` challenge code on Home and Results that fingerprints the exact questions, options, answers, and explanations, survives restoration and midnight rollover with its originating deck, and makes matching codes mean matching decks. A tested Monday-to-Sunday `W1` contract produces one stable ten-question 4 Easy → 4 Medium → 2 Hard/Otaku set for weekly tooling without reintroducing the skipped Weekly Gauntlet mode, and algorithm prefixes allow future selection changes without making old reports ambiguous.**
69. **Offline capability map** — **P1 · S** — Let each mode declare what works locally instead of scattering provider checks. **Implemented with one capability contract on every Home mode describing packaged content and online-provider policy; a pure route resolver now drives Home validation, launch labels/portals, question-mode orchestration, and Guessing retries/prefetch across local, AI, missing-connection, and missing-provider states.**
70. **Performance and motion budget** — **P1 · M** — Track startup, frame time, image memory, battery, and reduced-motion compliance.

## Ideas to avoid for now

71. **Real-time online multiplayer** — **Avoid · L** — Servers, moderation, latency, accounts, and cheating would dominate the product.
72. **Open public user-question marketplace** — **Avoid · L** — Unreviewed content creates copyright, safety, spoiler, and quality risks.
73. **Loot boxes, energy, or pay-to-continue** — **Avoid · M** — These weaken trust and turn learning loops into pressure loops.
74. **Unskippable cinematic motion everywhere** — **Avoid · M** — Keep spectacle for meaningful moments and always respect reduced motion.

## Product guardrails

- Preserve offline play, local fallback, provider choice, retries, cancellation, and session recovery.
- Prefer clear feedback over decorative delay; motion must explain a state change.
- Keep one live app/navigation tree during transitions.
- Never make streaks, reminders, or progression shame the player.
- Test every new mode with reduced motion, large text, rotation, process restoration, and no network.
