---
name: Agent Entry File
description: Entry point for AI agents working in mcstory. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-05
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcstory` builds MCStory, the server's historian: a plugin for SpigotMC, PaperMC and Folia shipped as one universal jar. It gathers raw events from the server and from other plugins, has an MCAgents agent turn them into stories and achievements, and keeps the archive in local SQLite or on the central server.

## Tech Stack

- Java 25 toolchain, Gradle wrapper, the `io.github.mcengine.build-logic` convention plugin, Shadow for the engine jar.
- Server API 26.3: `spigot-api` for `bukkit`, `folia-api` for `platforms/engine`.
- SQLite store, central-server store, `gson` loaded by the server from `plugin.yml`.
- JUnit tests in `common`, `tools` and `bukkit`.

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Contracts and model records (`StoryArchive`, `IStoryStore`). |
| `common/` | Accounts, storage, central client, chronicle. |
| `tools/` | MCAgents AI tools. |
| `bukkit/` | `/story` commands, listeners, config, permissions, scheduler, MCAgents bridge. |
| `platforms/{spigotmc,papermc,foliamc}/` | One entry point per server. |
| `platforms/engine/` | Shades every module into the released jar. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `wiki/`, `README.md` | Human documentation and release changelogs. |

## Key Boundaries

- No server or MCAgents type in `api`, `common` or `tools`; MCAgents is bound by reflection: [Module Boundaries](.agents/architecture/module-boundaries.md).
- Stories and achievements are keyed to accounts in the shared `accounts` table: [Account Keys](.agents/accounts/account-keys.md).
- Every command and non-public tool has a permission node: [Permission Nodes](.agents/permissions/permission-nodes.md).

## External Integrations

- MCAgents (optional, reflection) and MCMultiverse and MCRealm (soft dependencies sharing the `accounts` table): [Module Boundaries](.agents/architecture/module-boundaries.md), [Account Keys](.agents/accounts/account-keys.md).
- The central server (`MCEngine/server-expressjs`) as an alternative store, in `io.github.mcipos.mcstory.common.central`: [Repository Map](.agents/architecture/repository-map.md).
- MCEngine shared workflows and the `io.github.mcengine.build-logic` Gradle plugin: [Release Workflows](.agents/ci/release-workflows.md).

## Documentation

- [Repository Map](.agents/architecture/repository-map.md): modules, commands, version carrier
- [Module Boundaries](.agents/architecture/module-boundaries.md): what each module may depend on
- [Account Keys](.agents/accounts/account-keys.md): account pair and the shared table
- [Permission Nodes](.agents/permissions/permission-nodes.md): command and tool nodes
- [Release Workflows](.agents/ci/release-workflows.md): Publish and Release workflows

## Skills

- [Build and Test mcstory](.agents/skills/gradle/build-and-test.md): after any code or build change
- [Add a Captured Server Event](.agents/skills/capture/add-event-listener.md): new event for the chronicler
- [Add a Subcommand](.agents/skills/commands/add-subcommand.md): new `/story` branch
- [Add a Story Store](.agents/skills/storage/add-story-store.md): new storage backend
- [Add an AI Tool](.agents/skills/tools/add-ai-tool.md): new MCAgents tool
- [Release a Version](.agents/skills/release/release-a-version.md): cut a `release/{version}` branch
- [Maintain Agent Docs](.agents/skills/agent-docs/maintain-agent-docs.md): keep these docs current

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/agent-docs/maintain-agent-docs.md).
