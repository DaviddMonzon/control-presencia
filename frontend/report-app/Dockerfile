FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY frontend/report-app/pom.xml frontend/report-app/
COPY frontend/report-app/src frontend/report-app/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f frontend/report-app/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/frontend/report-app/target/report-app.jar app.jar
EXPOSE 8091
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8091 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
