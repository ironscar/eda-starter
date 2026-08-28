# build stage
FROM artifactory.itg.ti.com/docker-public-local/maven:3.9.11-eclipse-temurin-21 AS build

# create app directory and go into it
WORKDIR /app

# copy settings.xml, pom and cache dependencies until pom changes
COPY pom.xml ./

# copy source code
COPY src ./src
RUN mvn clean package -DskipTests

# ------------------------------------------------------------------------------------- #

# run stage
FROM artifactory.itg.ti.com/docker-public-local/eclipse-temurin:25_36-jre-alpine

# create app directory and go into it
WORKDIR /app

# copy built WAR
COPY --from=build /app/target/*.jar spring-eda-tgt.jar

# export port and run app
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "spring-eda-tgt.jar"]
