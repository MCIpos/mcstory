package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.agent.ToolArguments;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Reads which account a write tool is about.
 *
 * <p>The AI names it one of two ways: {@code player} (an exact name or a UUID),
 * which resolves to that player's account the way the server keys players, or
 * {@code account_type} plus {@code account_uuid} for any other owner, such as a
 * clan. Naming both ways at once is an error.</p>
 */
final class AccountArguments {

    /**
     * The example of another account type the schema gives.
     */
    private static final String CLAN = "clan";

    /**
     * The JSON schema properties for the three arguments, without braces.
     */
    static final String SCHEMA_PROPERTIES =
        "\"player\":{\"type\":\"string\",\"description\":\"A player it is about: exact name or UUID. "
            + "Use this or account_type with account_uuid.\"},"
            + "\"account_type\":{\"type\":\"string\",\"description\":\"Another kind of owner, such as "
            + CLAN + ": lower-case snake_case. Give it with account_uuid.\"},"
            + "\"account_uuid\":{\"type\":\"string\",\"description\":\"That owner's UUID. Give it with "
            + "account_type.\"},";

    private AccountArguments() {
    }

    /**
     * Resolves the account the arguments name.
     *
     * @param port      The server port, which finds a player by name.
     * @param arguments The tool arguments.
     * @return A future holding the account, no account when none was named, or an error.
     */
    static CompletableFuture<Target> resolve(StoryToolPort port, Map<String, Object> arguments) {
        String player = ToolArguments.text(arguments, "player");
        String type = ToolArguments.text(arguments, "account_type");
        String uuid = ToolArguments.text(arguments, "account_uuid");
        if (!type.isEmpty() || !uuid.isEmpty()) {
            if (!player.isEmpty()) {
                return done(Target.error("Give either 'player' or 'account_type' with 'account_uuid', not both."));
            }
            return done(explicit(type, uuid));
        }
        if (player.isEmpty()) {
            return done(Target.none());
        }
        return port.resolvePlayer(player).thenApply(found -> found
            .map(id -> Target.of(Account.player(id)))
            .orElseGet(() -> Target.error("No player matches '" + player + "'.")));
    }

    /**
     * Reads an account named by type and UUID.
     *
     * @param type The type.
     * @param uuid The UUID.
     * @return The target.
     */
    private static Target explicit(String type, String uuid) {
        if (type.isEmpty() || uuid.isEmpty()) {
            return Target.error("'account_type' and 'account_uuid' go together.");
        }
        try {
            return Target.of(new Account(type, UUID.fromString(uuid)));
        } catch (IllegalArgumentException e) {
            return Target.error("Not an account: " + e.getMessage() + ".");
        }
    }

    private static CompletableFuture<Target> done(Target target) {
        return CompletableFuture.completedFuture(target);
    }

    /**
     * What the arguments named: an account, no account, or an error to answer with.
     *
     * @param account The account, or null.
     * @param error   The error text, or null.
     */
    record Target(Account account, String error) {

        static Target of(Account account) {
            return new Target(account, null);
        }

        static Target none() {
            return new Target(null, null);
        }

        static Target error(String error) {
            return new Target(null, "Error: " + error);
        }

        boolean failed() {
            return error != null;
        }
    }
}
