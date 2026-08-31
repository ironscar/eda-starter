# Ministack Stuff

## Running the container

- To run a ministack container: `docker run -d -p 4566:4566 --name ministack ministackorg/ministack`
- This automatically makes the SNS and SQS endpoint available at the specified port

## Setting up producers

- Install `spring-cloud-aws-starter-sns` dependency (available on artifactory)
- Configure the `region`, `credentials` and `endpoint` for SNS in application properties
- Create a `ProducerService` that autowires the `SnsTemplate` and has a method for sending messages to a topic
  - all CRUD operations are sent to the same topic to allow time-ordered events on the same entity
  - thus, we send the eventType as a subject in the SnsNotification

## Setting up consumers for SNS

- Install `spring-cloud-aws-starter-sns` dependency (available on artifactory)
- Configure the `region`, `credentials` and `endpoint` for SNS in application properties
- Create a `SnsConsumerController` with endpoints that SNS will publish the events to for the service to handle

## Setting up consumers for SQS

- Install `spring-cloud-aws-starter-sqs` dependency (available on artifactory)
