package io.github.mcipos.mcstory.common.account;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.AccountTypes;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerAccountsTest {

    private static final UUID PLAYER = UUID.randomUUID();
    private static final UUID IDENTITY = UUID.randomUUID();

    private static IdentitySource source(boolean available, CompletableFuture<Optional<UUID>> answer) {
        return new IdentitySource() {
            @Override
            public boolean isAvailable() {
                return available;
            }

            @Override
            public CompletableFuture<Optional<UUID>> activeIdentity(UUID playerUuid) {
                return answer;
            }
        };
    }

    @Test
    void playersAreTheirOwnAccounts() {
        assertEquals(Account.player(PLAYER), PlayerAccounts.players().of(PLAYER).join());
        assertEquals(AccountTypes.PLAYER, PlayerAccounts.players().type());
    }

    @Test
    void anEquippedIdentityOwnsThePlayersStories() {
        PlayerAccounts accounts = PlayerAccounts.identities(
            source(true, CompletableFuture.completedFuture(Optional.of(IDENTITY))));
        assertEquals(new Account(AccountTypes.IDENTITY, IDENTITY), accounts.of(PLAYER).join());
        assertEquals(AccountTypes.IDENTITY, accounts.type());
    }

    @Test
    void fallsBackToThePlayerWhenNoIdentityIsEquipped() {
        PlayerAccounts accounts = PlayerAccounts.identities(
            source(true, CompletableFuture.completedFuture(Optional.empty())));
        assertEquals(Account.player(PLAYER), accounts.of(PLAYER).join());
    }

    @Test
    void fallsBackToThePlayerWhileMCIdentityIsNotReady() {
        PlayerAccounts accounts = PlayerAccounts.identities(
            source(false, CompletableFuture.completedFuture(Optional.of(IDENTITY))));
        assertEquals(Account.player(PLAYER), accounts.of(PLAYER).join());
    }

    @Test
    void fallsBackToThePlayerWhenTheLookupFails() {
        PlayerAccounts accounts = PlayerAccounts.identities(
            source(true, CompletableFuture.failedFuture(new IllegalStateException("down"))));
        assertEquals(Account.player(PLAYER), accounts.of(PLAYER).join());
    }
}
