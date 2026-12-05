# ---- Build stage ----
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
# Hanya source Java/resources yang dibutuhkan Maven (frontend React lama tidak ikut)
COPY src/main ./src/main
RUN mvn -q -B -DskipTests package

# ---- Run stage ----
FROM eclipse-temurin:25-jre
WORKDIR /app

# Jalankan sebagai user non-root; folder data untuk database H2 default
RUN useradd --system --uid 1001 moodtune \
    && mkdir -p /app/data \
    && chown -R moodtune:moodtune /app
COPY --from=build --chown=moodtune:moodtune /app/target/*.jar app.jar
USER moodtune

# Batasi memori supaya muat di paket Render gratis (512 MB)
ENV JAVA_TOOL_OPTIONS="-Xmx320m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:+ExitOnOutOfMemoryError"

EXPOSE 8090
# Render mengisi PORT otomatis; application.properties sudah membaca ${PORT}
ENTRYPOINT ["java","-jar","app.jar"]
