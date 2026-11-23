# https://spring.io/guides/gs/spring-boot-docker
# https://www.arquitecturajava.com/spring-boot-docker-configuracion-desde-cero/
FROM openjdk:25-jdk-alpine

WORKDIR /app

RUN ./mvnw clean package

COPY /target /app/

# Creates admin user in database to start work
RUN ./mvnw exec:java -Dexec.mainClass="com.jcooldevelopment.easybank_api.database.seeder.Seeders"

EXPOSE 8080

CMD [ "java", "-jar", "target/easybank_api-0.0.1-SNAPSHOT.jar" ]