FROM eclipse-temurin:21-jdk-alpine-3.21

RUN apk update && \
    apk add --no-cache inotify-tools

COPY mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml pom.xml

RUN ./mvnw dependency:go-offline

WORKDIR /app
