# Configuration

`plugins/MCStory/config.yml`, read once on enable.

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
| `agents.token` | `global` | The OpenRouter API key. |
| `agents.{modality}` | `global` | The model for `text`, `image`, `video`, `speech`, `decisions`, `embeddings`, `rerank`, `transcription` and `audio`. |

## The `agents` block

`global` uses the value MCAgents is configured with, read at runtime from the same key
under `agents` in `plugins/MCAgents/config.yml`, so the whole server shares one key and
one model per modality. Any other value is used as written. MCStory's agent writes with
the `text` model.

Where the archive is kept, and what the central server must run, is described in
[storage](../information/storage.md).
