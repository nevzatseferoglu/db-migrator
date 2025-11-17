package db.migrator.mock;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

//@Component
public class MockDataService {
    private static final Logger log = LoggerFactory.getLogger(MockDataService.class);
    private final DataSource inputDataSource;
    private final static String INSERT_SQL =
            "insert into public.user(name, age) values (?, ?)";

    public MockDataService(DataSource inputDataSource) {
        this.inputDataSource = inputDataSource;
    }

    @PostConstruct
    void initialize() {
        try(Connection con = inputDataSource.getConnection();
                PreparedStatement preparedStatement = con.prepareStatement(INSERT_SQL)) {
            System.out.println("Starting executing in batch!");
            for (int i = 0; i < 1_000_000; i++) {
                if (i % 10_000 == 0) {
                    System.out.println(i + " has finished!");
                }
                preparedStatement.setString(1, "user_%d".formatted(i));
                preparedStatement.setLong(2, Long.parseLong("%d".formatted(i%100)));
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
//            con.commit();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}
