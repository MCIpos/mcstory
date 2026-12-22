package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Story;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Updates a story already in the archive, in place. Writing: for the server,
 * operators, and holders of {@code mcipos.mcstory.agent.write}.
 *
 * <p>Every field left out keeps its value; the story keeps its id and the time
 * it was first archived. Naming a player or an account moves the story to
 * them, and {@code about_world} moves it to the world.</p>
 */
public final class UpdateStoryTool implements PluginTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_update_story";

    /**
     * The server port.
     */
    private final StoryToolPort port;

    /**
     * Creates the tool.
     *
     * @param port The server port.
     */
    public UpdateStoryTool(StoryToolPort port) {
        this.port = port;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Update a story already in the server's story archive, by the id " + RecentStoriesTool.NAME
            + " or " + GetStoryTool.NAME + " shows: rewrite its title or content, or move it to another owner. "
            + "Give only what changes; the rest is kept. Use " + RecordStoryTool.NAME + " for a new story.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{"
            + "\"story_id\":{\"type\":\"string\",\"description\":\"The id of the story to update, a UUID.\"},"
            + "\"title\":{\"type\":\"string\",\"description\":\"A new title, at most " + Story.TITLE_MAX
            + " characters. Optional.\"},"
            + "\"content\":{\"type\":\"string\",\"description\":\"The new full text of the story, at most "
            + Story.CONTENT_MAX + " characters. Optional.\"},"
            + AccountArguments.SCHEMA_PROPERTIES
            + "\"about_world\":{\"type\":\"boolean\",\"description\":\"True to make it a story about the "
            + "server or the world rather than one owner. Optional.\"},"
            + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from. Optional.\"}"
            + "},\"required\":[\"story_id\"],\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    /**
     * Gates the tool on the node its own action already requires, so a player
     * without it is never offered the tool.
     *
     * @return the node.
     */
    @Override
    public String getPermission() {
        return StoryTools.WRITE_PERMISSION;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.requireWrite(port, caller).thenCompose(denied -> {
            if (denied.isPresent()) {
                return CompletableFuture.completedFuture(denied.get());
            }
            UUID id = StoryTools.storyId(arguments).orElse(null);
            if (id == null) {
                return CompletableFuture.completedFuture("Error: 'story_id' must be a story's id.");
            }
            return port.story(id).thenCompose(found -> found
                .map(story -> withOwner(arguments, story))
                .orElseGet(() -> CompletableFuture.completedFuture(StoryTools.STORY_NOT_FOUND)));
        }).exceptionally(ex -> StoryTools.WRITE_FAILED);
    }

    /**
     * Works out who the updated story is about, then saves it.
     *
     * @param arguments The arguments.
     * @param held      The story as archived now.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> withOwner(Map<String, Object> arguments, Story held) {
        boolean namesOwner = !Arguments.text(arguments, "player").isEmpty()
            || !Arguments.text(arguments, "account_type").isEmpty()
            || !Arguments.text(arguments, "account_uuid").isEmpty();
        boolean aboutWorld = Boolean.parseBoolean(Arguments.text(arguments, "about_world"));
        if (aboutWorld && namesOwner) {
            return CompletableFuture.completedFuture(
                "Error: Give 'about_world' or an owner to move the story to, not both.");
        }
        if (aboutWorld) {
            return save(arguments, held, null);
        }
        if (!namesOwner) {
            return save(arguments, held, held.account());
        }
        return AccountArguments.resolve(port, arguments).thenCompose(target -> target.failed()
            ? CompletableFuture.completedFuture(target.error())
            : save(arguments, held, target.account()));
    }

    /**
     * Builds the updated story and saves it.
     *
     * @param arguments The arguments.
     * @param held      The story as archived now.
     * @param account   Who it is about after the update, or null for the world.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> save(Map<String, Object> arguments, Story held, Account account) {
        Story updated;
        try {
            updated = new Story(held.id(), or(Arguments.text(arguments, "title"), held.title()),
                or(Arguments.text(arguments, "content"), held.content()), account,
                or(Arguments.text(arguments, "source"), held.source()), held.createdAt());
        } catch (IllegalArgumentException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage() + ".");
        }
        return port.updateStory(updated)
            .thenApply(stored -> Boolean.TRUE.equals(stored)
                ? "Updated the story \"" + updated.title() + "\" (" + updated.id() + ")."
                : StoryTools.STORY_NOT_FOUND)
            .exceptionally(ex -> StoryTools.WRITE_FAILED);
    }

    /**
     * Picks the new value, or the held one when none was given.
     *
     * @param given The value the AI gave; empty when left out.
     * @param held  The value held now.
     * @return The value to store.
     */
    private static String or(String given, String held) {
        return given.isEmpty() ? held : given;
    }
}
