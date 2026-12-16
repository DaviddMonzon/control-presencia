FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/employee-service-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
