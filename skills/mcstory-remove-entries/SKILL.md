---
name: mcstory-remove-entries
description: Lets another plugin delete an MCStory story. Use it to clean up a wrong or unwanted story.
metadata:
  tags: agents/skill plugin/mcstory
  updated: "2027-01-02"
---

# Delete a Story of MCStory

This skill removes a story for good.

## When to Use

- A story is wrong or unwanted.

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

2. Call `CompletableFuture<Boolean> deleteStory(UUID id)`.

3. It answers false when there is no story under that id. The future fails when the storage fails.

The function never blocks. Its future completes on a storage thread: go back to the thread of the player before
you touch one. Your plugin decides who may do this. MCStory checks no permission on this call.

## Without MCStory

The services manager answers null.

## Verification

1. A second delete of the same story answers false.
