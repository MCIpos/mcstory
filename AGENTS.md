---
name: Agent Entry File
description: Summary of the MCStory repository and navigation to its detailed agent files.
---

# AGENTS.md

MCStory is the server's historian, a plugin for SpigotMC, PaperMC and Folia shipped as one
universal jar. It gathers raw events from the server and from other plugins, has an
MCAgents agent turn them into lore and achievements, and keeps that archive in a local
SQLite database or on the central server (`MCEngine/server-expressjs`).

## Modules

`api` (contracts and models), `common` (accounts, storage, central client, chronicle),
`tools` (MCAgents AI tools), `bukkit` (shared plugin code), and
`platforms:{spigotmc,papermc,foliamc,engine}`, where `engine` shades everything into the
released jar. Details: [repository map](.agents/wiki/context/repository-map.md).

## Key boundaries

* No server or MCAgents type in `api`, `common` or `tools`; MCAgents is bound by reflection.
  See [module boundaries](.agents/rules/module-boundaries.md).
* Stories and achievements are keyed to accounts in the shared `accounts` table.
  See [account keys](.agents/rules/accounts.md).
* Every command and non-public tool has a node. See [permission nodes](.agents/rules/permissions.md).

## Navigation

* [Root index](.agents/index/root-index.md) routes to every index.
* [Skills index](.agents/index/skills-index.md) lists step-by-step tasks, such as adding an AI tool.
* [Memory index](.agents/index/memory-index.md) lists task records; read it each session.

Branching, commits, pull requests and the plan workflow follow the owner's shared
conventions and are not restated in this repository.
