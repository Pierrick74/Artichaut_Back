FROM maven:3-eclipse-temurin-21-alpine

WORKDIR /build

COPY pom.xml .
COPY src ./src
COPY keystore.jks .

RUN mvn clean package -DskipTests


WORKDIR /app


EXPOSE 8080




ENTRYPOINT ["java", "-jar", "app.jar"]

