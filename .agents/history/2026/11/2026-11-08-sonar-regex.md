---
name: 2026-11-08 Sonar Regex
description: Task record for MCStory 0.2.1, clear the three SonarCloud reliability findings on the regexes in Achievement.toKey by trimming underscores without a regex.
tags:
  - agents/history
  - area/common
date: 2026-11-08
---

# 2026-11-08 Sonar Regex

**Status:** done

## Goal

Clear the three open SonarCloud reliability findings on `api/.../model/Achievement.java`
so the `master` quality gate has no open Medium issues, without changing what
`Achievement.toKey` returns.

## Objective

* `Achievement.toKey` uses no `^_+|_+$` or `_+$` regex.
* For every input it returns what 0.2.0 returned.
* `./gradlew build` passes; SonarCloud shows no open issue on `Achievement.java`;
  Publish and Release green on 0.2.1.

## Findings checked

* **L70 `^_+|_+$`, operator precedence:** the pattern already parses as
  `(^_+)|(_+$)`, which is what was meant, so it is a readability finding, not a bug.
* **L70 and L72, super-linear backtracking:** real for the patterns themselves. On
  `"x" + "_".repeat(n) + "x"`, `_+$` tries every underscore as a start and scans the
  whole run each time — 40 000 underscores took about 2 s on JDK 21, four times the
  time of 20 000. In `toKey` the input has already been through `[^a-z0-9]+` → `_`, so
  no run is longer than one and the cost stays linear; the finding cannot be triggered
  through `toKey` today, but the pattern is a trap for the next edit.

## Decisions

The owner was away and asked for the recommended option at every fork.

* **Fix:** build the key in one pass over the lower-cased text, writing one underscore
  for a run of other characters only between two kept characters, then cut to 64 and
  drop a trailing underscore. No regex left in `toKey`.
* **Version:** 0.2.0 → 0.2.1, a patch: behaviour and the `api` are unchanged.

## Tasks

| # | Title | Branch |
|---|---|---|
| 1 | This record | `plan/sonar-regex` |
| 2 | Build achievement keys without a regex | `fix/achievement-key` |
| 3 | Release 0.2.1 | `release/0.2.1` |

## Log

* **Task 1** — this record and its row in the memory index.
* **Task 2** — `Achievement.toKey` builds the key in one pass with no regex: a run of other characters becomes one underscore only between two kept characters, the key stops at 64, and a trailing underscore is dropped. 300 000 random inputs, Unicode included, gave the same key as 0.2.0; `ModelTest.trimsKeysWithoutLeavingUnderscores` covers runs, the 64 cut and a 100 000-underscore input.
* **Task 3** — `project-version` 0.2.0 → 0.2.1 and `wiki/logs/0/2/1/CHANGELOG.md`, listed in the project wiki index. The record is closed.
