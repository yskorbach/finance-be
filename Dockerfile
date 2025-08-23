# ---- Build stage ----
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /app

# Zaciągnięcie zależności do cache
COPY pom.xml .
RUN mvn -q -B -e dependency:go-offline

# Budowa aplikacji
COPY src ./src
ARG SKIP_TESTS=true
RUN mvn -q -B -e package -DskipTests=${SKIP_TESTS}

# ---- Runtime stage ----
FROM eclipse-temurin:21-jre-alpine
# Bezpieczniejsze uruchamianie (nie-root)
RUN addgroup -S app && adduser -S app -G app
USER app

WORKDIR /app
# Skopiuj JAR z etapu build
COPY --from=build /app/target/*-SNAPSHOT.jar app.jar

# Opcjonalne flagi JVM (możesz nadpisać w docker compose)
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
