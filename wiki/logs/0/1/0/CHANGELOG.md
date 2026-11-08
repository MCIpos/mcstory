# Changelog — 0.1.0

**Released:** 2026-11-08

The first release of MCStory, the server's historian. It gathers raw events from the server
and from other plugins, has an MCAgents agent turn them into lore and achievements, and
keeps the archive in a local SQLite file or on the MCEngine central server. One universal
`MCStory` jar runs on SpigotMC, PaperMC and Folia; MCAgents is optional.

## Added

- The task record and agent indexes for the bootstrap (#1).
- The multi-project build laid out like MCIdentity: the published library modules `api`
  (`mcstory-api`), `common` (`mcstory-common`) and `bukkit` (`mcstory-bukkit`), the
  unpublished `tools` module, the `platforms/spigotmc`, `platforms/papermc` and
  `platforms/foliamc` entry points, and `platforms/engine`, which shades the universal jar;
  Java 25; Publish and Release callers of the shared `MCEngine/actions` workflows (#2).
- The public `StoryArchive` service for other plugins, the `Story`, `Achievement` and
  `StoryEvent` records, the SQLite store, the shared bootstrap with retried storage
  start-up, the advancement, death and first-join listeners, `/story` with `help`,
  `recent`, `achievements` and `status`, and `config.yml` with the nine-modality `agents`
  block, every value `global` (#3).
- The MCAgents tools `mcstory_record_story`, `mcstory_award_achievement`,
  `mcstory_get_recent_stories` and `mcstory_get_my_achievements` under the category
  `mcstory`, bound by reflection, and the chronicler that has MCStory's own agent turn
  queued events into stories on a timer (#4).
- `database.type: central` and the `central_server` block: `common.central` keeps the
  archive on `/api/mcstory` of MCEngine/server-expressjs 0.2.0 or later (#5).
- The wiki: [installation](../../../../guides/installation.md),
  [configuration](../../../../guides/configuration.md), [commands](../../../../guides/commands.md) and
  [AI tools](../../../../information/ai-tools.md).
