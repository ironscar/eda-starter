# Ministack Stuff

## Setting up producers

- Install `spring-cloud-aws-starter-sns` dependency (available on artifactory)
- Configure the `region`, `credentials` and `endpoint` for SNS in application properties (same as above env props)
- Create a `ProducerService` that autowires the `SnsTemplate` and has a method for sending messages to a topic
  - all CRUD operations are sent to the same topic to allow time-ordered events on the same entity
  - thus, we send the eventType as a subject in the SnsNotification

## Setting up consumers for SNS

- Install `spring-cloud-aws-starter-sns` dependency (available on artifactory)
- Configure the `region`, `credentials` and `endpoint` for SNS in application properties (same as above env props)
- Create a `SnsConsumerController` with endpoints that SNS will publish the events to for the service to handle

## Setting up consumers for SQS

- Install `spring-cloud-aws-starter-sqs` dependency (available on artifactory)

## Setting up Ministack

### SNS

- To run a ministack container: `docker run -d -p 4566:4566 -e PERSIST_STATE=1 -v $(pwd)/ministack_data:/tmp/ministack-state --network kdnet --name ministack ministackorg/ministack`
  - running the apps directly on host seems to have connectivity issues
  - so we put this on the same network as the other containers so that they can talk via their container service names
  - this requires changes to be done to docker image to test, so keep the build images marked as `<none>` to speed things along after the first build
  - we also add `PERSIST_STATE` with a git-ignored volume mapping so that the topics and subscriptions created can survive container restarts
- This automatically makes the SNS and SQS endpoint available at the specified port
- Add the following environment variables for local testing
  - `AWS_ACCESS_KEY_ID=test`, `AWS_SECRET_ACCESS_KEY=test`, `AWS_DEFAULT_REGION=us-east-1`
  - Also make sure `NO_PROXY` env var includes `localhost,127.0.0.1`
- Then run `aws --endpoint-url=http://localhost:4566 sns create-topic --name TASK_TOPIC` which returns the TOPIC_ARN
  - this requires downloading the `aws-cli` on Windows (not WSL)
  - to see all topics, use `aws --endpoint-url=http://localhost:4566 sns list-topics`
- Then run all applications as docker containers
  - directly running on host creates issues with connectivity
- Finally, register the consumers on ministack SNS with `aws --endpoint-url=http://localhost:4566 sns subscribe --topic-arn <TOPIC_ARN> --protocol http --notification-endpoint <SNS_ENDPOINT>`
  - replace TOPIC_ARN recieved above and the SNS_ENDPOINT created in consumer where host of consumer is the name of the docker container
    - SNS_ENDPOINT looks like `http://sbt:8082/spring-eda-tgt/sns` when run on docker
  - To list subscriptions, we can use `aws --endpoint-url=http://localhost:4566 sns list-subscriptions` (also returns SUBSCRIPTION_ARN)
  - To remove subcriptions, we can use `aws --endpoint-url=http://localhost:4566 sns unsubscribe --subscription-arn <SUBSCRIPTION_ARN>`
    - replace SUBSCRIPTION_ARN recieved above
- Now, if we hit the createTask endpoint on producer, it publishes a message to the consumer as well
  - we can rebuild the apps and unless the endpoint path changes, the subscription remains valid
