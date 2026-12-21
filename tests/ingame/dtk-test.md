# Death the Kid — in-game test (for opencode / Claude Code)

You are testing the Death the Kid mod in the running dev client through the `pendulum` MCP
tools. Work through every test below, then write a report. Read `AGENTS.md` first for how the
tools and coordinates work.

Covers what the mod has today (Phase A, B and C1-C4, D1): items and creative tab, the `/dtk` command,
player data (mana, max mana, ranks, Sanzu lines, symmetry, Liz/Patty), mana regeneration,
Kishin Soul drops, tiers and absorbing, data kept across death, save/reload and dimensions,
the four keybinds, Meister Mode (key, camera, hotbar keys), the skill framework
with Soul Burst, and the four languages.
The numeric rules are also covered by automated tests (see `AGENTS.md`); these steps check what
needs a real client: menus, keys, camera, screen text.

## Rules
- Do not change any code or config (except the one file T20 says). Only observe, and report.
- Never call `window/raise`; the user is working in other windows.
- If a test fails, record what you saw and keep going with the next test. Mark a test
  BLOCKED (with the reason) if you could not run it at all.
- Expected numbers come from the code (`KidBalance`, `SoulTier`, `KidData`). Report the actual
  value whenever it differs, even if it looks harmless.
- **Write the report as you go.** Before T01, create the run folder and `report.md` (see
  Report) with the header and an empty Results table. After each test, append its row
  (and any failure details) to `report.md` right away, before starting the next test. A run
  that stops early (usage limit, crash) must still leave every finished result on disk. At
  the end, fill in the Summary.
- Take a screenshot (`gui/screenshot` with a `path`) as evidence for every visual check, saved
  under the run folder (see Report). Name them after the test, e.g. `T02-tab.png`.

## How to do things
- **Run a command:** `script/eval` with `mc.executeCommand('/dtk show')`. It runs as the player.
- **Read command output:** chat lines are written to `run/1.20.1-forge/logs/latest.log` as
  `[System] [CHAT] <text>`. After a command, wait 1 second and read the last few `[CHAT]` lines
  of that file. `/dtk show` prints four lines:
  `Mana <m>/<max> | Souls <n> | Sanzu <l>/3 | Rank <r> (combo <c>) | Symmetry <s>` and
  `Liz <h>% | Patty <h>% | Meister <on|off> | Contracted <yes|no>` and
  `Cooldowns soul_burst <t> | death_somersault <t> | beelzebub <t> | death_eagle <t> | death_cannon <t>`
  (ticks left, 20 per second), then `Form <pistol|companion|none> | Pact given <yes|no>`.
  Command errors show as a red chat line ("Incorrect argument", "Unknown or incomplete").
- **Action-bar messages** (soul absorbed, cap reached) are not in the log: take a screenshot
  within 1 second of the action and read the text above the hotbar.
- **Count items in your inventory:** `/clear @s <item> 0` prints
  `Found <n> matching item(s) on player <name>` without removing anything.
- **Use the held item once:** `script/eval` with `mc.player.use()` (one right-click).
  Do not use `mc.player.useItem()`: it holds right-click for 32 ticks and uses the item
  several times. To sneak-use: `mc.player.sneak(true)`, `wait` 0.5 s, `mc.player.use()`,
  then `mc.player.sneak(false)`. Put items in hand with
  `/item replace entity @s weapon.mainhand with <item> <n>` (or `mc.inv.selectHotbar(1-9)`).
- **Kill a mob as the player** (souls only drop for player kills):
  `/damage @e[type=<mob>,limit=1,sort=nearest] 1000 minecraft:player_attack by @s`.
- Errors from the mod: search `run/1.20.1-forge/logs/latest.log` for `deaththekid` together with
  `ERROR`, `Exception` or `Caused by`.

## Setup
1. `health`. If it fails, the game is not running: report BLOCKED for everything and stop.
2. Note the mod version (Mods screen or `run/1.20.1-forge/logs/latest.log`: `Death the Kid`) and the
   project commit (`git rev-parse --short HEAD`) for the report.
3. Get into a fresh test world: if on the title screen, Singleplayer → Create New World →
   name it `DTK Test` → click `Game Mode` until it says Creative. Choosing Creative turns
   Allow Cheats on by itself: check the button (`gui/enumerateWidgets` filter `Allow Cheats`) and
   click it only if it says `OFF` → Create New World. If already in a world, tell the user in the report which world you used.
4. Run `/gamerule doDaylightCycle false`, `/gamerule doMobSpawning false`,
   `/gamerule keepInventory true`, `/time set 1000`, `/weather clear`, `/kill @e[type=!player]`.
5. `/dtk reset`, then `/dtk show`.

## Tests

### T01 Mod is loaded
Pause menu (`ESC`) → `Mods` → type `death` in the search box → select the entry.
Expect "Death the Kid", version 0.1.0, mod id `deaththekid`. Screenshot. Go back to the game
(`Done`, then `Back to Game`).

### T02 Creative tab and items
Open the inventory (`E`). Find the "Death the Kid" tab (it may be on page 2: use the `>`
arrow). Open it. Expect exactly 5 items, in this order: Shinigami Pact, Minor Kishin Soul,
Corrupted Kishin Soul, Elite Kishin Soul, Boss Kishin Soul. Screenshot.
`gui/hover` over each and record the tooltip text:
| Item | Expected tooltip |
|---|---|
| Shinigami Pact | `Right-click to sign the contract with Liz and Patty`; epic rarity (magenta name) |
| Minor Kishin Soul | `+1 Max Mana`, `Right-click to absorb, sneak to absorb the stack` |
| Corrupted Kishin Soul | `+3 Max Mana`, usage line; uncommon (yellow name) |
| Elite Kishin Soul | `+10 Max Mana`, usage line; rare (aqua name); enchantment glint |
| Boss Kishin Soul | `+50 Max Mana`, usage line; epic (magenta name); enchantment glint |
Also check every item has a texture (no purple/black "missing texture" checkerboard).
Close the inventory.

### T03 Starting values
After `/dtk reset`: `/dtk show` should read
`Mana 100/100 | Souls 0 | Sanzu 0/3 | Rank D (combo 0) | Symmetry 0` and
`Liz 100% | Patty 100% | Meister off | Contracted no` and all five cooldowns 0,
then `Form none | Pact given no`.

### T04 Mana regeneration
Tool calls take a few seconds each, so don't rely on the wait being exactly 10 s. Measure the
rate from the log: take the timestamp of the `Mana 0/...` line printed by `/dtk mana 0` and
of the `/dtk show` line, and divide the mana gained by the seconds between them. Record mana,
seconds and rate. One attempt per step; only retry if mana reached the max (then the rate
can't be measured).
1. `/dtk mana 0`, `wait` 10 seconds, `/dtk show`. Expect about 3 mana per second
   (accept 2.4–3.6/s).
2. `/dtk rank S`, `/dtk mana 0`, wait 10 seconds, `/dtk show`. Expect about 4 per second
   (accept 3.4–4.6/s).
3. `/dtk mana 95`, wait 5 seconds, `/dtk show`. Expect exactly 100 (never above max).
4. `/dtk rank D`.

### T05 Command limits
Run each and record the output:
- `/dtk mana 1000` → mana shows 100/100 (clamped to max mana).
- `/dtk maxmana 50` → rejected (below 100). `/dtk maxmana 1001` → rejected.
- `/dtk maxmana 1000` → `.../1000`. Then `/dtk maxmana 100` → mana drops to at most 100.
- `/dtk lines 3` → `Sanzu 3/3`; `/dtk lines 4` → rejected.
- `/dtk symmetry -100` → `Symmetry -100`; `/dtk symmetry 101` → rejected.
- `/dtk pistol liz 30` → Liz 30%, Patty unchanged. `/dtk pistol patty 50` → Patty 50%,
  Liz still 30%. `/dtk pistol both 100` → both 100%.
- `/dtk rank s` (lowercase) → rejected; `/dtk rank B` → `Rank B`.
- `/dtk meister true`, `/dtk contracted true` → on / yes.
- `/dtk combo 12` → `(combo 12)`.
Finish with `/dtk reset` and check T03's values again.

### T06 Absorbing souls
(With subtitles on, absorbing also shows "Soul escapes" at the bottom right: that is the
subtitle of the vanilla sound the mod plays, not a bug.)
1. `/gamemode survival` (in creative the stack is not used up).
2. `/item replace entity @s weapon.mainhand with deaththekid:minor_kishin_soul 5`.
3. Use it once. Screenshot the action bar: expect
   `Absorbed 1 soul(s): +1 Max Mana (now 101)`. `/clear @s deaththekid:minor_kishin_soul 0`
   → 4 left.
4. Sneak and use: expect `Absorbed 4 soul(s): +4 Max Mana (now 105)`; 0 left.
5. `/item replace entity @s weapon.mainhand with deaththekid:boss_kishin_soul 1`, use →
   `+50 Max Mana (now 155)`.
6. `/dtk show` → `Mana .../155 | Souls 6`. Mana itself is not raised by absorbing.
7. Repeat step 5 with one corrupted soul (+3 → 158) and one elite soul (+10 → 168).

### T07 Mana cap
1. `/dtk maxmana 995`, then hold 5 elite souls and sneak-use. Expect
   `Absorbed 1 soul(s): +5 Max Mana (now 1000)` (the cap cuts the 10 short) and 4 elite souls
   left. Record the action-bar text and the `/clear ... 0` count.
2. Use again at 1000: expect `Your Soul Wavelength is already at its limit (1000)` and the
   stack unchanged.
3. `/gamemode creative`, `/dtk reset`.

### T08 Death
1. `/dtk maxmana 300`, `/dtk mana 50`, `/dtk rank A`, `/dtk combo 5`, `/dtk symmetry 40`,
   `/dtk lines 2`, `/dtk meister true`, `/dtk contracted true`, `/dtk pistol liz 30`.
2. `/kill @s`, click `Respawn`.
3. `/dtk show`. Expect kept: max mana 300, Sanzu 2, Contracted yes, Liz 30%, Souls unchanged.
   Expect reset: Rank D, combo 0, Symmetry 0, Meister off, and mana refilled to 300.

### T09 Save and reload
1. `/dtk maxmana 250`, `/dtk lines 1`, `/dtk rank C`.
2. Pause menu → `Save and Quit to Title`. Singleplayer → select `DTK Test` →
   `Play Selected World`.
3. `/dtk show`: max mana 250, Sanzu 1, Rank C (all saved). Note the mana value.

### T10 Changing dimension
1. `/execute in minecraft:the_nether run tp @s 0 120 0`, wait 3 seconds, `/dtk show` →
   same values as before.
2. `/execute in minecraft:overworld run tp @s 0 200 0`, then
   `/spreadplayers 0 0 0 1 false @s` (lands on the surface; `spreadplayers` alone never changes
   dimension). It can land on an ocean, so in the same script right after it run
   `/fill ~-4 ~ ~-4 ~4 ~3 ~4 minecraft:air` and `/fill ~-4 ~-1 ~-4 ~4 ~-1 ~4 minecraft:stone`:
   a dry 9x9 stone floor for the later tests. Check `/data get entity @s Dimension` → `minecraft:overworld`, then
   `/dtk show` → same again.
3. `/dtk reset`.

### T11 Soul drops (day)
Stand on open ground. Clear items first: `/kill @e[type=item]`, and empty soul items with
`/clear @s deaththekid:minor_kishin_soul`.
1. `/time set 1000` (day). Summon 20 zombies on your own position one at a time and kill each:
   `/summon zombie ~ ~ ~ {NoAI:1b}` then the `/damage ... by @s` command above, both in one
   `script/eval`. Drops then land on you; wait 3 seconds for pickup. (Mobs 2 blocks away drop
   just outside pickup range, so counts come out too low.) If in doubt, `/kill @e[type=item]`
   after counting and report how many item entities were still on the ground.
2. `/clear @s deaththekid:minor_kishin_soul 0`. Expect roughly 35% of 20 = 7 souls
   (anything from 2 to 13 is normal luck; 0 or 20 is a failure). Record the number.
3. Not a player kill: summon 5 zombies and `/kill @e[type=zombie]` → no new souls.
4. Not a monster: summon 5 cows and kill them with `/damage ... by @s` → no souls.

### T12 Night of Madness and tiers (full moon)
1. `/time set 18000` (midnight of day 0, which is a full moon). Every player kill of a monster
   should now drop exactly 2 souls.
2. Kill each mob below the same way, one at a time, and count that tier's souls with
   `/clear @s deaththekid:<tier>_kishin_soul 0` before and after:
| Mob | Expected tier and count |
|---|---|
| zombie ×3 | minor, 6 |
| husk ×2 | corrupted, 4 |
| evoker ×1 | elite, 2 |
| hoglin ×1 | corrupted, 2 |
| warden ×1 | boss, 2 |
   Note on hoglin: it has 40 max health but is in the `corrupted_soul_mobs` tag, and tags are
   checked before the 40-health elite rule, so it drops **corrupted** souls, not elite.
3. `/time set 1000`.

### T14 Keybinds in Controls
Pause menu → `Options...` → `Controls...` → `Key Binds...`. Scroll down to the "Death the Kid"
category. Expect exactly four entries with these keys: `Transform Liz and Patty` R,
`Meister Mode` V, `Shibusen Registry` J, `Cinematic Mode` K, none shown in red (no conflict).
Screenshot. Click the `V` button next to Meister Mode, press `B`: it shows `B`. Click that
entry's `Reset` button: back to `V`. `Done` until back in the game.

### T15 Meister Mode key and camera
Keys are pressed with `simulate/pressKey`. Action-bar text: screenshot within 1 second.
1. `/dtk reset`. Make sure the view is first person (press `F5` until your hand shows).
2. Press `V`. Expect `Meister Mode needs a Shinigami Pact contract`; `/dtk show` →
   `Meister off`; still first person.
3. `/dtk contracted true`, press `V`. Expect `Meister Mode on: keys 1-5 cast skills`;
   `/dtk show` → `Meister on`; the camera is third person from behind (you see your back).
   Screenshot `T15-on.png`.
4. Press `V`. Expect `Meister Mode off`; `/dtk show` → `Meister off`; first person again.
5. Press `F5` twice (third person facing you). Press `V`: view from behind. Press `V`: facing
   you again (the previous view comes back). Press `F5` once to get back to first person.
6. Press `V` (on), `/kill @s`, `Respawn`. `/dtk show` → `Meister off`; first person.

### T16 Hotbar keys in Meister Mode
Read the selected hotbar slot from a screenshot (the white frame around one hotbar slot).
1. Meister Mode off (`/dtk meister false`). Press `3`: slot 3 selected.
2. `/dtk contracted true`, press `V` (on). Press `1`: Soul Burst
   (soul particles around you), slot 3 still selected. Press `5`: `Not enough mana for Death Cannon`,
   slot 3 still selected.
3. Press `7`: slot 7 selected (keys 6-9 keep working). Scroll the mouse wheel
   (`simulate/scroll`) up and down: slot 7 stays selected.
4. Press `V` (off). Press `2`: slot 2 selected. Scroll once: the selection moves.
5. Press `R`, `J` and `K` one after another, screenshot after each: `Not available yet`.

### T18 Skill checks and cooldowns
`/dtk cast` prints `Cast <skill>: <result>` and then the `/dtk show` lines; read those, not a later
`/dtk show` (mana regenerates and cooldowns run). Where commands must follow each other quickly, put
them in one `script/eval`.
1. `/dtk reset`, `/dtk cast 2` → `Cast death_somersault: not_in_meister_mode`; mana 100, cooldown 0.
2. `/dtk contracted true`, `/dtk meister true`. In one eval `/dtk mana 50`, `/dtk cast 2` →
   `not_enough_mana`, mana about 50 (up to 53), `death_somersault 0`.
3. In one eval `/dtk mana 100`, `/dtk cast 2`, `/dtk cast 2` → first `success`, mana 45,
   `death_somersault 80`; second `on_cooldown`, mana still about 45.
4. Wait 5 seconds, `/dtk show` → `death_somersault 0`.
5. Keys: `/dtk mana 100`, press `2`. Screenshot: `Skill Death Somersault (placeholder)`. Press `2`
   again at once: `Death Somersault is on cooldown`.
6. `/dtk maxmana 1000`, then for slots 3, 4, 5: `/dtk mana 1000` + `/dtk cast <slot>` in one eval →
   mana 930, 820, 680; cooldowns `beelzebub 200`, `death_eagle 160`, `death_cannon 600`.
7. `/dtk cooldowns reset` → all 0. `/dtk cooldown death_cannon 6000`, `/kill @s`, `Respawn`,
   `/dtk show` → `death_cannon` a little under 6000 (kept on death). Save and quit, reload the
   world, `/dtk show` → still above 0 and not higher than before.
8. `/dtk cast 6` → rejected. `/dtk reset` → all cooldowns 0.

### T19 Soul Burst
1. `/dtk reset`, `/dtk contracted true`, `/dtk meister true`, stand on flat ground, then
   `/kill @e[type=!player]` and `/time set 18000` (night: zombies burn in daylight, which
   would change their health before you read it).
2. In one eval summon `zombie ~2 ~ ~ {NoAI:1b,Tags:["near"]}`, the same at `~-2 ~ ~` and
   `~ ~ ~2`, `zombie ~5 ~ ~ {NoAI:1b,Tags:["far"]}` and `cow ~ ~ ~-2 {NoAI:1b}`.
3. Press `1`; screenshot the particles. Check health with
   `/execute as @e[type=!player] run data get entity @s Health`: the three near zombies `16.0f`,
   the far zombie `20.0f`, the cow `10.0f`. `/dtk show`: mana unchanged (cost 0).
4. Knockback: `/kill @e[type=!player]`, summon a zombie with AI at `~2 ~ ~`,
   press `1`: it is pushed away. `/time set 1000`, `/kill @e[type=!player]`, `/dtk reset`.

### T17 Languages
Change the language in Pause menu → `Options...` → `Language...`, select it, `Done`, and wait
5 seconds for the reload. Check each language below, then switch back to `English (US)`.
| Language | Creative tab name | Minor Kishin Soul tooltip line 1 | Press `V` after `/dtk reset` |
|---|---|---|---|
| 日本語 (日本) | `デス・ザ・キッド` | `最大マナ +1` | `職人モードには死神の契約が必要です` |
| Español (España) | `Death the Kid` | `+1 de maná máximo` | `El Modo Técnico necesita el contrato del Pacto Shinigami` |
| 简体中文 (中国大陆) | `死神小子` | `最大魔力 +1` | `职人模式需要死神契约` |
No text may show as a raw key such as `item.deaththekid...` or `message.deaththekid...`.
Screenshot the creative tab in each language.

### T20 Config file
Checks that the game reads the real file; the values' effects are covered by automated tests.
`<world>` is the test world's folder in `run/1.20.1-forge/saves/`.
1. `/dtk config` → `Config all defaults`. `run/1.20.1-forge/config/deaththekid-client.toml` exists.
2. `Save and Quit to Title`. In `<world>/serverconfig/deaththekid-server.toml` set
   `manaRegenPerSecond = 6` and `soulDropChance = 5.0` (out of range). Open the world again.
3. One `script/eval`: `/dtk config`, `/dtk rank D`, `/dtk mana 0`, wait 100 ticks, `/dtk show`.
   Expect `soulDropChance 1.0` and `manaRegenPerSecond 6` in the config line, and mana 24-36.
4. `Save and Quit to Title`, delete that file, open the world again: `/dtk config` →
   `Config all defaults`.

### T21 Pact and pistols
Damage, fire rates, dual-shot rules, locking and the recipe are covered by automated tests.
1. In the fresh world, before any `/dtk reset`: `/clear @s deaththekid:shinigami_pact 0` →
   `Found 1 matching item(s)` (given on first login). If Setup already reset, still 1.
2. One `script/eval`: `/gamemode survival`, `/clear @s`, `mc.inv.selectHotbar(5)`, put 1 pact in
   hand with `/item replace entity @s weapon.mainhand` (it goes into the selected slot). Then use it
   with a real right-click, `simulate/click` x 213, y 120, `button` `right` (`mc.player.use()` from
   a script does not use items), wait 10 ticks, `/dtk show`. Expect `Contracted yes`, `Form pistol`. Screenshot: Liz (red grip) in
   slot 5 and the right hand, Patty (blue grip) in the off hand, no checkerboard textures.
3. Locked: press `Q`, then `F`, wait 10 ticks; then open the inventory (`E`), click Liz's slot and
   then an empty slot, close it. Afterwards Liz is in slot 5, Patty in the off hand, nothing else
   moved (read the slots with one eval; no pistol on the ground).
4. Clicks: face a block at arm's length, left-click once and right-click once
   (`simulate/click` at x 213, y 120, `left` then `right`; `mc.player.attack()` and `use()` from
   a script do not fire), about 1 second apart. The
   pitch goes up 1.5 degrees per shot, the block is neither broken nor used, and tracer particles
   show (one screenshot). Then `mc.inv.selectHotbar(1)`: clicks act normally again.
5. Aim and hit: one eval: `/time set 18000`, `/kill @e[type=!player]`,
   `/execute at @s rotated ~ 0 run summon zombie ^ ^ ^6 {NoAI:1b}`,
   `/execute at @s anchored eyes facing entity @e[type=zombie,limit=1] eyes run tp @s ~ ~ ~ ~ ~`
   (aims from your eyes; `tp ... facing` alone aims from your feet and shoots over the zombie's
   head; pitch should be about -1), wait 20 ticks, select slot 5,
   `/dtk fire right`, wait 10 ticks, then a real right-click, wait 10 ticks,
   `/data get entity @e[type=zombie,limit=1] Health`. Expect `Fire right: hit minecraft:zombie 6.0
   headshot`, and after the click less health than the 14.0 left by the command.
6. Meister Mode: select slot 2, press `V`: slot 5 is selected. Press `V`, then `/time set 1000`,
   `/gamemode creative`, `/dtk reset`: both pistols disappear.

### T13 Errors
Run this last, after T14-T21.
Search `run/1.20.1-forge/logs/latest.log` for errors and exceptions mentioning `deaththekid`, and for any
crash report in `run/1.20.1-forge/crash-reports/` newer than the test start. Copy the first lines of each.

## Report
At the start, create a run folder `tests/ingame/reports/<YYYY-MM-DD_HHMM>_<model>/` and
`report.md` in it, and fill it in test by test (see Rules). Screenshots go in the same folder,
never in `reports/tmp/`. If the run is cut short, the Summary says which test it stopped at.

```markdown
# DTK in-game test — <date time>
Mod <version>, commit <hash>, world <name>, agent <opencode/Claude Code + model>

## Summary
<n> passed, <n> failed, <n> blocked. One sentence on the most important problem.

## Results
| Test | Result | Evidence | Notes |
|---|---|---|---|
| T01 Mod is loaded | PASS | T01-mods.png | |
| T04 Mana regeneration | FAIL | `Mana 18/100 ...` after 10 s | expected ~30 |
...

## Failures
For each FAIL: steps to reproduce, expected, actual, screenshot.

## Observations
Anything odd that is not a clear failure (wording, visuals, balance, design questions).
```

Finally, tell the user the summary line and the path to the report.
