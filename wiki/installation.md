# Installation

## Requirements

- A SpigotMC, PaperMC or Folia server on Java 25.
- Optional: [MCAgents](https://github.com/MCPaimon/mcagents). Without it MCStory still
  archives and serves stories and achievements, but no agent writes new ones.
- Optional: [MCIdentity](https://github.com/MCOriax/mcidentity). With it, a player's
  stories and achievements belong to the identity they have equipped (`identity` +
  identity UUID). Without it, or when it cannot be bound or the player has no identity
  equipped, they belong to the player (`player` + player UUID).

## Installing

1. Put `MCStory-{version}.jar` in `plugins/`. The one jar runs on all three platforms and
   picks the right scheduler at start.
2. Start the server once. MCStory writes `plugins/MCStory/config.yml` and stops, because
   it ships with `enable: false`.
3. Set `enable: true`, choose a storage backend (see [configuration](configuration.md)),
   and restart.

## Building from source

```
./gradlew build
```

The universal jar is `platforms/engine/build/libs/MCStory-{version}.jar`. Set
`ENGINE_PLUGIN_JAR_PATH` to a server's `plugins/` folder to have the build copy it there.

## Modules

| Module | What it holds |
|---|---|
| `api` | The public `StoryArchive` service, the storage contract and the value records. Published as `mcstory-api`. |
| `common` | The archive service, the event queue, the SQLite and central backends. Published as `mcstory-common`. |
| `tools` | The MCAgents tools and the reflective adapter that exposes them. |
| `bukkit` | The shared bootstrap, configuration, listeners and `/story`. Published as `mcstory-bukkit`. |
| `platforms/spigotmc`, `papermc`, `foliamc` | One entry point each. |
| `platforms/engine` | The universal entry point; shades everything into `MCStory.jar`. |

## Feeding MCStory from another plugin

Soft-depend on `MCStory`, compile against `io.github.mcipos:mcstory-api` from
`https://maven.pkg.github.com/MCIpos/mcstory`, and submit events:

```java
StoryArchive archive = Bukkit.getServicesManager().load(StoryArchive.class);
if (archive != null) {
    archive.submit(StoryEvent.now("MyPlugin", "boss_kill", Account.player(player.getUniqueId()), player.getName(),
        player.getName() + " slew the Wither King alone."));
}
```

`Account` and `StoryEvent` are in `io.github.mcipos.mcstory.api.model`. A story about a
clan or any other group takes `new Account("clan", clanUuid)`; a story about the world
takes `null`.

`submit` never blocks and is safe from any thread. It returns `false` when the queue is
full and the event was dropped.
