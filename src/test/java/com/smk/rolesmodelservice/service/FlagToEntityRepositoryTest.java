package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.data.roles_model.Flag;
import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.data.roles_model_link.FlagToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.repository.roles_model.FlagRepository;
import com.smk.rolesmodelservice.repository.roles_model.UserRepository;
import com.smk.rolesmodelservice.repository.roles_model_link.FlagToEntityRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@DisplayName("FlagToEntityRepository")
@Execution(ExecutionMode.CONCURRENT)
public class FlagToEntityRepositoryTest {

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
        TestUtils.truncateTable(dbClient, "roles_model", "flags", true);
        TestUtils.truncateTable(dbClient, "roles_model", "users", true);
        TestUtils.truncateTable(dbClient, "roles_model_link", "flags_entities", true);
    }

    // После тестов останавилвается тестконтейнер
    @AfterAll
    static void tearDown() {
        postgres.stop();
    }
    //endregion setup

    @Autowired UserRepository userRepository;
    @Autowired FlagRepository flagRepository;
    @Autowired FlagToEntityRepository flagToEntityRepository;

    @DisplayName("readFlagToEntityByFlagIdAndEntityId()")
    @Test void readFlagToEntityByFlagIdAndEntityIdTest() {

        // Создать User
        User testUser = userRepository.save(new User(
                "username",
                "password",
                true,
                null,
                null,
                false,
                null,
                null
        )).block();

        // Создать Flag
        Flag testFlag = flagRepository.save(new Flag(
                "title",
                true
        )).block();

        // Создать связку FlagToEntity
        FlagToEntity testFlagToEntity = flagToEntityRepository.save(new FlagToEntity(
                testFlag.getId(),
                testUser.getId()
        )).block();


        // Проверить, что FlagToEntity находится успешно
        ReadFlagToEntityDto flagToEntityFromDb = flagToEntityRepository.readFlagToEntityByFlagIdAndEntityId(testFlag.getId(), testUser.getId()).block();
        assertThat(flagToEntityFromDb).usingRecursiveComparison().isEqualTo(testFlagToEntity);
    }

}
