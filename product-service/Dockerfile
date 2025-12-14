# -------------------------------------------------------------------
# STAGE 1 : BUILD - Compile l'application avec Maven et JDK 17
# -------------------------------------------------------------------
FROM maven:3.8.7-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# -------------------------------------------------------------------
# STAGE 2 : FINAL - Image minimale pour l'exécution (JRE)
# -------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV SPRING_PROFILES_ACTIVE docker

ENTRYPOINT ["java","-jar","/app/app.jar"]
