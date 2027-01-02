---
name: Story Alert and Player Lookup
description: Release 0.18.0, a chat message for the player a new story tells about, and the stories of any player for operators.
tags:
  - agents/history
date: 2027-01-02
---

# Story Alert and Player Lookup

- `BukkitStoryToolPort#saveStory` tells the player of a stored story through `PlayerAlerts` of MCLibs 0.20.0, with the setting `alerts.story_written`.
- `mcstory_get_player_stories` comes from `PlayerLookupTool` and reads offline players. Node `Permissions.PLAYER_STORIES`, for operators.
