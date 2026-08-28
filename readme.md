# TI AWS EDA Starter

This project is for looking into event-driven architectures and patterns primarily in AWS environments with SQS and SNS.

## Main Folders

- `workloads/spring-eda-src`: The Spring microservice that acts as the source for the events
- `workloads/spring-eda-tgt`: The Spring microservice that acts as the target for the events
- `repository`: Meant to contain the TAR files of the docker images to load into Rancher if required to simulate in a Kubernetes environment

## Getting started

- Login to WSL distribution
- `docker start pgdb1`: starts the PGDB1 postgres container (currently used by both containers but needs to be created for the first time)
- `cd workloads/spring-eda-src && sh run/dck-rebuild.sh && sh run/dck-run.sh && cd ../..`: runs the Spring EDA source container
- `cd workloads/spring-eda-tgt && sh run/dck-rebuild.sh && sh run/dck-run.sh && cd ../..`: runs the Spring EDA target container
- Find the demo endpoints at `http://localhost:8081/spring-eda-src/api/demo` and `http://localhost:8082/spring-eda-tgt/api/demo`
