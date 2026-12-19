FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend/assignment-service/pom.xml backend/assignment-service/
COPY backend/assignment-service/src backend/assignment-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f backend/assignment-service/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/assignment-service/target/assignment-service.jar app.jar
EXPOSE 8082
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8082 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
