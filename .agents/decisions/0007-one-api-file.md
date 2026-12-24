---
name: 0007 One API File
description: The whole public API of MCStory is the class MCStoryProvider in common; the StoryArchive interface and ArchiveService are gone.
tags:
  - agents/decision
date: 2026-12-24
status: accepted
related:
  - "[[module-boundaries]]"
---

# 0007 One API File

## Context

The API was declared in `StoryArchive`, implemented in `ArchiveService`, and the plugin's tools went around both to the store.

## Decision

`io.github.mcipos.mcstory.common.MCStoryProvider` is the only place an API function is declared and documented. It holds no logic. `MCStoryPlugin` registers it with the services manager. `IStoryStore` stays in `api`, because two classes implement it.

## Consequences

- Breaking: plugins that used `StoryArchive` load `MCStoryProvider` and compile against `mcstory-common` too.
- The provider now also offers `story`, `saveStory`, `updateStory` and `award`, which the AI tools use.
- The chronicler and `/story status` receive the event queue by constructor.
- `ArchiveService.clamp` and `MAX_LIMIT` are now the package-private `ReadLimit`.

## Evidence

- `common/src/main/java/io/github/mcipos/mcstory/common/MCStoryProvider.java`, [[2026-12-24-one-api-file]]
