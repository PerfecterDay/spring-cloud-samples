# Runtime image. Build the jar first with `mvn -DskipTests package` from the repo root.
# Build context is the repository root (see docker-compose.yml).
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY order-gateway/target/order-gateway-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
