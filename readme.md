# TI EDA Starter

This project is for looking into event-driven architectures and patterns

## Main Branches

- `master`: Base branch with producer and consumer Spring Boot apps
- `kafka-starter`: Kafka integration with Spring Boot apps
- `sns-starter`: SNS integration with Spring Boot apps

## Main Folders

- `docs/roadmap.md`: All the scenarios that we would want to try
- `workloads/spring-eda-src`: The Spring microservice that acts as the source for the events
- `workloads/spring-eda-tgt`: The Spring microservice that acts as the target for the events
- `repository`: Meant to contain the TAR files of the docker images to load into Rancher if required to simulate in a Kubernetes environment
- `helm-deployments`: All the helm charts to control overall deployment

## Getting started

- Login to WSL distribution
- First time:
  - Pull required images in TI network
    - `docker pull artifactory.itg.ti.com/docker-public/postgres:18.1-alpine` (Postgres DB)
    - `docker pull artifactory.itg.ti.com/docker-public-local/maven:3.9.11-eclipse-temurin-21` (Maven Build)
    - `docker pull artifactory.itg.ti.com/docker-public-local/eclipse-temurin:25_36-jre-alpine` (Java Run)
    - `docker pull artifactory.itg.ti.com/docker-public-local/bitnami/kafka:3.9.0-debian-12-r4` (Kafka)
  - `docker network create kdnet`: create a docker network so that the containers can communicate directly to each other
  - `docker run -d -p 5432:5432 --name pgdb1 --network kdnet -e POSTGRES_PASSWORD=postgrespass --mount source=pgdata1,target=/var/lib/postgresql artifactory.itg.ti.com/docker-public/postgres:18.1-alpine`: creates a Postgres container
  - `docker compose -f kafka-deployment.yml up -d`: create a Kafka cluster (follow `docs/kafka-integration.md` for creating topics)
  - `cd workloads/spring-eda-src && sh run/dck-rebuild.sh && sh run/dck-run.sh && cd ../..`: builds and runs the Spring EDA source container (this is for outside TI network, inside TI network use `dck-rebuild-tinet.sh`)
  - `cd workloads/spring-eda-tgt && sh run/dck-rebuild.sh && sh run/dck-run.sh && cd ../..`: builds and runs the Spring EDA target container (this is for outside TI network, inside TI network use `dck-rebuild-tinet.sh`)
- Start from existing:
  - `docker compose -f kafka-deployment.yml start`: starts all kafka containers if not already running
  - `docker start pgdb1 sbs sbt`: starts all containers if not already running
- Find the demo endpoints at `http://localhost:8081/spring-eda-src/api/demo` and `http://localhost:8082/spring-eda-tgt/api/demo`

## Next steps

- Make sure Kafka stays connected when apps are on Kubernetes [TODO]
- Setup parent helm chart to control replicas of producers and consumers, as well as handle the shared services like external services for kafka and postgres [TODO]
