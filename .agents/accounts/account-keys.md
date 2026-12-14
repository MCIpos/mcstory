---
name: Account Keys
description: How mcstory keys every story and achievement to an account, and the shared accounts table it must stay in step with.
tags:
  - agents/domain
  - area/accounts
related:
  - "[Add a Story Store](../skills/add-story-store/SKILL.md)"
  - "[Add a Captured Server Event](../skills/add-event-listener/SKILL.md)"
  - "[[0002-key-stories-to-accounts]]"
  - "[[0005-keep-shared-accounts-table-identical]]"
source-paths:
  - common/src/main/resources/schema/accounts/sqlite.sql
  - common/
  - bukkit/
updated: 2026-12-05
---

# Account Keys

Every story and achievement belongs to an account, an `account_type` plus an `account_uuid`.

* Every story and achievement belongs to an account, an `account_type` plus an
  `account_uuid`. A story with no account is about the server as a whole.
* A player always resolves to `player` plus the player UUID (`bukkit/.../host/AccountBinding`).
  MCStory does not read MCIdentity.
* `mcstory_stories` and `mcstory_achievements` reference the shared `accounts` table,
  which MCStory shares with MCMultiverse, MCRealm and other plugins keyed the same way.
* `common/src/main/resources/schema/accounts/sqlite.sql` must stay byte-identical to the
  copy in every plugin that shares it. `SharedAccountsChecksumTest` pins its SHA-256, so
  never edit it alone.
* The SQLite table and column names match the central server's.

Account types and the storage layout for humans: `wiki/information/accounts.md` and
`wiki/information/storage.md`.
