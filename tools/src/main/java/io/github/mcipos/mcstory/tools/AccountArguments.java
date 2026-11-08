package io.github.mcipos.mcstory.tools;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.AccountTypes;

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
     * The JSON schema properties for the three arguments, without braces.
     */
    static final String SCHEMA_PROPERTIES =
        "\"player\":{\"type\":\"string\",\"description\":\"A player it is about: exact name or UUID. "
            + "Use this or account_type with account_uuid.\"},"
            + "\"account_type\":{\"type\":\"string\",\"description\":\"Another kind of owner, such as "
            + AccountTypes.CLAN + ": lower-case snake_case. Give it with account_uuid.\"},"
            + "\"account_uuid\":{\"type\":\"string\",\"description\":\"That owner's UUID. Give it with "
            + "account_type.\"},";

    private AccountArguments() {
    }

    /**
     * Resolves the account the arguments name.
     *
     * @param port      The server port, which maps a player to their account.
     * @param arguments The tool arguments.
     * @return A future holding the account, no account when none was named, or an error.
     */
    static CompletableFuture<Target> resolve(StoryToolPort port, Map<String, Object> arguments) {
        String player = Arguments.text(arguments, "player");
        String type = Arguments.text(arguments, "account_type");
        String uuid = Arguments.text(arguments, "account_uuid");
        if (!type.isEmpty() || !uuid.isEmpty()) {
            if (!player.isEmpty()) {
                return done(Target.error("Give either 'player' or 'account_type' with 'account_uuid', not both."));
            }
            return done(explicit(type, uuid));
        }
        if (player.isEmpty()) {
            return done(Target.none());
        }
        return port.resolvePlayer(player).thenCompose(found -> found.isEmpty()
            ? done(Target.error("No player matches '" + player + "'."))
            : port.playerAccount(found.get()).thenApply(account -> account
                .map(Target::of)
                .orElseGet(() -> Target.error("'" + player + "' has no account to record against right now."))));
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
