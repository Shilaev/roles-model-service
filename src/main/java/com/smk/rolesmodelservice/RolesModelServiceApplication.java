package com.smk.rolesmodelservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@SpringBootApplication
@EnableR2dbcRepositories
public class RolesModelServiceApplication {

    public static void main(String[] args) throws FileNotFoundException {
        SpringApplication.run(RolesModelServiceApplication.class, args);
    }

}
