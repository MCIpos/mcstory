---
name: Module Boundaries
description: What each MCStory module may depend on, and how MCStory binds to MCAgents without compiling against it.
---

# Module Boundaries

* `api`, `common` and `tools` are pure Java. They never import a Bukkit, Paper, Folia or
  MCAgents type.
* Only `bukkit` and the `platforms:*` modules compile against a server API.
* MCAgents is a soft dependency. MCStory binds to it by reflection
  (`tools/.../MCAgentsToolAdapter`, `bukkit/.../bridge/MCAgentsBridge`) and never compiles
  against it, because MCAgents' packages live in another organization's registry.
* Central-server classes live in `io.github.mcipos.mcstory.common.central`.

Module contents: [`repository-map.md`](../wiki/context/repository-map.md).
