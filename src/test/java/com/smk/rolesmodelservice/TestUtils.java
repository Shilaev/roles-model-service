package com.smk.rolesmodelservice;

import io.r2dbc.postgresql.PostgresqlConnectionConfiguration;
import io.r2dbc.postgresql.PostgresqlConnectionFactory;
import io.r2dbc.spi.ConnectionFactory;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class TestUtils {
    public static void writeDbToRegistry(PostgreSQLContainer postgres, DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> "r2dbc:postgresql://" + postgres.getHost() + ":" + postgres.getMappedPort(5432) + "/roles-model");
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
    }

    public static DatabaseClient getDatabaseClient(PostgreSQLContainer postgres) {
        PostgresqlConnectionConfiguration config = PostgresqlConnectionConfiguration.builder()
                .host(postgres.getHost())
                .port(postgres.getMappedPort(5432))
                .database("roles-model")
                .username(postgres.getUsername())
                .password(postgres.getPassword())
                .build();
        ConnectionFactory connectionFactory = new PostgresqlConnectionFactory(config);

        return DatabaseClient.create(connectionFactory);
    }

    public static void migrateDb(String path, DatabaseClient databaseClient) {
        try {
            DirectoryStream<Path> migrationFiles = Files.newDirectoryStream(
                    Paths.get(path), "*.sql"
            );

            for (Path entry : migrationFiles) {
                String sql = Files.readString(entry, StandardCharsets.UTF_8);
                databaseClient.sql(sql).then().block();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void truncateTable(DatabaseClient databaseClient, String schema, String table, Boolean isCascade) {
        String cascade = isCascade == true ? "cascade" : "";
        databaseClient.sql("truncate table " + schema + "." + table + " " + cascade).then().block();
    }

}
