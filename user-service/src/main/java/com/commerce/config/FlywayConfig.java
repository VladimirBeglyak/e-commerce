package com.commerce.config;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

  @Value("${spring.datasource.hikari.schema}")
  private String schema;

  @Bean(initMethod = "migrate")
  public Flyway flyway(DataSource dataSource) {
    return Flyway.configure()
        .baselineOnMigrate(true)
        .schemas(schema)
        .locations("classpath:migration")
        .dataSource(dataSource)
        .load();
  }
}
