# AI tools and the chronicler

MCStory works with [MCAgents](https://github.com/MCPaimon/mcagents) 9.0.0 or newer when it
is installed, and runs without it; `plugin.yml` lists it as a soft dependency so it enables
first. The two meet through the agent contract of the MCLibs plugin.

## The tools

Every tool is filed under the MCAgents category `mcstory`.

| Tool | Arguments | Who may call it |
|---|---|---|
| `mcstory_record_story` | `title`, `content`, optional `player` (exact name or UUID) or `account_type` + `account_uuid`, optional `source` | The server, operators, and holders of `mcipos.mcstory.agent.write` |
| `mcstory_update_story` | `story_id`, then only what changes: `title`, `content`, `player` or `account_type` + `account_uuid` to move it to an owner, `about_world: true` to make it about the world, `source`; the story keeps its id and the time it was first archived | The server, operators, and holders of `mcipos.mcstory.agent.write` |
| `mcstory_create_story` | `prompt`: what the story should be | The server, operators, and holders of `mcipos.mcstory.agent.write`. Hands the prompt to the story writer below, the same one `/story create` runs |
| `mcstory_delete_story` | `story_id` | The server, operators, and holders of `mcipos.mcstory.agent.delete_story` |
| `mcstory_get_recent_stories` | optional `limit` (1 to 20, default 5) | Anyone: the archive is the server's public history. Each story shows its id, which the update tool takes |
| `mcstory_get_player_stories` | `player`, a name or a UUID, also offline | Operators: the newest 20 stories about that player, by title, date and id |
| `mcstory_get_story` | `story_id` | Anyone: one story in full |

The write check follows the MCAgents rule: the caller is the server, or an online player
who is an operator, or failing that holds the node; anyone else is refused. A caller that
cannot be read is refused.

MCAgents runs the three writing tools and the delete tool only after the caller confirmed the call, because the AI
also reads text that players wrote. MCStory's own agent, below, needs no confirmation.

A `player` argument names a player by exact name or UUID and resolves to that player's
player account (see [accounts](accounts.md)). `account_type` + `account_uuid` name any account directly, such
as a clan; give one form or the other, never both. A story with neither is about the world.

## The chronicler

Raw events, from MCStory's own listeners and from other plugins through `MCStoryProvider`,
wait in a bounded queue. Every `chronicle.interval_seconds` the chronicler takes up to
`chronicle.batch_size` of them and runs MCStory's own agent as the server, on the text
model and key that the shared `agents` settings of MCLibs resolve to, with two tools: the story writer and the
recent-stories reader, plus the [achievement tools](#achievements) when MCAchievement is installed. The agent decides which
events deserve a story or an achievement and records them through the tools.

Players choose names that end up in events, such as the name of a sword in a death message. The
agent is told that such text is only data, and MCStory enforces limits whatever the agent does:
a batch writes nothing after it ended, and the achievement limits below apply. Colour codes are
removed from every event and story.

A batch is only taken when it can be written. While MCAgents is missing, no model or key
resolves, or storage is still connecting, events stay queued, the reason is logged once,
and the queue drops new events once `chronicle.queue_capacity` is reached. One batch runs
at a time.

If the agent call for a batch fails, for example on a passing OpenRouter error, the batch
goes back to the head of the queue and is tried once more on the next interval. If it fails
a second time it is dropped, logged, and counted in `/story status`. A batch that failed after
something was saved is not tried again, so no story is written twice. An agent that has not
answered after 15 minutes counts as failed, and can write nothing after that.

## Stories on request

`/story create <prompt>` and `mcstory_create_story` hand a prompt to the story writer. It
runs MCStory's own agent as the server, on the same model and key as the chronicler, with
four tools: `mcstory_get_recent_stories`, `mcstory_get_story`, `mcstory_record_story` and
`mcstory_update_story`, plus the [achievement tools](#achievements) when MCAchievement is installed. The agent reads the archive, decides whether the prompt asks for a
new story or a change to one already there, and saves exactly one story; its one-line answer
says which, with the title and id. It is never handed `mcstory_create_story`, so it cannot
ask itself.

One request runs at a time; another one meanwhile, or one made while MCAgents is missing, no
model or key resolves, or storage is still connecting, is refused with the reason rather than
queued.

## Achievements

MCStory keeps no achievements. When [MCAchievement](https://github.com/MCBelial/mcachievement) is installed, MCStory's own
agent (chronicler and story requests) gets three of its tools: `achievement_list`, `achievement_create` and
`achievement_award`. MCAchievement does the work and checks its own permission nodes (`mcbelial.mcachievement.tool.*`):
the chronicler calls them as the server, a story request as whoever asked.

No person confirms these calls, and the agent reads text that players wrote, so MCStory limits them:

- Only ids that start with `story_` are created or awarded.
- No reward and no trigger is passed on, so the achievement is manual and gives nothing.
- At most three creations and three awards per batch or request.
- The chronicler awards only accounts of the events in its batch.

Change, delete or add rewards to achievements with MCAchievement. A reward you add to a `story_` achievement is given
when the agent awards it. MCAchievement counts progress per realm, so with MCRealm or MCMultiverse an award to a player
who left before the batch was written may be refused.

## Known limit

MCAgents has no way to unregister a tool. While MCStory is not running, its tools stay listed
and answer with an error. When MCStory starts again it replaces them. MCStory registers its
tools only when it starts, so restart the server after reloading MCAgents on its own.

## Permissions

Every tool has a permission node. MCAgents only offers a player the
tools they are OP for or hold the node of, so nobody spends tokens on a tool they cannot
use, and it checks the node again when the tool runs. The server caller is never
restricted.

| Tool | Node | Default |
|---|---|---|
| `mcstory_get_recent_stories` | `mcipos.mcstory.tool.mcstory_get_recent_stories` | `true` |
| `mcstory_get_story` | `mcipos.mcstory.tool.mcstory_get_story` | `true` |
| `mcstory_get_player_stories` | `mcipos.mcstory.tool.mcstory_get_player_stories` | `op` |
| `mcstory_create_story` | `mcipos.mcstory.agent.write` | `op` |
| `mcstory_record_story` | `mcipos.mcstory.agent.write` | `op` |
| `mcstory_update_story` | `mcipos.mcstory.agent.write` | `op` |
| `mcstory_delete_story` | `mcipos.mcstory.agent.delete_story` | `op` |

`mcipos.mcstory.tool.*` grants every tool with a `true` default; deny one node to hide that tool from a player.
