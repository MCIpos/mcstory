---
name: 2026-11-08 MCStory Accounts
description: Task record for MCStory 0.2.0, the CODE_PERF clean-up, account keys (account_type + account_uuid) in place of player_uuid, optional MCIdentity, and the wiki rewrite.
tags:
  - agents/history
  - area/accounts
date: 2026-11-08
---

# 2026-11-08 MCStory Accounts

**Status:** done

## Goal

Key every story and achievement by an **account** — an `account_type` plus an
`account_uuid`, as MCEconomy keys wallets — so the archive can hold a player's, an
identity's, a clan's or any custom owner's history. Clean up the hot spots the
CODE_PERF review found first, make MCIdentity an optional account source, and rewrite
the wiki for 0.2.0.

## Objective

* `SqliteStoryStore` holds only its queries; `AbstractMCStoryPlugin` holds only the
  enable and disable order; a failed chronicle batch is put back once; MCAgents tool
  proxies are built once; the unused `CentralHttpClient.write` is gone.
* `api` has `Account` and `AccountTypes`; `Story`, `Achievement`, `StoryEvent`,
  `IStoryStore` and `StoryArchive` take an `Account`.
* The SQLite tables use `account_type` and `account_uuid`, and a 0.1.0 file is migrated
  in place.
* The central client calls `/api/mcstory/accounts/:accountType/:accountUuid/...`
  (MCEngine/server-expressjs 0.3.0).
* With MCIdentity bound, a player's history goes to their active identity; without it,
  to the player.
* `./gradlew build` passes; Publish and Release green on 0.2.0.

## Decisions

The owner was away and asked for the recommended option at every fork.

* **Account type:** free-form lower-case `[a-z][a-z0-9_]{0,49}`; `player`, `identity`
  and `clan` are the well-known values.
* **MCIdentity:** a soft dependency bound by reflection. Bound: `identity` + the active
  identity UUID. Absent, or installed but unbindable: `player` + the player UUID, so the
  archive keeps working.
* **Central:** the `/players` routes are replaced by `/accounts`; no compatibility
  routes, since 0.1.0 was the only client.
* **Version:** 0.1.0 → 0.2.0, a minor bump for the `api` change in 0.x.

## Tasks

| # | Title | Branch |
|---|---|---|
| 1 | This record | `plan/mcstory-accounts` |
| 2 | Split the SQLite store | `refactor/sqlite-store` |
| 3 | Split plugin wiring and status | `refactor/plugin-wiring` |
| 4 | Keep a failed chronicle batch | `fix/chronicle-batch` |
| 5 | Build tool proxies once | `perf/tool-proxies` |
| 6 | Drop the unused central write | `refactor/central-client` |
| 7 | Account keys across api, storage, central and tools | `feat/account-keys` |
| 8 | MCIdentity as an optional account source | `feat/identity-accounts` |
| 9 | Rewrite the project wiki | `docs/wiki` |
| 10 | Release 0.2.0 | `release/0.2.0` |

The server half — `/api/mcstory/accounts` and migration `009` — shipped in
MCEngine/server-expressjs 0.3.0 first.

## Log

* **Task 1** — this record and its row in the memory index.
* **Task 2** — `SqliteStoryStore` keeps only its queries; the thread and connection move to `SqliteWorker`, the DDL to `SqliteSchema`, the row mapping to `StoryRows`, and the work type to `SqlWork`.
* **Task 3** — `AbstractMCStoryPlugin` keeps only the enable and disable order; listener and command wiring move to the package-private `ListenerRegistrar` (the MCIdentity shape), and the `/story status` lines to `StatusReport`.
* **Task 4** — a batch whose agent call fails goes back to the head of the queue once (`EventQueue.requeue`); a second failure drops and counts it. `wiki/ai-tools.md` says so.
* **Task 5** — `MCAgentsBridge` builds each tool's `AITool` proxy once per binding and reuses it for registration and every chronicle batch.
* **Task 6** — the unused `CentralHttpClient.write` and `pingHealth` are removed; the class doc says why MCStory's copy differs from MCIdentity's.
* **Task 7** — `Account(type, uuid)` and `AccountTypes` (`player`, `identity`, `clan`, or any lower-case custom type) replace the player UUID on stories, achievements and events. SQLite moves an 0.1.0 file to `account_type` + `account_uuid` in place; the central store calls `/api/mcstory/accounts/...`; the write tools take `player` or `account_type` + `account_uuid`.
* **Task 8** — MCIdentity is a soft dependency, bound by reflection (`MCIdentityBridge`, the MCEconomy shape). Bound, a player's stories and achievements go to `identity` + their active identity; absent, unbindable, or with no identity equipped, to `player`. `/story status` names which.
* **Task 9** — the wiki is regrouped into `wiki/guides/` (installation, configuration, commands) and `wiki/information/` (accounts, storage, AI tools, modules) for 0.2.0; the README links to them.
* **Task 10** — `project-version` 0.1.0 → 0.2.0 and `wiki/logs/0/2/0/CHANGELOG.md`, listed in the project wiki index. The record is closed.
