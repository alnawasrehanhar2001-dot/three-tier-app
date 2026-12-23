# ---- Build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
# Tests run outside the image build (mvn verify); the integration test needs Docker.
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests
# Split into layers so that a code change does not re-ship the dependencies.
RUN java -Djarmode=tools -jar target/app.jar extract --layers --destination extracted

# ---- Run ----
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
