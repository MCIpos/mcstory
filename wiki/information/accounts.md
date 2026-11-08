# Accounts

Every story and achievement belongs to an **account**: an `account_type` and an
`account_uuid`, the way MCEconomy keys wallets. A story with no account is about the
server or the world as a whole.

## Account types

A type is lower-case, starts with a letter, and holds only `a-z`, `0-9` and `_`, at most
50 characters (`^[a-z][a-z0-9_]{0,49}$`, the same on the central server). Three are
named in `AccountTypes`:

| Type | UUID | Used by |
|---|---|---|
| `player` | The player's UUID | A player's stories when MCIdentity is not installed |
| `identity` | The equipped MCIdentity identity's UUID | A player's stories when MCIdentity is installed |
| `clan` | The clan's UUID | A clan plugin feeding MCStory |

Any other valid type is a custom one: a plugin picks its own, such as `guild` or
`kingdom`, and MCStory stores it as written.

## Which account a player resolves to

MCStory soft-depends on [MCIdentity](https://github.com/MCOriax/mcidentity) and binds it
by reflection on enable, so it never compiles against it.

| MCIdentity | A player's account |
|---|---|
| Not installed | `player` + player UUID |
| Installed and bound | `identity` + the identity the player has equipped |
| Bound, but not ready, no identity equipped, or the lookup failed | `player` + player UUID |
| Installed but disabled or incompatible | `player` + player UUID, with a warning on enable |

Unlike a wallet, a story archive has nothing at stake that is worth refusing over, so
MCStory always falls back to the player rather than going quiet. `/story status` shows
which type players resolve to.

This applies wherever MCStory names a player: its own advancement, death and first-join
events, `/story achievements`, and the `player` argument of the
[AI tools](ai-tools.md). An account given as `account_type` + `account_uuid` is used as
written.

## Feeding MCStory from another plugin

Soft-depend on `MCStory`, compile against `io.github.mcipos:mcstory-api` from
`https://maven.pkg.github.com/MCIpos/mcstory`, and submit events through the
`StoryArchive` service:

```java
import io.github.mcipos.mcstory.api.StoryArchive;
import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.StoryEvent;

StoryArchive archive = Bukkit.getServicesManager().load(StoryArchive.class);
if (archive != null) {
    archive.submit(StoryEvent.now("MyClans", "clan_war_won", new Account("clan", clanUuid),
        clanName, clanName + " took the northern keep after a three-day siege."));
}
```

`Account.player(uuid)` builds a `player` account; pass `null` for an event about the
world. `submit` never blocks and is safe from any thread. It returns `false` when the
queue is full and the event was dropped. A plugin that wants a player's events to follow
their MCIdentity identity resolves the identity itself and passes an `identity` account.

The same service reads the archive: `recentStories(limit)`,
`accountStories(account, limit)` and `achievements(account)`, each a
`CompletableFuture` that answers off the main thread.
