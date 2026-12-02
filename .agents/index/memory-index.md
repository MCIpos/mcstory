---
name: Memory Index
description: Index of the MCStory task records an agent reads to continue work instead of restarting it.
---

# Memory Index

**Scope:** `.agents/memory/`
**Parent:** [root-index](root-index.md)

## Tasks

| File | Purpose |
|---|---|
| [`../memory/tasks/mcstory-bootstrap.md`](../memory/tasks/mcstory-bootstrap.md) | Record of the initial build of MCStory and its central sync, task by task, through release 0.1.0. |
| [`../memory/tasks/mcstory-accounts.md`](../memory/tasks/mcstory-accounts.md) | Record of MCStory 0.2.0: CODE_PERF clean-up, account keys, optional MCIdentity and the wiki rewrite, task by task. |
| [`../memory/tasks/sonar-regex.md`](../memory/tasks/sonar-regex.md) | Record of MCStory 0.2.1: the SonarCloud regex findings in `Achievement.toKey`, checked and fixed. |
| [`../memory/tasks/gradle-plugin-adoption.md`](../memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 0.2.2. |
| [`../memory/tasks/tool-permissions.md`](../memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 0.4.0. |
| [`../memory/tasks/prompt-stories.md`](../memory/tasks/prompt-stories.md) | Record of MCStory 0.3.0: `/story create <prompt>` and the AI tools that let MCStory's agent add or update a story. |
| [`../memory/tasks/profession-wearing.md`](../memory/tasks/profession-wearing.md) | Record of keying every story and achievement to the player account after MCIdentity moved to profession wearing; closes with release 0.5.0. |
| [`../memory/tasks/shared-accounts.md`](../memory/tasks/shared-accounts.md) | Record of registering every account with a story or an achievement in the shared `accounts` table and soft depending on MCMultiverse and MCRealm; closes with release 0.6.0. |
