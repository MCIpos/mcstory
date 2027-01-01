---
name: add-event-listener
description: Steps for reporting a new server event to the chronicler, switched by its own capture key.
metadata:
  tags: agents/skill area/capture
  related: "account-keys add-story-store"
  updated: "2026-12-26"
---

# Add a Captured Server Event

Rule this task must keep: a player's event belongs to their `player` account (`Account.player(uuid)`), whatever MCIdentity profession they wear. Only `bukkit/` may use server types. Listeners report through `MCStoryProvider.submit`, never to the queue or storage.

## When to Use

- Capturing a new server or plugin event into the chronicle.

## Steps

1. **Write the listener.** Add a `public final` class in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/listeners/` that implements
   `Listener` and takes the `MCStoryProvider`, modelled on
   `DeathListener`.
2. **Report at `MONITOR`.** Handle the event at `EventPriority.MONITOR` and call
   `ServerEvents.report(archive, "<type>", player, details)`, which queues the
   event for the chronicler under the `minecraft` source.
3. **Add the switch.** Add a boolean component to `StoryConfig.Capture` and read it in
   `StoryConfig.read` as `capture.<key>`, defaulting to `true`.
4. **Register it.** In `ListenerRegistrar.registerListeners`, register the listener when
   the new `capture` value is on.
5. **Ship the key.** Add `<key>: true` under `capture` in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/DefaultSettings.java`.
6. **Docs.** Add a row for `capture.<key>` to `wiki/guides/configuration.md`.
7. **Verify.** `./gradlew build` with `GITHUB_ACTOR` and `GITHUB_TOKEN` set.

## Related

- [[account-keys|Account Keys]]
- [Add a Story Store](../add-story-store/SKILL.md)
