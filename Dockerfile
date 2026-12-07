# Build the Spring Boot jar, then run it on a JRE-only image.
FROM eclipse-temurin:21-jdk AS build

WORKDIR /src

COPY backend/mvnw mvnw
COPY backend/.mvn .mvn
COPY backend/pom.xml pom.xml
COPY backend/src src
COPY frontend/ src/main/resources/static/

RUN chmod +x mvnw \
    && ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system shortly \
    && useradd --system --gid shortly --home-dir /app shortly \
    && chown shortly:shortly /app

COPY --from=build --chown=shortly:shortly /src/target/backend-*.jar /app/app.jar

USER shortly

EXPOSE 8080

ENV PORT=8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
