# Commands and permissions

| Command | Permission | Default | What it does |
|---|---|---|---|
| `/story`, `/story help` | `mcipos.mcstory.command.use` | everyone | Lists the subcommands you may run. |
| `/story recent [count]` | `mcipos.mcstory.command.recent` | everyone | Shows the newest stories, 5 by default, at most 20. |
| `/story achievements` | `mcipos.mcstory.command.achievements` | everyone | Shows your own achievements. |
| `/story achievements <player>` | `mcipos.mcstory.command.achievements.others` | op | Shows an online player's achievements. |
| `/story create <prompt>` | `mcipos.mcstory.command.create` | op | Hands the prompt to MCStory's agent, which reads the archive and either adds a new story or updates the one the prompt is about, then saves it. Answers at once, then with the agent's one-line result. Needs MCAgents and a model and key from the `agents` block; one request runs at a time. |
| `/story status` | `mcipos.mcstory.command.status` | op | Shows the storage backend, the event queue, which account type players resolve to (`player`) and the agent model. |
| `/story version check` | `mcipos.mcstory.command.version` | op | Checks for a newer version, see [Version check](#version-check). |

`mcipos.mcstory.*` (op) grants all of them and `mcipos.mcstory.agent.write`, which lets an
AI agent acting for you record stories and award achievements.

`/story create` runs MCStory's agent as the server, on the text model and key the `agents`
block resolves to, with the tools that read, record and update stories (see
[AI tools](../information/ai-tools.md)). The prompt is at most 2,000 characters. Operators
can ask for the same from MCAgentsChat through the `mcstory_create_story` tool.

## Version check

`/story version check` compares the running version with the newest `v{version}` tag of
[MCIpos/mcstory](https://github.com/MCIpos/mcstory) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcipos.mcstory.command.version`, which operators have by default.
