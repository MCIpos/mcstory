---
name: add-ai-tool
description: Steps for adding an MCStory tool that MCAgents offers under the mcstory category.
metadata:
  tags: agents/skill area/tools
  related: "module-boundaries permission-nodes account-keys"
  updated: "2026-12-22"
---

# Add an AI Tool

Rules this task must keep: [[module-boundaries|Module Boundaries]],
[[permission-nodes|Permission Nodes]] and [[account-keys|Account Keys]].

## When to Use

- Adding an MCAgents tool for MCStory.

## Steps

1. **Write the tool.** Add a class in
   `tools/src/main/java/io/github/mcipos/mcstory/tools/` that extends `StoryTool`,
   modelled on `MyAchievementsTool`. Name it `mcstory_<snake_case>` in a `NAME` constant,
   pass the name, node, description and JSON schema to `super`, and start the schema with
   `{"type":"object"`.
2. **Reach the server only through `StoryToolPort`.** If the tool needs something the port
   does not offer, add the method to `StoryToolPort` and implement it in
   `bukkit/.../bridge/BukkitStoryToolPort` and the test double `tools/src/test/.../FakePort`.
   Read arguments with the MCLibs `ToolArguments`, and an owner with `AccountArguments`.
3. **Guard writes.** A tool that writes the archive runs inside
   `StoryTools.ifMayWrite(port, caller, ...)` and passes `StoryTools.WRITE_PERMISSION` to
   `super`. A read tool passes `StoryTools.READ_PERMISSION_PREFIX + NAME`.
4. **Register it.** Add the tool to `StoryTools.all`, which `AgentIntegration` registers
   with MCAgents. Add it to `StoryTools.writer` or `StoryTools.chronicler` only when
   MCStory's own agents need it.
5. **Declare the node.** For a read tool, add `mcipos.mcstory.tool.<name>` with
   `default: true` to `platforms/engine/src/main/resources/plugin.yml`, both as its own
   entry and as a child of `mcipos.mcstory.tool.*`. `PermissionsTest` requires both and
   the `true` default.
6. **Test.** Add the node to `ToolPermissionTest`. Cover the tool in `StoryToolsTest` (or `StoryEditToolsTest` for a tool that
   edits stories) with `FakePort`. `namesAreUniqueSnakeCaseAndFiledUnderMcstory` checks
   the name, category and schema once it is in `StoryTools.all`.
7. **Docs.** Add the tool to the tools and permissions tables in
   `wiki/information/ai-tools.md`.

## Related

- [[module-boundaries|Module Boundaries]]
- [[permission-nodes|Permission Nodes]]
- [[account-keys|Account Keys]]
