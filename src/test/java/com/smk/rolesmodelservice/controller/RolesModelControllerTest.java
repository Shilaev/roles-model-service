package com.smk.rolesmodelservice.controller;

import com.smk.rolesmodelservice.TestUtils;
import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.dto.FirstInitializationDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.LinkedEntities;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.CreatePrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.ReadPrivilegeToEntityDto;
import com.smk.rolesmodelservice.repository.roles_model.NamespaceRepository;
import com.smk.rolesmodelservice.repository.roles_model.NodeRepository;
import com.smk.rolesmodelservice.service.RolesModelLinkService;
import com.smk.rolesmodelservice.service.RolesModelService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RolesModelController")
@ActiveProfiles("develop")
@Execution(ExecutionMode.CONCURRENT)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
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
    @Autowired private RolesModelService rolesModelService;
    @Autowired private RolesModelLinkService rolesModelLinkService;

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
        CreateNamespaceDto testNamespaceDto = new CreateNamespaceDto(
                "test_namespace",
                "test_namespace"
        );
        testNamespace = namespaceRepository.save(new Namespace(testNamespaceDto.title(), testNamespaceDto.description())).block();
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
    @Autowired private NodeRepository nodeRepository;
    @Autowired private WebTestClient webClient;
    private String jwt = "";
    private Namespace testNamespace;

    @DisplayName("POST /roles-model/create/namespaceId - успешно создаёт namespaceId")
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

    @DisplayName("POST: /roles-model/create/node - успешно создаёт node")
    @Test void rolesModelCreateNodeTest() {
        CreateNodeDto createNodeDto = new CreateNodeDto(
                "testNode",
                "testType",
                null,
                testNamespace.getId()
        );

        ReadNodeDto actualResponse = webClient.post()
                .uri("roles-model/create/node")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(createNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadNodeDto.class)
                .getResponseBody()
                .blockFirst();

        // Проверяем поля с сущностью которая вернулась и сущность в базе
        assertThat(actualResponse).usingRecursiveComparison()
                .isEqualTo(nodeRepository.readNodeById(actualResponse.id()).block());
    }


        /*
    Создать RootNode, SubNode, SpareSubNode
    Создать RootPrivilege, SubNodePrivilege, SpareSubNodePrivilege
    RootPrivilege -> RootNode | SubNodePrivilege -> SubNode | SpareSubNodePrivilege -> SpareSubNode
    Создать Flag - useNodePrivilege
    Если useNodePrivilege, то при getUserPrivileges - user.Privileges + namespace.Privileges + node.Privileges
    Если !userNodePrivilege, то при getUserprivileges - user.Privileges
    */

    @DisplayName("Тест создания кастомного флага useNodePrivilege и его реализации")
    @Test void createUseNodeFlagTest() {
        //region nodes
        CreateNodeDto rootNodeDto = new CreateNodeDto(
                "rootNode",
                "Root",
                null,
                testNamespace.getId()
        );
        ReadNodeDto rootNode = webClient.post()
                .uri("roles-model/create/node")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(rootNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadNodeDto.class)
                .getResponseBody()
                .blockFirst();

        CreateNodeDto subNodeDto = new CreateNodeDto(
                "subNodeDto",
                "Child",
                rootNode.id(),
                testNamespace.getId()
        );
        ReadNodeDto subNode = webClient.post()
                .uri("roles-model/create/node")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(subNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadNodeDto.class)
                .getResponseBody()
                .blockFirst();

        CreateNodeDto spareSubNodeDto = new CreateNodeDto(
                "spareSubNodeDto",
                "Child",
                rootNode.id(),
                testNamespace.getId()
        );
        ReadNodeDto spareSubNode = webClient.post()
                .uri("roles-model/create/node")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(spareSubNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadNodeDto.class)
                .getResponseBody()
                .blockFirst();
        //endregion

        //region privileges
        CreatePrivilegeDto rootPrivilegeDto = new CreatePrivilegeDto(
                "root-privilege",
                testNamespace.getId()
        );
        ReadPrivilegeDto rootPrivilege = webClient.post()
                .uri("roles-model/create/privilege")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(rootPrivilegeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeDto.class)
                .getResponseBody()
                .blockFirst();

        CreatePrivilegeDto subNodePrivilegeDto = new CreatePrivilegeDto(
                "sub-node-privilege",
                testNamespace.getId()
        );
        ReadPrivilegeDto subNodePriviilege = webClient.post()
                .uri("roles-model/create/privilege")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(subNodePrivilegeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeDto.class)
                .getResponseBody()
                .blockFirst();

        CreatePrivilegeDto spareSubNodePrivilegeDto = new CreatePrivilegeDto(
                "spare-sub-node-privilege",
                testNamespace.getId()
        );
        ReadPrivilegeDto spareSubNodePrivilege = webClient.post()
                .uri("roles-model/create/privilege")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(spareSubNodePrivilegeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeDto.class)
                .getResponseBody()
                .blockFirst();

        CreatePrivilegeDto userPrivilegeDto = new CreatePrivilegeDto(
                "user-privilege",
                testNamespace.getId()
        );
        ReadPrivilegeDto userPrivilege = webClient.post()
                .uri("roles-model/create/privilege")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(userPrivilegeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeDto.class)
                .getResponseBody()
                .blockFirst();
        //endregion

        //region link privileges
        CreatePrivilegeToEntityDto rootPrivilegeToRootNodeDto = new CreatePrivilegeToEntityDto(
                rootPrivilege.id(),
                rootNode.id(),
                DBEntityType.Node
        );
        ReadPrivilegeToEntityDto rootPrivilegeToRootNode = webClient.post()
                .uri("roles-model/create/privilege-link")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(rootPrivilegeToRootNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeToEntityDto.class)
                .getResponseBody()
                .blockFirst();

        CreatePrivilegeToEntityDto subNodePrivilegeToSubNodeDto = new CreatePrivilegeToEntityDto(
                subNodePriviilege.id(),
                subNode.id(),
                DBEntityType.Node
        );
        ReadPrivilegeToEntityDto subNodePrivilegeToSubNode = webClient.post()
                .uri("roles-model/create/privilege-link")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(subNodePrivilegeToSubNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeToEntityDto.class)
                .getResponseBody()
                .blockFirst();

        CreatePrivilegeToEntityDto spareSubNodePrivilegeToSpareSubNodeDto = new CreatePrivilegeToEntityDto(
                spareSubNodePrivilege.id(),
                spareSubNode.id(),
                DBEntityType.Node
        );
        ReadPrivilegeToEntityDto spareSubNodePrivilegeToSpareSubNode = webClient.post()
                .uri("roles-model/create/privilege-link")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(spareSubNodePrivilegeToSpareSubNodeDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeToEntityDto.class)
                .getResponseBody()
                .blockFirst();
        //endregion

        //region flags
        CreateFlagDto useNodePrivilegeFlagDto = new CreateFlagDto("useNodePrivilege", testNamespace.getId());
        ReadFlagDto useNodePrivilegeFlag = webClient.post()
                .uri("roles-model/create/flag")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(useNodePrivilegeFlagDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadFlagDto.class)
                .getResponseBody()
                .blockFirst();
        //endregion

        //region user
        CreateUserDto testUserDto = new CreateUserDto(
                "user",
                "user",
                true,
                null,
                null,
                false,
                null,
                null,
                List.of(new LinkedEntities(
                        testNamespace.getId(),
                        Map.of(useNodePrivilegeFlag.id(), true),
                        null,
                        null,
                        List.of(userPrivilege.id()),
                        List.of(subNode.id())
                ))
        );
        ReadUserDto testUser = webClient.post()
                .uri("roles-model/create/user")
                .contentType(MediaType.APPLICATION_JSON)
                .header("jwt", jwt)
                .bodyValue(testUserDto)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadUserDto.class)
                .getResponseBody()
                .blockFirst();
        //endregion

        assertThat(rootNode).usingRecursiveComparison().isEqualTo(rolesModelService.getNodeById(rootNode.id()).block());
        assertThat(subNode).usingRecursiveComparison().isEqualTo(rolesModelService.getNodeById(subNode.id()).block());
        assertThat(spareSubNode).usingRecursiveComparison().isEqualTo(rolesModelService.getNodeById(spareSubNode.id()).block());

        assertThat(rootPrivilege).usingRecursiveComparison().isEqualTo(rolesModelService.getPrivilegeById(rootPrivilege.id()).block());
        assertThat(subNodePriviilege).usingRecursiveComparison().isEqualTo(rolesModelService.getPrivilegeById(subNodePriviilege.id()).block());
        assertThat(spareSubNodePrivilege).usingRecursiveComparison().isEqualTo(rolesModelService.getPrivilegeById(spareSubNodePrivilege.id()).block());

        assertThat(rootPrivilegeToRootNode).usingRecursiveComparison().isEqualTo(rolesModelLinkService.readPrivilegeToEntityById(rootPrivilege.id(), rootNode.id()).block());
        assertThat(subNodePrivilegeToSubNode).usingRecursiveComparison().isEqualTo(rolesModelLinkService.readPrivilegeToEntityById(subNodePriviilege.id(), subNode.id()).block());
        assertThat(spareSubNodePrivilegeToSpareSubNode).usingRecursiveComparison().isEqualTo(rolesModelLinkService.readPrivilegeToEntityById(spareSubNodePrivilege.id(), spareSubNode.id()).block());

        assertThat(useNodePrivilegeFlag).usingRecursiveComparison().isEqualTo(rolesModelService.getFlagById(useNodePrivilegeFlag.id()).block());

        assertThat(testUser).usingRecursiveComparison().isEqualTo(rolesModelService.getUserById(testUser.id()).block());

        //region basic logic
        ReadUserDto readTestUser = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("roles-model/read/user-by-id")
                        .queryParam("id", testUser.id())
                        .build())
                .header("jwt", jwt)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ReadUserDto.class)
                .returnResult()
                .getResponseBody();

//
//        ReadPrivilegeDto readUserPrivileges = null;
//        if (readTestUser.linkedEntities().getFirst().userFlags().containsKey(useNodePrivilegeFlag.id()) && readTestUser.linkedEntities().getFirst().userFlags().get(useNodePrivilegeFlag.id()).equals(true)) {
//            readUserPrivileges = webClient.get()
//                    .uri(uriBuilder -> uriBuilder
//                            .path("roles-model/read/privileges-by-entity-id")
//                            .queryParam("entityId", rootNode.id())
//                            .build())
//                    .header("jwt", jwt)
//                    .exchange()
//                    .expectStatus().isOk()
//                    .returnResult(ReadPrivilegeDto.class)
//                    .getResponseBody()
//                    .blockFirst();
//            System.out.println(readUserPrivileges);
//        }


        List<ReadPrivilegeDto> rootNodePrivileges = rolesModelService.getPrivilegesByEntityId(rootNode.id()).collectList().block();
        List<ReadPrivilegeDto> readUserPrivileges = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("roles-model/read/privileges-by-entity-id")
                        .queryParam("entityId", rootNode.id())
                        .build())
                .header("jwt", jwt)
                .exchange()
                .expectStatus().isOk()
                .returnResult(ReadPrivilegeDto.class)
                .getResponseBody()
                .collectList()
                .block();


        assertThat(readUserPrivileges).usingRecursiveComparison().isEqualTo(rootNodePrivileges);


        //endregion
    }
}
