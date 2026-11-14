package io.github.mcipos.mcstory.common.account;

import io.github.mcipos.mcstory.api.model.Account;
import io.github.mcipos.mcstory.api.model.AccountTypes;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerAccountsTest {

    private static final UUID PLAYER = UUID.randomUUID();

    @Test
    void playersAreTheirOwnAccounts() {
        assertEquals(Account.player(PLAYER), PlayerAccounts.players().of(PLAYER).join());
        assertEquals(AccountTypes.PLAYER, PlayerAccounts.players().type());
    }
}
