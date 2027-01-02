# Installation

## Requirements

- A SpigotMC, PaperMC or Folia server on Java 25.
- [MCLibs](https://github.com/MCEngine/mclibs), 0.15.0 or newer. It holds the code the
  MCEngine family plugins share.
- Optional: [MCAgents](https://github.com/MCPaimon/mcagents), 9.0.0 or newer. Without it MCStory still
  archives and serves stories, but no agent writes new ones. See
  [AI tools and the chronicler](../information/ai-tools.md).
- Optional: [MCAchievement](https://github.com/MCBelial/mcachievement), 0.15.0 or newer. With it and MCAgents, MCStory's agent
  creates and awards achievements there. MCStory keeps none itself.
- Optional: MCMultiverse and MCRealm, soft dependencies with no code binding. Either one,
  when installed, loads first and creates the shared `accounts` table; without them MCStory
  creates it. See [storage](../information/storage.md).
- Optional: an [MCEngine/server-axum](https://github.com/MCEngine/server-axum)
  deployment, 1.0.0 or newer, to share one archive across servers. See
  [storage](../information/storage.md).

MCStory does not load without MCLibs. It starts with any of the others missing.

## Installing

1. Put `MCStory-{version}.jar` and the MCLibs jar in `plugins/`. Each is one jar for all three
   platforms.
2. Restart the server. MCStory runs at once and keeps its archive in a
   SQLite file. To use the central server, see [configuration](configuration.md).
3. Run `/story status` as an operator to check the storage backend, the queue, the
   account type players resolve to, and the agent model.

## Upgrading

The [release notes](../logs) of each version say what to do. For 0.7.0, install MCLibs first.

## Building from source

The MCLibs libraries come from GitHub Packages, so set `GITHUB_ACTOR` and `GITHUB_TOKEN` (a
token with `read:packages`) first.

```
./gradlew build
```

The universal jar is `build/libs/MCStory-{version}.jar`.
The modules are described in [modules](../information/modules.md).
