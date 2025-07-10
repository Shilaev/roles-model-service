FROM openjdk:21-jdk-slim AS builder

ARG srv_container_name
ARG srv_version
ARG srv_condition
ARG srv_port
ARG timezone

WORKDIR /roles-model-service

# Скопировать исходники из контекста
COPY src ./src/
COPY gradle ./gradle/
COPY gradlew ./
COPY build.gradle ./
COPY settings.gradle ./

RUN echo "Container Name: ${srv_container_name}"
RUN echo "Version: ${srv_version}"
RUN echo "Condition: ${srv_condition}"

# Сделать gradlew исполняемым
RUN chmod +x ./gradlew

# Запускаем сборку
RUN /bin/sh ./gradlew build -x test --info \
        -PjdkVersion="${srv_version}" \
        -PappPort="${srv_port}" \
        -Dtimezone="${timezone}" \
        -PappName="${srv_container_name}" \
        -PappVersion="${srv_version}" \
        -PversionStatus="${srv_condition}"

RUN ls -l /roles-model-service/build/libs/

FROM openjdk:21-jdk-slim

WORKDIR /roles-model-service

ARG srv_container_name
ARG srv_version
ARG srv_condition

COPY --from=builder /roles-model-service/build/libs/${srv_container_name}-${srv_version}-${srv_condition}.jar roles-model-service.jar

CMD ["java", "-jar", "roles-model-service.jar"]
