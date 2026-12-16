FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/clocking-service-*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
