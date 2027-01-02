package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AchievementToolsTest {

    private static final ToolCaller STEVE = ToolCaller.player(FakePort.STEVE);

    /** What reached MCAchievement: the arguments and the caller of each call. */
    private final List<String> reached = new ArrayList<>();

    private AgentTool owner(String name) {
        return new AgentTool() {
            public String getName() {
                return name;
            }
            public String getDescription() {
                return "d";
            }
            public String getParametersJsonSchema() {
                return "{}";
            }
            public List<String> getCategories() {
                return List.of("achievement");
            }
            public String getPermission() {
                return "node." + name;
            }
            public boolean needsConfirmation() {
                return true;
            }
            public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
                reached.add(caller.accountType() + " " + new java.util.TreeMap<>(arguments));
                return CompletableFuture.completedFuture("ok");
            }
        };
    }

    private String call(List<AgentTool> tools, String name, Map<String, Object> arguments) {
        return tools.stream().filter(tool -> tool.getName().equals(name)).findFirst().orElseThrow()
            .execute(arguments, ToolCaller.SERVER).join();
    }

    @Test
    void nothingWithoutMcachievement() {
        assertTrue(AchievementTools.borrow(name -> Optional.empty(), STEVE, null, () -> true).isEmpty());
    }

    @Test
    void runsAsTheAskerWithoutRewardsOrOtherIds() {
        List<AgentTool> tools = AchievementTools.borrow(name -> Optional.of(owner(name)), STEVE, null, () -> true);

        assertTrue(tools.stream().noneMatch(AgentTool::needsConfirmation));
        assertTrue(call(tools, "achievement_create", Map.of("id", "rich")).startsWith("Error:"));
        call(tools, "achievement_create", Map.of("id", "story_a", "rewards", List.of(), "trigger", "join"));

        assertEquals(List.of("player {id=story_a}"), reached);
    }

    @Test
    void theChroniclerAwardsOnlyItsAccountsAtMostThreeTimes() {
        Set<Account> accounts = Set.of(Account.player(FakePort.STEVE));
        boolean[] open = {true};
        List<AgentTool> tools = AchievementTools.borrow(name -> Optional.of(owner(name)), ToolCaller.SERVER, accounts,
            () -> open[0]);
        Map<String, Object> mine = Map.of("id", "story_a", "account_type", "player",
            "account_uuid", FakePort.STEVE.toString());

        assertTrue(call(tools, "achievement_award", Map.of("id", "story_a", "player", "Alex")).startsWith("Error:"));
        assertTrue(call(tools, "achievement_award", Map.of("id", "story_a", "account_type", "player",
            "account_uuid", UUID.randomUUID().toString())).startsWith("Error:"));
        for (int i = 0; i < 3; i++) {
            assertEquals("ok", call(tools, "achievement_award", mine));
        }
        assertTrue(call(tools, "achievement_award", mine).startsWith("Error:"));
        open[0] = false;
        assertTrue(call(tools, "achievement_create", Map.of("id", "story_b")).startsWith("Error:"));
        assertEquals(3, reached.size());
    }
}
