---
name: add-story-store
description: Steps for adding a database.type backend behind the IStoryStore contract.
metadata:
  tags: agents/skill area/storage
  related: "account-keys module-boundaries"
  updated: "2026-12-26"
---

# Add a Story Store

Rules this task must keep:

- Stories and achievements reference the shared `accounts` table, which other plugins use too. `Account`, `AccountTypes` and `SharedAccounts` come from MCLibs: register an account with `SharedAccounts` before a row references it, and never write that table's columns here.
- Table and column names (`mcstory_stories`, `mcstory_achievements`) match the central server's.
- `common` is pure Java: no server type. MCLibs libraries are `compileOnly` and never shaded.
- Failures: a list read gives an empty list after logging; `initialize`, `story`, `saveStory`, `updateStory` and `award` fail their future.
- Only `MCStoryLifecycle` and `MCStoryProvider` hold the store. Do not add a store getter.

## When to Use

- Adding a new story store next to the SQLite and central stores.

## Steps

1. **Implement the contract.** Add the store under
   `common/src/main/java/io/github/mcipos/mcstory/common/storage/`, or `common/central` for
   a remote service, implementing every method of `api/.../storage/IStoryStore`. Every
   method returns a `CompletableFuture`, so do the work on the store's own thread (see
   `SqliteWorker`), let `shutdown()` finish queued work within a few seconds, and reuse
   `StoryRows` for SQL row mapping.
2. **Register it.** Add a case to the `switch` in `StoryStores.create`, reading its
   settings from the `options` map with `required`, and add the type to
   `StoryStores.SUPPORTED`.
3. **Read its settings.** `StoryStorage.options` passes the `database.<type>` block as the
   options map. Only change it when the block lives elsewhere, as `central_server` does.
4. **Ship the config.** Document the type and add its block under `database` in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/DefaultSettings.java`.
5. **Test.** Add a test under `common/src/test/java/io/github/mcipos/mcstory/common/`
   mirroring `storage/SqliteStoryStoreTest` or `central/CentralStoryStoreTest`.
6. **Docs.** Add a section to `wiki/information/storage.md` and the type to the `database`
   rows of `wiki/guides/configuration.md`.
7. **Verify.** `./gradlew build` with `GITHUB_ACTOR` and `GITHUB_TOKEN` set.

## Related

- [[account-keys|Account Keys]]
- [[module-boundaries|Module Boundaries]]
