package db.migrator.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@ConfigurationProperties(prefix = "datasources.input")
public record InputDataSourceConf(String url, String username, String password) {
}
