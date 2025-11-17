package db.migrator.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DataSourceConfig {

    private static HikariDataSource createDataSource(Map<String, Object> cfg) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl((String) cfg.get("url"));
        config.setUsername((String) cfg.get("username"));
        config.setPassword((String) cfg.get("password"));
        return new HikariDataSource(config);
    }

    @Bean
    public HikariDataSource inputDataSource(InputDataSourceConf inputDataSourceConf) {
        return createDataSource(Map.of(
                "url", inputDataSourceConf.url(),
                "username", inputDataSourceConf.username(),
                "password", inputDataSourceConf.password()
        ));
    }

    @Bean
    public HikariDataSource targetDataSource(TargetDataSourceConf targetDataSourceConf) {
        return createDataSource(Map.of(
                "url", targetDataSourceConf.url(),
                "username", targetDataSourceConf.username(),
                "password", targetDataSourceConf.password()
        ));
    }

}
