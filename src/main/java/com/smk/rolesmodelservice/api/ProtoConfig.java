package com.smk.rolesmodelservice.api;

import com.smk.roles_model_service.Api;
import com.smk.roles_model_service.DBApiGrpc;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.service.RolesModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProtoConfig extends DBApiGrpc.DBApiImplBase {

    private final RolesModelService rolesModelService;

    @Override
    public void createNamespace(Api.Namespace request, io.grpc.stub.StreamObserver<Api.Namespace> responseObserver) {
        // Создаем пространство имен асинхронно
        Mono<ReadNamespaceDto> savedNamespace = rolesModelService.createNamespace(new CreateNamespaceDto(request.getTitle(), request.getDescription()));

        // Подписываемся на результат
        savedNamespace.subscribe(namespace -> {
                    // Создаем ответ на основе результата
                    Api.Namespace response = Api.Namespace.newBuilder()
                            .setTitle(namespace.title())
                            .setDescription(namespace.description())
                            .build();
                    // Отправляем ответ клиенту
                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                },
                responseObserver::onError
        );
    }


}
