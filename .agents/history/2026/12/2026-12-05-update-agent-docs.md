---
name: 2026-12-05 Update Agent Docs
description: Rebuilt AGENTS.md and .agents/ to follow the agent docs rules, moving the old rules, index, wiki and memory files into the new layout.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-05
related:
  - "[Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md)"
---

# 2026-12-05 Update Agent Docs

## Summary

The agent docs moved from the `index/`, `rules/`, `wiki/context/` and `memory/` folders to domain folders plus `skills/`, `state/`, `history/` and `decisions/`. No code, version or build file changed.

## Changes

- `AGENTS.md`: rewritten as the entry index with relative links.
- `.agents/architecture/`: `repository-map.md` moved from `wiki/context/`, `module-boundaries.md` moved from `rules/`.
- `.agents/accounts/account-keys.md`, `.agents/permissions/permission-nodes.md`: moved from `rules/accounts.md` and `rules/permissions.md`.
- `.agents/ci/release-workflows.md`: created from `.github/workflows/`.
- `.agents/skills/`: four skills brought to the skill template; `build-and-test.md`, `release-a-version.md` and `maintain-agent-docs.md` created.
- `.agents/state/`: `project-status.md`, `open-work.md`, `known-issues.md` created.
- `.agents/decisions/`: index and records 0001 to 0005 created.
- `.agents/history/`: eight task records moved from `memory/tasks/`, dated entries; index created.
- Removed: `.agents/index/` (six files), replaced by `AGENTS.md`.
- `.gitignore`: stale comment above `.agents/plans/` fixed.

## Verification

- `./gradlew build`: not run.

## Agent Docs Updated

- [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md): created.
- [[project-status]]: created.
