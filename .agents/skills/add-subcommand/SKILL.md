---
name: add-subcommand
description: Steps for adding a /story subcommand with its own permission node.
metadata:
  tags: agents/skill area/commands
  related: "permission-nodes module-boundaries"
  updated: "2026-12-24"
---

# Add a Subcommand

Rules this task must keep: every `/story` subcommand has a permission node under `mcipos.mcstory.command`, declared in `Permissions.java` and `plugin.yml`. A command reaches the archive only through `MCStoryProvider`, never the store. Its futures complete off the game thread.

## When to Use

- Adding a `/story` subcommand.

## Steps

1. **Add the node.** Declare a `COMMAND_<NAME>` constant under `mcipos.mcstory.command` in
   `bukkit/.../permission/Permissions.java` and add it to `Permissions.ALL`.
2. **Write the handler.** Add a package-private `final` class in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/command/` that implements
   `SubCommand`, modelled on `RecentSubcommand`: `name()`, `permission()`, `usage()` and
   `run`. `StoryCommand` checks the node before `run`, so `run` does not. Read the archive
   through its `MCStoryProvider` futures and format replies with `Replies`.
3. **List it.** Add the handler to the `all` list in the `StoryCommand` constructor, in
   help order. Pass any new dependency in through `StoryCommand` and
   `ListenerRegistrar.registerCommand`.
4. **Declare the node.** Add it, with its default, to the `permissions` section of
   `bukkit/src/main/resources/plugin.yml` and to the `mcipos.mcstory.*` children.
   Add it to the `permission:` list of the command too. Leave the `usage` line alone: the
   server prints it to everyone.
   `PermissionsTest` fails until the file and `Permissions.ALL` match.
5. **Docs.** Add a row to the table in `wiki/guides/commands.md`.
6. **Verify.** `./gradlew build` with `GITHUB_ACTOR` and `GITHUB_TOKEN` set.

## Related

- [[permission-nodes|Permission Nodes]]
- [[module-boundaries|Module Boundaries]]
