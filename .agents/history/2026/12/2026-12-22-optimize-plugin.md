---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCStory with build-logic 0.3.0 from one platform module, taking shared code from MCLibs and reporting failed story reads; closes with release 0.7.0.
tags:
  - agents/history
  - area/build
date: 2026-12-22
---

# Optimize Plugin

**Status:** done, merged through release 0.7.0

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, and code other MCEngine family plugins also carry comes from the MCLibs plugin.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, `platforms/` |
| 2 | Use MCLibs for shared code and remove dead code | `refactor/single-responsibility` | every module, `plugin.yml` |
| 3 | Report a failed story read as a failure | `fix/story-read` | `common`, `tools` |
| 4 | Release 0.7.0 | `release/0.7.0` | version, changelog, human docs |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies what each module build file configured before. `api` and `platforms/engine` have none left.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever released. Their `config.yml`, which was three identical files, and the Folia scheduler moved to `platforms/engine`.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone; the GitHub release ships the jar.
- `./gradlew build` passes, and the engine jar holds the same resources and classes as before apart from the removed entry points.

### Task 2: refactor/single-responsibility

- `ChroniclerTest` came first: it locks when a batch is taken, retried once and dropped, which had no test.
- MCLibs replaces the account key and the `accounts` statement, which was byte-identical, the central HTTP client, the schedulers, the `agents` settings, the tool mirror with its reflective adapter, and `MCAgentsBridge`: [[0006-shared-code-from-mclibs]].
- `PlayerAccounts` and `AccountBinding` are gone: they had one implementation, and `Account.player` says the same.
- `StoryAgent` holds what the chronicler and the story writer both did, and `StoryTool` what the seven tools repeated. Tool names and permission nodes are unchanged; `ToolPermissionTest` and `PermissionsTest` lock them.
- One entry point is left, `MCStoryPlugin` in `bukkit`; `platforms/engine` holds only resources.
- The MCLibs HTTP client closes without waiting, so `CentralStoryStore` waits up to five seconds for writes on their way, as `SqliteWorker` does.
- The old `agents.model` key is no longer read.

### Task 3: fix/story-read

- `IStoryStore#story` fails when the read failed, in both stores. It answered "empty", so `mcstory_get_story` and `mcstory_update_story` told the AI that no story has that id. Tests in both stores failed before.
- The list reads still answer an empty list on failure: [[known-issues#^list-read-failure]].

### Task 4: release/0.7.0

- `project-version` is 0.7.0, with `wiki/logs/0/7/0/CHANGELOG.md`. A minor version while the major is 0: the plugin needs MCLibs, and library classes are gone.
- `./gradlew build` passes. Not run on a live server.
