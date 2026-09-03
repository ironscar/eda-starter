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
    - we can create a topic using `kafka-topics.sh --bootstrap-server localhost:9092 --create --topic TASK-TOPIC`
    - we can delete topics using `kafka-topics.sh --bootstrap-server localhost:9092 --delete --topic TASK_TOPIC`

- Connect dockerized apps to kafka over docker network
  - creating a new topic in kafka container ought to use `localhost:9092`
  - host apps ought to use `localhost:9094` as specified by `EXTERNAL_HOST` in advertized listeners
  - dockerized apps ought to use `kafka:9092` as specified by `PLAINTEXT` in advertized listeners

- Run the kafka container as multiple brokers with compose
  - create the kafka cluster using `docker compose -f dck-deployments/kafka-deployment.yml up -d`
  - create the topic by logging into one container and running below command
    - `kafka-topics.sh --bootstrap-server localhost:9092 --create --topic TASK-TOPIC --partitions 3 --replication-factor 3`
    - this automatically replicates it across all 3 containers
  - host apps use `localhost:9094,localhost:9095,localhost:9096` for its bootstrap servers
  - dockerized apps use `kafka-0:9092,kafka-1:9092,kafka-2:9092` for its bootstrap servers
  - we can start/stop all the kafka containers using `docker compose -f dck-deployments/kafka-deployment.yml start` and `docker compose -f dck-deployments/kafka-deployment.yml stop` respectively

- Connect all over Kubernetes managed by Helm
  - run `kubectl apply -f k8s-deployments/create-ext-svcs.yaml` to create an external service to connect to Postgres and Kafka from within the cluster
  - run `sh run/cluster-load.sh` from root of each of the apps repos
  - then install both charts into cluster using helm
  - finally, we need to configure a new set of `EXTERNAL_K8S` listeners which will use `host.rancher-desktop.internal` as host to connect to cluster while using a new set of ports

## Producer setup

- Add maven dependency `spring-boot-starter-kafka`
  - also need to add `jackson-databind` as otherwise it fails to push to topic
- Configure Kafka properties
  - here we also configure serializers for the event, where the industry-standard for polyglot services is Kafka Avro for value and string for key
  - for now we have only used String and Json for simpler setup
- Then we setup a DTO object called `TaskEvent` and write the event-sending code in `ProducerService` which is then integrated into `TaskService` on producer
- Push to Kafka topic succeeds after this

## Consumer setup

- Add maven dependency `spring-boot-starter-kafka`
  - also need to add `jackson-databind` as otherwise it fails to create listener without this
- Configure Kafka properties
  - here we also configure deserializers for the event, where the industry-standard for polyglot services is Kafka Avro for value and string for key
  - for now we have only used String and Json for simpler setup
- Then we setup a DTO object called `TaskEvent` and write the consuming code in `ConsumerService` which then calls methods on `TaskService` on consumer
- We have to configure what are trusted sources and mappings for the deserializers in properties
  - the trusted sources are required to let Spring know its safe to deserialize the specific class
  - because the DTO classes are different in source and target, we also need to mention a type mapping

## Best Practices

- Topics shouldn't be created by the transactional application themselves
- Name topics without underscores as these may conflict with internal topics
