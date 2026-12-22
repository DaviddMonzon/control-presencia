FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY frontend/clocking-app/pom.xml frontend/clocking-app/
COPY frontend/clocking-app/src frontend/clocking-app/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f frontend/clocking-app/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/frontend/clocking-app/target/clocking-app.jar app.jar
EXPOSE 8090
HEALTHCHECK --interval=5s --timeout=5s --retries=20 CMD ["bash", "-c", "exec 3<>/dev/tcp/localhost/8090 && printf 'GET /health HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q ' 200 ' <&3"]
ENTRYPOINT ["java", "-jar", "app.jar"]
