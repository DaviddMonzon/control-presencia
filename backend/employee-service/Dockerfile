FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend/employee-service/pom.xml backend/employee-service/
COPY backend/employee-service/src backend/employee-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f backend/employee-service/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/employee-service/target/employee-service.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8080 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
