---
description: Phase D1 in-game test (pact and pistols) plus a short regression check, under 30 tool calls
---
Run part of the in-game test in `tests/ingame/dtk-test.md`, using the `pendulum` MCP tools.
Read `AGENTS.md` and the "Rules" and "How to do things" sections of the test file first, and
follow them. Use one `script/eval` per test where you can; aim for under 30 tool calls.

Start with `health`. If the `pendulum` tools are missing or `health` fails, the game is not
running: tell me to start it with `./gradlew :1.20.1-forge:runClient` and stop.

1. Setup steps 1-5 in a fresh world named `DTK D1` (Creative, Allow Cheats ON).
2. One eval, regression: `/dtk show` (T03 values), `/dtk maxmana 50` and `/dtk maxmana 1001` (both
   rejected), `/dtk maxmana 1000` (accepted), `/dtk contracted true`, `/dtk meister true`,
   `/dtk cast 1` (`success`), `/dtk reset`.
3. T21 Pact and pistols, all steps (do step 1 during Setup, before `/dtk reset`).
4. T13 Errors (last).

Write the report as the test file describes, in
`tests/ingame/reports/d1_<YYYY-MM-DD_HHMM>_<model name>/report.md`, with the model you are
running as in its first line. Quote the evidence for every result; mark a check BLOCKED with the
reason if a tool can't do it. Do not change code or config.

$ARGUMENTS
