# syntax=docker/dockerfile:1
FROM node:24-alpine AS ui
WORKDIR /ui
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
# The warning belongs only to this temporary public build.
RUN sed -i 's|<title>frontend</title>|<title>PennyWise · Portfolio demo</title>|;s|<body>|<body><aside role="note" style="background:#132f32;color:#fff;padding:8px 16px;font:14px/1.45 system-ui;text-align:center"><strong>PennyWise demo</strong> · Use sample data only. This demo database expires after 30 days.</aside>|' index.html \
 && grep -q 'Use sample data only' index.html \
 && npm run build

FROM eclipse-temurin:25-jdk AS api
WORKDIR /workspace/backend
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
COPY backend/src src
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:25-jre-alpine
RUN apk upgrade --no-cache && apk add --no-cache nginx openssl bash tini \
 && addgroup -S pennywise && adduser -S -G pennywise pennywise
WORKDIR /app
COPY --from=api /workspace/backend/target/finance-api-*.jar /app/app.jar
COPY --from=ui /ui/dist/ /app/www/
COPY deploy/render/nginx.conf deploy/render/start.sh /app/
RUN sed -i 's/\r$//' /app/start.sh
USER pennywise
EXPOSE 10000
STOPSIGNAL SIGTERM
ENTRYPOINT ["/sbin/tini", "--", "/bin/bash", "/app/start.sh"]
