FROM gradle:8-jdk21 AS build
WORKDIR /app
COPY --chown=gradle:gradle . .

RUN gradle build -x test --no-daemon


FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]