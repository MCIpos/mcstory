package io.github.mcipos.mcstory.common.central;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The transport MCStory uses to talk to the MCEngine central REST server.
 *
 * <p>Owns one pooled {@link HttpClient}, the base URL, the bearer token and the
 * request timeout, and exposes the two call shapes MCStory needs:
 * {@link #send raw requests} and {@link #read reads with a neutral fallback}.
 * It is the transport the MCIdentity family uses, so the authentication
 * header, the no-redirect rule and the failure semantics match every other
 * plugin's central client; {@link CentralStoryStore} builds on it. The
 * fire-and-log {@code write} and the {@code pingHealth} probe MCIdentity's copy
 * carries are left out, since nothing in MCStory calls them.</p>
 *
 * <p>Failure semantics: reads resolve to their fallback on 404, any other
 * non-2xx status or a transport failure. {@link #send} and
 * {@link #checkHealth()} surface failures to the caller.</p>
 */
public class CentralHttpClient {

    /**
     * Logger for transport and protocol failures.
     */
    private static final Logger LOGGER = Logger.getLogger(CentralHttpClient.class.getName());

    /**
     * JSON codec configured to keep explicit nulls, which the API uses to
     * clear sessions and optional fields.
     */
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    /**
     * Shared HTTP client holding the connection pool for all requests.
     */
    private final HttpClient client;

    /**
     * Base URI of the central server, without a trailing slash.
     */
    private final URI baseUri;

    /**
     * Value of the Authorization header sent with every request.
     */
    private final String authHeader;

    /**
     * Per-request timeout.
     */
    private final Duration timeout;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token The bearer token matching the server's read-write credential.
     * @param timeoutSeconds The connect and request timeout in seconds.
     */
    public CentralHttpClient(String baseUrl, String token, int timeoutSeconds) {
        this.baseUri = URI.create(baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl);
        this.authHeader = "Bearer " + token;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        // Redirects are never followed so the bearer token can only ever be
        // sent to the configured host.
        this.client = HttpClient.newBuilder()
            .connectTimeout(this.timeout)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    }

    /**
     * Sends one authenticated JSON request to the central server.
     * @param method The HTTP method.
     * @param path The API path relative to the base URL.
     * @param body The JSON body, or null for bodiless requests.
     * @return A future with the raw HTTP response.
     */
    public CompletableFuture<HttpResponse<String>> send(String method, String path, JsonObject body) {
        HttpRequest.BodyPublisher publisher = body == null
            ? HttpRequest.BodyPublishers.noBody()
            : HttpRequest.BodyPublishers.ofString(GSON.toJson(body));
        HttpRequest request = HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + path))
            .timeout(timeout)
            .header("Authorization", authHeader)
            .header("Content-Type", "application/json")
            .method(method, publisher)
            .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Runs a read call and parses the JSON payload, resolving to the given
     * fallback on 404, any other non-2xx status, or a transport failure.
     * @param path The API path.
     * @param fallback The neutral value used when the read fails.
     * @param parser Converts the response JSON into the result.
     * @param <T> The result type.
     * @return A future with the parsed result or the fallback.
     */
    @SuppressWarnings("unchecked")
    public <T> CompletableFuture<T> read(String path, Object fallback, Function<JsonElement, T> parser) {
        return send("GET", path, null)
            .thenApply(response -> {
                if (response.statusCode() == 200) {
                    return parser.apply(JsonParser.parseString(response.body()));
                }
                if (response.statusCode() != 404) {
                    LOGGER.warning(() -> "GET " + path + " failed with status " + response.statusCode());
                }
                return (T) fallback;
            })
            .exceptionally(ex -> {
                LOGGER.log(Level.WARNING, ex, () -> "GET " + path + " failed");
                return (T) fallback;
            });
    }

    /**
     * Checks the unversioned liveness probe. The returned future completes
     * exceptionally on any status other than 200 or on a transport failure.
     * @return A future that completes normally when the server is healthy.
     */
    public CompletableFuture<Void> checkHealth() {
        return client.sendAsync(healthRequest(), HttpResponse.BodyHandlers.ofString())
            .thenAccept(response -> {
                if (response.statusCode() != 200) {
                    throw new IllegalStateException("Central server health check failed with status " + response.statusCode());
                }
            });
    }

    /**
     * Releases the connection pool.
     */
    public void close() {
        client.close();
    }

    /**
     * Builds the liveness probe request.
     * @return The unauthenticated GET request for {@code /health}.
     */
    private HttpRequest healthRequest() {
        return HttpRequest.newBuilder(baseUri.resolve(baseUri.getPath() + "/health"))
            .timeout(timeout)
            .GET()
            .build();
    }
}
