---
name: One API File
description: MCStoryProvider replaced the StoryArchive interface and ArchiveService.
tags:
  - agents/history
date: 2026-12-24
---

# One API File

- Added `common/.../MCStoryProvider`, the whole API, registered with the services manager.
- Removed `StoryArchive` and `ArchiveService`. Listeners, `/story` and the AI tools use the provider.
- `MCStoryProviderTest` keeps the provider free of logic.
- Why: [[0007-one-api-file]].
