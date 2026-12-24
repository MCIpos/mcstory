# Changelog: 0.10.0

**Released:** 2026-12-24

MCStory can tell you when a newer version exists.

## Added

- `/story version check` tells you whether a newer version of MCStory exists. It needs
  `mcipos.mcstory.command.version`, which operators have by default.
- MCStory makes the same check once after every server start and writes the result to the server
  log.

## Changed

- Needs MCLibs 0.5.0 or newer.

## Upgrading

Update MCLibs to 0.5.0 or newer together with MCStory, then restart. Data and existing commands
and permissions did not change. `config.yml` did not change.
