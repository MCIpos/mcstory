---
name: Project Status
description: Current state of the mcstory repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-05
---

# Project Status

> [!abstract] Snapshot
> mcstory builds MCStory `0.6.0`, a plugin that gathers server and plugin events, has an MCAgents agent write them as stories and achievements, and stores them in SQLite or on the central server. The agent docs were rebuilt on 2026-12-05; code and build files were not touched.

## Implemented Capabilities

- Stories and achievements keyed by account type and UUID: complete, see [[account-keys]]
- SQLite store and central-server store: complete, see [[repository-map]]
- `/story` commands, including `/story create <prompt>`, each behind a permission node: complete, see [[permission-nodes]]
- MCAgents tools (`RecentStoriesTool`, `MyAchievementsTool`, `GetStoryTool`, `RecordStoryTool`, `UpdateStoryTool`, `CreateStoryTool`, `AwardAchievementTool`): complete, see [Add an AI Tool](../skills/add-ai-tool/SKILL.md)
- Chronicle event queue and agent prompts in `common`: complete, see [[repository-map]]
- Publish and Release GitHub workflows: complete, see [[release-workflows]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run | 2026-12-05 |
| Universal jar | `./gradlew :platforms:engine:shadowJar` | not run | 2026-12-05 |

## Versions and Environment

- `project-version=0.6.0` in `gradle.properties`.
- Java 25 toolchain from the convention plugin applied in `build.gradle`; see [[repository-map]].
- Server APIs 26.3: `spigot-api 26.3-R0.1-SNAPSHOT` in `bukkit/build.gradle`, `folia-api 26.3.build.5-alpha` in `platforms/foliamc/build.gradle`.
- Runtime library in `plugin.yml`: `gson 2.13.1`. Tests: JUnit `6.1.0`.
- Tests exist in `common`, `tools` and `bukkit`; `api` and the platform modules have none.

## Last Change

- [[2026-12-05-update-agent-docs|Update Agent Docs]]
