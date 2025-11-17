package db.migrator.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.function.BiConsumer;

//@Component
public class Migrator {
    private final String SELECT_STATEMENT;
    private final String INSERT_STATEMENT;
    private final DataSource inputDataSource;
    private final DataSource targetDataSource;

    public Migrator(@Value("${select-sql}") String selectStatement,
                    @Value("${insert-sql}") String insertStatement,
                    DataSource inputDataSource,
                    DataSource targetDataSource) {
        this.SELECT_STATEMENT = selectStatement;
        this.INSERT_STATEMENT = insertStatement;
        this.inputDataSource = inputDataSource;
        this.targetDataSource = targetDataSource;
    }

    @PostConstruct
    int migrate() {
        try (Connection inputCon = inputDataSource.getConnection();
             PreparedStatement inputPs = inputCon.prepareStatement(SELECT_STATEMENT);
             Connection targetCon = targetDataSource.getConnection();
             PreparedStatement targetPs = targetCon.prepareStatement(INSERT_STATEMENT)) {

            ResultSet inputRs = inputPs.executeQuery();
            while (inputRs.next()) {
                long id = inputRs.getLong(1);
                String name = inputRs.getString(2);
                long age = inputRs.getLong(3);
                targetPs.setLong(1, id);
                targetPs.setString(2, name);
                targetPs.setLong(3, age);
                targetPs.addBatch();
            }
            targetPs.executeBatch();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return 0;
    }

}
