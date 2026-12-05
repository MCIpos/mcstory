---
name: 2026-11-08 MCStory Bootstrap
description: Task record for the initial MCStory build and its central sync, the agreed plan and one entry per task, through the first release.
tags:
  - agents/history
  - area/bootstrap
date: 2026-11-08
---

# 2026-11-08 MCStory Bootstrap

**Status:** complete

## Goal

A storytelling and archivist plugin for SpigotMC, PaperMC and FoliaMC. It takes raw
events from the server and from other plugins, has an MCAgents agent write them up as
lore and achievements, and keeps the archive locally or on the central server.

## Objective

* `./gradlew build` passes on a multi-project build laid out like MCIdentity: `api`,
  `common`, `tools`, `bukkit`, `platforms:{spigotmc,papermc,foliamc,engine}`, Java 25,
  the same `gradle.properties` keys, GitHub Packages publishing of `api`, `common` and
  `bukkit`.
* Spigot, Paper, Folia and the universal engine jar share one bootstrap.
* `tools/` exposes MCAgents tools through the reflective adapter; no compile
  dependency on MCAgents.
* `config.yml` ships the `agents` block (token and nine modalities, all `global`),
  parsed by `AgentsSettings` and resolved through `MCAgentsGlobal`.
* `database.type: central` with a `central_server` block sends the archive to
  `/api/mcstory` on `MCEngine/server-expressjs`, through `common.central`.
* Thin Publish/Release callers of the shared `MCEngine/actions` workflows.

## Decisions

The owner was away and asked for the recommended option at every fork.

* **Storage:** SQLite by default (the driver ships with Spigot and Paper) and
  `central`; no MySQL, PostgreSQL or MongoDB in 0.1.0.
* **Writing lore:** events wait in a bounded in-memory queue; every
  `chronicle.interval_seconds` MCStory runs its own agent as the server with the
  write tools, so stories and achievements are recorded through the same tools any
  agent uses.
* **Raw data in:** built-in listeners (advancements, deaths, first joins) and the
  public `StoryArchive` service in `api`, reached through Bukkit's ServicesManager.
* **Who may call the tools:** writing (`mcstory_record_story`,
  `mcstory_award_achievement`) is for the server caller, operators, and holders of
  `mcipos.mcstory.agent.write`; reading recent stories and one's own achievements is
  open to players.
* **Versions:** 0.1.0 for the first release.

## Tasks

| # | Task | Branch |
|---|---|---|
| 1 | Plan and task record | `plan/mcstory-bootstrap` |
| 2 | Gradle multi-module structure | `build/gradle-modules` |
| 3 | Bootstrap, entry points, config and agents block, SQLite store | `feat/platform-bootstrap` |
| 4 | MCAgents tools and the chronicler | `feat/agent-tools` |
| 5 | Central client in `common.central` | `feat/central-client` |
| 6 | Release 0.1.0 | `release/0.1.0` |

The central routes are served by `MCEngine/server-expressjs` (its own plan and release).

## Log

* **Task 1** — this record, the agent indexes, `AGENTS.md`, `.gitignore`.
* **Task 2** — the Gradle build: `settings.gradle`, `gradle.properties` (`project-group`, `git-org-name`, `git-repository`, `project-version`), the root `build.gradle` with the Java 25 toolchain and GitHub Packages publishing of `api`, `common` and `bukkit` as `mcstory-{module}`, one `build.gradle` per module, the wrapper, and the Publish and Release callers.
* **Task 3** — the `api` records and `StoryArchive` service, `common` (`ArchiveService`, `EventQueue`, the SQLite store and `StoryStores`), the shared `AbstractMCStoryPlugin` bootstrap with `StoryStorage` retries, `StoryConfig` and the copied `AgentsSettings`/`MCAgentsGlobal`, the scheduler abstraction, the advancement, death and first-join listeners, `/story`, the four entry points with `plugin.yml` and `config.yml` (agents block all `global`), and the installation, configuration and commands pages.
* **Task 4** — the `tools` module (`PluginTool`, `ToolCaller`, the reflective `MCAgentsToolAdapter`, `StoryToolPort`, `mcstory_record_story`, `mcstory_award_achievement`, `mcstory_get_recent_stories`, `mcstory_get_my_achievements`), `ChroniclePrompt` in `common`, and in `bukkit` the `MCAgentsBridge` (bind, register, `sendPromptWithTools` as the server), `BukkitStoryToolPort`, the `Chronicler` timer and `AgentIntegration`; the AI tools wiki page.
* **Task 5** — `io.github.mcipos.mcstory.common.central`: `CentralHttpClient` (the MCIdentity transport), `CentralJson` and `CentralStoryStore` against `/api/mcstory`; `database.type: central` in `StoryStores` with the `central_server` block in the three `config.yml` copies; tested against a stand-in server and end to end against a local server-expressjs on its `feat/central-mcstory` branch.
* **Task 6** — `project-version` 0.0.0 → 0.1.0 and `wiki/logs/0/1/0/CHANGELOG.md`, listed in the project wiki index.
