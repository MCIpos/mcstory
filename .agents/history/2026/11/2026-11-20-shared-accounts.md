---
name: 2026-11-20 Shared Accounts
description: Task record for MCStory 0.6.0, every account with a story or an achievement registered in the shared accounts table, and the MCMultiverse and MCRealm soft depends.
tags:
  - agents/history
  - area/accounts
date: 2026-11-20
---

# 2026-11-20 Shared Accounts

**Status:** done, merged through release 0.6.0

## Goal

MCMultiverse and MCRealm keep a shared `accounts` table that every plugin keyed by
`account_type` + `account_uuid` can register its accounts in. MCStory creates the same table
with the same statement, registers an account before it writes a story or an achievement
for it, and points `mcstory_stories` and `mcstory_achievements` at it. Every `plugin.yml`
soft depends on MCMultiverse and MCRealm, so when either is installed it loads first and
creates the table.

## Objective

* `accounts` is created with the shared SQLite statement, byte for byte; a unit test pins
  its SHA-256. SQLite is the only SQL backend MCStory has.
* An account is inserted into `accounts` if missing before a story or an achievement is
  written for it.
* Both tables keep `TEXT` account columns, the shared SQLite type, and gain a composite
  foreign key to `accounts`; a story about the world keeps a null account.
* The central backend is untouched; `account_property` is not created.
* `softdepend` lists MCAgents, MCMultiverse and MCRealm on every platform.
* The build passes, the Sonar gate passes, the chain merges in order and Publish and
  Release are green.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Version | `0.6.0`: the schema changes, the API does not. |
| The 0.1.0 in-place migration | Removed. The new foreign keys could not hold the old rows, and nothing is in production. |
| `ON DELETE` on the foreign keys | None (the default restrict): deleting an account must not delete the archive. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `plan/shared-accounts` | #34 |
| 2 | Shared accounts table | `feat/shared-accounts` | #35 |
| 3 | Soft depend on MCMultiverse and MCRealm | `chore/softdepend-universe` | #36 |
| 4 | Release | `release/0.6.0` | #37 |

## Progress

### Task 1, plan/shared-accounts

* Added this record and its memory index row.
* Next: task 2 creates the shared table.

### Task 2, feat/shared-accounts

* `schema/accounts/sqlite.sql` holds the shared statement byte for byte;
  `SharedAccountsChecksumTest` pins its SHA-256.
* `SqliteSchema` creates `accounts`, then both tables with the foreign key, and registers
  an account before `saveStory`, `updateStory` and `award`; the 0.1.0 migration and its
  test are gone. `SqliteWorker` opens its connection with `foreign_keys` on.
* Docs: `wiki/information/storage.md`.
* Local run: the build passes, 53 tests.
* Next: task 3 adds the soft depends.

### Task 3, chore/softdepend-universe

* Every `plugin.yml` soft depends on MCAgents, MCMultiverse and MCRealm.
* Docs: `wiki/guides/installation.md`.
* Next: task 4 cuts 0.6.0.

### Task 4, release/0.6.0

* Set `project-version=0.6.0` and added `wiki/logs/0/6/0/CHANGELOG.md`, listed in the
  project wiki index.
* The chain merges in order #34 to #37; merging #37 runs Publish, then Release.
