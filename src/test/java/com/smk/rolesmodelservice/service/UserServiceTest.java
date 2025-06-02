package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.TestUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@DisplayName("NamespaceService")
@Execution(ExecutionMode.CONCURRENT)
public class UserServiceTest {

    //region setup
    //Это postgresql тестконтейнер, нужен для тестов в приближенной к реальности среде
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:11-alpine")
            .withDatabaseName("roles-model")
            .withUsername("roles-model")
            .withPassword("roles-model");

    // Динамическая регистрация properties тестконтейнера, чтобы приложение обращалось к нему
    @DynamicPropertySource
    static void writeProperties(DynamicPropertyRegistry registry) {
        TestUtils.writeDbToRegistry(postgres, registry);
    }

    // Нужна для параллельной работы с базой данных без использования flyway
    private static DatabaseClient dbClient;

    // Перед тестами запускается тестконтейнер и проводится миграция базы в него
    @BeforeAll
    static void setUp() {
        postgres.start();

        dbClient = TestUtils.getDatabaseClient(postgres);
        TestUtils.migrateDb("./docker/db/flyway-migration", dbClient);
    }

    // Перед каждым тестом очищаю указанные таблицы,
    // чтобы каждый тест выполнялся на очищенной от данных базе
    @BeforeEach
    void setUpDatabase() {
        TestUtils.truncateTable(dbClient, "roles_model", "users", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "privileges_entities", true);
    }

    // После тестов останавилвается тестконтейнер
    @AfterAll
    static void tearDown() {
        postgres.stop();
    }
    //endregion setup

}
