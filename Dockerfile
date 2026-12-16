# syntax=docker/dockerfile:1

FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app

RUN groupadd --system fintrack && \
    useradd --system --gid fintrack --create-home fintrack

COPY --from=build /app/target/*.jar app.jar
RUN chown fintrack:fintrack app.jar

USER fintrack

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
