---
name: add-provider-function
description: Steps for adding one function to MCStoryProvider, the whole API of MCStory, with its worker class, test, docs and user skill.
metadata:
  tags: agents/skill area/api
  updated: "2026-12-24"
---

# Add a Provider Function

`common/src/main/java/io/github/mcipos/mcstory/common/MCStoryProvider.java` is the only API of MCStory. Other plugins load it from the Bukkit services manager, and this plugin's commands, listeners and AI tools call it.

## When to Use

- Another plugin, a command, a listener or a tool needs something MCStory does not offer yet.

## Steps

1. **Put the work in its own class.** Storage goes into `api/.../storage/IStoryStore` and both stores (`common/.../storage/SqliteStoryStore`, `common/.../central/CentralStoryStore`), plus the test double in the tests if one implements it. Rules go into a class next to the provider, as `ReadLimit` does. Work that needs a server type goes behind a small interface in `common` that `bukkit` implements and the plugin passes to the provider.
2. **Add the function.** At most one guard, then one call, then return. No loop, stream, lock, logging, SQL, HTTP or scheduling. No getter for a collaborator. Example:
   ```java
   public CompletableFuture<List<Story>> recentStories(int limit) {
       return store.recentStories(ReadLimit.clamp(limit));
   }
   ```
3. **Write its Javadoc.** It is the only documentation of the function: what it does, parameters, what the future holds, when it fails, whether a game thread may call it.
4. **Test** the class that does the work, under `common/src/test/java/io/github/mcipos/mcstory/common/`. `MCStoryProviderTest` already fails on logic in the provider.
5. **Docs.** Add it to the matching `skills/mcstory-*/SKILL.md` (with its signature), or add a new `skills/mcstory-{verb}-{noun}/SKILL.md` for a new job. Update the function list in `wiki/information/accounts.md`, and add a history entry in `.agents/history/`.
6. **Verify.** `./gradlew build` with `GITHUB_ACTOR` and `GITHUB_TOKEN` set.

## Related

- [[module-boundaries|Module Boundaries]]
