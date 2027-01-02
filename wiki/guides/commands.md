# Commands and permissions

| Command | Permission | Default | What it does |
|---|---|---|---|
| `/story`, `/story help` | `mcipos.mcstory.command.use` | everyone | Lists the subcommands you may run. |
| `/story recent [count]` | `mcipos.mcstory.command.recent` | everyone | Shows the newest stories, 5 by default, at most 20. |
| `/story achievements` | `mcipos.mcstory.command.achievements` | everyone | Shows your own achievements. |
| `/story achievements <player>` | `mcipos.mcstory.command.achievements.others` | op | Shows an online player's achievements. |
| `/story create <prompt>` | `mcipos.mcstory.command.create` | op | Hands the prompt to MCStory's agent, which reads the archive and either adds a new story or updates the one the prompt is about, then saves it. Answers at once, then with the agent's one-line result. Needs MCAgents and a model and key from the `agents` block; one request runs at a time. |
| `/story status` | `mcipos.mcstory.command.status` | op | Shows the storage backend, the event queue, which account type players resolve to (`player`) and the agent model. |
| `/story delete <id> confirm` | `mcipos.mcstory.command.delete` | op | Deletes a story for good. `/story recent` shows ids to who holds this node. |
| `/story deleteachievement <key> confirm` | `mcipos.mcstory.command.deleteachievement` | op | Deletes an achievement: everyone who holds it loses it. `/story achievements` shows keys to who holds this node or the next. |
| `/story retitle <key> <title>` | `mcipos.mcstory.command.retitle` | op | Renames an achievement for everyone who holds it. |
| `/story version check` | `mcipos.mcstory.command.version` | op | Checks for a newer version, see [Version check](#version-check). |

`mcipos.mcstory.*` (op) grants all of them and `mcipos.mcstory.agent.write`, which lets an
AI agent acting for you record stories and award achievements.

`/story create` runs MCStory's agent as the server, on the text model and key that the
shared `agents` settings of MCLibs resolve to, with the tools that read, record and update stories (see
[AI tools](../information/ai-tools.md)). The prompt is at most 2,000 characters. Operators
can ask for the same from MCAgentsChat through the `mcstory_create_story` tool.

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/story ask <text>` | `mcipos.mcstory.command.ask` | Asks the AI one question or gives it one task. |
| `/story chat [text]` | `mcipos.mcstory.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcipos.mcstory.command.settings`, which operators have.

## Event and audit log

MCStory writes what happens to the log of MCLibs. `/story log events` shows it, and `/story log audit` shows who changed what.
Both need `mcipos.mcstory.command.log`, which operators have. Whoever has it can also ask the AI, with `/story ask`.

| Entry | Log | What it says |
| --- | --- | --- |
| `story.written` | event | A story was saved: its id, title, writer and length, never its text. |
| `achievement.awarded` | event | A player was awarded an achievement, or had it already. |
| `story.changed` | audit | A story was changed. |
| `story.deleted` | audit | A story was deleted. |
| `achievement.changed` | audit | An achievement was renamed. |
| `achievement.deleted` | audit | An achievement and its awards were deleted. |

Every use of a command, every menu a player opens, every use of an AI tool, each changed setting, failed and slow
database calls, warnings, the start and the stop are written too. The log never holds chat, passwords, tokens, keys,
addresses, coordinates or items. [The log of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/logs.md)
explains the filters and how long entries are kept.

## Version check

`/story version check` compares the running version with the newest `v{version}` tag of
[MCIpos/mcstory](https://github.com/MCIpos/mcstory) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcipos.mcstory.command.version`, which operators have by default.
