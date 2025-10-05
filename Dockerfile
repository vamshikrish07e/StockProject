
FROM openjdk:21-jdk-slim

COPY target/StockProject-0.0.1-SNAPSHOT.jar app.jar

# Command to run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]
