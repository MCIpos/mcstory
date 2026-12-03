---
name: Add a Captured Server Event
description: Steps for reporting a new server event to the chronicler, switched by its own capture key.
---

# Add a Captured Server Event

Rule this task must keep: [Account Keys](../../rules/accounts.md) (a player's event
belongs to their `player` account).

## Steps

1. **Write the listener.** Add a `public final` class in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/listeners/` that implements
   `Listener` and takes the `StoryArchive` and `PlayerAccounts`, modelled on
   `DeathListener`.
2. **Report at `MONITOR`.** Handle the event at `EventPriority.MONITOR` and call
   `ServerEvents.report(archive, accounts, "<type>", player, details)`, which queues the
   event for the chronicler under the `minecraft` source.
3. **Add the switch.** Add a boolean component to `StoryConfig.Capture` and read it in
   `StoryConfig.read` as `capture.<key>`, defaulting to `true`.
4. **Register it.** In `ListenerRegistrar.registerListeners`, register the listener when
   the new `capture` value is on.
5. **Ship the key.** Add `<key>: true` under `capture` in the three
   `platforms/{spigotmc,papermc,foliamc}/src/main/resources/config.yml`. They must stay
   identical, which `DefaultConfigTest` checks.
6. **Docs.** Add a row for `capture.<key>` to `wiki/guides/configuration.md`.
