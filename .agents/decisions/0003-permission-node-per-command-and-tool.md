---
name: 0003 One Permission Node per Command and Tool
description: Every /story subcommand and every non-public AI tool is guarded by a node under mcipos.mcstory.
tags:
  - agents/decision
date: 2026-11-12
status: accepted
related:
  - "[[permission-nodes]]"
---

# 0003 One Permission Node per Command and Tool

## Context

MCAgents 6.9.0 offers a player only the tools they are OP for or hold the node of, and writing tools must not be open to players.

## Decision

Declare every command node in `Permissions.java` and every `plugin.yml`. `PluginTool#getPermission()` defaults to `mcipos.mcstory.tool.{tool_name}`, and tools that write stories or award achievements use `mcipos.mcstory.agent.write`.

## Consequences

`PermissionsTest` checks that the declared nodes match. A new node goes into every `plugin.yml` in the same change.

## Evidence

- [[2026-11-12-tool-permissions]]
- [[permission-nodes]]
