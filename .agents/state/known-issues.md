---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the repository.
tags:
  - agents/state
updated: 2026-12-24
---

# Known Issues

## Only SQLite and central storage ^storage-backends

- **Where:** `common/`
- **Symptom:** No MySQL, PostgreSQL or MongoDB backend exists. Stories live in SQLite or on the central server.
- **Workaround:** Use `central` for a shared archive.
- **Evidence:** [[2026-11-08-mcstory-bootstrap]]

## A failed list read looks like an empty list ^list-read-failure

- **Where:** `IStoryStore#recentStories`, `accountStories` and `achievements`, both stores
- **Symptom:** When the archive cannot be read, `/story recent`, `/story achievements` and the matching AI tools answer that there is nothing yet. The failure is only in the server log.
- **Workaround:** Check the log and `/story status`. The empty list is part of the `IStoryStore` contract; changing it also changes what plugins calling `MCStoryProvider` see.
- **Evidence:** the `exceptionally` handlers in `SqliteStoryStore` and `CentralStoryStore`

## No tests in api and the engine module ^limited-test-coverage

- **Where:** `api/`, `platforms/engine/`
- **Symptom:** Only `common`, `tools` and `bukkit` have test source sets.
- **Workaround:** See [Build and Test mcstory](../skills/build-and-test/SKILL.md).
- **Evidence:** `api/` and `platforms/engine/` have no `src/test` directory.
