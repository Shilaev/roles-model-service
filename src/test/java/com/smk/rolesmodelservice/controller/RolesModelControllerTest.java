package com.smk.rolesmodelservice.controller;

import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.dto.FirstInitializationDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.repository.roles_model.NamespaceRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("RolesModelController")
public class RolesModelControllerTest {

    //region ========================= Testcontainer setup =========================

    /**
     * Это PostgreSQL тестконтейнер, который используется для тестов в приближенной к реальности среде.
     * Он позволяет запускать тесты с использованием реальной базы данных PostgreSQL.
     */
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:11-alpine")
            .withDatabaseName("roles-model")
            .withUsername("roles-model")
            .withPassword("roles-model");

    /**
     * Динамическая регистрация свойств тестконтейнера, чтобы приложение могло обращаться к нему.
     * Этот метод вызывается перед запуском тестов и настраивает параметры подключения к базе данных.
     */
    @DynamicPropertySource
    static void writeProperties(DynamicPropertyRegistry registry) {
        TestUtils.writeDbToRegistry(postgres, registry);
    }

    /**
     * Клиент базы данных, используемый для выполнения операций с базой данных.
     * Нужен для параллельной работы с базой данных без использования Flyway.
     */
    private static DatabaseClient dbClient;

    /**
     * Метод, который запускается перед выполнением всех тестов.
     * Здесь происходит запуск тестконтейнера и миграция базы данных в него.
     */
    @BeforeAll
    static void setUp() {
        postgres.start(); // Запуск тестконтейнера

        dbClient = TestUtils.getDatabaseClient(postgres); // Получение клиента базы данных
        TestUtils.migrateDb("./docker/db/flyway-migration", dbClient); // Миграция базы данных
    }

    /**
     * Метод, который выполняется перед каждым тестом.
     * Здесь очищаются указанные таблицы, чтобы каждый тест выполнялся на очищенной от данных базе.
     */
    @BeforeEach
    void setUpDatabase() {
        TestUtils.truncateTable(dbClient, "roles_model", "flags", true);
        TestUtils.truncateTable(dbClient, "roles_model", "situation_data", true);
        TestUtils.truncateTable(dbClient, "roles_model", "library_data", true);
        TestUtils.truncateTable(dbClient, "roles_model", "nodes", true);
        TestUtils.truncateTable(dbClient, "roles_model", "privileges", true);
        TestUtils.truncateTable(dbClient, "roles_model", "namespaces", true);
        TestUtils.truncateTable(dbClient, "roles_model", "users", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "privileges_entities", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "flags_entities", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "situation_data_entities", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "library_data_entities", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "namespaces_entities", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "nodes_entities", true);
        FirstInitializationDto firstInitializationDto = new FirstInitializationDto("admin", "admin");
        jwt = webClient.post()
                .uri("roles-model/auth/first-initialization")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(firstInitializationDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class)
                .getResponseBody()
                .blockFirst();
    }

    /**
     * Метод, который запускается после выполнения всех тестов.
     * Здесь происходит остановка тестконтейнера.
     */
    @AfterAll
    static void tearDown() {
        postgres.stop(); // Остановка тестконтейнера
    }

    //endregion setup


    @Autowired private NamespaceRepository namespaceRepository;
    @Autowired private WebTestClient webClient;
    private String jwt = "";

    @DisplayName("POST /roles-model/create/namespace - успешно создаёт namespace")
    @Test void rolesModelCreateNamespaceTest() {
        CreateNamespaceDto createNamespaceDto = new CreateNamespaceDto("title", "description");

        ReadNamespaceDto actualResponse = webClient.post()
                .uri("roles-model/create/namespace")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(createNamespaceDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadNamespaceDto.class)
                .getResponseBody()
                .blockFirst();

        // Проверяем поля с сущностью которая вернулась и сущность в базе
        assertThat(actualResponse).usingRecursiveComparison()
                .isEqualTo(namespaceRepository.readNamespaceById(actualResponse.id()).block());
    }
}
