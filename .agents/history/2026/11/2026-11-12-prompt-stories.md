---
name: 2026-11-12 Prompt Stories
description: Task record for MCStory 0.3.0, /story create <prompt> and an MCAgents tool hand a prompt to MCStory's agent, which adds a new story or updates an existing one and saves it.
tags:
  - agents/history
  - area/tools
date: 2026-11-12
---

# 2026-11-12 Prompt Stories

**Status:** done

## Goal

Let an operator write lore on demand: `/story create <prompt>` (operator or a permission node)
sends the prompt to MCStory's agent through MCAgents, and the agent either adds a new story or
updates an existing one, saving it to the archive. Operators can do the same from MCAgentsChat
through an AI tool.

## Objective

* `/story create <prompt>` runs only for holders of `mcipos.mcstory.command.create` (default
  op), answers at once that the agent is writing, and reports the agent's one-line answer.
* The agent runs as the server on `agents.model` / `agents.token` (the `global` convention),
  with tools to read, record and update stories; whatever it saves lands in SQLite or on the
  central server.
* New tools `mcstory_get_story`, `mcstory_update_story` and `mcstory_create_story` are
  registered with MCAgents; the writing ones are limited to the server, operators and holders
  of `mcipos.mcstory.agent.write`.
* `./gradlew build` passes; Publish and Release green on 0.3.0.

## Decisions

The owner was away and asked for the recommended option at every fork.

* **Update in place.** An update keeps the story's id and the time it was first archived and
  replaces its title, content, account and source. The central server needs
  `GET`/`PUT /api/mcstory/stories/:id`, shipped in MCEngine/server-expressjs 0.5.0 first; an
  older central server answers 404 and the update reports that it failed.
* **New store calls.** `IStoryStore` gains `story(UUID)` and `updateStory(Story)`. Every
  implementation lives in this repository, so they are abstract rather than defaulted.
* **The chat tool runs the same writer.** `mcstory_create_story` takes the prompt and hands it
  to the same writer as the command, so chat and command give the same result. The writer's own
  agent is never handed `mcstory_create_story`, so it cannot call itself.
* **Recent stories show their id** so the agent can pick the story to update.
* **Version:** 0.2.2 → 0.3.0, a minor: new command, tools and store calls.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | This record | `plan/prompt-stories` | #23 |
| 2 | Read and update one story in both stores | `feat/story-edits` | #24 |
| 3 | `mcstory_get_story` and `mcstory_update_story` tools | `feat/story-edit-tools` | #25 |
| 4 | `/story create <prompt>`, the story writer and `mcstory_create_story` | `feat/story-create` | #26 |
| 5 | Release 0.3.0 | `release/0.3.0` | #27 |

Server half: MCEngine/server-expressjs 0.5.0 (#60–#62), merged first.

## Log

* **Task 1** — this record and its row in the memory index.
* **Task 2** — `IStoryStore` gains `story(UUID)` and `updateStory(Story)`. SQLite reads by id and updates title, content, account and source in one prepared `UPDATE`, keeping `created_at`; the central store calls `GET`/`PUT /api/mcstory/stories/{id}` (server-expressjs 0.5.0), `404` answering empty or false. A test per store covers reading, updating, moving a story to the world and a missing id. `storage.md` lists the two calls.
* **Task 3** — `StoryToolPort` gains `story` and `updateStory` (the bukkit port passes them to the store). New `mcstory_get_story` (open to all) and `mcstory_update_story` (write-gated; keeps every field left out, the id and the archive time; `player` or `account_type` + `account_uuid` moves it, `about_world` clears the owner; never creates). `mcstory_get_recent_stories` now shows each story's id. `StoryEditToolsTest` covers both tools; `ai-tools.md` lists them.
* **Task 4** — `/story create <prompt>` (`mcipos.mcstory.command.create`, op, in all four `plugin.yml` and under `mcipos.mcstory.*`) and the `mcstory_create_story` tool (write-gated) both call `StoryWriter`, which runs MCStory's agent as the server on the resolved `agents` model and key with `StoryTools.writer` (recent, get, record, update — never create) and `StoryRequestPrompt` (prompt ≤ 2,000 chars). One request at a time; refusals carry the reason. `/story status` shows whether a request is running. Tests: `StoryRequestPromptTest`, `StoryWriterTest`, create-tool cases in `StoryEditToolsTest`. `commands.md` and `ai-tools.md` updated.
* **Task 5** — `project-version` 0.2.2 → 0.3.0, `wiki/logs/0/3/0/CHANGELOG.md` listed in the project wiki index, and the PR column filled. The record is closed.
