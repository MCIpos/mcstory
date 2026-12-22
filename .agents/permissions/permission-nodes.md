---
name: Permission Nodes
description: The rule that every mcstory command and non-public AI tool is guarded by a node under mcipos.mcstory.
tags:
  - agents/domain
  - area/permissions
related:
  - "[Add a Subcommand](../skills/add-subcommand/SKILL.md)"
  - "[Add an AI Tool](../skills/add-ai-tool/SKILL.md)"
  - "[[0003-permission-node-per-command-and-tool]]"
source-paths:
  - bukkit/
  - platforms/engine/src/main/resources/plugin.yml
updated: 2026-12-22
---

# Permission Nodes

Every `/story` subcommand and every non-public AI tool has a permission node.

* Every `/story` subcommand requires a node under `mcipos.mcstory.command`. Nodes are
  declared in `bukkit/.../permission/Permissions.java` and in `plugin.yml`;
  `PermissionsTest` checks that they match.
* Every AI tool has a node. A read tool names
  `mcipos.mcstory.tool.<tool_name>`. Tools that write stories or award achievements use
  `mcipos.mcstory.agent.write`.
* `ToolPermissionTest` locks every tool node, and `PermissionsTest` checks that `plugin.yml`
  declares them.
* A new node is added to `plugin.yml` in the same change.

The node table for operators is in `wiki/guides/commands.md` and
`wiki/information/ai-tools.md`.
