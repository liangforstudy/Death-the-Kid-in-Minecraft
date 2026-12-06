---
description: Second DTK test batch - re-checks after the fixes, plus T09-T13 that the first run never reached
---
Run part of the in-game test in `tests/ingame/dtk-test.md`, using the `pendulum` MCP tools.
Read `AGENTS.md` and the "Rules" and "How to do things" sections of the test file first,
and follow them exactly.

If the `pendulum` tools are missing or `health` fails, the game is not running: tell me to
start it with `./gradlew :1.20.1-forge:runClient` and stop.

Context: a first run (Claude Sonnet 4.5, 2026-11-23) stopped after T08. Since then the death
bug and the stray CR in `/dtk show` were fixed, and soul tags now win over the 40-health
elite rule. This batch re-checks those fixes and finishes the rest.

Run only these, in order:
1. Setup steps 1-5. If a world is open, first use the pause menu's `Save and Quit to Title`.
   Create a fresh world named `DTK Batch 2`. Never use another world.
2. T03 Starting values. Also confirm `/dtk show` in `run/1.20.1-forge/logs/latest.log` has no `\r`
   before the line break (the CR fix).
3. T06 Absorbing souls, steps 1-4. Use `mc.player.use()` exactly once per "use";
   NOT `useItem()`. Quote the `/clear ... 0` counts after each step.
4. T07 Mana cap, all steps. Quote the `/item replace` command you ran (with its count) and
   every `/clear ... 0` count, so the leftover stack can be checked.
5. T08 Death (the fix to verify). Quote the `/dtk show` lines before `/kill` and after
   respawning.
6. T09 Save and reload.
7. T10 Changing dimension.
8. T11 Soul drops (day).
9. T12 Night of Madness and tiers (hoglin now expected: corrupted, 2).
10. T13 Errors.

Do not stop early because the run is long: finish every test, or mark the ones you could not
run BLOCKED with the reason. If you cannot see screenshots (no image input), say so in the
report's first lines and mark visual checks BLOCKED rather than guessing.

Write the report as the test file describes, but in
`tests/ingame/reports/batch2_<YYYY-MM-DD_HHMM>_<model name>/report.md`, with the model
you are running as in its first line. For every result quote the exact evidence (chat line,
action-bar text, tool output). Never mark a check PASS without evidence.
Only test and report: do not change code or config.

$ARGUMENTS
