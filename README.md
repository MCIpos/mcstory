# MCStory

MCStory is an endless storytelling and archivist plugin for SpigotMC, PaperMC and
FoliaMC. It acts as the server's historian: it gathers raw events from the server and
from other plugins, has an MCAgents agent turn them into immersive lore and
achievements, and keeps that archive in a local database or on the MCEngine central
server. It needs the [MCLibs](https://github.com/MCEngine/mclibs) plugin.

## Ask the AI

`/story ask <text>` asks the AI one question, and `/story chat` starts a conversation. The AI gets only the tools of MCStory that you
may use, so an answer costs few tokens. Operators can change settings this way too. It needs MCAgents and MCAgentsChat. See
[Ask the AI](wiki/guides/commands.md#ask-the-ai) and [the settings](wiki/guides/configuration.md).

## Documentation

- [Installation](wiki/guides/installation.md), [configuration](wiki/guides/configuration.md)
  and [commands](wiki/guides/commands.md)
- [Accounts](wiki/information/accounts.md), [storage](wiki/information/storage.md),
  [AI tools](wiki/information/ai-tools.md) and [modules](wiki/information/modules.md)
- [Release notes](wiki/logs)

Other plugins use `MCStoryProvider`, the whole API of MCStory in one class, from the Bukkit
services manager: see [accounts](wiki/information/accounts.md).

## Skills

One self-contained guide for each job another plugin has with MCStory:

- [mcstory-award-achievement](skills/mcstory-award-achievement/SKILL.md): award an achievement
- [mcstory-read-achievements](skills/mcstory-read-achievements/SKILL.md): read achievements
- [mcstory-read-stories](skills/mcstory-read-stories/SKILL.md): read archived stories
- [mcstory-report-event](skills/mcstory-report-event/SKILL.md): hand MCStory an event
- [mcstory-write-story](skills/mcstory-write-story/SKILL.md): save or change a story

## License

MCStory is open core. You may use, change and sell it under the
[MCIpos Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCIpos/mcstory>.
[Read what this means](https://mcengine.github.io/license/).
