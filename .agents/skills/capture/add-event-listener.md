---
name: Add a Captured Server Event
description: Steps for reporting a new server event to the chronicler, switched by its own capture key.
tags:
  - agents/skill
  - area/capture
related:
  - "[[account-keys]]"
  - "[[add-story-store]]"
updated: 2026-12-05
---

# Add a Captured Server Event

Rule this task must keep: [[account-keys|Account Keys]] (a player's event
belongs to their `player` account).

## When to Use

- Capturing a new server or plugin event into the chronicle.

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

## Related

- [[account-keys|Account Keys]]
- [[add-story-store|Add a Story Store]]
