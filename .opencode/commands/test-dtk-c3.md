---
description: Phase C3 in-game test (skill casting, mana, cooldowns, Soul Burst) plus a short regression check
---
Run part of the in-game test in `tests/ingame/dtk-test.md`, using the `pendulum` MCP tools.
Read `AGENTS.md` and the "Rules" and "How to do things" sections of the test file first, and
follow them.

Start with `health`. If the `pendulum` tools are missing or `health` fails, the game is not
running: tell me to start it with `./gradlew :1.20.1-forge:runClient` and stop.

Run only these, in order, and do not stop early:
1. Setup steps 1-5 in a fresh world named `DTK C3` (Creative, Allow Cheats ON). If a world is
   open, first use the pause menu's `Save and Quit to Title`.
2. T03 Starting values.
3. T18 Skill checks and cooldowns, all 8 steps (use world `DTK C3` for the reload).
4. T19 Soul Burst, all 4 steps.
5. T15 and T16 (regression: Meister Mode and hotbar keys), T08 Death.
6. T13 Errors (last).

Write the report as the test file describes, in
`tests/ingame/reports/c3_<YYYY-MM-DD_HHMM>_<model name>/report.md`, with the model you are
running as in its first line. Quote the exact evidence for every result. Never mark a check PASS
without evidence; mark it BLOCKED with the reason if a tool can't do it. Only test and report: do
not change code or config.

$ARGUMENTS
