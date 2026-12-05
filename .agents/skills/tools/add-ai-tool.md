---
name: Add an AI Tool
description: Steps for adding an MCStory tool that MCAgents offers under the mcstory category.
tags:
  - agents/skill
  - area/tools
related:
  - "[[module-boundaries]]"
  - "[[permission-nodes]]"
  - "[[account-keys]]"
updated: 2026-12-05
---

# Add an AI Tool

Rules this task must keep: [[module-boundaries|Module Boundaries]],
[[permission-nodes|Permission Nodes]] and [[account-keys|Account Keys]].

## When to Use

- Adding an MCAgents tool for MCStory.

## Steps

1. **Write the tool.** Add a class in
   `tools/src/main/java/io/github/mcipos/mcstory/tools/` that implements `PluginTool`,
   modelled on `MyAchievementsTool`. Name it `mcstory_<snake_case>` in a `NAME` constant,
   return `StoryTools.CATEGORIES` from `getCategories()`, and start the JSON schema with
   `{"type":"object"`.
2. **Reach the server only through `StoryToolPort`.** If the tool needs something the port
   does not offer, add the method to `StoryToolPort` and implement it in
   `bukkit/.../bridge/BukkitStoryToolPort` and the test double `tools/src/test/.../FakePort`.
   Read arguments with `Arguments`, and an owner with `AccountArguments`.
3. **Guard writes.** A tool that writes the archive starts with
   `StoryTools.requireWrite(port, caller)` and overrides `getPermission()` to return
   `StoryTools.WRITE_PERMISSION`. A read tool keeps the default node
   `mcipos.mcstory.tool.<name>`.
4. **Register it.** Add the tool to `StoryTools.all`, which `AgentIntegration` registers
   with MCAgents. Add it to `StoryTools.writer` or `StoryTools.chronicler` only when
   MCStory's own agents need it.
5. **Declare the node.** For a read tool, add `mcipos.mcstory.tool.<name>` with
   `default: true` to all four `platforms/*/src/main/resources/plugin.yml`, both as its own
   entry and as a child of `mcipos.mcstory.tool.*`. `PermissionsTest` requires the `true`
   default.
6. **Test.** Cover the tool in `StoryToolsTest` (or `StoryEditToolsTest` for a tool that
   edits stories) with `FakePort`. `namesAreUniqueSnakeCaseAndFiledUnderMcstory` checks
   the name, category and schema once it is in `StoryTools.all`.
7. **Docs.** Add the tool to the tools and permissions tables in
   `wiki/information/ai-tools.md`.

## Related

- [[module-boundaries|Module Boundaries]]
- [[permission-nodes|Permission Nodes]]
- [[account-keys|Account Keys]]
