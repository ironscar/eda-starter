# Spark Discoveries

## GroupId

- Have groupId of the consumer in properties so that it can override all listeners
- Within the same service ecosystem, all topics should consider this groupId as the consumer group for a specific service

## Ack Modes

- We can have `manual` or `record` ack-modes if we want to control acknowledgement
- We also need to set the `consumer.enable-auto-commit` property to false in this case
- For type `record`, it will commit if listener exists successfully and not if it returns an exception
- Then we can include an argument in the listener method called `Acknowledgement ack` and call `ack.acknowledge()`
  - there is also an override of this method that takes an integer argument to decide how many items to acknowledge in batch-mode (not relevant for type `record`)

## Listener Error Handler

- This is the only thing so far that actually requires any configuration on the consumer side
- We define a bean of type `DefaultErrorHandler` and can define the following:
  - `recoverer`: what to do when all retries are exhausted
  - `backoff`: define the `FixedBackoff` or `ExponentialBackoff` (though latter is often not used here as its capped by a maxInterval and not the number of retries)
  - `non-retryable exceptions`: which exceptions to skip retries for altogether
  - `commitRecovered`: to avoid the queue from getting stuck on this message which is failing consistently, even after a service restarts or a new consumer group joins (only matters for `ack-mode: manual-immediate`)
- If the recoverer throws an exception, then on offsets are committed and message remains there to be reprocessed in next restart (consumer will update its client-side offset and move on)
- A `ConcurrentKafkaListenerConsumerFactory` is auto-configured by Spring Boot based on the properties in YAML file
  - creating a custom bean of this type doesn't take the properties in YAML so its better to use the default
  - a `ConsumerFactory` is also auto-configured so we only need to create this one bean

## Error Handling Deserializers

- Define the default deserializer for key and value as `ErrorHandlingDeserializer`
- Define the corresponding delegate classes for key and value deserialization in `consumer.properties`
- This will call the error handler if one has been defined whenever the deserialization fails
- Jackson is fairly permissive so we ought to still validate the actual event structure and value in the listener

## Virtual Thread Considerations

- The auto-configured consumer factory uses a `SimpleAsyncTaskExecutor` for the poll threads including the listener and the error handler, which uses virtual threads as long as `threads.virtual.enabled: true` is set
  - but the internal kafka threads for heartbeat etc are still platform threads
  - if concurrency of listener is greater than available platform threads, there can be pinning and race conditions
  - if a custom factory has been created, then it has to be specifically configured to work on virtual threads
  - virtual threads only help listeners if there is a REST API or DB call in it when the virtual thread can be unmounted during wait
- If we are using `CompleteableFuture.supplyAsync`, then we need to use an executor for it
  - we can autowire the auto-configured `TaskExecutor` when `threads.virtual.enabled: true` is set

## Concurrency

- Concurrency can be at a thread-level where we can:
  - set the global `spring.kafka.listener.concurrency` property
  - override the per-listener concurrency in the `@KafkaListener` annotation with the `concurrency` parameter
- Concurrency can also be at an app-level where we can have:
  - multiple producers distributing the production load
  - multiple consumers, each subscribed to a dedicated partition, to distribute consumption load
- Each concurrent listener of the consumer subscribes to its own partition
  - 2 concurrent listeners for 2 instances of consumer implies we must have atleast 4 partitions in the topic

## CorrelationId considerations

- EventId should be in payload but correlationId should be in headers
  - eventId helps with idempotency checks but correlationId is only for debugging purposes
- To generate eventId and correlationId based on the same time, we use the same UUID generator based on a single event creation time
  - currently we have to keep the event creation time as `Date` as Jackson cannot handle `Instant` natively and needs additional config
  - once we go to Protobuf, we can update it to `Instant` without needing additional config
- Moreover, if and when we write this to the DB, its safer to set the timezone of the DB to `UTC` using `ALTER DATABASE <dbname> SET timezone = 'UTC'`
  - we can check using `show timezone;`
- Also, while DB, producer and consumer keep the data in UTC format, the Kafka broker itself stores the data as bytes with the timezone offset and not UTC due to jackson and spring-boot default configs for date-handling
  - once we go to protobuf, this will also be resolved
