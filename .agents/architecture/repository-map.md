---
name: Repository Map
description: The mcstory layout, Gradle modules, build commands, version carrier and release workflow.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[module-boundaries]]"
  - "[[account-keys]]"
  - "[[permission-nodes]]"
source-paths:
  - settings.gradle
  - build.gradle
  - gradle.properties
  - api/
  - common/
  - tools/
  - bukkit/
  - platforms/
updated: 2026-12-05
---

# Repository Map

Orientation for `mcstory`, a Bukkit-family plugin published as `MCIpos/mcstory`.

MCStory is a Bukkit-family plugin (SpigotMC, PaperMC, Folia) published as
`MCIpos/mcstory`, group `io.github.mcipos`, root package `io.github.mcipos.mcstory`.

## Modules

| Module | Holds | Server API |
|---|---|---|
| `api` | `StoryArchive`, the model records (`Account`, `AccountTypes`, `Story`, `Achievement`, `StoryEvent`), `IStoryStore`. Published as `mcstory-api`. | none |
| `common` | Account resolution (`account`), the SQLite store (`storage`), the central-server store (`central`), the chronicle prompts and event queue (`chronicle`). Published as `mcstory-common`. | none |
| `tools` | The MCAgents AI tools and `MCAgentsToolAdapter`, reaching the plugin through `StoryToolPort`. Published as `mcstory-tools`. | none |
| `bukkit` | `/story` commands, listeners, config, permissions, the scheduler abstraction, the MCAgents bridge. Published as `mcstory-bukkit`. | `spigot-api` |
| `platforms:spigotmc`, `papermc`, `foliamc` | One `MCStoryPlugin` per server, plus the Folia scheduler. | that server's API |
| `platforms:engine` | `MCStoryEnginePlugin`, shading every module into the universal `MCStory` jar. | `folia-api` |

The root `build.gradle` applies the `io.github.mcengine.build-logic` convention plugin
and adds `tools` to `publishedModules`.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the tests (in `common`, `tools`, `bukkit`). Finishes with `exportJar`. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal jar. |
| `./gradlew :platforms:engine:exportJar` | Copy the jar to the root `build/`, and to `ENGINE_PLUGIN_JAR_PATH` when set. |

## Version and release

* The version carrier is `project-version` in `gradle.properties`. Every `plugin.yml`
  takes its version from it.
* Release notes live in `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`.
* `.github/workflows/publish.yml` publishes and tags when a `release/{version}` pull
  request merges into `master`; `release.yml` then drafts the release.

## Local paths

* `.agents/plans/` is git-ignored working space.
* `build/`, `.gradle/` and `**/out/` are generated.

## Human docs

Configuration, commands, accounts, storage, AI tools and modules are documented in
`wiki/information/` and `wiki/guides/`.
