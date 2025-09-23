FROM openjdk:17-jdk-alpine3.14
COPY ./build/libs/bcms-1.0.0.jar bcms.jar
ENTRYPOINT ["java", "-jar", "bcms.jar"]
