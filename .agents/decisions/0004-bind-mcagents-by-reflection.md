---
name: 0004 Bind MCAgents by Reflection
description: MCStory reaches MCAgents by runtime reflection and never compiles against it.
tags:
  - agents/decision
date: 2026-11-08
status: superseded
related:
  - "[[module-boundaries]]"
---

# 0004 Bind MCAgents by Reflection

## Context

MCAgents is optional and its packages live in another organization's registry.

## Decision

Bind through `MCAgentsToolAdapter` in `tools` and `MCAgentsBridge` in `bukkit`. `api`, `common` and `tools` never import a server or MCAgents type.

## Consequences

Superseded by [[0006-shared-code-from-mclibs]]: MCAgents now implements the `AgentService` contract of MCLibs, so nothing is bound by reflection.

No MCAgents artifact is on the build, and MCAgents is a soft dependency.

## Evidence

- [[module-boundaries]]
- [[2026-11-08-mcstory-bootstrap]]
