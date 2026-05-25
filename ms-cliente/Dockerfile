# MS-CLIENTE Dockerfile
# Multi-stage build: compilación separada de ejecución

# STAGE 1: Build (compilar el código)
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# Copiar pom.xml del parent y TODOS los módulos
COPY pom.xml .
COPY ms-auth/ ./ms-auth/
COPY ms-cliente/ ./ms-cliente/
COPY ms-productos/ ./ms-productos/
COPY bff/ ./bff/

# Compilar TODA la solución desde la raíz
RUN mvn clean package -DskipTests

# STAGE 2: Runtime (ejecutar la aplicación)
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copiar JAR compilado desde stage 1 (usa comodín para encontrar el JAR)
COPY --from=builder /app/ms-cliente/target/*.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget -q --spider http://localhost:8081/actuator/health || exit 1

# Exponer puerto
EXPOSE 8081

# Comando de inicio
ENTRYPOINT ["java", "-jar", "app.jar"]
