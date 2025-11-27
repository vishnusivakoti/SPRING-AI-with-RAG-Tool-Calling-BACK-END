package com.example.springai_rag.config;

import javax.sql.DataSource;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

@Configuration
public class SchemaInitializerConfig {

    @Bean
    ApplicationRunner conditionalSchemaRunner(DataSource dataSource) {
        return args -> {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            boolean needsInit = false;

            try {
                Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM spring_ai_chat_memory", Integer.class);
                needsInit = (count == null || count == 0);
            }
            catch (Exception ex) {
                // Table missing or other error – assume fresh schema needed
                needsInit = true;
            }

            if (needsInit) {
                ResourceDatabasePopulator populator =
                    new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
                populator.execute(dataSource);
            }
        };
    }
}