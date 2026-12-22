---
name: 0006 Shared Code from MCLibs
description: MCStory uses the MCLibs server plugin for account keys, the accounts table, the central client, the scheduler and the agent contract, and keeps no copies.
tags:
  - agents/decision
date: 2026-12-22
status: accepted
related:
  - "[[module-boundaries]]"
  - "[[account-keys]]"
---

# 0006 Shared Code from MCLibs

## Context

MCStory carried its own copies of code every MCEngine family plugin needs: the account key and the shared `accounts` statement, a central server client, a scheduler per server, the `agents` settings, and a mirror of the MCAgents tool interface with a reflective adapter and bridge.

## Decision

Depend on the MCLibs plugin at runtime (`depend` in `plugin.yml`) and compile against its published `plugin-libs-*` libraries as `compileOnly`. MCAgents stays a `softdepend`: it implements the MCLibs `AgentService`, registers it with Bukkit's services manager, and MCStory looks it up there on each use. This supersedes [[0004-bind-mcagents-by-reflection]] and [[0005-keep-shared-accounts-table-identical]].

## Consequences

- A change to the agent contract fails the build instead of failing at runtime.
- MCStory needs MCLibs 0.1.0 or newer on the server. The agent and the AI tools need MCAgents 7.0.0 or newer.
- A plugin built against `mcstory-api` also needs `io.github.mcengine:plugin-libs-api`, because `Account` comes from it.
- MCLibs checks the layout of `accounts`, not MCStory.
- The libraries resolve from GitHub Packages, so a build needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.
- Gson comes from the server, as MCLibs expects, so its types are the same class in both plugins.

## Evidence

- `build.gradle`, `platforms/engine/src/main/resources/plugin.yml`, [[2026-12-22-optimize-plugin]]
