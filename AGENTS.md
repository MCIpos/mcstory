---
name: Agent Entry File
description: Entry point for AI agents working in mcstory. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-24
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcstory` builds MCStory, the server's historian: a plugin for SpigotMC, PaperMC and Folia shipped as one universal jar. It gathers raw events from the server and from other plugins, has an MCAgents agent turn them into stories and achievements, and keeps the archive in local SQLite or on the central server.

## Tech Stack

- Java 25 toolchain, Gradle wrapper, the `io.github.mcengine.build-logic` convention plugin, Shadow for the server jar.
- Server API 26.4: `spigot-api` for `bukkit`.
- SQLite store, central-server store, Gson and the SQLite driver from the server.
- JUnit tests in `common`, `tools` and `bukkit`.

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Contracts and model records (`IStoryStore`). |
| `common/` | `MCStoryProvider` (the whole API), storage, central store, chronicle. |
| `tools/` | MCAgents AI tools. |
| `bukkit/` | The plugin on every server: entry point, `/story` commands, listeners, config, permissions, MCAgents tools and agent. Holds `plugin.yml` and `DefaultSettings`, and builds the server jar. |
| `skills/` | One skill per job another plugin has with MCStory. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `wiki/`, `README.md` | Human documentation and release changelogs. |

## Key Boundaries

- `common/.../MCStoryProvider` is the whole API and only an API file: each function has at most one guard and one call: [Module Boundaries](.agents/architecture/module-boundaries.md).
- `MCStoryPlugin` holds only what the server calls and hands it to `MCStoryLifecycle`. Put API in `MCStoryProvider`, never in the plugin class.
- No server or MCAgents type in `api`, `common` or `tools`; shared code comes from MCLibs, never shaded or copied: [Module Boundaries](.agents/architecture/module-boundaries.md).
- Stories and achievements are keyed to accounts in the shared `accounts` table: [Account Keys](.agents/accounts/account-keys.md).
- Every command and non-public tool has a permission node: [Permission Nodes](.agents/permissions/permission-nodes.md).
- Every change is written to the log of MCLibs: `StoryLogEntries` says what a call of `IStoryStore` changed. Give a new storage function that changes something a case there, with a test, and never log a secret, chat text, a place or an item.

## External Integrations

- MCLibs (required) provides the account key, the shared `accounts` table, the central client, the scheduler and the agent contract: [Decision 0006](.agents/decisions/0006-shared-code-from-mclibs.md).
- MCAgents (optional, through the MCLibs `AgentService`), and MCMultiverse and MCRealm (soft dependencies sharing the `accounts` table): [Module Boundaries](.agents/architecture/module-boundaries.md), [Account Keys](.agents/accounts/account-keys.md).
- The central server (`MCEngine/server-axum`) as an alternative store, in `io.github.mcipos.mcstory.common.central`: [Repository Map](.agents/architecture/repository-map.md).
- MCEngine shared workflows and the `io.github.mcengine.build-logic` Gradle plugin: [Release Workflows](.agents/ci/release-workflows.md).

## Documentation

- [Repository Map](.agents/architecture/repository-map.md): modules, commands, version carrier
- [Module Boundaries](.agents/architecture/module-boundaries.md): what each module may depend on
- [Account Keys](.agents/accounts/account-keys.md): account pair and the shared table
- [Permission Nodes](.agents/permissions/permission-nodes.md): command and tool nodes
- [Release Workflows](.agents/ci/release-workflows.md): Publish and Release workflows

## Skills

For people who change this repository:

- [Add a Provider Function](.agents/skills/add-provider-function/SKILL.md): new `MCStoryProvider` function
- [Build and Test mcstory](.agents/skills/build-and-test/SKILL.md): after any code or build change
- [Add a Captured Server Event](.agents/skills/add-event-listener/SKILL.md): new event for the chronicler
- [Add a Subcommand](.agents/skills/add-subcommand/SKILL.md): new `/story` branch
- [Add a Story Store](.agents/skills/add-story-store/SKILL.md): new storage backend
- [Add an AI Tool](.agents/skills/add-ai-tool/SKILL.md): new MCAgents tool
- [Release a Version](.agents/skills/release-a-version/SKILL.md): cut a `release/{version}` branch
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

For developers of other plugins (published on the docs website, public contract only):

- [mcstory-award-achievement](skills/mcstory-award-achievement/SKILL.md): award an achievement
- [mcstory-read-achievements](skills/mcstory-read-achievements/SKILL.md): read achievements
- [mcstory-read-stories](skills/mcstory-read-stories/SKILL.md): read archived stories
- [mcstory-remove-entries](skills/mcstory-remove-entries/SKILL.md): delete a story or achievement, rename an achievement
- [mcstory-report-event](skills/mcstory-report-event/SKILL.md): hand MCStory an event
- [mcstory-write-story](skills/mcstory-write-story/SKILL.md): save or change a story

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
