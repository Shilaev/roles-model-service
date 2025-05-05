package com.smk.rolesmodelservice.api;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("project")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TestApi {

    @PostMapping(value = "/data_blablalba")
    private Mono<String> getData(){
        return Mono.just("Data sample");
    }

}
