# Changelog — 0.7.0

**Released:** 2026-12-22

A smaller MCStory. The code it shared with other MCEngine family plugins now comes from the
MCLibs plugin, and a story that cannot be read is no longer reported as missing.

## Changed

- MCStory needs the MCLibs plugin, 0.1.0 or newer.
- MCAgents stays optional. The agent and the AI tools need MCAgents 7.0.0 or newer.
- Gson comes from the server. MCStory no longer downloads it at start.
- For plugin developers: `Account` and `AccountTypes` are the MCLibs classes in
  `io.github.mcengine.mclibs.api.account`, the AI tools implement the MCLibs `AgentTool`, and
  the plugin class on every server is `io.github.mcipos.mcstory.bukkit.MCStoryPlugin`.
- The build uses `io.github.mcengine.build-logic` 0.3.0 from the Gradle Plugin Portal.

## Removed

- The `agents.model` key, the old name of `agents.text`.
- Library classes: `PlayerAccounts` (use `Account.player`), `AccountTypes.CLAN` (write
  `"clan"`), `CentralHttpClient`, `DaemonExecutors`, `AbstractMCStoryPlugin`, `Schedulers`,
  `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler` (MCLibs has a scheduler),
  `AgentsSettings`, `MCAgentsGlobal`, `MCAgentsBridge`, `AccountBinding`, and `PluginTool`,
  `ToolCaller` and `MCAgentsToolAdapter` (use the MCLibs `AgentTool` and `ToolCaller`).
  `StoryToolPort#playerAccount` is gone too.
- The SpigotMC, PaperMC and Folia jars of a local build. They were never released.

## Fixed

- When one story could not be read, the AI tools said that no story has that id. They now say
  that the archive could not be read or written.
- Stopping the server while storage was still connecting logged a retry that never came.

## Upgrading

1. Install MCLibs 0.1.0 or newer. If you use MCAgents, install MCAgents 7.0.0 or newer.
2. If `config.yml` still has `agents.model`, move its value to `agents.text`.
3. Replace the MCStory jar and restart. Stored stories and achievements, commands, permission
   nodes and every other setting are unchanged.
4. Plugins built against MCStory: compile against the 0.7.0 libraries and
   `io.github.mcengine:plugin-libs-api`, and use the replacements above. A call to
   `IStoryStore#story` now fails when the story could not be read.
