package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("roles-model")
@RequiredArgsConstructor
public class RolesModelController {

    @PostMapping("secured-info")
    private ResponseEntity<Flux<String>> postSecuredInfo(@Valid @RequestBody CreateNamespaceDto dto) {
        return ResponseEntity.ok().body(Flux.just("Hello World!" + dto.toString()));
    }

//    @PostMapping("create-services")
//    private ResponseEntity<Flux<Service>> createServices(@Valid @RequestBody List<ServiceDto> serviceDtoList) {
//        Flux<Service> createdServices = Flux.fromIterable(serviceDtoList)
//                .flatMap(serviceDto -> template.insert(Service.class)
//                        .using(new Service(
//                                UUID.randomUUID(),
//                                serviceDto.title(),
//                                serviceDto.description())
//                        )
//                );
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdServices);
//    }

}
