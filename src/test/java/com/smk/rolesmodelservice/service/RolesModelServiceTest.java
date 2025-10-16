package com.smk.rolesmodelservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.configuration.PasswordEncoder;
import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.Node;
import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.CreateLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.LinkedEntities;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.PullAllFromNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.UpdateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.CreateSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.*;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.ReadNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.interfaces.authentication.AuthStrategyType;
import com.smk.rolesmodelservice.repository.roles_model.NamespaceRepository;
import com.smk.rolesmodelservice.repository.roles_model.NodeRepository;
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
import reactor.core.publisher.Mono;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowable;


@SpringBootTest
@ActiveProfiles("develop")
@DisplayName("RolesModelService")
@Execution(ExecutionMode.CONCURRENT)
public class RolesModelServiceTest {

    //region ========================= Testcontainer setup =========================

    /**
     * Это PostgreSQL тестконтейнер, который используется для тестов в приближенной к реальности среде.
     * Он позволяет запускать тесты с использованием реальной базы данных PostgreSQL.
     */
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:11-alpine")
            .withDatabaseName("roles-model")
            .withUsername("roles-model")
            .withPassword("roles-model");
    @Autowired private NodeRepository nodeRepository;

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

    @Autowired private RolesModelService rolesModelService;
    @Autowired private RolesModelLinkService rolesModelLinkService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private NamespaceRepository namespaceRepository;
    @Autowired private JwtMarshallerService jwtMarshallerService;

    //region ========================= Node tests =========================

    @DisplayName("createNode(). Создание одиночной ноды должно проходить корректно")
    @Test void createNode_SingleNodeCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        ReadNamespaceToEntityDto namespaceToEntity = rolesModelLinkService.readNamespaceToEntityById(testNamespace.id(), testNode.id()).block();

        assertThat(namespaceToEntity.namespaceId()).isEqualTo(testNamespace.id());
        assertThat(namespaceToEntity.entityId()).isEqualTo(testNode.id());
        assertThat(testNode).usingRecursiveComparison().ignoringFields("id", "path", "namespaceId")
                .isEqualTo(testNodeDto);
        assertThat(testNode.path()).isEqualTo(testNamespace.id() + "/" + testNode.id().toString());
    }

    @DisplayName("createNode(). Создание нескольких нод должно проходить корректно")
    @Test void createNode_MultipleNodesCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto1 = new CreateNamespaceDto(
                "test_namespace1",
                "test_namespace"
        );

        CreateNamespaceDto testNamespaceDto2 = new CreateNamespaceDto(
                "test_namespace2",
                "test_namespace"
        );

        List<ReadNamespaceDto> testNamespaces =
                rolesModelService.createNamespace(List.of(testNamespaceDto1, testNamespaceDto2)).collectList().block();

        assertThat(testNamespaces).usingRecursiveComparison().ignoringFields("id", "path", "namespaceId")
                .isEqualTo(List.of(testNamespaceDto1, testNamespaceDto2));
    }

    @DisplayName("createNode(). Создание дерева из 3 нод с корректным формированием пути")
    @Test void createNode_TreeStructure_PathIsCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto namespaceNodeDto = new CreateNodeDto(
                "Global Namespace",
                "namespaceId",
                null,
                testNamespace.id()
        );
        ReadNodeDto namespace = rolesModelService.createNode(namespaceNodeDto).block();

        // Создаем групповую ноду
        CreateNodeDto groupNodeDto = new CreateNodeDto(
                "User Group",
                "group",
                namespace.id(),
                testNamespace.id()
        );
        ReadNodeDto group = rolesModelService.createNode(groupNodeDto).block();

        // Создаем подгрупп ноду
        CreateNodeDto subGroupNodeDto = new CreateNodeDto(
                "User Sub Group",
                "group",
                group.id(),
                testNamespace.id()
        );
        ReadNodeDto subGroup = rolesModelService.createNode(subGroupNodeDto).block();

        // Путь Неймспейс ноды верный
        assertThat(namespace.parentId()).isNull();
        assertThat(namespace.path()).isEqualTo(testNamespace.id() + "/" + namespace.id().toString());

        // Путь Групповой ноды верный
        assertThat(group.parentId()).isEqualTo(namespace.id());
        assertThat(group.path()).isEqualTo(testNamespace.id() + "/" + namespace.id() + "/" + group.id());

        // Путь подгруппы верный
        assertThat(subGroup.parentId()).isEqualTo(group.id());
        assertThat(subGroup.path()).isEqualTo(testNamespace.id() + "/" + namespace.id() + "/" + group.id() + "/" + subGroup.id());
    }

    @DisplayName("createNode(). Нельзя создать ноду с дублирующимся title")
    @Test void createNode_FailWhenTitleAlreadyExists() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateNodeDto testNodeDto1 = new CreateNodeDto(
                "test-title",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode1 = rolesModelService.createNode(testNodeDto1).block();

        CreateNodeDto testNodeDto2 = new CreateNodeDto(
                "test-title",
                "test-node",
                null,
                testNamespace.id()
        );

        assertThat(catchThrowable(() -> rolesModelService.createNode(testNodeDto2).block()))
                .isInstanceOf(DBException.class);
    }

    @DisplayName("getNodeById(). Получение одной ноды по id должно возвращать корректные данные")
    @Test void getNodeById_SingleNode_ReturnsCorrectNode() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        assertThat(testNode).usingRecursiveComparison().ignoringFields("id", "path")
                .isEqualTo(testNodeDto);
        assertThat(testNode.path()).isEqualTo(testNamespace.id() + "/" + testNode.id().toString());
    }

    @DisplayName("getNodeById(). Получение списка нод по списку id должно возвращать корректные данные")
    @Test void getNodeById_MultipleNodes_ReturnsCorrectNodes() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateNodeDto testNodeDto1 = new CreateNodeDto(
                "TestNodeTitle1",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode1 = rolesModelService.createNode(testNodeDto1).block();

        CreateNodeDto testNodeDto2 = new CreateNodeDto(
                "TestNodeTitle2",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode2 = rolesModelService.createNode(testNodeDto2).block();

        assertThat(rolesModelService.getNodeById(List.of(testNode1.id(), testNode2.id())).collectList().block()).usingRecursiveComparison().ignoringFields("id",
                        "path")
                .isEqualTo(List.of(testNodeDto1, testNodeDto2));
    }

    @DisplayName("getNodeByPath(). Получение ноды по пути должно возвращать корректную ноду")
    @Test void getNodeByPath_ReturnsCorrectNode() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto firstNodeDto = new CreateNodeDto(
                "Global Namespace",
                "firstNode",
                null,
                testNamespace.id()
        );
        ReadNodeDto firstNode = rolesModelService.createNode(firstNodeDto).block();

        // Создаем групповую ноду
        CreateNodeDto secondNodeDto = new CreateNodeDto(
                "User Group",
                "secondNode",
                firstNode.id(),
                testNamespace.id()
        );
        ReadNodeDto secondNode = rolesModelService.createNode(secondNodeDto).block();

        // Создаем подгрупп ноду
        CreateNodeDto thirdNodeDto = new CreateNodeDto(
                "User Sub Group",
                "thirdNode",
                secondNode.id(),
                testNamespace.id()
        );

        ReadNodeDto thirdNode = rolesModelService.createNode(thirdNodeDto).block();
        ReadNodeDto nodeByPath = rolesModelService.getNodeByPath(testNamespace.id() + "/" + firstNode.id() + "/" + secondNode.id() + "/" + thirdNode.id()).block();

        assertThat(nodeByPath).usingRecursiveComparison().isEqualTo(thirdNode);
    }

    @DisplayName("updateNode(). Обновление информации о ноде должно проходить успешно")
    @Test void updateNode_NodeUpdatedSuccessfully() {
        // Arrange: Create original namespaceId and parent node
        CreateNamespaceDto originalNamespaceDto = new CreateNamespaceDto(
                "original_namespace",
                "Original Namespace"
        );
        ReadNamespaceDto originalNamespace = rolesModelService.createNamespace(originalNamespaceDto).block();

        CreateNodeDto originalParentNodeDto = new CreateNodeDto(
                "original Parent Node",
                "original-parent-node",
                null,
                originalNamespace.id()
        );
        ReadNodeDto originalParentNode = rolesModelService.createNode(originalParentNodeDto).block();

        CreateNodeDto originalNodeDto = new CreateNodeDto(
                "original Node Title",
                "original-node",
                originalParentNode.id(),
                originalNamespace.id()
        );
        ReadNodeDto originalNode = rolesModelService.createNode(originalNodeDto).block();

        // Act: Update namespaceId and parent node
        CreateNamespaceDto updatedNamespaceDto = new CreateNamespaceDto(
                "updated_namespace",
                "updated Namespace"
        );
        ReadNamespaceDto updatedNamespace = rolesModelService.createNamespace(updatedNamespaceDto).block();

        CreateNodeDto updatedParentNodeDto = new CreateNodeDto(
                "updated Parent Node",
                "updated-parent-node",
                null,
                updatedNamespace.id()
        );
        ReadNodeDto updatedParentNode = rolesModelService.createNode(updatedParentNodeDto).block();

        UpdateNodeDto updateNodeDto = new UpdateNodeDto(
                originalNode.id(),
                "updated Node Title",
                "updated-node",
                updatedParentNode.id()
        );
        ReadNodeDto updatedNode = rolesModelService.updateNode(updateNodeDto).block();

        // Assert: Verify the updated node details
        assertThat(updatedNode).usingRecursiveComparison().ignoringFields("id", "path").isEqualTo(updateNodeDto);
        assertThat(updatedNode.path()).isEqualTo(originalNamespace.id() + "/" + updatedParentNode.id() + "/" + updatedNode.id());
        assertThat(updatedNode.parentId()).isEqualTo(updatedParentNode.id());
    }

    @DisplayName("generateNodePath(). Метод должен корректно генерировать путь для ноды")
    @Test void generateNodePath_GeneratesCorrectPath() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto namespaceNodeDto = new CreateNodeDto(
                "Global Namespace",
                "namespaceId",
                null,
                testNamespace.id()
        );
        ReadNodeDto namespaceNode = rolesModelService.createNode(namespaceNodeDto).block();

        CreateNodeDto groupNodeDto = new CreateNodeDto(
                "group node",
                "group",
                namespaceNode.id(),
                testNamespace.id()
        );
        ReadNodeDto group = rolesModelService.createNode(groupNodeDto).block();

        CreateNodeDto subGroupNodeDto = new CreateNodeDto(
                "sub group node",
                "subgroup",
                group.id(),
                testNamespace.id()
        );
        ReadNodeDto subGroupNode = rolesModelService.createNode(subGroupNodeDto).block();

        Method generateNodePath = RolesModelService.class.getDeclaredMethod("generateNodePath", UUID.class,
                UUID.class, UUID.class);
        generateNodePath.setAccessible(true);

        String generatedPath = ((Mono<String>) generateNodePath.invoke(rolesModelService, subGroupNode.id(),
                group.id(), testNamespace.id())).block();


        assertThat(generatedPath).isEqualTo(testNamespace.id() + "/" + namespaceNode.id() + "/" + group.id() + "/" + subGroupNode.id());

    }

    // putNodeIntoNode
    @DisplayName("putNodeIntoNode(). Метод должен корректно добавлять parentId к subNode и возвращать ReadNodeWithContentDto")
    @Test void putNodeIntoNode_Update_SubNode_parentId_Successfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto namespaceNodeDto = new CreateNodeDto(
                "Global Namespace",
                "namespaceId",
                null,
                testNamespace.id()
        );
        ReadNodeDto namespaceNode = rolesModelService.createNode(namespaceNodeDto).block();

        // Создаем Ноду с типом 'group', которую потом положим в Неймспейс ноду
        CreateNodeDto groupNodeDto = new CreateNodeDto(
                "group node",
                "group",
                null,
                testNamespace.id()
        );
        ReadNodeDto group = rolesModelService.createNode(groupNodeDto).block();

        ReadNodeToEntityDto updateResult = rolesModelService.putNodeIntoNode(namespaceNode.id(), group.id()).block();
        assertThat(updateResult.nodeId()).isEqualTo(namespaceNode.id());
        assertThat(updateResult.nodeId()).isEqualTo(nodeRepository.readNodeByTitle(namespaceNode.title()).block().id());
        assertThat(updateResult.entityId()).isEqualTo(group.id());
        assertThat(updateResult.entityId()).isEqualTo(nodeRepository.readNodeByTitle(group.title()).block().id());
    }

    //endregion

    //region ========================= Namespace tests =========================

    @DisplayName("createNamespace(). Создание одиночного namespaceId должно проходить корректно")
    @Test void createNamespace_SingleNamespaceCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(testNamespace).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("createNamespace(). Создание нескольких namespaceId должно проходить корректно")
    @Test void createNamespace_MultipleNamespacesCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto1 = new CreateNamespaceDto(
                "test-namespace1",
                "test-description"
        );

        CreateNamespaceDto testNamespaceDto2 = new CreateNamespaceDto(
                "test-namespace2",
                "test-description"
        );

        List<ReadNamespaceDto> testNamespaces = rolesModelService.createNamespace(List.of(testNamespaceDto1, testNamespaceDto2)).collectList().block();

        assertThat(testNamespaces).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(List.of(testNamespaceDto1, testNamespaceDto2));
    }

    @DisplayName("createNamespace(). Нельзя создать namespaceId с дублирующимся title")
    @Test void createNamespace_FailWhenTitleAlreadyExists() {
        CreateNamespaceDto testNamespaceDto1 = new CreateNamespaceDto(
                "test-namespace1",
                "test-description1"
        );
        rolesModelService.createNamespace(testNamespaceDto1).block();

        CreateNamespaceDto testNamespaceDto_With_Non_Unique_Title = new CreateNamespaceDto(
                "test-namespace1",
                "test-description1"
        );

        assertThat(catchThrowable(() -> rolesModelService.createNamespace(testNamespaceDto_With_Non_Unique_Title).block()))
                .isInstanceOf(DBException.class);
    }

    @DisplayName("getNamespaceById(). Получение namespaceId по id должно возвращать корректные данные")
    @Test void getNamespaceById_ReturnsCorrectNamespace() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(rolesModelService.getNamespaceById(testNamespace.id()).block())
                .usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("getNamespaceByTitle(). Получение namespaceId по title должно возвращать корректные данные")
    @Test void getNamespaceByTitle_ReturnsCorrectNamespace() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(rolesModelService.getNamespaceByTitle(testNamespace.title()).block())
                .usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("getNamespacesById(). Получение нескольких namespaceId по списку id должно возвращать корректные данные")
    @Test void getNamespacesById_ReturnsCorrectNamespaces() {
        CreateNamespaceDto testNamespaceDto1 = new CreateNamespaceDto(
                "test-namespace1",
                "test-description1"
        );
        ReadNamespaceDto testNamespace1 = rolesModelService.createNamespace(testNamespaceDto1).block();

        CreateNamespaceDto testNamespaceDto2 = new CreateNamespaceDto(
                "test-namespace2",
                "test-description2"
        );
        ReadNamespaceDto testNamespace2 = rolesModelService.createNamespace(testNamespaceDto2).block();

        assertThat(rolesModelService.getNamespacesById(List.of(testNamespace1.id(), testNamespace2.id())).collectList().block())
                .usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(List.of(testNamespaceDto1, testNamespaceDto2));
    }

    @DisplayName("updateNamespace(). Обновление информации о namespaceId должно проходить успешно")
    @Test void updateNamespace_NamespaceUpdatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        UpdateNamespaceDto updateNamespaceDto = new UpdateNamespaceDto(
                testNamespace.id(),
                "new-title",
                "new-description"
        );

        ReadNamespaceDto updatedNamespace = rolesModelService.updateNamespace(updateNamespaceDto).block();

        assertThat(updatedNamespace).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(updateNamespaceDto);
    }

    //endregion

    //region ========================= Flag tests =========================

    @DisplayName("createFlag(). Создание одного флага должно проходить успешно")
    @Test void createFlag_SingleFlagCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateFlagDto trueFlagDto = new CreateFlagDto(
                "TrueFlag",
                testNamespace.id()
        );
        ReadFlagDto trueFlag = rolesModelService.createFlag(trueFlagDto).block();

        assertThat(trueFlag).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(trueFlagDto);
    }

    @DisplayName("getFlagById(). Получение одного флага по id должно возвращать корректный флаг")
    @Test void getFlagById_ReturnsCorrectFlag() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );

        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();
        CreateFlagDto flagDto = new CreateFlagDto(
                "flagDto",
                testNamespace.id()
        );
        ReadFlagDto flag = rolesModelService.createFlag(flagDto).block();

        assertThat(rolesModelService.getFlagById(flag.id()).block()).isEqualTo(flag);
    }

    @DisplayName("getFlagById(). Получение нескольких флагов по списку id должно возвращать корректные флаги")
    @Test void getFlagsById_ReturnsCorrectFlags() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateFlagDto flagDto1 = new CreateFlagDto(
                "flagDto1",
                testNamespace.id()
        );
        ReadFlagDto flag1 = rolesModelService.createFlag(flagDto1).block();

        CreateFlagDto flagDto2 = new CreateFlagDto(
                "flagDto2",
                testNamespace.id()
        );
        ReadFlagDto flag2 = rolesModelService.createFlag(flagDto2).block();

        assertThat(rolesModelService.getFlagById(List.of(flag1.id(), flag2.id())).collectList().block())
                .isEqualTo(List.of(flag1, flag2));
    }

    //endregion

    //region ========================= Situation Data tests =========================

    @DisplayName("createSituationData(). Создание одного объекта SituationData должно проходить успешно")
    @Test void createSituationData_SingleSituationDataCreatedSuccessfully() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        assertThat(testSituationData).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testSituationDataDto);
    }

    @DisplayName("getSituationDataById(). Получение одного объекта SituationData по id должно возвращать корректные данные")
    @Test void getSituationDataById_ReturnsCorrectSituationData() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        assertThat(rolesModelService.getSituationDataById(testSituationData.id()).block())
                .usingRecursiveComparison()
                .withComparatorForFields(Comparator.comparing((ZonedDateTime zonedDateTime) -> zonedDateTime.truncatedTo(ChronoUnit.SECONDS).withZoneSameInstant(ZoneOffset.UTC)),
                        "timestampValue" // замените на имя поля с ZonedDateTime
                )
                .isEqualTo(testSituationData);
    }

    @DisplayName("getSituationDataById(). Получение нескольких объектов SituationData по списку id должно возвращать корректные данные")
    @Test void getSituationDataById_ReturnsCorrectSituationDataList() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateSituationDataDto testSituationDataDto1 = new CreateSituationDataDto(
                "test-situation-data1",
                "test-varchar-value1",
                "test-text1",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData1 = rolesModelService.createSituationData(testSituationDataDto1).block();

        CreateSituationDataDto testSituationDataDto2 = new CreateSituationDataDto(
                "test-situation-data2",
                "test-varchar-value2",
                "test-text2",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData2 = rolesModelService.createSituationData(testSituationDataDto2).block();

        assertThat(rolesModelService.getSituationDataById(List.of(testSituationData1.id(), testSituationData2.id()))
                .collectList().block())
                .usingRecursiveComparison()
                .withComparatorForFields(Comparator.comparing((ZonedDateTime zonedDateTime) -> zonedDateTime.truncatedTo(ChronoUnit.SECONDS).withZoneSameInstant(ZoneOffset.UTC)),
                        "timestampValue" // замените на имя поля с ZonedDateTime
                )
                .isEqualTo(List.of(testSituationData1, testSituationData2));

    }

    //endregion

    //region ========================= Library Data tests =========================

    @DisplayName("createLibraryData(). Создание одного объекта LibraryData должно проходить успешно")
    @Test void createLibraryData_SingleLibraryDataCreatedSuccessfully() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        assertThat(testLibraryData).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testLibraryDataDto);
    }

    @DisplayName("getLibraryDataById(). Получение одного объекта LibraryData по id должно возвращать корректные данные")
    @Test void getLibraryDataById_ReturnsCorrectLibraryData() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateLibraryDataDto testLibraryDataDto1 = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData1 = rolesModelService.createLibraryData(testLibraryDataDto1).block();

        assertThat(rolesModelService.getLibraryDataById(testLibraryData1.id()).block())
                .isEqualTo(testLibraryData1);
    }

    @DisplayName("getLibraryDataById(). Получение нескольких объектов LibraryData по списку id должно возвращать корректные данные")
    @Test void getLibraryDataById_ReturnsCorrectLibraryDataList() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreateLibraryDataDto testLibraryDataDto1 = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData1 = rolesModelService.createLibraryData(testLibraryDataDto1).block();

        CreateLibraryDataDto testLibraryDataDto2 = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData2 = rolesModelService.createLibraryData(testLibraryDataDto2).block();

        System.out.println("testLibraryData1.id(): " + testLibraryData1.id());

        assertThat(rolesModelService.getLibraryDataById(List.of(testLibraryData1.id(), testLibraryData2.id())).collectList().block())
                .isEqualTo(List.of(testLibraryData1, testLibraryData2));
    }

    //endregion

    //region ========================= Privileges tests =========================

    @DisplayName("createPrivilege(). Создать 1 Privilege")
    @Test void createPrivilegeExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        assertThat(testPrivilege).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testPrivilegesDto);
    }

    @DisplayName("getPrivilegesById(). Достать 1 Privilege")
    @Test void getPrivilegesByIdExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        assertThat(rolesModelService.getPrivilegesById(testPrivilege.id()).block())
                .isEqualTo(testPrivilege);
    }

    @DisplayName("getPrivilegesById(). Достать 1 Privilege")
    @Test void getPrivilegesByTitleExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        assertThat(rolesModelService.getPrivilegesByTitle(testPrivilege.title()).block())
                .isEqualTo(testPrivilege);
    }

    @DisplayName("getPrivilegesById(). Достать 2 Privilege")
    @Test void getSeveralPrivilegesByIdExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        CreatePrivilegeDto testPrivilegesDto1 = new CreatePrivilegeDto(
                "test-privilege1",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege1 = rolesModelService.createPrivilege(testPrivilegesDto1).block();

        CreatePrivilegeDto testPrivilegesDto2 = new CreatePrivilegeDto(
                "test-privilege2",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege2 = rolesModelService.createPrivilege(testPrivilegesDto2).block();

        assertThat(rolesModelService.getPrivilegesById(List.of(testPrivilege1.id(), testPrivilege2.id())).collectList().block())
                .isEqualTo(List.of(testPrivilege1, testPrivilege2));
    }

    //endregion

    //region ========================= User tests =========================

    @DisplayName("createUser(). Создать 1 пользователя. Заблокированый пользователь")
    @Test void createUserExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        assertThat(testUser.username()).isEqualTo(testUserDto.username());
        assertThat(passwordEncoder.matches(testUserDto.password(), testUser.password())).isTrue();
        assertThat(testUser.isEnabled()).isEqualTo(testUserDto.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(testUserDto.disabledReason());
        assertThat(testUser.disabledAt()).isEqualTo(testUserDto.disabledAt());
        assertThat(testUser.isBlocked()).isEqualTo(testUserDto.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(testUserDto.blockedReason());
        assertThat(testUser.blockedAt()).isEqualTo(testUserDto.blockedAt());


        assertThat(testUser.linkedEntities())
                .usingRecursiveComparison()
                .isEqualTo(testUserDto.linkedEntities());

        assertThat(rolesModelLinkService.getAllEntitiesIdsFromNode(testNode.id()).block())
                .isEqualTo(new PullAllFromNodeDto(
                        Collections.emptyList(),
                        Collections.emptyList(),
                        List.of(testUser.id())
                ));
    }

    @DisplayName("createUser(). Создать 1 пользователя. Использовать права ноды. Заблокированый пользователь.")
    @Test void createUserWithNodePrivilegesExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        CreatePrivilegeDto testNodePrivilegeDto = new CreatePrivilegeDto(
                "test-node-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testNodePrivilege = rolesModelService.createPrivilege(testNodePrivilegeDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        rolesModelLinkService.addManyToManyLink(testNode.id(),
                Node.class,
                List.of(testNodePrivilege.id()),
                DBEntityType.Privilege
        ).block();

        //endregion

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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                true
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        assertThat(testUser.username()).isEqualTo(testUserDto.username());
        assertThat(passwordEncoder.matches(testUserDto.password(), testUser.password())).isTrue();
        assertThat(testUser.isEnabled()).isEqualTo(testUserDto.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(testUserDto.disabledReason());
        assertThat(testUser.disabledAt()).isEqualTo(testUserDto.disabledAt());
        assertThat(testUser.isBlocked()).isEqualTo(testUserDto.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(testUserDto.blockedReason());
        assertThat(testUser.blockedAt()).isEqualTo(testUserDto.blockedAt());


        assertThat(testUser.linkedEntities())
                .usingRecursiveComparison()
                .ignoringFields("privileges")
                .isEqualTo(testUser.linkedEntities());

        assertThat(testUser.linkedEntities().getFirst().privileges()).isEqualTo(
                List.of(testNodePrivilege.id(), testUserDto.linkedEntities().getFirst().privileges().getFirst())
        );
    }

    @DisplayName("createUser(). Создать 2 пользователей. Заблокированый пользователь")
    @Test void createSeveralUsersExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

        CreateUserDto testUserDto1 = new CreateUserDto(
                "test-username1",
                "test-username1",

                false,
                "disabled_reason",
                ZonedDateTime.now(),

                true,
                "blocked_reason",
                ZonedDateTime.now(),

                List.of(new LinkedEntities(
                        testNamespace.id(),
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false

        );

        CreateUserDto testUserDto2 = new CreateUserDto(
                "test-username2",
                "test-username2",

                false,
                "disabled_reason",
                ZonedDateTime.now(),

                true,
                "blocked_reason",
                ZonedDateTime.now(),

                List.of(new LinkedEntities(
                        testNamespace.id(),
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        List<ReadUserDto> createdUsers = rolesModelService.createUser(List.of(testUserDto1, testUserDto2)).collectList().block();
        ReadUserDto testUser1 = createdUsers.get(0);
        ReadUserDto testUser2 = createdUsers.get(1);

        assertThat(testUser1.username()).isEqualTo(testUserDto1.username());
        assertThat(passwordEncoder.matches(testUserDto1.password(), testUser1.password())).isTrue();
        assertThat(testUser1.isEnabled()).isEqualTo(testUserDto1.isEnabled());
        assertThat(testUser1.disabledReason()).isEqualTo(testUserDto1.disabledReason());
        assertThat(testUser1.disabledAt()).isEqualTo(testUserDto1.disabledAt());
        assertThat(testUser1.isBlocked()).isEqualTo(testUserDto1.isBlocked());
        assertThat(testUser1.blockedReason()).isEqualTo(testUserDto1.blockedReason());
        assertThat(testUser1.blockedAt()).isEqualTo(testUserDto1.blockedAt());

        assertThat(testUser1.linkedEntities())
                .usingRecursiveComparison()
                .isEqualTo(testUserDto1.linkedEntities());

        assertThat(testUser2.username()).isEqualTo(testUserDto2.username());
        assertThat(passwordEncoder.matches(testUserDto2.password(), testUser2.password())).isTrue();
        assertThat(testUser2.isEnabled()).isEqualTo(testUserDto2.isEnabled());
        assertThat(testUser2.disabledReason()).isEqualTo(testUserDto2.disabledReason());
        assertThat(testUser2.disabledAt().truncatedTo(ChronoUnit.SECONDS)).isEqualTo(testUserDto2.disabledAt().truncatedTo(ChronoUnit.SECONDS));
        assertThat(testUser2.isBlocked()).isEqualTo(testUserDto2.isBlocked());
        assertThat(testUser2.blockedReason()).isEqualTo(testUserDto2.blockedReason());
        assertThat(testUser2.blockedAt().truncatedTo(ChronoUnit.SECONDS)).isEqualTo(testUserDto2.blockedAt().truncatedTo(ChronoUnit.SECONDS));

        assertThat(testUser2.linkedEntities())
                .usingRecursiveComparison()
                .isEqualTo(testUserDto2.linkedEntities());
    }

    @DisplayName("getUserById(). Достать 1 пользователя. Заблокированый пользователь")
    @Test void getUserExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false

        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        ReadUserDto userFromDb = rolesModelService.getUserById(testUser.id()).block();

        assertThat(testUser.id()).isEqualTo(userFromDb.id());
        assertThat(testUser.username()).isEqualTo(userFromDb.username());
        assertThat(userFromDb.password()).isEqualTo(testUser.password());
        assertThat(testUser.isEnabled()).isEqualTo(userFromDb.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(userFromDb.disabledReason());
        assertThat(testUser.disabledAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.disabledAt().truncatedTo(ChronoUnit.MINUTES));
        assertThat(testUser.isBlocked()).isEqualTo(userFromDb.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(userFromDb.blockedReason());
        assertThat(testUser.blockedAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.blockedAt().truncatedTo(ChronoUnit.MINUTES));

        assertThat(testUser.linkedEntities())
                .usingRecursiveComparison()
                .isEqualTo(userFromDb.linkedEntities());
    }

    @DisplayName("getUserOnlyById(). Достать 1 пользователя. Заблокированый пользователь")
    @Test void getUserOnlyExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        ReadUserOnlyDto userFromDb = rolesModelService.getUserOnlyById(testUser.id()).block();

        assertThat(testUser.id()).isEqualTo(userFromDb.id());
        assertThat(testUser.username()).isEqualTo(userFromDb.username());
        assertThat(userFromDb.password()).isEqualTo(testUser.password());
        assertThat(testUser.isEnabled()).isEqualTo(userFromDb.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(userFromDb.disabledReason());
        assertThat(testUser.disabledAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.disabledAt().truncatedTo(ChronoUnit.MINUTES));
        assertThat(testUser.isBlocked()).isEqualTo(userFromDb.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(userFromDb.blockedReason());
        assertThat(testUser.blockedAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.blockedAt().truncatedTo(ChronoUnit.MINUTES));
    }

    @DisplayName("getUserWithFlagById(). Достать 1 пользователя. Заблокированый пользователь")
    @Test void getUserWithFlagExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        ReadUserWithFlagDto userFromDb = rolesModelService.getUserWithFlagById(testUser.id()).block();

        assertThat(testUser.id()).isEqualTo(userFromDb.id());
        assertThat(testUser.username()).isEqualTo(userFromDb.username());
        assertThat(userFromDb.password()).isEqualTo(testUser.password());
        assertThat(testUser.isEnabled()).isEqualTo(userFromDb.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(userFromDb.disabledReason());
        assertThat(testUser.disabledAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.disabledAt().truncatedTo(ChronoUnit.MINUTES));
        assertThat(testUser.isBlocked()).isEqualTo(userFromDb.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(userFromDb.blockedReason());
        assertThat(testUser.blockedAt().truncatedTo(ChronoUnit.MINUTES))
                .isEqualTo(userFromDb.blockedAt().truncatedTo(ChronoUnit.MINUTES));

        assertThat(testUser.linkedEntities().stream()
                .filter(nwc -> nwc.namespaceId().equals(testNamespace.id())).findFirst().get()
                .userFlags()
        ).isEqualTo(userFromDb.userFlags());
    }

    @DisplayName("authenticateUser(). Аутентификация пользователя")
    @Test void authenticateUserCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

        CreateUserDto testUserDto = new CreateUserDto(
                "test-username",
                "test-username",

                true,
                "disabled_reason",
                ZonedDateTime.now(),

                false,
                "blocked_reason",
                ZonedDateTime.now(),

                List.of(new LinkedEntities(
                        testNamespace.id(),
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        AuthenticationDto authenticationDto = new AuthenticationDto(
                testUserDto.username(),
                testUserDto.password(),
                testUserDto.linkedEntities().stream()
                        .map(nsContent -> namespaceRepository.readNamespaceById(nsContent.namespaceId()).block().title()).toList(),
                AuthStrategyType.USERNAME_PASSWORD
        );

        String testUserJWT = rolesModelService.authenticateUser(authenticationDto).block();

        JwtDto deserializeUserJwt = jwtMarshallerService.deserialize(testUserJWT);
        assertThat(deserializeUserJwt.userId()).isEqualTo(testUser.id());
        assertThat(deserializeUserJwt.username()).isEqualTo(testUser.username());
        List<UUID> expectedPrivileges = testUser.linkedEntities().stream()
                .flatMap(ns -> ns.privileges().stream())
                .toList();
        assertThat(deserializeUserJwt.privileges()).isEqualTo(expectedPrivileges);
        List<String> expectedNamespaceNames = testUser.linkedEntities().stream()
                .map(ns -> namespaceRepository.readNamespaceById(ns.namespaceId()).block().title())
                .toList();  // Добавлено .toList()
        assertThat(deserializeUserJwt.namespaceNames()).isEqualTo(expectedNamespaceNames);
    }

    @DisplayName("Обновление пользователя. Все поля")
    @Test void updateUserExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1",
                testNamespace.id()
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2",
                testNamespace.id()
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                "test-text",
                0,
                ZonedDateTime.now(),
                5.5f,
                UUID.fromString("bbc7105a-c323-4f50-b841-a949c62498b9"),
                testNamespace.id()
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                "test_library_data",
                mapper.readTree("{\"key\":\"value\"}"),
                testNamespace.id()
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegeDto testPrivilegesDto = new CreatePrivilegeDto(
                "test-privilege",
                testNamespace.id()
        );
        ReadPrivilegeDto testPrivilege = rolesModelService.createPrivilege(testPrivilegesDto).block();

        //nodes
        CreateNodeDto testNodeDto = new CreateNodeDto(
                "TestNodeTitle",
                "test-node",
                null,
                testNamespace.id()
        );
        ReadNodeDto testNode = rolesModelService.createNode(testNodeDto).block();

        //endregion

        //region create testUser with additional info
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
                        Map.of(testFlag1.id(), true, testFlag2.id(), false),
                        List.of(testSituationData.id()),
                        List.of(testLibraryData.id()),
                        List.of(testPrivilege.id()),
                        List.of(testNode.id())
                )),
                false
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        assertThat(testUser.username()).isEqualTo(testUserDto.username());
        assertThat(passwordEncoder.matches(testUserDto.password(), testUser.password())).isTrue();
        assertThat(testUser.isEnabled()).isEqualTo(testUserDto.isEnabled());
        assertThat(testUser.disabledReason()).isEqualTo(testUserDto.disabledReason());
        assertThat(testUser.disabledAt()).isEqualTo(testUserDto.disabledAt());
        assertThat(testUser.isBlocked()).isEqualTo(testUserDto.isBlocked());
        assertThat(testUser.blockedReason()).isEqualTo(testUserDto.blockedReason());
        assertThat(testUser.blockedAt()).isEqualTo(testUserDto.blockedAt());
        assertThat(testUser.linkedEntities())
                .usingRecursiveComparison()
                .isEqualTo(testUserDto.linkedEntities());
        assertThat(rolesModelLinkService.getAllEntitiesIdsFromNode(testNode.id()).block())
                .isEqualTo(new PullAllFromNodeDto(
                        Collections.emptyList(),
                        Collections.emptyList(),
                        List.of(testUser.id())
                ));
        //endregion

        UpdateOnlyUserDto updateOnlyUserDto = new UpdateOnlyUserDto(
                testUser.id(),
                "new-test-username",
                "new-test-password",
                false,
                "test-disabled-reason",
                ZonedDateTime.now(),
                true,
                "test-blocked-reason",
                ZonedDateTime.now()
        );

        ReadUserOnlyDto updatedTestUser = rolesModelService.updateUser(updateOnlyUserDto).block();

        assertThat(updatedTestUser.username()).isEqualTo(updateOnlyUserDto.username());
        assertThat(passwordEncoder.matches(updateOnlyUserDto.password(), updatedTestUser.password())).isTrue();
        assertThat(updatedTestUser.isEnabled()).isEqualTo(updateOnlyUserDto.isEnabled());
        assertThat(updatedTestUser.disabledReason()).isEqualTo(updateOnlyUserDto.disabledReason());
        assertThat(updatedTestUser.disabledAt()).isEqualTo(updateOnlyUserDto.disabledAt());
        assertThat(updatedTestUser.isBlocked()).isEqualTo(updateOnlyUserDto.isBlocked());
        assertThat(updatedTestUser.blockedReason()).isEqualTo(updateOnlyUserDto.blockedReason());
        assertThat(updatedTestUser.blockedAt()).isEqualTo(updateOnlyUserDto.blockedAt());
    }

    /*
       Создаем RootNode (RootPrivilege), SubNode (SubNodePrivilege), SpareSubNode (SpareSubNodePrivilege)
       RootNode -> SubNode -> User (useNodePrivileges = true).
       У пользователя должны появиться (RootPrivilege, SubNodePrivilege)
       RootNode -> SpareSubNode.
       Перекладываем User в SpareSubNode
       У пользователя должны появиться (RootPrivilege, SpareSubNode)
     */
    @DisplayName("Перекладывание пользователя в другую Node с useNodePrivileges")
    @Test void replaceUserToAnotherNode() {
        //region additional user info
        //namespace
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespaceId",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //nodes
        CreateNodeDto rootNodeDto = new CreateNodeDto(
                "RootNode",
                "Group",
                null,
                testNamespace.id()
        );
        ReadNodeDto rootNode = rolesModelService.createNode(rootNodeDto).block();

        CreateNodeDto subNodeDto = new CreateNodeDto(
                "SubNode",
                "Group",
                null,
                testNamespace.id()
        );
        ReadNodeDto subNode = rolesModelService.createNode(subNodeDto).block();

        CreateNodeDto spareSubNodeDto = new CreateNodeDto(
                "spareSubNode",
                "Group",
                subNode.id(),
                testNamespace.id()
        );
        ReadNodeDto spareSubNode = rolesModelService.createNode(spareSubNodeDto).block();

        //privileges
        CreatePrivilegeDto rootPrivilegeDto = new CreatePrivilegeDto(
                "RootPrivilege",
                testNamespace.id()
        );
        ReadPrivilegeDto rootPrivilege = rolesModelService.createPrivilege(rootPrivilegeDto).block();

        CreatePrivilegeDto subNodePrivilegeDto = new CreatePrivilegeDto(
                "SubNodePrivilege",
                testNamespace.id()
        );
        ReadPrivilegeDto subNodePrivilege = rolesModelService.createPrivilege(subNodePrivilegeDto).block();

        CreatePrivilegeDto spareSubNodePrivilegeDto = new CreatePrivilegeDto(
                "SpareNodePrivilege",
                testNamespace.id()
        );
        ReadPrivilegeDto spareSubNodePrivilege = rolesModelService.createPrivilege(spareSubNodePrivilegeDto).block();
        //endregion

        //region user
        CreateUserDto testUserDto = new CreateUserDto(
                "test-username",
                "test-username",

                true,
                "",
                null,

                false,
                "",
                null,

                List.of(new LinkedEntities(
                        testNamespace.id(),
                        null,
                        null,
                        null,
                        null,
                        null
                )),
                true
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();
        //endregion

        //region links
        //  rootPrivilege -> rootNode
        rolesModelLinkService.addManyToManyLink(rootPrivilege.id(), Privilege.class, List.of(rootNode.id()), DBEntityType.Node);
        // subNodePrivilege -> subNode
        rolesModelLinkService.addManyToManyLink(subNodePrivilege.id(), Privilege.class, List.of(subNode.id()), DBEntityType.Node);
        // spareNodePrivilege -> spareSubNode
        rolesModelLinkService.addManyToManyLink(spareSubNodePrivilege.id(), Privilege.class, List.of(spareSubNode.id()), DBEntityType.Node);
        // user -> putInto -> subNode
        rolesModelLinkService.addManyToManyLink(subNode.id(), Node.class, List.of(testUser.id()), DBEntityType.User);
        //endregion

        ReadUserDto userInsideSubNode = rolesModelService.getUserById(testUser.id()).block();

        assertThat(userInsideSubNode.linkedEntities()).isEqualTo(new LinkedEntities(
                testNamespace.id(),
                null,
                null,
                null,
                List.of(rootPrivilege.id(), subNodePrivilege.id()),
                List.of(subNode.id())
        ));
    }

    //getUserOnlyById | Users
    //getUserOnlyByUsername | Users
    //authenticateUser



    //endregion
}
