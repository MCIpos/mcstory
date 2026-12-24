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
updated: 2026-12-24
---

# Module Boundaries

Pure-Java modules never import a server or MCAgents type.

* `api`, `common` and `tools` are pure Java. They never import a Bukkit, Paper, Folia or
  MCAgents type.
* Only `bukkit` compiles against a server API, `spigot-api`, and uses only what SpigotMC,
  PaperMC and Folia all provide.
* Timed work goes through the MCLibs `PlatformScheduler` that `MCStoryLifecycle` creates.
* Shared code comes from MCLibs, a hard dependency that is never shaded and never copied
  here: [[0006-shared-code-from-mclibs]].
* MCAgents is a soft dependency. The tools implement the MCLibs `AgentTool`, and
  `bukkit/.../bridge/AgentIntegration` registers them through `AgentServices`. Look the
  service up on each use, as `StoryAgent` does: it is gone while MCAgents is off.
* Central-server classes live in `io.github.mcipos.mcstory.common.central`.

## The API File

`common/src/main/java/io/github/mcipos/mcstory/common/MCStoryProvider.java` holds the whole API.

* Each function has at most one guard and one call. Logic goes to a class next to it, such as `ReadLimit`.
* One Javadoc per function: what it does, what the future holds, when it fails, threads.
* No getter for the store or the queue: the chronicler and `/story status` get them by constructor.
* Commands, listeners and AI tools call the provider. `MCStoryLifecycle` registers it with the services manager.
* `MCStoryProviderTest` fails when the file holds a loop, stream, lock, thread or static instance.

Module contents: [[repository-map|Repository Map]].
