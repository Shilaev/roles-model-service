package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.AntPathMatcher;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("JWT")
@Execution(ExecutionMode.CONCURRENT)
class JwtTest {
    private static final Logger log = LoggerFactory.getLogger(JwtTest.class); // Логгер для вывода информации
    @Autowired private JwtMarshallerService jwtMarshallerService; // Сервис для работы с JWT

    @DisplayName("serialize()")
    @Test void SerializeShouldGenerateJwtString() {
        // Создание объекта JwtDto с тестовыми данными
        JwtDto jwtDto = new JwtDto(
                UUID.randomUUID(), // Уникальный идентификатор
                "jwtDto_test_username", // Имя пользователя
                List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()), // Список идентификаторов
                List.of("ui4vs"), // Название сервиса
                ZonedDateTime.now(), // Время создания
                ZonedDateTime.now().plusYears(15) // Время истечения
        );

        // Сериализация объекта JwtDto в строку JWT
        String jwt = jwtMarshallerService.serialize(jwtDto);

        // Логирование сгенерированного JWT
        log.info("generated jwt:[{}]", jwt);
        // Проверка, что сгенерированный JWT не пустой
        assertThat(jwt).isNotBlank();
    }

    @DisplayName("deserialize()")
    @Test void DeserializeShouldConvertJwtToJwtDtoCorrectly() {
        // Создание объекта JwtDto с тестовыми данными
        JwtDto jwtDto = new JwtDto(
                UUID.randomUUID(), // Уникальный идентификатор
                "jwtDto_test_username", // Имя пользователя
                List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()), // Список идентификаторов
                List.of("service_name_test, service_name_test2"), // Название сервиса
                ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS), // Время создания
                ZonedDateTime.now().plusDays(15).truncatedTo(ChronoUnit.SECONDS) // Время истечения
        );

        // Сериализация объекта JwtDto в строку JWT
        String jwt = jwtMarshallerService.serialize(jwtDto);

        // Десериализация строки JWT обратно в объект JwtDto
        JwtDto deserializedJwt = jwtMarshallerService.deserialize(jwt);

        // Логирование десериализованного объекта JwtDto
        log.info("deserializedJwt:[{}]", deserializedJwt.toString());
        // Проверка, что десериализованный объект равен исходному объекту
        assertThat(deserializedJwt).usingRecursiveComparison().isEqualTo(jwtDto);
    }

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Test void pathMatcher() {
//        assertThat(antPathMatcher.match("*", "/secured-info/api")).isFalse();
        assertThat(antPathMatcher.match("/secured-info/**", "/secured-info/api")).isTrue();
//        assertThat(antPathMatcher.match("**/**", "/secured-info/api")).isFalse();



//        assertThat(antPathMatcher.match("/**/**", "/secured-info/api")).isTrue();
    }

    // План тестирования для JWT

    // 1. Тест на проверку корректного expired

}
