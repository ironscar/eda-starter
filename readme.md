# TI AWS EDA Starter

This project is for looking into event-driven architectures and patterns primarily in AWS environments with SQS and SNS.

## Main Folders

- `workloads/spring-eda-src`: The Spring microservice that acts as the source for the events
- `workloads/spring-eda-tgt`: The Spring microservice that acts as the target for the events
- `repository`: Meant to contain the TAR files of the docker images to load into Rancher if required to simulate in a Kubernetes environment
