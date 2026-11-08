package io.github.mcipos.mcstory.common.storage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Work that needs the SQLite connection.
 *
 * @param <T> The result type.
 */
@FunctionalInterface
interface SqlWork<T> {

    /**
     * Runs the work.
     *
     * @param connection The open connection.
     * @return The result.
     * @throws SQLException When a query fails.
     */
    T apply(Connection connection) throws SQLException;
}
