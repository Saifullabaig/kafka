# kafka

Three small Spring Boot applications that exchange JSON `User` records over Apache Kafka.
Each module is a standalone Maven project with its own Maven wrapper, built on
**Spring Boot 4.2 / Spring for Apache Kafka 4.2 / Java 21**.

| Module | Demonstrates |
|---|---|
| `kafka-hello-world-producer` | REST endpoint `POST /kafka/publish` that publishes a `User` as JSON with `KafkaTemplate` |
| `kafka-hello-world-consumer` | `@KafkaListener` in consumer group `group_id` deserialising JSON into its own `User` record |
| `kafka-hello-world` | A second consumer in a different group (`group_id_one`), showing that every group receives every record |

## Architecture / flow

```
curl -> POST /kafka/publish (producer, 127.0.0.1:9000)
          └─ Producer -> KafkaTemplate.send("users", user)   JSON, no type headers
                                   │
                              [topic: users]
                          ┌────────┴─────────┐
              group "group_id"         group "group_id_one"
       kafka-hello-world-consumer        kafka-hello-world
```

Consumers use `ErrorHandlingDeserializer` -> `JacksonJsonDeserializer`, always deserialise into their
own `model.User` (producer type headers are ignored) and trust only their own model package.
Malformed records are logged and skipped rather than redelivered forever.

## Prerequisites

- JDK 21 or newer
- Docker with Compose v2 (for the broker)
- Maven is optional: every module ships a script-only Maven wrapper (`./mvnw`, Maven 3.10.3)

## Running

```bash
cp .env.example .env          # set KAFKA_CLUSTER_ID (see comment in the file)
docker compose up -d          # Kafka on 127.0.0.1:9092
set -a; source .env; set +a   # export the variables for the Spring Boot apps

(cd kafka-hello-world-consumer && ./mvnw spring-boot:run)   # terminal 1
(cd kafka-hello-world && ./mvnw spring-boot:run)            # terminal 2
(cd kafka-hello-world-producer && ./mvnw spring-boot:run)   # terminal 3

curl -X POST http://127.0.0.1:9000/kafka/publish \
     -H 'Content-Type: application/json' -d '{"name":"Alice","age":30}'

docker compose down           # add -v to delete the broker data volume
```

Consumers log `Received record from topic users`; set
`LOGGING_LEVEL_COM_EXAMPLE=DEBUG` to also log payloads.

Tests need no broker (listener auto-startup is disabled, the producer is mocked or idle):

```bash
for m in kafka-hello-world-producer kafka-hello-world-consumer kafka-hello-world; do (cd $m && ./mvnw -q verify); done
```

## Environment variables

| Variable | Used by | Default | Description |
|---|---|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | all apps | `localhost:9092` | Comma-separated `host:port` broker list (no `http://`) |
| `KAFKA_PORT` | compose | `9092` | Host port for the broker (127.0.0.1 only) |
| `KAFKA_CLUSTER_ID` | compose | *none - required* | KRaft cluster id of the local broker |
| `SERVER_ADDRESS` | producer | `127.0.0.1` | Interface the producer's HTTP server binds to |
| `SERVER_PORT` | producer | `9000` | Producer HTTP port |

## Security notes

- The local broker is unauthenticated PLAINTEXT and therefore bound to loopback only.
- The producer's endpoint has no authentication; it listens on 127.0.0.1 unless `SERVER_ADDRESS` is changed.
- Request/record payloads are logged only at DEBUG.
- `.env` is git-ignored; only `.env.example` is committed.
