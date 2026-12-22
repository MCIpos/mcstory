---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCStory with build-logic 0.3.0 from one platform module, taking shared code from MCLibs and reporting failed story reads; closes with release 0.7.0.
tags:
  - agents/history
  - area/build
date: 2026-12-22
---

# Optimize Plugin

**Status:** in progress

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
