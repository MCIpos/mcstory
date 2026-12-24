---
name: mcstory-report-event
description: Lets another plugin tell MCStory that something happened, so its AI agent can write lore and achievements about it. Use it when your plugin has events worth remembering, such as a clan war or a boss kill.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2026-12-24"
---

# Report an Event to MCStory

MCStory turns raw events into stories and achievements. This skill hands it an event of your plugin.

## When to Use

- A clan wins a war, a boss dies, a quest ends.

Not for a text you already wrote: that is a story, saved with `saveStory`.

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
import io.github.mcipos.mcstory.api.model.StoryEvent;
import io.github.mcipos.mcstory.common.MCStoryProvider;
import org.bukkit.Bukkit;
import java.util.UUID;

/** Tells MCStory about clan wars. */
public final class ClanChronicle {

    /** @return true when MCStory queued the event */
    public boolean warWon(UUID clanId, String clanName) {
        MCStoryProvider mcstory = mcstory();
        return mcstory != null && mcstory.submit(StoryEvent.now("MyClans", "clan_war_won",
                new Account("clan", clanId), clanName, clanName + " took the northern keep."));
    }

    /** The API of MCStory, or null on a server without it. Looked up at every call. */
    private static MCStoryProvider mcstory() {
        return Bukkit.getPluginManager().isPluginEnabled("MCStory")
                ? Bukkit.getServicesManager().load(MCStoryProvider.class) : null;
    }
}
```

2. The signature: `boolean submit(StoryEvent event)`. True when queued. False when the queue is full or the event
   is null, and the event is then dropped. It may be called on any thread and never blocks.

- `io.github.mcipos.mcstory.api.model.StoryEvent(String source, String type, Account account, String name,
  String details, Instant occurredAt)`. `StoryEvent.now(source, type, account, name, details)` uses the time now.
  `source` is your plugin name (at most 100 characters), `type` at most 64, `details` plain words, at most 2000.
  `account` and `name` may be null for an event about the world. A blank or too long `source`, `type` or `details`
  throws an `IllegalArgumentException`.
- `io.github.mcengine.mclibs.api.account.Account(String type, UUID uuid)`: who owns the data. `Account.player(uuid)`
  is a player. A type of your own, such as `clan`, is lower-case letters, digits and `_`, starts with a letter
  and has at most 50 characters. Any other type throws an `IllegalArgumentException`.

3. Know what happens next. The queue is in memory. MCStory writes stories in batches, later, and only when its
   chronicler is on and an AI agent (the MCAgents plugin with a model and key) is ready. Until then events wait, and
   a restart loses them. True does not mean a story will exist.

## Without MCStory

`warWon` returns false. The provider is missing while `enable` is `false` in `plugins/MCStory/config.yml`, which is the default.

## Verification

1. Call `warWon` and check that it returns true.
2. Run `/story status`: the queued event count rises, or a story appears after the next batch (`/story recent`).
