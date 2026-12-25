# Runtime image. Build the jar first with `mvn -DskipTests package` from the repo root.
# Build context is the repository root (see docker-compose.yml).
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY order-svc/target/order-svc-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
