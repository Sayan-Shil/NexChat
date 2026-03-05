FROM maven:3.9.6-eclipse-temurin-25 AS builder
WORKDIR /build
COPY pom.xml .
COPY infrastructure/config-server/pom.xml infrastructure/config-server/pom.xml
RUN mvn dependency:go-offline \
    -pl infrastructure/config-server \
    --no-transfer-progress

COPY infrastructure/config-server/src \
     infrastructure/config-server/src

RUN mvn clean package \
    -pl infrastructure/config-server \
    -DskipTests \
    --no-transfer-progress

FROM eclipse-temurin:25-jre-alpine AS runner

RUN addgroup -S nexchat && adduser -S nexchat -G nexchat

WORKDIR /app


COPY --from=builder \
     /build/infrastructure/config-server/target/*.jar \
     app.jar


RUN chown nexchat:nexchat app.jar

USER nexchat

EXPOSE 8888

ENTRYPOINT ["java", \
            "-Xms128m", \
            "-Xmx256m", \
            "-Djava.security.egd=file:/dev/./urandom", \
            "-jar", \
            "app.jar"]