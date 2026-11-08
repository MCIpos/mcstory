# Configuration

`plugins/MCStory/config.yml`, read once on enable.

| Key | Default | Meaning |
|---|---|---|
| `enable` | `false` | Whether the plugin runs at all. |
| `database.type` | `sqlite` | Where the archive is kept: `sqlite` or `central`. |
| `database.sqlite.file` | `mcstory.db` | The SQLite file, inside the plugin folder. |
| `central_server.url` | `https://server.com` | The central server's base URL, used when `database.type` is `central`. |
| `central_server.token` | empty | The central server's `SERVER_API_TOKEN`. |
| `central_server.timeout_seconds` | `10` | The HTTP request timeout. |
| `chronicle.enabled` | `true` | Whether MCStory's agent writes stories from the queued events. |
| `chronicle.interval_seconds` | `300` | How often a batch is written; at least 10. |
| `chronicle.batch_size` | `25` | The most events per batch; 1 to 200. |
| `chronicle.queue_capacity` | `500` | The most events waiting; new events past it are dropped. |
| `capture.advancements` | `true` | Report completed advancements (recipes excluded). |
| `capture.deaths` | `true` | Report player deaths. |
| `capture.first_joins` | `true` | Report a player's first visit. |
| `agents.token` | `global` | The OpenRouter API key. |
| `agents.{modality}` | `global` | The model for `text`, `image`, `video`, `speech`, `decisions`, `embeddings`, `rerank`, `transcription` and `audio`. |

## The `agents` block

`global` uses the value MCAgents is configured with, read at runtime from the same key
under `agents` in `plugins/MCAgents/config.yml`, so the whole server shares one key and
one model per modality. Any other value is used as written. MCStory's agent writes with
the `text` model. A `model` key left over from an older file is read as the text model.

## Storage

The SQLite backend keeps two tables, named like the central server's:

| Table | Key | Columns |
|---|---|---|
| `mcstory_stories` | `id` | `title`, `content`, `account_type` + `account_uuid` (both null for a story about the server), `source`, `created_at` |
| `mcstory_achievements` | (`account_type`, `account_uuid`, `achievement_key`) | `title`, `description`, `source`, `awarded_at` |

An achievement is held once: awarding it again keeps the first award.

## The central server

With `database.type: central`, the archive lives on an
[MCEngine/server-expressjs](https://github.com/MCEngine/server-expressjs) deployment (0.3.0 or
later, which keys the archive by account) instead of a local file, so every game server on the network writes into and reads from one
archive. MCStory checks the server's `/health` on enable and retries every ten seconds
until it answers; the chronicler waits until it has. The calls, all with
`Authorization: Bearer {central_server.token}`:

| Method | Path | Used for |
|---|---|---|
| `POST` | `/api/mcstory/stories` | Archiving a story; `409` when its id is already held |
| `GET` | `/api/mcstory/stories?limit=` | The newest stories |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/stories?limit=` | One account's stories |
| `PUT` | `/api/mcstory/accounts/{type}/{uuid}/achievements/{key}` | Awarding an achievement once |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/achievements` | One account's achievements |

Redirects are never followed, so the token only ever reaches the configured host.
