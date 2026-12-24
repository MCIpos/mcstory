package io.github.mcipos.mcstory.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcipos.mcstory.api.storage.IStoryStore;
import io.github.mcipos.mcstory.common.storage.StoryStores;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Opens the backend {@code database.type} names and initializes it, retrying
 * every ten seconds until it answers, so a briefly unreachable central server
 * only delays the archive instead of leaving it half set up.
 *
 * <p><strong>Internal.</strong> Package-private, owned by
 * {@link MCStoryLifecycle}.</p>
 */
final class StoryStorage {

    /**
     * Milliseconds between initialization attempts.
     */
    private static final long RETRY_PERIOD_MILLIS = 10_000L;

    /**
     * The plugin whose configuration selects the backend.
     */
    private final JavaPlugin plugin;

    /**
     * Whether initialization has succeeded.
     */
    private volatile boolean ready;

    /**
     * Guards against overlapping attempts.
     */
    private final AtomicBoolean attemptInFlight = new AtomicBoolean();

    /**
     * The retry ticker; null once cancelled.
     */
    private volatile PlatformTask retryTask;

    /**
     * Creates the bootstrap.
     *
     * @param plugin The plugin whose configuration selects the backend.
     */
    StoryStorage(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Reports whether the store has been initialized.
     *
     * @return True once an attempt succeeded.
     */
    boolean isReady() {
        return ready;
    }

    /**
     * Creates the configured backend, not yet initialized.
     *
     * @param type The configured {@code database.type}.
     * @return The store.
     * @throws IllegalArgumentException When the type is unknown or a setting is missing.
     */
    IStoryStore open(String type) {
        return StoryStores.create(type, options(StoryStores.normalize(type)));
    }

    /**
     * Initializes the store now and keeps retrying until it succeeds.
     *
     * @param scheduler The server's scheduling.
     * @param store     The store.
     * @param type      The configured type, for log messages.
     */
    void start(PlatformScheduler scheduler, IStoryStore store, String type) {
        retryTask = scheduler.runAsyncTimer(() -> attempt(store, type), RETRY_PERIOD_MILLIS,
            RETRY_PERIOD_MILLIS);
        attempt(store, type);
    }

    /**
     * Cancels the retry ticker if it is still armed.
     */
    void cancelRetries() {
        PlatformTask task = retryTask;
        if (task != null) {
            task.cancel();
            retryTask = null;
        }
    }

    /**
     * Runs one initialization attempt, unless one is running or it already succeeded.
     *
     * @param store The store.
     * @param type  The configured type.
     */
    private void attempt(IStoryStore store, String type) {
        if (ready || !attemptInFlight.compareAndSet(false, true)) {
            return;
        }
        store.initialize().whenComplete((v, ex) -> {
            attemptInFlight.set(false);
            if (ex == null) {
                ready = true;
                cancelRetries();
                plugin.getLogger().info("Connected to " + type + " storage.");
            } else if (retryTask != null) {
                // Closing the store fails an attempt still running; that needs no warning.
                plugin.getLogger().warning("Failed to initialize the " + type + " storage: " + ex.getMessage()
                    + ". Retrying in 10 seconds...");
            }
        });
    }

    /**
     * Collects the selected backend's settings from {@code config.yml}.
     *
     * @param type The normalized type.
     * @return The settings.
     */
    private Map<String, Object> options(String type) {
        String path = switch (type) {
            case "central", "central_server" -> "central_server";
            default -> "database." + type;
        };
        ConfigurationSection section = plugin.getConfig().getConfigurationSection(path);
        Map<String, Object> options = section == null ? new HashMap<>() : new HashMap<>(section.getValues(false));
        if (type.equals("sqlite")) {
            File folder = plugin.getDataFolder();
            if (!folder.exists() && !folder.mkdirs()) {
                plugin.getLogger().warning("Could not create the data folder " + folder);
            }
            String file = options.getOrDefault("file", "mcstory.db").toString();
            options.put("file", new File(folder, file).getAbsolutePath());
        }
        return options;
    }
}
