package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.data.roles_model.Node;
import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.data.roles_model_link.EntityNamespace;
import com.smk.rolesmodelservice.dto.namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.UpdateNamespaceDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.data.relational.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RolesModelService {
    private final R2dbcEntityTemplate template;
    //region namespace

    public Mono<Namespace> saveNamespace(CreateNamespaceDto dto) {
        return template.insert(Namespace.class)
                .using(new Namespace(
                        dto.title(),
                        dto.description()
                ));
    }

    public Flux<Namespace> saveNamespaces(List<CreateNamespaceDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(dto -> template.insert(Namespace.class)
                        .using(new Namespace(
                                dto.title(),
                                dto.description()
                        ))
                );
    }

    // Вычитать сервис
    //   Вывести только информацию о сущности
    //   Возможно вывести доп информацию о кол-ве нод, пользователей и так далее
    public Mono<ReadNamespaceDto> readNamespace(UUID id) {
        return template.select(Namespace.class)
                .matching(Query.query(Criteria.where("id").is(id))).one()
                .map(namespace ->
                        new ReadNamespaceDto(
                                namespace.getId(),
                                namespace.getTitle(),
                                namespace.getDescription())
                );
    }

    public Mono<ReadNamespaceDto> readNamespace(String title) {
        return template.select(Namespace.class)
                .matching(Query.query(Criteria.where("title").is(title))).one()
                .map(namespace ->
                        new ReadNamespaceDto(
                                namespace.getId(),
                                namespace.getTitle(),
                                namespace.getDescription())
                );
    }

    public Mono<ReadNamespaceDto> updateNamespace(UpdateNamespaceDto updates) {
        return readNamespace(updates.id())
                .flatMap(existingNamespace -> {
                    // Проверка на существование пространства имен
                    if (existingNamespace == null) {
                        return Mono.error(new RuntimeException("Namespace not found"));
                    }

                    // Обновление заголовка
                    if ((!updates.title().isBlank() && !updates.title().equals(existingNamespace.title()))
                    ) {
                        template.update(Namespace.class)
                                .matching(Query.query(Criteria.where("id").is(updates.id())))
                                .apply(Update.update("title", updates.title()));
                    }

                    // Обновление описания
                    if ((!updates.description().isBlank() && !updates.description().equals(existingNamespace.description()))) {
                        template.update(Namespace.class)
                                .matching(Query.query(Criteria.where("id").is(updates.id())))
                                .apply(Update.update("description", updates.description()));
                    }

                    // Возвращаем обновленный объект
                    return readNamespace(updates.id());
                });
    }


    // Удалить пространство имен
    //   При удалении сервиса не нужно удалять сущности, связанные с ним,
    //   я думаю просто нужно сделать его inactive, то есть добавить всем сущностям поле inactive=true
    //   чтобы исключить их из поиска, но пусть они будут в базе, мало ли что
    public void deleteNamespace(UUID id) {
        // Добавляем поле inactive для всех сущностей, связанных с Namespace
//        template.select(User.class).matching(Query.query(Criteria.where("id").is(
//                        template.select(EntityNamespace.class).matching(Query.query(Criteria.where(
//                                "namespaceId").is(id))).one().block().getEntityId()
//                )));

//        template.select(Privilege.class);
//        template.select(Node.class);

        // Удаляем сущность Namespace из базы
        template.delete(Namespace.class)
                .matching(Query.query(Criteria.where("id").is(id)));


    }

    //endregion namespace

    //region node
    //endregion node

    //region privilege
    //endregion privilege

    //region user
    //endregion user

    //region flag
    //endregion flag

    //region situation_data
    //endregion situation_data

    //region library_data
    //endregion library_data
}
