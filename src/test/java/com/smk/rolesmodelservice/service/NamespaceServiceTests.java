package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.dto.namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.repository.NamespaceRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("NamespaceService")
@Execution(ExecutionMode.CONCURRENT)
public class NamespaceServiceTests {
    //region setup
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:11-alpine")
            .withDatabaseName("roles-model")
            .withUsername("roles-model")
            .withPassword("roles-model");

    @DynamicPropertySource
    static void writeProperties(DynamicPropertyRegistry registry) {
        TestUtils.writeDbToRegistry(postgres, registry);
    }

    private static DatabaseClient dbClient;

    @BeforeAll
    static void setUp() {
        postgres.start();

        dbClient = TestUtils.getDatabaseClient(postgres);
        TestUtils.migrateDb("./docker/db/flyway-migration", dbClient);
    }

    @BeforeEach
    void setUpDatabase() {
        TestUtils.truncateTable(dbClient, "roles_model", "namespaces");
    }

    @AfterAll
    static void tearDown() {
        postgres.stop();
    }
    //endregion setup

    @Autowired NamespaceRepository namespaceRepository;
    @Autowired NamespaceService namespaceService;

    @DisplayName("saveNamespace() [correct request]")
    @Test void shouldSaveAndRetrieveNamespacesCorrectly() {
        // Arrange
        var namespaceOne = new CreateNamespaceDto("test", "description");
        var namespaceTwo = new CreateNamespaceDto("test2", "description");
        var size = 2;

        // Act
        namespaceService.saveNamespace(namespaceOne).block();
        namespaceService.saveNamespace(namespaceTwo).block();

        // Assert
        Flux<Namespace> allNs = namespaceRepository.findAll();
        StepVerifier.create(allNs.collectList())
                .assertNext(namespaces -> {
                    assertThat(namespaces.size()).isEqualTo(size);
                    assertThat(namespaces).containsExactlyInAnyOrder(
                            new Namespace(namespaces.get(0).getId(), namespaceOne.title(), namespaceOne.description()),
                            new Namespace(namespaces.get(1).getId(), namespaceTwo.title(), namespaceTwo.description())
                    );
                })
                .verifyComplete();
    }

    @DisplayName("saveNamespace() [non unique title]")
    @Test void shouldFailSaveAndRetrieveNonUniqueConstraintError() {
        // Arrange
        var namespaceOne = new CreateNamespaceDto("non_unique_name", "description");
        var namespaceTwo = new CreateNamespaceDto("non_unique_name", "description");
        namespaceService.saveNamespace(namespaceOne).block();

        // Act & Assert
        StepVerifier.create(namespaceService.saveNamespace(namespaceTwo))
                .expectErrorMatches(throwable ->
                        throwable instanceof RuntimeException &&
                                throwable.getCause() instanceof DuplicateKeyException
                )
                .verify();
    }
}
