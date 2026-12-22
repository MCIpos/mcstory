# Modules

MCStory is a Gradle multi-project build on Java 25 that ships one universal jar.

| Module | What it holds |
|---|---|
| `api` | The public `StoryArchive` service, the storage contract, and the value records (`Story`, `Achievement`, `StoryEvent`). Published as `mcstory-api`. |
| `common` | The archive service, the event queue, the chronicle prompt, and the SQLite and central backends. Published as `mcstory-common`. |
| `tools` | The MCAgents tools. Published as `mcstory-tools` from 0.2.2. |
| `bukkit` | The plugin on every server: start-up, configuration, listeners, `/story`, and the agent that writes stories. Published as `mcstory-bukkit`. |
| `platforms/engine` | `plugin.yml` and `config.yml`. Shades everything into the released jar. |

`Account`, the scheduler, the central client and the AI tool contract come from the
[MCLibs](https://github.com/MCEngine/plugin-libs) plugin. They are never shaded into the jar.

Libraries are published to `https://maven.pkg.github.com/MCIpos/mcstory`. How another
plugin uses `mcstory-api` is in [accounts](accounts.md).
