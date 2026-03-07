FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /build

COPY pom.xml .

RUN mkdir -p infrastructure/config-server
RUN mkdir -p infrastructure/eureka-server
RUN mkdir -p infrastructure/api-gateway
RUN mkdir -p services/auth-service

COPY infrastructure/config-server/pom.xml \
     infrastructure/config-server/pom.xml
COPY infrastructure/eureka-server/pom.xml \
     infrastructure/eureka-server/pom.xml
COPY infrastructure/api-gateway/pom.xml \
     infrastructure/api-gateway/pom.xml
COPY services/auth-service/pom.xml \
     services/auth-service/pom.xml


RUN mvn dependency:go-offline \
    -pl infrastructure/eureka-server \
    --no-transfer-progress

COPY infrastructure/eureka-server/src \
     infrastructure/eureka-server/src

RUN mvn clean package \
    -pl infrastructure/eureka-server \
    -DskipTests \
    --no-transfer-progress

FROM eclipse-temurin:17-jre-alpine AS runner

RUN addgroup -S nexchat && adduser -S nexchat -G nexchat

WORKDIR /app

COPY --from=builder \
     /build/infrastructure/eureka-server/target/*.jar \
     app.jar

RUN chown nexchat:nexchat app.jar
USER nexchat

EXPOSE 8761

ENTRYPOINT ["java", \
            "-Xms128m", \
            "-Xmx256m", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", \
            "app.jar"]