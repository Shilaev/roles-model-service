package com.smk.rolesmodelservice;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Setter @Getter
public class ServiceConfig {
    private List<Map<String, Permissions>> services;

    @Setter @Getter
    public static class Permissions {
        private String privilege;
        private String accessPoints;
    }
}