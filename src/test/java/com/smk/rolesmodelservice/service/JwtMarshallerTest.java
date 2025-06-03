package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.dto.JwtDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
@DisplayName("JwtMarshaller")
@Execution(ExecutionMode.CONCURRENT)
class JwtMarshallerTest {

    private static final Logger log = LoggerFactory.getLogger(JwtMarshallerTest.class);
    @Autowired private JwtMarshaller jwtMarshaller;

    @DisplayName("serialize()")
    @Test void SerializeShouldGenerateJwtString() {
        JwtDto jwtDto = new JwtDto(
                UUID.randomUUID(),
                "jwtDto_test_username",
                List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()),
                "service_name_test",
                ZonedDateTime.now(),
                ZonedDateTime.now().plusDays(15)
        );
        String jwt = jwtMarshaller.serialize(jwtDto);

        log.info("generated jwt:[{}]", jwt);
        assertThat(jwt).isNotBlank();
    }

    @DisplayName("deserialize()")
    @Test void DeserializeShouldConvertJwtToJwtDtoCorrectly() {
        JwtDto jwtDto = new JwtDto(
                UUID.randomUUID(),
                "jwtDto_test_username",
                List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID()),
                "service_name_test",
                ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                ZonedDateTime.now().plusDays(15).truncatedTo(ChronoUnit.SECONDS)
        );
        String jwt = jwtMarshaller.serialize(jwtDto);

        JwtDto deserializedJwt = jwtMarshaller.deserialize(jwt);

        log.info("deserializedJwt:[{}]", deserializedJwt.toString());
        assertThat(deserializedJwt).usingRecursiveComparison().isEqualTo(jwtDto);
    }

}