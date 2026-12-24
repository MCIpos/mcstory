---
name: mcstory-write-story
description: Lets another plugin archive a story it wrote itself in MCStory, or change one already archived, without the AI agent. Use it when your plugin has finished lore text to keep.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2026-12-24"
---

# Write a Story into MCStory

This skill saves your own text as a story and edits it later.

## When to Use

- A quest plugin archives the ending of a quest in fixed words.

Not for raw events that the AI should turn into lore: use `submit(StoryEvent)`.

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

import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.Bukkit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Archives quest endings. */
public final class QuestArchive {

    /** @return a future with the id of the new story, or null when nothing was stored */
    public CompletableFuture<UUID> save(String title, String text) {
        MCStoryProvider mcstory = mcstory();
        if (mcstory == null) {
            return CompletableFuture.completedFuture(null);
        }
        Story story = Story.create(title, text, null, "MyQuests");
        return mcstory.saveStory(story).thenApply(stored -> stored ? story.id() : null);
    }

    /** @return a future with true when the story existed and now has the new text */
    public CompletableFuture<Boolean> rewrite(UUID storyId, String text) {
        MCStoryProvider mcstory = mcstory();
        if (mcstory == null) {
            return CompletableFuture.completedFuture(false);
        }
        return mcstory.story(storyId).thenCompose(found -> found.isEmpty()
                ? CompletableFuture.completedFuture(false)
                : mcstory.updateStory(new Story(storyId, found.get().title(), text, found.get().account(),
                        found.get().source(), found.get().createdAt())));
    }

    /** The API of MCStory, or null on a server without it. Looked up at every call. */
    private static MCStoryProvider mcstory() {
        return Bukkit.getPluginManager().isPluginEnabled("MCStory")
                ? Bukkit.getServicesManager().load(MCStoryProvider.class) : null;
    }
}
```

2. The signatures:

   - `CompletableFuture<Boolean> saveStory(Story story)`: false when the id was already taken.
   - `CompletableFuture<Boolean> updateStory(Story story)`: replaces title, content, account and source of the story
     with that id. The id and first time stay. False when no story has the id: it is never created.
   - `CompletableFuture<Optional<Story>> story(UUID id)`: the current story.
   - A null argument throws a `NullPointerException`.

- `io.github.mcipos.mcstory.api.model.Story(UUID id, String title, String content, Account account, String source,
  Instant createdAt)`. `account` is null for a story about the server or the world. `Story.create(title, content,
  account, source)` makes a new one with a fresh id and the time now. A blank text, a title over 200 characters, a
  content over 20000 or a source over 100 throws an `IllegalArgumentException`. Texts are trimmed.

3. Handle failures. All three futures fail when the storage fails, for example when it is still connecting or the
   central server cannot be reached. Use `exceptionally` or `whenComplete`.

These functions may be called on any thread and never block. Their futures complete on a storage thread, never a
game thread: do not touch a player or a world there. Go back to the thread of the player first, on Folia with the
scheduler of the entity. Never call `join()` or `get()` on a game thread.

4. Your plugin decides who may write. MCStory checks no permission on these calls.

## Without MCStory

`save` gives null and `rewrite` gives false. The provider is missing while `enable` is `false` in `plugins/MCStory/config.yml`, which is the default.

## Verification

1. Call `save`, then `/story recent` shows your title.
2. Call `rewrite` with the returned id and check that it gives true.
