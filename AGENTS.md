# AGENTS.md

This repository is the **MCStory plugin**: a Gradle multi-project build (`api`, `common`,
`tools`, `bukkit`, `platforms:*`) that ships one universal jar for SpigotMC, PaperMC and
FoliaMC. MCStory is the server's historian: it gathers raw events from the server and
from other plugins, has an MCAgents agent turn them into lore and achievements, and keeps
that archive in a local database or on the central server (`MCEngine/server-expressjs`).

## Before any work

1. Read this file.
2. Read the project instructions the owner keeps for every thread (plan, branch, commit,
   pull request, versioning). They are not copied into this repository.
3. Read [`.agents/index/root-index.md`](.agents/index/root-index.md) and route from it.
4. Read [`.agents/index/memory-index.md`](.agents/index/memory-index.md) and load the
   records whose scope matches the request, so work continues instead of restarting.

## Standing rules

* The layout, `gradle.properties` keys, Java 25 toolchain and publishing follow
  `MCOriax/mcidentity`.
* `api`, `common` and `tools` are pure Java: no Bukkit, Paper, Folia or MCAgents type.
* MCAgents is a soft dependency bound by reflection, never compiled against: its
  packages live in another organization's registry.
* Central-server classes live in `io.github.mcipos.mcstory.common.central`.
* Every `/story` subcommand and every non-public tool requires a node under
  `mcipos.mcstory`.
* Never change `project-version` without the owner's approval. A release ships from a
  `release/{version}` branch.
* Working plans live in `.agents/plans/`, which git ignores. Never commit them.
* Never record an assistant or tool session link in a file, commit, branch or PR.
* No `INDEX.md` anywhere.
