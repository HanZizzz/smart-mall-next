# 构建上下文：仓库根目录（见 docker-compose.yml）
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /build
COPY Smart-Mall-Backend/Smart-Mall/pom.xml .
RUN mvn -q -B dependency:go-offline
COPY Smart-Mall-Backend/Smart-Mall/src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl tzdata \
    && cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo "Asia/Shanghai" > /etc/timezone
COPY --from=build /build/target/*.jar /app/app.jar
RUN mkdir -p /app/uploads
ENV JAVA_OPTS="-Xms256m -Xmx768m -Djava.security.egd=file:/dev/./urandom"
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --retries=5 \
  CMD curl -sf http://localhost:8080/v3/api-docs >/dev/null || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
