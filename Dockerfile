# Root-level Dockerfile for Render - builds backend from subdirectory
ARG CACHE_BUST=2026-12-06-3
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
RUN echo "Cache bust: ${CACHE_BUST}"
COPY backend/pom.xml ./backend/
RUN mvn -q -e -DskipTests -f backend/pom.xml dependency:go-offline
COPY backend/src ./backend/src
RUN mvn -q -e -DskipTests -f backend/pom.xml package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd -r appgroup && useradd -r -g appgroup appuser
COPY --from=build /app/backend/target/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom -Dspring.profiles.active=prod"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]