FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/schedule-service-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
