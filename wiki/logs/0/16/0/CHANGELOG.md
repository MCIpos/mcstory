# Changelog: 0.16.0

**Released:** 2027-01-02

Operators can now remove and rename what MCStory keeps.

## Added

- `/story delete <id> confirm` deletes a story.
- `/story deleteachievement <key> confirm` deletes an achievement from everyone who holds it.
- `/story retitle <key> <title>` renames an achievement for everyone who holds it.
- AI tools `mcstory_delete_story`, `mcstory_delete_achievement` and `mcstory_retitle_achievement`. Each asks for confirmation, and only operators have its permission by default.
- The audit log records each deletion and rename.

## Changed

- An achievement has one title and description, set by its first award.

## Upgrading

- The achievement tables changed and nothing is converted. Delete the MCStory database file before the first start.
- With central storage, update the central server to a version with the MCStory delete routes.
