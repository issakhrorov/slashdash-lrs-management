# Stage 1: Build
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# 1. Copy dependency structures first
COPY gradle gradle
COPY gradlew .
COPY gradlew.bat .
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY gradle.properties .

# 2. Pre-fetch dependencies and plugins safely using a non-failing build dry-run
RUN ./gradlew build -x test --no-daemon -Dorg.gradle.jvmargs="-Xmx1g" || true

# 3. Copy the source code and build the production JAR
COPY src src
RUN ./gradlew bootJar -x test --no-daemon -Dorg.gradle.jvmargs="-Xmx1g"


# Stage 2: Run
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 1. Создаем пользователя и группу
RUN addgroup -S spring && adduser -S spring -G spring

# 2. Явно создаем нужную приложению папку данных
RUN mkdir -p /app/data

# 3. Передаем права на ВСЮ рабочую директорию пользователю spring
RUN chown -R spring:spring /app

# 4. Переключаемся на безопасного пользователя
USER spring:spring

COPY --from=build /workspace/build/libs/*.jar /app/app.jar

ENTRYPOINT ["java", \
            "-XX:MaxRAMPercentage=75.0", \
            "-XX:+ExitOnOutOfMemoryError", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", "/app/app.jar"]
EXPOSE 8080
