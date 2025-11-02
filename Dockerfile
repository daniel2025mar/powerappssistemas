FROM openjdk:17-jdk-alpine
COPY build/libs/powerappssistemas-0.0.1.jar app.jar
EXPOSE 9090
CMD ["java", "-jar", "/app.jar"]
