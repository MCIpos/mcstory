---
name: Add a Subcommand
description: Steps for adding a /story subcommand with its own permission node.
tags:
  - agents/skill
  - area/commands
related:
  - "[[permission-nodes]]"
  - "[[module-boundaries]]"
updated: 2026-12-05
---

# Add a Subcommand

Rule this task must keep: [[permission-nodes|Permission Nodes]].

## When to Use

- Adding a `/story` subcommand.

## Steps

1. **Add the node.** Declare a `COMMAND_<NAME>` constant under `mcipos.mcstory.command` in
   `bukkit/.../permission/Permissions.java` and add it to `Permissions.ALL`.
2. **Write the handler.** Add a package-private `final` class in
   `bukkit/src/main/java/io/github/mcipos/mcstory/bukkit/command/` that implements
   `SubCommand`, modelled on `RecentSubcommand`: `name()`, `permission()`, `usage()` and
   `run`. `StoryCommand` checks the node before `run`, so `run` does not. Read the archive
   through its `StoryArchive` futures and format replies with `Replies`.
3. **List it.** Add the handler to the `all` list in the `StoryCommand` constructor, in
   help order. Pass any new dependency in through `StoryCommand` and
   `ListenerRegistrar.registerCommand`.
4. **Declare the node.** Add it, with its default, to the `permissions` section of all four
   `platforms/*/src/main/resources/plugin.yml` and to the `mcipos.mcstory.*` children.
   `PermissionsTest` fails until the files and `Permissions.ALL` match.
5. **Docs.** Add a row to the table in `wiki/guides/commands.md`.

## Related

- [[permission-nodes|Permission Nodes]]
- [[module-boundaries|Module Boundaries]]
