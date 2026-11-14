# Changelog — 0.5.0

**Released:** 2026-11-14

A minor release. MCIdentity 5.0.0 moved from identities to profession wearing: one
character per player UUID, wearing one profession at a time. MCStory no longer reads
MCIdentity, and every player's stories and achievements belong to the player account.

## Changed

- A player always resolves to `account_type = player`, `account_uuid` = the player UUID
  (#32).
- Every platform `plugin.yml` declares `softdepend: [MCAgents]`; MCIdentity is no longer
  listed (#32).

## Removed

- `IdentitySource`, `MCIdentityBridge`, `PlayerAccounts.identities` and
  `AccountTypes.IDENTITY` (#32).

## Upgrading

Drop in the new jar. Rows stored under `identity` are not migrated; nothing is in
production. Tables, central routes, commands and permission nodes are unchanged.
