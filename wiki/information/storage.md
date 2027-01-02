# Storage

`database.type` picks where the archive is kept: `sqlite` (the default) or `central`.
Both hold the same two tables and answer the same reads.

## SQLite

The file is `plugins/MCStory/{database.sqlite.file}`. Every query runs on one worker
thread with one connection, so nothing touches the database from the server thread.

| Table | Key | Columns |
|---|---|---|
| `mcstory_stories` | `id` | `title`, `content`, `account_type` + `account_uuid` (both null for a story about the world), `source`, `created_at` |
| `mcstory_achievements` | (`account_type`, `account_uuid`, `achievement_key`) | `source`, `awarded_at` |
| `mcstory_achievement_types` | `achievement_key` | `title`, `description` |

An achievement is held once: awarding it again keeps the first award. Its title and description are stored once per key, set by the first award of anyone, so a rename reaches every holder.

Both tables reference `accounts`, the table MCStory shares with MCMultiverse, MCRealm and
every other plugin keyed by `account_type` + `account_uuid`, with
`FOREIGN KEY (account_type, account_uuid) REFERENCES accounts (account_type, account_uuid)`:

```sql
CREATE TABLE IF NOT EXISTS accounts (account_type TEXT NOT NULL, account_uuid TEXT NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (account_type, account_uuid));
```

The statement comes from the MCLibs plugin, so it is the same in every plugin that shares the
table. Whichever plugin starts first creates it; `plugin.yml` soft depends on MCMultiverse
and MCRealm so that, when installed, they start first. Before a story or an achievement is
written for an account, the account is inserted into `accounts` if it is missing; a story
about the world has no account and needs none. The connection turns SQLite's
`foreign_keys` on. MCStory never creates `account_property`, which belongs to MCMultiverse
and MCRealm.

## The central server

With `database.type: central`, the archive lives on an
[MCEngine/server-axum](https://github.com/MCEngine/server-axum) deployment, 1.0.0
or newer, instead of a local file, so every game server on the network writes into and
reads from one archive. MCStory checks the server's `/health` on enable and retries every
ten seconds until it answers; the chronicler waits until it has. An issued key in
`central_server.token` signs each request and is never sent; a master key is sent as a bearer
token. The calls:

| Method | Path | Used for |
|---|---|---|
| `POST` | `/api/mcstory/stories` | Archiving a story (`account_type` and `account_uuid` together, or neither); `409` when its id is already held |
| `GET` | `/api/mcstory/stories?limit=` | The newest stories |
| `GET` | `/api/mcstory/stories/{id}` | Reading one story, for the agent to update it |
| `PUT` | `/api/mcstory/stories/{id}` | Updating a story in place, keeping its id and `created_at`; `404` when no story has the id |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/stories?limit=` | One account's stories |
| `PUT` | `/api/mcstory/accounts/{type}/{uuid}/achievements/{key}` | Awarding an achievement once |
| `DELETE` | `/api/mcstory/stories/{id}` | Deleting a story |
| `PUT`, `DELETE` | `/api/mcstory/achievements/{key}` | Renaming or deleting an achievement |
| `GET` | `/api/mcstory/accounts/{type}/{uuid}/achievements` | One account's achievements |

When MCStory stops, it waits up to five seconds for writes the server has not answered.

Redirects are never followed, so the token only ever reaches the configured host. The
server keeps its own schema, accounts included.
