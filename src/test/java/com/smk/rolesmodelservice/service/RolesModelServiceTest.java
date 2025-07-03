package com.smk.rolesmodelservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.CreateLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.UpdateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegesDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegesDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.CreateSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.ReadNamespaceToEntityDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.repository.roles_model.NamespaceRepository;
import com.smk.rolesmodelservice.repository.roles_model.NodeRepository;
import com.smk.rolesmodelservice.repository.roles_model_link.NodeToEntityRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowable;


@SpringBootTest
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
    @Autowired private RolesModelLinkService rolesModelLinkService;
    @Autowired private NamespaceRepository namespaceRepository;
    @Autowired private NodeRepository nodeRepository;
    @Autowired private NodeToEntityRepository nodeToEntityRepository;
    @Autowired private JwtMarshallerService jwtMarshallerService;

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
    @Autowired private PasswordEncoder passwordEncoder;

    //region ========================= Node tests =========================

    @DisplayName("createNode(). Проверка, что единичная нода создается корректно")
    @Test void createNodeExpectedCorrect() {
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
        assertThat(testNode).usingRecursiveComparison().ignoringFields("id", "path", "namespace")
                .isEqualTo(testNodeDto);
        assertThat(testNode.path()).isEqualTo(testNode.id().toString());
    }

    @DisplayName("createNode(). Проверка, что несколько нод создается корректно")
    @Test void createSeveralNodesExpectedCorrect() {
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

        assertThat(testNamespaces).usingRecursiveComparison().ignoringFields("id", "path", "namespace")
                .isEqualTo(List.of(testNamespaceDto1, testNamespaceDto2));
    }

    @DisplayName("createNode(). Создать 3 ноды. Неймспейс, группа и подгруппа, путь должен быть корректным")
    @Test void createNodeTreeExpectedCorrectPath() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto namespaceNodeDto = new CreateNodeDto(
                "Global Namespace",
                "namespace",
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
        assertThat(namespace.path()).isEqualTo(namespace.id().toString());

        // Путь Групповой ноды верный
        assertThat(group.parentId()).isEqualTo(namespace.id());
        assertThat(group.path()).isEqualTo(namespace.id() + "/" + group.id());

        // Путь подгруппы верный
        assertThat(subGroup.parentId()).isEqualTo(group.id());
        assertThat(subGroup.path()).isEqualTo(namespace.id() + "/" + group.id() + "/" + subGroup.id());
    }

    @DisplayName("createNode(). Проверка, что нельзя создать ноду с одинаковыми title")
    @Test void shouldFailedCreateNodeWithExistingTitle() {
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

    @DisplayName("getNodeById(). Достать 1 ноду по id")
    @Test void getNodeExpectedCorrectReadNodeDto() {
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
        assertThat(testNode.path()).isEqualTo(testNode.id().toString());
    }

    @DisplayName("getNodeById(). Достать 2 ноды по списку id")
    @Test void getListOfNodesExpectedCorrectReadNodeDto() {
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

    @DisplayName("getNodeByPath(). Достать 1 ноду по path")
    @Test void getNodeByPathExpectedCorrectReadNodeDto() {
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
        ReadNodeDto nodeByPath = rolesModelService.getNodeByPath(firstNode.id() + "/" + secondNode.id() + "/" + thirdNode.id()).block();

        assertThat(nodeByPath).usingRecursiveComparison().isEqualTo(thirdNode);
    }

    @DisplayName("updateNodeById(). Обновить информацию о ноде")
    @Test void shouldUpdateNodeSuccessfully() {
        // Arrange: Create original namespace and parent node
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

        // Act: Update namespace and parent node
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
        ReadNodeDto updatedNode = rolesModelService.updateNodeById(updateNodeDto).block();

        // Assert: Verify the updated node details
        assertThat(updatedNode).usingRecursiveComparison().ignoringFields("id", "path").isEqualTo(updateNodeDto);
        assertThat(updatedNode.path()).isEqualTo(updatedParentNode.id() + "/" + updatedNode.id());
        assertThat(updatedNode.parentId()).isEqualTo(updatedParentNode.id());
    }

    @DisplayName("generateNodePath(). Правильно генерирует путь для Ноды")
    @Test void generateNodePathExpectedCorrectReadNodeDto() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        // Создаем Неймспейс ноду
        CreateNodeDto namespaceNodeDto = new CreateNodeDto(
                "Global Namespace",
                "namespace",
                null,
                testNamespace.id()
        );
        ReadNodeDto namespace = rolesModelService.createNode(namespaceNodeDto).block();

        CreateNodeDto groupNodeDto = new CreateNodeDto(
                "group node",
                "group",
                namespace.id(),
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

        Method generateNodePath = RolesModelService.class.getDeclaredMethod("generateNodePath", UUID.class, UUID.class);
        generateNodePath.setAccessible(true);

        String generatedPath = (String) generateNodePath.invoke(rolesModelService, subGroupNode.id(), group.id());

        assertThat(generatedPath).isEqualTo(namespace.id() + "/" + group.id() + "/" + subGroupNode.id());
    }

    //endregion

    //region ========================= Namespace tests =========================

    @DisplayName("createNamespace(). Проверка, что единичный namespace создается корректно")
    @Test void createNamespaceExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(testNamespace).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("createNamespace(). Проверка, что несколько namespace создается корректно")
    @Test void createSeveralNamespaceExpectedCorrect() {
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

    @DisplayName("createNamespace(). Проверка, что нельзя создать Namespace, если подобный title уже существует.")
    @Test void shouldFailedCreateNamespaceWithExistingTitle() {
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

    @DisplayName("getNamespaceById(). Достать 1 неймспейс по id")
    @Test void getNamespaceByIdExpectedCorrectReadNamespaceDto() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(rolesModelService.getNamespaceById(testNamespace.id()).block())
                .usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("getNamespaceByTitle(). Достать 1 неймспейс по title")
    @Test void getNamespaceByTitleExpectedCorrectReadNamespaceDto() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        assertThat(rolesModelService.getNamespaceByTitle(testNamespace.title()).block())
                .usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testNamespaceDto);
    }

    @DisplayName("getNamespacesById(). Достать несколько неймспейсов по списку Id")
    @Test void getNamespacesByIdExpectedCorrectReadNamespaceDto() {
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

    @DisplayName("updateNamespace(). Обновить информацию о неймспейсе")
    @Test void updateNamespaceExpectedCorrect() {
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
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

    @DisplayName("createFlag(). Создать 1 Flag")
    @Test void createFlagExpectedCorrect() {
        CreateFlagDto trueFlagDto = new CreateFlagDto(
                "TrueFlag"
        );
        ReadFlagDto trueFlag = rolesModelService.createFlag(trueFlagDto).block();

        assertThat(trueFlag).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(trueFlagDto);
    }

    @DisplayName("getFlagById(). Получить 1 Flag по id")
    @Test void getFlagByIdExpectedCorrect() {
        CreateFlagDto flagDto = new CreateFlagDto(
                "flagDto"
        );
        ReadFlagDto flag = rolesModelService.createFlag(flagDto).block();

        assertThat(rolesModelService.getFlagById(flag.id()).block()).isEqualTo(flag);
    }

    @DisplayName("getFlagById(). Получить 2 Flags по id")
    @Test void getSeveralFlagsByIdExpectedCorrect() {
        CreateFlagDto flagDto1 = new CreateFlagDto(
                "flagDto1"
        );
        ReadFlagDto flag1 = rolesModelService.createFlag(flagDto1).block();

        CreateFlagDto flagDto2 = new CreateFlagDto(
                "flagDto2"
        );
        ReadFlagDto flag2 = rolesModelService.createFlag(flagDto2).block();

        assertThat(rolesModelService.getFlagById(List.of(flag1.id(), flag2.id())).collectList().block())
                .isEqualTo(List.of(flag1, flag2));
    }

    //endregion

    //region ========================= Situation Data tests =========================

    @DisplayName("createSituationData(). Создать 1 SituationData")
    @Test void createSituationDataExpectedCorrect() {
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                0
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        assertThat(testSituationData).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testSituationDataDto);
    }

    @DisplayName("getSituationDataById(). Получить 1 SituationData по id")
    @Test void getSituationDataByIdExpectedCorrect() {
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                0
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        assertThat(rolesModelService.getSituationDataById(testSituationData.id()).block())
                .isEqualTo(testSituationData);
    }

    @DisplayName("getSituationDataById(). Получить 2 SituationData по id")
    @Test void getSeveralSituationDataByIdExpectedCorrect() {
        CreateSituationDataDto testSituationDataDto1 = new CreateSituationDataDto(
                "test-situation-data1",
                "test-varchar-value1",
                0
        );
        ReadSituationDataDto testSituationData1 = rolesModelService.createSituationData(testSituationDataDto1).block();

        CreateSituationDataDto testSituationDataDto2 = new CreateSituationDataDto(
                "test-situation-data2",
                "test-varchar-value2",
                0
        );
        ReadSituationDataDto testSituationData2 = rolesModelService.createSituationData(testSituationDataDto2).block();

        assertThat(rolesModelService.getSituationDataById(List.of(testSituationData1.id(), testSituationData2.id())).collectList().block())
                .isEqualTo(List.of(testSituationData1, testSituationData2));
    }

    //endregion

    //region ========================= Library Data tests =========================

    @DisplayName("createLibraryData(). Создать 1 LibraryData")
    @Test void createLibraryDataExpectedCorrect() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        assertThat(testLibraryData).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testLibraryDataDto);
    }

    @DisplayName("getLibraryDataById(). Достать 1 LibraryData")
    @Test void getLibraryDataByIdExpectedCorrect() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto1 = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData1 = rolesModelService.createLibraryData(testLibraryDataDto1).block();

        assertThat(rolesModelService.getLibraryDataById(testLibraryData1.id()).block())
                .isEqualTo(testLibraryData1);
    }

    @DisplayName("getLibraryDataById(). Достать 2 LibraryData")
    @Test void getSeveralLibraryDataByIdExpectedCorrect() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto1 = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData1 = rolesModelService.createLibraryData(testLibraryDataDto1).block();

        CreateLibraryDataDto testLibraryDataDto2 = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData2 = rolesModelService.createLibraryData(testLibraryDataDto2).block();

        assertThat(rolesModelService.getLibraryDataById(List.of(testLibraryData1.id(), testLibraryData2.id())).collectList().block())
                .isEqualTo(List.of(testLibraryData1, testLibraryData2));
    }

    //endregion

    //region ========================= Privileges tests =========================

    @DisplayName("createPrivileges(). Создать 1 Privilege")
    @Test void createPrivilegesExpectedCorrect() {
        CreatePrivilegesDto testPrivilegesDto = new CreatePrivilegesDto(
                "test-privilege"
        );
        ReadPrivilegesDto testPrivilege = rolesModelService.createPrivileges(testPrivilegesDto).block();

        assertThat(testPrivilege).usingRecursiveComparison().ignoringFields("id")
                .isEqualTo(testPrivilegesDto);
    }

    @DisplayName("getPrivilegesById(). Достать 1 Privilege")
    @Test void getPrivilegesByIdExpectedCorrect() {
        CreatePrivilegesDto testPrivilegesDto = new CreatePrivilegesDto(
                "test-privilege"
        );
        ReadPrivilegesDto testPrivilege = rolesModelService.createPrivileges(testPrivilegesDto).block();

        assertThat(rolesModelService.getPrivilegesById(testPrivilege.id()).block())
                .isEqualTo(testPrivilege);
    }

    @DisplayName("getPrivilegesById(). Достать 2 Privilege")
    @Test void getSeveralPrivilegesByIdExpectedCorrect() {
        CreatePrivilegesDto testPrivilegesDto1 = new CreatePrivilegesDto(
                "test-privilege1"
        );
        ReadPrivilegesDto testPrivilege1 = rolesModelService.createPrivileges(testPrivilegesDto1).block();

        CreatePrivilegesDto testPrivilegesDto2 = new CreatePrivilegesDto(
                "test-privilege2"
        );
        ReadPrivilegesDto testPrivilege2 = rolesModelService.createPrivileges(testPrivilegesDto2).block();

        assertThat(rolesModelService.getPrivilegesById(List.of(testPrivilege1.id(), testPrivilege2.id())).collectList().block())
                .isEqualTo(List.of(testPrivilege1, testPrivilege2));
    }

    //endregion

    //region ========================= User tests =========================

    //createUser
    @DisplayName("createUser(). Создать 1 пользователя. Заблокированый пользователь")
    @Test void createUserExpectedCorrect1() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1"
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2"
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                0
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegesDto testPrivilegesDto = new CreatePrivilegesDto(
                "test-privilege"
        );
        ReadPrivilegesDto testPrivilege = rolesModelService.createPrivileges(testPrivilegesDto).block();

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

                Map.of(testFlag1.id(), true, testFlag2.id(), false),
                List.of(testSituationData.id()),
                List.of(testLibraryData.id()),
                List.of(testNamespace.id()),
                List.of(testPrivilege.id()),
                List.of(testNode.id())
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

        assertThat(testUser.userFlags()).isEqualTo(testUserDto.userFlags());
        assertThat(testUser.situationData()).isEqualTo(testUserDto.situationData());
        assertThat(testUser.libraryData()).isEqualTo(testUserDto.libraryData());
        assertThat(testUser.namespaces()).isEqualTo(testUserDto.namespaces());
        assertThat(testUser.privileges()).isEqualTo(testUserDto.privileges());
        assertThat(testUser.nodes()).isEqualTo(testUserDto.nodes());
    }

    @DisplayName("getUserOnlyById(). Достать 1 пользователя. Заблокированый пользователь")
    @Test void getUserExpectedCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1"
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2"
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                0
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegesDto testPrivilegesDto = new CreatePrivilegesDto(
                "test-privilege"
        );
        ReadPrivilegesDto testPrivilege = rolesModelService.createPrivileges(testPrivilegesDto).block();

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

                Map.of(testFlag1.id(), true, testFlag2.id(), false),
                List.of(testSituationData.id()),
                List.of(testLibraryData.id()),
                List.of(testNamespace.id()),
                List.of(testPrivilege.id()),
                List.of(testNode.id())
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
        assertThat(testUser.userFlags()).isEqualTo(userFromDb.userFlags());

        assertThat(testUser.situationData()).isEqualTo(userFromDb.situationData());
        assertThat(testUser.libraryData()).isEqualTo(userFromDb.libraryData());
        assertThat(testUser.namespaces()).isEqualTo(userFromDb.namespaces());
        assertThat(testUser.privileges()).isEqualTo(userFromDb.privileges());
        assertThat(testUser.nodes()).isEqualTo(userFromDb.nodes());
    }

    @DisplayName("authenticateUser(). Аутентификация пользователя")
    @Test void authenticateUserCorrect() throws JsonProcessingException {
        //region additional info
        //namespaces
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test-namespace",
                "test-description"
        );
        ReadNamespaceDto testNamespace = rolesModelService.createNamespace(testNamespaceDto).block();

        //userflag
        CreateFlagDto testFlagDto1 = new CreateFlagDto(
                "testFlag1"
        );
        ReadFlagDto testFlag1 = rolesModelService.createFlag(testFlagDto1).block();

        CreateFlagDto testFlagDto2 = new CreateFlagDto(
                "testFlag2"
        );
        ReadFlagDto testFlag2 = rolesModelService.createFlag(testFlagDto2).block();

        //situationData
        CreateSituationDataDto testSituationDataDto = new CreateSituationDataDto(
                "test-situation-data",
                "test-varchar-value",
                0
        );
        ReadSituationDataDto testSituationData = rolesModelService.createSituationData(testSituationDataDto).block();

        //libraryData
        ObjectMapper mapper = new ObjectMapper();
        CreateLibraryDataDto testLibraryDataDto = new CreateLibraryDataDto(
                mapper.readTree("{\"key\":\"value\"}")
        );
        ReadLibraryDataDto testLibraryData = rolesModelService.createLibraryData(testLibraryDataDto).block();

        //privileges
        CreatePrivilegesDto testPrivilegesDto = new CreatePrivilegesDto(
                "test-privilege"
        );
        ReadPrivilegesDto testPrivilege = rolesModelService.createPrivileges(testPrivilegesDto).block();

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

                Map.of(testFlag1.id(), true, testFlag2.id(), false),
                List.of(testSituationData.id()),
                List.of(testLibraryData.id()),
                List.of(testNamespace.id()),
                List.of(testPrivilege.id()),
                List.of(testNode.id())
        );

        ReadUserDto testUser = rolesModelService.createUser(testUserDto).block();

        AuthenticateUserDto authenticateUserDto = new AuthenticateUserDto(
                testUserDto.username(),
                testUserDto.password(),
                testUserDto.namespaces().stream()
                        .map(uuid -> namespaceRepository.readNamespaceById(uuid).block().title()).toList()
        );

        String testUserJWT = rolesModelService.authenticateUser(authenticateUserDto).block();

        JwtDto deserializeUserJwt = jwtMarshallerService.deserialize(testUserJWT);
        assertThat(deserializeUserJwt.userId()).isEqualTo(testUser.id());
        assertThat(deserializeUserJwt.username()).isEqualTo(testUser.username());
        assertThat(deserializeUserJwt.privileges()).isEqualTo(testUser.privileges());
        assertThat(deserializeUserJwt.namespaceNames()).isEqualTo(testUser.namespaces().stream().map(uuid -> namespaceRepository.readNamespaceById(uuid).block().title()).toList());
    }

    //getUserOnlyById | Users
    //getUserOnlyByUsername | Users
    //authenticateUser

    //endregion

    // План тестирования методов класса RolesModelService

// ========================= Тестирование методов Namespace =========================

// 1. Тест на успешное создание Namespace
// Входные данные: корректный CreateNamespaceDto с валидными данными (название, описание)
// Ожидаемый результат: метод возвращает Mono<ReadNamespaceDto> с данными созданного Namespace.

// 2. Тест на создание Namespace с пустым названием
// Входные данные: CreateNamespaceDto с пустым полем названия
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название не может быть пустым.

// 3. Тест на создание Namespace с уже существующим названием
// Входные данные: CreateNamespaceDto с названием, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название уже занято.

// 4. Тест на создание Namespace с пустым описанием
// Входные данные: CreateNamespaceDto с пустым полем описания
// Ожидаемый результат: метод успешно создает Namespace с пустым описанием.

// 5. Тест на создание нескольких Namespace одновременно
// Входные данные: список CreateNamespaceDto с валидными данными для нескольких Namespace
// Ожидаемый результат: метод возвращает Flux<ReadNamespaceDto> с данными всех созданных Namespace.

// ========================= Тестирование методов User =========================

// 6. Тест на успешное создание пользователя
// Входные данные: корректный CreateUserDto с валидными данными (имя пользователя, пароль и т.д.)
// Ожидаемый результат: метод возвращает Mono<ReadUser Dto> с данными созданного пользователя.

// 7. Тест на создание пользователя с пустым именем пользователя
// Входные данные: CreateUserDto с пустым полем имени пользователя
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что имя пользователя не может быть пустым.

// 8. Тест на создание пользователя с пустым паролем
// Входные данные: CreateUserDto с пустым полем пароля
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что пароль не может быть пустым.

// 9. Тест на создание пользователя с уже существующим именем пользователя
// Входные данные: CreateUserDto с именем пользователя, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что имя пользователя уже занято.

// 10. Тест на создание пользователя с невалидным форматом имени пользователя
// Входные данные: CreateUserDto с именем пользователя, содержащим недопустимые символы
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что имя пользователя содержит недопустимые символы.

// 11. Тест на создание пользователя с невалидным форматом пароля
// Входные данные: CreateUserDto с паролем, который не соответствует требованиям безопасности (например, слишком короткий)
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что пароль не соответствует требованиям.

// 12. Тест на создание пользователя с пустыми связями (флаги, данные ситуации, библиотечные данные, пространства имен, привилегии)
// Входные данные: CreateUserDto с пустыми списками для всех связанных данных
// Ожидаемый результат: метод успешно создает пользователя без связанных данных.

// 13. Тест на обработку ошибок при сохранении пользователя в базе данных
// Входные данные: CreateUserDto с валидными данными, но имитировать ошибку при сохранении в репозитории (например, исключение базы данных)
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что произошла ошибка при сохранении пользователя.

// 14. Тест на успешное создание пользователя с заполненными связями
// Входные данные: CreateUserDto с валидными данными и заполненными списками для всех связанных данных
// Ожидаемый результат: метод успешно создает пользователя и устанавливает все связи.

// 15. Тест на создание нескольких пользователей одновременно
// Входные данные: список CreateUserDto с валидными данными для нескольких пользователей
// Ожидаемый результат: метод возвращает Flux<ReadUser Dto> с данными всех созданных пользователей.

// ========================= Тестирование методов Flag =========================

// 16. Тест на успешное создание флага
// Входные данные: корректный CreateFlagDto с валидными данными (название, логическое значение)
// Ожидаемый результат: метод возвращает Mono<ReadFlagDto> с данными созданного флага.

// 17. Тест на создание флага с пустым названием
// Входные данные: CreateFlagDto с пустым полем названия
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название не может быть пустым.

// 18. Тест на создание флага с уже существующим названием
// Входные данные: CreateFlagDto с названием, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название уже занято.

// ========================= Тестирование методов SituationData =========================

// 19. Тест на успешное создание ситуативных данных
// Входные данные: корректный CreateSituationDataDto с валидными данными (название, строковое и целочисленное значение)
// Ожидаемый результат: метод возвращает Mono<ReadSituationDataDto> с данными созданных ситуативных данных.

// 20. Тест на создание ситуативных данных с пустым названием
// Входные данные: CreateSituationDataDto с пустым полем названия
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название не может быть пустым.

// 21. Тест на создание ситуативных данных с уже существующим названием
// Входные данные: CreateSituationDataDto с названием, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название уже занято.

// ========================= Тестирование методов LibraryData =========================

// 22. Тест на успешное создание библиотечных данных
// Входные данные: корректный CreateLibraryDataDto с валидными данными (данные в формате JSON)
// Ожидаемый результат: метод возвращает Mono<ReadLibraryDataDto> с данными созданных библиотечных данных.

// ========================= Тестирование методов Privilege =========================

// 23. Тест на успешное создание привилегии
// Входные данные: корректный CreatePrivilegeDto с валидными данными (название)
// Ожидаемый результат: метод возвращает Mono<ReadPrivilegesDto> с данными созданной привилегии.

// 24. Тест на создание привилегии с пустым названием
// Входные данные: CreatePrivilegeDto с пустым полем названия
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название не может быть пустым.

// 25. Тест на создание привилегии с уже существующим названием
// Входные данные: CreatePrivilegeDto с названием, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название уже занято.

// ========================= Тестирование методов Node =========================

// 26. Тест на успешное создание узла
// Входные данные: корректный CreateNodeDto с валидными данными (название, тип, родительский узел)
// Ожидаемый результат: метод возвращает Mono<ReadNodeDto> с данными созданного узла.

// 27. Тест на создание узла с пустым названием
// Входные данные: CreateNodeDto с пустым полем названия
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название не может быть пустым.

// 28. Тест на создание узла с уже существующим названием
// Входные данные: CreateNodeDto с названием, которое уже существует в базе данных
// Ожидаемый результат: метод выбрасывает исключение с сообщением о том, что название уже занято.

// ========================= Тестирование уникальности и ограничений базы данных =========================

// 29. Тест на уникальность имени пользователя
// Входные данные: два CreateUserDto с одинаковым именем пользователя
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить второго пользователя с тем же именем.

// 30. Тест на уникальность названия флага
// Входные данные: два CreateFlagDto с одинаковым названием флага
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить второй флаг с тем же названием.

// 31. Тест на уникальность названия ситуативных данных
// Входные данные: два CreateSituationDataDto с одинаковым названием
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить вторые ситуативные данные с тем же названием.

// 32. Тест на уникальность названия привилегии
// Входные данные: два CreatePrivilegeDto с одинаковым названием
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить вторую привилегию с тем же названием.

// 33. Тест на уникальность названия узла
// Входные данные: два CreateNodeDto с одинаковым названием
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить второй узел с тем же названием.

// 34. Тест на уникальность названия пространства имен
// Входные данные: два CreateNamespaceDto с одинаковым названием
// Ожидаемый результат: метод выбрасывает исключение при попытке сохранить второе пространство имен с тем же названием.

}
