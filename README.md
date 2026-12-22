# kafka

Three small Spring Boot apps that pass JSON `User` records over Apache Kafka: one producer behind a REST endpoint and two consumers in different consumer groups.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot)
![Spring Kafka](https://img.shields.io/badge/Spring_Kafka-4.2-6DB33F?logo=spring)
![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-4.4_KRaft-231F20?logo=apachekafka)
![Status](https://img.shields.io/badge/status-learning_project-blue)

I put this together to learn the Kafka basics with Spring: producing with `KafkaTemplate`, consuming with `@KafkaListener`, and what consumer groups actually change. It's a hands-on learning project with one concept per module. I recently moved everything to Spring Boot 4.2 and Java 21, hardened the JSON deserialisation on the consumer side and added a single-node KRaft broker in Docker Compose, so there's no ZooKeeper to run.

## What's inside

| Module | Concept it teaches |
|---|---|
| [`kafka-hello-world-producer`](kafka-hello-world-producer) | **Producing.** `POST /kafka/publish` takes a JSON `User` and sends it to the `users` topic with `KafkaTemplate`, asynchronously, without type headers. |
| [`kafka-hello-world-consumer`](kafka-hello-world-consumer) | **Consuming safely.** A `@KafkaListener` in group `group_id` turns each record into its own `User` record, with an error-handling deserializer so one bad record can't block the partition. |
| [`kafka-hello-world`](kafka-hello-world) | **Consumer groups.** The same listener in a second group, `group_id_one`. Both apps receive every record, because each group tracks its own offsets. |

## How it works

```mermaid
graph LR
    C["curl"] -->|"POST /kafka/publish"| P["kafka-hello-world-producer<br/>127.0.0.1:9000"]
    P -->|"KafkaTemplate.send, JSON"| T[("topic: users")]
    T -->|"group: group_id"| A["kafka-hello-world-consumer"]
    T -->|"group: group_id_one"| B["kafka-hello-world"]
```

- The producer serialises with `JacksonJsonSerializer` and doesn't add a `__TypeId__` header, so its class names never leak into the topic.
- Each consumer wraps `JacksonJsonDeserializer` in an `ErrorHandlingDeserializer`, always deserialises into its own `model.User`, ignores type headers and only trusts its own model package. A malformed record is logged and skipped instead of being redelivered forever.
- Consumers use `auto-offset-reset=earliest`, so a brand-new group starts from the beginning of the topic.
- No topic is declared in code. The broker's default topic auto-creation should create `users` the first time it's used.

## Tech stack

| Layer | Tech |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0, Spring MVC (producer), Spring for Apache Kafka 4.2 |
| Serialisation | Jackson 3 (`JacksonJsonSerializer` / `JacksonJsonDeserializer`) |
| Broker | Apache Kafka 4.4 in KRaft mode (`apache/kafka:4.4.0`), run with Docker Compose |
| Build and tests | Maven wrapper in each module (Maven 3.10.3), JUnit, MockMvc |

## Getting started

### Prerequisites

- Java 21 or newer
- Docker with Compose v2, for the broker
- Maven is optional: every module ships a script-only Maven wrapper (`./mvnw`)

> I haven't run the Compose file on my machine yet, so treat the Docker part as "should work". The tests don't need Docker.

### Run it

1. Create your `.env` and set `KAFKA_CLUSTER_ID` (the comment in the file shows how to generate one):

   ```bash
   cp .env.example .env
   ```

2. Start Kafka on `127.0.0.1:9092`:

   ```bash
   docker compose up -d
   ```

3. Export the variables in every terminal you run an app from:

   ```bash
   set -a; source .env; set +a
   ```

4. Start the two consumers and the producer, one terminal each:

   ```bash
   (cd kafka-hello-world-consumer && ./mvnw spring-boot:run)
   ```

   ```bash
   (cd kafka-hello-world && ./mvnw spring-boot:run)
   ```

   ```bash
   (cd kafka-hello-world-producer && ./mvnw spring-boot:run)
   ```

5. Publish a user. The endpoint echoes it back, and both consumers log `Received record from topic users`:

   ```bash
   curl -X POST http://127.0.0.1:9000/kafka/publish \
        -H 'Content-Type: application/json' -d '{"name":"Alice","age":30}'
   ```

6. Stop the broker when you're done (add `-v` to delete its data volume):

   ```bash
   docker compose down
   ```

To see the payloads in the logs as well, run the apps with `LOGGING_LEVEL_COM_EXAMPLE=DEBUG`.

### Environment variables

See [`.env.example`](.env.example).

| Variable | Required | What it's for | Example |
|---|---|---|---|
| `KAFKA_CLUSTER_ID` | yes for Compose | KRaft cluster id of the local broker. Compose refuses to start without it. | output of `kafka-storage.sh random-uuid` |
| `KAFKA_BOOTSTRAP_SERVERS` | no, defaults to `localhost:9092` | All three apps. Comma-separated `host:port` broker list, no `http://`. | `localhost:9092` |
| `KAFKA_PORT` | no, defaults to `9092` | Compose only. Host port for the broker (127.0.0.1 only). If you change it, change `KAFKA_BOOTSTRAP_SERVERS` to match. | `9092` |
| `SERVER_ADDRESS` | no, defaults to `127.0.0.1` | Producer: interface the HTTP server binds to. Only widen it behind some form of auth. | `127.0.0.1` |
| `SERVER_PORT` | no, defaults to `9000` | Producer HTTP port | `9000` |

### Run the tests

You don't need to start anything first. Each module has an `EmbeddedBrokerTests` that runs against a real Kafka broker started inside the test by `spring-kafka-test`:

- The producer's test posts a user to the REST endpoint and reads the raw record back from the `users` topic.
- Each consumer's test puts that same JSON on the topic, after a malformed record, and checks that the listener gets the user and skips the bad record.

The modules are separate builds, so no single test runs the producer and a consumer together. The two halves meet at the exact JSON text. The other tests run without a broker.

```bash
for m in kafka-hello-world-producer kafka-hello-world-consumer kafka-hello-world; do (cd "$m" && ./mvnw -q verify); done
```

## Project structure

```text
kafka/
├── docker-compose.yml            # single-node Kafka 4.4 in KRaft mode, loopback only
├── .env.example                  # broker and producer variables
├── kafka-hello-world-producer/   # REST endpoint + KafkaTemplate
├── kafka-hello-world-consumer/   # @KafkaListener, group group_id
└── kafka-hello-world/            # @KafkaListener, group group_id_one
```

## Security notes

- The local broker is unauthenticated PLAINTEXT, which is why Compose publishes it on 127.0.0.1 only. Don't expose this setup on a network.
- The producer's endpoint has no authentication. It listens on 127.0.0.1 unless you change `SERVER_ADDRESS`.
- Request and record payloads are only logged at DEBUG.
- `.env` is git-ignored. Only `.env.example` is committed.

## Known limitations

- The producer doesn't wait for the broker to acknowledge the send, so a send that fails later only shows up as an error in the producer's log. If it can't reach a broker at all, the request fails with a 500 after 5 seconds (`max.block.ms`).
- There's no dead-letter topic. Records that fail to deserialise are logged and dropped.

## License

[MIT](LICENSE)
