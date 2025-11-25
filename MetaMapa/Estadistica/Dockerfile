# ==========================
# Etapa 1: Build con Maven
# ==========================
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests -Dmaven.test.skip=true

# ==========================
# Etapa 2: Imagen final
# ==========================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

CMD ["java", "-jar", "app.jar"]


JWT_EXPIRATION="${{shared.JWT_EXPIRATION}}"
JWT_SECRET="${{shared.JWT_SECRET}}"
JWT_TOKEN="${{shared.JWT_TOKEN}}"
MYSQL_DATABASE="estadistica"
MYSQL_PUBLIC_URL="jdbc:mysql://HOST:PORT/estadistica?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true"
MYSQLPASSWORD="REMOVED"
MYSQLUSER="root"
NO_CACHE="1"