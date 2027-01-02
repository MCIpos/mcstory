---
name: mcstory-remove-entries
description: Lets another plugin delete an MCStory story or achievement, or rename an achievement. Use it to clean up a wrong or unwanted entry.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2027-01-02"
---

# Delete and Rename Entries of MCStory

This skill removes a story or an achievement for good, or renames an achievement for everyone who holds it.

## When to Use

- An entry is wrong or unwanted.

Not to change the text of a story: use `updateStory`.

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
        url = 'https://maven.pkg.github.com/MCEngine/mclibs'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
}

dependencies {
    compileOnly 'io.github.mcipos:mcstory-api:0.16.0'
    compileOnly 'io.github.mcipos:mcstory-common:0.16.0'
    compileOnly 'io.github.mcengine:mclibs-api:0.9.0'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Take `MCStoryProvider` from the services manager:

```java
MCStoryProvider mcstory = Bukkit.getServicesManager().load(MCStoryProvider.class);
```

2. Call one of:

- `CompletableFuture<Boolean> deleteStory(UUID id)`
- `CompletableFuture<Boolean> deleteAchievement(String key)`: removes it from every holder.
- `CompletableFuture<Boolean> retitleAchievement(String key, String title, String description)`: a null description
  keeps the old one. Keep the title at most 200 characters and the description at most 2000.

3. Each answers false when there is nothing under that id or key. The future fails when the storage fails.

These functions never block. Their futures complete on a storage thread: go back to the thread of the player before
you touch one. Your plugin decides who may do this. MCStory checks no permission on these calls.

## Without MCStory

The services manager answers null.

## Verification

1. A second delete of the same entry answers false.
2. `/story achievements` shows the new title after a rename.
