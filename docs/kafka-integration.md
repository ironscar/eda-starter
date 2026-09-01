# Kafka integration

## Kafka setup

- Run the kafka container as single broker [TODO]
- Run the kafka container as multiple brokers with compose [TODO]
- Create Kafka topic [TODO]
- Connect all over docker network [TODO]
- Connect all over Kubernetes managed by Helm [TODO]

## Producer setup

- Add maven dependency `spring-kafka`
- Configure Kafka properties
  - here we also configure serializers for the event, where the industry-standard for polyglot services is Kafka Avro for value and string for key
  - for now we have only used String and Json for simpler setup
- Then we setup a DTO object called `TaskEvent` and write the event-sending code in `ProducerService` which is then integrated into `TaskService` on producer

## Consumer setup

- Add maven dependency `spring-kafka`
- Configure Kafka properties
  - here we also configure deserializers for the event, where the industry-standard for polyglot services is Kafka Avro for value and string for key
  - for now we have only used String and Json for simpler setup
- Then we setup a DTO object called `TaskEvent` and write the consuming code in `ConsumerService` which then calls methods on `TaskService` on consumer
