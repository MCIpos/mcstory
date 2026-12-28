# Changelog: 0.13.1

**Released:** 2026-12-28

Players are told only about the commands they may use.

## Fixed

- The server no longer prints the operator commands of MCStory to every player: the usage line of `/story` only points to `/story help`, which lists what the reader may use.
- The server hides `/story` from a player who has none of its permissions.
- `/story help` shows that you can name another player only to someone who may read their achievements.

## Upgrading

Stop the server, replace the jar and start it. Permissions you set stay as they are. Update MCLibs to 0.13.1 too, which answers `help` for commands that have no help of their own.
