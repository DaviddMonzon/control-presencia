FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/presence-service-*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
