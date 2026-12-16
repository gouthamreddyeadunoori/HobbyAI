
# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src
RUN for attempt in 1 2 3 4 5; do \
      mvn -B -U clean package -DskipTests && break; \
      if [ "$attempt" -eq 5 ]; then exit 1; fi; \
      echo "Maven download failed. Retrying in $((attempt * 15)) seconds..."; \
      sleep $((attempt * 15)); \
    done
# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --system --uid 10001 appuser

COPY --from=build /app/target/*.jar app.jar

USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
