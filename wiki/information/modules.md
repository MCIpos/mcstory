# Modules

MCStory is a Gradle multi-project build on Java 25 that ships one universal jar.

| Module | What it holds |
|---|---|
| `api` | The public `StoryArchive` service, the storage contract, and the value records (`Account`, `AccountTypes`, `Story`, `Achievement`, `StoryEvent`). Published as `mcstory-api`. |
| `common` | The archive service, the event queue, the chronicle prompt, the player-account resolver, and the SQLite and central backends. Published as `mcstory-common`. |
| `tools` | The MCAgents tools and the reflective adapter that exposes them. Published as `mcstory-tools` from 0.2.2. |
| `bukkit` | The shared bootstrap, configuration, listeners, `/story`, and the MCAgents binding and the player account binding. Published as `mcstory-bukkit`. |
| `platforms/spigotmc`, `papermc`, `foliamc` | One entry point each, supplying the scheduler. |
| `platforms/engine` | The universal entry point; shades everything into `MCStory.jar`. |

Libraries are published to `https://maven.pkg.github.com/MCIpos/mcstory`. How another
plugin uses `mcstory-api` is in [accounts](accounts.md).
