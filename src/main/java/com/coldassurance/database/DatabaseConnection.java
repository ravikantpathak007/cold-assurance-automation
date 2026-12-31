package com.coldassurance.database;

import com.coldassurance.config.ConfigReader;
import com.coldassurance.constants.FrameworkEnums.ConfigKey;
import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC connection factory (read-only usage enforced by {@link DatabaseUtils}).
 * Credentials and JDBC URL must be supplied via configuration / secrets — never committed.
 */
public final class DatabaseConnection implements AutoCloseable {

    private static final Logger LOG = LoggerUtil.getLogger(DatabaseConnection.class);

    private final Connection connection;

    private DatabaseConnection(Connection connection) {
        this.connection = connection;
    }

    public static DatabaseConnection open() throws SQLException {
        ConfigReader config = ConfigReader.getInstance();
        String jdbcUrl = config.getOptional("db.jdbc.url")
                .orElseThrow(() -> new IllegalStateException(
                        "db.jdbc.url / CA_DB_JDBC_URL is not configured. "
                                + "Confirm database engine and connection string with development."));
        String username = config.getOptional("db.username").orElse("");
        String password = config.getOptional(ConfigKey.DB_PASSWORD.key()).orElse("");

        Properties props = new Properties();
        if (!username.isBlank()) {
            props.setProperty("user", username);
        }
        if (!password.isBlank()) {
            props.setProperty("password", password);
        }
        // Prefer read-only session where the driver supports it.
        props.setProperty("readOnly", "true");

        LOG.info("Opening JDBC connection (readOnly hint) to configured database");
        Connection connection = DriverManager.getConnection(jdbcUrl, props);
        connection.setReadOnly(true);
        connection.setAutoCommit(true);
        return new DatabaseConnection(connection);
    }

    public Connection get() {
        return connection;
    }

    @Override
    public void close() {
        if (connection == null) {
            return;
        }
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            LOG.warn("Error closing JDBC connection: {}", ex.getMessage());
        }
    }
}
