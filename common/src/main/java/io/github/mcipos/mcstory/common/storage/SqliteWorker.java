package io.github.mcipos.mcstory.common.storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The one thread and the one connection the SQLite store runs on.
 *
 * <p>SQLite never sees two writers, and no caller blocks: every piece of work
 * is queued on a single daemon thread, which opens the connection on first
 * use and reopens it if it was closed.</p>
 */
final class SqliteWorker {

    /**
     * The longest {@link #close()} waits for queued work.
     */
    private static final int CLOSE_TIMEOUT_SECONDS = 5;

    /**
     * Logger for a failed close.
     */
    private static final Logger LOGGER = Logger.getLogger(SqliteWorker.class.getName());

    /** SQLite checks the shared accounts foreign keys only on connections that ask. */
    private static final Properties FOREIGN_KEYS = new Properties();

    static {
        FOREIGN_KEYS.setProperty("foreign_keys", "true");
    }

    /**
     * The JDBC URL of the database file.
     */
    private final String url;

    /**
     * The thread every piece of work runs on.
     */
    private final ExecutorService thread = Executors.newSingleThreadExecutor(
        Thread.ofPlatform().daemon().name("MCStory-SQLite").factory());

    /**
     * The open connection; touched only on {@link #thread}.
     */
    private Connection connection;

    /**
     * Creates the worker.
     *
     * @param file The absolute path of the database file.
     */
    SqliteWorker(String file) {
        this.url = "jdbc:sqlite:" + file;
    }

    /**
     * Runs work on the thread with the connection, opening it on first use.
     *
     * @param work The work.
     * @param <T>  The result type.
     * @return A future holding the result, failed when the work threw or the
     *         worker is shut down.
     */
    <T> CompletableFuture<T> run(SqlWork<T> work) {
        try {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    if (connection == null || connection.isClosed()) {
                        connection = DriverManager.getConnection(url, FOREIGN_KEYS);
                    }
                    return work.apply(connection);
                } catch (SQLException e) {
                    throw new CompletionException(e);
                }
            }, thread);
        } catch (RejectedExecutionException e) {
            return CompletableFuture.failedFuture(new IllegalStateException("The SQLite store is shut down", e));
        }
    }

    /**
     * Closes the connection after the queued work, waiting a few seconds for it,
     * and stops the thread.
     */
    void close() {
        if (thread.isShutdown()) {
            return;
        }
        thread.execute(() -> {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.FINE, "Closing the SQLite connection failed", e);
            }
            connection = null;
        });
        thread.shutdown();
        try {
            if (!thread.awaitTermination(CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                thread.shutdownNow();
            }
        } catch (InterruptedException e) {
            thread.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
