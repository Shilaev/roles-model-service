//package com.smk.rolesmodelservice.service;
//
//import com.smk.rolesmodelservice.TestUtils;
//import com.smk.rolesmodelservice.data.roles_model.Namespace;
//import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
//import com.smk.rolesmodelservice.repository.roles_model.NamespaceRepository;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.parallel.Execution;
//import org.junit.jupiter.api.parallel.ExecutionMode;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.dao.DuplicateKeyException;
//import org.springframework.r2dbc.core.DatabaseClient;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import reactor.core.publisher.Flux;
//import reactor.test.StepVerifier;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@SpringBootTest
//@DisplayName("NamespaceService")
//@Execution(ExecutionMode.CONCURRENT)
//public class NamespaceServiceTests {
//    //region setup
//    //Это postgresql тестконтейнер, нужен для тестов в приближенной к реальности среде
//    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:11-alpine")
//            .withDatabaseName("roles-model")
//            .withUsername("roles-model")
//            .withPassword("roles-model");
//
//    // Динамическая регистрация properties тестконтейнера, чтобы приложение обращалось к нему
//    @DynamicPropertySource
//    static void writeProperties(DynamicPropertyRegistry registry) {
//        TestUtils.writeDbToRegistry(postgres, registry);
//    }
//
//    // Нужна для параллельной работы с базой данных без использования flyway
//    private static DatabaseClient dbClient;
//
//    // Перед тестами запускается тестконтейнер и проводится миграция базы в него
//    @BeforeAll
//    static void setUp() {
//        postgres.start();
//
//        dbClient = TestUtils.getDatabaseClient(postgres);
//        TestUtils.migrateDb("./docker/db/flyway-migration", dbClient);
//    }
//
//    // Перед каждым тестом очищаю указанные таблицы,
//    // чтобы каждый тест выполнялся на очищенной от данных базе
//    @BeforeEach
//    void setUpDatabase() {
//        TestUtils.truncateTable(dbClient, "roles_model", "namespaces", true);
//    }
//
//    // После тестов останавилвается тестконтейнер
//    @AfterAll
//    static void tearDown() {
//        postgres.stop();
//    }
//    //endregion setup
//
//    @Autowired NamespaceRepository namespaceRepository; // Использую для базовых операций, которые не нужно тестировать
//    @Autowired NamespaceService namespaceService; // Тестируемый класс с методами
//
//    @DisplayName("saveNamespace() [корректный запрос]")
//    @Test void shouldSaveAndRetrieveNamespacesSuccessfully() {
//        // Подготовка: Создаем два DTO пространства имен с уникальными названиями и описаниями
//        var namespaceOne = new CreateNamespaceDto("test", "description");
//        var namespaceTwo = new CreateNamespaceDto("test2", "description");
//        var expectedSize = 2; // Ожидаемое количество сохраняемых пространств имен
//
//        // Действие: Сохраняем пространства имен
//        namespaceService.saveNamespace(namespaceOne).block();
//        namespaceService.saveNamespace(namespaceTwo).block();
//
//        // Проверка: Извлекаем все пространства имен и проверяем сохраненные данные
//        Flux<Namespace> allNamespaces = namespaceRepository.findAll();
//        StepVerifier.create(allNamespaces.collectList())
//                .assertNext(namespaces -> {
//                    // Проверяем, что размер извлеченных пространств имен соответствует ожидаемому размеру
//                    assertThat(namespaces.size()).isEqualTo(expectedSize);
//                    // Проверяем, что извлеченные пространства имен соответствуют сохраненным
//                    assertThat(namespaces).containsExactlyInAnyOrder(
//                            new Namespace(namespaces.get(0).getId(), namespaceOne.title(), namespaceOne.description()),
//                            new Namespace(namespaces.get(1).getId(), namespaceTwo.title(), namespaceTwo.description())
//                    );
//                })
//                .verifyComplete(); // Убедимся, что проверка завершилась успешно
//    }
//
//    @DisplayName("saveNamespace() [не уникальное название]")
//    @Test
//    void shouldFailToSaveDuplicateNamespaceTitle() {
//        // Подготовка: Создаем два DTO пространства имен с одинаковым названием
//        var namespaceOne = new CreateNamespaceDto("non_unique_name", "description");
//        var namespaceTwo = new CreateNamespaceDto("non_unique_name", "description");
//        // Сохраняем первое пространство имен в репозитории
//        namespaceService.saveNamespace(namespaceOne).block();
//
//        // Действие и Проверка: Пытаемся сохранить второе пространство имен и ожидаем исключение DuplicateKeyException
//        StepVerifier.create(namespaceService.saveNamespace(namespaceTwo))
//                .expectErrorMatches(throwable ->
//                        throwable instanceof RuntimeException &&
//                                throwable.getCause() instanceof DuplicateKeyException
//                )
//                .verify(); // Убедимся, что проверка завершилась успешно
//    }
//
//}
