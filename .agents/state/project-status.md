---
name: Project Status
description: Current state of the mcstory repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-22
---

# Project Status

> [!abstract] Snapshot
> mcstory builds MCStory `0.6.0`, a plugin that gathers server and plugin events, has an MCAgents agent write them as stories and achievements, and stores them in SQLite or on the central server. The agent docs were rebuilt on 2026-12-05; code and build files were not touched.

## Implemented Capabilities

- Stories and achievements keyed by account type and UUID: complete, see [[account-keys]]
- SQLite store and central-server store: complete, see [[repository-map]]
- `/story` commands, including `/story create <prompt>`, each behind a permission node: complete, see [[permission-nodes]]
- MCAgents tools (`RecentStoriesTool`, `MyAchievementsTool`, `GetStoryTool`, `RecordStoryTool`, `UpdateStoryTool`, `CreateStoryTool`, `AwardAchievementTool`): complete, see [Add an AI Tool](../skills/add-ai-tool/SKILL.md)
- Chronicle event queue and agent prompts in `common`, run by `StoryAgent` in `bukkit`: complete, see [[repository-map]]
- Publish and Release GitHub workflows: complete, see [[release-workflows]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | passed | 2026-12-22 |
| Universal jar | `./gradlew :platforms:engine:shadowJar` | passed | 2026-12-22 |

## Versions and Environment

- `project-version=0.6.0` in `gradle.properties`.
- Java 25 toolchain from the convention plugin applied in `build.gradle`; see [[repository-map]].
- Server API 26.3, set by the convention plugin: `spigot-api` for `bukkit`.
- Shared code from MCLibs `0.1.0` (`compileOnly`, `depend`): see [[0006-shared-code-from-mclibs]]. Gson and the SQLite driver come from the server. Tests: JUnit `6.1.2`, set by the convention plugin.
- Tests exist in `common`, `tools` and `bukkit`; `api` and `platforms/engine` have none.

## Last Change

- [[2026-12-05-update-agent-docs|Update Agent Docs]]
