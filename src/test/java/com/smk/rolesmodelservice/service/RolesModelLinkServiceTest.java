package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.configuration.PasswordEncoder;
import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.LinkedEntities;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.PullAllFromNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.CreateNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.repository.roles_model.*;
import com.smk.rolesmodelservice.repository.roles_model_link.NamespaceToEntityRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@ActiveProfiles("develop")
@DisplayName("RolesModelLinkService")
@Execution(ExecutionMode.CONCURRENT)
public class RolesModelLinkServiceTest {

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

//        node = nodeRepository.save(new Node(
//                "test-node",
//                "test-node",
//                null,
//                null,
//
//        )).block();
//
//        user = userRepository.save(new User(
//                "username",
//                "password",
//                true,
//                null,
//                null,
//                false,
//                null,
//                null
//        )).block();
//
//        privilege = privilegeRepository.save(new Privilege(
//                "test-privilege"
//        )).block();
//
//        flag = flagRepository.save(new Flag(
//                "test-flag"
//        )).block();
//
//        situationData = situationDataRepository.save(new SituationData(
//                "test-situation-data",
//                "test-varchar-value",
//                "test-text",
//                0,
//                ZonedDateTime.now(),
//                5.5f,
//                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9")
//        )).block();
//
//        libraryData = libraryDataRepository.save(new LibraryData(
//                "test_library-data",
//                null
//        )).block();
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

    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RolesModelLinkService rolesModelLinkService;
    @Autowired private JwtMarshallerService jwtMarshallerService;
    @Autowired private RolesModelService rolesModelService;
    @Autowired private NodeRepository nodeRepository;
    @Autowired private NamespaceToEntityRepository namespaceToEntityRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PrivilegeRepository privilegeRepository;
    @Autowired private FlagRepository flagRepository;
    @Autowired private SituationDataRepository situationDataRepository;
    @Autowired private LibraryDataRepository libraryDataRepository;

    // entities for tests
    Node node;
    User user;
    Privilege privilege;
    Flag flag;
    SituationData situationData;
    LibraryData libraryData;

    //region ========================= NamespaceToEntity Tests =========================

    @DisplayName("createNamespaceToEntity(). Проверка, что единичный NamespaceToEntity создается корректно")
    @Test void createNamespaceExpectedCorrect() {
//        ReadNamespaceDto namespaceId = rolesModelService.createNamespace((new CreateNamespaceDto(
//                "test-namespaceId",
//                "test-namespaceId"
//        ))).block();
//
//        //region namespaceId to node
//        ReadNamespaceToEntityDto namespaceToNode = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                node.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                node.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToNode);
//        //endregion
//
//        //region namespaceId to user
//        ReadNamespaceToEntityDto namespaceToUser = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                user.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                user.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToUser);
//        //endregion
//
//        //region namespaceId to privilege
//        ReadNamespaceToEntityDto namespaceToPrivilege = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                privilege.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                privilege.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToPrivilege);
//        //endregion
//
//        //region namespaceId to flag
//        ReadNamespaceToEntityDto namespaceToFlag = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                flag.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                flag.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToFlag);
//        //endregion
//
//        //region namespaceId to situationData
//        ReadNamespaceToEntityDto namespaceToSituationData = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                situationData.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                situationData.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToSituationData);
//        //endregion
//
//        //region namespaceId to libraryData
//        ReadNamespaceToEntityDto namespaceToLibraryData = rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
//                namespaceId.id(),
//                libraryData.getId()
//        )).block();
//
//
//        assertThat(namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(
//                namespaceId.id(),
//                libraryData.getId()
//        ).block()).usingRecursiveComparison()
//                .isEqualTo(namespaceToLibraryData);
        //endregion

    }

    //endregion

    //region ========================= NodeToEntity Tests =========================
    @DisplayName("createNodeToEntity(). Проверка, что единичный NodeToEntity создается корректно")
    @Test void createNodeToEntityExpectedCorrect() {
        UUID nodeId = UUID.randomUUID();
        UUID entityId = UUID.randomUUID();

        ReadNodeToEntityDto nodeToEntity = rolesModelLinkService.createNodeToEntity(new CreateNodeToEntityDto(
                nodeId,
                entityId,
                DBEntityType.Namespace
        )).block();

        assertThat(nodeToEntity).isEqualTo(rolesModelLinkService.readNodeToEntityById(nodeId, entityId).block());
    }

    @DisplayName("testGetAllEntities")
    @Test void testGetAllEntities() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();


        CreateUserDto testUserDto = new CreateUserDto(
                "test-username",
                "test-username",

                false,
                "disabled_reason",
                ZonedDateTime.now(),

                true,
                "blocked_reason",
                ZonedDateTime.now(),

                List.of(new LinkedEntities(
                        testNamespace.id(),
                        null,
                        null,
                        null,
                        null,
                        null
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        ReadNodeToEntityDto nodeToEntity = rolesModelLinkService.createNodeToEntity(new CreateNodeToEntityDto(testNode.id(), testPrivilege.id(),
                DBEntityType.Privilege)).block();
        ReadNodeToEntityDto nodeToEntity2 =
                rolesModelLinkService.createNodeToEntity(new CreateNodeToEntityDto(testNode.id(), testUser.id(),
                        DBEntityType.User)).block();

        PullAllFromNodeDto result = rolesModelLinkService.getAllEntitiesIdsFromNode(testNode.id()).block();
        assertThat(result).isEqualTo(new PullAllFromNodeDto(
                List.of(testPrivilege.id()),
                Collections.emptyList(),
                List.of(testUser.id())
        ));

    }

    //endregion

    //region ========================= PrivilegeToEntity Tests =========================


    //endregion

    //region ========================= FlagToEntity Tests =========================


    //endregion

    //region ========================= SituationDataToEntity Tests =========================


    //endregion

    //region ========================= LibraryDataToEntity Tests =========================


    //endregion

    //region ========================= Utilities Tests =========================


    //endregion
}
