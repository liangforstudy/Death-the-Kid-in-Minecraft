# Roadmap

Phases in build order. Details, numbers and acceptance criteria for each step are in
[`spec.md`](spec.md). The code foundation comes first; art and audio go on top of finished,
tested systems that use placeholders until then.

Each step is its own PR: build passes (`./gradlew :1.20.1-forge:build`), `tests/ingame/dtk-test.md`
gains the step's tests, `/dtk` can read and set its new data, and this checklist is updated.

## Done
- [x] **A - Project skeleton:** Stonecutter build (`1.20.1-forge`), CI, registries, network
  channel, creative tab, Shinigami Pact placeholder.
- [x] **B - Player data, mana, Kishin souls:** `KidData` saved and kept on death, mana regen,
  soul drops and tiers, absorbing, `/dtk`. In-game test 13/13 passed on 2026-12-06.

## Foundation (Phase C)
- [x] **C1 - Keybinds, Meister Mode, languages:** R, V, J, K registered and rebindable; V toggles
  Meister Mode on the server, third-person camera, keys 1-5 reserved for skills; `ja_jp` and
  `zh_cn` language files added for every existing string.
- [ ] **C2 - Platform wrappers:** networking, registration, player data access and event glue
  behind `platform/` interfaces, Forge implementation in `platform/forge/`; game logic without
  loader imports. Done before C3 so every new packet is written once against the wrapper.
- [ ] **C3 - Skill framework and server-checked packets:** cast packets the server re-checks
  (Meister Mode, mana, cooldown, unlock), cooldowns in `KidData`, placeholder skills, Soul
  Burst complete, `/dtk cast` and `cooldown`.
- [ ] **C4 - Config:** server config with every balance value (defaults from `KidBalance`),
  client config for visuals and HUD.

## Gameplay (placeholder assets, tested in single player)
- [ ] **D - Liz and Patty:** Shinigami Pact, pistol and companion forms, left/right/dual shots,
  headshots, pistol wear and blocking, Symmetrical Calibration Table.
- [ ] **E - Style rank and symmetry:** combo and ranks D-S, symmetry meter (shots, side hits,
  hotbar), Asymmetry Crisis.
- [ ] **F - Meister skills:** Death Somersault, Beelzebub, Death Eagle, Death Cannon.
- [ ] **G - HUD and Shibusen Registry:** bilateral mana bar, pistol bars, Sanzu marks, skill
  bar, the J book.
- [ ] **H - Bosses and Lines of Sanzu:** Crona, Free, Asura in their structures, relics,
  Sanzu hair layer.
- [ ] **I - Mirror and missions:** clues, Shinigami Chop, the four multiple-of-8 missions.
- [ ] **J - Atmosphere:** Soul Eater sky, Cinematic Mode, armor items.

## Art, multiplayer and release
K and L can run in parallel once J is done; M needs both.
- [ ] **K - Art and audio pass:** GeckoLib models and animations, PlayerAnimator animations,
  sounds and voice lines with subtitles, final textures.
- [ ] **L - Server and multiplayer:** dedicated server, other players see animations, models,
  particles and sounds, per-player state, shared boss fights.
- [ ] **M - Balance and release:** tune config defaults from the owner's play-testing,
  performance, first release.

## Later (not scheduled)
- [ ] NeoForge 1.21.1 target, then possibly Fabric (Stonecutter). Ask the project owner first.

## Waiting on the project owner
The design questions were answered on 2026-12-06 ([`spec.md` section 9](spec.md#9-decisions-on-the-open-questions-answered-2026-12-06)).
Nothing blocks Phase C. Still needed later: the `.ogg` voice and sound files (Phase K), the
owner's in-game verdict on the balance numbers (Phase M).
