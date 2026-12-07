# build stage
FROM artifactory.itg.ti.com/docker-atbp-local/library/maven_openjdk25_alpine:1.2.0 AS build

# create app directory and go into it
WORKDIR /application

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
COPY --from=build /application/target/*.jar spring-eda-tgt.jar

# export port and run app
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "spring-eda-tgt.jar"]
