---
name: mcstory-read-achievements
description: Lets another plugin read the achievements MCStory has awarded to a player or a clan. Use it when your plugin shows, counts or rewards achievements.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2026-12-24"
---

# Read Achievements of MCStory

This skill reads what one account holds.

## When to Use

- A profile menu lists achievements.
- A reward needs a certain achievement.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia.
- `plugin.yml` of your plugin. MCStory needs the MCLibs plugin, and you use types of both:

```yaml
softdepend: [MCLibs, MCStory]
```

- `build.gradle` of your plugin. The environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN` hold a
  GitHub account and a token that can read packages. MCStory is private, so the account needs access to it.

```groovy
repositories {
    maven {
        url = 'https://maven.pkg.github.com/MCIpos/mcstory'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
    maven {
        url = 'https://maven.pkg.github.com/MCEngine/plugin-libs'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
}

dependencies {
    compileOnly 'io.github.mcipos:mcstory-api:0.10.1'
    compileOnly 'io.github.mcipos:mcstory-common:0.10.1'
    compileOnly 'io.github.mcengine:plugin-libs-api:0.5.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add this class:

```java
package com.example.yourplugin;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.Bukkit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Checks MCStory achievements. */
public final class Trophies {

    /** @return a future with true when the player holds the key; false without MCStory */
    public CompletableFuture<Boolean> has(UUID playerId, String key) {
        MCStoryProvider mcstory = mcstory();
        if (mcstory == null) {
            return CompletableFuture.completedFuture(false);
        }
        return mcstory.achievements(Account.player(playerId))
                .thenApply(list -> list.stream().map(Achievement::key).anyMatch(key::equals));
    }

    /** The API of MCStory, or null on a server without it. Looked up at every call. */
    private static MCStoryProvider mcstory() {
        return Bukkit.getPluginManager().isPluginEnabled("MCStory")
                ? Bukkit.getServicesManager().load(MCStoryProvider.class) : null;
    }
}
```

2. The signature: `CompletableFuture<List<Achievement>> achievements(Account account)`: oldest first. A null account
   gives an empty list. It also gives an empty list when the storage fails, and MCStory logs why. So do not take
   something away from a player because a list is empty.

- `io.github.mcipos.mcstory.api.model.Achievement(Account account, String key, String title, String description,
  String source, Instant awardedAt)`. `account` must not be null. `key` is lower-case letters, digits and `_`, starts
  with a letter or digit, at most 64 characters. `Achievement.toKey("Dragon Slayer")` gives `dragon_slayer`, or an
  empty string when nothing usable is left. Title at most 200 characters, description 2000, source 100. A bad value
  throws an `IllegalArgumentException`.
- `io.github.mcengine.mclibs.api.account.Account(String type, UUID uuid)`: who owns the data. `Account.player(uuid)`
  is a player. A type of your own, such as `clan`, is lower-case letters, digits and `_`, starts with a letter
  and has at most 50 characters. Any other type throws an `IllegalArgumentException`.

These functions may be called on any thread and never block. Their futures complete on a storage thread, never a
game thread: do not touch a player or a world there. Go back to the thread of the player first, on Folia with the
scheduler of the entity. Never call `join()` or `get()` on a game thread.

## Without MCStory

`has` gives false. The provider is missing while `enable` is `false` in `plugins/MCStory/config.yml`, which is the default.

## Verification

1. Run `/story achievements` as a player with an achievement.
2. `has` with its key gives true, and false for a made-up key.
