package com.smk.rolesmodelservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

import java.io.FileNotFoundException;

@SpringBootApplication
@EnableR2dbcRepositories
public class RolesModelServiceApplication {

    public static void main(String[] args) throws FileNotFoundException {
        SpringApplication.run(RolesModelServiceApplication.class, args);
    }

}
