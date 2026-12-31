FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/skillproof.jar /app.jar
USER 1000
ENTRYPOINT ["java", "-jar", "/app.jar"]
