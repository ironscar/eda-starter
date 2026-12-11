# Kafka integration

## Kafka setup

- Run the kafka container as single broker with host app connections
  - `docker run -d --network kdnet --name kafka -p 9094:9094 -e KAFKA_CFG_NODE_ID=0 -e KAFKA_CFG_PROCESS_ROLES=controller,broker -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093,EXTERNAL_HOST://:9094 -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://kafka:9092,EXTERNAL_HOST://localhost:9094 -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=0@kafka:9093 -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT,EXTERNAL_HOST:PLAINTEXT artifactory.itg.ti.com/docker-public-local/bitnami/kafka:3.9.0-debian-12-r4`
  - `KAFKA_CFG_NODE_ID` specifies the unique id of each node in a Kafka cluster
  - `KAFKA_CFG_PROCESS_ROLES` specifies the container to run in dual-role, both as broker and controller
  - `KAFKA_CFG_LISTENERS` specifies regular traffic is on port 9092 and controller voting traffic is on 9093
  - `KAFKA_CFG_ADVERTISED_LISTENERS` specifies what port apps should connect on, which is 9092
  - `KAFKA_CFG_CONTROLLER_QUORUM_VOTERS` specifies which cluster nodes are allowed to vote during quorum in `NodeID@Host:Port` format
  - `KAFKA_CFG_CONTROLLER_LISTENER_NAMES` specifies the name of the listener that handles controller traffic 
  - `KAFKA_LISTENER_SECURITY_PROTOCOL_MAP` specifies if data is encrypted or not across what channels
  - Now to manage topics, we can login to the container using `docker exec -it kafka /bin/bash`
    - we can list topics using `kafka-topics.sh --bootstrap-server localhost:9092 --list`
    - we can create a topic using `kafka-topics.sh --bootstrap-server localhost:9092 --create --topic task-topic`
    - we can delete topics using `kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic task-topic`
  - We can remove this singular container as we will create a 3-node cluster next

- Run the kafka cluster as multiple brokers with docker compose
  - create the kafka cluster using `docker compose -f dck-deployments/kafka-deployment.yml up -d`
  - create the topic by logging into one container and running below command
    - `kafka-topics.sh --bootstrap-server localhost:9092 --create --topic task-topic --partitions 3 --replication-factor 3`
    - this automatically replicates it across all 3 containers
  - we can start/stop all the kafka containers using `docker compose -f dck-deployments/kafka-deployment.yml start` and `docker compose -f dck-deployments/kafka-deployment.yml stop` respectively
- By default, it creates one partition
  - to increase the number of partitions, we can log into one of the brokers and run `kafka-topics.sh --bootstrap-server localhost:9092 --alter --topic task-topic --partitions 4` to set it to 4
  - we can confirm this by running `kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic task-topic`
  - we cannot alter replication factor the same way though, this only works for partition count

- We can check current offset of a consumer group for topic with `kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group <group-name>` after logging into the broker container

- The app-specific configurations are covered in their respective `workloads/*/readme.md`

## RedPanda Migration

- We can use `docker compose -f dck-deployments/redpanda-deployment.yml up -d` to create the redpanda cluster
  - uses the `artifactory.itg.ti.com/docker-public/redpandadata/redpanda:latest` image
  - follows the same idea more or less, but instead of env vars, it takes a command
  - it also communicates over RPC and takes seeds to understand its own cluster where the controller is completely abstracted from us
  - we also update the external port mappings so that it doesn't conflict with the current kafka cluster
  - the apps would also need prop updates to their bootstrap servers for host and k8s to work with the new cluster but everything else remains the same
- Create topics using `rpk topic create task-topic --partitions 4 --replicas 3`
- Describe topics using `rpk topic describe task-topic`
- Delete topics using `rpk topic delete task-topic`

## Best Practices

- Topics shouldn't be created by the transactional application themselves
- Name topics in lowercase and without underscores as these may conflict with internal topics
