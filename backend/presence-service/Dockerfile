FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend/presence-service/pom.xml backend/presence-service/
COPY backend/presence-service/src backend/presence-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f backend/presence-service/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/presence-service/target/presence-service.jar app.jar
EXPOSE 8084
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8084 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
