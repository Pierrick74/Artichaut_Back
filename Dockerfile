FROM maven:3-eclipse-temurin-21-alpine

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

WORKDIR /app

RUN cp /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]