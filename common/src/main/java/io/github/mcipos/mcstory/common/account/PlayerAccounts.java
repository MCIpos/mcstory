package io.github.mcipos.mcstory.common.account;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.AccountTypes;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Turns a player into the account their stories and achievements belong to.
 *
 * <p>MCIdentity is optional. Without it, a player's account is
 * {@code player} + their UUID. With it bound, it is {@code identity} + the
 * identity they have equipped. A story archive holds nothing worth refusing
 * over, so whenever the identity cannot be read (MCIdentity not ready, no
 * identity equipped, a failed lookup) the player account is used instead.</p>
 */
public interface PlayerAccounts {

    /**
     * Resolves a player's account.
     *
     * @param playerUuid The player.
     * @return A future holding the account; it never completes exceptionally.
     */
    CompletableFuture<Account> of(UUID playerUuid);

    /**
     * Names the account type players resolve to, for {@code /story status}.
     *
     * @return {@code player} or {@code identity}.
     */
    String type();

    /**
     * Players are their own accounts.
     *
     * @return The player resolver.
     */
    static PlayerAccounts players() {
        return new PlayerAccounts() {
            @Override
            public CompletableFuture<Account> of(UUID playerUuid) {
                return CompletableFuture.completedFuture(Account.player(playerUuid));
            }

            @Override
            public String type() {
                return AccountTypes.PLAYER;
            }
        };
    }

    /**
     * Players resolve to their active identity, or to themselves when it
     * cannot be read.
     *
     * @param identities The MCIdentity lookup.
     * @return The identity resolver.
     */
    static PlayerAccounts identities(IdentitySource identities) {
        Objects.requireNonNull(identities, "identities");
        return new PlayerAccounts() {
            @Override
            public CompletableFuture<Account> of(UUID playerUuid) {
                Account player = Account.player(playerUuid);
                if (!identities.isAvailable()) {
                    return CompletableFuture.completedFuture(player);
                }
                return identities.activeIdentity(playerUuid)
                    .thenApply(identity -> identity
                        .map(uuid -> new Account(AccountTypes.IDENTITY, uuid))
                        .orElse(player))
                    .exceptionally(ex -> player);
            }

            @Override
            public String type() {
                return AccountTypes.IDENTITY;
            }
        };
    }
}
