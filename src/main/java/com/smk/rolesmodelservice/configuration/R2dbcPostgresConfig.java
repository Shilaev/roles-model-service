package com.smk.rolesmodelservice.configuration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smk.rolesmodelservice.data.DBEntityType;
import io.r2dbc.postgresql.codec.Json;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.PostgresDialect;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Configuration @Slf4j
@RequiredArgsConstructor
public class R2dbcPostgresConfig {
    private final ObjectMapper objectMapper;

    @Bean
    public R2dbcCustomConversions customConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new JsonToJsonNodeConverter(objectMapper));
        converters.add(new JsonNodeToJsonConverter(objectMapper));
        converters.add(new VarcharToEntityTypeConverter());
        converters.add(new EntityTypeToVarcharConverter());
        return R2dbcCustomConversions.of(PostgresDialect.INSTANCE, converters);
    }

    @ReadingConverter
    static class JsonToJsonNodeConverter implements Converter<Json, JsonNode> {

        private final ObjectMapper objectMapper;

        public JsonToJsonNodeConverter(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        @Override
        public JsonNode convert(Json json) {
            try {
                return objectMapper.readTree(json.asString());
            } catch (IOException e) {
                R2dbcPostgresConfig.log.error("Problem while parsing JSON: {}", json, e);
            }
            return objectMapper.createObjectNode();
        }
    }

    @WritingConverter
    static class JsonNodeToJsonConverter implements Converter<JsonNode, Json> {

        private final ObjectMapper objectMapper;

        public JsonNodeToJsonConverter(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        @Override
        public Json convert(JsonNode source) {
            try {
                return Json.of(objectMapper.writeValueAsString(source));
            } catch (JsonProcessingException e) {
                R2dbcPostgresConfig.log.error("Error occurred while serializing map to JSON: {}", source, e);
            }
            return Json.of("");
        }
    }

    @ReadingConverter
    static class VarcharToEntityTypeConverter implements Converter<String, DBEntityType> {
        @Override
        public DBEntityType convert(String varcharEntityType) {
            try {
                return DBEntityType.valueOf(varcharEntityType);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid entity_type: " + varcharEntityType, e);
            }
        }

    }

    @WritingConverter
    class EntityTypeToVarcharConverter implements Converter<DBEntityType, String> {
        @Override public String convert(DBEntityType DBEntityType) {
            return DBEntityType.name();
        }
    }

}
