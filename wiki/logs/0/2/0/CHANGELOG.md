# Changelog — 0.2.0

**Released:** 2026-11-08

Stories and achievements now belong to an **account**, an `account_type` plus an
`account_uuid`, instead of a player UUID, so the archive can hold a player's, an
identity's, a clan's or any custom owner's history. MCIdentity becomes an optional
account source. Needs MCEngine/server-expressjs 0.3.0 or later for `database.type: central`.

## Breaking

- `Story`, `Achievement` and `StoryEvent` take an `Account` in place of a player UUID;
  `IStoryStore.playerStories` is now `accountStories(account, limit)`, which
  `StoryArchive` also gains, and `achievements` takes an `Account` on both (#13).
- The central client calls `/api/mcstory/accounts/{type}/{uuid}/...`, which only
  server-expressjs 0.3.0 serves (#13).

## Added

- `Account` and `AccountTypes` (`player`, `identity`, `clan`, or any lower-case custom
  type up to 50 characters) in `mcstory-api` (#13).
- `mcstory_record_story` and `mcstory_award_achievement` take `account_type` +
  `account_uuid` as well as `player` (#13).
- MCIdentity as a soft dependency, bound by reflection: with it, a player's stories and
  achievements belong to their active identity; without it, or when it cannot be read,
  to the player. `/story status` names which (#14).
- The [accounts](../../../../information/accounts.md),
  [storage](../../../../information/storage.md) and
  [modules](../../../../information/modules.md) pages (#15).

## Changed

- A 0.1.0 SQLite file is moved to account keys in place on the first start, its rows
  becoming `player` accounts (#13).
- `SqliteStoryStore` holds only its queries; the worker thread, the schema and the row
  mapping are their own classes (#8).
- `AbstractMCStoryPlugin` holds only the enable and disable order; listener and command
  wiring and the `/story status` lines are their own classes (#9).
- MCAgents tool proxies are built once per binding instead of on every chronicle batch
  (#11).
- The wiki is regrouped into `wiki/guides/` and `wiki/information/` (#15).

## Fixed

- A chronicle batch whose agent call fails goes back to the head of the queue and is
  tried once more, instead of being lost (#10).

## Removed

- The unused `CentralHttpClient.write` and `pingHealth` (#12).
