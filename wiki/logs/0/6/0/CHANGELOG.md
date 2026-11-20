# Changelog — 0.6.0

**Released:** 2026-11-20

A minor release. Every account with a story or an achievement is registered in `accounts`,
the table MCStory shares with MCMultiverse, MCRealm and the other plugins keyed by
`account_type` + `account_uuid`, and MCStory soft depends on MCMultiverse and MCRealm.

## Added

- The shared `accounts` table, created with the same SQLite statement as every plugin that
  shares it; a unit test pins its SHA-256 (#35).
- `MCMultiverse` and `MCRealm` in `softdepend` on every platform (#36).

## Changed

- `mcstory_stories` and `mcstory_achievements` reference `accounts` with a composite
  foreign key; an account is registered before a story or an achievement is written for
  it (#35).
- The SQLite connection enforces foreign keys (#35).

## Removed

- The 0.1.0 in-place migration (#35).

## Upgrading

Nothing is in production, so no migration is shipped: start on an empty database. The
central backend is unchanged.
