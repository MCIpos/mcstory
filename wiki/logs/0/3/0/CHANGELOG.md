# Changelog — 0.3.0

**Released:** 2026-11-12

Operators can have MCStory's agent write lore on demand. `/story create <prompt>` and the
`mcstory_create_story` tool hand a prompt to the agent, which reads the archive and either
adds a new story or updates the one the prompt is about, then saves it. Updating a story
with `database.type: central` needs MCEngine/server-expressjs 0.5.0 or later.

## Added

- `/story create <prompt>`, gated by `mcipos.mcstory.command.create` (default op), and the
  story writer behind it: MCStory's agent as the server, on the `agents` model and key, one
  request at a time (#26).
- `mcstory_create_story`, so operators can ask for a story from MCAgentsChat; limited to the
  server, operators and holders of `mcipos.mcstory.agent.write` (#26).
- `mcstory_get_story` and `mcstory_update_story`: read one story by id, and update it in
  place, keeping its id and the time it was first archived (#25).
- `IStoryStore.story(UUID)` and `IStoryStore.updateStory(Story)`, on SQLite and on the
  central server through `GET`/`PUT /api/mcstory/stories/{id}` (#24).

## Changed

- `mcstory_get_recent_stories` shows each story's id (#25).
- `/story status` shows whether a story request is running (#26).
- `project-version` from `0.2.2` to `0.3.0`.

## Upgrading

- `IStoryStore` has two new abstract methods; a store implemented outside MCStory must add
  them.
- A central deployment should run server-expressjs 0.5.0 before MCStory 0.3.0 updates a
  story; an older server answers `404`, and the update reports that it found no story.
