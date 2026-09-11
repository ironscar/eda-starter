# Event Mesh Retry Mechanism Comparisons

- Scores are relative importance weights based on engineering experience, not derived from measured system requirements. 
- Each pro and con is weighted by its perceived impact on system reliability first, operational complexity second, and backoff precision third — in that order of importance. 
- A higher-reliability failure mode (e.g. event loss on pod crash) is weighted more heavily than an operational concern (e.g. extra topics or scheduler components), which in turn outweighs timing inaccuracy in retry backoff. 
- Scores should be read as a ranked summary of these judgments, not as a precise measurement.

---

## OPT1: In-App per-event retry

- For the first time an event is processed, retryCount=0
- if retryCount=0:
  - application instance attempts all notifications
  - if all notifications pass, then event is marked "successfully processed"
    - insert record in DB for event, status of all notifications as Y and retryCount=0, timestamp
  - If any notification fails, then event is technically marked "failed to process"
    - application already has the notification status list and doesn't need to fetch from DB  
    - application can perform one immediate retry for the failed notifications and set retryCount=1
    - if all notifications pass, then event is marked "successfully processed"
      - insert record in DB for event, status of each notification and retryCount=1, timestamp
    - If any notification fails, then event is technically marked "failed to process"
      - insert record in DB for event, status of each notification and retryCount=1, timestamp
      - use an Async ThreadPoolTaskScheduler with defined timeout to specifically retry this event
        - the timeout here is (2^retryCount)*constantTimePeriod
- if retryCount > 0:
  - the previous status list can be passed to the ThreadPoolTaskScheduler which invokes this run so no need to fetch from DB
  - application can perform a retry for the failed notifications and increment retryCount
  - if all notifications pass, then event is marked "successfully processed"
    - update record in DB for event, updated status of all notifications and retryCount, timestamp
  - If any notification fails, then event is technically marked "failed to process"
    - update record in DB for event, updated status of all notifications and retryCount, timestamp
    - use an Async ThreadPoolTaskScheduler with defined timeout to specifically retry this event if retryCount is not retryLimit yet
      - the timeout here is (2^retryCount)*constantTimePeriod
- All events are acknowledged regardless of if event actually passed or failed

### Notes

- We could technically retry the notifications immediately while checking for retryCount but retry is an event-specific concept and so internal event logic should remain decoupled from it - that is why we retry immediate for the first time for the entire event from the outside once it is entirely processed and not per notification
- the immediate retry is meant to take care of transient failures so that the actual delayed retries can be for the non-transient onces
- constantTimePeriod could be 2 minutes
- retryLimit can be 3
- The DB has all entries including entries which have been retried thrice and we can isolate those records directly from there instead of having to specifically publish to a dedicated Dead-Letter Queue

### Pros

- Easy to understand logic flow wise (+1)

total = +1

### Cons

- Each event retry spawns a new thread so the scheduler memory can get bloated due to too many individual schedules (-1)

total = -1

### Final Score = 0

---

## OPT2: Unified Cron-Scheduler API retry

- For the first time an event is processed, retryCount=0
- if retryCount=0:
  - application instance attempts all notifications
  - if all notifications pass, then event is marked "successfully processed"
    - insert record in DB for event, status of all notifications as Y and retryCount=0, timestamp
  - If any notification fails, then event is technically marked "failed to process"
    - application already has the notification status list and doesn't need to fetch from DB  
    - application can perform one immediate retry for the failed notifications and set retryCount=1
    - if all notifications pass, then event is marked "successfully processed"
      - insert record in DB for event, status of each notification and retryCount=1, timestamp
    - If any notification fails, then event is technically marked "failed to process"
      - insert record in DB for event, status of each notification and retryCount=1, timestamp
- A K8s cronjob runs every jobFreqPeriod
  - it will pick all failed events with retryCount between 1 and retryLimit and last retry timestamp more than (2^retryCount)*constantTimePeriod before current time and processing_flag = 0 using an API on notificationService
    - do an update returning * to update the processing_flag = 1 for these event so that next runs of the scheduler doesn't conflict with these in case this one runs longer
    - we can include the notificationsStatusList in this fetch and pass it to the API so that the app doesn't have to query for it again
    - maybe even limit the number of events if too many so that the job can stay relatively short-lived
  - In a loop, it will call the internal API to process events and then exit once all APIs are called
- Once the API is called on instance for retryCount > 0
  - API may have the notification status list in the request already so no need to fetch from DB if so
  - application can perform a retry for the failed notifications and increment retryCount
  - if all notifications pass, then event is marked "successfully processed"
    - update record in DB for event, updated status of all notifications and retryCount, timestamp, processing_flag = 0
  - If any notification fails, then event is technically marked "failed to process"
    - update record in DB for event, updated status of all notifications and retryCount, timestamp, processing_flag = 0
- All events are acknowledged regardless of if event actually passed or failed

### Notes

- the immediate retry is meant to take care of transient failures so that the actual delayed retries can be for the non-transient onces
- jobFreqPeriod here can be 2 mins
- retryLimit can be 3
- constantTimePeriod could be 2 minutes
- batchsize per run could be 10 events so each run of scheduler picks up 10 events and retries them
  - we can process these in a worker pool pattern to parallelize the workload
  - use a non-blocking setup so that the API threads aren't just waiting and can free up system resources
  - we can also make the API such that it takes multiple events at a time to improve bulk processing but it also involves loading each instance with more retry work
- processing_flag avoids multiple instances accidentally processing the same event because the instance from previous run took too long to finish the retry task and the scheduler in the next run thought that its still to be retried
- the cronjob should call an API on the notification service rather than actually hitting the DB itself to maintain DB-per-service isolation
- The DB has all entries including entries which have been retried thrice and we can isolate those records directly from there instead of having to specifically publish to a dedicated Dead-Letter Queue

### Pros

- retry events are spread across all instances (+2)

total = +2

### Cons

- needs an additional scheduler component (-1)
- events aren't retried as accurately in terms of backoff as its dependent upon jobFreqPeriod (-0.6)

total = -1.6

### Final Score = 0.4

---

## OPT3: Kafka per-group in-app retry topic

- Do pretty much the same thing as in-app per-event retry
- Have one retry topic for each consumer group for a particular main topic
- in case of failure, use an Async ThreadPoolTaskScheduler with defined timeout to publish event into retry topic if retryCount < retryLimit
  - the timeout here is (2^retryCount)*constantTimePeriod
- consumer is also subscribed to retry topic and use the same processing loop as before
- All events are acknowledged regardless of if event actually passed or failed

### Notes

- the immediate retry is meant to take care of transient failures so that the actual delayed retries can be for the non-transient ones
- constantTimePeriod can be 2 minutes
- retryLimit can be 3
- we do the delay before we push into retry queue so that once we start consuming from retry topic, the entire topic is not paused due to the current offset item not being ready to process as items behind it may have smaller delay but still have to wait as there is only one retry queue
- The DB has all entries including entries which have been retried thrice and we can isolate those records directly from there instead of having to specifically publish to a dedicated Dead-Letter Queue

### Pros

- retry events are spread across all instances (+2)
- retry processing is pull-based and not all-at-once like an API which eases load (+0.5)

total = 2.5

### Cons

- needs multiple additional retry topics per consumer group per main topic (-0.5)
- events aren't retried as accurately in terms of backoff as its dependent upon how many items before it in retry queue (-0.6)
- if pod fails before retry delay is met, event is never published into retry topic (-0.8)

total = -1.9

### Final Score = 0.6

---

## OPT4: Kafka per-group scheduler retry topic

- Do pretty much the same thing as unified cron-scheduler retry
- Have one retry topic for each consumer group for a particular main topic
- What changes is that instead of calling the API to process event, the scheduler publishes the events into the retry topic and we don't deal with the processing_flag anymore
  - the API that fetches the initial data should use a update returning * where it updates enqueued = 1 when enqueued = 0 so that the next scheduler doesn't insert it again unless its enqueued = 0
  - the app will update/insert it with enqueued = 0
- All events are acknowledged regardless of if event actually passed or failed

(*) Basically (Kafka Streams + Punctuator) works like this

### Notes

- the immediate retry is meant to take care of transient failures so that the actual delayed retries can be for the non-transient ones
- constantTimePeriod can be 2 minutes
- retryLimit can be 3
- jobFreqPeriod can be 5 minutes
- The DB has all entries including entries which have been retried thrice and we can isolate those records directly from there instead of having to specifically publish to a dedicated Dead-Letter Queue

### Pros

- retry events are spread across all instances (+2)
- retry processing is pull-based and not all-at-once like an API which eases load (+0.5)

total = 2.5

### Cons

- needs an additional scheduler component with slightly less logic in terms of API waiting and processing concurrency conflicts (-0.7)
- needs multiple additional retry topics per consumer group per main topic (-0.5)
- events aren't retried as accurately in terms of backoff as its dependent upon jobFreqPeriod (-0.6)

total = -1.8

### Final Score = 0.7

---

## OPT 5: Kafka per-retry-count topic

- Do pretty much the same thing as in-app per-event retry
- having one retry topic for each consumer group and retry count for a particular main topic - like retry1_topic and retry2_topic are 2 separate topics
- in case of failure, directly publish event into the corresponding retry topic if retryCount < retryLimit
- consumer is also subscribed to retry topic but has to also pause the listener and invoke a ThreadPoolTaskScheduler to execute it after the relevant time
  - time delay = (2^retryCount)*constantTimePeriod
- All events are acknowledged regardless of if event actually passed or failed

(*) Basically Spring Kafka `@RetryableTopic` implements this functionality

### Notes

- the immediate retry is meant to take care of transient failures so that the actual delayed retries can be for the non-transient ones
- retryLimit can be 3
- here we don't have to care about delay as each retry topic has a constant delay factor so events are guaranteed to be in order for processing required
- the listener pause is to control backpressure so that listener doesn't get called every time a new event gets added to queue and actually pauses till the current one is processed - this is called pause and resume pattern
- The DB has all entries including entries which have been retried thrice and we can isolate those records directly from there instead of having to specifically publish to a dedicated Dead-Letter Queue

### Pros

- retry events are spread across all instances (+2)
- retry processing is pull-based and not all-at-once like an API which eases load (+0.5)

total = 2.5

### Cons

- needs multiple additional retry topics per retryCount per consumer group per main topic (-1)
- events aren't retried as accurately in terms of backoff as its dependent upon how many items before it in retry queue but all events in order so less effect (-0.5)

total = -1.5

### Final Score = 1

---

## OPT6: Temporal

- A temporal workflow would be started whenever a new event shows up on notifications queue
- It will have multiple parallel tasks for each notification to run
- If any of them fail, Temporal will automatically set them up for retry by using an internal queue after the exponentialBackoff delay

### Notes

- Has a lot of features out-of-the-box but just for localized retries it is overkill
- We would still need Kafka for the overall Event Mesh so Temporal would be additional infrastructure just for retries on each localized service

### Pros

- Externalizes sleeping, timeouts, retry, backoff, step progress savepoints etc thereby reducing code logic (+1)
- retry events are spread across all instances (+2)
- retry processing is pull-based and not all-at-once like an API which eases load (+0.5)

total = +3.5

### Cons

- larger learning curve (-0.5)
- new infrastructure to setup (-1.5)
- events aren't retried as accurately in terms of backoff as its dependent upon how many items before it in retry queue but all events in order so less effect (-0.5)

total = -2.5

### Final Score = 1

---

## Conflict Resolution

- OPT5 and OPT6 both ranked the same
- OPT5 uses just Kafka and includes more code
- OPT 6 uses Temporal as well and reduces the amount of code written but requires additional infrastructure maintenance
- Since they both rank the same, the one with fewer system components ought to be the winner as that reduces the blast radius
  - code is written once but maintenance is always there
- All of this is finally only for retries and timeouts
  - if we had complex state management logic across services, we would probably also require similar operational complexity as Temporal
  - maintenance might have been harder since its not as battle-tested as Temporal and the lower code complexity of Temporal would prove to be advantageous

`Therefore, final winner here = OPT5 (Spring Kafka @RetryableTopic)`

--
