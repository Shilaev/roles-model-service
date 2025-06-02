package com.smk.rolesmodelservice.service.db;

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

    /**
     * Создать новый Namespace.
     *
     * @param dto DTO с данными для создания нового Namespace.
     * @return Mono с созданным Namespace.
     */
    public Mono<Namespace> saveNamespace(CreateNamespaceDto dto) {
        return namespaceRepository.save(new Namespace(dto.title(), dto.description()))
                .onErrorMap(e -> new RuntimeException("Error saving namespace", e));
    }

    /**
     * Создать несколько новых Namespace.
     *
     * @param dtoList Список DTO с данными для создания новых Namespace.
     * @return Flux с созданными Namespace.
     */
    public Flux<Namespace> saveNamespaces(List<CreateNamespaceDto> dtoList) {
        return Flux.concat(dtoList.stream()
                        .map(this::saveNamespace)
                        .toList())
                .onErrorMap(e -> new RuntimeException("Error saving namespaces", e));
    }

    /**
     * Вычитать Namespace по ID.
     *
     * @param id ID Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> readNamespace(UUID id) {
        return namespaceRepository.readNamespaceById(id);
    }

    /**
     * Вычитать Namespace по заголовку.
     *
     * @param title Заголовок Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> readNamespace(String title) {
        return namespaceRepository.readNamespaceByTitle(title);
    }

    /**
     * Обновить существующий Namespace.
     *
     * @param updates DTO с данными для обновления Namespace.
     * @return Mono с обновленным DTO Namespace.
     */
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

}
