package db.migrator.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

@Component
public class Migrator2 {
    private final String SELECT_STATEMENT;
    private final String INSERT_STATEMENT;
    private final DataSource inputDataSource;
    private final DataSource targetDataSource;

    public Migrator2(@Value("${select-sql}") String selectStatement,
                    @Value("${insert-sql}") String insertStatement,
                    DataSource inputDataSource,
                    DataSource targetDataSource) {
        this.SELECT_STATEMENT = selectStatement;
        this.INSERT_STATEMENT = insertStatement;
        this.inputDataSource = inputDataSource;
        this.targetDataSource = targetDataSource;
    }

    @PostConstruct
    public void migrate() {
        try (Connection inputCon = inputDataSource.getConnection();
             PreparedStatement inputPs = inputCon.prepareStatement(SELECT_STATEMENT);
             Connection targetCon = targetDataSource.getConnection();
             PreparedStatement targetPs = targetCon.prepareStatement(INSERT_STATEMENT)) {

            ResultSet inputRs = inputPs.executeQuery();
            ResultSetMetaData metaData = inputRs.getMetaData();
            int columnCount = metaData.getColumnCount();

            // Create a list to store parameter setters dynamically
            List<BiConsumer<PreparedStatement, Integer>> setters = new ArrayList<>();

            // Create parameter setters based on column types
            for (int i = 1; i <= columnCount; i++) {
                final int columnIndex = i;
                int columnType = metaData.getColumnType(i);

                // Based on column type, define appropriate setter
                switch (columnType) {
                    case Types.INTEGER:
                    case Types.BIGINT:
                        setters.add((ps, idx) -> {
                            try {
                                long value = inputRs.getLong(columnIndex);
                                if (inputRs.wasNull()) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setLong(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;

                    case Types.VARCHAR:
                    case Types.CHAR:
                        setters.add((ps, idx) -> {
                            try {
                                String value = inputRs.getString(columnIndex);
                                if (value == null) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setString(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;

                    case Types.DATE:
                        setters.add((ps, idx) -> {
                            try {
                                Date value = inputRs.getDate(columnIndex);
                                if (value == null) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setDate(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;

                    case Types.DOUBLE:
                    case Types.FLOAT:
                        setters.add((ps, idx) -> {
                            try {
                                double value = inputRs.getDouble(columnIndex);
                                if (inputRs.wasNull()) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setDouble(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;

                    case Types.BOOLEAN:
                    case Types.BIT:
                        setters.add((ps, idx) -> {
                            try {
                                boolean value = inputRs.getBoolean(columnIndex);
                                if (inputRs.wasNull()) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setBoolean(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;

                    default:
                        setters.add((ps, idx) -> {
                            try {
                                Object value = inputRs.getObject(columnIndex);
                                if (value == null) {
                                    ps.setNull(idx, columnType); // Handle NULL
                                } else {
                                    ps.setObject(idx, value); // Set value
                                }
                            } catch (SQLException e) {
                                try {
                                    ps.setNull(idx, columnType); // In case of error, set NULL
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                }
                            }
                        });
                        break;
                }
            }

            // Loop through the result set and set values dynamically
            while (inputRs.next()) {
                for (int i = 0; i < setters.size(); i++) {
                    setters.get(i).accept(targetPs, i + 1);
                }
                targetPs.addBatch();
            }

            targetPs.executeBatch();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
