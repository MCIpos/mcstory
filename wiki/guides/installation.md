# Installation

## Requirements

- A SpigotMC, PaperMC or Folia server on Java 25.
- Optional: [MCAgents](https://github.com/MCPaimon/mcagents). Without it MCStory still
  archives and serves stories and achievements, but no agent writes new ones. See
  [AI tools and the chronicler](../information/ai-tools.md).
- Optional: MCMultiverse and MCRealm, soft dependencies with no code binding. Either one,
  when installed, loads first and creates the shared `accounts` table; without them MCStory
  creates it. See [storage](../information/storage.md).
- Optional: an [MCEngine/server-expressjs](https://github.com/MCEngine/server-expressjs)
  deployment, 0.3.0 or later, to share one archive across servers. See
  [storage](../information/storage.md).

All three are soft dependencies, bound at runtime, so MCStory starts with any of them
missing.

## Installing

1. Put `MCStory-{version}.jar` in `plugins/`. The one jar runs on all three platforms and
   picks the right scheduler at start.
2. Start the server once. MCStory writes `plugins/MCStory/config.yml` and stops, because
   it ships with `enable: false`.
3. Set `enable: true`, choose a storage backend (see [configuration](configuration.md)),
   and restart.
4. Run `/story status` as an operator to check the storage backend, the queue, the
   account type players resolve to, and the agent model.

## Upgrading from 0.1.0

Replace the jar and restart. A 0.1.0 SQLite file is moved to account keys in place on the
first start: every row keyed by a player becomes a `player` account, and nothing else
changes. With `database.type: central`, upgrade the central server to 0.3.0 first; its
migration does the same for the shared archive.

## Building from source

```
./gradlew build
```

The universal jar is `platforms/engine/build/libs/MCStory-{version}.jar`. Set
`ENGINE_PLUGIN_JAR_PATH` to a server's `plugins/` folder to have the build copy it there.
The modules are described in [modules](../information/modules.md).
