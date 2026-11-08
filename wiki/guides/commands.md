# Commands and permissions

| Command | Permission | Default | What it does |
|---|---|---|---|
| `/story`, `/story help` | `mcipos.mcstory.command.use` | everyone | Lists the subcommands you may run. |
| `/story recent [count]` | `mcipos.mcstory.command.recent` | everyone | Shows the newest stories, 5 by default, at most 20. |
| `/story achievements` | `mcipos.mcstory.command.achievements` | everyone | Shows your own achievements: your identity's when MCIdentity is bound, otherwise your own. |
| `/story achievements <player>` | `mcipos.mcstory.command.achievements.others` | op | Shows an online player's achievements. |
| `/story status` | `mcipos.mcstory.command.status` | op | Shows the storage backend, the event queue, which account players resolve to (`player` or `identity`) and the agent model. |

`mcipos.mcstory.*` (op) grants all of them and `mcipos.mcstory.agent.write`, which lets an
AI agent acting for you record stories and award achievements.
