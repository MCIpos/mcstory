# Accounts

Every story and achievement belongs to an **account**: an `account_type` and an
`account_uuid`, the way MCEconomy keys wallets. A story with no account is about the
server or the world as a whole.

## Account types

A type is lower-case, starts with a letter, and holds only `a-z`, `0-9` and `_`, at most
50 characters (`^[a-z][a-z0-9_]{0,49}$`, the same on the central server). Two are
used so far:

| Type | UUID | Used by |
|---|---|---|
| `player` | The player's UUID | A player's stories |
| `clan` | The clan's UUID | A clan plugin feeding MCStory |

Any other valid type is a custom one: a plugin picks its own, such as `guild` or
`kingdom`, and MCStory stores it as written.

## Which account a player resolves to

A player always resolves to `player` + player UUID. MCStory does not read
[MCIdentity](https://github.com/MCOriax/mcidentity): it keeps one character per player
UUID, wearing one profession at a time, so the profession worn never moves a player's
history. `/story status` shows which type players resolve to.

This applies wherever MCStory names a player: its own advancement, death and first-join
events, `/story achievements`, and the `player` argument of the
[AI tools](ai-tools.md). An account given as `account_type` + `account_uuid` is used as
written.

## Feeding MCStory from another plugin

Soft-depend on `MCStory`, compile against `io.github.mcipos:mcstory-api` and `io.github.mcipos:mcstory-common` from
`https://maven.pkg.github.com/MCIpos/mcstory` and `io.github.mcengine:plugin-libs-api`, which
holds `Account`, from `https://maven.pkg.github.com/MCEngine/plugin-libs`, and submit events through
`MCStoryProvider`:

```java
import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.common.MCStoryProvider;

MCStoryProvider mcstory = Bukkit.getServicesManager().load(MCStoryProvider.class);
if (mcstory != null) {
    mcstory.submit(StoryEvent.now("MyClans", "clan_war_won", new Account("clan", clanUuid),
        clanName, clanName + " took the northern keep after a three-day siege."));
}
```

`Account.player(uuid)` builds a `player` account; pass `null` for an event about the
world. `submit` never blocks and is safe from any thread. It returns `false` when the
queue is full and the event was dropped.

The same class reads and writes the archive: `recentStories(limit)`,
`accountStories(account, limit)`, `achievements(account)`, `story(id)`, `saveStory(story)`,
`updateStory(story)` and `award(achievement)`, each a `CompletableFuture` that answers off the
main thread.
