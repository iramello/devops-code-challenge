## Multi-stage Dockerfile
# Builder: build the fat jar with Maven
FROM maven:3.8.8-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY pom.xml .
COPY src ./src

# Build without running tests to speed local iteration; CI can run tests separately
RUN mvn -B -DskipTests clean package

## Runtime: minimal JRE image
FROM eclipse-temurin:17-jre-jammy
RUN groupadd -r app && useradd -r -g app app
WORKDIR /app

# Reduce image size by copying only the jar
COPY --from=builder /workspace/target/ticket-service-1.0.0.jar /app/app.jar

USER app
EXPOSE 8080
ENTRYPOINT ["java","-Xms256m","-Xmx512m","-jar","/app/app.jar"]
