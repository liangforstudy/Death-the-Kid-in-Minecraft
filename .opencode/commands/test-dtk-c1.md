---
description: Phase C1 in-game test (keybinds, Meister Mode, camera, hotbar keys, languages) plus a short regression check
---
Run part of the in-game test in `tests/ingame/dtk-test.md`, using the `pendulum` MCP tools.
Read `AGENTS.md` and the "Rules" and "How to do things" sections of the test file first, and
follow them.

Start with `health`. If the `pendulum` tools are missing or `health` fails, the game is not
running: tell me to start it with `./gradlew :1.20.1-forge:runClient` and stop.

Run only these, in order, and do not stop early:
1. Setup steps 1-5. If a world is open, first use the pause menu's `Save and Quit to Title`.
   Create a fresh world named `DTK C1` (Creative, Allow Cheats ON); if the name exists,
   Minecraft adds a number, say which world you used.
2. T01 Mod is loaded, T03 Starting values (regression).
3. T14 Keybinds in Controls.
4. T15 Meister Mode key and camera, all 6 steps.
5. T16 Hotbar keys in Meister Mode, all 5 steps.
6. T08 Death (regression: Meister Mode and contract after death).
7. T17 Languages, all three. Switch back to `English (US)` at the end.
8. T13 Errors (last).

Tips for these tests:
- Keys: `simulate/pressKey` (`V`, `F5`, `1`-`9`, `R`, `J`, `K`, `B`). Several in a row: one
  `simulate/keySequence` call. Don't hold modifier keys for these tests.
- The camera: judge it from a screenshot. First person shows your hand/held item at the bottom
  right; third person from behind shows your character's back; third person front shows its face.
- Action-bar text fades after about 2 seconds: press the key and take the screenshot right after,
  in back-to-back calls.
- Selected hotbar slot: the white frame in the hotbar in a screenshot, or
  `script/eval` with `mc.player.getSelectedSlot()` if it exists (say which you used).
- Controls: `gui/clickButton` with the button text; in the Key Binds list use `simulate/scroll`
  over the list to reach "Death the Kid", then `gui/enumerateWidgets` to find the buttons.
- Language list: `simulate/selectListItem` with the language name as shown
  (`日本語 (日本)`, `Español (España)`, `简体中文 (中国大陆)`, `English (US)`), then `Done`, then
  `wait` 5 seconds. Scroll the list if needed.

Write the report as the test file describes, in
`tests/ingame/reports/c1_<YYYY-MM-DD_HHMM>_<model name>/report.md`, with the model you are
running as in its first line. For every result quote the exact evidence (chat line, action-bar
text, tool output, screenshot file). Never mark a check PASS without evidence; mark it
BLOCKED with the reason if a tool can't do it. Only test and report: do not change code or config.

$ARGUMENTS
