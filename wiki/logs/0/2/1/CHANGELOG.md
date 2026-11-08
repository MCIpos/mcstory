# Changelog — 0.2.1

**Released:** 2026-11-08

A patch release. Nothing a server or a plugin calls changes; it clears the three
SonarCloud reliability findings on `Achievement.toKey`.

## Fixed

- `Achievement.toKey` no longer uses the `^_+|_+$` and `_+$` regexes, which SonarCloud
  flags for unclear operator precedence and for super-linear backtracking on long runs of
  underscores. It now trims underscores in one pass and returns the same key for every
  input as 0.2.0 (#18).

## Upgrading

Drop in the new jar. No config, storage or central change; MCEngine/server-expressjs
0.3.0 or later is still what `database.type: central` needs.
