FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN apk add --no-cache maven && \
    mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -g 1001 promptvault && \
    adduser -u 1001 -G promptvault -s /bin/sh -D promptvault

COPY --from=build /app/target/*.jar app.jar

RUN mkdir -p /app/data && chown -R promptvault:promptvault /app

USER promptvault

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]