package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.dto.namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.repository.NamespaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class NamespaceService {
    private final R2dbcEntityTemplate template;
    private final NamespaceRepository namespaceRepository;

    //region namespace
    public Mono<Namespace> saveNamespace(CreateNamespaceDto dto) {
        return namespaceRepository.save(new Namespace(dto.title(), dto.description()))
                .onErrorMap(e -> new RuntimeException("Error saving namespace", e));
    }

    public Flux<Namespace> saveNamespaces(List<CreateNamespaceDto> dtoList) {
        List<Namespace> namespaceList = dtoList.stream()
                .map(dto -> new Namespace(dto.title(), dto.description()))
                .toList();

        return namespaceRepository.saveAll(namespaceList)
                .onErrorMap(e -> new RuntimeException("Error saving namespaces", e));
    }

    // Вычитать сервис
    //   Вывести только информацию о сущности
    //   Возможно вывести доп информацию о кол-ве нод, пользователей и так далее
    public Mono<ReadNamespaceDto> readNamespace(UUID id) {
        return namespaceRepository.readNamespaceById(id);
    }

    public Mono<ReadNamespaceDto> readNamespace(String title) {
        return namespaceRepository.readNamespaceByTitle(title);
    }

    public Mono<ReadNamespaceDto> updateNamespace(UpdateNamespaceDto updates) {
        return namespaceRepository.readNamespaceById(updates.id())
                .switchIfEmpty(Mono.error(new RuntimeException("Namespace not found")))
                .flatMap(namespace -> namespaceRepository.save(new Namespace(
                                updates.id(),
                                !updates.title().isBlank() && !updates.title().equals(namespace.title()) ?
                                        updates.title() : namespace.title(),
                                !updates.description().isBlank() && !updates.description().equals(namespace.description()) ?
                                        updates.description() : namespace.description()
                        ))
                ).map(updatedNamespace -> new ReadNamespaceDto(updatedNamespace.getId(), updatedNamespace.getTitle(), updatedNamespace.getDescription()));
    }


    // Удалить пространство имен
    //   При удалении сервиса не нужно удалять сущности, связанные с ним,
    //   я думаю просто нужно сделать его inactive, то есть добавить всем сущностям поле inactive=true
    //   чтобы исключить их из поиска, но пусть они будут в базе, мало ли что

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
