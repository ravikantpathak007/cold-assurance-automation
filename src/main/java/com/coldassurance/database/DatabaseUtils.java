package com.coldassurance.database;

import com.coldassurance.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Read-only JDBC helpers. Mutating SQL is rejected.
 */
public final class DatabaseUtils {

    private static final Logger LOG = LoggerUtil.getLogger(DatabaseUtils.class);

    private DatabaseUtils() {
    }

    public static List<Map<String, Object>> query(
            DatabaseConnection connection,
            String sql,
            Object... params) throws SQLException {
        assertReadOnlySql(sql);
        LOG.debug("Executing read-only SQL");
        try (PreparedStatement statement = connection.get().prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapResultSet(resultSet);
            }
        }
    }

    public static <T> List<T> query(
            DatabaseConnection connection,
            String sql,
            Function<ResultSet, T> mapper,
            Object... params) throws SQLException {
        assertReadOnlySql(sql);
        List<T> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.get().prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(mapper.apply(resultSet));
                }
            }
        }
        return rows;
    }

    public static void assertReadOnlySql(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL must not be blank");
        }
        String normalised = sql.trim().toLowerCase(Locale.ROOT);
        if (!(normalised.startsWith("select") || normalised.startsWith("with"))) {
            throw new UnsupportedOperationException(
                    "Only SELECT/WITH queries are permitted. Refusing: " + sql);
        }
        String[] forbidden = {" insert ", " update ", " delete ", " drop ", " truncate ",
                " alter ", " create ", " grant ", " revoke ", " merge "};
        String padded = " " + normalised.replaceAll("\\s+", " ") + " ";
        for (String token : forbidden) {
            if (padded.contains(token)) {
                throw new UnsupportedOperationException(
                        "Mutating/DDL keyword rejected in SQL: " + token.trim());
            }
        }
    }

    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }

    private static List<Map<String, Object>> mapResultSet(ResultSet resultSet) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        ResultSetMetaData meta = resultSet.getMetaData();
        int columns = meta.getColumnCount();
        while (resultSet.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columns; i++) {
                row.put(meta.getColumnLabel(i), resultSet.getObject(i));
            }
            rows.add(row);
        }
        return rows;
    }
}
