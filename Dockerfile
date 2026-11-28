# https://spring.io/guides/gs/spring-boot-docker // BAD EXPLANATION: It does not include database config
# https://www.arquitecturajava.com/spring-boot-docker-configuracion-desde-cero/
# https://medium.com/@prasanta-paul/spring-boot-application-containerization-using-docker-a565425729b6
# https://dgarciacasam.vercel.app/post/deploy-springbootapp
FROM eclipse-temurin:25-jdk AS base

WORKDIR /app

COPY . /app/

# Install = validation, compile, tests and generates .jar
# Package = same as install + copies jar to maven local repository (in your computer)
RUN ./mvnw clean package -Dmaven.test.skip=true

EXPOSE 8080

ENTRYPOINT [ "java", "-jar", "target/easybank_api-0.0.1-SNAPSHOT.jar" ]