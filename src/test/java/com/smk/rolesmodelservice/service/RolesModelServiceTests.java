//package com.smk.rolesmodelservice.service;
//
//import com.smk.rolesmodelservice.TestUtils;
//import com.smk.rolesmodelservice.data.roles_model.User;
//import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
//import com.smk.rolesmodelservice.repository.roles_model.UserRepository;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.parallel.Execution;
//import org.junit.jupiter.api.parallel.ExecutionMode;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.r2dbc.core.DatabaseClient;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//
//import java.util.List;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//
//@SpringBootTest
//@DisplayName("UserService")
//@Execution(ExecutionMode.CONCURRENT)
//public class RolesModelServiceTests {
//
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
//        TestUtils.truncateTable(dbClient, "roles_model", "users", true);
//        TestUtils.truncateTable(dbClient, "roles_model_link", "privileges_entities", true);
//    }
//
//    // После тестов останавилвается тестконтейнер
//    @AfterAll
//    static void tearDown() {
//        postgres.stop();
//    }
//    //endregion setup
//
//    @Autowired UserRepository userRepository;
//    @Autowired RolesModelService rolesModelService;
//    @Autowired PasswordEncoder passwordEncoder;
//
//    // create user
//    @DisplayName("saveUser() [корректный запрос. без доп данных]")
//    @Test void shouldSaveAndRetrieveUserSuccessfully() {
//        // Подготовка: Создаем два DTO пользователя с уникальными username
//        var userOne = new CreateUserDto("username_test1", "password_test", true, null, null, false, null, null, null, null, null, null);
//        var userTwo = new CreateUserDto("username_test2", "password_test", true, null, null, false, null, null, null, null, null, null);
//        var expectedSize = 2;
//
//        // Действие: Сохраняем пользователей через userService
//        rolesModelService.saveUser(userOne).block();
//        rolesModelService.saveUser(userTwo).block();
//
//        // Проверка: Извлекаем с помощью репозиториев всех пользователей и убеждаемся, что эти 2 сохранены
//        List<User> allUsers = userRepository.findAll().collectList().block();
//
//        User retrievedUserOne = allUsers.stream()
//                .filter(user -> user.getUsername().equals(userOne.username()))
//                .findFirst()
//                .orElseThrow(() -> new AssertionError("User with username " + userOne.username() + " not found"));
//
//        assertThat(userOne).usingRecursiveComparison()
//                .ignoringFields("userFlags", "situationData", "libraryData", "namespaces")
//                .withComparatorForFields((rawPassword, encodedPassword) ->
//                                passwordEncoder.matches((CharSequence) rawPassword, (String) encodedPassword) ? 0 : -1,
//                        "password")
//                .isEqualTo(retrievedUserOne);
//
//        User retrievedUserTwo = allUsers.stream()
//                .filter(user -> user.getUsername().equals(userTwo.username()))
//                .findFirst()
//                .orElseThrow(() -> new AssertionError("User with username " + userTwo.username() + " not found"));
//
//        assertThat(userTwo).usingRecursiveComparison()
//                .ignoringFields("userFlags", "situationData", "libraryData", "namespaces")
//                .withComparatorForFields((rawPassword, encodedPassword) ->
//                                passwordEncoder.matches((CharSequence) rawPassword, (String) encodedPassword) ? 0 : -1,
//                        "password")
//                .isEqualTo(retrievedUserTwo);
//
//    }
//
//    @DisplayName("saveUser() [корректный запрос. С доп. данными]")
//    @Test void shouldSaveAndRetrieveUserWithAdditionalSuccessfully(){
//
//    }
//
//    // authenticate user
//    // add privilege to user
//
//}
