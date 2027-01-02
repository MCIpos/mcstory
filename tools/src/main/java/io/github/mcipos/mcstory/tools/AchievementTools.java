package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * MCAchievement's AI tools as MCStory's own agent gets them: list, create and award.
 *
 * <p>MCAchievement does the work and checks its permission nodes against the caller given
 * here, not the one the agent runs as. Nobody confirms these calls and the agent reads text
 * players wrote, so the ids start with {@value #PREFIX} (an injected text cannot give out
 * the server's other achievements or their rewards), no reward or trigger is passed on,
 * and each set creates and awards at most {@value #MAX} times.</p>
 */
public final class AchievementTools {

    /** The start of every achievement id MCStory's agent creates or awards. */
    public static final String PREFIX = "story_";

    /** The most creations, and the most awards, of one batch or request. */
    static final int MAX = 3;

    static final String LIST = "achievement_list";
    static final String CREATE = "achievement_create";
    static final String AWARD = "achievement_award";

    private static final String ID = "\"id\":{\"type\":\"string\",\"description\":\"Starts with " + PREFIX
        + ", then lower-case letters, digits, underscores.\"}";

    private static final String TARGET = "\"account_type\":{\"type\":\"string\"},"
        + "\"account_uuid\":{\"type\":\"string\"}";

    private AchievementTools() {
    }

    /**
     * Borrows the tools.
     *
     * @param find     Finds a registered tool by name; empty while MCAchievement is not installed.
     * @param caller   Who the tools run for.
     * @param accounts The only accounts that may be awarded, or null for any.
     * @param open     Whether writing is still allowed.
     * @return The tools MCAchievement has registered, wrapped; none without it.
     */
    public static List<AgentTool> borrow(Function<String, Optional<AgentTool>> find, ToolCaller caller,
                                         Set<Account> accounts, BooleanSupplier open) {
        List<AgentTool> tools = new ArrayList<>();
        find.apply(LIST).ifPresent(tool -> tools.add(new Borrowed(tool, tool.getDescription(),
            tool.getParametersJsonSchema(), arguments -> tool.execute(Map.of(), caller))));
        AtomicInteger creations = new AtomicInteger(MAX);
        find.apply(CREATE).ifPresent(tool -> tools.add(new Borrowed(tool,
            "Creates an achievement. Award it with " + AWARD + ".",
            "{\"type\":\"object\",\"properties\":{" + ID
                + ",\"name\":{\"type\":\"string\"},\"description\":{\"type\":\"string\"}},\"required\":[\"id\"]}",
            arguments -> write(tool, caller, open, creations,
                only(arguments, "id", "name", "description")))));
        AtomicInteger awards = new AtomicInteger(MAX);
        String[] targets = accounts == null ? new String[] {"id", "player", "account_type", "account_uuid"}
            : new String[] {"id", "account_type", "account_uuid"};
        find.apply(AWARD).ifPresent(tool -> tools.add(new Borrowed(tool, "Awards an achievement to an account.",
            "{\"type\":\"object\",\"properties\":{" + ID + "," + TARGET
                + (accounts == null ? ",\"player\":{\"type\":\"string\",\"description\":\"Instead of the account: "
                    + "an online player's name.\"}" : "")
                + "},\"required\":[\"id\"]}",
            arguments -> accounts == null || isOneOf(accounts, arguments)
                ? write(tool, caller, open, awards, only(arguments, targets))
                : refuse("Only an account named in the events can be awarded."))));
        return tools;
    }

    private static CompletableFuture<String> write(AgentTool tool, ToolCaller caller, BooleanSupplier open,
                                                   AtomicInteger left, Map<String, Object> arguments) {
        if (!ToolArguments.text(arguments, "id").startsWith(PREFIX)) {
            return refuse("The id must start with " + PREFIX + ".");
        }
        if (!open.getAsBoolean() || left.getAndDecrement() <= 0) {
            return refuse("No more achievement changes are allowed here.");
        }
        return tool.execute(arguments, caller);
    }

    private static boolean isOneOf(Set<Account> accounts, Map<String, Object> arguments) {
        try {
            return accounts.contains(new Account(ToolArguments.text(arguments, "account_type"),
                UUID.fromString(ToolArguments.text(arguments, "account_uuid"))));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static Map<String, Object> only(Map<String, Object> arguments, String... keys) {
        Map<String, Object> kept = new LinkedHashMap<>(arguments);
        kept.keySet().retainAll(List.of(keys));
        return kept;
    }

    private static CompletableFuture<String> refuse(String reason) {
        return CompletableFuture.completedFuture("Error: " + reason);
    }

    /** MCAchievement's tool under its own name, run for the caller MCStory chose. */
    private record Borrowed(AgentTool owner, String description, String schema,
                            Function<Map<String, Object>, CompletableFuture<String>> call) implements AgentTool {

        @Override
        public String getName() {
            return owner.getName();
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getParametersJsonSchema() {
            return schema;
        }

        @Override
        public List<String> getCategories() {
            return owner.getCategories();
        }

        @Override
        public String getPermission() {
            return owner.getPermission();
        }

        @Override
        public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller ignored) {
            return call.apply(arguments);
        }
    }
}
