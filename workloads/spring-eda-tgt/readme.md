# Getting Started

## Traditional Build and Run

- Currently running with JDK25 so have to make sure JDK in POM is 25
- CD into `./workloads/spring-eda-tgt` from Windows CMD
- Basic build `mvn clean package -DskipTests` or `sh run/build.sh`
- Basic run `java -jar ./target/spring-eda-tgt-0.0.1-SNAPSHOT.jar` or `sh run/start.sh`
- Find the demo endpoint at `http://localhost:8082/spring-eda-tgt/api/demo`

## Database connection

- Works directly wnen DB is run in localhost with connection URL as `jdbc:postgresql://localhost:5432/postgres`
- Database setup scripts in `resources/test.sql`

---

## Kubernetes Build and Run

### Dockerfile

- Could only find Maven for JDK21 in artifactory so have to update JDK in POM to 21 but we will run it with JRE25
- We can run `run/dck-rebuild.sh` or `run/dck-rebuild-tinet.sh` to build the image depending on if we are inside or outside of TI network respectively
  - they each use a different Dockerfile
- We can run `run/dck-run` to run the image
- Find the demo endpoint at `http://localhost:8082/spring-eda-tgt/api/demo`
- This used to work inside VPN but currently made to work outside due to some other issues [CAVEAT]

#### Database connection for docker containers

- When app is dockerized, both need to be on same docker network
  - create a network with `docker network create kdnet`
- Then run both db and app on same network using `--network kdnet` in the `run` command
  - or we can connect existing db container to this network using `docker network connect kdnet pgdb1`
- Then the connection URL becomes `jdbc:postgresql://pgdb1:5432/postgres`

---
