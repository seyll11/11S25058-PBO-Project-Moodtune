# ---- Build stage ----
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---- Run stage ----
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Batasi memori supaya muat di paket Render gratis (512 MB)
ENV JAVA_TOOL_OPTIONS="-Xmx320m -XX:+UseSerialGC -XX:TieredStopAtLevel=1"

EXPOSE 8090
# Render mengisi PORT otomatis; application.properties sudah membaca ${PORT}
ENTRYPOINT ["java","-jar","app.jar"]
