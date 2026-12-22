# Installation

## Requirements

- A SpigotMC, PaperMC or Folia server on Java 25.
- [MCLibs](https://github.com/MCEngine/plugin-libs), 0.1.0 or newer. It holds the code the
  MCEngine family plugins share.
- Optional: [MCAgents](https://github.com/MCPaimon/mcagents), 7.0.0 or newer. Without it MCStory still
  archives and serves stories and achievements, but no agent writes new ones. See
  [AI tools and the chronicler](../information/ai-tools.md).
- Optional: MCMultiverse and MCRealm, soft dependencies with no code binding. Either one,
  when installed, loads first and creates the shared `accounts` table; without them MCStory
  creates it. See [storage](../information/storage.md).
- Optional: an [MCEngine/server-expressjs](https://github.com/MCEngine/server-expressjs)
  deployment, 0.3.0 or later, to share one archive across servers. See
  [storage](../information/storage.md).

MCStory does not load without MCLibs. It starts with any of the others missing.

## Installing

1. Put `MCStory-{version}.jar` and the MCLibs jar in `plugins/`. Each is one jar for all three
   platforms.
2. Start the server once. MCStory writes `plugins/MCStory/config.yml` and stops, because
   it ships with `enable: false`.
3. Set `enable: true`, choose a storage backend (see [configuration](configuration.md)),
   and restart.
4. Run `/story status` as an operator to check the storage backend, the queue, the
   account type players resolve to, and the agent model.

## Upgrading

The [release notes](../logs) of each version say what to do. For 0.7.0, install MCLibs first.

## Building from source

The MCLibs libraries come from GitHub Packages, so set `GITHUB_ACTOR` and `GITHUB_TOKEN` (a
token with `read:packages`) first.

```
./gradlew build
```

The universal jar is `platforms/engine/build/libs/MCStory-{version}.jar`.
The modules are described in [modules](../information/modules.md).
