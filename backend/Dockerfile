# syntax=docker/dockerfile:1
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY backend/mvnw backend/mvnw
COPY backend/.mvn backend/.mvn
COPY backend/pom.xml backend/pom.xml
RUN cd backend && ./mvnw -q -DskipTests dependency:go-offline
COPY backend/src backend/src
RUN cd backend && ./mvnw -q -DskipTests package

FROM eclipse-temurin:25-jre-alpine
RUN apk upgrade --no-cache && addgroup -S pennywise && adduser -S -G pennywise pennywise
WORKDIR /app
COPY --from=build --chown=pennywise:pennywise /workspace/backend/target/finance-api-0.0.1-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=container
EXPOSE 8080
USER pennywise
STOPSIGNAL SIGTERM
HEALTHCHECK --interval=20s --timeout=5s --start-period=30s --retries=5 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/api/v1/health || exit 1
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app/app.jar"]
