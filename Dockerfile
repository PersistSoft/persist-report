FROM maven:3.9.9-amazoncorretto-17-alpine AS builder
WORKDIR /app
COPY . .
RUN mvn clean install
FROM openjdk:17.0.2-jdk-oraclelinux8
VOLUME /tmp
COPY --from=builder /app/target/reports-0.0.1-SNAPSHOT.jar persist-report.jar
# Correr sin privilegios (UID numérico: la imagen no necesita un usuario con home).
# La app solo escribe logos temporales en /tmp, que es escribible por cualquier usuario.
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/persist-report.jar"]
