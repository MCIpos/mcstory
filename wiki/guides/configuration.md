# Configuration

MCStory has no `config.yml`. MCLibs keeps the settings of every plugin in one database, and all servers that
share this database have the same settings. Without any setup, MCStory runs on the defaults below.

There are two ways to change a setting:

* **Ask the AI:** `/story chat` or `/story ask <text>`, such as "stop writing stories about deaths". This needs MCAgents and
  MCAgentsChat, and the node `mcipos.mcstory.command.settings`, which operators have. The AI never gets a password, token or key:
  you type it in the chat when you are asked, and it goes straight into the database, encrypted.
* **By command:** `/mclibs settings set MCStory <setting> <value>`, in the game or in the console, for operators. `/mclibs settings get
  MCStory` shows every setting. A password, token or key is set with `/mclibs settings secret MCStory <setting>`: you type it
  after the command, when you are asked. This needs MCLibs 0.10.0 or newer, which ignores a `config.yml` in the folder of a plugin.

A change counts after a restart. [Settings of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/settings.md)
explains how servers share settings, the key file, and settings of one server only.

When MCLibs uses a shared database that MCStory supports, MCStory keeps its data there too. Set `database.type` only when MCStory should use
another one.

| Key | Default | Meaning |
|---|---|---|
| `database.type` | `sqlite` | Where the archive is kept: `sqlite` or `central`. |
| `database.sqlite.file` | `mcstory.db` | The SQLite file, inside the plugin folder. |
| `central_server.url` | `https://server.com` | The central server's base URL, used when `database.type` is `central`. It must use `https`, except for a server on this machine. |
| `central_server.token` | empty | An issued key of the central server (`mcc_...`), recommended: one per game server, scoped to what its plugins need. It signs each request and is never sent. The master key (`MCCENTRAL_SERVER_API_KEY`) works too. |
| `central_server.timeout_seconds` | `10` | The HTTP request timeout. |
| `chronicle.enabled` | `true` | Whether MCStory's agent writes stories from the queued events. |
| `chronicle.interval_seconds` | `300` | How often a batch is written; at least 10. |
| `chronicle.batch_size` | `25` | The most events per batch; 1 to 200. |
| `chronicle.queue_capacity` | `500` | The most events waiting; new events past it are dropped. |
| `capture.advancements` | `true` | Report completed advancements (recipes excluded). |
| `capture.deaths` | `true` | Report player deaths. |
| `capture.first_joins` | `true` | Report a player's first visit. |
| `agents.token` | `global` | The API key. |
| `agents.{modality}` | `global` | The model for `text`, `image`, `video`, `speech`, `decisions`, `embeddings`, `rerank`, `transcription` and `audio`. |

## The `agents` block

`global` uses the value MCAgents is configured with, read at runtime from the same key in the settings of MCAgents, so the whole server shares one key and
one model per modality. Any other value is used as written. MCStory's agent writes with
the `text` model.

Where the archive is kept, and what the central server must run, is described in
[storage](../information/storage.md).
