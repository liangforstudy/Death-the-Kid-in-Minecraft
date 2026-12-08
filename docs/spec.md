# Death the Kid - design spec

The single source of truth for what the mod does. Code, the in-game test
(`tests/ingame/dtk-test.md`) and the roadmap (`docs/roadmap.md`) follow this file. If code and
spec disagree, fix one of them on purpose and update the other (and the test) in the same PR.

Status markers used below: **[done]** built, merged and passing the in-game test;
**[planned]** designed here, not built yet; **(proposed)** a number or rule that the original
request did not fix. The project owner has accepted these as the starting design (section 9);
balance numbers may still change after the owner plays them in game.

## 1. Goal

A Minecraft Java Edition mod that lets the player *be* Death the Kid from *Soul Eater*: fight
with Liz and Patty as twin pistols, switch into a combat stance with five Meister skills, grow
stronger by collecting Kishin souls, connect the three Lines of Sanzu by defeating three bosses
in their own structures, and live with Kid's obsession with symmetry as a real gameplay mechanic.

What the requester asked for, summarised:
- Not just weapons and armor: Kid's acrobatic gun-kata style, his symmetry obsession, the
  Lines of Sanzu progression, three bosses with their own world-generated structures, and the
  look and sound of the series (custom sky, voice lines with subtitles, cinematic visuals).
- Four rebindable keys, a mana system that grows from souls, a style-rank combo, a symmetry
  meter that can tip Kid into a crisis, five skills, Shibusen missions in multiples of 8, a
  stats book, and a permanent HUD.
- 3D models made in Blockbench (GeckoLib) and the voice/sound `.ogg` files are supplied later
  by the project owner; code must work with placeholders until then.
- Text and voice subtitles in English, Japanese, Spanish and Chinese.
- Versions: Minecraft Java **1.20.1** on **Forge 47.x**, Java 17 or newer. Newer versions are
  acceptable, older ones are not. A later port to **NeoForge 1.21+** and possibly **Fabric** is
  wanted, which is why the build uses Stonecutter and why loader code is kept behind wrappers
  (section 4).
- Dependencies: GeckoLib 4 (animated models) and PlayerAnimator (player poses).

## 2. Conventions

- Mod id `deaththekid`. Every id below is `deaththekid:<name>` unless it says `minecraft:`.
- **Numbers live in code, not here.** Each feature names the constant that holds its value.
  Until the config exists (Phase C4) that is `data/KidBalance.java` (and `SoulTier`,
  `StyleRank`). After C4, the server config holds the value and `KidBalance` holds the
  default. The values in this spec are the intended defaults; a PR that changes a default
  changes this file too.
- **Server is the authority.** The client only sends intent (a key was pressed, a mouse button
  was clicked). The server checks mana, cooldowns, rank, Meister Mode, contract and range, and
  is the only side that changes player data. The client shows what the server syncs. This
  is part of the foundation even though multiplayer comes late: single player also runs the
  game logic on a built-in server, so the same checks are needed there.
- **Multiplayer comes after the art, or alongside it (Phase L).** Phases C-J are built and
  tested in single player. Two cheap rules still apply from the start so Phase L doesn't turn
  into a rewrite: client-only code (rendering, screens, keybinds, HUD) stays in `client/` and
  is never loaded by common code, and player data is always per player, never static.
- **`/dtk` covers everything.** Every piece of player data a feature adds can be read with
  `/dtk show` and set with a `/dtk` subcommand (operator level 2). The in-game test drives
  everything through it.
- **Testable output.** Command output is plain text on predictable lines: no `%n`, no colour
  codes inside values. New `/dtk show` fields go on new lines after the existing two, so
  existing test expectations stay valid.
- **Assets by name first.** Code refers to the asset names in section 6 from day one and ships
  placeholders (`docs/textures.md` for item textures). Real art replaces files without code
  changes.
- **Text.** Every player-facing string is a translation key with an entry in all four
  language files: `lang/en_us.json`, `lang/ja_jp.json`, `lang/es_es.json`, `lang/zh_cn.json`
  (English is the fallback for any other game language). Every item with a use has a tooltip.
- **Original material only.** No ripped audio, art, screenshots or long quotes from the
  anime or manga (section 8).

## 3. Features by phase

### Phase A - Project skeleton [done]
- Stonecutter build with one target, `1.20.1-forge` (ModDevGradle Legacy Forge), GitHub
  Actions build on every push and PR, jar uploaded as the `death-the-kid` artifact.
- Registries for items, sounds and the creative tab; one network channel.
- Creative tab "Death the Kid" with the mod's items.
- Placeholder item **Shinigami Pact** (`shinigami_pact`, epic rarity, stack size 1). It gets its
  real behaviour in Phase D.

Acceptance (in-game test T01, T02, T13): the mod shows in the Mods list as "Death the Kid"
0.1.0; the tab lists exactly the registered items, each with a texture; no `deaththekid`
errors in the log.

### Phase B - Player data, mana and Kishin souls [done]

**Player data.** Each player carries a `KidData` record (`data/KidData.java`): mana, max mana,
souls absorbed, Sanzu lines (0-3), contract flag, Meister Mode, style rank and combo, symmetry
(-100 left to +100 right, 0 balanced), Liz and Patty health (0-100 %), mission progress,
accepted/completed missions, and boss clues found.
- Saved with the player; kept on save/reload and dimension changes.
- On death everything permanent is kept; combat state resets: rank D, combo 0, symmetry 0,
  Meister Mode off, mana refilled to max, mission 1 (Intact Symmetry) progress reset to 0.
  Returning from the End keeps everything.
- Synced to the owning client on login, respawn, dimension change and whenever it changes.

**Mana (Soul Wavelength).** Starts at `KidBalance.BASE_MAX_MANA` (100), hard cap
`MANA_HARD_CAP` (1000). Regenerates `MANA_REGEN_PER_SECOND` (3) per second, plus
`MANA_REGEN_S_RANK_BONUS` (1) while the rank is S. Never above max.

**Kishin souls.** A monster (`Enemy`) killed by a player drops a soul with chance
`SOUL_DROP_CHANCE` (35 %), count `SOUL_DROP_COUNT` (1). During the **Night of Madness**
(a dimension with sky light, night time, moon phase 0 = full moon) the chance is
`SOUL_DROP_CHANCE_FULL_MOON` (100 %) and the count `SOUL_DROP_COUNT_FULL_MOON` (2).
Tier (`SoulDrops.tierOf`), first match wins:
1. Boss: `forge:bosses` or `deaththekid:boss_soul_mobs` (Warden).
2. Elite: `deaththekid:elite_soul_mobs` (evoker, ravager, piglin brute, elder guardian).
3. Corrupted: `deaththekid:corrupted_soul_mobs` (wither skeleton, husk, stray, drowned,
   zombie villager, witch, phantom, blaze, ghast, vex, vindicator, pillager, hoglin, zoglin,
   shulker, guardian).
4. Elite: any other monster with max health >= `ELITE_HEALTH_THRESHOLD` (40).
5. Minor: everything else.

Design decision: tags are checked before the 40-health rule, because a tag is a deliberate
choice by whoever wrote it (including datapacks) and the health rule is only a fallback for
mobs nobody listed.

**Absorbing.** Right-click a soul absorbs one; sneak + right-click absorbs the whole stack.
Each soul adds its tier's bonus (`SoulTier`: minor +1, corrupted +3, elite +10, boss +50) to
max mana, stopping at the cap; souls that would add nothing stay in the hand. Absorbing does not
raise current mana. Action-bar message: `Absorbed <n> soul(s): +<m> Max Mana (now <max>)`, or
`Your Soul Wavelength is already at its limit (1000)`.

**`/dtk` command** (`command/DtkCommand.java`): `show`, `mana`, `maxmana`, `rank`, `combo`,
`lines`, `symmetry`, `pistol <liz|patty|both>`, `meister`, `contracted`, `reset`.

Acceptance: in-game test T03-T12, which passed 13/13 on 2026-12-06. Examples:
- Rank S regenerates 4 mana/s; rank D regenerates 3 mana/s; mana never exceeds max.
- At 995 max mana, absorbing an elite soul gives +5 and leaves the rest of the stack.
- 20 daytime zombie kills give about 7 minor souls; on a full-moon night every monster kill
  gives exactly 2; a hoglin gives corrupted souls.
- After death: max mana, lines, contract and pistol health kept; rank D, combo 0, symmetry 0,
  Meister off, mana full.

### Phase C - Controls and code foundation [planned]

Built before any visible feature, so every later phase plugs into it.

**C1 Keybinds and Meister Mode.** Four rebindable keys in the category
`key.categories.deaththekid`:

| Key (default) | Id | Does |
|---|---|---|
| R | `key.deaththekid.transform` | Liz and Patty: companion form <-> pistol form (Phase D) |
| V | `key.deaththekid.meister_mode` | Toggle Meister Mode |
| J | `key.deaththekid.registry` | Open the Shibusen Registry book (Phase G) |
| K | `key.deaththekid.cinematic` | Toggle Performance / Cinematic visuals (Phase J) |

Meister Mode on: camera switches to third person (restored to the previous perspective when it
turns off), the skill bar shows (Phase G draws it; until then a one-line action-bar text),
and keys **1-5 cast skills 1-5** instead of switching hotbar slots (proposed). Scrolling the
hotbar is blocked while Meister Mode is on (proposed). Meister Mode requires the contract
(`contracted = yes`); without it the server refuses and the action bar says so.

Acceptance:
- All four keys appear under "Death the Kid" in Controls and can be rebound.
- With `contracted yes`, pressing V sets `Meister on` in `/dtk show` and the camera is third
  person; pressing V again sets `Meister off` and restores the previous camera.
- With `contracted no`, V leaves `Meister off`.
- In Meister Mode, pressing 3 does not change the selected hotbar slot.
- `ja_jp.json` and `zh_cn.json` exist and every key in `en_us.json` is present in all four
  language files; with the game language set to Japanese the creative tab name and soul
  tooltips are in Japanese.

**C2 Platform wrappers.** All loader-specific code moves behind a small set of interfaces in
`com.liangforstudy.deaththekid.platform`, with the Forge implementation in
`platform.forge`:
- `PlatformNetwork`: register a packet type with a codec; send to server, to one player, to
  all players tracking an entity.
- `PlatformRegistry`: register items, blocks, block entities, entities, sounds, particles,
  menus, mob effects, creative tabs.
- `PlayerDataAccess`: get `KidData` for a player (today a Forge capability; NeoForge would use
  data attachments, Fabric its attachment API).
- Event hooks: the Forge event subscribers live in `platform.forge` and call plain game-logic
  classes (`ManaRegen`, `SoulDrops`, ...), which import no loader classes.

As built (C2): `Platform` holds the three services, installed by `ForgePlatform.init` from the
`@Mod` constructor before `ModRegistries.init()` loads the `registry/` classes. Packets are
registered in `network/ModPackets` (with `PROTOCOL_VERSION`); game logic is in
`server/PlayerDataHooks`, `server/SoulDrops`, `client/ClientInput`; key mappings are plain
vanilla `KeyMapping`s that the Forge hook marks in-game only. GameTests live in
`platform/forge/gametest/` because Forge's `@GameTestHolder` registers them. The forge boss tag
is built by id (`ModTags.LOADER_BOSSES`). CI fails if a loader import appears outside
`platform/<loader>/` and `DeathTheKid.java`.

Design decision: wrappers come before the skill packets, so every packet after this is
written once against the wrapper rather than rewritten during a port.

Acceptance:
- `./gradlew :1.20.1-forge:build` passes and the whole in-game test still passes unchanged.
- Outside `platform/forge/` and the mod entry point, no Java file imports
  `net.minecraftforge.*` (checkable with grep).

**C3 Skill framework and server-checked packets.** A generic skill definition: id, slot, mana
cost, cooldown in ticks, requirements, server action, client effect. Client-to-server packets
carry intent only:

| Packet | Direction | Payload | Server checks |
|---|---|---|---|
| `ToggleMeisterModePacket` | C->S | none | contracted, alive, not spectator |
| `CastSkillPacket` | C->S | slot 1-5 | Meister Mode on, skill unlocked, mana >= cost, cooldown ready, alive |
| `SyncKidDataPacket` | S->C | full data | (exists) |
| `SkillCooldownsPacket` | S->C | ticks left per skill | - |

Player animations play on the acting player's own client. Showing them to other players
(`PlayAnimationPacket`) is Phase L.

A refused cast spends nothing, changes nothing and re-syncs the client. At most one cast packet
per player per tick is handled; extras are dropped. Cooldowns are stored in `KidData` as ticks
remaining, saved, and kept on death (proposed). The Spatial Eye Relic (Phase H) multiplies all
cooldowns by `COOLDOWN_MULTIPLIER_SPATIAL_EYE` (0.8).

Skill table (mana costs from the request; cooldowns proposed). Constants: `SKILL_*_COST`,
`SKILL_*_COOLDOWN`.

| Slot | Skill id | Mana | Cooldown | Built in |
|---|---|---|---|---|
| 1 | `soul_burst` | 0 | 20 ticks (1 s) | C3 (full) |
| 2 | `death_somersault` | 55 | 80 ticks (4 s) | F |
| 3 | `beelzebub` | 70 | 200 ticks (10 s), starts when the board is dismissed | F |
| 4 | `death_eagle` | 180 | 160 ticks (8 s) | F |
| 5 | `death_cannon` | 320 | 600 ticks (30 s) | F |

Until a skill's phase, casting it succeeds, spends its mana, starts its cooldown and prints
`Skill <name> (placeholder)` on the action bar, so the framework is testable early.

**Soul Burst** (built in C3): an instant burst around the player, radius `SOUL_BURST_RADIUS`
(3 blocks), damage `SOUL_BURST_DAMAGE` (4), knockback 0.6, hits hostile mobs only (proposed).
The damage is magic credited to the player: it ignores armor, so it is exactly 4 (witches resist
magic), and kills drop souls. Distance is measured between the feet; walls don't block it.

As built (C3): `skill/Skill` is the table, `SkillRules` the checks (no loader or client code),
`SkillCaster` the server path shared by the key and `/dtk cast`, `SkillActions` what each skill
does. No skill has an unlock requirement yet (`Skill.isUnlocked`). `SkillCooldownsPacket` is sent
when a cooldown is set; the client counts down by itself. The Beelzebub placeholder starts its
cooldown on cast, as there is no board yet. `/dtk cast` prints `Cast <skill>: <result>` (`success`,
`not_allowed`, `not_in_meister_mode`, `locked`, `on_cooldown`, `not_enough_mana`) before the data.

`/dtk` additions: `cooldown <skill> <ticks>`, `cooldowns reset`, `cast <slot>` (runs the same
server path as the key, for tests). `/dtk show` adds a third line:
`Cooldowns soul_burst <t> | death_somersault <t> | beelzebub <t> | death_eagle <t> | death_cannon <t>`.

Acceptance:
- With 50 mana, `/dtk cast 2` (55) is refused: mana stays 50, cooldown stays 0.
- With 100 mana, `/dtk cast 2` succeeds: mana 45 (plus regen since the cast),
  `death_somersault` cooldown 80, and a second cast within 4 s is refused.
- With Meister Mode off, casting is refused.
- `/dtk cast 1` next to 3 zombies within 3 blocks damages all three by 4; a cow in range is
  not damaged.

**C4 Config.** Forge config files:
- Server (per world, `serverconfig/deaththekid-server.toml`): every balance value in this spec
  (mana, regen, drop chances and counts, elite threshold, skill costs/cooldowns/damage, pistol
  numbers, combo thresholds, symmetry numbers, mission targets, boss health). Defaults are the
  `KidBalance` values. Out-of-range values are clamped by the config spec.
- Client (`config/deaththekid-client.toml`): Cinematic Mode on/off, custom sky on/off, HUD
  scale and position offset, voice subtitles in chat on/off.

Acceptance:
- Setting `soulDropChance = 0.0` and reloading the world stops all daytime soul drops.
- Setting `manaRegenPerSecond = 6` makes rank D regenerate 6 mana/s.
- A fresh world with no config file behaves exactly as the in-game test expects.

As built (C4): `config/ServerConfig` and `config/ClientConfig` list the settings (no loader code);
`platform/forge/ForgeConfig` turns them into files and reads them on load and whenever a file
changes. The server config covers every number that is built so far, and each later phase adds
its own there. The client options exist now (plus `hudVisible`) but do nothing until their phase
(G, J, K). Fixed on purpose: 3 Sanzu lines, 100 % pistol health, 5 skills. A hard cap below the
base max mana counts as the base. `/dtk config` lists the server values that differ from the default.

### Phase D - Liz and Patty [planned]

**Shinigami Pact.** Every player receives one Shinigami Pact on their first login (the
request says "on the first day"). Using it sets `contracted = yes`, consumes the pact and gives
Liz and Patty in pistol form. Using a pact when already contracted does nothing and says so.
If lost before use, it can be crafted again: 8 paper around 1 Minor Kishin Soul (shaped,
symmetrical).

**Two forms, switched with R** (`TransformPacket`, cooldown `TRANSFORM_COOLDOWN`, 20 ticks):
- **Pistol form:** two items, `liz_pistol` (right hand) and `patty_pistol` (left hand), held
  together; they cannot be dropped, stored or moved out of the hands while contracted
  (proposed). Held with the inverted grip pose (PlayerAnimator `inverted_grip_idle`).
- **Companion form:** two human-form NPC entities, `liz` and `patty`, that follow the player
  like tamed pets: they walk to stay within 4 blocks, teleport next to the player when more
  than `COMPANION_TELEPORT_DISTANCE` (16 blocks) away or in another dimension, idle and look
  around when the player stands still, and do not attack. Their health is the pistol health; if
  one reaches 0 % she turns back into a pistol at 0 %.
- **Switching:** on command (R) or automatically. Automatic switches: turning Meister Mode on
  switches to pistol form; turning it off switches back to companion form; being hurt by a mob
  in companion form switches to pistol form (Meister Mode stays as it is). Companions further
  than 16 blocks away teleport to the player first. Pistol health lives in `KidData`, so it
  survives switching.

**Shooting** (pistol form, hitscan raycast on the server; the client sends
`FirePacket(LEFT | RIGHT | BOTH)`):

| Input | Pistol | Damage | Fire interval | Range | Spread |
|---|---|---|---|---|---|
| Left click | Patty | `PATTY_DAMAGE` 3.0 | `PATTY_FIRE_INTERVAL` 4 ticks | `PATTY_RANGE` 24 | `PATTY_SPREAD` 3.0 deg |
| Right click | Liz | `LIZ_DAMAGE` 4.0 | `LIZ_FIRE_INTERVAL` 8 ticks | `LIZ_RANGE` 48 | `LIZ_SPREAD` 0.5 deg |
| Both within `DUAL_SHOT_WINDOW` (3 ticks) | Both | 2 x Liz damage = 8.0 | 8 ticks for both | 48 | 0.5 deg |

(All numbers in this table except "dual shot = double damage, double recoil" are proposed.)
- Dual shot recoil: camera kick `RECOIL_SINGLE` (1.5 deg up) per single shot, double for a
  dual shot.
- **Headshot:** the hit point is above the target's eye height minus 0.25 blocks. Normal shots
  deal x`HEADSHOT_MULTIPLIER` (1.5).
- A pistol at 0 % health cannot fire. Shots hitting a block stop there.
- Holding the pistols cancels vanilla attack and use, so clicks never break blocks.

As built (D1), in `weapon/`:
- **Where the pistols are:** Liz is locked to hotbar slot 5 (the centre, so she never counts as
  asymmetric in Phase E) and Patty to the off hand. Clicks shoot only while slot 5 is selected;
  with another slot selected, tools, blocks and food work as usual. Turning Meister Mode on selects
  slot 5. Items that were in the way move to the inventory. `Pistols.keepInPlace` restores this
  every tick, and a pistol can never become a dropped item.
- **Holding a button** keeps firing at the pistol's rate.
- **Dual shot timing:** the first shot fires at once, without waiting for the window. If the other
  trigger follows within the window, the second shot deals the rest of the 8.0 (5 after Patty,
  4 after Liz) and kicks once more, so nothing is delayed and the total is the same.
- **Damage type** `deaththekid:soul_bullet` ignores armor, so the damage is exact, and each shot
  ignores the half second of immunity a hurt mob has. Shots skip the player's own pets.
- A pact still works for a player who is contracted but has no pistols (`/dtk contracted true`).
- Sounds are vanilla placeholders under their final names (`sounds.json`). The inverted grip
  pose comes with the player animations in Phase K.
- `/dtk fire` prints `Fire <trigger>: refused`, `miss` or `hit <entity> <damage>[ headshot]`.
  `/dtk form` is D2.

**Wear.** Each shot does not wear the pistols (proposed). **Blocking/parrying** wears them
evenly: `wearPistolsSymmetrically(blockedDamage * PISTOL_WEAR_PER_DAMAGE)` (2 % per point of
damage blocked, split half and half). How the player blocks (decided in section 9):
hold sneak while both pistols are drawn and Meister Mode is on, blocking hits from the front
120 degrees and reducing their damage by 75 %. Below `PISTOL_WARNING_THRESHOLD` (30 %) the
pistol's HUD bar flashes red and that sister says a warning voice line once per drop below 30.

**Symmetrical Calibration Table** (block `symmetrical_calibration_table`, with a block entity
and a menu): put in the cost and press Calibrate to restore both pistols to 100 %.
Cost (proposed): 2 iron ingots and 1 minor Kishin soul per calibration, regardless of damage.

`/dtk` additions: `pact give`, `form <pistol|companion>`, `fire <left|right|both>` (fires
exactly as the clicks do, for tests). `/dtk show` adds a line `Form <pistol|companion|none> | Pact given <yes|no>`.

Acceptance:
- A new player has 1 Shinigami Pact; using it sets `Contracted yes` and gives both pistols.
- R in pistol form spawns `liz` and `patty` entities and removes the pistols; R again reverses
  it; pistol health is unchanged across 10 switches.
- In companion form, walking 30 blocks away: both companions follow or teleport and end within
  4 blocks. V (Meister Mode on) switches to pistol form; V again back to companions. A zombie
  hitting the player in companion form switches to pistol form.
- A zombie at 10 blocks hit by Patty loses 3.0 health; by Liz 4.0; by a dual shot 8.0; a
  headshot from Liz 6.0.
- Patty cannot fire faster than 5 shots per second; Liz 2.5.
- `/dtk pistol liz 0`: Liz cannot fire, Patty can.
- Calibrating at 20 % / 60 % gives 100 % / 100 % and consumes 2 iron ingots and 1 minor soul.

### Phase E - Style rank and symmetry [planned]

**Style combo.** Combo points (constants `COMBO_*`):
- +1 per shot that hits a mob; +1 extra if the hit came from the other hand than the previous
  hit (alternation); a dual-shot hit counts +2.
- Rank from combo points (proposed, multiples of 8): D 0, C 8, B 16, A 24, S 32
  (`StyleRank` thresholds).
- The combo resets to 0 (rank D) when the player takes real damage (damage > 0 after armor,
  not self-inflicted) or after `COMBO_TIMEOUT` (100 ticks, 5 s) without a hit.

**Symmetry meter** (-100 to +100, 0 is perfect):
- Each Patty shot moves it `SYMMETRY_PER_SHOT` (4) toward -100 (left), each Liz shot 4 toward
  +100; a dual shot moves it 0. It drifts back toward 0 by `SYMMETRY_DECAY_PER_SECOND` (10)
  per second, so alternating shots stays near 0.
- Damage from the left side (the attacker is 45-135 degrees to the left of where the player
  faces) moves it `SYMMETRY_PER_SIDE_HIT` (10) left; from the right side, 10 right; from the
  front or back, 0.
- **Asymmetric inventory:** hotbar slots are pairs 1-9, 2-8, 3-7, 4-6 (slot 5 is the centre).
  A pair is asymmetric when one slot is empty and the other is not. Checked every 20 ticks;
  each asymmetric pair pushes the meter 2 toward the fuller side.
- **Asymmetry Crisis** when the meter reaches -100 or +100: effect `deaththekid:asymmetry`
  for `CRISIS_DURATION` (100 ticks): mod damage and melee damage x`CRISIS_DAMAGE_MULTIPLIER`
  (0.7), screen blur (`shaders/post/asymmetry_blur.json`), Kid's despair voice line with
  subtitle. The meter resets to 0 and a new crisis cannot start for `CRISIS_COOLDOWN`
  (600 ticks, 30 s).

`/dtk` additions: `crisis` (start one), `inventorycheck` (prints the asymmetric pairs).

Acceptance:
- 8 alternating Liz/Patty hits on a training dummy (or zombies) reach rank C; 32 points give
  rank S, and the S-rank mana bonus applies.
- Taking 1 damage from a zombie resets combo and rank to 0 / D.
- 6 s without a hit resets the combo.
- `/dtk symmetry -96`, then one Patty shot: the meter reaches -100 and a crisis starts; the
  effect lasts 5 s, `Symmetry 0` afterwards, and `/dtk symmetry -96` plus another Patty shot
  within 30 s does not start a second one.
- Firing only Patty nonstop (net -10 per second after decay) reaches a crisis in about 10 s.
- An item in slot 1 with slot 9 empty moves the meter by 2 per second toward the left side.

### Phase F - Meister skills [planned]

Placeholders from C3 replaced one skill at a time. From the first Sanzu line (Phase H) all
pistol and skill damage is multiplied by `BLACK_BLOOD_DAMAGE_MULTIPLIER` (1.2), except the
Death Cannon, whose line table below already includes its whole progression.

- **Death Somersault** (slot 2): a backflip with a spinning kick (PlayerAnimator
  `death_somersault`), launches the player up 1.2 blocks; mobs in a 90-degree cone up to
  4 blocks ahead take `SOMERSAULT_DAMAGE` (6) and knockback 1.5. No fall damage for 3 s after.
- **Beelzebub** (slot 3): summons the rideable flying skateboard entity `beelzebub` and mounts
  the player. Physics (all proposed): max speed `BEELZEBUB_MAX_SPEED` (0.8 blocks/tick),
  acceleration 0.05 blocks/tick^2, lateral grip 0.92 per tick (drift), hovers at the current
  height, climbs with jump, descends with sneak, dismount with the dismount key. **Graze
  damage:** passing within 1 block of a mob at >= 0.4 blocks/tick deals
  `BEELZEBUB_GRAZE_DAMAGE` (4), once per mob per 10 ticks. **Gun-kata hover:** firing while
  riding sets vertical speed to 0 and halves horizontal speed for 10 ticks. Lasts until
  dismounted or `BEELZEBUB_DURATION` (1200 ticks, 60 s); no fall damage while riding.
- **Death Eagle** (slot 4): a precise sniper shot, range 96, no spread, damage
  `DEATH_EAGLE_DAMAGE` (20). Headshot x2 and plays the headshot bell
  (`weapon.headshot_bell`). **Finisher:** a non-boss target below 25 % health after the hit
  dies (counts as a finisher for missions).
- **Death Cannon** (slot 5): the arms turn into two cannons (GeckoLib arm layer
  `death_cannon`), 40-tick charge during which the player cannot move, then a piercing beam
  64 blocks long that hits every entity on the line and stops at solid blocks (does not break
  blocks, proposed). Damage `DEATH_CANNON_DAMAGE` x line multiplier: 0 lines 30, 1 line 37.5,
  2 lines 45, 3 lines (Full Shinigami State) 90.

Acceptance:
- Each skill spends its mana and starts its cooldown exactly as the C3 table.
- Somersault: 3 zombies in front within 4 blocks take 6 damage and are knocked back; one behind
  is untouched.
- Beelzebub: speed never exceeds 0.8 blocks/tick; riding past a zombie deals 4 damage; firing
  stops vertical movement; the board disappears after 60 s.
- Death Eagle: a headshot on a zombie plays the bell; a zombie at 20 % health dies.
- Death Cannon: a line of 3 zombies 10 blocks away all take 30 damage at 0 lines and 90 at
  3 lines; a stone wall in front stops the beam.

### Phase G - HUD and Shibusen Registry [planned]

**Permanent HUD** (always visible outside menus; client config can hide it):
- Centre, above the hotbar: the **bilateral mana bar**, filling and draining from both ends
  toward the centre so it is always symmetrical, with `<mana>/<max>` text.
- Left of it: Patty's health bar; right: Liz's. Below `PISTOL_WARNING_THRESHOLD` the bar
  flashes red at 2 Hz.
- Lines of Sanzu counter: three marks, filled per line.
- Current style rank letter while the combo is above 0.
- In Meister Mode: the five skill slots with icons, mana cost and cooldown overlay.

**Shibusen Registry** (J): a two-page book screen, read-only, from synced data:
- Left page: max mana, mana, souls absorbed, Sanzu lines, best rank reached, pistol health.
- Right page: the four missions with progress (`9/16`) and state, and the boss clues found.

Acceptance:
- `/dtk mana 50` with max 100 shows a half-full bar, symmetrical around the centre.
- `/dtk pistol patty 20` makes the left bar flash red; Liz's bar stays normal.
- `/dtk lines 2` shows two filled Sanzu marks.
- J opens a screen titled "Shibusen Registry" showing the same numbers as `/dtk show`.

### Phase H - Bosses, structures and the Lines of Sanzu [planned]

Three bosses, each in its own world-generated jigsaw structure, beaten in order. Each boss is
a GeckoLib entity with a server boss bar, a state machine of attacks with two phases (phase 2
below 50 % health), and an arena that activates when a player comes within 24 blocks.
Health is proposed.

| Line | Boss (entity id) | Structure id | Health | Relic drop | Effect of using the relic |
|---|---|---|---|---|---|
| 1 | Crona (`crona`) | `cathedral` | 300 | `black_blood_drop` | Line 1; pistol and skill damage x1.2 (not Death Cannon) |
| 2 | Free (`free`) | `prison` | 400 | `spatial_eye_relic` | Line 2; all skill cooldowns x0.8 |
| 3 | Asura (`asura`) | `mausoleum` | 600 | `asura_kishin_soul` | Line 3; Full Shinigami State: Death Cannon at full power |

- Each boss also drops one Boss Kishin Soul (its entity type is in `boss_soul_mobs`).
- A relic only works in order: using `spatial_eye_relic` with 0 lines refuses and keeps it.
  Using a relic for a line already owned refuses (proposed).
- Every player who dealt damage to the boss gets the relic (proposed). In single player that
  is just the player; the multi-player case is tested in Phase L.
- **Sanzu hair:** a player render layer adds 0-3 white stripes to the hair, matching
  `sanzuLines`.
- Structures (proposed): `cathedral` in plains and forests, `prison` in snowy biomes,
  `mausoleum` in deserts and badlands; spacing 64 chunks, separation 24. Biome tags
  `deaththekid:has_structure/<id>`. Findable with `/locate structure deaththekid:<id>`.

Acceptance:
- `/locate structure deaththekid:cathedral` finds one in a new world.
- `/summon deaththekid:crona` shows a boss bar; killing it drops `black_blood_drop` and a
  Boss Kishin Soul.
- Using the drop at 0 lines sets `Sanzu 1/3`; the hair layer shows one stripe; mod damage
  x1.2 (Liz shot 4.8).
- Using `asura_kishin_soul` at 1 line is refused.

### Phase I - Mirror and Shibusen missions [planned]

**Mirror** (block `shibusen_mirror`, shown as "Mirror (42-42-564)"; recipe proposed: 8 glass
panes around a minor Kishin soul):
- **Right-click:** Shinigami-sama gives a clue to the next undefeated boss in order: the
  direction (8-point compass) and distance rounded to 64 blocks to the nearest structure of
  that boss, searched within 100 chunks. The clue is stored in `KidData` and shown in the
  Registry. With all three bosses beaten he says so instead. Each right-click has a 1-in-8
  chance (proposed) of the **Shinigami Chop** easter egg: chop sound, camera shake, no damage.
- **Shift + right-click:** the mission screen: accept a mission, see progress, claim a
  completed one.

**Missions** (targets from the request, all multiples of 8; counted only while accepted;
constants `MISSION_*`):

| # | Id | Goal | Resets when |
|---|---|---|---|
| 1 | `intact_symmetry` | 16 kills in a row without taking real damage | the player takes real damage or dies |
| 2 | `sniper_caliber` | 8 elite or boss kills (soul tier) by headshot or finisher | never |
| 3 | `s_rank_execution` | 16 kills while the rank is A or S | never |
| 4 | `purge_before_dawn` | 24 monster kills in one night | the sun rises (day time wraps past 0) |

Rewards (proposed): 1: 8 minor souls; 2: 8 corrupted souls; 3: 16 corrupted souls; 4: 8 elite
souls. After claiming, the mission can be accepted again from 0.

`/dtk` additions: `mission <1-4> <accept|progress <n>|complete|reset>`, `clue <1-3>`.
`/dtk show` adds a line: `Missions 1 <p>/16 <state> | 2 <p>/8 <state> | 3 <p>/16 <state> | 4 <p>/24 <state>`
with state `-`, `accepted`, `done` or `claimed`.

Acceptance:
- Right-clicking the mirror in a world with a cathedral prints a clue and the Registry lists it.
- Mission 1 accepted: 15 kills, then 1 damage from a zombie: progress back to 0/16.
- Mission 4 accepted at night: 10 kills, `/time set 1000`: progress back to 0/24.
- Claiming mission 1 at 16/16 gives 8 minor souls and resets it to not accepted.

### Phase J - Atmosphere: sky, Cinematic Mode, armor [planned]

- **Soul Eater sky** (overworld only, client config, on by default): the sun is replaced by the
  Laughing Sun and the moon by the Bleeding Moon (with the 8 moon phases). Done with custom
  sun/moon textures in sky rendering; vanilla sky colours stay.
- **Cinematic Mode (K):** client-only post-processing (`shaders/post/cinematic.json`: colour
  grading, vignette, light film grain). Performance Mode = off. Saved in the client config.
  This is not a shader pack and does not need Iris or OptiFine.
- **Armor** (GeckoLib armor items, stats proposed as iron-equivalent, no set bonus):
  `formal_meister_suit_chestplate`, `formal_meister_suit_leggings`,
  `formal_meister_suit_boots`, and `cloak_of_nidhogg` (chest slot, so it replaces the suit
  jacket; decided in section 9).

Acceptance:
- At noon the sun shows the Laughing Sun texture; at night on a full moon the Bleeding Moon.
- K toggles the post effect on and off; it persists after restarting the client.
- Each armor piece gives the same armor points as the iron piece for its slot and renders its
  GeckoLib model (placeholder until Phase K).

### Phase K - Art and audio pass [planned]

Swap every placeholder for the real asset under the names in section 6; no code changes
except where an asset needs a new bone or animation that was missing from the list.
- GeckoLib models and animations from Blockbench for pistols, companions, Beelzebub, Death
  Cannons, armor, bosses.
- PlayerAnimator animations for the player poses (on the player's own client; other
  players see them after Phase L).
- Sounds and voice lines as **mono** `.ogg` (mono so they fade with distance). The project
  owner supplies the `.ogg` files under the sound event names in section 6.
- Every voice line has a subtitle in English, Japanese, Spanish and Chinese, shown in the
  player's game language (English otherwise); with "voice subtitles in chat" on, the subtitle
  is also printed in chat.

Acceptance: no missing-texture checkerboard, no missing-model warning and no missing-sound
warning in the log.

### Phase L - Server and multiplayer [planned]

Starts after Phase J, in parallel with the art pass (K) or after it. Makes everything built in
single player work on a dedicated server with several players.
- **Dedicated server:** the mod loads on `./gradlew :1.20.1-forge:runServer` with no
  client-only class loaded; a client joins and plays.
- **Seeing each other:** `PlayAnimationPacket` (S->C: entity id, animation id) sent to every
  player tracking the acting player, so gun-kata, somersault, cannon stance and crisis poses
  show for others. Death Cannon arms, Beelzebub, companions, particles and positional sounds
  are visible and audible to nearby players.
- **Per-player state:** mana, rank, symmetry, cooldowns, missions, clues, companions and
  Meister Mode never leak between players; each player's companions follow only them.
- **Shared fights:** boss bars show for every player in the arena; relics go to every player
  who damaged the boss; soul drops go to the player who made the kill.
- **Config:** the server config applies to everyone; client config stays per player.
- **Load:** HUD and sky cost per client, and server tick cost with several players in Meister
  Mode and several companions.

Acceptance:
- A dedicated server starts and stops cleanly with the mod; the log has no `deaththekid`
  errors and no client class loading errors.
- Two clients on one server: player A's `/dtk` changes do not change player B's `/dtk show`.
- Player B sees player A's Death Somersault animation and Beelzebub board, and hears A's shots
  positionally.
- Both players damage Crona; both receive `black_blood_drop`.
- The single-player in-game test still passes unchanged.

### Phase M - Balance and release [planned]

Tune the config defaults from play-testing (the owner judges difficulty and feel in game),
performance pass, and the first public release. Needs K and L done.

### Later - Ports (not scheduled)
NeoForge 1.21.1 first, then possibly Fabric, as extra Stonecutter targets. Only the
`platform` wrappers and Stonecutter-commented version differences should need work. Ask the
project owner before enabling any new target.

## 4. Code layout

| What | Where |
|---|---|
| Player data, rules, balance | `data/` (`KidData`, `KidBalance`, `SoulTier`, `StyleRank`) |
| Loader glue (events, capability, networking, registration) | `platform/forge/` (`ForgeCommonEvents`, `ForgeClientEvents`, `ForgeNetwork`, `ForgeRegistry`, `ForgePlayerData`, GameTests) |
| Items, blocks, entities | `item/`, `block/`, `entity/` |
| Skills | `skill/` (one class per skill, plus the framework) |
| Client-only (HUD, screens, renderers, keybinds) | `client/` |
| Debug command | `command/DtkCommand.java` |
| Tests | `tests/ingame/dtk-test.md` |

## 5. Player data additions by phase

| Phase | New `KidData` fields | `/dtk` |
|---|---|---|
| C3 | skill cooldowns (ticks left per skill) | `cooldown`, `cooldowns reset`, `cast` |
| D | form (none / pistol / companion), pact given | `pact give`, `form`, `fire` |
| E | last hit hand, combo timer, crisis cooldown, best rank | `crisis`, `inventorycheck` |
| H | bosses defeated (bitmask) | `boss <1-3> <true|false>` |
| I | clue contents (direction, distance per boss), night id for mission 4 | `mission`, `clue` |

## 6. Asset names

Code uses these names from the start; placeholders ship until the real files exist. Paths are
under `src/main/resources/assets/deaththekid/` unless stated.

### GeckoLib models (`geo/<name>.geo.json`, `animations/<name>.animation.json`, texture `textures/<kind>/<name>.png`)
Animation names are written `animation.<model>.<name>` in the file.

| Model | Used by | Required bones | Animations |
|---|---|---|---|
| `liz_pistol` | item | `root`, `body`, `slide`, `trigger`, `muzzle` | `idle`, `fire`, `transform` |
| `patty_pistol` | item | same as `liz_pistol` | `idle`, `fire`, `transform` |
| `liz` | entity | `root`, `head`, `body`, `left_arm`, `right_arm`, `left_leg`, `right_leg` | `idle`, `walk`, `transform` |
| `patty` | entity | same as `liz` | `idle`, `walk`, `transform` |
| `beelzebub` | entity | `root`, `deck`, `left_wing`, `right_wing`, `thruster` | `idle`, `fly`, `drift_left`, `drift_right` |
| `death_cannon` | player layer | `left_cannon`, `right_cannon`, `left_barrel`, `right_barrel` | `charge`, `fire`, `retract` |
| `formal_meister_suit` | armor | GeckoLib armor bones: `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`, `armorRightBoot`, `armorLeftBoot` | `idle` |
| `cloak_of_nidhogg` | armor | `armorBody`, `armorRightArm`, `armorLeftArm`, `cape` | `idle`, `flutter` |
| `crona` | boss | `root`, `head`, `body`, `left_arm`, `right_arm`, `sword` | `idle`, `walk`, `attack_slash`, `attack_scream`, `phase_two`, `death` |
| `free` | boss | `root`, `head`, `body`, `left_arm`, `right_arm`, `left_leg`, `right_leg` | `idle`, `walk`, `attack_punch`, `attack_spatial`, `phase_two`, `death` |
| `asura` | boss | `root`, `head`, `body`, `scarf_left`, `scarf_right`, `left_arm`, `right_arm` | `idle`, `float`, `attack_scarf`, `attack_beam`, `phase_two`, `death` |

### PlayerAnimator animations (`player_animation/<id>.json`)
`inverted_grip_idle`, `inverted_grip_fire_left`, `inverted_grip_fire_right`,
`symmetrical_dual_shot`, `gun_kata_hover`, `death_somersault`, `beelzebub_ride`,
`death_eagle_aim`, `death_cannon_stance`, `asymmetry_crisis`.

### Sound events (`sounds.json`; subtitles `subtitles.deaththekid.<event>`)
| Event | When |
|---|---|
| `weapon.patty.shot`, `weapon.liz.shot`, `weapon.dual_shot` | firing |
| `weapon.headshot_bell` | a headshot (pistols and Death Eagle) |
| `weapon.transform` | R |
| `skill.soul_burst`, `skill.death_somersault` | skills 1-2 |
| `skill.beelzebub.summon`, `skill.beelzebub.loop`, `skill.beelzebub.graze` | Beelzebub |
| `skill.death_eagle.fire`, `skill.death_cannon.charge`, `skill.death_cannon.fire` | skills 4-5 |
| `soul.absorb` | absorbing a soul (replaces vanilla soul escape) |
| `ui.rank_up`, `ui.meister_on`, `ui.meister_off` | HUD feedback |
| `mirror.shinigami_chop` | easter egg |
| `voice.kid.asymmetry_crisis`, `voice.kid.meister_on`, `voice.kid.rank_s` | Kid |
| `voice.liz.low_health`, `voice.patty.low_health`, `voice.liz.transform`, `voice.patty.transform` | Liz, Patty |
| `voice.shinigami.clue`, `voice.shinigami.all_bosses_defeated` | the mirror |
| `boss.crona.*`, `boss.free.*`, `boss.asura.*` (`ambient`, `hurt`, `death`, `attack`) | bosses |

Voice subtitle keys: `voice.deaththekid.<event>` (the translated line), separate from the short
vanilla subtitle.

### Particles
`soul_wisp`, `soul_burst`, `muzzle_flash`, `death_cannon_beam`, `sanzu_spark`,
`asymmetry_glitch`.

### Textures (besides GeckoLib textures)
- Items (`textures/item/`): existing five, plus `liz_pistol`, `patty_pistol`,
  `black_blood_drop`, `spatial_eye_relic`, `asura_kishin_soul`, armor item icons.
- Blocks (`textures/block/`): `symmetrical_calibration_table_*`, `shibusen_mirror_*`.
- GUI (`textures/gui/`): `hud.png` (bars, Sanzu marks, rank letters), `skill_icons.png`,
  `registry_book.png`, `calibration_table.png`, `mission_screen.png`.
- Sky (`textures/environment/`): `laughing_sun.png`, `bleeding_moon_phases.png` (same layout
  as vanilla `moon_phases.png`).
- Player layer (`textures/entity/player/`): `sanzu_lines_1.png`, `sanzu_lines_2.png`,
  `sanzu_lines_3.png`.

### Other ids
- Mob effect: `asymmetry`.
- Post shaders: `shaders/post/cinematic.json`, `shaders/post/asymmetry_blur.json`.
- Entity type tags: `corrupted_soul_mobs`, `elite_soul_mobs`, `boss_soul_mobs` (exist).
- Structures: `cathedral`, `prison`, `mausoleum`; biome tags `has_structure/<id>`.

## 7. Out of scope / not planned
- Real shader packs or Iris/OptiFine integration (Cinematic Mode is vanilla post-processing).
- Playing as other characters, or other weapons and meisters as player content (they may
  appear only as bosses or companions).
- A Death City dimension or new biomes.
- Compatibility work with combat overhaul mods (Better Combat, Epic Fight and similar).
- Minecraft versions older than 1.20.1, Bedrock Edition.
- PvP balance beyond "it works".
- Client-side anti-cheat; the server-side checks in C3 are the protection.
- Any copyrighted Soul Eater material (section 8).

## 8. Content rules
- Character, place and concept names (Death the Kid, Liz, Patty, Shinigami-sama, Crona, Free,
  Asura, Beelzebub, Lines of Sanzu, Kishin souls, Shibusen, 42-42-564) are fine.
- Art, models and sounds must be original or properly licensed: no screenshots, manga pages,
  traced or ripped art, and no audio ripped from the anime. Voice lines come from the project
  owner as `.ogg` files.
- Subtitle and dialogue text is written for the mod: no long quotes from the anime or manga.

## 9. Decisions on the open questions (answered 2026-12-06)

"Claude's call" means the owner left the choice to Claude; these are the designs above and can
be revisited like any other part of the spec.

| # | Question | Decision |
|---|---|---|
| 1 | Voice lines | The project owner supplies the `.ogg` files. |
| 2 | Subtitle languages | English, Japanese, Spanish and Simplified Chinese (`zh_cn` only, no `zh_tw`); shown in the game language. |
| 3 | Casting skills | Claude's call: keys 1-5 cast while Meister Mode is on; hotbar keys and scrolling are off in Meister Mode. |
| 4 | Dual shot damage | Claude's call: one shot at 2 x Liz's damage (8.0). |
| 5 | Blocking | Claude's call: sneak in Meister Mode with both pistols, front 120 degrees, -75 % damage; no timed parry. |
| 6 | Shinigami Pact | Claude's call: given on first login; craftable from 8 paper around a Minor Kishin Soul. |
| 7 | Companion form | Owner: Liz and Patty follow Kid as NPCs and switch to pistols on command or when a condition is met. Claude chose the conditions (Phase D). |
| 8 | Proposed numbers | Kept for now; the owner judges them in game and they may change if too hard or not fun. |
| 9 | Mission rewards | Claude's call: Kishin souls as listed in Phase I. |
| 10 | Full Shinigami State | Kept as full Death Cannon power; the owner judges it in game. |
| 11 | Black Blood Drop | Claude's call: pistol and skill damage x1.2 (Death Cannon excluded). |
| 12 | Armor | Claude's call: no helmet; the cloak takes the chest slot instead of the jacket; no set bonus. |
| 13 | Structure biomes | Claude's call: as in Phase H. |
| 14 | Relics in multiplayer | Claude's call: every player who damaged the boss gets one. |
| 15 | Cooldowns on death | Claude's call: kept. |
