FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
RUN echo '<settings><mirrors><mirror><id>google</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > settings.xml
COPY pom.xml .
COPY src ./src
RUN mvn -s settings.xml -B -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/aialert.jar app.jar
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-XX:+UseSerialGC","-jar","/app.jar"]
