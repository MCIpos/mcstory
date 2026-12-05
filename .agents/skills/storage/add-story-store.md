---
name: Add a Story Store
description: Steps for adding a database.type backend behind the IStoryStore contract.
tags:
  - agents/skill
  - area/storage
related:
  - "[[account-keys]]"
  - "[[module-boundaries]]"
updated: 2026-12-05
---

# Add a Story Store

Rules this task must keep: [[account-keys|Account Keys]] (the shared `accounts`
table and the central server's table names) and
[[module-boundaries|Module Boundaries]].

## When to Use

- Adding a new story store next to the SQLite and central stores.

## Steps

1. **Implement the contract.** Add the store under
   `common/src/main/java/io/github/mcipos/mcstory/common/storage/`, or `common/central` for
   a remote service, implementing every method of `api/.../storage/IStoryStore`. Every
   method returns a `CompletableFuture`, so do the work on the store's own thread (see
   `SqliteWorker` and `DaemonExecutors`), and reuse `StoryRows` for SQL row mapping.
2. **Register it.** Add a case to the `switch` in `StoryStores.create`, reading its
   settings from the `options` map with `required`, and add the type to
   `StoryStores.SUPPORTED`.
3. **Read its settings.** `StoryStorage.options` passes the `database.<type>` block as the
   options map. Only change it when the block lives elsewhere, as `central_server` does.
4. **Ship the config.** Document the type and add its block under `database` in the three
   `platforms/{spigotmc,papermc,foliamc}/src/main/resources/config.yml`, kept identical.
5. **Test.** Add a test under `common/src/test/java/io/github/mcipos/mcstory/common/`
   mirroring `storage/SqliteStoryStoreTest` or `central/CentralStoryStoreTest`.
6. **Docs.** Add a section to `wiki/information/storage.md` and the type to the `database`
   rows of `wiki/guides/configuration.md`.

## Related

- [[account-keys|Account Keys]]
- [[module-boundaries|Module Boundaries]]
