package com.smk.rolesmodelservice.configuration;

import com.smk.rolesmodelservice.configuration.password_encoder.BCryptPasswordEncoder;
import com.smk.rolesmodelservice.configuration.password_encoder.PasswordEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    @Bean PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
