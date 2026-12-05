---
name: 2026-11-14 Profession Wearing
description: Task record for MCStory 0.5.0, every story and achievement keyed to the player account now that MCIdentity is one character per player wearing a profession.
tags:
  - agents/history
  - area/accounts
date: 2026-11-14
---

# 2026-11-14 Profession Wearing

**Status:** done, merged through release 0.5.0

## Goal

MCIdentity 5.0.0 replaced identities with profession wearing: one character per player
UUID, wearing one profession at a time, and it no longer exposes `getActiveIdentity`. A
story archive is no longer split per identity, so MCStory keys every player's stories and
achievements to the player account and stops reading MCIdentity.

## Objective

* Every player resolves to `account_type = player`, `account_uuid` = the player UUID; the
  `(account_type, account_uuid)` key stays in every table, route and API contract.
* `IdentitySource`, `MCIdentityBridge`, `PlayerAccounts.identities` and
  `AccountTypes.IDENTITY` are removed; `AccountBinding` always binds `PlayerAccounts.players()`.
* Every platform `plugin.yml` declares `softdepend: [MCAgents]`.
* The build passes; the chain merges in order and Publish and Release are green.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Record the worn profession on a story | No. Nothing in the archive reads it; it can be added later as event data. |
| Legacy identity rows | None kept. Nothing is in production, so no migration or fallback. |
| Version | `0.5.0`: the `api` loses `AccountTypes.IDENTITY` (pre 1.0, so a minor bump). |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `plan/profession-wearing` | #31 |
| 2 | Key stories to the player | `refactor/profession-wearing` | #32 |
| 3 | Release | `release/0.5.0` | #33 |

## Progress

### Task 1, plan/profession-wearing

* Added this record and its memory index row.
* Next: task 2 removes the MCIdentity binding.

### Task 2, refactor/profession-wearing

* `AccountBinding.bind` always returns `PlayerAccounts.players()`.
* Deleted `common/account/IdentitySource` and `bukkit/host/MCIdentityBridge`; removed
  `PlayerAccounts.identities` and `AccountTypes.IDENTITY`.
* Every platform `plugin.yml` declares `softdepend: [MCAgents]`.
* Local run: bukkit 10, common 22, tools 19 tests pass.
* Docs: `wiki/information/{accounts,ai-tools,modules}.md`,
  `wiki/guides/{installation,commands}.md` and the project wiki index row.
* Next: task 3 cuts 0.5.0.

### Task 3, release/0.5.0

* Set `project-version=0.5.0` and added `wiki/logs/0/5/0/CHANGELOG.md`, listed in the
  project wiki index.
* The chain merges in order #31 to #33; merging #33 runs Publish, then Release.
