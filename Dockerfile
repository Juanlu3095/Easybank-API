# https://spring.io/guides/gs/spring-boot-docker // BAD EXPLANATION: It does not include database config
# https://www.arquitecturajava.com/spring-boot-docker-configuracion-desde-cero/
# https://medium.com/@prasanta-paul/spring-boot-application-containerization-using-docker-a565425729b6
# https://dgarciacasam.vercel.app/post/deploy-springbootapp
FROM eclipse-temurin:25-jdk AS base

WORKDIR /app

COPY . /app/

# Install = validation, compile, tests and generates .jar
# Package = same as install + copies jar to maven local repository (in your computer)
# -P testdocker for using test/resources/application-testdocker.properties in tests if we don't use @ActiveProfile in test classes.
RUN ./mvnw clean package -Ptestdocker

EXPOSE 8080

ENTRYPOINT [ "java", "-jar", "target/easybank_api-0.0.1-SNAPSHOT.jar" ]