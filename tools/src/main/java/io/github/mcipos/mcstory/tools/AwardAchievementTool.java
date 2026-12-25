package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;
import io.github.mcipos.mcstory.api.model.Achievement;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Awards a player an achievement the AI judged earned. A player holds each
 * achievement once. Writing: for the server, operators, and holders of
 * {@code mcipos.mcstory.agent.write}.
 */
public final class AwardAchievementTool extends StoryTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "mcstory_award_achievement";

    private static final String DESCRIPTION =
        "Award an achievement for a remarkable deed, to a player (exact name or UUID) or to another "
        + "owner such as a clan (account_type and account_uuid). Each holds an achievement once, so "
        + "awarding one already held changes nothing. The key defaults to the title in snake_case.";

    private static final String SCHEMA =
        "{\"type\":\"object\",\"properties\":{"
        + AccountArguments.SCHEMA_PROPERTIES
        + "\"title\":{\"type\":\"string\",\"description\":\"The achievement's title.\"},"
        + "\"description\":{\"type\":\"string\",\"description\":\"What it was earned for.\"},"
        + "\"key\":{\"type\":\"string\",\"description\":\"A stable lower-case snake_case id, such as "
        + "first_nether_trip. Optional.\"},"
        + "\"source\":{\"type\":\"string\",\"description\":\"Where the events came from. Optional.\"}"
        + "},\"required\":[\"title\",\"description\"],\"additionalProperties\":false}";

    /**
     * Creates the tool for every agent: a person confirms each call.
     *
     * @param port The server port.
     */
    public AwardAchievementTool(StoryToolPort port) {
        this(port, true);
    }

    /**
     * Creates the tool.
     *
     * @param port         The server port.
     * @param confirmation Whether a person has to confirm each call; false only for MCStory's own agent.
     */
    AwardAchievementTool(StoryToolPort port, boolean confirmation) {
        super(port, NAME, StoryTools.WRITE_PERMISSION, DESCRIPTION, SCHEMA, confirmation);
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return StoryTools.ifMayWrite(port, caller, () -> {
            return AccountArguments.resolve(port, arguments).thenCompose(target -> {
                if (target.failed()) {
                    return CompletableFuture.completedFuture(target.error());
                }
                if (target.account() == null) {
                    return CompletableFuture.completedFuture(
                        "Error: Name the 'player', or the 'account_type' and 'account_uuid'.");
                }
                return award(arguments, target.account());
            });
        });
    }

    /**
     * Builds and awards the achievement.
     *
     * @param arguments The arguments.
     * @param account   The account.
     * @return A future holding the answer.
     */
    private CompletableFuture<String> award(Map<String, Object> arguments, Account account) {
        String title = ToolArguments.text(arguments, "title");
        String key = ToolArguments.text(arguments, "key");
        String source = ToolArguments.text(arguments, "source");
        Achievement achievement;
        try {
            achievement = new Achievement(account, Achievement.toKey(key.isEmpty() ? title : key), title,
                ToolArguments.text(arguments, "description"), source.isEmpty() ? StoryTools.DEFAULT_SOURCE : source,
                Instant.now());
        } catch (IllegalArgumentException | NullPointerException e) {
            return CompletableFuture.completedFuture("Error: " + e.getMessage() + ".");
        }
        return port.award(achievement)
            .thenApply(result -> result.awarded()
                ? "Awarded \"" + achievement.title() + "\" (" + achievement.key() + ") to " + account + "."
                : account + " already holds \"" + result.achievement().title() + "\" (" + achievement.key()
                    + "); nothing changed.")
            .exceptionally(AwardAchievementTool::failure);
    }

    private static String failure(Throwable ex) {
        Throwable cause = ex instanceof CompletionException && ex.getCause() != null ? ex.getCause() : ex;
        return cause instanceof AwardRefusedException ? "Error: " + cause.getMessage() : StoryTools.WRITE_FAILED;
    }
}
