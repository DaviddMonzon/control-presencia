FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/assignment-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
