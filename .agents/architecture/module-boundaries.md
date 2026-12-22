---
name: Module Boundaries
description: What each mcstory module may depend on, and how mcstory reaches MCAgents through MCLibs.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
  - "[Add an AI Tool](../skills/add-ai-tool/SKILL.md)"
  - "[[0006-shared-code-from-mclibs]]"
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
* Only `bukkit` compiles against a server API, `spigot-api`, and uses only what SpigotMC,
  PaperMC and Folia all provide.
* Timed work goes through the MCLibs `PlatformScheduler` that `MCStoryPlugin` creates.
* Shared code comes from MCLibs, a hard dependency that is never shaded and never copied
  here: [[0006-shared-code-from-mclibs]].
* MCAgents is a soft dependency. The tools implement the MCLibs `AgentTool`, and
  `bukkit/.../bridge/AgentIntegration` registers them through `AgentServices`. Look the
  service up on each use, as `StoryAgent` does: it is gone while MCAgents is off.
* Central-server classes live in `io.github.mcipos.mcstory.common.central`.

Module contents: [[repository-map|Repository Map]].
