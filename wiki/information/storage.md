# Storage

`database.type` picks where the archive is kept: `sqlite` (the default) or `central`.
Both hold the same two tables and answer the same reads.

## SQLite

The file is `plugins/MCStory/{database.sqlite.file}`. Every query runs on one worker
thread with one connection, so nothing touches the database from the server thread.

| Table | Key | Columns |
|---|---|---|
| `mcstory_stories` | `id` | `title`, `content`, `account_type` + `account_uuid` (both null for a story about the world), `source`, `created_at` |
| `mcstory_achievements` | (`account_type`, `account_uuid`, `achievement_key`) | `title`, `description`, `source`, `awarded_at` |

An achievement is held once: awarding it again keeps the first award.

A 0.1.0 file, keyed by `player_uuid`, is moved in place on the first start: in one
transaction the stories' column is renamed and typed `player`, and the achievements
table is rebuilt with the account key. Nothing is lost and the move runs only once.

## The central server

With `database.type: central`, the archive lives on an
[MCEngine/server-expressjs](https://github.com/MCEngine/server-expressjs) deployment, 0.5.0
or later (0.3.0 serves everything but reading and updating one story), instead of a local file, so every game server on the network writes into and
reads from one archive. MCStory checks the server's `/health` on enable and retries every
ten seconds until it answers; the chronicler waits until it has. The calls, all with
`Authorization: Bearer {central_server.token}`:

| Method | Path | Used for |
|---|---|---|
| `POST` | `/api/mcstory/stories` | Archiving a story (`account_type` and `account_uuid` together, or neither); `409` when its id is already held |
| `GET` | `/api/mcstory/stories?limit=` | The newest stories |
| `GET` | `/api/mcstory/stories/{id}` | Reading one story, for the agent to update it |
| `PUT` | `/api/mcstory/stories/{id}` | Updating a story in place, keeping its id and `created_at`; `404` when no story has the id |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/stories?limit=` | One account's stories |
| `PUT` | `/api/mcstory/accounts/{type}/{uuid}/achievements/{key}` | Awarding an achievement once |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/achievements` | One account's achievements |

Redirects are never followed, so the token only ever reaches the configured host. The
server's migration `009` moves a 0.2.0 archive to account keys the same way the SQLite
file is moved.
