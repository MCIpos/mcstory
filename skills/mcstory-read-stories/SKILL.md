---
name: mcstory-read-stories
description: Lets another plugin read the lore MCStory has archived, the newest stories, the stories of one player or clan, or one story by id. Use it when your plugin shows or searches server history.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2026-12-24"
---

# Read Stories of MCStory

This skill reads archived stories.

## When to Use

- A lore book, a web feed or a clan page that shows history.

Not for achievements: use `achievements(account)`.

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
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.Bukkit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Reads MCStory lore. */
public final class LoreReader {

    /** @return a future with the newest titles about a player; empty without MCStory */
    public CompletableFuture<List<String>> titlesOf(UUID playerId) {
        MCStoryProvider mcstory = mcstory();
        if (mcstory == null) {
            return CompletableFuture.completedFuture(List.of());
        }
        return mcstory.accountStories(Account.player(playerId), 10)
                .thenApply(stories -> stories.stream().map(Story::title).toList());
    }

    /** @return a future with the newest stories of the whole server */
    public CompletableFuture<List<Story>> newest() {
        MCStoryProvider mcstory = mcstory();
        return mcstory == null ? CompletableFuture.completedFuture(List.of()) : mcstory.recentStories(10);
    }

    /** @return a future with one story, or empty */
    public CompletableFuture<Optional<Story>> one(UUID storyId) {
        MCStoryProvider mcstory = mcstory();
        return mcstory == null ? CompletableFuture.completedFuture(Optional.empty()) : mcstory.story(storyId);
    }

    /** The API of MCStory, or null on a server without it. Looked up at every call. */
    private static MCStoryProvider mcstory() {
        return Bukkit.getPluginManager().isPluginEnabled("MCStory")
                ? Bukkit.getServicesManager().load(MCStoryProvider.class) : null;
    }
}
```

2. The signatures:

   - `CompletableFuture<List<Story>> recentStories(int limit)`: newest first. `limit` is kept between 1 and 100.
   - `CompletableFuture<List<Story>> accountStories(Account account, int limit)`: newest first, same limit. A null
     account gives an empty list.
   - `CompletableFuture<Optional<Story>> story(UUID id)`: a null id throws a `NullPointerException`.

- `io.github.mcipos.mcstory.api.model.Story(UUID id, String title, String content, Account account, String source,
  Instant createdAt)`. `account` is null for a story about the server or the world. `Story.create(title, content,
  account, source)` makes a new one with a fresh id and the time now. A blank text, a title over 200 characters, a
  content over 20000 or a source over 100 throws an `IllegalArgumentException`. Texts are trimmed.
- `io.github.mcengine.mclibs.api.account.Account(String type, UUID uuid)`: who owns the data. `Account.player(uuid)`
  is a player. A type of your own, such as `clan`, is lower-case letters, digits and `_`, starts with a letter
  and has at most 50 characters. Any other type throws an `IllegalArgumentException`.

3. Handle failures. The two list reads give an empty list when the storage fails, and MCStory logs why. So an empty
   list does not prove there is nothing. `story` fails its future instead.

These functions may be called on any thread and never block. Their futures complete on a storage thread, never a
game thread: do not touch a player or a world there. Go back to the thread of the player first, on Folia with the
scheduler of the entity. Never call `join()` or `get()` on a game thread.

## Without MCStory

Every function of the example gives an empty result. The provider is missing while `enable` is `false` in `plugins/MCStory/config.yml`, which is the default.

## Verification

1. Run `/story create a tale about me`, then `/story recent`.
2. `titlesOf` your UUID returns the titles about you.
