# Death the Kid in Minecraft — agent notes

Forge 1.20.1 (47.4.28) mod, `modId` `deaththekid`, package `com.liangforstudy.deaththekid`.
Gradle 9.2, ModDevGradle (Legacy Forge), compiles for Java 17.

## Spec and roadmap
- [`docs/spec.md`](docs/spec.md): what the mod does, phase by phase, with balance numbers,
  acceptance criteria, asset names and the owner's decisions. Read the section for your phase before
  building it; code, tests and spec must agree.
- [`docs/roadmap.md`](docs/roadmap.md): build order and status. Tick your step when its PR merges.

## Stonecutter (multi-version)
The build uses Stonecutter 0.7, laid out like our Pendulum fork. `src/` is shared; each target
(`<mc>-<loader>`) is a Gradle project under `versions/`. Today there is one: `1.20.1-forge`.
- Targets: `settings.gradle.kts`. Per-target versions (Minecraft, Forge, GeckoLib, PlayerAnimator,
  Pendulum): `versions/<target>/gradle.properties`. Shared mod properties: root `gradle.properties`.
- Buildscript per loader: `build.forge.gradle.kts` (add `build.neoforge.gradle.kts` /
  `build.fabric.gradle.kts` when those targets come).
- Version-specific code uses Stonecutter comments, e.g. `//? if >=1.21 {` ... `//?} else {` ...
  `//?}`, and `//? if forge {` for the loader. Commit with the active version set back to
  `1.20.1-forge` (`stonecutter.gradle.kts`).
- Always name the target in task paths (`:1.20.1-forge:runClient`): a bare `runClient` would
  start every target.

## Loader code (Phase C2)
Only `platform/forge/` and `DeathTheKid.java` may import `net.minecraftforge.*` (CI checks).
Game logic reaches the loader through `platform.Platform`: `network()` (register packets in
`network/ModPackets`, bump `PROTOCOL_VERSION` when packets change), `registry()` (only from
`registry/` classes loaded by `ModRegistries.init()`), `kidData(player)`. New Forge events go in
`ForgeCommonEvents` / `ForgeClientEvents` and call a plain class.

## Balance numbers (Phase C4)
A new number gets its default in `data/KidBalance` and a setting in `config/ServerConfig`
(player-side visuals: `config/ClientConfig`); game logic reads the setting (`.get()`), never the
constant. Read it when used, not in a static field: the file loads with the world. Unit tests that
change a setting reset it afterwards.

## Textures
Item textures are in `src/main/resources/assets/deaththekid/textures/item/` (placeholders for
now). Before drawing or replacing any, read `docs/textures.md`: square power-of-two sizes
(16×16 preferred, 32×32 or 64×64), transparent PNG, file names, animation, original art only.

## Build and run
- Build: `./gradlew build` (all targets; jars in `versions/<target>/build/libs/`).
- Dev client: `./gradlew :1.20.1-forge:runClient` (game dir `run/1.20.1-forge/`, 1280x720
  window). It is at the main menu once a fresh `run/1.20.1-forge/logs/latest.log` contains "Sound engine started" (check the log's
  first timestamp changed, or you may read the previous run's log). The first run decompiles
  Minecraft and takes several minutes. Run only one Gradle build at a time.

## In-game testing (opencode, or Claude Code, drives the game)
The dev client loads **Pendulum** (an MCP server inside the client, TCP `127.0.0.1:25566`)
plus its libraries Jupiter and Rhino, as `runtimeOnly`: test-only, never in the built jar.
Agents reach it through `tools/pendulum-mcp-bridge.js` (stdio-to-TCP, needs Node),
registered as `pendulum` in `opencode.json` (opencode) and `.mcp.json` (Claude Code, which
asks once to approve the project server). Either agent can test if the other is unavailable.

Pendulum comes from our fork, https://github.com/liangforstudy/Pendulum (branch
`fix/gui-coords-focus-hover`). Its input goes through Minecraft's own mouse and keyboard
handlers, so it works with the game window in the background and never moves the OS cursor.
Build it with `./gradlew :1.20.1-forge:build` in the fork and copy
`versions/1.20.1-forge/build/libs/pendulum-<ver>-1.20.1-forge.jar` to
`libs/pendulum-<deps.pendulum>.jar` here (`deps.pendulum` is in
`versions/1.20.1-forge/gradle.properties`).

Order no longer matters much: `tools/pendulum-mcp-bridge.js` now retries (1 s) and buffers
stdin while the game is down, and reconnects when the game restarts, instead of exiting
(the upstream bridge exited on the first refused connection, which is why the agent had to
be restarted whenever it started before `runClient`). If the `pendulum` tools are still
missing after the game is up (e.g. the game took longer than opencode's 120 s MCP timeout
in `opencode.json` to start listening), reconnect the server with `/mcps` in opencode
(or reconnect the MCP server in Claude Code) rather than restarting the agent.
`run/1.20.1-forge/config/pendulum.json` has `mcp_enabled: true`, so the server starts with
the game; the log says "MCP server auto-started on port 25566".

### Automated tests (no game window, run in CI)
Run these first; the in-game test below is for what needs eyes (menus, tooltips, textures).
- Unit tests: `./gradlew :1.20.1-forge:test` (also part of `build`). `src/test/java`, JUnit 5,
  for rules that don't need a world: `KidBalance` numbers, `KidData` limits, absorbing, saving,
  death. Minecraft classes like `CompoundTag` are available.
- GameTests: `./gradlew :1.20.1-forge:runGameTestServer` starts a headless server, runs every
  `@GameTest` in `src/main/java/.../platform/forge/gametest/`, and fails the task if any fails (log:
  `run/1.20.1-forge-gametest/logs/latest.log`). Template `empty` = a 7x5x7 stone floor
  (`data/deaththekid/structures/empty.nbt`); the floor is at relative y = 1, so stand things at y = 2. Tests that change the time go in their own `batch`
  with `@BeforeBatch`/`@AfterBatch`.
- Every new rule with numbers in `docs/spec.md` gets a unit test or a GameTest in the same PR.

### Full mod test
`tests/ingame/dtk-test.md` is the step-by-step in-game test of the mod; run it with the
`/test-dtk` command (opencode and Claude Code). Reports go to `tests/ingame/reports/`
(gitignored). Update the test whenever a phase adds or changes features.

### Writing the in-game test for a new phase (from C4 on)
In-game runs are slow: every agent tool call costs ~10-15 s, so a 100-call test takes an hour.
When a phase adds tests, keep the in-game part short:
- **Rules go in automated tests, not in-game steps.** Numbers, limits, costs, cooldowns, drop
  chances, death/save behaviour: a unit test or GameTest (headless, seconds, in CI). Don't
  repeat them in `dtk-test.md`; at most one smoke step that the client shows the result.
- **In-game steps cover only what needs a real client:** keys, camera, menus, HUD, tooltips,
  particles, sounds, textures, languages, client/server sync.
- **One `script/eval` per test where possible.** Put the commands, waits and key presses of a
  test in one script (`mc.executeCommand(...)`, `mc.waitTick(n)`), then read the results from
  `latest.log` once. Never one tool call per command. Timings measured inside one script are
  exact; across tool calls they are not.
- **Screenshots only for visual checks**, not for text that is already in the log.
- Add a `/test-dtk-<phase>` command that runs only the new tests plus a short regression set,
  and aim for under 30 tool calls.

### Coordinates
Clicks, hover, drag and scroll take **GUI coordinates**, the same numbers
`gui/enumerateWidgets` reports. Screenshots are in window pixels with a pixel grid:
GUI = pixel / `guiScale` (every screenshot reports `guiScale`; it is 3 by default here).

### Tools (verified 2026-11-23 on the main menu, Mods screen and creative inventory)
- Buttons and menus, including Forge's Mods list: `gui/clickButton` (by text),
  `simulate/click` (x, y), `simulate/selectListItem`, `gui/enumerateWidgets`, `gui/guiElements`.
- Hover: `gui/hover` (x, y) moves the in-game cursor without clicking and returns what is
  there: the widget, and in inventories the hovered slot with item id, count, name and the
  full tooltip text. The tooltip also shows in the next screenshot.
- Keyboard: `simulate/pressKey` (e.g. `E` opens the inventory, `ESC` closes it; optional
  `times`), `simulate/typeText` (types into the focused text field), `simulate/hotkey`.
  - Several keys: use ONE `simulate/keySequence` call (`"BACKSPACE*10 TAB ENTER"`; `*N`
    repeats, `+` makes a combo), never one tool call per key.
  - Replace a text field's content: `gui/setText` (`text`, optional `index`), not Backspace.
  - Shift/Ctrl/Alt and other held keys: `simulate/holdKey` (`key`, `state` `down`/`up`, optional
    `seconds`). A held key counts as pressed everywhere Minecraft checks the keyboard: Shift+click
    in inventories, "hold Shift" tooltips, Ctrl/Shift/Alt keybinds, F3 combos. Example: hold
    `SHIFT`, click a slot, then `up`. Always release (`key` `all`, `state` `up` releases every
    key; disconnecting also does). Combos in one go also work: `keySequence "ctrl+k"`.
    Only the game sees these keys, never the real keyboard. Ctrl+A/C/V/X on a focused text
    field act on the field directly.
- Lists (Language, Mods, Key Binds, world list): `simulate/selectListItem` with part of the row
  text (e.g. `日本語`, `Death the Kid`) scrolls to the row and selects it; if nothing matches,
  the error lists the rows it saw. `gui/enumerateWidgets` reports each list's `rows` (index,
  text, x, y, width, height, `visible`) and, for visible rows, their buttons in `widgets` (Key
  Binds: the key button and `Reset`), so you can click them directly. Widgets and rows also
  carry `centerX`/`centerY`. `gui/enumerateWidgets` takes optional `filter` (keep only widgets
  and rows whose text contains it, case-insensitive; a list stays only if a row matches, with
  only the matching rows) and `visibleOnly` (drop off-screen rows) — use them instead of
  downloading the full 100+ row dumps. `gui/clickInRow` with `row` + `button` texts (partial,
  case-insensitive; button exact match first) scrolls the row into view and clicks the button's
  centre in one call, e.g. row `Meister Mode`, button `V` or `Reset` in Key Binds. Note: after
  restarting the game with a new Pendulum jar, a running agent session still has the old tool
  schemas cached (`_` params, no `clickInRow`) even though the bridge reconnects; the new
  parameters/tool need a fresh agent session to appear in its tool list.
- Selected hotbar slot: `script/eval` with `mc.inv.getSelectedSlot()` (1-9).
- `simulate/scroll` (optional x, y to scroll at), `simulate/mouseDrag`.
- `gui/screenshot` (pass `path` to save it), `health`, `wait`.
- `window/raise` (optional `auto`: true/false): bring the game window in front of other
  windows without giving it focus; clicking any window puts that one in front again. Only use
  it when the user asks to see the game: never raise the window on your own while testing.
  `auto: true` raises it once when loading finishes. Saved in `run/1.20.1-forge/config/pendulum.json`
  (`raise_window`), also in Pendulum's config screen ("Bring Game Window to Front").
- `script/eval` (JavaScript, sandboxed: no Java access): `mc.gui.getTitle()`,
  `mc.executeCommand('/give @s minecraft:diamond_sword')`, inventory via
  `mc.gui.getAllItems()`, `mc.gui.clickSlot(i)`, `mc.gui.quickMoveItem(i)`.

Admin: create test worlds with "Allow Cheats: ON" (the Create New World screen's
`Game Mode` and `Allow Cheats` buttons cycle by clicking), so commands run as an operator.
Choosing Creative already switches Allow Cheats on, so read the button before clicking it.
Use the `/dtk` operator command to inspect and set the mod's player data.

Mouse trap fix: vanilla Minecraft marks its window as focused at startup even when it opened
in the background, then grabs and clips the mouse to the window when it enters gameplay,
trapping the user's cursor in an invisible box. The fork's `FocusGuard` keeps that flag in line
with real focus, so the game only grabs the mouse after the user clicks into it. If the cursor
is ever trapped anyway: click the game window once, then Alt+Tab away.

### Dev-run settings this relies on
- `build.forge.gradle.kts` client run: `--width 1280 --height 720`. ModDevGradle remaps the
  PlayerAnimator and GeckoLib mixin refmaps for the dev client by itself.
- `run/1.20.1-forge/options.txt`: `pauseOnLostFocus:false`, so the game keeps running in the background.
