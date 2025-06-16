package com.smk.rolesmodelservice;

import com.smk.rolesmodelservice.exception_handling.handler.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import java.io.FileNotFoundException;

@SpringBootApplication
@EnableR2dbcRepositories
@Import(GlobalExceptionHandler.class)
public class RolesModelServiceApplication {

    public static void main(String[] args) throws FileNotFoundException {
        SpringApplication.run(RolesModelServiceApplication.class, args);
    }

}
