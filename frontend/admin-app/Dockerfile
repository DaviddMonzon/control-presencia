FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY frontend/admin-app/pom.xml frontend/admin-app/
COPY frontend/admin-app/src frontend/admin-app/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f frontend/admin-app/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/frontend/admin-app/target/admin-app.jar app.jar
EXPOSE 8092
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8092 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
