package io.github.mcipos.mcstory.common.storage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Builds the worker threads storage runs on: daemon threads with readable
 * names, so a stuck shutdown never holds the server open.
 */
public final class DaemonExecutors {

    /**
     * Prevents instantiation: this class holds static factories only.
     */
    private DaemonExecutors() {
    }

    /**
     * Creates a single-threaded executor.
     *
     * @param name The thread name prefix.
     * @return The executor.
     */
    public static ExecutorService single(String name) {
        AtomicInteger count = new AtomicInteger();
        return Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, name + "-" + count.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Stops an executor, waiting briefly for queued work.
     *
     * @param executor The executor.
     */
    public static void stop(ExecutorService executor) {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
