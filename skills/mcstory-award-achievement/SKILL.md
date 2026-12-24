---
name: mcstory-award-achievement
description: Lets another plugin give a player or a clan an achievement in MCStory, once per key. Use it when your plugin decides itself that something was earned.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2026-12-24"
---

# Award an Achievement in MCStory

This skill records an achievement. MCStory keeps the first award of a key and ignores repeats.

## When to Use

- A minigame plugin awards a win.

Not when the AI agent should decide: use `submit(StoryEvent)`.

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
    compileOnly 'io.github.mcipos:mcstory-api:0.10.0'
    compileOnly 'io.github.mcipos:mcstory-common:0.10.0'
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
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.Bukkit;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Awards arena achievements. */
public final class ArenaAwards {

    /** @return a future with true only the first time; false on a repeat or without MCStory */
    public CompletableFuture<Boolean> firstWin(UUID playerId) {
        MCStoryProvider mcstory = mcstory();
        if (mcstory == null) {
            return CompletableFuture.completedFuture(false);
        }
        Achievement win = new Achievement(Account.player(playerId), "arena_first_win", "First Blood",
                "Won a first arena match.", "MyArena", Instant.now());
        return mcstory.award(win).thenApply(AwardResult::awarded);
    }

    /** The API of MCStory, or null on a server without it. Looked up at every call. */
    private static MCStoryProvider mcstory() {
        return Bukkit.getPluginManager().isPluginEnabled("MCStory")
                ? Bukkit.getServicesManager().load(MCStoryProvider.class) : null;
    }
}
```

2. The signature: `CompletableFuture<AwardResult> award(Achievement achievement)`. A null argument throws a
   `NullPointerException`.
- `io.github.mcipos.mcstory.api.model.AwardResult(boolean awarded, Achievement achievement)`: `awarded` is true when
  the account did not hold the key before. `achievement` is the one now held; on a repeat, the first one.
- `io.github.mcipos.mcstory.api.model.Achievement(Account account, String key, String title, String description,
  String source, Instant awardedAt)`. `account` must not be null. `key` is lower-case letters, digits and `_`, starts
  with a letter or digit, at most 64 characters. `Achievement.toKey("Dragon Slayer")` gives `dragon_slayer`, or an
  empty string when nothing usable is left. Title at most 200 characters, description 2000, source 100. A bad value
  throws an `IllegalArgumentException`.
- `io.github.mcengine.mclibs.api.account.Account(String type, UUID uuid)`: who owns the data. `Account.player(uuid)`
  is a player. A type of your own, such as `clan`, is lower-case letters, digits and `_`, starts with a letter
  and has at most 50 characters. Any other type throws an `IllegalArgumentException`.

3. Handle failures. The future fails when the storage fails, for example when it is still connecting or the central
   server cannot be reached. Give a reward only when `awarded` is true.

These functions may be called on any thread and never block. Their futures complete on a storage thread, never a
game thread: do not touch a player or a world there. Go back to the thread of the player first, on Folia with the
scheduler of the entity. Never call `join()` or `get()` on a game thread. Your plugin decides who may award. MCStory checks no permission on this call.

## Without MCStory

`firstWin` gives false. The provider is missing while `enable` is `false` in `plugins/MCStory/config.yml`, which is the default.

## Verification

1. `firstWin` gives true, a second call gives false.
2. `/story achievements` shows "First Blood" once.
