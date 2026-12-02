---
name: Permission Nodes
description: The rule that every MCStory command and non-public AI tool is guarded by a node under mcipos.mcstory.
---

# Permission Nodes

* Every `/story` subcommand requires a node under `mcipos.mcstory.command`. Nodes are
  declared in `bukkit/.../permission/Permissions.java` and in every `plugin.yml`;
  `PermissionsTest` checks that they match.
* Every AI tool has a node. `PluginTool#getPermission()` defaults to
  `mcipos.mcstory.tool.<tool_name>`. Tools that write stories or award achievements use
  `mcipos.mcstory.agent.write`.
* A new node is added to every `plugin.yml` in the same change.

The node table for operators is in `wiki/guides/commands.md` and
`wiki/information/ai-tools.md`.
