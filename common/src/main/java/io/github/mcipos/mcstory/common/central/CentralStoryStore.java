package io.github.mcipos.mcstory.common.central;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;
import io.github.mcipos.mcstory.api.storage.IStoryStore;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central server implementation of {@link IStoryStore}.
 *
 * <p>Instead of opening a database, every operation is a JSON call to
 * {@code /api/mcstory} on the MCEngine central server, which keeps one archive
 * for the whole network. One pooled {@link CentralHttpClient} serves every
 * call, and every call stays asynchronous on the client's executor, so the
 * game thread is never blocked.</p>
 *
 * <p>Failure semantics match the local store: reads resolve to an empty list,
 * after logging; {@link #initialize()}, {@link #saveStory}, {@link #updateStory}
 * and {@link #award} complete exceptionally so the caller can react. A story
 * whose id the server already holds answers false rather than failing, and so
 * does an update of a story it does not hold ({@code 404}, which is also what a
 * server older than server-expressjs 0.5.0 answers).</p>
 */
public final class CentralStoryStore implements IStoryStore {

    /**
     * The path prefix every MCStory endpoint shares.
     */
    static final String PREFIX = "/api/mcstory";

    /**
     * The path prefix of every account-scoped endpoint, including its trailing slash.
     */
    private static final String ACCOUNTS = PREFIX + "/accounts/";

    /**
     * The transport.
     */
    private final CentralHttpClient http;

    /**
     * Creates a client for the given central server.
     *
     * @param baseUrl        The base URL of the central server, e.g. {@code https://server.com}.
     * @param token          The bearer token matching the server's {@code SERVER_API_TOKEN}.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public CentralStoryStore(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralHttpClient(baseUrl, token, timeoutSeconds);
    }

    @Override
    public CompletableFuture<Void> initialize() {
        return http.checkHealth();
    }

    @Override
    public CompletableFuture<Boolean> saveStory(Story story) {
        return http.send("POST", PREFIX + "/stories", CentralJson.storyBody(story)).thenApply(response -> {
            if (response.statusCode() == 201) {
                return true;
            }
            if (response.statusCode() == 409) {
                return false;
            }
            throw new IllegalStateException("Failed to archive the story on the central server: status "
                + response.statusCode());
        });
    }

    @Override
    public CompletableFuture<Optional<Story>> story(UUID id) {
        return http.read(PREFIX + "/stories/" + id, Optional.empty(),
            json -> Optional.of(CentralJson.story(json.getAsJsonObject().getAsJsonObject("story"))));
    }

    @Override
    public CompletableFuture<Boolean> updateStory(Story story) {
        return http.send("PUT", PREFIX + "/stories/" + story.id(), CentralJson.storyEditBody(story))
            .thenApply(response -> {
                if (response.statusCode() == 200) {
                    return true;
                }
                if (response.statusCode() == 404) {
                    return false;
                }
                throw new IllegalStateException("Failed to update the story on the central server: status "
                    + response.statusCode());
            });
    }

    @Override
    public CompletableFuture<List<Story>> recentStories(int limit) {
        return http.read(PREFIX + "/stories?limit=" + Math.max(1, limit), List.of(), CentralJson::stories);
    }

    @Override
    public CompletableFuture<List<Story>> accountStories(Account account, int limit) {
        return http.read(path(account) + "/stories?limit=" + Math.max(1, limit), List.of(),
            CentralJson::stories);
    }

    @Override
    public CompletableFuture<AwardResult> award(Achievement achievement) {
        String path = path(achievement.account()) + "/achievements/" + achievement.key();
        return http.send("PUT", path, CentralJson.achievementBody(achievement)).thenApply(response -> {
            int status = response.statusCode();
            if (status != 200 && status != 201) {
                throw new IllegalStateException("Failed to award the achievement on the central server: status "
                    + status);
            }
            JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
            return new AwardResult(body.get("awarded").getAsBoolean(),
                CentralJson.achievement(body.getAsJsonObject("achievement")));
        });
    }

    @Override
    public CompletableFuture<List<Achievement>> achievements(Account account) {
        return http.read(path(account) + "/achievements", List.of(), CentralJson::achievements);
    }

    /**
     * Builds an account's path. The type and UUID are both checked on
     * construction to be URL-safe, so neither needs escaping.
     *
     * @param account The account.
     * @return {@code /api/mcstory/accounts/{type}/{uuid}}.
     */
    private static String path(Account account) {
        return ACCOUNTS + account.type() + "/" + account.uuid();
    }

    @Override
    public boolean isRemote() {
        return true;
    }

    @Override
    public void shutdown() {
        http.close();
    }
}
