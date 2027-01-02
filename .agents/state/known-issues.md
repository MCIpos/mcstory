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

- **Where:** `IStoryStore#recentStories` and `accountStories`, both stores
- **Symptom:** When the archive cannot be read, `/story recent` and the matching AI tool answer that there is nothing yet. The failure is only in the server log.
- **Workaround:** Check the log and `/story status`. The empty list is part of the `IStoryStore` contract; changing it also changes what plugins calling `MCStoryProvider` see.
- **Evidence:** the `exceptionally` handlers in `SqliteStoryStore` and `CentralStoryStore`

## An unoffered MCAchievement tool can still be named ^unoffered-tools

- **Where:** MCAgents `ToolRegistry#execute`
- **Symptom:** A tool name the AI was not offered is looked up among all registered tools. MCStory's own agent runs as the server, so only MCAgents' confirmation mode stands between it and, say, `achievement_delete`.
- **Workaround:** None in MCStory; the fix belongs in MCAgents.
- **Evidence:** `this.tools.get(name)` fallback in `ToolRegistry`

## No tests in api ^limited-test-coverage

- **Where:** `api/`
- **Symptom:** Only `common`, `tools` and `bukkit` have test source sets.
- **Workaround:** See [Build and Test mcstory](../skills/build-and-test/SKILL.md).
- **Evidence:** `api/` has no `src/test` directory.
