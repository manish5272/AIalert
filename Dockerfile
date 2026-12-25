FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/aialert.jar app.jar
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-XX:+UseSerialGC","-jar","/app.jar"]
