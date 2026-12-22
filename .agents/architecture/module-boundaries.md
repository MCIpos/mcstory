---
name: Module Boundaries
description: What each mcstory module may depend on, and how mcstory binds to MCAgents without compiling against it.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
  - "[Add an AI Tool](../skills/add-ai-tool/SKILL.md)"
  - "[[0004-bind-mcagents-by-reflection]]"
source-paths:
  - api/
  - common/
  - tools/
  - bukkit/
  - platforms/
updated: 2026-12-22
---

# Module Boundaries

Pure-Java modules never import a server or MCAgents type.

* `api`, `common` and `tools` are pure Java. They never import a Bukkit, Paper, Folia or
  MCAgents type.
* Only `bukkit` and `platforms:engine` compile against a server API.
* Shared code comes from MCLibs, a hard dependency that is never shaded and never copied
  here: [[0006-shared-code-from-mclibs]].
* MCAgents is a soft dependency. MCStory binds to it by reflection
  (`tools/.../MCAgentsToolAdapter`, `bukkit/.../bridge/MCAgentsBridge`) and never compiles
  against it, because MCAgents' packages live in another organization's registry.
* Central-server classes live in `io.github.mcipos.mcstory.common.central`.

Module contents: [[repository-map|Repository Map]].
