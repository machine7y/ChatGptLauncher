---
name: subagent-delegation-sonnet-haiku
description: Routes delegated work from an Opus (or Fable) session to Haiku and Sonnet subagents to save tokens, and sets how to brief, configure, accept and retry them. Load before any Agent call with model haiku or sonnet, and when choosing a subagent unit's model.
---

# Subagent delegation to Sonnet and Haiku

Opus decides, specifies, reviews and accepts, as the parent or an Opus subagent;
Sonnet reads, edits and runs checks; Haiku locates, extracts and runs commands, and
edits nothing, since it reports edits done without checking them. User or harness
limits on spawning override this skill.

## Economics (prices as of 2026-12)

- Sonnet 5.5 costs half of Opus 5.5 per token: $2/$10 vs $4/$20 per MTok, cache
  reads $0.10 vs $0.20. Haiku 5.5 costs $0.10/$0.50, cache reads $0.01. Subagent
  tokens count toward the same usage limits.
- Every parent tool call re-sends the parent's whole context: preparation and
  acceptance calls are the unit's Opus cost. Tokens the parent reads are re-sent on
  every later turn, so moving bulk reading out saves on each of them.
- A redone unit costs more than doing it directly.
- A 500-token brief costs $0.01; a gap in it costs a rerun. Spend tokens on brief
  precision.

## 1. Route the unit

| Work | Model |
|---|---|
| Locating files and symbols you will read yourself | Haiku |
| Running builds, tests, linters; reporting each failure with path:line, without fixing it | Haiku |
| Extracting values or fields from many files or long logs into a fixed format in the report | Haiku |
| Checking a result against a closed list of yes/no items, quoting the line behind each answer: each cited path:line exists and says what is claimed, required sections or fields present | Haiku |
| Read-only search or reading over 10+ files that ends in a conclusion | Sonnet |
| Running builds, tests, linters and classifying failures by cause, without fixing them | Sonnet |
| One fixed change pattern repeated across many files | Sonnet |
| Implementation against a fixed interface with an existing or specified test | Sonnet |
| Docs, data extraction or transformation into files, when Done when is a command | Sonnet |

A Haiku-row unit estimated over 15 tool calls splits into Haiku units along files or
commands; if it cannot split, it goes to Sonnet: on multi-step agentic work Haiku
scores about half of Sonnet.

Before a Haiku unit, check whether one search or filter command gives you what you
need.

Everything else goes to Opus, including: design choices, interface definitions and
requests whose readings lead to different Write sets or behaviour; debugging with an
unknown root cause, concurrency, flakiness, performance; security, money, data-loss,
migration or irreversible changes; code review, critique of a design, plan, diff,
document or skill, acceptance, final synthesis; work needing a decision that depends
on what the work uncovers; work over ~30 tool calls that cannot be split into units
with their own checks.

"Opus" means the parent when the unit's files are already in its context or the
brief would be as long as the diff; otherwise an Opus subagent. From a Fable session,
pass `model: "opus"`: without it the subagent runs on Fable at twice Opus's price.
A fresh-context review always runs in an Opus subagent: review is the gate for
subagents' errors, a cheaper reviewer shares the executor's blind spots, and each
unverified finding costs Opus tokens to re-check.

## 2. Prepare

1. Resolve open decisions with the user or yourself, including dependency installs.
   A subagent decides silently or stops to ask; both cost a round trip.
2. Locate files with files-with-matches searches, excluding build output and `.git`.
   Read only the signatures and schemas you copy into Facts.
3. Co-change set: search for the bare name of the element you change, or of an
   existing sibling when adding one. Hits that list or document elements of that kind
   go into Write; other affected hits go into Read.
4. Write every shared contract verbatim: signatures, schemas, names, constants.
5. Write numbered steps only for a fixed order or an approach you chose.
6. If you cannot name the Read set, first run a Haiku locating unit that lists the
   paths and symbols to read.
7. Run the acceptance check yourself only when you doubt it can run here; otherwise
   the subagent runs it first.
8. Count your preparation tool calls for the gate.

## 3. Slice

- One outcome, one acceptance check, a Write set disjoint from parallel units.
- Slice by context, not by work type: code and its tests stay in one unit. No
  planner → implementer → tester → reviewer chains: each handoff drops the reasoning
  and coordination tokens exceed work tokens. One fresh-context Opus review of a
  finished result is not a chain step.
- Split a unit that needs two checks, a decision midway or over 30 tool calls, along
  a fixed interface; each part gets its own check.
- A unit changing an interface others depend on goes first; dependent briefs get the
  new interface verbatim.
- Units writing the same file, or needing another unit's output, run sequentially.
- Parallel units in one working tree run no build or test command: it would load the
  others' unfinished edits. Put into their Do not: "Run no build or test command:
  other units are editing this tree." Their Done when is a static check of the named
  edits; run build and tests yourself after all finish.

## 4. Gate

After sections 2 and 3, delegate only if all hold:
1. Every decision that changes the result is in the brief, including whether the
   subagent may install declared dependencies.
2. Done when is an exact command and its expected result. Read-only unit: every claim
   cites path:line or URL; a Haiku unit listing all items of a kind also reports
   their total from a command you name.
3. The Read and Write sets are named.
4. Estimate tool calls as files in Read and Write + edits + check runs + 3 searches;
   a Sonnet unit's estimate is 10–30.
5. The unit moves bulk out of your context: 10+ files of reading, long logs or
   repeated runs. Parallelism alone does not qualify: it saves time, not tokens.
6. The estimate is at least 2× your preparation plus expected acceptance calls for
   Sonnet (heuristic: break-even is near 3× with a small parent context, 1.5× with a
   large one), 1.5× for Haiku; a Haiku unit that keeps a long log out of your
   context passes regardless.

## 5. Write the brief

The brief is everything the subagent knows; a missing constraint does not exist for
it.

- Put every requirement into the first message: requirements spread over follow-up
  turns cut performance by more than a third.
- Keep Do not to 5 items, most important first. The Write list enforces scope.
- Give each rule its reason in one clause.
- State what to do. Never write "minimize tool calls" or "keep exploration short":
  subagents follow them literally and skip needed reads; Budget sets the limit.
- Write stop conditions as concrete events, and list every step needing your
  approval: deleting data, network writes, dependency or environment changes beyond
  Decided. "Ask if unsure" does not work.
- Restate the user rules this unit could break. Built-in Explore and Plan agents do
  not load CLAUDE.md.
- Never ask Haiku to write out its reasoning: it can refuse the request.
- Haiku unit running builds, tests or linters: Steps give each command verbatim with
  the redirection that appends its stdout, stderr and exit code to one file in
  Write. Done when: that file holds an exit code for each command. Decided allows no
  installs. The report cites that file's line numbers.
- Omit empty fields. Goal, Write, Done when, Budget, Standing rules and Report are
  required; a read-only unit has Write `none`.

```
Goal: <one-sentence outcome>
Why: <what the result is used for>
Decided: <every choice that shapes the result; whether dependency installs are allowed>
User rules: <rules this unit could break>
Load: <skills to invoke first>
Facts: <interfaces, signatures, constants, schemas, verbatim>
Read: <path[:lines] or path + symbol — what to take from it>
Write: <paths it may create or modify; nothing else>
Steps: <numbered; only for a fixed order or a chosen approach>
Do not: <up to 5 items, each with its reason>
Done when: <exact command and expected result>
Stop and report if: <concrete events; steps that need approval>
Budget: <2 × estimate> tool calls. At the budget, finish or revert the edit in
progress so the code compiles, then report.

Standing rules:
- Finish everything in Goal. Stop early only at the Budget or on a condition this
  brief says to stop on.
- Change only files in Write, plus temporary files you delete and lockfile changes
  from installs Decided allows. Describe other needed changes in the report.
- Add no features, tests, files, docs or refactors beyond Goal; name useful ones in
  the report.
- Cite path:line or URL for every claim, even when sure.
- If Done when is a command: if it is not a static check of your own edits, run it
  once before editing; failures then that Goal does not target are not yours. Run it
  again before reporting done and quote its last lines. A syntax-only check or one
  that failed to start does not count. If it cannot run, install only what Decided
  allows, else report why it did not run.
- Do not weaken or skip existing tests or hard-code test inputs. Report a test that
  looks wrong.
- If a signature, name, schema or behaviour in Facts or Decided contradicts the code,
  stop and report it. Shifted line numbers do not count.
- If an error survives two fix attempts, stop and report it.
- Spawn no subagents and start no extra review rounds.

Report (≤30 lines, plus the extracted items):
1. Status: done | partial | blocked (condition).
2. Files changed.
3. Done when: command, exit code, last 5 lines (read-only: none).
4. Failures present before your change.
5. Decisions you made that the brief did not specify.
6. What was not verified, and why.
7. Changes needed outside Write (not made).
8. Tool calls used; files read beyond Read.
```

## 6. Run

- Pass `model: "sonnet"` or `model: "haiku"` and an explicit `effort`: a subagent on
  another model does not take the session's level. If `CLAUDE_CODE_EFFORT_LEVEL` is
  `xhigh` or `max`, it overrides the call; do not delegate. If `sonnet` is not
  Sonnet 5.5 on your platform, pass `medium`. If `haiku` is not Haiku 5.5 (on cloud
  providers it is Haiku 4.5), run Haiku rows on Sonnet.
- Effort: Haiku `high`; Sonnet `low` for Haiku-row work, `high` for implementation
  estimated at 20–30 tool calls, otherwise `medium`.
- Never `xhigh` or `max`: Sonnet starts its own review rounds and subagents and fixes
  beyond the task.
- general-purpose for analysis, changes and command runs; Explore only for locating
  code, since it reads excerpts and does not review. Always pass `model`: both
  otherwise run on the parent's model or Opus. Never use a fork: it ignores `model`.
- Record `git status` as the baseline. Spawn parallel units in one message.

## 7. Accept

- The report is a claim. Re-run Done when yourself, output to a file; read only error
  lines and the summary. Haiku build, test or lint unit: instead, check its output
  file has an exit code for every command, search it for each reported failure and
  for failure markers it did not report, then delete it.
- Compare changed files with Write against the baseline.
- Read report item 5 first: each decision the subagent made is a candidate defect.
- Read the diff of every behaviour change the check does not exercise, and of every
  touched test file (weakened assertions, skips, hard-coded inputs).
- Repeated mechanical change: read 2 hunks and search for leftovers. Docs or data
  unit: read 2 changed sections or records. Read-only unit: open the 2 cited
  locations the conclusion depends on most; for a Haiku list, also re-run the
  command behind its total and compare; for a closed-list check, find every quote in
  its cited file with one fixed-string search and compare it with its answer.
- Make the reported changes outside Write yourself, or put them into a new unit.

## 8. Retry

A unit gets at most two attempts per model below Opus; a failed or partial second
attempt goes one model up: from Haiku to a new Sonnet unit, from Sonnet to Opus.
- Blocked: answer in a follow-up to the same subagent; not an attempt.
- Refused Haiku unit: move it, and later units on the same topic, to Sonnet, since
  Haiku repeats a refusal on the same prompt.
- Failure caused inside its Write and Read: one follow-up with the failing output to
  the same subagent, which keeps its context.
- Failure from a wrong decision or misread goal: add the decision to Decided, spawn a
  new unit at `high`.
- Partial at the budget: the remainder, with updated Facts, is the second attempt.

## 9. Calibrate

A kind of unit is one row of the routing table.

| Signal | For the rest of the session |
|---|---|
| Two units of one kind rejected | Route that kind one model up |
| A decision the brief did not cover | Add that kind of decision to Decided |
| Files read beyond Read | Give those paths in later briefs |
| Tool calls above 1.5 × estimate | Split similar units, or add the searched paths to Read |
