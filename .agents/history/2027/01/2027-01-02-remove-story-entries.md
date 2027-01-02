---
name: Release 0.16.0: remove and rename entries
description: Release 0.16.0.
tags:
  - agents/history
date: 2027-01-02
---

# Release 0.16.0: remove and rename entries

Delete story, delete and rename achievement: provider, SQLite and central store, commands, AI tools, audit entries. Achievement title and description moved to `mcstory_achievement_types`, one row per key; no local migration. The central routes are on the `feat/story-routes` branch of server-axum. Revoking one achievement from one player is not offered.
