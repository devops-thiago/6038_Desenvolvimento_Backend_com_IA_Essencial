# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Copy dependency manifest first to leverage layer cache.
# This layer is only invalidated when pom.xml changes.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src/ src/
RUN mvn package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN addgroup -S meetup && adduser -S meetup -G meetup

WORKDIR /app

COPY --from=build /app/target/meetup-api-0.0.1-SNAPSHOT.jar app.jar

RUN chown meetup:meetup app.jar

USER meetup

EXPOSE 8080

ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
