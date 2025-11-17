package db.migrator.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@ConfigurationProperties(prefix = "datasources.target")
public record TargetDataSourceConf(String url, String username, String password) { }
