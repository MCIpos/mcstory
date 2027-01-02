---
name: 0010 Achievements Belong to MCAchievement
description: MCStory keeps stories only; its agent borrows the AI tools of MCAchievement.
tags:
  - agents/decision
date: 2027-01-02
status: accepted
---

# 0010 Achievements Belong to MCAchievement

## Context

The owner wants each plugin to do only its own job. MCStory kept achievements beside MCAchievement.

## Decision

- MCStory has no achievement model, storage, command or tool.
- Its own agent gets `achievement_list`, `achievement_create` and `achievement_award`, found by name through `AgentService#tool`. MCAchievement is a `softdepend`, never compiled against.
- `AchievementTools` wraps them: they run as the chronicler's server or the asking player, only for `story_` ids, without rewards or triggers, at most three times each. Without these limits, player text could make the unconfirmed agent give out rewards.

## Consequences

- Without MCAchievement there are no achievements.
- Decisions 0002, 0003 and 0005 apply to stories only.
- server-axum still has the MCStory achievement routes, which nothing calls.
