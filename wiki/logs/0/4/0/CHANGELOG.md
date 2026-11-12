# Changelog — 0.4.0

**Released:** 2026-11-12

A minor release. Every MCStory AI tool names a permission node, so MCAgents 6.9.0 and
later only offer a player the tools they may use and no tokens go on the rest.

## Added

- `PluginTool#getPermission()`, answered to MCAgents through the tool adapter (#29).
- `mcipos.mcstory.tool.mcstory_get_recent_stories` (`default: true`) for `mcstory_get_recent_stories` (#29).
- `mcipos.mcstory.tool.mcstory_get_story` (`default: true`) for `mcstory_get_story` (#29).
- `mcipos.mcstory.tool.mcstory_get_my_achievements` (`default: true`) for `mcstory_get_my_achievements` (#29).

## Changed

- `mcstory_create_story` is only offered to operators and holders of `mcipos.mcstory.agent.write` (#29).
- `mcstory_record_story` is only offered to operators and holders of `mcipos.mcstory.agent.write` (#29).
- `mcstory_update_story` is only offered to operators and holders of `mcipos.mcstory.agent.write` (#29).
- `mcstory_award_achievement` is only offered to operators and holders of `mcipos.mcstory.agent.write` (#29).

## Upgrading

Drop in the new jar. Players keep the tools they have today; deny a node to hide one.
Older MCAgents versions ignore the nodes.
