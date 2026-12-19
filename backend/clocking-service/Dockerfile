FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend/clocking-service/pom.xml backend/clocking-service/
COPY backend/clocking-service/src backend/clocking-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f backend/clocking-service/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/clocking-service/target/clocking-service.jar app.jar
EXPOSE 8083
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8083 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
