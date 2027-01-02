# Changelog: 0.17.0

**Released:** 2027-01-02

MCStory keeps stories only. Achievements are the job of MCAchievement.

## Added

- With MCAchievement and MCAgents installed, MCStory's agent creates and awards achievements there, from server events and from `/story create`.
  Their ids start with `story_`, and they have no reward.

## Removed

- MCStory's own achievements are gone, with every award of them.
- `/story achievements`, `/story deleteachievement` and `/story retitle`, and their permissions.
- AI tools `mcstory_award_achievement`, `mcstory_get_my_achievements`, `mcstory_delete_achievement` and `mcstory_retitle_achievement`.
- The achievement functions and types of the API.

## Upgrading

- Nothing is moved to MCAchievement. The old achievement tables are no longer read; delete them or the MCStory database if you like.
- Install MCAchievement 0.15.0 or newer for achievements.
