---
name: Project Status
description: Current state of the mcstory repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2027-01-02
---

# Project Status

> [!abstract] Snapshot
> mcstory builds MCStory `0.18.0`, a plugin that gathers server and plugin events, has an MCAgents agent write them as stories, and stores them in SQLite or on the central server. It needs the MCLibs plugin.

## Implemented Capabilities

- One API file, `MCStoryProvider`: complete, see [[0007-one-api-file]]
- Skills for users of the plugin in `skills/`: complete
- Stories keyed by account type and UUID: complete, see [[account-keys]]
- SQLite store and central-server store: complete, see [[repository-map]]
- `/story` commands, including `/story create <prompt>`, each behind a permission node: complete, see [[permission-nodes]]
- MCAgents tools (`RecentStoriesTool`, `GetStoryTool`, `RecordStoryTool`, `UpdateStoryTool`, `CreateStoryTool`, `DeleteStoryTool`): complete, see [Add an AI Tool](../skills/add-ai-tool/SKILL.md)
- MCAchievement's AI tools borrowed by MCStory's agent (`AchievementTools`): complete, see [[0010-achievements-belong-to-mcachievement]]
- Chronicle event queue and agent prompts in `common`, run by `StoryAgent` in `bukkit`: complete, see [[repository-map]]
- Publish and Release GitHub workflows: complete, see [[release-workflows]]
- `/story version check` and one check after every server start, through `PluginVersions` of MCLibs.
- `/story ask` and `/story chat`, and settings in the database of MCLibs: complete, see [[0009-settings-from-mclibs]]
- `/story log`, and every change in the event and audit log of MCLibs: complete, see [[2026-12-28-event-and-audit-log]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | passed on Java 21 against Paper 1.21 (no JDK 25) | 2027-01-02 |
| Universal jar | `./gradlew :bukkit:shadowJar` | passed | 2026-12-25 |

## Versions and Environment

- `project-version=0.18.0` in `gradle.properties`.
- Java 25 toolchain from the convention plugin applied in `build.gradle`; see [[repository-map]].
- Server API 26.4, set by the convention plugin: `spigot-api` for `bukkit`.
- Shared code from MCLibs `0.20.0` (`compileOnly`, `depend`): see [[0006-shared-code-from-mclibs]]. Gson and the SQLite driver come from the server. Tests: JUnit `6.1.3`, set by the convention plugin.
- Tests exist in `common`, `tools` and `bukkit`; `api` has none.

## Last Change

- [[2027-01-02-story-alert|Story Alert and Player Lookup]]
- [[2027-01-02-achievements-to-mcachievement|Release 0.18.0: achievements moved to MCAchievement]]
