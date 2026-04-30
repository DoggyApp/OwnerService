# OwnerService/Dockerfile
FROM gradle:8-jdk21 AS GRADLE_BUILD

WORKDIR /OwnerService
COPY . .
RUN gradle clean build -x test

FROM eclipse-temurin:21-jre-alpine

WORKDIR /OwnerService
COPY --from=GRADLE_BUILD /OwnerService/build/libs/OwnerService-0.0.1-SNAPSHOT.jar /OwnerService/OwnerService.jar

CMD ["java", "-jar", "/OwnerService/OwnerService.jar"]