FROM eclipse-temurin:25-jre
LABEL authors="Daniel Kayque"

WORKDIR /app

COPY build/libs/clt-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
