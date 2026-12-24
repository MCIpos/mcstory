# Changelog — 0.8.0

**Released:** 2026-12-24

The whole API of MCStory is now one class, `MCStoryProvider`, and plugins that use MCStory get
self-contained skills.

## Added

- `MCStoryProvider` can read one story, save and update a story, and award an achievement.
- Five skills under `skills/` for developers of other plugins.

## Changed

- For plugin developers: MCStory registers `io.github.mcipos.mcstory.common.MCStoryProvider`
  with the services manager. Compile against `mcstory-common` as well as `mcstory-api`.

## Removed

- The library interface `StoryArchive` and the class `ArchiveService`. Use `MCStoryProvider`.

## Upgrading

1. Replace the MCStory jar and restart. Stored stories and achievements, commands, permission
   nodes and settings are unchanged.
2. Plugins built against MCStory: load `MCStoryProvider` instead of `StoryArchive`.
   `submit`, `recentStories`, `accountStories` and `achievements` keep their names.
