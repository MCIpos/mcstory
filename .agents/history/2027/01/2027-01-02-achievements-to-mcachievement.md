---
name: Release 0.17.0: achievements moved to MCAchievement
description: Release 0.17.0.
tags:
  - agents/history
date: 2027-01-02
---

# Release 0.17.0: achievements moved to MCAchievement

Removed achievements from the API, both stores, commands, AI tools, skills and docs. MCStory's agent borrows MCAchievement's `achievement_list`, `achievement_create` and `achievement_award`, see [[0010-achievements-belong-to-mcachievement]]. No data migration. The achievement routes of server-axum remain.
